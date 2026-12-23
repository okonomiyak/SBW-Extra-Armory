package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.projectile.HandGrenadeEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** SBW's hand grenade, with the same constructors and fuse getter on every SBW version. 0.8.9.x side. */
public class SbwHandGrenade extends HandGrenadeEntity {

    public SbwHandGrenade(EntityType<? extends HandGrenadeEntity> type, Level level) {
        super(type, level);
    }

    /** {@code fuseTicks} of 0 keeps SBW's own fuse. */
    public SbwHandGrenade(LivingEntity shooter, Level level, int fuseTicks) {
        super(shooter, level);
        if (fuseTicks > 0) setLife(fuseTicks);
    }

    /** Ticks left before the fuse runs out. */
    protected int fuseLeft() {
        return getLife();
    }

    /** True if the subclass replaces the explosion by overriding causeExplode. SBW 0.8.9.x calls that itself. */
    protected boolean customBurst() {
        return false;
    }

    protected float hitDamage() {
        return getDamageValue();
    }

    protected void setHitDamage(float value) {
        setDamageValue(value);
    }

    protected float blastDamage() {
        return getExplosionDamageValue();
    }

    protected void setBlastDamage(float value) {
        setExplosionDamageValue(value);
    }

    protected float blastRadius() {
        return getExplosionRadiusValue();
    }

    protected void setBlastRadius(float value) {
        setExplosionRadiusValue(value);
    }
}
