package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.item.GasTorchItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class GasTorchItemRenderer extends GeoItemRenderer<GasTorchItem> {

    private static final int FLAME_FRAMES = 8;

    public GasTorchItemRenderer() {
        super(new GasTorchItemModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void preRender(PoseStack poseStack, GasTorchItem animatable, BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        // All frames are visible in the model, and the baked model is shared, so set every one each time.
        int frame = flameFrame();
        for (int i = 0; i < FLAME_FRAMES; i++) {
            boolean hidden = i != frame;
            getGeoModel().getBone("flame_" + i).ifPresent(bone -> bone.setHidden(hidden));
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight,
                packedOverlay, red, green, blue, alpha);
    }

    /** The flame frame to show, or -1 if nobody is using the stack being drawn. */
    private int flameFrame() {
        Minecraft mc = Minecraft.getInstance();
        ItemStack stack = getCurrentItemStack();
        if (mc.level == null || stack == null) {
            return -1;
        }
        for (Player player : mc.level.players()) {
            if (player.isUsingItem()
                    && (player.getUseItem() == stack || ItemStack.isSameItemSameTags(player.getUseItem(), stack))) {
                return (int) (mc.level.getGameTime() % FLAME_FRAMES);
            }
        }
        return -1;
    }
}
