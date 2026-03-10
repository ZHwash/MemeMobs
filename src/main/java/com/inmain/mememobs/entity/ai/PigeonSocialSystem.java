package com.inmain.mememobs.entity.ai;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.helper.PigeonAIBehaviorHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
public class PigeonSocialSystem {
    public static final double SOCIAL_DETECTION_RANGE = 12.0D;
    public static final double MIN_FOLLOW_DISTANCE = 2.0D;
    public static final double MAX_FOLLOW_DISTANCE = 8.0D;
    public static final double GATHERING_THRESHOLD = 10.0D;
    public static final double SPEED_MATCH_FACTOR = 0.8D;
    public static final double ALIGNMENT_FACTOR = 0.6D;
    public static final double FIELD_OF_VIEW = 120.0D;
    public static final double SOCIAL_WEIGHT = 0.7D;
    public static List<PigeonEntity> detectNearbyCompanions(PigeonEntity pigeon) {
        if (pigeon.level().isClientSide()) {
            return List.of();
        }
        AABB searchBox = new AABB(
            pigeon.getX() - SOCIAL_DETECTION_RANGE,
            pigeon.getY() - 4,
            pigeon.getZ() - SOCIAL_DETECTION_RANGE,
            pigeon.getX() + SOCIAL_DETECTION_RANGE,
            pigeon.getY() + 4,
            pigeon.getZ() + SOCIAL_DETECTION_RANGE
        );
        List<PigeonEntity> nearbyPigeons = pigeon.level().getEntitiesOfClass(
            PigeonEntity.class,
            searchBox,
            p -> p != pigeon && p.isAlive() && !p.isBaby()
        );
        return nearbyPigeons.stream()
            .filter(companion -> isInFieldOfView(pigeon, companion))
            .toList();
    }
    private static boolean isInFieldOfView(PigeonEntity pigeon, LivingEntity target) {
        double dx = target.getX() - pigeon.getX();
        double dy = target.getEyeY() - pigeon.getEyeY();
        double dz = target.getZ() - pigeon.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDistance < 0.5D || horizontalDistance > SOCIAL_DETECTION_RANGE) {
            return false;
        }
        float yawRadians = Mth.DEG_TO_RAD * pigeon.yBodyRot;
        double lookX = -Mth.sin(yawRadians);
        double lookZ = Mth.cos(yawRadians);
        double toTargetX = dx / horizontalDistance;
        double toTargetZ = dz / horizontalDistance;
        double dotProduct = lookX * toTargetX + lookZ * toTargetZ;
        double angleToTarget = Math.acos(dotProduct) * Mth.RAD_TO_DEG;
        return angleToTarget < FIELD_OF_VIEW / 2.0D;
    }
    public static Optional<PigeonEntity> selectFollowTarget(PigeonEntity pigeon, List<PigeonEntity> companions) {
        if (companions.isEmpty()) {
            return Optional.empty();
        }
        Optional<PigeonEntity> leadPigeon = companions.stream()
            .filter(PigeonEntity::isDancing)
            .min(Comparator.comparingDouble(pigeon::distanceToSqr));
        if (leadPigeon.isPresent()) {
            return leadPigeon;
        }
        return companions.stream()
            .min(Comparator.comparingDouble(pigeon::distanceToSqr));
    }
    public static double[] calculateFollowMovement(PigeonEntity pigeon, PigeonEntity target) {
        double dx = target.getX() - pigeon.getX();
        double dy = target.getY() - pigeon.getY();
        double dz = target.getZ() - pigeon.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < MIN_FOLLOW_DISTANCE) {
            double pushFactor = (MIN_FOLLOW_DISTANCE - distance) / MIN_FOLLOW_DISTANCE;
            return new double[] {
                -dx / distance * pushFactor * 0.5D,
                0.0D,
                -dz / distance * pushFactor * 0.5D
            };
        }
        if (distance <= MAX_FOLLOW_DISTANCE) {
            double targetSpeedX = target.getDeltaMovement().x * SPEED_MATCH_FACTOR;
            double targetSpeedZ = target.getDeltaMovement().z * SPEED_MATCH_FACTOR;
            return new double[] {
                targetSpeedX,
                0.0D,
                targetSpeedZ
            };
        }
        double pullFactor = (distance - MAX_FOLLOW_DISTANCE) / MAX_FOLLOW_DISTANCE;
        return new double[] {
            dx / distance * pullFactor * 0.8D,
            dy * 0.1D,
            dz / distance * pullFactor * 0.8D
        };
    }
    public static double[] calculateFlockCenter(PigeonEntity pigeon, List<PigeonEntity> companions) {
        if (companions.isEmpty()) {
            return null;
        }
        double[] averagePosition = aggregateCompanionPositions(companions, c -> new double[]{c.getX(), c.getY(), c.getZ()});
        int count = companions.size() + 1;
        return new double[] {
            averagePosition[0] * companions.size() / count,
            averagePosition[1] * companions.size() / count,
            averagePosition[2] * companions.size() / count
        };
    }
    public static double[] calculateFlockDirection(List<PigeonEntity> companions) {
        if (companions.isEmpty()) {
            return new double[] {0.0D, 0.0D, 0.0D};
        }
        return aggregateCompanionPositions(companions, c -> {
            var movement = c.getDeltaMovement();
            return new double[]{movement.x, movement.y, movement.z};
        });
    }
    private static double[] aggregateCompanionPositions(List<PigeonEntity> companions,
                                                         java.util.function.Function<PigeonEntity, double[]> extractor) {
        double sumX = 0.0D;
        double sumY = 0.0D;
        double sumZ = 0.0D;
        for (PigeonEntity companion : companions) {
            double[] values = extractor.apply(companion);
            sumX += values[0];
            sumY += values[1];
            sumZ += values[2];
        }
        return new double[] {
            sumX / companions.size(),
            sumY / companions.size(),
            sumZ / companions.size()
        };
    }
    public static double[] calculateGatheringMovement(PigeonEntity pigeon, List<PigeonEntity> companions) {
        double[] center = calculateFlockCenter(pigeon, companions);
        if (center == null) {
            return new double[] {0.0D, 0.0D, 0.0D};
        }
        double dx = center[0] - pigeon.getX();
        double dy = center[1] - pigeon.getY();
        double dz = center[2] - pigeon.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < GATHERING_THRESHOLD) {
            return new double[] {0.0D, 0.0D, 0.0D};
        }
        return new double[] {
            dx / distance * 0.6D,
            dy * 0.05D,
            dz / distance * 0.6D
        };
    }
    public static double[] calculateAlignmentMovement(PigeonEntity pigeon, List<PigeonEntity> companions) {
        double[] flockDirection = calculateFlockDirection(companions);
        return new double[] {
            flockDirection[0] * ALIGNMENT_FACTOR,
            flockDirection[1] * ALIGNMENT_FACTOR,
            flockDirection[2] * ALIGNMENT_FACTOR
        };
    }
    public static double calculateSocialWeight(PigeonEntity pigeon, List<PigeonEntity> companions) {
        if (companions.isEmpty()) {
            return 0.0D;
        }
        double weight = SOCIAL_WEIGHT;
        int companionCount = companions.size();
        if (companionCount >= 3) {
            weight *= 1.2D;
        } else if (companionCount == 1) {
            weight *= 0.8D;
        }
        double avgDistance = companions.stream()
            .mapToDouble(pigeon::distanceToSqr)
            .average()
            .orElse(Double.MAX_VALUE);
        if (avgDistance > GATHERING_THRESHOLD * GATHERING_THRESHOLD) {
            weight *= 1.5D;
        }
        return Math.min(weight, 1.0D);
    }
    public static boolean shouldPerformSocialBehavior(PigeonEntity pigeon, List<PigeonEntity> companions) {
        if (!PigeonAIBehaviorHelper.canPerformAIBehavior(pigeon)) {
            return false;
        }
        if (companions.isEmpty()) {
            return false;
        }
        double weight = calculateSocialWeight(pigeon, companions);
        return pigeon.level().getRandom().nextDouble() < weight;
    }
    public static double[] lerpMovement(double[] current, double[] target, double factor) {
        return new double[] {
            Mth.lerp(factor, current[0], target[0]),
            Mth.lerp(factor, current[1], target[1]),
            Mth.lerp(factor, current[2], target[2])
        };
    }
}

