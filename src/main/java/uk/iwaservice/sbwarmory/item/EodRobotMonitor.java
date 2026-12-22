package uk.iwaservice.sbwarmory.item;

import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Lets SuperbWarfare's monitor drive EOD robots: right-click a robot to link it, then right-click anywhere
 * else. A monitor linked to a drone stays SBW's; we keep our link in a tag of our own.
 */
@Mod.EventBusSubscriber(modid = SbwArmoryMod.MODID)
public final class EodRobotMonitor {

    // By id: SBW's item classes differ between 0.8.9.0 and 0.8.9.1.
    private static final ResourceLocation MONITOR = new ResourceLocation("superbwarfare", "monitor");
    private static final String ROBOT_TAG = SbwArmoryMod.MODID + ":EodRobot";
    /** SBW's own flag, only ever read. */
    private static final String DRONE_LINKED_TAG = "Linked";

    public static boolean isMonitor(ItemStack stack) {
        return !stack.isEmpty() && MONITOR.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }

    private static boolean isLinkedToDrone(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(DRONE_LINKED_TAG);
    }

    /** Linked to an EOD robot, and not overridden by a drone link. */
    public static boolean isLinked(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return isMonitor(stack) && tag != null && tag.hasUUID(ROBOT_TAG) && !isLinkedToDrone(stack);
    }

    /** Server side. Refuses a monitor that a drone is using. */
    public static void link(ServerPlayer player, ItemStack stack, EodRobotEntity robot) {
        if (isLinkedToDrone(stack)) {
            message(player, "drone_linked");
            return;
        }
        stack.getOrCreateTag().putUUID(ROBOT_TAG, robot.getUUID());
        message(player, "linked");
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (!isLinked(stack)) {
            return;
        }
        // A drone monitor in the main hand passes the click on to the off hand; the drone still wins.
        ItemStack main = player.getMainHandItem();
        if (event.getHand() == InteractionHand.OFF_HAND && isMonitor(main) && isLinkedToDrone(main)) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel level && player instanceof ServerPlayer serverPlayer) {
            startControl(level, serverPlayer, stack);
        }
        // Cancelled so that SBW's own monitor use doesn't run.
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }

    private static void startControl(ServerLevel level, ServerPlayer player, ItemStack stack) {
        Entity entity = level.getEntity(stack.getTag().getUUID(ROBOT_TAG));
        if (!(entity instanceof EodRobotEntity robot)) {
            message(player, "missing");
        } else if (robot.distanceToSqr(player)
                > EodRobotEntity.MAX_CONTROL_DISTANCE * EodRobotEntity.MAX_CONTROL_DISTANCE) {
            message(player, "too_far");
        } else if (robot.isOperatedByOther(player)) {
            message(player, "busy");
        } else if (player.isPassenger()) {
            message(player, "riding");
        } else {
            robot.startOperating(player);
        }
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable("message.sbwarmory.eod_robot." + key), true);
    }

    private EodRobotMonitor() {}
}
