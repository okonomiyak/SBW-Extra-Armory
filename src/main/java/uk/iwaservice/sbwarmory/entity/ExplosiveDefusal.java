package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.projectile.Blu43Entity;
import com.atsuishio.superbwarfare.entity.projectile.C4Entity;
import com.atsuishio.superbwarfare.entity.projectile.ClaymoreEntity;
import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** SBW's placed explosives, as the EOD robot's arm handles them: who placed one doesn't matter. */
public final class ExplosiveDefusal {

    /** How long the arm has to stay on one explosive. */
    public static final int TICKS = 60;

    public static boolean isDefusable(Entity entity) {
        return !entity.isRemoved() && (entity instanceof C4Entity || entity instanceof ClaymoreEntity
                || entity instanceof Blu43Entity || entity instanceof Tm62Entity);
    }

    /** The defusable explosive nearest to the point and within reach of it, or null. */
    public static Entity findNearest(Level level, Vec3 point, double reach) {
        Entity nearest = null;
        double best = reach * reach;
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(point, point).inflate(reach),
                ExplosiveDefusal::isDefusable)) {
            AABB box = entity.getBoundingBox();
            double distance = point.distanceToSqr(Math.max(box.minX, Math.min(point.x, box.maxX)),
                    Math.max(box.minY, Math.min(point.y, box.maxY)),
                    Math.max(box.minZ, Math.min(point.z, box.maxZ)));
            if (distance <= best) {
                best = distance;
                nearest = entity;
            }
        }
        return nearest;
    }

    /** Server side. Removes the explosive and leaves its item behind. False if it was already gone. */
    public static boolean defuse(Entity entity) {
        if (!isDefusable(entity)) {
            return false;
        }
        if (entity instanceof C4Entity c4) {
            c4.defuse();
            return true;
        }
        // By id: the mines have no defuse of their own.
        String id = entity instanceof ClaymoreEntity ? "claymore_mine"
                : entity instanceof Blu43Entity ? "blu_43_mine" : "tm_62";
        entity.spawnAtLocation(new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("superbwarfare", id))));
        entity.discard();
        return true;
    }

    private ExplosiveDefusal() {}
}
