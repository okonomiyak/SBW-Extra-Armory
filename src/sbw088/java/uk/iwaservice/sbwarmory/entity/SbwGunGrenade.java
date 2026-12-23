package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.projectile.GunGrenadeEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** SBW's gun grenade, with the same damage and lifetime methods on every SBW version. 0.8.8 side. */
public class SbwGunGrenade extends GunGrenadeEntity {

    public SbwGunGrenade(EntityType<? extends GunGrenadeEntity> type, Level level) {
        super(type, level);
    }

    public SbwGunGrenade(Entity shooter, Level level, float damage, float explosionDamage, float explosionRadius) {
        super(shooter, level, damage, explosionDamage, explosionRadius);
    }

    protected float hitDamage() {
        return damage;
    }

    protected void setHitDamage(float value) {
        damage = value;
    }

    protected float blastDamage() {
        return explosionDamage;
    }

    protected void setBlastDamage(float value) {
        explosionDamage = value;
    }

    protected float blastRadius() {
        return explosionRadius;
    }

    protected void setBlastRadius(float value) {
        explosionRadius = value;
    }

    /** Call when a missile that must not expire on its own is launched. */
    protected void keepFlyingFromLaunch() {}

    /** Call at the start of every tick of such a missile. */
    protected void keepFlyingTick() {
        // 0.8.8's gun grenade explodes once tickCount passes 200 and has no lifetime to raise.
        if (tickCount > 100) tickCount = 100;
    }
}
