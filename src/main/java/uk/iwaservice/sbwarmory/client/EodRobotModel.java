package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import net.minecraft.resources.ResourceLocation;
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
}
