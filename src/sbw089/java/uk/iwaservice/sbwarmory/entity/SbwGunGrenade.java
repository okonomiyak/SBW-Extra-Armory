package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.projectile.GunGrenadeEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** SBW's gun grenade, with the same damage and lifetime methods on every SBW version. 0.8.9.x side. */
public class SbwGunGrenade extends GunGrenadeEntity {

    public SbwGunGrenade(EntityType<? extends GunGrenadeEntity> type, Level level) {
        super(type, level);
    }

    public SbwGunGrenade(Entity shooter, Level level, float damage, float explosionDamage, float explosionRadius) {
        super(shooter, level, damage, explosionDamage, explosionRadius);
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

    /** Call when a missile that must not expire on its own is launched. */
    protected void keepFlyingFromLaunch() {
        setLife(Integer.MAX_VALUE);
    }

    /** Call at the start of every tick of such a missile. */
    protected void keepFlyingTick() {}
}
