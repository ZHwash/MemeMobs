package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.entity.ai.FollowCornGoal;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.util.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.phys.AABB;
import java.util.List;
public class PigeonAIGoalsConfig {
   private static final int PRIORITY_FLOAT = 0;
   private static final int PRIORITY_PANIC = 1;
   private static final int PRIORITY_AVOID_PLAYER = 2;
   private static final int PRIORITY_BREED = 2;
   private static final int PRIORITY_TEMPT = 3;
   private static final int PRIORITY_FOLLOW_CORN = 4;
   private static final int PRIORITY_FOLLOW_COMPANION = 5;
   private static final int PRIORITY_FLOCK_MOVEMENT = 6;
   private static final int PRIORITY_RANDOM_STROLL = 7;
   private static final int PRIORITY_LOOK_PLAYER = 8;
   private static final int PRIORITY_RANDOM_LOOK = 9;
    public static void registerAllGoals(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(0, new FloatGoal(pigeon));
        registerPanicGoal(pigeon);
        registerAvoidPlayerGoal(pigeon);
        registerBreedGoal(pigeon);
        registerTemptGoal(pigeon);
        pigeon.goalSelector.addGoal(4, new FollowCornGoal(pigeon));
        registerFollowCompanionGoal(pigeon);
        registerFlockMovementGoal(pigeon);
        registerRandomStrollGoal(pigeon);
        registerLookAtPlayerGoal(pigeon);
        registerRandomLookAroundGoal(pigeon);
    }
    private static void registerAvoidPlayerGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(2, new AvoidEntityGoal<>(pigeon, net.minecraft.world.entity.player.Player.class,
                6.0F, 0.8D, 1.2D) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                if (pigeon.isTamed()) return false;
                LivingEntity nearestPlayer = pigeon.level().getNearestPlayer(pigeon, 6.0D);
                if (nearestPlayer == null) return false;
                if (nearestPlayer.isCrouching()) {
                    return false;
                }
                return super.canUse();
            }
        });
    }
    private static void registerPanicGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(1, new PanicGoal(pigeon, Constants.PANIC_SPEED) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                return super.canUse() || hasNearbyHostileMobs();
            }
            private boolean hasNearbyHostileMobs() {
                if (pigeon.level().isClientSide()) return false;
                double detectionRange = 8.0D;
                AABB searchBox = new AABB(
                    pigeon.getX() - detectionRange,
                    pigeon.getY() - detectionRange,
                    pigeon.getZ() - detectionRange,
                    pigeon.getX() + detectionRange,
                    pigeon.getY() + detectionRange,
                    pigeon.getZ() + detectionRange
                );
                List<Cat> cats = pigeon.level()
                    .getEntitiesOfClass(Cat.class, searchBox,
                        cat -> !cat.isTame() && cat.isAlive());
                List<Fox> foxes = pigeon.level()
                    .getEntitiesOfClass(Fox.class, searchBox,
                            LivingEntity::isAlive);
                return !cats.isEmpty() || !foxes.isEmpty();
            }
        });
    }
    private static void registerBreedGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(2, new BreedGoal(pigeon, Constants.BREED_SPEED) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                return super.canUse();
            }
        });
    }
    private static void registerTemptGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(3, new TemptGoal(pigeon, Constants.TEMPT_SPEED,
            net.minecraft.world.item.crafting.Ingredient.of(net.minecraft.tags.ItemTags.CREEPER_IGNITERS), false) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                return super.canUse();
            }
        });
    }
    private static void registerFollowCompanionGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(5, new com.inmain.mememobs.entity.ai.PigeonFollowCompanionGoal(pigeon, Constants.STROLL_SPEED * 0.8D) {
            @Override
            public boolean canUse() {
                if (pigeon.isTamed()) return false;
                return super.canUse();
            }
        });
    }
    private static void registerFlockMovementGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(6, new com.inmain.mememobs.entity.ai.PigeonFlockMovementGoal(pigeon, Constants.STROLL_SPEED * 0.7D) {
            @Override
            public boolean canUse() {
                if (pigeon.isTamed()) return false;
                return super.canUse();
            }
        });
    }
    private static void registerRandomStrollGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(pigeon, Constants.STROLL_SPEED) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                if (pigeon.isFlyingToOwner()) return false;
                if (pigeon.isTamed()) {
                    var owner = pigeon.getOwner(pigeon.level());
                    if (owner != null && owner.isAlive()) {
                        double distance = pigeon.distanceTo(owner);
                        if (distance > 10.0D) {
                            return false;
                        }
                    }
                }
                return super.canUse();
            }
        });
    }
    private static void registerLookAtPlayerGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(8, new LookAtPlayerGoal(pigeon, net.minecraft.world.entity.player.Player.class, Constants.LOOK_PLAYER_RANGE) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                if (pigeon.isFollowingCorn()) return false;
                if (pigeon.isFlyingToOwner()) return false;
                return super.canUse();
            }
        });
    }
    private static void registerRandomLookAroundGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(9, new RandomLookAroundGoal(pigeon) {
            private int idleTime = 0;
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                if (pigeon.isFollowingCorn()) return false;
                if (pigeon.isFlyingToOwner()) return false;
                if (pigeon.isMovingPublic()) return false;
                if (++idleTime < 100) return false;
                boolean result = super.canUse();
                if (!result) idleTime = 0;
                return result;
            }
            @Override
            public void start() {
                super.start();
                idleTime = 0;
            }
        });
    }
}

