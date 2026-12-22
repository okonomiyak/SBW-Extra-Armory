package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.entity.Rkg3GrenadeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Points the grenade's head along its flight path and hides the chute until it opens (the model rests
 * with the chute open). GeckoLib's default entityCutoutNoCull draws both sides of the cut-out cloth.
 */
public class Rkg3GrenadeEntityRenderer extends GeoEntityRenderer<Rkg3GrenadeEntity> {

    public Rkg3GrenadeEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new Rkg3GrenadeEntityModel());
    }

    @Override
    public void preRender(PoseStack poseStack, Rkg3GrenadeEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        model.getBone("chute").ifPresent(chute -> chute.setHidden(!animatable.isChuteOpen()));

        // The head is at -Z in the model, which GeckoLib's own 180-degree turn makes +Z here.
        Vec3 heading = animatable.getHeading(partialTick);
        if (!isReRender && heading.lengthSqr() > 1.0E-6) {
            poseStack.mulPose(Axis.YP.rotation((float) Math.atan2(heading.x, heading.z)));
            poseStack.mulPose(Axis.XP.rotation((float) -Math.atan2(heading.y, heading.horizontalDistance())));
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick,
                packedLight, packedOverlay, red, green, blue, alpha);
    }
}
