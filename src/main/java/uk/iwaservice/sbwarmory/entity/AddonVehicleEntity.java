package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import uk.iwaservice.sbwarmory.ModRegistry;

/**
 * Damage rules shared by all our vehicles.
 * <p>
 * SBW's land vehicles take less damage from the front and more from behind. SBW 0.8.9.1+ writes that in the vehicle
 * data ("$entity.getSourceAngle(source, 0.25) * damage"), but 0.8.8 and 0.8.9.0 can't read "$" entries and treat them
 * as "immune to everything". So it is done here, the same way on every version.
 */
public abstract class AddonVehicleEntity extends GeoVehicleEntity {

    /** Damage factor for the direction of the hit being handled; 1 outside of {@link #hurt}. */
    private float hitAngleFactor = 1f;

    protected AddonVehicleEntity(EntityType<? extends AddonVehicleEntity> type, Level level) {
        super(type, level);
    }

    /** How much the hit direction matters: 0.25 is 75% damage from the front, 125% from behind. 0 for boats. */
    private float hitAngleStrength() {
        EntityType<?> type = getType();
        if (type == ModRegistry.AAV7.get()) return 0.15f;
        if (type == ModRegistry.ASSAULT_BOAT.get() || type == ModRegistry.HOVERCRAFT.get()) return 0f;
        return 0.25f;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float outer = hitAngleFactor;
        hitAngleFactor = getSourceAngle(source, hitAngleStrength());
        try {
            return super.hurt(OwnVehicleRpgDamage.unblock(this, source), amount);
        } finally {
            hitAngleFactor = outer;
        }
    }

    /** SBW builds a new modifier on every call; a plain multiply is applied after everything from the vehicle data. */
    @Override
    public DamageModifier getDamageModifier() {
        return super.getDamageModifier().multiply(hitAngleFactor);
    }
}
