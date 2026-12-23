package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import uk.iwaservice.sbwarmory.ModRegistry;
import uk.iwaservice.sbwarmory.client.AdvancedTargetScreen;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.DistExecutor;

/**
 * SBW's {@link TargetEntity} (its down/reset, hit-sound and damage-tip behaviour is keyed on instanceof, so it is inherited)
 * with max health / armor / armor toughness set by the player through {@link AdvancedTargetScreen}.
 */
public class AdvancedTargetEntity extends TargetEntity {

    // Vanilla attribute clamp ranges.
    public static final float MAX_HEALTH_LIMIT = 1024f;
    public static final float ARMOR_LIMIT = 30f;
    public static final float TOUGHNESS_LIMIT = 20f;

    /** Damage before armor, stashed by {@link #onHurt} for the post-armor readout. */
    private float preArmorDamage;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public AdvancedTargetEntity(EntityType<AdvancedTargetEntity> type, Level level) {
        super((EntityType) type, level);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (!level().isClientSide) {
                discard();
                if (!player.getAbilities().instabuild) {
                    player.getInventory().placeItemBackInInventory(new ItemStack(uk.iwaservice.sbwarmory.SbwVersionHooks.ADVANCED_TARGET_DEPLOYER_ITEM.get()));
                }
            }
        } else {
            lookAt(EntityAnchorArgument.Anchor.EYES, player.position());
            setXRot(0);
            xRotO = getXRot();
            setDownTime(0);
            if (level().isClientSide) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AdvancedTargetScreen.open(this));
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Called with untrusted client values: reject non-finite, clamp to the vanilla attribute ranges. */
    public void applySettings(float maxHealth, float armor, float toughness) {
        if (!Float.isFinite(maxHealth) || !Float.isFinite(armor) || !Float.isFinite(toughness)) {
            return;
        }
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(1f, Math.min(MAX_HEALTH_LIMIT, maxHealth)));
        getAttribute(Attributes.ARMOR).setBaseValue(Math.max(0f, Math.min(ARMOR_LIMIT, armor)));
        getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(Math.max(0f, Math.min(TOUGHNESS_LIMIT, toughness)));
        setHealth(getMaxHealth());
        setDownTime(0);
    }

    // Same flow as SBW's tickDeath (100-tick death animation, then drop the item), but with our item.
    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime >= 100) {
            spawnAtLocation(new ItemStack(uk.iwaservice.sbwarmory.SbwVersionHooks.ADVANCED_TARGET_DEPLOYER_ITEM.get()));
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(uk.iwaservice.sbwarmory.SbwVersionHooks.ADVANCED_TARGET_DEPLOYER_ITEM.get());
    }

    // SBW's own tip shows only the damage before armor; ours adds the post-armor damage and remaining HP.
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof AdvancedTargetEntity target) {
            target.preArmorDamage = event.getAmount();
        }
    }

    public static void onDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof AdvancedTargetEntity target && event.getSource().getEntity() instanceof Player player) {
            float after = event.getAmount();
            float remaining = Math.max(0f, target.getHealth() - after);
            player.displayClientMessage(Component.translatable("tips.sbwarmory.advanced_target.damage",
                    String.format("%.1f", target.preArmorDamage), String.format("%.1f", after),
                    String.format("%.1f", remaining), String.format("%.1f", target.getMaxHealth())), true);
        }
    }
}
