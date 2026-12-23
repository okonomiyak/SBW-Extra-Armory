package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.item.GasTorchItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GasTorchItemModel extends GeoModel<GasTorchItem> {

    private static final ResourceLocation MODEL = new ResourceLocation(SbwArmoryMod.MODID, "geo/gas_torch.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(SbwArmoryMod.MODID, "textures/item/gas_torch.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(SbwArmoryMod.MODID, "animations/gas_torch.animation.json");

    @Override
    public ResourceLocation getModelResource(GasTorchItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(GasTorchItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(GasTorchItem animatable) {
        return ANIMATION;
    }
}
