package com.inmain.mememobs.entity.client;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.custom.GiantPigeonEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
public class GiantPigeonModel extends GeoModel<GiantPigeonEntity> {
    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getModelResource(GiantPigeonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "geo/pigeon.geo.json");
    }
    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureResource(GiantPigeonEntity animatable) {
        return animatable.getColor().getTexture();
    }
    @Override
    public ResourceLocation getAnimationResource(GiantPigeonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "animations/pigeon.animation.json");
    }
    @Override
    public void setCustomAnimations(GiantPigeonEntity animatable, long instanceId, AnimationState<GiantPigeonEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        applyHeadRotation(animatable, animationState);
    }
    private void applyHeadRotation(GiantPigeonEntity animatable, AnimationState<GiantPigeonEntity> animationState) {
        var headBone = this.getAnimationProcessor().getBone("head_neck_root");
        var bodyBone = this.getAnimationProcessor().getBone("body_group");
        var legBone = this.getAnimationProcessor().getBone("leg");
        if (headBone != null) {
            float headYaw = animatable.yHeadRot - animatable.yBodyRot;
            float headPitch = animatable.getXRot();
            boolean isObserving = Math.abs(headYaw) > 1.0f || Math.abs(headPitch) > 1.0f;
            headYaw = clamp(headYaw, -45f, 45f);
            headPitch = clamp(headPitch, -30f, 30f);
            float headYawDeg = headYaw * ((float)Math.PI / 180f);
            float headPitchDeg = headPitch * ((float)Math.PI / 180f);
            if (isObserving) {
                float smoothHeadYaw = lerp(headBone.getRotY(), headYawDeg, 0.6f);
                float smoothHeadPitch = lerp(headBone.getRotX(), headPitchDeg, 0.6f);
                headBone.setRotX(smoothHeadPitch);
                headBone.setRotY(smoothHeadYaw);
                if (bodyBone != null) {
                    float targetBodyYaw = bodyBone.getRotY() + smoothHeadYaw * 0.05f;
                    bodyBone.setRotY(lerp(bodyBone.getRotY(), targetBodyYaw, 0.15f));
                }
                if (legBone != null && bodyBone != null) {
                    legBone.setRotY(bodyBone.getRotY());
                }
            }
        }
    }
    private float lerp(float current, float target, float factor) {
        return current + (target - current) * factor;
    }
    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}

