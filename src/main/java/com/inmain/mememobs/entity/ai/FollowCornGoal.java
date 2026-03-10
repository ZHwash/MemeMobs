package com.inmain.mememobs.entity.ai;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.helper.PigeonItemHelper;
import com.inmain.mememobs.util.Constants;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.EnumSet;
public class FollowCornGoal extends Goal {
    private final PigeonEntity pigeon;
    private Player targetPlayer;
    private final double speed;
    private int lookInterval;
    private int pathUpdateInterval;
    private boolean reachedTarget;
    public FollowCornGoal(PigeonEntity pigeon) {
        this.pigeon = pigeon;
        this.speed = Constants.TEMPT_SPEED;
        this.lookInterval = 0;
        this.pathUpdateInterval = 0;
        this.reachedTarget = false;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    @Override
    public boolean canUse() {
        if (pigeon.isDancing()) return false;
        Level level = pigeon.level();
        this.targetPlayer = level.getNearestPlayer(pigeon, Constants.FOLLOW_CORN_RANGE);
        if (targetPlayer == null) {
            return false;
        }
        return PigeonItemHelper.isCornItem(targetPlayer.getMainHandItem()) ||
                         PigeonItemHelper.isCornItem(targetPlayer.getOffhandItem());
    }
    @Override
    public void start() {
        this.reachedTarget = false;
        this.pathUpdateInterval = 0;
        this.pigeon.setFollowing(true);
        this.pigeon.getNavigation().moveTo(this.targetPlayer, this.speed);
    }
    @Override
    public void tick() {
        if (this.targetPlayer == null) return;
        double distanceToPlayer = this.pigeon.distanceToSqr(this.targetPlayer);
        double stopDistance = Constants.STOP_DISTANCE_FROM_PLAYER * Constants.STOP_DISTANCE_FROM_PLAYER;
        if (distanceToPlayer <= stopDistance) {
            this.reachedTarget = true;
            this.pigeon.getNavigation().stop();
            this.pigeon.setDeltaMovement(this.pigeon.getDeltaMovement().multiply(0.5D, 1.0D, 0.5D));
            this.pigeon.setFollowing(false);
        } else {
            this.reachedTarget = false;
            if (++this.pathUpdateInterval >= 5) {
                this.pigeon.getNavigation().moveTo(this.targetPlayer, this.speed);
                this.pathUpdateInterval = 0;
            }
        }
        if (++this.lookInterval >= 10) {
            this.pigeon.getLookControl().setLookAt(this.targetPlayer, 30.0F, 30.0F);
            this.lookInterval = 0;
        }
    }
    @Override
    public boolean canContinueToUse() {
        if (pigeon.isDancing()) return false;
        if (this.targetPlayer == null) return false;
        boolean hasCorn = PigeonItemHelper.isCornItem(this.targetPlayer.getMainHandItem()) ||
                         PigeonItemHelper.isCornItem(this.targetPlayer.getOffhandItem());
        if (!hasCorn) return false;
        if (this.reachedTarget) return true;
        return this.pigeon.distanceToSqr(this.targetPlayer) < Constants.FOLLOW_CORN_RANGE * Constants.FOLLOW_CORN_RANGE;
    }
    @Override
    public void stop() {
        this.targetPlayer = null;
        this.pigeon.getNavigation().stop();
        this.lookInterval = 0;
        this.pathUpdateInterval = 0;
        this.reachedTarget = false;
    }
}

