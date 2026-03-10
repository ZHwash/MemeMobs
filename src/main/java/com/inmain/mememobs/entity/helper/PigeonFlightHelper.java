package com.inmain.mememobs.entity.helper;


import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 鸽子飞行跟随助手
 * 
 * 飞行跟随模式分为五个阶段：
 * - 阶段 1：原坐标爬升 (climb 动画) - 距离>12D 时延迟 20tick 后爬升至离地 3D
 * - 阶段 2：抛物线上升 (fly 动画) - 从当前坐标到主人半径 1-3D 的随机点，高度 5-15D
 * - 阶段 3：追踪主人 (fly 动画) - 主人移动时保持水平高度追踪
 * - 阶段 4：抛物线下降 (fly 动画至3D后切换climb动画) 
 */
public class PigeonFlightHelper {

    private static final double FOLLOW_DISTANCE_MIN = 3.0D;
    private static final double FOLLOW_DISTANCE_MAX = 12.0D;
    private static final double FLY_SPEED = 0.5D;
    private static final int TAKEOFF_DELAY = 20;
    
    private static final double PHASE1_HEIGHT = 3.0D;
    private static final int PHASE1_MIN_DURATION = 20;
    
    private static final double PHASE2_MIN_HEIGHT = 5.0D;
    private static final double PHASE2_MAX_HEIGHT = 15.0D;
    private static final double PHASE2_LANDING_RANGE_MIN = 1.0D;
    private static final double PHASE2_LANDING_RANGE_MAX = 3.0D;
    
    private static final double PHASE3_MOVE_THRESHOLD = 1.5D;
    private static final int PHASE3_CHECK_INTERVAL = 10;
    
    private static final double PHASE4_TARGET_HEIGHT = 3.0D;
    
    private static final double PHASE5_LANDING_RANGE = 3.0D;
    private static final double GROUND_DETECTION_RANGE = 0.3D;

    /**
     * 更新飞行状态
     */
    public static void updateFlight(PigeonEntity pigeon, Player owner) {
        if (owner == null || !owner.isAlive()) {
            resetFlightState(pigeon);
            return;
        }

        double distance = pigeon.distanceTo(owner);
        double horizontalDistance = Math.sqrt(Math.pow(pigeon.getX() - owner.getX(), 2) + Math.pow(pigeon.getZ() - owner.getZ(), 2));
        double verticalDistance = Math.abs(pigeon.getY() - owner.getY());

        if (distance > 32.0D) {
            PigeonTameHelper.teleportToOwner(pigeon, owner);
            return;
        }

        // 距离>12D 时开始飞行跟随
        if (distance > FOLLOW_DISTANCE_MAX) {
            if (!pigeon.isFlyingToOwner()) {
                pigeon.setFollowDelayTimer(pigeon.getFollowDelayTimer() + 1);
                if (pigeon.getFollowDelayTimer() >= TAKEOFF_DELAY) {
                    startFollowingMode(pigeon, owner);
                }
            } else {
                executeFlightLogic(pigeon, owner);
            }
        } else {
            checkResetFlightState(pigeon);
            checkForceTransitionToFollow(pigeon, owner, distance);
        }
    }

    /**
     * 开始跟随模式时设置飞行状态和动画状态
     */
    private static void startFollowingMode(PigeonEntity pigeon, Player owner) {
        pigeon.setFlyingToOwner(true);
        pigeon.setFlightPhase(1);
        pigeon.setFollowDelayTimer(0);
        pigeon.setPhase1StartTime(pigeon.tickCount);
        pigeon.setClimbing(true);
    }

    /**
     * 执行飞行逻辑时根据阶段设置正确的动画状态
     */
    private static void executeFlightLogic(PigeonEntity pigeon, Player owner) {
        int flightPhase = pigeon.getFlightPhase();
        
        if (flightPhase == 0) {
            pigeon.setFlightPhase(1);
            pigeon.setPhase1StartTime(pigeon.tickCount);
            pigeon.setClimbing(true);
            return;
        }
        
        switch (flightPhase) {
            case 1 -> handlePhase1(pigeon, owner);
            case 2 -> handlePhase2(pigeon, owner);
            case 3 -> handlePhase3(pigeon, owner);
            case 4 -> handlePhase4(pigeon, owner);
            default -> {
                pigeon.setFlightPhase(1);
            }
        }
    }

