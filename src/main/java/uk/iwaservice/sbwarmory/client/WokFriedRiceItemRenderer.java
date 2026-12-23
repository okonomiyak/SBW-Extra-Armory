package uk.iwaservice.sbwarmory.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import uk.iwaservice.sbwarmory.item.WokFriedRiceItem;

/** Draws the held wok; the flames and sparks stay at full brightness in the dark. */
public class WokFriedRiceItemRenderer extends GeoItemRenderer<WokFriedRiceItem> {

    public WokFriedRiceItemRenderer() {
        super(new WokFriedRiceItemModel());
    }

    @Override
    public void renderRecursively(PoseStack poseStack, WokFriedRiceItem animatable, GeoBone bone, RenderType renderType,
                                  MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick,
                                  int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        String name = bone.getName();
        // Child bones inherit the light passed down here, so the two flame group bones cover every flame frame.
        int light = name.startsWith("fire_") || name.startsWith("spark_") ? LightTexture.FULL_BRIGHT : packedLight;
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick,
                light, packedOverlay, red, green, blue, alpha);
    }
}
