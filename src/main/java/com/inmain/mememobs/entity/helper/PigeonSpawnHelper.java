package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.PigeonColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.AABB;
import java.util.List;

/**
 * 鸽子生物生成助手
 * 处理所有与鸽子生成相关的逻辑
 */
public class PigeonSpawnHelper {
    
    /**
     * 检查鸽子生成规则
     * @SuppressWarnings("unchecked") 添加泛型类型转换抑制警告
     */
    @SuppressWarnings("unchecked")
    public static boolean checkPigeonSpawnRules(EntityType<?> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return Animal.checkAnimalSpawnRules((EntityType<? extends Animal>)type, level, spawnType, pos, random);
    }
    
    /**
     * 获取合适的生成颜色，确保不生成chicken 幼体
     * chick 是 chicken 繁殖后的正常幼体，chicken 是成年体
     */
    public static PigeonColor getAppropriateSpawnColor(PigeonEntity pigeon, ServerLevelAccessor level, MobSpawnType spawnType) {
        boolean isBredOffspring = spawnType == MobSpawnType.BREEDING;
        if (isBredOffspring) {
            return null;
        }
        AABB searchBox = new AABB(
            pigeon.getX() - 8, pigeon.getY() - 4, pigeon.getZ() - 8,
            pigeon.getX() + 8, pigeon.getY() + 4, pigeon.getZ() + 8
        );

        List<PigeonEntity> nearbyPigeons = level.getEntitiesOfClass(PigeonEntity.class, searchBox);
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
    
    /**
     * 生成幼鸽（从蛋中孵化）
     */
    public static void spawnBabyPigeons(Level level, net.minecraft.world.entity.Entity eggSource, boolean isVanillaEgg) {
        int spawnCount = level.random.nextInt(8) == 0 ? 1 : 0;
        if (spawnCount > 0 && level.random.nextInt(32) == 0) {
            spawnCount = 4;
        }
        for (int i = 0; i < spawnCount; i++) {
            PigeonEntity pigeon = ModEntities.CRAZY_PIGEON.get().create(level);
            if (pigeon != null) {
                pigeon.setBaby(true);
                PigeonColor color = isVanillaEgg ? getPigeonColorForVanillaEgg(level.random)
                                                  : getPigeonColorForModEgg(level.random);
                pigeon.setColor(color);
                pigeon.moveTo(eggSource.getX(), eggSource.getY(), eggSource.getZ(), eggSource.getYRot(), 0.0F);
                level.addFreshEntity(pigeon);
            }
        }
    }
    
    private static PigeonColor getPigeonColorForVanillaEgg(RandomSource random) {
        PigeonColor[] allBabyColors = {PigeonColor.BLUE, PigeonColor.RED, PigeonColor.CHICK};
        return allBabyColors[random.nextInt(allBabyColors.length)];
    }
    
    private static PigeonColor getPigeonColorForModEgg(RandomSource random) {
        PigeonColor[] nonChickColors = {PigeonColor.BLUE, PigeonColor.RED};
        return nonChickColors[random.nextInt(nonChickColors.length)];
    }
}