    /**
     * 检查并重置飞行状态
     */
    private static void checkResetFlightState(PigeonEntity pigeon) {
        if (!pigeon.isFlyingToOwner()) {
            return;
        }
        
        double groundHeight = getGroundHeight(pigeon);
        double currentHeightAboveGround = pigeon.getY() - groundHeight;
        
        boolean shouldReset = false;
        
        if (pigeon.getFlightPhase() == 5 && currentHeightAboveGround < GROUND_DETECTION_RANGE) {
            shouldReset = true;
        } else if (pigeon.getFlightPhase() == 0) {
            shouldReset = true;
        }
        
        if (shouldReset) {
            resetFlightState(pigeon);
        }
    }
    
    /**
     * 检查是否需要从飞行模式强制转换为跟随模式
     */
    private static void checkForceTransitionToFollow(PigeonEntity pigeon, Player owner, double distance) {
        if (!pigeon.isFlyingToOwner()) {
            return;
        }
        
        double groundHeight = getGroundHeight(pigeon);
        double currentHeightAboveGround = pigeon.getY() - groundHeight;
        
        if (currentHeightAboveGround < 0.5D) {
            resetFlightState(pigeon);
        }
    }

    /**
     * 完整重置所有飞行状态
     */
    private static void resetFlightState(PigeonEntity pigeon) {
        pigeon.setFlyingToOwner(false);
        pigeon.setFollowDelayTimer(0);
        pigeon.setFlightPhase(0);
        pigeon.setPhase1StartTime(0);
        
        pigeon.parabolicX = 0;
        pigeon.parabolicPeakHeight = 0;
        pigeon.parabolicTargetZ = 0;
        
        pigeon.setLandingTargetX(0);
        pigeon.setLandingTargetZ(0);
        pigeon.setLastOwnerCheckTick(0);
        pigeon.setLastOwnerX(0);
        pigeon.setLastOwnerZ(0);
    
        pigeon.setClimbing(false);
        pigeon.setFollowing(false);
        pigeon.setWalking(false);
        pigeon.setRunning(false);
    }

    /**
     * 阶段 1：原坐标爬升
     */
    private static void handlePhase1(PigeonEntity pigeon, Player owner) {
        if (pigeon.getPhase1StartTime() == 0) {
            pigeon.setPhase1StartTime(pigeon.tickCount);
        }

        int phase1Elapsed = pigeon.tickCount - pigeon.getPhase1StartTime();
        double groundHeight = getGroundHeight(pigeon);
        double currentHeightAboveGround = pigeon.getY() - groundHeight;
        
        if (!pigeon.isClimbing()) {
            pigeon.setClimbing(true);
        }
        
        double dx = owner.getX() - pigeon.getX();
        double dz = owner.getZ() - pigeon.getZ();
        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        pigeon.setYRot(targetYaw);
        pigeon.yHeadRot = targetYaw;
        pigeon.yBodyRot = targetYaw;
        
        boolean heightReached = currentHeightAboveGround >= PHASE1_HEIGHT;
        boolean durationReached = phase1Elapsed >= PHASE1_MIN_DURATION;
        
        if (heightReached && durationReached) {
            pigeon.setFlightPhase(2);
            pigeon.setClimbing(false);
            initializePhase2(pigeon, owner);
        } else {
            double moveY;
            if (!heightReached) {
                moveY = 0.2;
            } else {
                moveY = 0.05;
            }
            
            pigeon.setDeltaMovement(0, moveY, 0);
        }
    }

