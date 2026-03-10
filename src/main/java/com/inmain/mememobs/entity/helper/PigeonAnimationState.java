package com.inmain.mememobs.entity.helper;


import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.UUID;

/**
 * 鸽子动画状态管理助手
 * 处理所有与动画状态控制相关的逻辑，包括：
 * - 主动画处理器（handleAnimation）
 * - 舞蹈动画选择
 * - 移动动画优先级
 */
public class PigeonAnimationState {
    
    /**
     * 主动画处理器
     * 根据鸽子的当前状态选择合适的动画播放
     * @param pigeon 鸽子实体
     * @param state GeckoLib 动画状态
     * @return 播放状态
     */
    public static PlayState handleAnimation(PigeonEntity pigeon, AnimationState<PigeonEntity> state) {
        if (pigeon.isSitting()) {

            return state.setAndContinue(getSitAnimation());
        }
        
        if (pigeon.isDancing()) {
            DanceType danceType = pigeon.getDanceType();
            if (danceType == DanceType.JUKEBOX) {
                int danceIndex = pigeon.getCurrentDanceAnimation();
                return state.setAndContinue(getDanceAnimationForCurrent(pigeon));
            }
        }
        
        if (pigeon.isFlyingToOwner()) {
            int flightPhase = pigeon.getFlightPhase();
                    
            switch (flightPhase) {
                case 1 -> {
                    return state.setAndContinue(getClimbAnimation());
                }
                case 2 -> {
                    return state.setAndContinue(getFlyAnimation());
                }
                case 3 -> {
                    return state.setAndContinue(getFlyAnimation());
                }
                case 4 -> {
                    double heightAboveGround = pigeon.getY() - PigeonMovementHelper.getGroundHeight(pigeon);
                    if (heightAboveGround > 3.0D) {
                        return state.setAndContinue(getFlyAnimation());
                    } else {
                        return state.setAndContinue(getClimbAnimation());
                    }
                }
                default -> {
                    return state.setAndContinue(getIdleAnimation());
                }
            }
        }
        
        if (pigeon.isClimbing()) {
            return state.setAndContinue(getClimbAnimation());
        }
                
        if (pigeon.isFollowing()) {
            return state.setAndContinue(getFollowAnimation());
        }
                
        if (pigeon.isRunning()) {
            return state.setAndContinue(getRunAnimation());
        }
                
        if (pigeon.isWalking()) {
            return state.setAndContinue(getWalkAnimation());
        }
        
        return state.setAndContinue(getIdleAnimation());
    }
    
    /**
     * 根据当前舞蹈动画索引返回对应的 RawAnimation
     */
    public static RawAnimation getDanceAnimationForCurrent(PigeonEntity pigeon) {
        int danceIndex = pigeon.getCurrentDanceAnimation();
        return switch (danceIndex) {
            case 1 -> DANCE1;
            case 2 -> DANCE2;
            case 3 -> DANCE3;
            case 4 -> DANCE4;
            default -> DANCE1;
        };
    }
    
    /**
     * 鸽子自主选择初始舞蹈动画
     */
    public static void selectInitialDanceAnimation(PigeonEntity pigeon) {
        RandomSource random = pigeon.getRandom();
        int initialAnimation = random.nextInt(4) + 1;
        
        pigeon.setCurrentDanceAnimation(initialAnimation);
        pigeon.setLastDanceAnimation(initialAnimation);
        
        pigeon.setDanceStartTick(pigeon.tickCount);
        pigeon.resetDancePlayCount(initialAnimation);
    }
    
    /**
     * 自主管理舞蹈切换逻辑
     * 领头鸽：自主选择切换舞蹈
     * 非领头鸽：强制跟随领头鸽的舞蹈动画
     */
    public static void handleAutonomousDanceSwitching(PigeonEntity pigeon) {
        int currentAnimation = pigeon.getCurrentDanceAnimation();
        int danceDuration = com.inmain.mememobs.event.PigeonDanceManager.getDanceDuration(currentAnimation);
        int requiredPlays = (currentAnimation == 2) ? 1 : 6;
        
        if (isLeadPigeon(pigeon)) {
            if (shouldSwitchDance(pigeon, currentAnimation, danceDuration, requiredPlays)) {
                switchToNextDanceAnimation(pigeon);
            }
        } else {
            BlockPos jukeboxPos = pigeon.findNearbyJukebox();
            if (jukeboxPos != null) {
                String jukeboxKey = com.inmain.mememobs.event.PigeonDanceManager.posToKey(jukeboxPos);
                Integer leadDance = com.inmain.mememobs.event.PigeonDanceManager.jukeboxDanceAnimations.get(jukeboxKey);
                if (leadDance != null) {
                    if (leadDance != currentAnimation) {
                        forceSyncDanceAnimation(pigeon, leadDance);
                    }
                }
            }
        }
    }
    
    /**
     * 强制同步舞蹈动画（用于非领头鸽跟随领头鸽）
     */
    private static void forceSyncDanceAnimation(PigeonEntity pigeon, int targetAnimation) {
        int oldAnimation = pigeon.getCurrentDanceAnimation();
        pigeon.setCurrentDanceAnimation(targetAnimation);
        pigeon.setLastDanceAnimation(oldAnimation);
        pigeon.setDanceSwitchCounter(pigeon.getDanceSwitchCounter() + 1);
        pigeon.resetDancePlayCount(targetAnimation);
        pigeon.setDanceStartTick(pigeon.tickCount);
    }
    
