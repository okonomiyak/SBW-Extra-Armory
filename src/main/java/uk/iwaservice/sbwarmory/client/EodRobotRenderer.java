package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class EodRobotRenderer extends GeoEntityRenderer<EodRobotEntity> {

    public EodRobotRenderer(EntityRendererProvider.Context context) {
        super(context, new EodRobotModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.5F;
    }

    @Override
    public void preRender(PoseStack poseStack, EodRobotEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        // GeckoLib doesn't turn non-living entities to their yaw. Re-renders reuse the already turned pose.
        if (!isReRender) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, animatable.yRotO, animatable.getYRot())));
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight,
                packedOverlay, red, green, blue, alpha);
    }
}