    /**
     * 阶段 2→3：保存巡航高度
     */
    private static void handlePhase2(PigeonEntity pigeon, Player owner) {
        double groundHeight = getGroundHeight(pigeon);
        double currentX = pigeon.getX();
        double currentY = pigeon.getY();
        double currentZ = pigeon.getZ();
                
        double peakX = pigeon.parabolicX;
        double peakZ = pigeon.parabolicTargetZ;
        double peakY = pigeon.parabolicPeakHeight;
                
        double targetX = pigeon.getLandingTargetX();
        double targetZ = pigeon.getLandingTargetZ();
            
        double dxToPeak = peakX - currentX;
        double dzToPeak = peakZ - currentZ;
        double horizontalDistanceToPeak = Math.sqrt(dxToPeak * dxToPeak + dzToPeak * dzToPeak);
                
        double heightAboveGround = currentY - groundHeight;
            
        boolean reachedPeakHeight = Math.abs(peakY - currentY) < 0.5D;
        boolean reachedPeakHorizontally = horizontalDistanceToPeak < 0.5D;
                
        if (reachedPeakHeight || reachedPeakHorizontally) {
            pigeon.setFlightPhase(3);
            pigeon.setLastOwnerCheckTick(pigeon.tickCount);
            pigeon.setLastOwnerX(owner.getX());
            pigeon.setLastOwnerZ(owner.getZ());
            return;
        }
            
        double moveSpeed = FLY_SPEED;
            
        double moveX = 0;
        double moveZ = 0;
        if (horizontalDistanceToPeak > 0.01D) {
            moveX = dxToPeak / horizontalDistanceToPeak * moveSpeed;
            moveZ = dzToPeak / horizontalDistanceToPeak * moveSpeed;
        }
            
        double verticalDistance = peakY - currentY;
        double moveY = verticalDistance * 0.12D;
            
        moveY = Math.max(-0.2D, Math.min(0.3D, moveY));
            
        if (moveY < 0.05D) {
            moveY = 0.1D;
        }
        
        double dxToOwner = owner.getX() - pigeon.getX();
        double dzToOwner = owner.getZ() - pigeon.getZ();
        float targetYawToOwner = (float) Math.toDegrees(Math.atan2(dzToOwner, dxToOwner)) - 90.0F;
        pigeon.setYRot(targetYawToOwner);
        pigeon.yHeadRot = targetYawToOwner;
        pigeon.yBodyRot = targetYawToOwner;
            
        pigeon.setDeltaMovement(moveX, moveY, moveZ);
    }

    /**
     * 用三点计算抛物线参数
     */
    private static void initializePhase2(PigeonEntity pigeon, Player owner) {
        selectRandomLandingTarget(pigeon, owner);
        
        double startX = pigeon.getX();
        double startY = pigeon.getY();
        double startZ = pigeon.getZ();
        
        double endX = pigeon.getLandingTargetX();
        double endY = startY;
        double endZ = pigeon.getLandingTargetZ();
        
        double randomPeakHeight = PHASE2_MIN_HEIGHT + 
            pigeon.getRandom().nextDouble() * (PHASE2_MAX_HEIGHT - PHASE2_MIN_HEIGHT);
        
        double midX = (startX + endX) / 2.0;
        double midZ = (startZ + endZ) / 2.0;
        double peakY = startY + randomPeakHeight;
        
        pigeon.parabolicX = midX;
        pigeon.parabolicTargetZ = midZ;
        pigeon.parabolicPeakHeight = peakY;
    }

    /**
     * 保持阶段 2 结束时的水平高度
     */
    private static void handlePhase3(PigeonEntity pigeon, Player owner) {
        double groundHeight = getGroundHeight(pigeon);
        double currentX = pigeon.getX();
        double currentY = pigeon.getY();
        double currentZ = pigeon.getZ();
            
        double cruiseAltitude = pigeon.parabolicPeakHeight;
        
        if (pigeon.getFlightPhase() == 3 && pigeon.tickCount - pigeon.getLastOwnerCheckTick() < PHASE3_CHECK_INTERVAL) {
            double lastOwnerX = pigeon.getLastOwnerX();
            double lastOwnerZ = pigeon.getLastOwnerZ();
                
            double ownerMoveDistance = Math.sqrt(
                Math.pow(owner.getX() - lastOwnerX, 2) +
                Math.pow(owner.getZ() - lastOwnerZ, 2)
            );
                
            if (ownerMoveDistance <= PHASE3_MOVE_THRESHOLD) {
                pigeon.setFlightPhase(4);
                return;
            }
        }
            
        if (pigeon.tickCount - pigeon.getLastOwnerCheckTick() >= PHASE3_CHECK_INTERVAL) {
            double lastOwnerX = pigeon.getLastOwnerX();
            double lastOwnerZ = pigeon.getLastOwnerZ();
                
            double ownerMoveDistance = Math.sqrt(
                Math.pow(owner.getX() - lastOwnerX, 2) +
                Math.pow(owner.getZ() - lastOwnerZ, 2)
            );
                
            if (ownerMoveDistance > PHASE3_MOVE_THRESHOLD) {
                updateHorizontalTrackingPosition(pigeon, owner);
            } else {
                pigeon.setFlightPhase(4);
                return;
            }
                
            pigeon.setLastOwnerCheckTick(pigeon.tickCount);
            pigeon.setLastOwnerX(owner.getX());
            pigeon.setLastOwnerZ(owner.getZ());
        }
            
        double targetX = pigeon.getLandingTargetX();
        double targetZ = pigeon.getLandingTargetZ();
            
        double dx = targetX - currentX;
        double dz = targetZ - currentZ;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            
        double moveX = 0;
        double moveZ = 0;
        if (horizontalDistance > 0.01D) {
            moveX = dx / horizontalDistance * FLY_SPEED;
            moveZ = dz / horizontalDistance * FLY_SPEED;
        }
        
        double dxToOwner = owner.getX() - pigeon.getX();
        double dzToOwner = owner.getZ() - pigeon.getZ();
        float targetYawToOwner = (float) Math.toDegrees(Math.atan2(dzToOwner, dxToOwner)) - 90.0F;
        pigeon.setYRot(targetYawToOwner);
        pigeon.yHeadRot = targetYawToOwner;
        pigeon.yBodyRot = targetYawToOwner;
        
        double verticalError = cruiseAltitude - currentY;
        double moveY = verticalError * 0.15D;
            
        moveY = Math.max(-0.15D, Math.min(0.15D, moveY));
            
        pigeon.setDeltaMovement(moveX, moveY, moveZ);
    }

