package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import java.util.UUID;
public class PigeonAnimationState {
    public static PlayState handleAnimation(PigeonEntity pigeon, AnimationState<PigeonEntity> state) {
        if (pigeon.isSitting()) {
            return state.setAndContinue(getSitAnimation());
        }
        if (pigeon.isDancing()) {
            DanceType danceType = pigeon.getDanceType();
            if (danceType == DanceType.JUKEBOX) {
                return state.setAndContinue(getDanceAnimationForCurrent(pigeon));
            }
        }
        if (pigeon.isFlyingToOwner()) {
            return state.setAndContinue(getFlyAnimation());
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
    public static void selectInitialDanceAnimation(PigeonEntity pigeon) {
        RandomSource random = pigeon.getRandom();
        int initialAnimation = random.nextInt(4) + 1;
        pigeon.setCurrentDanceAnimation(initialAnimation);
        pigeon.setLastDanceAnimation(initialAnimation);
        pigeon.setDanceStartTick(pigeon.tickCount);
        pigeon.resetDancePlayCount(initialAnimation);
        MemeMobs.LOGGER.info("[自主选择] 鸽子 {} 自主选择初始舞蹈动画：dance{}",
            pigeon.getUUID(), initialAnimation);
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

