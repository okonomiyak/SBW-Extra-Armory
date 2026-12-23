package uk.iwaservice.sbwarmory.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import uk.iwaservice.sbwarmory.ModRegistry;
import uk.iwaservice.sbwarmory.client.WokFriedRiceItemRenderer;

import java.util.List;
import java.util.function.Consumer;

/**
 * A wok full of uncooked fried rice. Hold use to toss it; after {@link #TOSSES} tosses it becomes a plate of
 * fried rice and the empty wok stays in the hand. Letting go early starts the cooking over.
 */
public class WokFriedRiceItem extends Item implements GeoItem {

    /** Length of animation.wok_fried_rice.toss (1.2 s). */
    private static final int TOSS_TICKS = 24;
    private static final int TOSSES = 3;
    /** The controller blends into the toss for this long, so cooking takes that much longer. */
    private static final int BLEND_TICKS = 2;

    private static final String CONTROLLER = "main";
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.wok_fried_rice.idle");
    private static final RawAnimation TOSS = RawAnimation.begin().thenLoop("animation.wok_fried_rice.toss");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WokFriedRiceItem(Properties properties) {
        super(properties);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return TOSS_TICKS * TOSSES + BLEND_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (level instanceof ServerLevel serverLevel) {
            triggerAnim(player, GeoItem.getOrAssignId(stack, serverLevel), CONTROLLER, "toss");
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide) {
            return;
        }
        int tick = (getUseDuration(stack) - remaining - BLEND_TICKS) % TOSS_TICKS;
        if (tick == 0) {
            sound(level, entity, SoundEvents.CAMPFIRE_CRACKLE, 1.0f, 1.1f);
        } else if (tick == 10) {
            // The grains leave the pan and the fire flares up.
            sound(level, entity, SoundEvents.FIRECHARGE_USE, 0.25f, 1.5f);
        } else if (tick == 19) {
            // They land in it again.
            sound(level, entity, SoundEvents.LANTERN_HIT, 0.6f, 0.8f);
        }
    }

    private static void sound(Level level, LivingEntity entity, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.PLAYERS, volume,
                pitch + (level.random.nextFloat() - 0.5f) * 0.1f);
    }

    /** Runs on release, on finishing and on switching to another slot. */
    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        if (entity.level() instanceof ServerLevel serverLevel && stack.is(this)) {
            triggerAnim(entity, GeoItem.getOrAssignId(stack, serverLevel), CONTROLLER, "idle");
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            ItemStack dish = new ItemStack(ModRegistry.FRIED_RICE_ITEM.get());
            if (!player.getInventory().add(dish)) {
                player.drop(dish, false);
            }
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return stack;
        }
        return new ItemStack(ModRegistry.WOK_ITEM.get());
    }

    /** The GeckoLib id is written to the stack on first use; do not replay the equip motion for that. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(oldStack.getItem());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, CONTROLLER, BLEND_TICKS, state -> state.setAndContinue(IDLE))
                .triggerableAnim("toss", TOSS)
                .triggerableAnim("idle", IDLE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept(new IClientItemExtensions() {
            private WokFriedRiceItemRenderer renderer;

            @Override
            @OnlyIn(Dist.CLIENT)
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new WokFriedRiceItemRenderer();
                }
                return renderer;
            }
        });
    }
}
