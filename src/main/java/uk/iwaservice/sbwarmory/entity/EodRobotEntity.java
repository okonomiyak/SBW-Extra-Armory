package uk.iwaservice.sbwarmory.entity;

import uk.iwaservice.sbwarmory.ModRegistry;
import uk.iwaservice.sbwarmory.item.EodRobotRemoteItem;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A small tracked robot, driven by remote through its own camera, whose one job is repairing vehicles. */
public class EodRobotEntity extends Entity implements GeoEntity {

    public static final double MAX_CONTROL_DISTANCE = 64.0;

    private static final int DRIVE_STOP = 0;
    private static final int DRIVE_FORWARD = 1;
    private static final int DRIVE_REVERSE = 2;

    private static final int MAX_HEALTH = 40;
    private static final double SPEED = 0.15;
    private static final float TURN_SPEED = 4.0F;
    private static final int INPUT_TIMEOUT_TICKS = 20;
    private static final int LERP_STEPS = 3;
    private static final double ARM_FORWARD = 1.3;
    private static final double ARM_HEIGHT = 0.6;
    private static final double ARM_REACH = 1.2;

    private static final EntityDataAccessor<Integer> OPERATOR_ID =
            SynchedEntityData.defineId(EodRobotEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DRIVE =
            SynchedEntityData.defineId(EodRobotEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> REPAIRING =
            SynchedEntityData.defineId(EodRobotEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation DRIVE_ANIM = RawAnimation.begin().thenLoop("animation.eod_robot.drive");
    private static final RawAnimation DRIVE_BACK_ANIM = RawAnimation.begin().thenLoop("animation.eod_robot.drive_back");
    private static final RawAnimation REACH_ANIM = RawAnimation.begin().thenPlayAndHold("animation.eod_robot.reach");
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.eod_robot.idle");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int health = MAX_HEALTH;

    // Server only, never saved: control ends with the session.
    private ServerPlayer operator;
    private int inputForward;
    private int inputTurn;
    private boolean inputRepair;
    private int inputAge;

    // Client only: interpolation target, as a plain Entity would snap to every packet.
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private float lerpYaw;

    public EodRobotEntity(EntityType<? extends EodRobotEntity> type, Level level) {
        super(type, level);
        setMaxUpStep(1.0F);
    }

    public int getOperatorId() {
        return entityData.get(OPERATOR_ID);
    }

    public boolean isOperatedBy(Player player) {
        return operator == player;
    }

    public boolean isOperatedByOther(Player player) {
        return operator != null && operator != player;
    }

    public void startOperating(ServerPlayer player) {
        operator = player;
        inputForward = 0;
        inputTurn = 0;
        inputRepair = false;
        inputAge = INPUT_TIMEOUT_TICKS;
        entityData.set(OPERATOR_ID, player.getId());
    }

    public void stopOperating() {
        operator = null;
        entityData.set(OPERATOR_ID, -1);
    }

    public void setInput(int forward, int turn, boolean repair) {
        inputForward = forward;
        inputTurn = turn;
        inputRepair = repair;
        inputAge = 0;
    }

    private boolean canBeOperatedBy(ServerPlayer player) {
        return !player.isRemoved() && player.isAlive() && player.level() == level() && !player.isPassenger()
                && distanceToSqr(player) <= MAX_CONTROL_DISTANCE * MAX_CONTROL_DISTANCE
                && (player.getMainHandItem().getItem() instanceof EodRobotRemoteItem
                || player.getOffhandItem().getItem() instanceof EodRobotRemoteItem);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            tickLerp();
            return;
        }

        if (operator != null && !canBeOperatedBy(operator)) {
            stopOperating();
        }
        boolean live = operator != null && inputAge < INPUT_TIMEOUT_TICKS;
        if (inputAge < INPUT_TIMEOUT_TICKS) {
            inputAge++;
        }
        int forward = live ? inputForward : 0;
        int turn = live ? inputTurn : 0;
        boolean repairing = live && inputRepair;

        if (turn != 0) {
            setYRot(Mth.wrapDegrees(getYRot() + turn * TURN_SPEED));
        }
        Vec3 facing = facing();
        double fall = (getDeltaMovement().y - 0.08) * 0.98;
        setDeltaMovement(facing.x * SPEED * forward, fall, facing.z * SPEED * forward);
        move(MoverType.SELF, getDeltaMovement());

        int drive = forward < 0 ? DRIVE_REVERSE : forward > 0 || turn != 0 ? DRIVE_FORWARD : DRIVE_STOP;
        entityData.set(DRIVE, (byte) drive);
        entityData.set(REPAIRING, repairing);
        if (repairing && tickCount % VehicleRepair.INTERVAL == 0) {
            repairNearby();
        }
    }

    private Vec3 facing() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }

    private void repairNearby() {
        Vec3 arm = position().add(facing().scale(ARM_FORWARD)).add(0, ARM_HEIGHT, 0);
        VehicleEntity target = null;
        double best = ARM_REACH * ARM_REACH;
        for (VehicleEntity vehicle : level().getEntitiesOfClass(VehicleEntity.class, new AABB(arm, arm).inflate(8.0))) {
            double slack = vehicle.getBbWidth() * 0.5;
            AABB box = vehicle.getBoundingBox().inflate(slack, 0, slack);
            Vec3 closest = new Vec3(Mth.clamp(arm.x, box.minX, box.maxX), Mth.clamp(arm.y, box.minY, box.maxY),
                    Mth.clamp(arm.z, box.minZ, box.maxZ));
            double distance = arm.distanceToSqr(closest);
            if (distance <= best) {
                best = distance;
                target = vehicle;
            }
        }
        if (target != null && VehicleRepair.repair(target) && level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, arm.x, arm.y, arm.z, 4, 0.05, 0.05, 0.05, 0.1);
            if (tickCount % 10 == 0) {
                serverLevel.playSound(null, arm.x, arm.y, arm.z, SoundEvents.FIRE_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.6F);
            }
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yRot;
        lerpSteps = LERP_STEPS;
    }

    private void tickLerp() {
        if (lerpSteps <= 0) {
            return;
        }
        double x = getX() + (lerpX - getX()) / lerpSteps;
        double y = getY() + (lerpY - getY()) / lerpSteps;
        double z = getZ() + (lerpZ - getZ()) / lerpSteps;
        setYRot(getYRot() + Mth.wrapDegrees(lerpYaw - getYRot()) / lerpSteps);
        lerpSteps--;
        setPos(x, y, z);
    }

    /** Height of the camera mast, used when the operator looks through the robot. */
    @Override
    protected float getEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 1.24F;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof EodRobotRemoteItem) {
            if (!level().isClientSide) {
                EodRobotRemoteItem.link(stack, this);
                player.displayClientMessage(Component.translatable("message.sbwarmory.eod_robot.linked"), true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        // The operator id is synced, so both sides agree on whether it can be picked up.
        if (hand == InteractionHand.MAIN_HAND && stack.isEmpty() && player.isSecondaryUseActive()
                && getOperatorId() == -1 && !isRemoved()) {
            if (!level().isClientSide) {
                ItemStack item = new ItemStack(ModRegistry.EOD_ROBOT_ITEM.get());
                if (!player.getInventory().add(item)) {
                    player.drop(item, false);
                }
                discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved()) {
            return false;
        }
        health -= Math.max(1, (int) amount);
        if (health <= 0) {
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 0.5, getZ(), 15, 0.3, 0.3, 0.3, 0.05);
                serverLevel.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE,
                        SoundSource.BLOCKS, 0.6F, 1.4F);
            }
            discard();
        }
        return true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(OPERATOR_ID, -1);
        entityData.define(DRIVE, (byte) DRIVE_STOP);
        entityData.define(REPAIRING, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Health")) {
            health = tag.getInt("Health");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Health", health);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "drive", 0, state -> {
            int drive = entityData.get(DRIVE);
            if (drive == DRIVE_STOP) {
                return PlayState.STOP;
            }
            return state.setAndContinue(drive == DRIVE_REVERSE ? DRIVE_BACK_ANIM : DRIVE_ANIM);
        }).setAnimationSpeed(3.5));
        controllers.add(new AnimationController<>(this, "arm", 5, state -> {
            if (!entityData.get(REPAIRING)) {
                // Otherwise the held animation would resume at its last frame next time.
                state.getController().forceAnimationReset();
                return PlayState.STOP;
            }
            return state.setAndContinue(REACH_ANIM);
        }));
        controllers.add(new AnimationController<>(this, "camera", 5,
                state -> getOperatorId() == -1 ? state.setAndContinue(IDLE_ANIM) : PlayState.STOP));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
