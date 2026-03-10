package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.entity.custom.PigeonEntity;
public class PigeonMovementHelper {
    private static final double WALK_SPEED_THRESHOLD = 0.05D;
    private static final double RUN_SPEED_THRESHOLD = 0.15D;
    private static final int MOVE_STATE_CHECK_INTERVAL = 5;
    public static void clearAllMoveStates(PigeonEntity pigeon) {
        pigeon.setFollowing(false);
        pigeon.setWalking(false);
        pigeon.setRunning(false);
        pigeon.setClimbing(false);
    }
    public static void updateMoveAnimationState(PigeonEntity pigeon, boolean isFollowingCorn, net.minecraft.world.entity.player.Player nearestPlayer) {
        if (pigeon.isDancing()) {
            clearAllMoveStates(pigeon);
            return;
        }
        if (isFollowingCorn && nearestPlayer != null) {
            handleFollowingCornMovement(pigeon, nearestPlayer);
        } else {
            handleNormalMovement(pigeon);
        }
    }
    private static void handleFollowingCornMovement(PigeonEntity pigeon, net.minecraft.world.entity.player.Player nearestPlayer) {
        if (pigeon.hasReachedTarget(nearestPlayer)) {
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

