package uk.iwaservice.sbwarmory;

import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.entity.projectile.Blu43Entity;
import com.atsuishio.superbwarfare.entity.projectile.C4Entity;
import com.atsuishio.superbwarfare.entity.projectile.ClaymoreEntity;
import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem;
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The SuperbWarfare names that differ between versions, for shared code. This is the 0.8.9.x side;
 * src/sbw088 has a class of the same name and signatures.
 */
public final class SbwApi {

    public static boolean isWreck(VehicleEntity v) { return v.isWreck(); }
    public static float deltaRot(VehicleEntity v) { return v.getDeltaRot(); }
    public static double targetSpeed(VehicleEntity v) { return v.getTargetSpeed(); }
    public static float prevRoll(VehicleEntity v) { return v.getPrevRoll(); }
    public static void setPrevRoll(VehicleEntity v, float roll) { v.setPrevRoll(roll); }

    public static void refillEnergy(VehicleEntity v) { v.setEnergy(v.getMaxEnergy()); }

    public static void refillDecoys(VehicleEntity v) {
        // A plain synced int on the vehicle, capped by the configured magazine size (0 without decoy hardware).
        try {
            int max = v.computed().getDecoyMagazineSize();
            if (v.getDecoyCount() < max) {
                v.setDecoyCount(max);
            }
        } catch (NoSuchMethodError e) {
            // SBW 0.8.9.0 has no decoy count (just a cooldown-driven ready flag) - nothing to refill.
        }
    }

    /** The ammo type an SBW ammo supplier item gives, or null if the item isn't one. */
    public static Ammo ammoOf(Item item) {
        return item instanceof AmmoSupplierItem supplier ? supplier.getType() : null;
    }

    public static int ammoLimit(Ammo type) { return type.getLimit(); }

    public static ItemStack vehicleContainer(EntityType<?> type) { return ContainerBlockItem.createInstance(type); }

    public static SoundEvent nightVisionSound() { return ModSounds.NIGHT_VISION_ACTIVATE.get(); }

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
