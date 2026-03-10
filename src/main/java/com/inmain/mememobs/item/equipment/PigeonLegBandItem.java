package com.inmain.mememobs.item.equipment;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
public class PigeonLegBandItem extends PigeonEquipmentItem {
    private final net.minecraft.world.item.DyeColor bandColor;
    public PigeonLegBandItem(Properties properties,
                            net.minecraft.world.item.DyeColor color) {
        super(properties, PigeonEquipmentSlot.LEG_BAND, EquipmentRarity.COMMON);
        this.bandColor = color;
    }
    public net.minecraft.world.item.DyeColor getBandColor() {
        return bandColor;
    }
    @Override
    protected String getSlotName() {
        return Component.translatable(
            "item.meme_mobs.pigeon_leg_band.color",
            Component.translatable("color.minecraft." + bandColor.getName()).getString()
        ).getString();
    }
    @Override
    protected void appendEquipmentTooltip(ItemStack stack, TooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
            "item.meme_mobs.pigeon_leg_band.description"
        ).withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}

