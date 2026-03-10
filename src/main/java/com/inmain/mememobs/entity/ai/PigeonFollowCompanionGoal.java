package com.inmain.mememobs.entity.ai;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.helper.PigeonAIBehaviorHelper;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
public class PigeonFollowCompanionGoal extends Goal {
    private final PigeonEntity pigeon;
    private PigeonEntity followTarget;
    private final double speedModifier;
    private int updateInterval;
    private int pathUpdateTicks;
    private static final int UPDATE_INTERVAL = 20;
    private static final int PATH_UPDATE_TICKS = 5;
    public PigeonFollowCompanionGoal(PigeonEntity pigeon, double speedModifier) {
        this.pigeon = pigeon;
        this.speedModifier = speedModifier;
        this.updateInterval = 0;
        this.pathUpdateTicks = 0;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }
    @Override
    public boolean canUse() {
        if (!shouldPerformCompanionFollow()) {
            return false;
        }
        if (++this.updateInterval < UPDATE_INTERVAL) {
            return false;
        }
        this.updateInterval = 0;
        List<PigeonEntity> companions = PigeonSocialSystem.detectNearbyCompanions(this.pigeon);
        if (companions.isEmpty()) {
            return false;
        }
        Optional<PigeonEntity> target = PigeonSocialSystem.selectFollowTarget(this.pigeon, companions);
        if (target.isPresent()) {
            this.followTarget = target.get();
            if (!PigeonSocialSystem.shouldPerformSocialBehavior(this.pigeon, companions)) {
                return false;
            }
            double distance = this.pigeon.distanceToSqr(this.followTarget);
            return distance > PigeonSocialSystem.MIN_FOLLOW_DISTANCE * PigeonSocialSystem.MIN_FOLLOW_DISTANCE &&
                   distance < PigeonSocialSystem.SOCIAL_DETECTION_RANGE * PigeonSocialSystem.SOCIAL_DETECTION_RANGE;
        }
        return false;
    }
    private boolean shouldPerformCompanionFollow() {
        return PigeonAIBehaviorHelper.canPerformAIBehavior(this.pigeon);
    }
    @Override
    public boolean canContinueToUse() {
        if (!shouldPerformCompanionFollow()) {
            return false;
        }
        if (this.followTarget == null || !this.followTarget.isAlive()) {
            return false;
        }
        double distance = this.pigeon.distanceToSqr(this.followTarget);
        if (distance > PigeonSocialSystem.SOCIAL_DETECTION_RANGE * PigeonSocialSystem.SOCIAL_DETECTION_RANGE) {
            return false;
        }
        return !(distance < PigeonSocialSystem.MIN_FOLLOW_DISTANCE * PigeonSocialSystem.MIN_FOLLOW_DISTANCE);
    }
    @Override
    public void start() {
        this.pathUpdateTicks = 0;
        this.startFollowing();
    }
    @Override
    public void stop() {
        this.followTarget = null;
        this.pigeon.getNavigation().stop();
    }
    @Override
    public void tick() {
        if (this.followTarget == null) {
            return;
        }
        if (++this.pathUpdateTicks >= PATH_UPDATE_TICKS) {
            this.pathUpdateTicks = 0;
            this.updatePath();
        }
        this.pigeon.getLookControl().setLookAt(this.followTarget, 30.0F, 30.0F);
    }
    private void startFollowing() {
        if (this.followTarget != null) {
            this.pigeon.getNavigation().moveTo(this.followTarget, this.speedModifier);
        }
    }
    private void updatePath() {
        if (this.followTarget == null) {
            return;
        }
        double distance = this.pigeon.distanceToSqr(this.followTarget);
        if (distance < PigeonSocialSystem.MIN_FOLLOW_DISTANCE * PigeonSocialSystem.MIN_FOLLOW_DISTANCE) {
            this.pigeon.getNavigation().stop();
            double dx = this.pigeon.getX() - this.followTarget.getX();
            double dz = this.pigeon.getZ() - this.followTarget.getZ();
            this.pigeon.setDeltaMovement(
                dx * 0.05D,
                this.pigeon.getDeltaMovement().y,
                dz * 0.05D
            );
            return;
        }
        double[] movement = PigeonSocialSystem.calculateFollowMovement(this.pigeon, this.followTarget);
        this.pigeon.setDeltaMovement(
            movement[0],
            this.pigeon.getDeltaMovement().y,
            movement[1]
        );
        this.pigeon.getNavigation().moveTo(this.followTarget, this.speedModifier);
    }
}

