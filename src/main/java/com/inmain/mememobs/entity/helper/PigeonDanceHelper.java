package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.event.PigeonDanceManager;
import com.inmain.mememobs.util.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 处理所有与舞蹈相关的逻辑
 */
public class PigeonDanceHelper {
    
    /**
     * 检查是否可以开始跳舞
     */
    public static boolean canStartDancing(PigeonEntity pigeon, DanceType danceType) {
        if (pigeon.isDancing()) {
            // 已经在跳舞，检查是否是同一种舞蹈
            return pigeon.getDanceType() == danceType;
        }
        return true;
    }
    
    /**
     * 开始跳舞
     */
    public static void startDancing(PigeonEntity pigeon, DanceType danceType, int duration) {
        pigeon.setDancing(true);
        pigeon.setDanceType(danceType);
        pigeon.setDanceEndTick(pigeon.tickCount + duration);
        
        // 重置舞蹈播放次数
        pigeon.resetAllDancePlayCounts();
    }
    
    /**
     * 停止跳舞
     */
    public static void stopDancing(PigeonEntity pigeon) {
        pigeon.setDancing(false);
        pigeon.setDanceType(DanceType.NONE);
        pigeon.setDanceEndTick(0);
    }
    
    /**
     * 检查舞蹈是否应该结束
     */
    public static boolean shouldStopDancing(PigeonEntity pigeon) {
        if (!pigeon.isDancing()) {
            return false;
        }
        
        // 检查舞蹈持续时间是否结束
        int danceEndTick = pigeon.getDanceEndTick();
        if (danceEndTick > 0 && pigeon.tickCount >= danceEndTick) {
            return true;
        }
        
        // 仅领头鸽需要检查是否跟随唱片机切换
        // 非领头鸽由 handleAutonomousDanceSwitching 负责同步，不需要在此检查
        if (pigeon.getDanceType() == DanceType.JUKEBOX) {
            if (isLeadPigeon(pigeon)) {
                return shouldFollowLeadPigeonSwitch(pigeon);
            }
        }
        
        return false;
    }
    
    /**
     * 检查是否是领头鸽
     */
    private static boolean isLeadPigeon(PigeonEntity pigeon) {
        if (pigeon.level() instanceof ServerLevel serverLevel) {
            BlockPos jukeboxPos = pigeon.findNearbyJukebox();
            if (jukeboxPos != null) {
                String jukeboxKey = com.inmain.mememobs.event.PigeonDanceManager.posToKey(jukeboxPos);
                UUID leadPigeonUUID = com.inmain.mememobs.event.PigeonDanceManager.jukeboxLeadPigeons.get(jukeboxKey);
                if (leadPigeonUUID != null) {
                    return pigeon.getUUID().equals(leadPigeonUUID);
                }
            }
        }
        return false;
    }
    
    /**
     * 检查是否应该跟随领头鸽的舞蹈切换
     */
    public static boolean shouldFollowLeadPigeonSwitch(PigeonEntity pigeon) {
        if (pigeon.level() instanceof ServerLevel serverLevel) {
            BlockPos jukeboxPos = pigeon.findNearbyJukebox();
            if (jukeboxPos != null) {
                String jukeboxKey = PigeonDanceManager.posToKey(jukeboxPos);
                Long lastSwitchTime = PigeonDanceManager.jukeboxLastSwitchTimes.get(jukeboxKey);
                if (lastSwitchTime != null) {
                    long timeSinceSwitch = serverLevel.getGameTime() - lastSwitchTime;
                    // 如果在最近 100tick 内发生了切换，考虑跟随
                    return timeSinceSwitch <= 100;
                }
            }
        }
        return false;
    }
}
