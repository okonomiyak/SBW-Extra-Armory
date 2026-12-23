package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.entity.StunGrenadeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** A drum wound with copper coils. In flight: no pin or lever. Static, so the (empty) smoke cluster animation file is reused. */
public class StunGrenadeEntityModel extends GeoModel<StunGrenadeEntity> {

    private static final ResourceLocation MODEL = new ResourceLocation(SbwArmoryMod.MODID, "geo/stun_grenade_thrown.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(SbwArmoryMod.MODID, "textures/item/stun_grenade.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(SbwArmoryMod.MODID, "animations/smoke_cluster_grenade.animation.json");

    @Override
    public ResourceLocation getModelResource(StunGrenadeEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(StunGrenadeEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(StunGrenadeEntity animatable) {
        return ANIMATION;
    }
}
