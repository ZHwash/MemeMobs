package com.inmain.mememobs.entity.equipment;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
public class PigeonInventory {
    public static final int SLOT_COUNT = 4;
    private final ItemStack[] equipment = new ItemStack[SLOT_COUNT];
    public PigeonInventory() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            equipment[i] = ItemStack.EMPTY;
        }
    }
    public ItemStack getEquipment(PigeonEquipmentSlot slot) {
        return equipment[slot.getIndex()];
    }
    public ItemStack setEquipment(PigeonEquipmentSlot slot, ItemStack stack) {
        ItemStack oldStack = equipment[slot.getIndex()];
        equipment[slot.getIndex()] = stack.isEmpty() ? ItemStack.EMPTY : stack;
        return oldStack;
    }
    public boolean isEmpty() {
        for (ItemStack stack : equipment) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    public CompoundTag saveNBT(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ListTag listTag = new ListTag();
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!equipment[i].isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte("Slot", (byte) i);
                equipment[i].save(registries, itemTag);
                listTag.add(itemTag);
            }
        }
        tag.put("Equipment", listTag);
        return tag;
    }
    public void loadNBT(HolderLookup.Provider registries, CompoundTag tag) {
        clear();
        if (tag.contains("Equipment", 9)) { // 9 = ListTag
            try {
                ListTag listTag = tag.getList("Equipment", 10); // 10 = CompoundTag
                for (int i = 0; i < listTag.size(); i++) {
                    try {
                        CompoundTag itemTag = listTag.getCompound(i);
                        byte slot = itemTag.getByte("Slot");
                        if (slot >= 0 && slot < SLOT_COUNT) {
                            equipment[slot] = ItemStack.parseOptional(registries, itemTag);
                        }
                    } catch (Exception e) {
                        // 忽略单个槽位加载错误
                    }
                }
            } catch (Exception e) {
                // 忽略装备列表加载错误
            }
        }
    }
    public void clear() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            equipment[i] = ItemStack.EMPTY;
        }
    }
    public void copyFrom(PigeonInventory other) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            this.equipment[i] = other.equipment[i].copy();
        }
    }
}

