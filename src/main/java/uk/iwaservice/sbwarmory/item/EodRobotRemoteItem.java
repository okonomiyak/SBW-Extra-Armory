package uk.iwaservice.sbwarmory.item;

import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Right-click an EOD robot to link it, then right-click anywhere else to drive it. */
public class EodRobotRemoteItem extends Item {

    private static final String ROBOT_TAG = "Robot";

    public EodRobotRemoteItem(Properties properties) {
        super(properties);
    }

    public static void link(ItemStack stack, EodRobotEntity robot) {
        stack.getOrCreateTag().putUUID(ROBOT_TAG, robot.getUUID());
    }

    private static boolean isLinked(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.hasUUID(ROBOT_TAG);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            startControl(serverLevel, serverPlayer, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void startControl(ServerLevel level, ServerPlayer player, ItemStack stack) {
        if (!isLinked(stack)) {
            fail(player, "not_linked");
            return;
        }
        Entity entity = level.getEntity(stack.getTag().getUUID(ROBOT_TAG));
        if (!(entity instanceof EodRobotEntity robot)) {
            fail(player, "missing");
        } else if (robot.distanceToSqr(player)
                > EodRobotEntity.MAX_CONTROL_DISTANCE * EodRobotEntity.MAX_CONTROL_DISTANCE) {
            fail(player, "too_far");
        } else if (robot.isOperatedByOther(player)) {
            fail(player, "busy");
        } else if (player.isPassenger()) {
            fail(player, "riding");
        } else {
            robot.startOperating(player);
        }
    }

    private static void fail(ServerPlayer player, String reason) {
        player.displayClientMessage(Component.translatable("message.sbwarmory.eod_robot." + reason), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(isLinked(stack)
                        ? "tooltip.sbwarmory.eod_robot_remote.linked"
                        : "tooltip.sbwarmory.eod_robot_remote.unlinked")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.sbwarmory.eod_robot_remote.usage").withStyle(ChatFormatting.DARK_GRAY));
    }
}
