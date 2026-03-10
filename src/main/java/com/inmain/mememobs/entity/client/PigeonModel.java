package com.inmain.mememobs.entity.client;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
public class PigeonModel extends GeoModel<PigeonEntity> {
    @Override
    @Deprecated
    public ResourceLocation getTextureResource(PigeonEntity animatable) {
        return getTextureLocation(animatable);
    }
    @Override
    @Deprecated
    public ResourceLocation getModelResource(PigeonEntity animatable) {
        return getModelLocation(animatable);
    }
    public ResourceLocation getModelLocation(PigeonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "geo/pigeon.geo.json");
    }
    public ResourceLocation getTextureLocation(PigeonEntity animatable) {
        PigeonColor color = null;
        try {
            color = animatable.getColor();
        } catch (Exception e) {
            color = PigeonColor.BLUE;
        }
        if (color == null) {
            color = PigeonColor.BLUE;
        }
        if (animatable.isTamed()) {
            return switch (color) {
                case BLUE -> ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_blue_tamed.png");
                case RED -> ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_red_tamed.png");
                case CHICK -> ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_chick_tamed.png");
                case CHICKEN -> ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_chicken_tamed.png");
            };
        }
        return color.getTexture();
    }
    public ResourceLocation getLegBandTextureLocation(PigeonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "textures/entity/pigeon_leg_band.png");
    }
    @Override
    public ResourceLocation getAnimationResource(PigeonEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "animations/pigeon.animation.json");
    }
    @Override
    public void setCustomAnimations(PigeonEntity animatable, long instanceId, AnimationState<PigeonEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        applyHeadRotation(animatable, animationState);
    }
    private void applyHeadRotation(PigeonEntity animatable, AnimationState<PigeonEntity> animationState) {
        var headBone = this.getAnimationProcessor().getBone("head_neck_root");
        var bodyBone = this.getAnimationProcessor().getBone("body_group");
        var legBone = this.getAnimationProcessor().getBone("leg");
        if (headBone == null) return;
        float headYaw = animatable.yHeadRot - animatable.yBodyRot;
        float headPitch = animatable.getXRot();
        while (headYaw < -180f) {
            headYaw += 360f;
        }
        while (headYaw > 180f) {
            headYaw -= 360f;
        }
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
                float currentBodyRot = bodyBone.getRotY();
                float targetBodyOffset = smoothHeadYaw * 0.05f;
                float targetBodyRot = targetBodyOffset;
                bodyBone.setRotY(lerp(currentBodyRot, targetBodyRot, 0.15f));
            }
            if (legBone != null && bodyBone != null) {
                legBone.setRotY(bodyBone.getRotY());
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

