package com.inmain.mememobs.entity.client;
import com.inmain.mememobs.entity.custom.GiantPigeonEntity;
import com.inmain.mememobs.util.Constants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public class GiantPigeonRenderer extends GeoEntityRenderer<GiantPigeonEntity> {
    public GiantPigeonRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GiantPigeonModel());
        this.shadowRadius = Constants.SHADOW_RADIUS_DEFAULT * 10.0F;
    }
    @Override
    public void render(GiantPigeonEntity entity, float entityYaw, float partialTick, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(100.0F, 100.0F, 100.0F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}

