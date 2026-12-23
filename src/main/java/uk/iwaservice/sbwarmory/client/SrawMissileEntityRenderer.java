package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.ModRegistry;
import uk.iwaservice.sbwarmory.entity.SrawMissileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the ammo item's own model (nose toward -Z) along the flight direction, instead of SBW's default 40mm grenade. */
public class SrawMissileEntityRenderer extends EntityRenderer<SrawMissileEntity> {

    private static final float SCALE = 0.6f;

    private final ItemRenderer itemRenderer;
    private final ItemStack stack = new ItemStack(ModRegistry.SRAW_MISSILE_ITEM.get());

    public SrawMissileEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SrawMissileEntity missile, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0, missile.getBbHeight() / 2, 0);
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, missile.yRotO, missile.getYRot()) + 180f));
        poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTick, missile.xRotO, missile.getXRot())));
        poseStack.scale(SCALE, SCALE, SCALE);
        itemRenderer.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, missile.level(), missile.getId());
        poseStack.popPose();
        super.render(missile, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SrawMissileEntity missile) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
