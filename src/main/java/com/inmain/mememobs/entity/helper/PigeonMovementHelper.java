package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.core.BlockPos;

/**
 * 鸽子移动动画助手
 * 处理所有与移动动画状态相关的逻辑
 */
public class PigeonMovementHelper {
    
    private static final double WALK_SPEED_THRESHOLD = 0.05D;
    private static final double RUN_SPEED_THRESHOLD = 0.15D;
    private static final int MOVE_STATE_CHECK_INTERVAL = 5;
    
    /**
     * 获取地面高度（用于飞行和动画计算）
     */
    public static double getGroundHeight(PigeonEntity pigeon) {
        var level = pigeon.level();
        var pos = pigeon.blockPosition();
        for (int y = pos.getY(); y >= pos.getY() - 20; y--) {
            var checkPos = new BlockPos(pos.getX(), y, pos.getZ());
            var blockState = level.getBlockState(checkPos);
            if (!blockState.isAir() &&
                    blockState.getCollisionShape(level, checkPos) != net.minecraft.world.phys.shapes.Shapes.empty()) {

                double blockTopY = blockState.getCollisionShape(level, checkPos).bounds().maxY;
                return y + blockTopY;
            }
        }

        return pigeon.getY();
    }
    
    /**
     * 清除所有移动状态
     */
    public static void clearAllMoveStates(PigeonEntity pigeon) {
        pigeon.setFollowing(false);
        pigeon.setWalking(false);
        pigeon.setRunning(false);
        pigeon.setClimbing(false);
    }
    
    /**
     * 更新移动动画状态
     */
    public static void updateMoveAnimationState(PigeonEntity pigeon) {
        if (pigeon.isDancing()) {
            clearAllMoveStates(pigeon);
            return;
        }
        
        boolean isFollowingCorn = pigeon.isFollowingCorn();
        
        if (isFollowingCorn) {
            handleFollowingCornMovement(pigeon);
        } else {
            handleNormalMovement(pigeon);
        }
    }
    
    /**
     * 处理跟随玉米的移动
     */
    private static void handleFollowingCornMovement(PigeonEntity pigeon) {
        if (pigeon.hasReachedTarget()) {
            clearAllMoveStates(pigeon);
        } else {
            double verticalSpeed = Math.abs(pigeon.getDeltaMovement().y);
            boolean isClimbingState = verticalSpeed > 0.05D && !pigeon.onGround();

            pigeon.setFollowing(true);
            pigeon.setClimbing(isClimbingState);
            pigeon.setWalking(false);
            pigeon.setRunning(false);
        }
    }
    
    /**
     * 处理正常移动
     */
    private static void handleNormalMovement(PigeonEntity pigeon) {
        pigeon.setFollowing(false);
        
        double speed = pigeon.getDeltaMovement().horizontalDistance();
        
        double verticalSpeed = Math.abs(pigeon.getDeltaMovement().y);
        boolean isClimbingState = verticalSpeed > 0.05D && !pigeon.onGround();
        
        if (isClimbingState) {
            pigeon.setClimbing(true);
            pigeon.setWalking(false);
            pigeon.setRunning(false);
        } else {
            pigeon.setClimbing(false);
            
            if (speed < WALK_SPEED_THRESHOLD) {
                pigeon.setWalking(false);
                pigeon.setRunning(false);
            } else if (speed < RUN_SPEED_THRESHOLD) {
                pigeon.setWalking(true);
                pigeon.setRunning(false);
            } else {
                pigeon.setWalking(false);
                pigeon.setRunning(true);
            }
        }
    }
}
