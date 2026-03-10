package com.inmain.mememobs.item.equipment;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
public class PigeonBackpackItem extends PigeonEquipmentItem {
    private final int inventorySize;
    public PigeonBackpackItem(Properties properties, int size) {
        super(properties, PigeonEquipmentSlot.BACKPACK, EquipmentRarity.UNCOMMON);
        this.inventorySize = size;
    }
    public int getInventorySize() {
        return inventorySize;
    }
    @Override
    protected void appendEquipmentTooltip(ItemStack stack, TooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
            "item.meme_mobs.pigeon_backpack.capacity",
            inventorySize
        ).withStyle(net.minecraft.ChatFormatting.GREEN));
        tooltip.add(Component.translatable(
            "item.meme_mobs.pigeon_backpack.description"
        ).withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}

