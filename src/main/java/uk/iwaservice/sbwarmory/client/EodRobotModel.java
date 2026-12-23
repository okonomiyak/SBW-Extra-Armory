package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class EodRobotModel extends GeoModel<EodRobotEntity> {

    private static final ResourceLocation MODEL = new ResourceLocation(SbwArmoryMod.MODID, "geo/eod_robot.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(SbwArmoryMod.MODID, "textures/entity/eod_robot.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(SbwArmoryMod.MODID, "animations/eod_robot.animation.json");

    @Override
    public ResourceLocation getModelResource(EodRobotEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(EodRobotEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(EodRobotEntity animatable) {
        return ANIMATION;
    }

    /** Points the arm, and the camera while someone is looking through it, where the operator looks. */
    @Override
    public void setCustomAnimations(EodRobotEntity animatable, long instanceId, AnimationState<EodRobotEntity> animationState) {
        float rotation = -animatable.getAimYaw(animationState.getPartialTick()) * Mth.DEG_TO_RAD;
        // The baked model is shared between robots, so the turret is set every time.
        getBone("turret").ifPresent(bone -> bone.setRotY(rotation));
        // Unoperated, the idle animation moves the camera.
        if (animatable.getOperatorId() != -1) {
            getBone("camera_yaw").ifPresent(bone -> bone.setRotY(rotation));
        }
    }
}
