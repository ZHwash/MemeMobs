package com.inmain.mememobs.item.equipment;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
public class PigeonHelmetItem extends PigeonEquipmentItem {
    private final int defenseLevel;
    private final HelmetMaterial material;
    public PigeonHelmetItem(Properties properties, HelmetMaterial material) {
        super(properties, PigeonEquipmentSlot.HELMET, material.getRarity());
        this.material = material;
        this.defenseLevel = material.getDefense();
    }
    public int getDefenseLevel() {
        return defenseLevel;
    }
    public HelmetMaterial getMaterial() {
        return material;
    }
    @Override
    protected void appendEquipmentTooltip(ItemStack stack, TooltipContext context,
                                         List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(
            "item.meme_mobs.pigeon_helmet.defense",
            defenseLevel
        ).withStyle(net.minecraft.ChatFormatting.GREEN));
        tooltip.add(Component.translatable(
            material.getDescriptionKey()
        ).withStyle(material.getRarity().getFormatting()));
    }
    public enum HelmetMaterial {
        LEATHER("leather", EquipmentRarity.COMMON, 1),
        IRON("iron", EquipmentRarity.UNCOMMON, 2),
        GOLD("gold", EquipmentRarity.RARE, 1),
        DIAMOND("diamond", EquipmentRarity.EPIC, 3),
        NETHERITE("netherite", EquipmentRarity.LEGENDARY, 4);
        private final String name;
        private final EquipmentRarity rarity;
        private final int defense;
        HelmetMaterial(String name, EquipmentRarity rarity, int defense) {
            this.name = name;
            this.rarity = rarity;
            this.defense = defense;
        }
        public String getName() {
            return name;
        }
        public EquipmentRarity getRarity() {
            return rarity;
        }
        public int getDefense() {
            return defense;
        }
        public String getDescriptionKey() {
            return "item.meme_mobs.pigeon_helmet.material." + name;
        }
    }
}

