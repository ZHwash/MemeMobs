package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.event.PigeonDanceManager;
import com.inmain.mememobs.util.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerLevel;
import java.util.UUID;
public class PigeonDanceHelper {
    public static BlockPos findNearbyJukebox(PigeonEntity pigeon) {
        return PigeonDanceManager.findNearbyJukebox(pigeon);
    }
    public static boolean isNearbyPlayingJukebox(PigeonEntity pigeon) {
        return PigeonDanceManager.isNearbyPlayingJukebox(pigeon);
    }
    public static boolean canStartDancing(PigeonEntity pigeon, DanceType danceType) {
        if (pigeon.isDancing()) {
            return pigeon.getDanceType() == danceType;
        }
        return true;
    }
    public static void startDancing(PigeonEntity pigeon, DanceType danceType, int duration) {
        pigeon.setDancing(true);
        pigeon.setDanceType(danceType);
        pigeon.setDanceEndTick(pigeon.tickCount + duration);
        pigeon.resetAllDancePlayCounts();
        if (danceType == DanceType.JUKEBOX) {
            pigeon.setDanceSwitchCounter(0);
            PigeonAnimationState.selectInitialDanceAnimation(pigeon);
        }
    }
    public static void stopDancing(PigeonEntity pigeon) {
        pigeon.setDancing(false);
        pigeon.setDanceType(DanceType.NONE);
        pigeon.setDanceEndTick(0);
    }
    public static boolean shouldStopDancing(PigeonEntity pigeon) {
        if (!pigeon.isDancing()) {
            return false;
        }
        int danceEndTick = pigeon.getDanceEndTick();
        if (danceEndTick > 0 && pigeon.tickCount >= danceEndTick) {
            return true;
        }
        if (pigeon.getDanceType() == DanceType.JUKEBOX) {
            return shouldFollowLeadPigeonSwitch(pigeon);
        }
        return false;
    }
    public static boolean shouldFollowLeadPigeonSwitch(PigeonEntity pigeon) {
        if (pigeon.level() instanceof ServerLevel serverLevel) {
            BlockPos jukeboxPos = findNearbyJukebox(pigeon);
            if (jukeboxPos != null) {
                String jukeboxKey = PigeonDanceManager.posToKey(jukeboxPos);
                Long lastSwitchTime = PigeonDanceManager.jukeboxLastSwitchTimes.get(jukeboxKey);
                if (lastSwitchTime != null) {
                    long timeSinceSwitch = serverLevel.getGameTime() - lastSwitchTime;
                    return timeSinceSwitch <= 100;
                }
            }
        }
        return false;
    }
    public static void handleAutonomousDanceSwitching(PigeonEntity pigeon) {
        BlockPos jukeboxPos = findNearbyJukebox(pigeon);
        if (jukeboxPos == null) return;
        UUID leadPigeonUUID = PigeonDanceManager.jukeboxLeadPigeons.get(PigeonDanceManager.posToKey(jukeboxPos));
        if (!pigeon.getUUID().equals(leadPigeonUUID)) {
            return;
        }
        if (hasAlreadySwitchedThisCycle(pigeon)) {
            return;
        }
        switchToRandomDanceAnimation(pigeon);
        notifyNearbyPigeonsOfSwitch(pigeon, jukeboxPos);
    }
    private static boolean hasAlreadySwitchedThisCycle(PigeonEntity pigeon) {
        BlockPos jukeboxPos = findNearbyJukebox(pigeon);
        if (jukeboxPos == null) return false;
        String jukeboxKey = PigeonDanceManager.posToKey(jukeboxPos);
        Long lastSwitchTime = PigeonDanceManager.jukeboxLastSwitchTimes.get(jukeboxKey);
        if (lastSwitchTime != null) {
            long currentTime = pigeon.level().getGameTime();
            return (currentTime - lastSwitchTime) < 50;
        }
        return false;
    }
    public static void switchToRandomDanceAnimation(PigeonEntity pigeon) {
        int currentAnimation = pigeon.getCurrentDanceAnimation();
        int newAnimation;
        do {
            newAnimation = pigeon.getRandom().nextInt(4) + 1;
        } while (newAnimation == currentAnimation);
        pigeon.setCurrentDanceAnimation(newAnimation);
        pigeon.setLastDanceAnimation(currentAnimation);
        pigeon.setDanceSwitchCounter(pigeon.getDanceSwitchCounter() + 1);
        pigeon.resetDancePlayCount(newAnimation);
        pigeon.setDanceStartTick(pigeon.tickCount);
        notifyNearbyPigeonsOfSwitch(pigeon, findNearbyJukebox(pigeon));
    }
    public static void notifyNearbyPigeonsOfSwitch(PigeonEntity pigeon, BlockPos jukeboxPos) {
        if (jukeboxPos == null) return;
        int danceAnimation = pigeon.getCurrentDanceAnimation();
        String jukeboxKey = PigeonDanceManager.posToKey(jukeboxPos);
        PigeonDanceManager.jukeboxLastSwitchTimes.put(jukeboxKey, pigeon.level().getGameTime());
        PigeonDanceManager.jukeboxDanceAnimations.put(jukeboxKey, danceAnimation);
    }
    public static int getNearbyDancingPigeonCount(PigeonEntity pigeon) {
        BlockPos jukeboxPos = findNearbyJukebox(pigeon);
        if (jukeboxPos == null) return 0;
        AABB searchBox = new AABB(
            jukeboxPos.getX() - Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getY() - 8,
            jukeboxPos.getZ() - Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getX() + Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getY() + 8,
            jukeboxPos.getZ() + Constants.JUKEBOX_SEARCH_RANGE
        );
        return (int) pigeon.level().getEntitiesOfClass(PigeonEntity.class, searchBox)
            .stream()
            .filter(p -> p.isDancing() && p.getDanceType() == DanceType.JUKEBOX)
            .count();
    }
}

