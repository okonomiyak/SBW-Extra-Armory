package uk.iwaservice.sbwarmory.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Drowsy, not incapacitated: movement is slowed and the screen stays blacked out (piggybacking
 * vanilla Blindness, refreshed every tick) for as long as it lasts. Attack power is untouched.
 */
public class ComaMobEffect extends MobEffect {

    private static final String SPEED_MODIFIER_UUID = "a1e4d9c2-3b1a-4f2e-9c3a-a00000000001";
    /**
     * Vanilla's blindness fog starts thinning below 20 ticks left, so it's topped up to this whenever it drops
     * below REFRESH_BELOW_TICKS - not every tick, since each extension sends players an effect-update
     * packet. The 10-tick margin covers client/server latency.
     */
    private static final int BLINDNESS_TOPUP_TICKS = 40;
    private static final int REFRESH_BELOW_TICKS = 30;

    public ComaMobEffect() {
        super(MobEffectCategory.HARMFUL, 0x2B2B3A);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_MODIFIER_UUID, -0.60, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        MobEffectInstance current = entity.getEffect(MobEffects.BLINDNESS);
        if (current == null || current.getDuration() < REFRESH_BELOW_TICKS) {
            entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TOPUP_TICKS, 0, true, false));
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true; // every tick, not just every 25 - the blindness top-up needs to keep up
    }
}
