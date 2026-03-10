package com.inmain.mememobs.item.equipment;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
public class PigeonGogglesItem extends PigeonEquipmentItem {
    private final GoggleType goggleType;
    public PigeonGogglesItem(Properties properties, GoggleType type) {
        super(properties, PigeonEquipmentSlot.GOGGLES, type.getRarity());
        this.goggleType = type;
    }
    public GoggleType getGoggleType() {
        return goggleType;
    }
    @Override
    protected void appendEquipmentTooltip(ItemStack stack, TooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
            goggleType.getDescriptionKey()
        ).withStyle(goggleType.getRarity().getFormatting()));
        tooltip.add(Component.translatable(
            "item.meme_mobs.pigeon_goggles.description"
        ).withStyle(net.minecraft.ChatFormatting.GRAY));
    }
    public enum GoggleType {
        NORMAL("normal", EquipmentRarity.COMMON),
        NIGHT_VISION("night_vision", EquipmentRarity.RARE),
        PROTECTION("protection", EquipmentRarity.UNCOMMON);
        private final String name;
        private final EquipmentRarity rarity;
        GoggleType(String name, EquipmentRarity rarity) {
            this.name = name;
            this.rarity = rarity;
        }
        public String getName() {
            return name;
        }
        public EquipmentRarity getRarity() {
            return rarity;
        }
        public String getDescriptionKey() {
            return "item.meme_mobs.pigeon_goggles.effect." + name;
        }
    }
}

