package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
public class PigeonItemHelper {
    private static final TagKey<Item> CORN_SEEDS_TAG = TagKey.create(
        Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath("forge", "seeds/corn")
    );
    public static boolean isCornItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModItems.CORN_KERNELS.get())) {
            return true;
        }
        String itemName = stack.getItem().toString().toLowerCase();
        if (itemName.contains("corn") && (itemName.contains("kernel") || itemName.contains("seed"))) {
            return true;
        }
        return stack.is(CORN_SEEDS_TAG);
    }
    public static boolean hasCornInHand(net.minecraft.world.entity.player.Player player) {
        return isCornItem(player.getMainHandItem()) || isCornItem(player.getOffhandItem());
    }
}

