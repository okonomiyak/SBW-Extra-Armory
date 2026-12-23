package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;

/** Vehicle repair shared by the gas torch and the EOD robot. Only uses API that SBW 0.8.9.0 also has. */
public final class VehicleRepair {

    /** Ticks between two repair hits: SBW's repair tool hits every tick. */
    public static final int INTERVAL = 1;

    /** One hit, the same amount as SBW's repair tool. False for wrecks and undamaged vehicles. */
    public static boolean repair(VehicleEntity vehicle) {
        // Wreck check by health: isWreck doesn't exist on 0.8.9.0.
        if (vehicle.getHealth() <= 0 || vehicle.getHealth() >= vehicle.getMaxHealth()) {
            return false;
        }
        vehicle.heal(0.5f + 0.0025f * vehicle.getMaxHealth());
        return true;
    }

    private VehicleRepair() {}
}
