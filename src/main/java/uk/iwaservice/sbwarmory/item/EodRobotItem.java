package uk.iwaservice.sbwarmory.item;

import uk.iwaservice.sbwarmory.ModRegistry;
import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Right-click a block to place an {@link EodRobotEntity} on top of it, facing the way the player faces. */
public class EodRobotItem extends Item {

    public EodRobotItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        Player player = context.getPlayer();

        if (!level.isClientSide) {
            EodRobotEntity robot = new EodRobotEntity(ModRegistry.EOD_ROBOT.get(), level);
            float yaw = player != null ? player.getYRot() : 0.0F;
            robot.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0.0F);
            level.addFreshEntity(robot);
            level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 1.0F, 1.2F);
        }

        if (player != null && !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
