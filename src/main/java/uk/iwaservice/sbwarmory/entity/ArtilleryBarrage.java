package uk.iwaservice.sbwarmory.entity;

import uk.iwaservice.sbwarmory.ModConfig;
import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.SbwCompat;
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * A running fire mission: one ranging round on the marked point, a pause, then the rest scattered around
 * it. The rounds are SuperbWarfare's own HE cannon shells, so blast, block damage and sounds follow its
 * settings. Not saved - a mission that is still running when the server stops is simply dropped.
 */
@Mod.EventBusSubscriber(modid = SbwArmoryMod.MODID)
public final class ArtilleryBarrage {

    private static final int RANGING_PAUSE_TICKS = 40;
    private static final double SPAWN_HEIGHT = 120.0;
    /** How far back toward the caller each shell starts, so the rounds come in at a steep slant over them. */
    private static final double SPAWN_SETBACK = 35.0;
    private static final double SHELL_SPEED = 6.0; // blocks/tick

    private static final List<ArtilleryBarrage> ACTIVE = new ArrayList<>();

    private final ServerLevel level;
    private final ServerPlayer caller;
    private final Vec3 target;
    /** Horizontal unit vector from the caller to the target. */
    private final Vec3 heading;
    // Read once at the call-in, so a live config edit can't change a mission already under way.
    private final double spread = ModConfig.ARTILLERY_SPREAD.get();
    private final int interval = ModConfig.ARTILLERY_INTERVAL_TICKS.get();
    private final float damage = ModConfig.ARTILLERY_DAMAGE.get().floatValue();
    private final float explosionDamage = ModConfig.ARTILLERY_EXPLOSION_DAMAGE.get().floatValue();
    private final float explosionRadius = ModConfig.ARTILLERY_EXPLOSION_RADIUS.get().floatValue();
    private int shellsLeft = ModConfig.ARTILLERY_SHELLS.get();
    private int wait = ModConfig.ARTILLERY_WARMUP_SECONDS.get() * 20;
    private boolean ranging = true;

    private ArtilleryBarrage(ServerLevel level, ServerPlayer caller, Vec3 target) {
        this.level = level;
        this.caller = caller;
        this.target = target;
        Vec3 flat = new Vec3(target.x - caller.getX(), 0, target.z - caller.getZ());
        this.heading = flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize();
    }

    public static void start(ServerLevel level, ServerPlayer caller, Vec3 target) {
        ACTIVE.add(new ArtilleryBarrage(level, caller, target));
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !ACTIVE.isEmpty()) {
            ACTIVE.removeIf(barrage -> barrage.level == event.level && barrage.tick());
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ACTIVE.clear();
    }

    /** @return true once every round has been fired */
    private boolean tick() {
        if (wait-- > 0) {
            return false;
        }
        if (ranging) {
            ranging = false;
            fire(0);
            wait = RANGING_PAUSE_TICKS;
            return shellsLeft <= 0;
        }
        fire(spread);
        wait = interval - 1;
        return --shellsLeft <= 0;
    }

    private void fire(double scatter) {
        RandomSource random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = Math.sqrt(random.nextDouble()) * scatter; // sqrt: even over the whole circle
        Vec3 impact = target.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
        Vec3 origin = impact.subtract(heading.scale(SPAWN_SETBACK)).add(0, SPAWN_HEIGHT, 0);

        CannonShellEntity shell = new CannonShellEntity(ModEntities.CANNON_SHELL.get(), level);
        shell.setOwner(caller);
        shell.setType(CannonShellEntity.Type.HE);
        shell.setDamage(damage);
        shell.setExplosionDamage(explosionDamage);
        shell.setExplosionRadius(explosionRadius);
        SbwCompat.disableProjectileGravity(shell); // flies straight along the slant to the impact point
        shell.setPos(origin);
        Vec3 direction = impact.subtract(origin).normalize();
        shell.shoot(direction.x, direction.y, direction.z, (float) SHELL_SPEED, 0);
        level.addFreshEntity(shell);

        // The guns are far behind whoever called it in.
        Vec3 guns = target.subtract(heading.scale(SPAWN_SETBACK));
        level.playSound(null, guns.x, target.y, guns.z, ModSounds.EXPLOSION_VERY_FAR.get(), SoundSource.PLAYERS,
                8.0F, 0.9F + random.nextFloat() * 0.2F);
    }
}
