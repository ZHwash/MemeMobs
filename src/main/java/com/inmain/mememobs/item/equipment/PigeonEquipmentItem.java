package com.inmain.mememobs.item.equipment;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
public abstract class PigeonEquipmentItem extends Item {
    protected final PigeonEquipmentSlot equipmentSlot;
    protected final EquipmentRarity rarity;
    public PigeonEquipmentItem(Properties properties,
                               PigeonEquipmentSlot slot,
                               EquipmentRarity rarity) {
        super(properties);
        this.equipmentSlot = slot;
        this.rarity = rarity;
    }
    public PigeonEquipmentSlot getEquipmentSlot() {
        return equipmentSlot;
    }
    public EquipmentRarity getRarity() {
        return rarity;
    }
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
            "item.meme_mobs.pigeon_equipment.slot",
            getSlotName()
        ).withStyle(getRarity().getFormatting()));
        appendEquipmentTooltip(stack, context, tooltip, flag);
    }
    protected String getSlotName() {
        return switch (equipmentSlot) {
            case LEG_BAND -> "leg_band";
            case BACKPACK -> "backpack";
            case GOGGLES -> "goggles";
            case HELMET -> "helmet";
        };
    }
    protected void appendEquipmentTooltip(ItemStack stack, TooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
    }
    public enum EquipmentRarity {
        COMMON("common", 0xFFFFFF, net.minecraft.ChatFormatting.WHITE),
        UNCOMMON("uncommon", 0x55FF55, net.minecraft.ChatFormatting.GREEN),
        RARE("rare", 0x5555FF, net.minecraft.ChatFormatting.BLUE),
        EPIC("epic", 0xFF55FF, net.minecraft.ChatFormatting.LIGHT_PURPLE),
        LEGENDARY("legendary", 0xFFAA00, net.minecraft.ChatFormatting.GOLD);
        private final String name;
        private final int color;
        private final net.minecraft.ChatFormatting formatting;
        EquipmentRarity(String name, int color, net.minecraft.ChatFormatting formatting) {
            this.name = name;
            this.color = color;
            this.formatting = formatting;
        }
        public String getName() {
            return name;
        }
        public int getColorValue() {
            return color;
        }
        public net.minecraft.ChatFormatting getFormatting() {
            return formatting;
        }
    }
}

