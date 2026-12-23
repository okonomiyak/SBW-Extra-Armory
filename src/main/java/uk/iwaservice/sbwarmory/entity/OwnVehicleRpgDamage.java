package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity;
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketTBGEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/**
 * SBW's VehicleEntity#hurt ignores everything but explosions from the vehicle's own last driver, so an
 * RPG fired at a vehicle you just drove loses its direct hit - nearly all of an anti-tank rocket's
 * damage - and the vehicle can take 10-50 rockets. Our vehicles let that hit through, and our RKG-3's.
 */
final class OwnVehicleRpgDamage {

    /**
     * The source to pass on to SBW: for an RPG's or RKG-3's direct hit by the last driver, the same source without
     * the attacker (which is what SBW checks); anything else unchanged. Explosions already get through.
     */
    static DamageSource unblock(VehicleEntity vehicle, DamageSource source) {
        Entity rocket = source.getDirectEntity();
        Entity attacker = source.getEntity();
        if (!(rocket instanceof RpgRocketStandardEntity || rocket instanceof RpgRocketTBGEntity
                || rocket instanceof Rkg3GrenadeEntity)
                || source.is(DamageTypeTags.IS_EXPLOSION)
                || attacker == null || attacker != vehicle.getLastDriver() || attacker.getVehicle() == vehicle) {
            return source;
        }
        return new DamageSource(source.typeHolder(), rocket, null);
    }

    private OwnVehicleRpgDamage() {}
}
