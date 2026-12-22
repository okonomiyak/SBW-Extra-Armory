package uk.iwaservice.sbwarmory.item;

import uk.iwaservice.sbwarmory.client.GasTorchItemRenderer;
import uk.iwaservice.sbwarmory.entity.VehicleRepair;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

/** Hold right click to weld a damaged vehicle. Repair only: no damage, no ignition. */
public class GasTorchItem extends Item implements GeoItem {

    private static final double RANGE = 4.0;
    private static final int SOUND_INTERVAL = 10;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GasTorchItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(Items.BLAZE_POWDER);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player)) {
            return;
        }
        int elapsed = getUseDuration(stack) - remainingUseDuration;
        if (elapsed % SOUND_INTERVAL == 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_AMBIENT,
                    SoundSource.PLAYERS, 1.0F, 1.6F);
        }
        if (elapsed % VehicleRepair.INTERVAL != 0) {
            return;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(RANGE));
        HitResult block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) {
            end = block.getLocation();
        }

        VehicleEntity target = null;
        Vec3 hit = null;
        double best = Double.MAX_VALUE;
        for (VehicleEntity vehicle : level.getEntitiesOfClass(VehicleEntity.class, new AABB(eye, end).inflate(8.0))) {
            // Vehicles are longer than their (square) bounding box, so give the ray some slack.
            double slack = vehicle.getBbWidth() * 0.5;
            AABB box = vehicle.getBoundingBox().inflate(slack, 0.3, slack);
            Vec3 point;
            double distance;
            if (box.contains(eye)) {
                // AABB.clip misses when the ray starts inside.
                if (look.dot(vehicle.getBoundingBox().getCenter().subtract(eye)) <= 0) {
                    continue;
                }
                point = eye.add(look.scale(0.5));
                distance = 0;
            } else {
                point = box.clip(eye, end).orElse(null);
                if (point == null) {
                    continue;
                }
                distance = eye.distanceToSqr(point);
            }
            if (distance < best) {
                best = distance;
                target = vehicle;
                hit = point;
            }
        }
        if (target == null) {
            return;
        }

        if (target.getHealth() <= 0) {
            player.displayClientMessage(Component.translatable("message.sbwarmory.gas_torch.wreck"), true);
        } else if (VehicleRepair.repair(target)) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 4, 0.05, 0.05, 0.05, 0.1);
            serverLevel.sendParticles(ParticleTypes.SMOKE, hit.x, hit.y, hit.z, 1, 0.05, 0.05, 0.05, 0.01);
            InteractionHand hand = player.getUsedItemHand();
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
    }

    /** Durability ticks down while held; without this the hand would bob on every change. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // No animations: the renderer picks the flame frame itself.
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept(new IClientItemExtensions() {
            private final GasTorchItemRenderer renderer = new GasTorchItemRenderer();

            @Override
            @OnlyIn(Dist.CLIENT)
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return renderer;
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity user, InteractionHand hand, ItemStack stack) {
                return user.isUsingItem() && user.getUsedItemHand() == hand ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
            }
        });
    }
}
