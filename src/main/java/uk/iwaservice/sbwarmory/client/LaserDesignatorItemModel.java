package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.item.ArtilleryDesignatorItem;
import uk.iwaservice.sbwarmory.item.BeastMissileDesignatorItem;
import uk.iwaservice.sbwarmory.item.LaserDesignatorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LaserDesignatorItemModel extends GeoModel<LaserDesignatorItem> {

    private static final ResourceLocation MODEL = new ResourceLocation(SbwArmoryMod.MODID, "geo/soflam.geo.json");
    // Same model and UV layout for every variant, only the texture differs.
    private static final ResourceLocation MISSILE_TEXTURE = new ResourceLocation(SbwArmoryMod.MODID, "textures/item/soflam_missile.png");
    private static final ResourceLocation ARTILLERY_TEXTURE = new ResourceLocation(SbwArmoryMod.MODID, "textures/item/soflam_artillery.png");
    private static final ResourceLocation BEAST_TEXTURE = new ResourceLocation(SbwArmoryMod.MODID, "textures/item/soflam_beast.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(SbwArmoryMod.MODID, "animations/soflam.animation.json");

    @Override
    public ResourceLocation getModelResource(LaserDesignatorItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(LaserDesignatorItem animatable) {
        if (animatable instanceof ArtilleryDesignatorItem) {
            return ARTILLERY_TEXTURE;
        }
        return animatable instanceof BeastMissileDesignatorItem ? BEAST_TEXTURE : MISSILE_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(LaserDesignatorItem animatable) {
        return ANIMATION;
    }
}
