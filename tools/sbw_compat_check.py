#!/usr/bin/env python3
"""Check this mod's compiled classes against another SuperbWarfare build.

Run `./gradlew compileJava` first, then:

    python tools/sbw_compat_check.py 8104849              # check against SBW 0.8.9.0
    python tools/sbw_compat_check.py 8104849 --base 8689629
    python tools/sbw_compat_check.py path/to/superb-warfare.jar

A plain number is a CurseForge file id looked up in the Gradle cache (the Mojang-mapped
`transforms/*/transformed/superb-warfare-1218165-<id>.jar`); run `gradlew compileJava -Psbw_file=<id>`
once if a version isn't cached yet. `--base` is the SBW we compile against (build.gradle's default).

Reports:
  [1] SBW classes/members we reference that the checked build lacks (same name + descriptor) -
      NoClassDefFoundError / NoSuchMethodError at runtime unless that code path is guarded.
  [2] SBW methods we override that the checked build no longer has - those overrides are silently
      never called.
  [3] References that only resolve through a library this tool doesn't index (Forge event bus,
      Kotlin, ...) - usually fine, review by hand.
Minecraft (build/moddev/artifacts/forge-*-merged.jar), GeckoLib and JDK classes are resolved exactly.
Reflection (e.g. SbwCompat.disableProjectileGravity) is invisible to this check.

Expected for 0.8.9.0 (all version-guarded, see SbwCompat):
  [1] ClientModEvents$ModernVehicleRenderers -> BasicVehicleRenderer, SpeedBoatRenderer
      VehicleAmmoBoxItem -> getDecoyMagazineSize / getDecoyCount / setDecoyCount (NoSuchMethodError caught)
"""
import argparse
import glob
import os
import re
import shutil
import subprocess
import sys
import zipfile

SBW_PREFIX = 'com/atsuishio/'
OUR_PREFIX = 'uk/iwaservice/'
GRADLE_CACHE = os.path.join(os.path.expanduser('~'), '.gradle', 'caches')


def find_javap():
    candidates = [os.environ.get('JAVAP')]
    if os.environ.get('JAVA_HOME'):
        candidates.append(os.path.join(os.environ['JAVA_HOME'], 'bin', 'javap'))
    candidates.append(shutil.which('javap'))
    candidates += glob.glob(r'C:\Program Files\Java\jdk-*\bin\javap.exe')
    for c in candidates:
        if c and (os.path.exists(c) or os.path.exists(c + '.exe')):
            return c
    sys.exit('javap not found - set JAVAP or JAVA_HOME')


def cached_jar(artifact, file_id):
    hits = glob.glob(os.path.join(GRADLE_CACHE, '*', 'transforms', '*', 'transformed', f'{artifact}-{file_id}.jar'))
    if not hits:
        sys.exit(f'{artifact}-{file_id}.jar not in the Gradle cache - run: gradlew compileJava -Psbw_file={file_id}')
    return hits[0]


def sbw_jar(arg):
    return cached_jar('superb-warfare-1218165', arg) if arg.isdigit() else arg


class ClassIndex:
    """javap-backed lookup of a class's superclass, interfaces and members, from our build output,
    one SuperbWarfare jar, Minecraft/GeckoLib jars and the JDK."""

    def __init__(self, javap, ours_dir, sbw, libs):
        self.javap, self.ours_dir, self.sbw = javap, ours_dir, sbw
        self.sbw_names = set(zipfile.ZipFile(sbw).namelist())
        self.libs = [(j, set(zipfile.ZipFile(j).namelist())) for j in libs]
        self.cache = {}

    def _javap_args(self, cls):
        if cls.startswith(OUR_PREFIX):
            path = os.path.join(self.ours_dir, cls + '.class')
            return [path] if os.path.exists(path) else 'MISSING'
        if cls.startswith(SBW_PREFIX):
            return ['-cp', self.sbw, cls.replace('/', '.')] if cls + '.class' in self.sbw_names else 'MISSING'
        for jar, names in self.libs:
            if cls + '.class' in names:
                return ['-cp', jar, cls.replace('/', '.')]
        if cls.startswith(('java/', 'javax/', 'jdk/')):
            return [cls.replace('/', '.')]
        return None  # not indexed

    def info(self, cls):
        """(super, interfaces, {member key: declaration}) | 'MISSING' | None (unindexed library)."""
        if cls not in self.cache:
            args = self._javap_args(cls)
            self.cache[cls] = args if args in (None, 'MISSING') else self._parse(cls, run(self.javap, ['-p', '-s'] + args))
        return self.cache[cls]

    @staticmethod
    def _parse(cls, out):
        header = out.split('{')[0]
        while '<' in header:
            header = re.sub(r'<[^<>]*>', '', header)
        head = re.search(r'(class|interface) (\S+)(?: extends ([^{]+?))?(?: implements ([^{]+?))?\s*$', header.strip())
        sup, ifaces = None, []
        if head:
            extends = [p.strip().replace('.', '/') for p in (head.group(3) or '').split(',') if p.strip()]
            if head.group(1) == 'interface':
                ifaces += extends
            elif extends:
                sup = extends[0]
            ifaces += [p.strip().replace('.', '/') for p in (head.group(4) or '').split(',') if p.strip()]
        simple = cls.split('/')[-1].replace('$', '.')
        members, last, decl = {}, None, None
        for line in out.splitlines():
            line = line.strip()
            if line.startswith('descriptor:'):
                if last:
                    members[last + ':' + line.split(':', 1)[1].strip()] = decl
                last = None
            elif line.endswith(';') and '(' in line:
                name = re.search(r'([\w$.]+)\(', line).group(1)
                last = '<init>' if name.replace('$', '.').endswith(simple) else name.split('.')[-1]
                decl = line
            elif line.endswith(';'):
                field = re.search(r'([\w$]+);$', line)
                last, decl = (field.group(1) if field else None), line
            else:
                last = None
        return sup, ifaces, members

    def resolve(self, cls, key, seen=None):
        """('ok', declaring class) | ('missing', where) | ('unindexed', None), following the hierarchy."""
        seen = seen if seen is not None else set()
        if cls in seen:  # already searched via another path (e.g. an interface inherited twice)
            return 'seen', None
        seen.add(cls)
        info = self.info(cls)
        if info is None:
            return 'unindexed', None
        if info == 'MISSING':
            return 'missing', f'class {cls}'
        sup, ifaces, members = info
        if key in members:
            return 'ok', cls
        if key.startswith('<init>'):
            return 'missing', f'{cls}.{key}'
        unindexed = False
        for parent in ([sup] if sup else []) + ifaces:
            result = self.resolve(parent, key, seen)
            if result[0] == 'ok':
                return result
            unindexed |= result[0] == 'unindexed'
        return ('unindexed', None) if unindexed else ('missing', f'{cls}.{key}')