    /**
     * 更新水平追踪位置
     */
    private static void updateHorizontalTrackingPosition(PigeonEntity pigeon, Player owner) {
        double relativeX = pigeon.getX() - owner.getX();
        double relativeZ = pigeon.getZ() - owner.getZ();
        
        double newTargetX = owner.getX() + relativeX;
        double newTargetZ = owner.getZ() + relativeZ;
        
        pigeon.setLandingTargetX(newTargetX);
        pigeon.setLandingTargetZ(newTargetZ);
    }
    /**
     * 阶段 4：抛物线下降
     */
    private static void handlePhase4(PigeonEntity pigeon, Player owner) {
        double groundHeight = getGroundHeight(pigeon);
        double currentY = pigeon.getY();
        double heightAboveGround = currentY - groundHeight;

        double targetX = pigeon.getLandingTargetX();
        double targetZ = pigeon.getLandingTargetZ();

        double dx = targetX - pigeon.getX();
        double dz = targetZ - pigeon.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        
        if (heightAboveGround < 0.5D) {
            resetFlightState(pigeon);
            return;
        }

        double moveY = (heightAboveGround > 2.0D) ? -0.1D : -0.05D;

        double moveX = 0;
        double moveZ = 0;
        if (horizontalDistance > 0.01D) {
            moveX = dx / horizontalDistance * FLY_SPEED;
            moveZ = dz / horizontalDistance * FLY_SPEED;
        }
        
        double dxToOwner = owner.getX() - pigeon.getX();
        double dzToOwner = owner.getZ() - pigeon.getZ();
        float targetYawToOwner = (float) Math.toDegrees(Math.atan2(dzToOwner, dxToOwner)) - 90.0F;
        pigeon.setYRot(targetYawToOwner);
        pigeon.yHeadRot = targetYawToOwner;
        pigeon.yBodyRot = targetYawToOwner;

        pigeon.setDeltaMovement(moveX, moveY, moveZ);
    }

    /**
     * 选择随机降落目标点
     */
    private static void selectRandomLandingTarget(PigeonEntity pigeon, Player owner) {
        double randomRange = PHASE2_LANDING_RANGE_MIN + 
            pigeon.getRandom().nextDouble() * (PHASE2_LANDING_RANGE_MAX - PHASE2_LANDING_RANGE_MIN);
        double randomAngle = pigeon.getRandom().nextDouble() * Math.PI * 2;
                double targetX = owner.getX() + Math.cos(randomAngle) * randomRange;
        double targetZ = owner.getZ() + Math.sin(randomAngle) * randomRange;
                pigeon.setLandingTargetX(targetX);
        pigeon.setLandingTargetZ(targetZ);
        pigeon.parabolicTargetZ = targetZ;
    }

    /**
     * 获取地面高度
     */
    private static double getGroundHeight(PigeonEntity pigeon) {
        return PigeonMovementHelper.getGroundHeight(pigeon);
    }
}
