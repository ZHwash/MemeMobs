package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.PigeonColor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.AABB;
import java.util.List;
public class PigeonSpawnHelper {
    @SuppressWarnings("unchecked")
    public static boolean checkPigeonSpawnRules(EntityType<?> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return Animal.checkAnimalSpawnRules((EntityType<? extends Animal>)type, level, spawnType, pos, random);
    }
}

