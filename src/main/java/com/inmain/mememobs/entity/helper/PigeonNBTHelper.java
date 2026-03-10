package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * 鸽子 NBT 保存/读取系统助手
 * 处理所有与数据序列化相关的逻辑
 */
public class PigeonNBTHelper {
    
    /**
     * 保存驯服相关数据到 NBT
     */
    public static void saveTameData(PigeonEntity pigeon, CompoundTag tag) {
        tag.putBoolean("IsTamed", pigeon.isTamed());
        if (pigeon.getOwnerUUID() != null) {
            tag.putUUID("OwnerUUID", pigeon.getOwnerUUID());
        }
        
        tag.putBoolean("IsSitting", pigeon.isSitting());
        
        tag.putBoolean("IsFlyingToOwner", pigeon.isFlyingToOwner());
        
        tag.putInt("FlightPhase", ((IPigeonFlightState)pigeon).getFlightPhase());
    }
    
    /**
     * 从 NBT 读取驯服相关数据
     */
    public static void loadTameData(PigeonEntity pigeon, CompoundTag tag) {
        boolean tamed = tag.getBoolean("IsTamed");
        pigeon.setTamed(tamed);
        
        if (tag.hasUUID("OwnerUUID")) {
            var uuid = tag.getUUID("OwnerUUID");
            pigeon.setOwnerUUID(uuid);
        }
        
        pigeon.setSitting(tag.getBoolean("IsSitting"));
        
        pigeon.setFlyingToOwner(tag.getBoolean("IsFlyingToOwner"));
        
        if (pigeon instanceof IPigeonFlightState flightState) {
            flightState.setFlightPhase(tag.getInt("FlightPhase"));
        }
    }
    
    /**
     * 保存舞蹈相关数据到 NBT
     */
    public static void saveDanceData(PigeonEntity pigeon, CompoundTag tag) {
        tag.putBoolean("IsDancing", pigeon.isDancing());
        tag.putInt("DanceEndTick", pigeon.getDanceEndTick());
        tag.putString("DanceType", pigeon.getDanceType().name());
        tag.putInt("CurrentDanceAnimation", pigeon.getCurrentDanceAnimation());
        tag.putInt("LastDanceAnimation", pigeon.getLastDanceAnimation());
        tag.putInt("DanceSwitchCounter", pigeon.getDanceSwitchCounter());
    }
    
    /**
     * 从 NBT 读取舞蹈相关数据
     */
    public static void loadDanceData(PigeonEntity pigeon, CompoundTag tag) {
        boolean isDancing = tag.getBoolean("IsDancing");
        int danceEndTick = tag.getInt("DanceEndTick");
        String danceTypeName = tag.getString("DanceType");

        pigeon.getEntityData().set(PigeonEntity.DATA_IS_DANCING, isDancing);
        pigeon.getEntityData().set(PigeonEntity.DATA_DANCE_END_TICK, danceEndTick);

        if (!danceTypeName.isEmpty()) {
            try {
                DanceType danceType = DanceType.valueOf(danceTypeName);
                pigeon.getEntityData().set(PigeonEntity.DATA_DANCE_TYPE, danceType.name());
            } catch (IllegalArgumentException e) {
                pigeon.getEntityData().set(PigeonEntity.DATA_DANCE_TYPE, DanceType.NONE.name());
            }
        } else {
            pigeon.getEntityData().set(PigeonEntity.DATA_DANCE_TYPE, DanceType.NONE.name());
        }

        int currentDanceAnimation = tag.getInt("CurrentDanceAnimation");
        int lastDanceAnimation = tag.getInt("LastDanceAnimation");
        int danceSwitchCounter = tag.getInt("DanceSwitchCounter");
        
        if (currentDanceAnimation >= 1 && currentDanceAnimation <= 4) {
            pigeon.getEntityData().set(PigeonEntity.DATA_CURRENT_DANCE_ANIMATION, currentDanceAnimation);
        } else {
            pigeon.getEntityData().set(PigeonEntity.DATA_CURRENT_DANCE_ANIMATION, 1);
        }
        
        if (lastDanceAnimation >= 0 && lastDanceAnimation <= 4) {
            pigeon.getEntityData().set(PigeonEntity.DATA_LAST_DANCE_ANIMATION, lastDanceAnimation);
        } else {
            pigeon.getEntityData().set(PigeonEntity.DATA_LAST_DANCE_ANIMATION, 0);
        }
        
        pigeon.getEntityData().set(PigeonEntity.DATA_DANCE_SWITCH_COUNTER, Math.max(danceSwitchCounter, 0));
    }
    
    /**
     * 保存移动动画状态到 NBT
     */
    public static void saveMovementData(PigeonEntity pigeon, CompoundTag tag) {
        tag.putBoolean("IsWalking", pigeon.isWalking());
        tag.putBoolean("IsRunning", pigeon.isRunning());
        tag.putBoolean("IsFollowing", pigeon.isFollowing());
    }
    
    /**
     * 从 NBT 读取移动动画状态
     */
    public static void loadMovementData(PigeonEntity pigeon, CompoundTag tag) {
        pigeon.getEntityData().set(PigeonEntity.DATA_IS_WALKING, tag.getBoolean("IsWalking"));
        pigeon.getEntityData().set(PigeonEntity.DATA_IS_RUNNING, tag.getBoolean("IsRunning"));
        pigeon.getEntityData().set(PigeonEntity.DATA_IS_FOLLOWING, tag.getBoolean("IsFollowing"));
    }
}
