package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.projectile.GunGrenadeEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * RKG-3 style anti-tank hand grenade: a drogue chute opens shortly after the throw and drops it head
 * first, and it goes off on impact. The direct hit matches SuperbWarfare's anti-tank RPG rocket; the
 * blast is token, so a near miss does next to nothing. GunGrenadeEntity supplies "hit, then explode".
 */
public class Rkg3GrenadeEntity extends GunGrenadeEntity implements GeoEntity {

    private static final float DAMAGE = 450f; // SBW's rpg.json, rpg_rocket_standard
    private static final float EXPLOSION_DAMAGE = 10f;
    private static final float EXPLOSION_RADIUS = 2f;

    private static final int CHUTE_OPEN_TICK = 10;
    private static final double CHUTE_DRAG = 0.85; // horizontal speed kept per tick under the chute
    private static final double CHUTE_FALL_SPEED = 0.6; // blocks/tick

    private static final RawAnimation CHUTE_ANIMATION = RawAnimation.begin()
            .then("animation.rkg_3.deploy", Animation.LoopType.PLAY_ONCE)
            .thenLoop("animation.rkg_3.fall");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // Client only: smoothed flight direction for the renderer, taken from actual movement because the
    // yaw/pitch SBW sets on projectiles has opposite signs in 0.8.9.0 and 0.8.9.1.
    private Vec3 lastPosition;
    private Vec3 headingO = Vec3.ZERO;
    private Vec3 heading = Vec3.ZERO;

    public Rkg3GrenadeEntity(EntityType<? extends GunGrenadeEntity> type, Level level) {
        super(type, level);
    }

    /** Not GunGrenadeEntity's shooter constructor: that one creates a superbwarfare:gun_grenade. */
    public Rkg3GrenadeEntity(EntityType<? extends GunGrenadeEntity> type, LivingEntity shooter, Level level) {
        super(type, level);
        setOwner(shooter);
        setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
        setDamageValue(DAMAGE);
        setExplosionDamageValue(EXPLOSION_DAMAGE);
        setExplosionRadiusValue(EXPLOSION_RADIUS);
    }

    public boolean isChuteOpen() {
        return tickCount >= CHUTE_OPEN_TICK;
    }

    public Vec3 getHeading(float partialTick) {
        return headingO.lerp(heading, partialTick);
    }

    @Override
    public void tick() {
        if (isChuteOpen()) {
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(motion.x * CHUTE_DRAG, Math.max(motion.y, -CHUTE_FALL_SPEED), motion.z * CHUTE_DRAG);
        }
        if (tickCount == CHUTE_OPEN_TICK && !level().isClientSide) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
        }
        super.tick();
        if (level().isClientSide) {
            updateHeading();
        }
    }

    private void updateHeading() {
        Vec3 moved = lastPosition == null ? getDeltaMovement() : position().subtract(lastPosition);
        lastPosition = position();
        headingO = heading;
        if (moved.lengthSqr() < 1.0E-6) return;
        Vec3 direction = moved.normalize();
        heading = heading == Vec3.ZERO ? direction : heading.lerp(direction, 0.4);
        if (headingO == Vec3.ZERO) headingO = heading;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "chute", 0,
                state -> isChuteOpen() ? state.setAndContinue(CHUTE_ANIMATION) : PlayState.STOP));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
