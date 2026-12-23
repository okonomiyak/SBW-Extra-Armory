package uk.iwaservice.sbwarmory.entity;

import com.atsuishio.superbwarfare.entity.projectile.HandGrenadeEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** SBW's hand grenade, with the same constructors and fuse getter on every SBW version. 0.8.8 side. */
public class SbwHandGrenade extends HandGrenadeEntity {

    private final int fuseTicks;

    public SbwHandGrenade(EntityType<? extends HandGrenadeEntity> type, Level level) {
        super(type, level);
        this.fuseTicks = SBW_DEFAULT_FUSE;
    }

    private static final int SBW_DEFAULT_FUSE = 100;

    /** {@code fuseTicks} of 0 keeps SBW's own fuse. */
    public SbwHandGrenade(LivingEntity shooter, Level level, int fuseTicks) {
        super(shooter, level, fuseTicks > 0 ? fuseTicks : SBW_DEFAULT_FUSE);
        this.fuseTicks = fuseTicks > 0 ? fuseTicks : SBW_DEFAULT_FUSE;
    }

    /** Ticks left before the fuse runs out (SBW's own counter is private). */
    protected int fuseLeft() {
        return fuseTicks - tickCount + 1;
    }

    /** True if the subclass replaces the explosion by overriding causeExplode. */
    protected boolean customBurst() {
        return false;
    }

    @Override
    public void tick() {
        // 0.8.8 explodes from tick() without calling causeExplode, so a custom burst has to happen first.
        if (customBurst() && fuseLeft() <= 1) {
            if (!level().isClientSide) {
                causeExplode(position());
                discard();
            }
            return;
        }
        super.tick();
    }

    protected float hitDamage() {
        return damage;
    }

    protected void setHitDamage(float value) {
        damage = value;
    }

    protected float blastDamage() {
        return explosionDamage;
    }

    protected void setBlastDamage(float value) {
        explosionDamage = value;
    }

    protected float blastRadius() {
        return explosionRadius;
    }

    protected void setBlastRadius(float value) {
        explosionRadius = value;
    }
}
