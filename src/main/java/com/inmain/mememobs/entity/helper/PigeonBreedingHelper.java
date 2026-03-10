package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
public class PigeonBreedingHelper {
    public static PigeonEntity getBreedOffspring(PigeonEntity parent1, PigeonEntity parent2, ServerLevel level) {
        if (!(parent2 instanceof PigeonEntity otherPigeon)) {
            MemeMobs.LOGGER.info("繁殖失败：otherParent 不是 PigeonEntity 类型");
            return null;
        }
        PigeonEntity baby = ModEntities.CRAZY_PIGEON.get().create(level);
        if (baby == null) {
            MemeMobs.LOGGER.info("繁殖失败：无法创建子代鸽子");
            return null;
        }
        baby.setBaby(true);
        PigeonColor thisColor = parent1.getColor();
        PigeonColor otherColor = otherPigeon.getColor();
        MemeMobs.LOGGER.info("繁殖检查：thisColor={}, otherColor={}", thisColor, otherColor);
        if (thisColor == PigeonColor.CHICK || otherColor == PigeonColor.CHICK) {
            MemeMobs.LOGGER.info("禁止 chick类型繁殖");
            return null;
        }
        if (thisColor == PigeonColor.CHICKEN && otherColor == PigeonColor.CHICKEN) {
            MemeMobs.LOGGER.info("chicken + chicken 繁殖成功，生成chick");
            baby.setColor(PigeonColor.CHICK);
        }
        else if ((thisColor == PigeonColor.BLUE || thisColor == PigeonColor.RED)
                && (otherColor == PigeonColor.BLUE || otherColor == PigeonColor.RED)) {
            MemeMobs.LOGGER.info("普通颜色繁殖：生成父母类型之一");
            baby.setColor(parent1.getRandom().nextBoolean() ? thisColor : otherColor);
        }
        else {
            MemeMobs.LOGGER.info("禁止跨类型繁殖：this={}, other={}", thisColor, otherColor);
            return null;
        }
        return baby;
    }
}

