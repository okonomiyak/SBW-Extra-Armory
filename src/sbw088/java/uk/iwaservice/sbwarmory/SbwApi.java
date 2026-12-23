package uk.iwaservice.sbwarmory;

import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.entity.Blu43Entity;
import com.atsuishio.superbwarfare.entity.C4Entity;
import com.atsuishio.superbwarfare.entity.ClaymoreEntity;
import com.atsuishio.superbwarfare.entity.Tm62Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.item.common.ammo.AmmoSupplierItem;
import com.atsuishio.superbwarfare.item.common.container.ContainerBlockItem;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The SuperbWarfare names that differ between versions, for shared code. This is the 0.8.8 side;
 * src/sbw089 has a class of the same name and signatures.
 */
public final class SbwApi {

    private static final int LIMIT = 9999;

    /** 0.8.8 vehicles are removed when destroyed, there is no wreck state. */
    public static boolean isWreck(VehicleEntity v) { return false; }
    public static float deltaRot(VehicleEntity v) { return v.getEntityData().get(VehicleEntity.DELTA_ROT); }
    public static double targetSpeed(VehicleEntity v) { return v.targetSpeed; }
    public static float prevRoll(VehicleEntity v) { return v.prevRoll; }
    public static void setPrevRoll(VehicleEntity v, float roll) { v.prevRoll = roll; }

    public static void refillEnergy(VehicleEntity v) {
        // setEnergy is protected in 0.8.8.
        v.getEnergyStorage().receiveEnergy(v.getMaxEnergy() - v.getEnergy(), false);
    }

    public static void refillDecoys(VehicleEntity v) {
        // 0.8.8 has no decoy count, only a ready flag with a reload cooldown: skip the cooldown.
        if (v.hasDecoy() && !v.getEntityData().get(VehicleEntity.DECOY_READY)) {
            v.decoyReloadCoolDown = 0;
            v.getEntityData().set(VehicleEntity.DECOY_READY, true);
        }
    }

    /** The ammo type an SBW ammo supplier item gives, or null if the item isn't one. */
    public static Ammo ammoOf(Item item) {
        return item instanceof AmmoSupplierItem supplier ? supplier.type : null;
    }

    /** 0.8.8 pools have no cap of their own. */
    public static int ammoLimit(Ammo type) { return LIMIT; }

    public static ItemStack vehicleContainer(EntityType<?> type) { return ContainerBlockItem.createInstance(type); }

    /** 0.8.8 has no night vision sound. */
    public static SoundEvent nightVisionSound() { return SoundEvents.LEVER_CLICK; }

    public static boolean isExplosive(Entity e) {
        return e instanceof C4Entity || e instanceof ClaymoreEntity || e instanceof Blu43Entity || e instanceof Tm62Entity;
    }

    /** Defuses a C4 by its own method. False for anything else (mines have none). */
    public static boolean defuseC4(Entity e) {
        if (e instanceof C4Entity c4) {
            c4.defuse();
            return true;
        }
        return false;
    }

    /** The superbwarfare item id of a mine. */
    public static String mineItemId(Entity e) {
        return e instanceof ClaymoreEntity ? "claymore_mine" : e instanceof Blu43Entity ? "blu_43_mine" : "tm_62";
    }

    private SbwApi() {}
}
