package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.PigeonColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
public class PigeonNBTHelper {
    public static void saveTameData(PigeonEntity pigeon, CompoundTag tag) {
        tag.putBoolean("IsTamed", pigeon.isTamed());
        if (pigeon.getOwnerUUID() != null) {
            tag.putUUID("OwnerUUID", pigeon.getOwnerUUID());
        }
        tag.putBoolean("IsSitting", pigeon.isSitting());
        tag.putBoolean("IsFlyingToOwner", pigeon.isFlyingToOwner());
        tag.putInt("FlightPhase", ((IPigeonFlightState)pigeon).getFlightPhase());
    }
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
    public static void saveDanceData(PigeonEntity pigeon, CompoundTag tag) {
        tag.putBoolean("IsDancing", pigeon.isDancing());
        tag.putInt("DanceEndTick", pigeon.getDanceEndTick());
        tag.putString("DanceType", pigeon.getDanceType().name());
        tag.putInt("CurrentDanceAnimation", pigeon.getCurrentDanceAnimation());
        tag.putInt("LastDanceAnimation", pigeon.getLastDanceAnimation());
        tag.putInt("DanceSwitchCounter", pigeon.getDanceSwitchCounter());
    }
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
                MemeMobs.LOGGER.warn("加载无效的舞蹈类型：'{}'，使用默认值 NONE。鸽子 UUID: {}",
                    danceTypeName, pigeon.getUUID());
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
            if (currentDanceAnimation < 1 || currentDanceAnimation > 4) {
            }
            pigeon.getEntityData().set(PigeonEntity.DATA_CURRENT_DANCE_ANIMATION, 1);
        }
        if (lastDanceAnimation >= 0 && lastDanceAnimation <= 4) {
            pigeon.getEntityData().set(PigeonEntity.DATA_LAST_DANCE_ANIMATION, lastDanceAnimation);
        } else {
            if (lastDanceAnimation < 0 || lastDanceAnimation > 4) {
            }
            pigeon.getEntityData().set(PigeonEntity.DATA_LAST_DANCE_ANIMATION, 0);
        }
        pigeon.getEntityData().set(PigeonEntity.DATA_DANCE_SWITCH_COUNTER, Math.max(danceSwitchCounter, 0));
    }
    public static void saveMovementData(PigeonEntity pigeon, CompoundTag tag) {
        tag.putBoolean("IsWalking", pigeon.isWalking());
        tag.putBoolean("IsRunning", pigeon.isRunning());
        tag.putBoolean("IsFollowing", pigeon.isFollowing());
    }
    public static void loadMovementData(PigeonEntity pigeon, CompoundTag tag) {
        pigeon.getEntityData().set(PigeonEntity.DATA_IS_WALKING, tag.getBoolean("IsWalking"));
        pigeon.getEntityData().set(PigeonEntity.DATA_IS_RUNNING, tag.getBoolean("IsRunning"));
        pigeon.getEntityData().set(PigeonEntity.DATA_IS_FOLLOWING, tag.getBoolean("IsFollowing"));
    }
    public static void loadAllData(PigeonEntity pigeon, CompoundTag tag) {
        try {
            String colorName = tag.getString("PigeonColor");
            if (!colorName.isEmpty()) {
                try {
                    pigeon.setColor(PigeonColor.valueOf(colorName));
                } catch (IllegalArgumentException e) {
                    MemeMobs.LOGGER.warn("加载无效的鸽子颜色：'{}'，使用随机颜色。鸽子 UUID: {}",
                        colorName, pigeon.getUUID());
                    pigeon.setColor(PigeonColor.getAdultRandom());
                }
            } else {
                pigeon.setColor(PigeonColor.getAdultRandom());
            }
            loadDanceData(pigeon, tag);
            loadMovementData(pigeon, tag);
            loadTameData(pigeon, tag);
            pigeon.setTemper(tag.getInt("Temper"));
            if (tag.contains("LegBandColor", 99)) {
                pigeon.setLegBandColor(net.minecraft.world.item.DyeColor.byId(tag.getInt("LegBandColor")));
            }
            if (pigeon.getEquipmentHelper() != null) {
                pigeon.getEquipmentHelper().loadFromNBT(tag);
            }
        } catch (Exception e) {
            MemeMobs.LOGGER.error("加载鸽子 NBT 数据时发生严重错误！UUID: {}", pigeon.getUUID(), e);
        }
    }
    public static PigeonColor getAppropriateSpawnColor(PigeonEntity pigeon, ServerLevelAccessor level, MobSpawnType spawnType) {
        boolean isBredOffspring = spawnType == MobSpawnType.BREEDING;
        if (isBredOffspring) {
            return null;
        }
        var searchBox = new net.minecraft.world.phys.AABB(
            pigeon.getX() - 8, pigeon.getY() - 4, pigeon.getZ() - 8,
            pigeon.getX() + 8, pigeon.getY() + 4, pigeon.getZ() + 8
        );
        var nearbyPigeons = level.getEntitiesOfClass(PigeonEntity.class, searchBox);
        boolean hasChickOrChickenNearby = nearbyPigeons.stream()
                .anyMatch(p -> p.getColor() == PigeonColor.CHICK ||
                              p.getColor() == PigeonColor.CHICKEN);
        if (pigeon.isBaby()) {
            return PigeonColor.CHICK;
        }
        if (hasChickOrChickenNearby) {
            return level.getRandom().nextBoolean() ? PigeonColor.CHICK : PigeonColor.getAdultRandom();
        } else {
            return PigeonColor.getAdultRandom();
        }
    }
}

