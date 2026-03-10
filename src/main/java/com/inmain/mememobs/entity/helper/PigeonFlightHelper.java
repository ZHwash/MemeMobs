package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
public class PigeonFlightHelper {
    private static final double FOLLOW_DISTANCE_MIN = 3.0D;
    private static final double FOLLOW_DISTANCE_MAX = 12.0D;
    private static final double FLY_SPEED = 0.3D;
    private static final double TAKEOFF_HEIGHT = 3.0D;
    private static final int TAKEOFF_DELAY = 10;
    public static void updateFlight(PigeonEntity pigeon, Player owner) {
        if (owner == null || !owner.isAlive()) {
            resetFlightState(pigeon);
            return;
        }
        double distance = pigeon.distanceTo(owner);
        if (distance > 32.0D) {
            pigeon.tryToTeleportToOwner();
            return;
        }
        if (distance > FOLLOW_DISTANCE_MAX) {
            if (!pigeon.isFlyingToOwner()) {
                pigeon.setFollowDelayTimer(pigeon.getFollowDelayTimer() + 1);
                if (pigeon.getFollowDelayTimer() >= TAKEOFF_DELAY) {
                    pigeon.setFlyingToOwner(true);
                    pigeon.setFlightPhase(1);
                    pigeon.setFollowDelayTimer(0);
                }
            } else {
                if (pigeon.getFlightPhase() == 0) {
                    pigeon.setFlightPhase(1);
                }
                flyTowardsOwner(pigeon, owner);
            }
        } else {
            if (pigeon.isFlyingToOwner()) {
                pigeon.setFlyingToOwner(false);
            }
            pigeon.setFollowDelayTimer(0);
            pigeon.setFlightPhase(0);
        }
    }
    private static void resetFlightState(PigeonEntity pigeon) {
        if (pigeon.isFlyingToOwner()) {
            pigeon.setFlyingToOwner(false);
        }
        pigeon.setFollowDelayTimer(0);
        pigeon.setFlightPhase(0);
    }
    private static void flyTowardsOwner(PigeonEntity pigeon, Player owner) {
        double dx = owner.getX() - pigeon.getX();
        double dz = owner.getZ() - pigeon.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (pigeon.getFlightPhase() == 1) {
            handleClimbPhase(pigeon, owner, dx, dz, horizontalDistance);
            return;
        }
        if (pigeon.getFlightPhase() == 2) {
            handleParabolicPhase(pigeon, owner, dx, dz, horizontalDistance);
            return;
        }
        if (pigeon.getFlightPhase() == 3) {
            handleLandingPhase(pigeon, owner, dx, dz, horizontalDistance);
            return;
        }
        if (horizontalDistance < FOLLOW_DISTANCE_MIN && pigeon.getFlightPhase() == 3) {
            pigeon.setFlyingToOwner(false);
            pigeon.setFlightPhase(0);
            pigeon.setFollowDelayTimer(0);
        }
    }
    private static void handleClimbPhase(PigeonEntity pigeon, Player owner, double dx, double dz, double horizontalDistance) {
        if (!pigeon.level().isClientSide && pigeon.getFlightPhase() == 1) {
            double currentHeight = pigeon.getY() - owner.getY();
            if (currentHeight < 0.5D || pigeon.onGround()) {
                pigeon.triggerAnim("pigeon_controller", "climb");
            }
        }
        pigeon.getLookControl().setLookAt(owner);
        pigeon.yHeadRot = pigeon.getYRot();
        pigeon.yBodyRot = pigeon.getYRot();
        double targetHeight = TAKEOFF_HEIGHT;
        double currentHeight = pigeon.getY() - owner.getY();
        if (currentHeight < targetHeight) {
            pigeon.setDeltaMovement(
                dx / horizontalDistance * FLY_SPEED * 0.5,
                0.15D,
                dz / horizontalDistance * FLY_SPEED * 0.5
            );
        } else {
            pigeon.setFlightPhase(2);
            initializeParabolicFlight(pigeon, owner, horizontalDistance);
        }
    }
    private static void initializeParabolicFlight(PigeonEntity pigeon, Player owner, double totalDistance) {
        double randomRange = 5.0D;
        double randomFactor = pigeon.getRandom().nextDouble();
        double targetDistanceFromOwner = randomRange * randomFactor;
        double x = Math.max(0, (totalDistance - targetDistanceFromOwner) / 2.0);
        double peakHeightOffset = -(1.0 / 16.0) * x * x;
        pigeon.parabolicX = x;
        pigeon.parabolicPeakHeight = owner.getY() + TAKEOFF_HEIGHT + Math.abs(peakHeightOffset);
        pigeon.parabolicTargetX = targetDistanceFromOwner;
    }
    private static void handleParabolicPhase(PigeonEntity pigeon, Player owner, double dx, double dz, double horizontalDistance) {
        if (!pigeon.level().isClientSide && pigeon.getFlightPhase() == 2) {
            if (pigeon.parabolicPeakHeight == 0 || Math.abs(pigeon.getY() - owner.getY() - TAKEOFF_HEIGHT) < 0.5D) {
                pigeon.triggerAnim("pigeon_controller", "fly");
            }
        }
        pigeon.getLookControl().setLookAt(owner);
        pigeon.yHeadRot = pigeon.getYRot();
        pigeon.yBodyRot = pigeon.getYRot();
        double currentHeight = pigeon.getY() - owner.getY();
        double targetHeight = pigeon.parabolicPeakHeight - owner.getY();
        if (currentHeight < targetHeight) {
            double dy = targetHeight - currentHeight;
            double totalDist = Math.sqrt(horizontalDistance * horizontalDistance + dy * dy);
            pigeon.setDeltaMovement(
                dx / totalDist * FLY_SPEED,
                dy / totalDist * FLY_SPEED,
                dz / totalDist * FLY_SPEED
            );
            if (Math.abs(currentHeight - targetHeight) < 0.5D) {
                pigeon.setFlightPhase(3);
            }
        } else {
            pigeon.setFlightPhase(3);
        }
    }
    private static void handleLandingPhase(PigeonEntity pigeon, Player owner, double dx, double dz, double horizontalDistance) {
        if (!pigeon.level().isClientSide && pigeon.getFlightPhase() == 3) {
            double currentHeight = pigeon.getY() - owner.getY();
            if (currentHeight > 1.0D) {
                pigeon.triggerAnim("pigeon_controller", "climb");
            }
        }
        pigeon.getLookControl().setLookAt(owner);
        pigeon.yHeadRot = pigeon.getYRot();
        pigeon.yBodyRot = pigeon.getYRot();
        double currentHeight = pigeon.getY() - owner.getY();
        double landDistance = 5.0D;
        if (horizontalDistance > landDistance || currentHeight > 0.5D) {
            double speedFactor = horizontalDistance > landDistance ? 0.3 : 0.2;
            pigeon.setDeltaMovement(
                dx / horizontalDistance * FLY_SPEED * speedFactor,
                -0.1D,
                dz / horizontalDistance * FLY_SPEED * speedFactor
            );
        } else {
            if (pigeon.onGround()) {
                pigeon.setFlyingToOwner(false);
                pigeon.setFlightPhase(0);
                pigeon.setFollowDelayTimer(0);
            }
        }
    }
}

