# SBW Extra Armory (sbwarmory)

[日本語 README](README.ja.md)

A [SuperbWarfare](https://www.curseforge.com/minecraft/mc-mods/superb-warfare) addon for Minecraft 1.20.1 / Forge 47.x. Adds extra weapons and equipment on top of the base mod - grenades with unusual behavior, a grenade-launching rifle, a throwing knife, a shoulder-fired guided missile launcher, a cruise-missile call-in system, an active defense system, night vision headgear, building blocks, and ten data-driven vehicles.

## Requirements

- Minecraft 1.20.1, Forge 47.x
- [SuperbWarfare](https://www.curseforge.com/minecraft/mc-mods/superb-warfare) 0.8.9.0+ with `sbwarmory-<version>.jar` (one jar runs on both 0.8.9.0 and 0.8.9.1+), or 0.8.8 with `sbwarmory-<version>-sbw0.8.8.jar` (no Advanced Target)
- [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) 4.4 to 4.8.4 (SuperbWarfare already requires this). GeckoLib 4.8.5 and newer crash SuperbWarfare 0.8.8 to 0.8.9.1 at startup, with or without this addon

## Items

Items are in the **SBW Extra Armory** creative tab; vehicles have their own **SBW Extra Armory: Vehicles** tab.

### Grenades & thrown weapons

| Item | Description |
|---|---|
| **Cluster Grenade** | A 40mm grenade that detects an imminent block hit ~8 ticks out and splits into 3 live sub-grenades before impact. Also comes as launcher-only ammo (non-throwable). |
| **Smoke Cluster Grenade** | Same split-before-impact behavior, but the sub-munitions are M18 smoke grenades instead of explosives. Also comes as launcher-only ammo. |
| **Spring Grenade** | A hand grenade (hold to cook, release to throw) that springs 1.5 blocks straight up right before it detonates, S-mine style. |
| **Coma Grenade** | Non-lethal. Puts every living entity within 5 blocks into a 1-second coma (slowed and blinded). |
| **Flashbang Grenade** | Bounces, then goes off after 1.5 s. Anyone within 12 blocks with line of sight is blinded white for up to 7 s (shorter if far away or facing away); mobs lose their target. |
| **Stun Grenade** | Same throw and fuse. Applies SuperbWarfare's taser shock to everything within 6 blocks that isn't behind cover - including the thrower. |
| **RKG-3 Anti-Tank Grenade** | Opens a small chute, falls head first and explodes on impact. A direct hit matches SuperbWarfare's anti-tank RPG rocket; the blast itself is very weak. |
| **Throwing Knife** | A thrown blade using SuperbWarfare's generic bullet entity, so headshots get its native damage multiplier. Flies dead straight (zero gravity). |

### Guns

| Item | Description |
|---|---|
| **Grenade Launcher** | A single-shot 40mm launcher. Fires the Cluster Grenade round (explosive) or the Smoke Cluster round, switched like any SuperbWarfare ammo type. |
| **SRAW** / **SRAW Missile** | A shoulder-fired launcher whose missile is *wire-guided*: every tick in flight it curves toward wherever the shooter is currently looking, not just its initial launch angle. |

### Call-in system

| Item | Description |
|---|---|
| **Cruise Missile Designator** | Right-click to aim down the sight (spyglass-style scope overlay, scroll to zoom), then hold left-click to call in a cruise missile at the marked point. The missile hovers out of sight for a few seconds (with an air-raid siren warning everyone nearby), then falls and hits a wide configurable area. Consumed on use. |
| **Artillery Designator** | Same call-in system, but for an artillery barrage: a single ranging round lands on the marked point, then a dozen of SuperbWarfare's HE shells come down scattered around it. Shell count, spread and damage are configurable. Consumed on use. |
| **Beast Missile Designator** | Same call-in system, played for laughs - the "siren" is SuperbWarfare's own senpai mob growl, the missile takes twice as long to arrive, and impact scatters rock debris with a comedic voice line instead of a mushroom cloud. |

### Defense

| Item | Description |
|---|---|
| **Active Defense System** | A placeable tripod that destroys incoming grenades, primed TNT and swelling creepers within 5 blocks, once every 5 seconds. Guided missiles are not intercepted. Also intercepts LesRaisins Tactical Equipments grenades if that mod is installed. Fragile - one hit breaks it. |
| **Gas Torch** | Hold right-click on a damaged vehicle within 4 blocks to repair it (same rate as SuperbWarfare's repair tool). Repair only - no damage, no fire, and wrecks can't be fixed. 1200 uses; repair it with blaze powder in an anvil. |
| **EOD Robot** | A small tracked robot that repairs vehicles and burns players and mobs, driven with SuperbWarfare's monitor. Right-click it with the monitor to link, then right-click to drive it through its camera (move keys to drive, hold use to work the arm, which turns with your view: it repairs vehicles at the same speed as SuperbWarfare's repair tool and burns any player or mob it touches (about 10 damage per second, armor applies), but never damages vehicles; sneak to exit). Holding use with the arm on a SuperbWarfare C4, Claymore, BLU-43 or TM-62 for 3 seconds defuses it, whoever placed it, and drops it as an item; while one is in reach the arm does nothing else. Claymores do not react to the robot and it is too small to set off a TM-62, but a BLU-43 goes off if the robot itself drives onto it. Range 64 blocks, keep the monitor in hand. A monitor linked to a drone must be unlinked first; SuperbWarfare's monitor-clearing recipe also removes the robot link. 40 HP; sneak + empty hand picks it up. |
| **Advanced Target** | Like SuperbWarfare's target, but right-click it with an empty hand to open a settings screen for max health, armor and armor toughness. Hits show damage before/after armor and remaining HP on the action bar. Sneak + empty hand to pick it up. Craft: SBW Target Deployer + comparator + iron ingot. |

All cruise-missile and defense system balance (damage, footprint, timing, siren volume) is configurable server-side in `config/sbwarmory-server.toml`.

### Headgear

| Item | Description |
|---|---|
| **Night Vision Goggles** (blue/red) | A real helmet-slot item with a custom 3D model. Grants night vision while worn, with a Tarkov-style image-intensifier look in first person (bright green, grain, oval field of view; the HUD stays on top). Press **N** to toggle it without taking the helmet off. |
| **Helmet** (blue/red) | The same headgear model without the goggles or any effect - just armor. |

### Consumables

| Item | Description |
|---|---|
| **Iced Tea** | Drinks fast. Guaranteed 10-second coma. |
| **Wok / Fried Rice** | Fill the wok with 2 wheat, an egg, a raw porkchop and wheat seeds, then hold use to toss it 3 times. Letting go early starts over. You keep the empty wok. Eating the rice gives 30 seconds of Fire Resistance. |

### Creative-only utilities

| Item | Description |
|---|---|
| **Single-Type Ammo Box** | Keep it in your inventory to keep one ammo type topped up (click an ammo item onto it to pick the type). |
| **Vehicle Ammo Box** | Keeps any vehicle you ride fully loaded, decoys included. |
| **Vehicle Battery Pack** | Keeps any vehicle you ride fully charged. |

### Blocks

| Item | Description |
|---|---|
| **Concrete Barrier** | A Jersey-style barrier. Placed alone it's a wide tapered base; stack another on top and it continues as a thin straight wall. Follows the placement direction and reverts automatically if the block below is removed. |
| **Concrete Block** | A plain full cube using the same weathered concrete texture. |

## Vehicles

SuperbWarfare data-driven vehicles, assembled at SuperbWarfare's vehicle assembling table and delivered in its vehicle containers.

| Vehicle | Seats | Armament |
|---|---|---|
| **Commercial Wagon** | 4 | - |
| **Large Van** | 9 | - |
| **Luxury Sedan** | 4 | - |
| **Commercial Wagon Technical** | 5 | 7.62mm MG |
| **Off-road Motorcycle** | 2 | - (leans into turns) |
| **Armed Hovercraft** | 5 | 7.62mm MG; also drives on land |
| **Assault Boat** | 5 | Enclosed cabin; front remote weapon station (12.7mm HMG) and a crewed aft 7.62mm MG |
| **Light Armored Vehicle (Unarmed)** | 4 | Same vehicle without the roof gun; smoke decoys |
| **Light Armored Vehicle** | 5 | Right-hand drive; roof ring with a crewed 7.62mm MG; smoke decoys |
| **AAV7 Amphibious Assault Vehicle** | 8 | Tracked and swims; turret with a 40mm grenade launcher and a 12.7mm HMG; smoke decoys |

Press the decoy key in the cars to honk. On SuperbWarfare 0.8.9.0 the vehicles use the older GeckoLib renderer: propellers, rudders and the assault boat's aft MG don't animate there.

## Building

```
./gradlew build
```

Requires JDK 21 available to the toolchain. Run configs: `./gradlew runClient` / `./gradlew runServer`. Add `-Psbw_runtime_file=8104849` to run on SuperbWarfare 0.8.9.0 (that build still compiles against 0.8.9.1).

Use the jar in `build/libs/` for real installs. The one in `build/devlibs/` keeps Mojang names and only works in `runClient`.

After a SuperbWarfare update, run `python tools/sbw_compat_check.py <CurseForge file ID or jar path>` after `./gradlew compileJava` to check that every SuperbWarfare class and member the mod uses still exists.

**Resource-only changes** (JSON/textures, no Java) need `./gradlew processResources` explicitly - `compileJava` alone does not re-copy them into `build/resources`.

### The two SuperbWarfare versions

One source tree builds one jar per SuperbWarfare line. Both jars end up in `build/libs/`.

```
./gradlew build               # SBW 0.8.9.x -> sbwarmory-<version>.jar
./gradlew build -Psbw=0.8.8   # SBW 0.8.8   -> sbwarmory-<version>-sbw0.8.8.jar
```

`-Psbw=0.8.8` also works with `runClient` / `runServer` / `compileJava`, and with the compatibility check (`compileJava -Psbw=0.8.8`, then pass file ID `7270841`).

- `src/main/` - everything shared.
- `src/sbw089/`, `src/sbw088/` - `java` and `resources` for one version only. A class both versions need under one name (`SbwApi`, `SbwVersionHooks`, `SbwHandGrenade`, `SbwGunGrenade`) is in both.
- A file in a version's `resources` replaces the shared file of the same path.
- `src/sbw088/id_map.json` renames ids that differ in 0.8.8 (literal text replacement in `data/sbwarmory` while building).
- `build.gradle` (`sbwTargets`) lists what the 0.8.8 jar leaves out; it also adds the vehicle/gun `ID` keys and drops the `Collision` hit boxes there.

## License

GNU General Public License v3.0 (GPL-3.0-only).

## Known issues

- SRAW's launcher model occasionally crashes on render with a `NullPointerException` in GeckoLib's `GeoModel.getAnimation` (animation resource resolves to `null`) under conditions not yet isolated - root cause still open.
