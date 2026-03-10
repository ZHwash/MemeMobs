package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.util.Constants;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;

/**
 * 鸽子 AI Goals 配置助手
 * 处理所有与 AI 行为目标注册相关的逻辑
 */
public class PigeonAIGoalsConfig {
    
    /**
     * 为鸽子注册所有 AI Goals
     */
    public static void registerAllGoals(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(0, new FloatGoal(pigeon));
        registerPanicGoal(pigeon);
        registerAvoidPlayerGoal(pigeon);
        registerTamedFollowGoal(pigeon);
        registerBreedGoal(pigeon);
        registerTemptGoal(pigeon);
        pigeon.goalSelector.addGoal(5, new FollowCornGoal(pigeon));
        registerFollowCompanionGoal(pigeon);
        registerFlockMovementGoal(pigeon);
        registerRandomStrollGoal(pigeon);
        registerLookAtPlayerGoal(pigeon);
        registerRandomLookAroundGoal(pigeon);
    }
    
    /**
     * 🕊️ 跟随玉米粒行为（自定义 Goal）
     */
    public static class FollowCornGoal extends Goal {
        protected final PigeonEntity pigeon;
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

            return PigeonInteractionHelper.isCornItemStatic(targetPlayer.getMainHandItem()) ||
                           PigeonInteractionHelper.isCornItemStatic(targetPlayer.getOffhandItem());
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
            
            boolean hasCorn = PigeonInteractionHelper.isCornItemStatic(this.targetPlayer.getMainHandItem()) ||
                             PigeonInteractionHelper.isCornItemStatic(this.targetPlayer.getOffhandItem());
            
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
    
    /**
     * 注册驯服鸽子的跟随行为
     * 使用原版 FollowOwnerGoal 实现地面跟随
     */
    private static void registerTamedFollowGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.FollowOwnerGoal(
            pigeon, 
            1.0D,
            10.0F,
            3.0F
        ) {
            @Override
            public boolean canUse() {
                if (!pigeon.isTamed()) return false;
                if (pigeon.isFlyingToOwner()) return false;
                if (pigeon.isSitting()) return false;
                if (pigeon.isDancing()) return false;
                return super.canUse();
            }
        });
    }
    
    /**
     * 注册躲避玩家行为
     * 未驯服时会躲避玩家，除非玩家蹲下
     */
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
    
    /**
     * 注册恐慌行为
     * 当受到攻击或附近有敌对生物时逃跑
     */
    private static void registerPanicGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(1, new PanicGoal(pigeon, Constants.PANIC_SPEED) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                return super.canUse() || hasNearbyHostileMobs();
            }
            
            /**
             * 检测附近是否有敌对生物
             */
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
    
    /**
     * 注册繁殖行为
     */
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
    
    /**
     * 注册诱惑行为
     * 被玩家手持玉米粒吸引
     */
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
    
    /**
     * 注册同伴跟随行为
     * 驯服鸽子禁用
     */
    private static void registerFollowCompanionGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(5, new com.inmain.mememobs.entity.ai.PigeonFollowCompanionGoal(pigeon, Constants.STROLL_SPEED * 0.8D) {
            @Override
            public boolean canUse() {
                if (pigeon.isTamed()) return false;
                return super.canUse();
            }
        });
    }
    
    /**
     * 注册群体移动协调
     * 驯服鸽子禁用
     */
    private static void registerFlockMovementGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(6, new com.inmain.mememobs.entity.ai.PigeonFlockMovementGoal(pigeon, Constants.STROLL_SPEED * 0.7D) {
            @Override
            public boolean canUse() {
                if (pigeon.isTamed()) return false;
                return super.canUse();
            }
        });
    }
    
    /**
     * 注册随机漫步行为
     * 避开水域的随机移动
     */
    private static void registerRandomStrollGoal(PigeonEntity pigeon) {
        pigeon.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(pigeon, Constants.STROLL_SPEED) {
            @Override
            public boolean canUse() {
                if (pigeon.isDancing()) return false;
                if (pigeon.isSitting()) return false;
                if (pigeon.isFlyingToOwner()) return false;
                
                if (pigeon.isTamed()) {
                    var owner = PigeonTameHelper.getOwner(pigeon, pigeon.level());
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
    
    /**
     * 注册观察玩家行为
     */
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
    
    /**
     * 注册随机观察行为
     * 在空闲时随机看向四周，增加生动性
     */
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
