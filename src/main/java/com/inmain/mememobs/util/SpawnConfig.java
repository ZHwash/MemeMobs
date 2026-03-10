package com.inmain.mememobs.util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
public class SpawnConfig {
    public static final int SPAWN_WEIGHT = 20;
    public static final int MIN_GROUP_SIZE = 2;
    public static final int MAX_GROUP_SIZE = 4;
    public static final int MIN_LIGHT_LEVEL_DAY = 8;
    public static final int MAX_LIGHT_LEVEL_NIGHT = 7;
    public static final int MAX_NEARBY_ENTITIES = 8;
    public static final double SPAWN_SEARCH_RADIUS = 16.0D;
    public static final double SPAWN_SEARCH_HEIGHT = 8.0D;
    public static final long DAY_START_TIME = 0L;
    public static final long DAY_END_TIME = 12000L;
    public static final long TIME_MODULO = 24000L;
    public static boolean isDayTime(ServerLevel level) {
        long timeOfDay = level.getDayTime() % TIME_MODULO;
        return timeOfDay >= DAY_START_TIME && timeOfDay < DAY_END_TIME;
    }
    public static int getLightLevel(LevelAccessor level, BlockPos pos) {
        return level.getBrightness(LightLayer.SKY, pos.above()) +
               level.getBrightness(LightLayer.BLOCK, pos.above());
    }
    @SuppressWarnings("unchecked")
    public static boolean isAreaOvercrowded(LevelAccessor level, BlockPos pos, Class<? extends Entity> entityType) {
        AABB searchArea = new AABB(pos).inflate(SPAWN_SEARCH_RADIUS, SPAWN_SEARCH_HEIGHT, SPAWN_SEARCH_RADIUS);
        return level.getEntitiesOfClass((Class<Entity>) entityType, searchArea).size() >= MAX_NEARBY_ENTITIES;
    }
    public static int getRandomGroupSize(RandomSource random) {
        return MIN_GROUP_SIZE + random.nextInt(MAX_GROUP_SIZE - MIN_GROUP_SIZE + 1);
    }
}

