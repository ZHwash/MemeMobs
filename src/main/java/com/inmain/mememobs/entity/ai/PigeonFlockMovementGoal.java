package com.inmain.mememobs.entity.ai;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.helper.PigeonAIBehaviorHelper;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.EnumSet;
import java.util.List;
public class PigeonFlockMovementGoal extends Goal {
    private final PigeonEntity pigeon;
    private final double speedModifier;
    private int updateInterval;
    private int behaviorInterval;
    private static final int UPDATE_INTERVAL = 15;
    private static final int BEHAVIOR_INTERVAL = 40;
    public PigeonFlockMovementGoal(PigeonEntity pigeon, double speedModifier) {
        this.pigeon = pigeon;
        this.speedModifier = speedModifier;
        this.updateInterval = 0;
        this.behaviorInterval = 0;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }
    @Override
    public boolean canUse() {
        if (!shouldPerformFlockMovement()) {
            return false;
        }
        if (++this.updateInterval < UPDATE_INTERVAL) {
            return false;
        }
        this.updateInterval = 0;
        List<PigeonEntity> companions = PigeonSocialSystem.detectNearbyCompanions(this.pigeon);
        if (companions.size() < 2) {
            return false;
        }
        return PigeonSocialSystem.shouldPerformSocialBehavior(this.pigeon, companions);
    }
    private boolean shouldPerformFlockMovement() {
        return PigeonAIBehaviorHelper.canPerformAIBehavior(this.pigeon);
    }
    @Override
    public boolean canContinueToUse() {
        if (!shouldPerformFlockMovement()) {
            return false;
        }
        List<PigeonEntity> companions = PigeonSocialSystem.detectNearbyCompanions(this.pigeon);
        return companions.size() >= 2;
    }
    @Override
    public void start() {
        this.behaviorInterval = 0;
        this.executeFlockBehavior();
    }
    @Override
    public void tick() {
        if (++this.behaviorInterval >= BEHAVIOR_INTERVAL) {
            this.behaviorInterval = 0;
            this.executeFlockBehavior();
        }
    }
    private void executeFlockBehavior() {
        List<PigeonEntity> companions = PigeonSocialSystem.detectNearbyCompanions(this.pigeon);
        if (companions.isEmpty()) {
            return;
        }
        double[] gatheringMovement = PigeonSocialSystem.calculateGatheringMovement(this.pigeon, companions);
        double[] alignmentMovement = PigeonSocialSystem.calculateAlignmentMovement(this.pigeon, companions);
        double[] combinedMovement = combineBehaviors(gatheringMovement, alignmentMovement, 0.7D, 0.3D);
        this.pigeon.setDeltaMovement(
            combinedMovement[0],
            this.pigeon.getDeltaMovement().y,
            combinedMovement[2]
        );
        double horizontalSpeed = Math.sqrt(combinedMovement[0] * combinedMovement[0] + combinedMovement[2] * combinedMovement[2]);
        if (horizontalSpeed > 0.1D) {
            double targetX = this.pigeon.getX() + combinedMovement[0] * 5.0D;
            double targetZ = this.pigeon.getZ() + combinedMovement[2] * 5.0D;
            this.pigeon.getNavigation().moveTo(targetX, this.pigeon.getY(), targetZ, this.speedModifier * 0.8D);
        }
    }
    private double[] combineBehaviors(double[] movement1, double[] movement2,
                                       double weight1, double weight2) {
        return new double[] {
            movement1[0] * weight1 + movement2[0] * weight2,
            movement1[1] * weight1 + movement2[1] * weight2,
            movement1[2] * weight1 + movement2[2] * weight2
        };
    }
}

