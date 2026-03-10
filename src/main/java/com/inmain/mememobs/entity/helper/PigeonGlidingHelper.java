package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.world.phys.Vec3;

/**
 * 鸽子缓降系统助手
 * 处理所有与缓降/坠落相关的逻辑
 */
public class PigeonGlidingHelper {
    
    private static final double GLIDE_FALL_SPEED = 0.2D;
    
    /**
     * 应用缓降效果
     */
    public static void applyGliding(PigeonEntity pigeon) {
        boolean isFalling = !pigeon.onGround() && 
                           pigeon.getDeltaMovement().y < 0 && 
                           !pigeon.isInWaterOrBubble();

        if (isFalling) {
            Vec3 motion = pigeon.getDeltaMovement();
            if (motion.y < -GLIDE_FALL_SPEED) {
                pigeon.setDeltaMovement(motion.x, -GLIDE_FALL_SPEED, motion.z);
            }
        }
    }
}
