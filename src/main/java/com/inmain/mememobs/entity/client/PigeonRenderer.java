package com.inmain.mememobs.entity.client;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.util.Constants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
public class PigeonRenderer extends GeoEntityRenderer<PigeonEntity> {
    public PigeonRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new PigeonModel());
        this.shadowRadius = Constants.SHADOW_RADIUS_DEFAULT;
    }
    @Override
    public void render(PigeonEntity entity, float entityYaw, float partialTick, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float scale = getEntityScale(entity);
        poseStack.scale(scale, scale, scale);
        
        // 在舞蹈或坐下时禁用阴影投射，防止腿部穿模
        if (entity.isDancing() || entity.isSitting()) {
            this.shadowRadius = 0.0F;
        } else {
            this.shadowRadius = getShadowRadius(entity);
        }
        
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
    private float getEntityScale(PigeonEntity entity) {
        PigeonColor color = entity.getColor();
        if (color == null) {
            color = PigeonColor.BLUE;
        }
        if (color == PigeonColor.CHICK) {
            return Constants.RENDER_SCALE_DEFAULT * 0.5F;
        }
        if (entity.isBaby()) {
            return Constants.RENDER_SCALE_BABY;
        } else {
            return Constants.RENDER_SCALE_DEFAULT;
        }
    }
    @Override
    public ResourceLocation getTextureLocation(PigeonEntity animatable) {
        PigeonColor color = animatable.getColor();
        if (color == null) {
            color = PigeonColor.BLUE;
        }
        if (animatable.isTamed()) {
            return color.getTamedTexture();
        }
        return color.getTexture();
    }
    
    @Override
    protected float getShadowRadius(PigeonEntity entity) {
        PigeonColor color = entity.getColor();
        if (color == PigeonColor.CHICK) {
            return Constants.SHADOW_RADIUS_DEFAULT * 0.5F;
        }
        return entity.isBaby() ? Constants.SHADOW_RADIUS_BABY : Constants.SHADOW_RADIUS_DEFAULT;
    }
}

