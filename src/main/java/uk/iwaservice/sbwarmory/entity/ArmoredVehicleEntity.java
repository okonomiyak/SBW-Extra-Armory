package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Armed data-driven vehicle (aav7, lav, lav_nogun). Everything comes from data/sbwarmory/sbw/vehicles/<id>.json. Unlike
 * {@link CivilianCarEntity} the decoy key launches the real smoke decoys instead of sounding a horn.
 * GeoVehicleEntity is abstract and is needed for SBW 0.8.9.0's GeckoLib rendering.
 */
public class ArmoredVehicleEntity extends GeoVehicleEntity {

    public ArmoredVehicleEntity(EntityType<? extends ArmoredVehicleEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(OwnVehicleRpgDamage.unblock(this, source), amount);
    }
}
