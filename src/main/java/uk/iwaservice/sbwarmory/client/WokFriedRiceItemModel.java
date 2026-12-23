package uk.iwaservice.sbwarmory.client;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.item.WokFriedRiceItem;

public class WokFriedRiceItemModel extends GeoModel<WokFriedRiceItem> {

    private static final ResourceLocation MODEL = new ResourceLocation(SbwArmoryMod.MODID, "geo/wok_fried_rice.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(SbwArmoryMod.MODID, "textures/item/wok.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(SbwArmoryMod.MODID, "animations/wok_fried_rice.animation.json");

    @Override
    public ResourceLocation getModelResource(WokFriedRiceItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(WokFriedRiceItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(WokFriedRiceItem animatable) {
        return ANIMATION;
    }
}