def run(javap, args):
    return subprocess.run([javap] + args, capture_output=True, text=True, errors='replace').stdout


def our_references(javap, class_files):
    """{(owner, 'name:descriptor', our class)} for every SBW/our member reference, plus referenced SBW classes."""
    refs, classes = set(), set()
    for i in range(0, len(class_files), 40):  # batched: one javap per class is slow on Windows
        out = run(javap, ['-v'] + class_files[i:i + 40])
        for section in out.split('Classfile ')[1:]:
            who = os.path.basename(section.splitlines()[0].strip())
            for m in re.finditer(r'= (?:Methodref|Fieldref|InterfaceMethodref)\s+\S+\s+// (\S+)\.("?[^:\s"]+"?):(\S+)', section):
                owner, name, desc = m.groups()
                if owner.startswith((SBW_PREFIX, OUR_PREFIX)):
                    refs.add((owner, name.strip('"') + ':' + desc, who))
            for m in re.finditer(r'= Class\s+\S+\s+// "?\[*L?(' + SBW_PREFIX + r'[^;"\s]+)', section):
                classes.add((m.group(1), who))
    return refs, classes


def main():
    parser = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    parser.add_argument('target', help='SBW jar or CurseForge file id to check against')
    parser.add_argument('--base', default='8689629', help='SBW we compile against (default 8689629 = 0.8.9.1-hotfix)')
    parser.add_argument('--classes', default='build/classes/java/main')
    args = parser.parse_args()

    if not os.path.isdir(os.path.join(args.classes, 'uk')):
        sys.exit(f'{args.classes} has no compiled classes - run: gradlew compileJava')
    javap = find_javap()
    libs = glob.glob('build/moddev/artifacts/forge-*-merged.jar')[:1]
    geckolib = glob.glob(os.path.join(GRADLE_CACHE, '*', 'transforms', '*', 'transformed', 'geckolib-*.jar'))
    libs += geckolib[:1]
    base = ClassIndex(javap, args.classes, sbw_jar(args.base), libs)
    target = ClassIndex(javap, args.classes, sbw_jar(args.target), libs)
    print(f'compiled against {os.path.basename(base.sbw)}, checking {os.path.basename(target.sbw)}')

    class_files = sorted(glob.glob(os.path.join(args.classes, '**', '*.class'), recursive=True))
    refs, classes = our_references(javap, class_files)

    missing, review = set(), set()
    for cls, who in classes:
        if target.info(cls) == 'MISSING':
            missing.add(f'class {cls}  <- {who}')
    for owner, key, who in refs:
        status, where = target.resolve(owner, key)
        if status == 'missing':
            missing.add(f'{where}  <- {who}')
        elif status == 'unindexed' and base.resolve(owner, key)[0] != 'unindexed':
            review.add(f'{owner}.{key}  <- {who}')

    lost = set()
    for path in class_files:
        cls = os.path.relpath(path, args.classes)[:-len('.class')].replace(os.sep, '/')
        info = base.info(cls)
        if not isinstance(info, tuple) or not info[0]:
            continue
        sup = info[0]
        for key, decl in info[2].items():
            if '(' not in key or key.startswith(('<init>', '<clinit>', 'lambda$')) or ' static ' in f' {decl}' or decl.startswith('private'):
                continue
            status, declarer = base.resolve(sup, key)
            if status == 'ok' and declarer.startswith(SBW_PREFIX) and target.resolve(sup, key)[0] != 'ok':
                lost.add(f'{cls.split("/")[-1]}.{key}  (overrides {declarer.split("/")[-1]} in base)')

    for title, items in (('[1] missing in target', missing), ('[2] overrides lost in target', lost),
                         ('[3] review: resolves only through an unindexed library', review)):
        print(f'\n{title}: {len(items)}')
        for item in sorted(items):
            print('  ' + item)


if __name__ == '__main__':
    main()