    /**
     * 判断是否应该切换舞蹈
     */
    private static boolean shouldSwitchDance(PigeonEntity pigeon, int currentAnimation, int danceDuration, int requiredPlays) {
        int timeElapsed = pigeon.tickCount - pigeon.getDanceStartTick();
        
        if (timeElapsed >= danceDuration) {
            pigeon.incrementDancePlayCount(currentAnimation);
            pigeon.setDanceStartTick(pigeon.tickCount);
            
            Integer currentPlayCount = pigeon.getDancePlayCount(currentAnimation);
            boolean shouldSwitch = currentPlayCount != null && currentPlayCount >= requiredPlays;
            return shouldSwitch;
        }
        
        return false;
    }
    
    /**
     * 切换到下一个舞蹈动画
     */
    private static void switchToNextDanceAnimation(PigeonEntity pigeon) {
        int currentAnimation = pigeon.getCurrentDanceAnimation();
        int newAnimation;
        
        RandomSource random = pigeon.getRandom();
        do {
            newAnimation = random.nextInt(4) + 1;
        } while (newAnimation == currentAnimation);
        
        pigeon.setCurrentDanceAnimation(newAnimation);
        pigeon.setLastDanceAnimation(currentAnimation);
        pigeon.setDanceSwitchCounter(pigeon.getDanceSwitchCounter() + 1);
        
        pigeon.resetDancePlayCount(newAnimation);
        pigeon.setDanceStartTick(pigeon.tickCount);
        
        notifyNearbyPigeonsOfSwitch(pigeon, newAnimation);
    }
    
    /**
     * 通知附近鸽子领头鸽已切换舞蹈
     */
    private static void notifyNearbyPigeonsOfSwitch(PigeonEntity pigeon, int danceAnimation) {
        BlockPos jukeboxPos = pigeon.findNearbyJukebox();
        if (jukeboxPos == null) return;
        
        String jukeboxKey = com.inmain.mememobs.event.PigeonDanceManager.posToKey(jukeboxPos);
        com.inmain.mememobs.event.PigeonDanceManager.jukeboxLastSwitchTimes.put(jukeboxKey, pigeon.level().getGameTime());
        com.inmain.mememobs.event.PigeonDanceManager.jukeboxDanceAnimations.put(jukeboxKey, danceAnimation);
    }
    
    /**
     * 检查是否是领头鸽
     */
    private static boolean isLeadPigeon(PigeonEntity pigeon) {
        BlockPos jukeboxPos = pigeon.findNearbyJukebox();
        if (jukeboxPos == null) return false;
        
        UUID leadPigeonUUID = com.inmain.mememobs.event.PigeonDanceManager.jukeboxLeadPigeons.get(com.inmain.mememobs.event.PigeonDanceManager.posToKey(jukeboxPos));
        return pigeon.getUUID().equals(leadPigeonUUID);
    }
    
    /**
     * 获取附近鸽子数量
     */
    private static int getNearbyPigeonCount(PigeonEntity pigeon) {
        BlockPos jukeboxPos = pigeon.findNearbyJukebox();
        if (jukeboxPos == null) return 0;
        
        net.minecraft.world.phys.AABB searchBox = new net.minecraft.world.phys.AABB(
            jukeboxPos.getX() - com.inmain.mememobs.util.Constants.JUKEBOX_SEARCH_RANGE, 
            jukeboxPos.getY() - 8,
            jukeboxPos.getZ() - com.inmain.mememobs.util.Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getX() + com.inmain.mememobs.util.Constants.JUKEBOX_SEARCH_RANGE, 
            jukeboxPos.getY() + 8,
            jukeboxPos.getZ() + com.inmain.mememobs.util.Constants.JUKEBOX_SEARCH_RANGE
        );
        
        return (int) pigeon.level().getEntitiesOfClass(PigeonEntity.class, searchBox)
            .stream()
            .filter(p -> p.isDancing() && p.getDanceType() == DanceType.JUKEBOX)
            .count();
    }
    

    
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.pigeon.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.pigeon.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.pigeon.run");
    private static final RawAnimation FOLLOW = RawAnimation.begin().thenLoop("animation.pigeon.follow");
    private static final RawAnimation CLIMB = RawAnimation.begin().thenLoop("animation.pigeon.climb");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.pigeon.fly");
    private static final RawAnimation SIT = RawAnimation.begin().thenLoop("animation.pigeon.sit");
    private static final RawAnimation DANCE1 = RawAnimation.begin().thenLoop("animation.pigeon.dance1");
    private static final RawAnimation DANCE2 = RawAnimation.begin().thenLoop("animation.pigeon.dance2");
    private static final RawAnimation DANCE3 = RawAnimation.begin().thenLoop("animation.pigeon.dance3");
    private static final RawAnimation DANCE4 = RawAnimation.begin().thenLoop("animation.pigeon.dance4");
    
    public static RawAnimation getIdleAnimation() { return IDLE; }
    public static RawAnimation getWalkAnimation() { return WALK; }
    public static RawAnimation getRunAnimation() { return RUN; }
    public static RawAnimation getFollowAnimation() { return FOLLOW; }
    public static RawAnimation getClimbAnimation() { return CLIMB; }
    public static RawAnimation getFlyAnimation() { return FLY; }
    public static RawAnimation getSitAnimation() { return SIT; }
    public static RawAnimation getDance1Animation() { return DANCE1; }
    public static RawAnimation getDance2Animation() { return DANCE2; }
    public static RawAnimation getDance3Animation() { return DANCE3; }
    public static RawAnimation getDance4Animation() { return DANCE4; }
}
