package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.item.ModItems;
import com.inmain.mememobs.util.Constants;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
public class PigeonEggLayingHelper {
    public static void handleEggLaying(PigeonEntity pigeon) {
        int eggLayTime = pigeon.getEntityData().get(PigeonEntity.DATA_EGG_LAY_TIME);
        if (eggLayTime > 0) {
            pigeon.getEntityData().set(PigeonEntity.DATA_EGG_LAY_TIME, eggLayTime - 1);
        } else {
            if (pigeon.getRandom().nextInt(1200) == 0) {
                layEgg(pigeon);
                int newTime = pigeon.getRandom().nextInt(
                    Constants.EGG_LAY_TIME_MAX -
                    Constants.EGG_LAY_TIME_MIN
                ) + Constants.EGG_LAY_TIME_MIN;
                pigeon.getEntityData().set(PigeonEntity.DATA_EGG_LAY_TIME, newTime);
            }
        }
    }
    private static void layEgg(PigeonEntity pigeon) {
        Item eggItem = getEggItem(pigeon.getColor());
        ItemStack eggStack = new ItemStack(eggItem, 1);
        pigeon.spawnAtLocation(eggStack);
    }
    private static Item getEggItem(PigeonColor color) {
        if (color == PigeonColor.CHICKEN) {
            return net.minecraft.world.item.Items.EGG;
        } else {
            return ModItems.PIGEON_EGG.get();
        }
    }
}

