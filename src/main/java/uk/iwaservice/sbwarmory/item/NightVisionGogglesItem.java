package uk.iwaservice.sbwarmory.item;

import uk.iwaservice.sbwarmory.client.NightVisionGogglesRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A real helmet-slot item now, not a Curios accessory - equip it in the armor slot like any other helmet. */
public class NightVisionGogglesItem extends ArmorItem implements GeoItem {

    /**
     * Vanilla night vision starts flickering at 200 ticks left, so it's topped up to this whenever it drops
     * below REFRESH_BELOW_TICKS. Not every tick: each addEffect that extends the duration sends the player
     * an effect-update packet. The 10-tick margin covers client/server latency.
     */
    private static final int EFFECT_DURATION_TICKS = 240;
    private static final int REFRESH_BELOW_TICKS = 210;
    private static final String TAG_ACTIVE = "Active";

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public NightVisionGogglesItem(Properties properties) {
        super(ArmorMaterials.LEATHER, Type.HELMET, properties);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    /** Defaults to on (no tag yet) so a freshly worn pair works immediately - the key just lets you kill it. */
    public static boolean isActive(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null || !tag.contains(TAG_ACTIVE) || tag.getBoolean(TAG_ACTIVE);
    }

    public static void toggleActive(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(TAG_ACTIVE, !isActive(stack));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD) != stack || !isActive(stack)) {
            return;
        }
        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        if (current == null || current.getDuration() < REFRESH_BELOW_TICKS) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, EFFECT_DURATION_TICKS, 0, true, false));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Static model, no animations.
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /**
     * Overridden by color variants to swap in their own renderer without repeating the plumbing below.
     * {@code @OnlyIn(Dist.CLIENT)} is required here (not just on the anonymous class's override below) -
     * without it, this method's signature (returning the client-only GeoArmorRenderer/HumanoidModel)
     * is baked into NightVisionGogglesItem's own class file and crashes dedicated servers the moment
     * the item is constructed during registration, before Forge's RuntimeDistCleaner gets a chance to
     * strip it.
     */
    @OnlyIn(Dist.CLIENT)
    protected GeoArmorRenderer<NightVisionGogglesItem> createRenderer() {
        return new NightVisionGogglesRenderer();
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept(new IClientItemExtensions() {
            private GeoArmorRenderer<NightVisionGogglesItem> renderer;

            @Override
            @OnlyIn(Dist.CLIENT)
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                    EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (renderer == null) {
                    renderer = createRenderer();
                }
                renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
                return renderer;
            }
        });
    }
}
