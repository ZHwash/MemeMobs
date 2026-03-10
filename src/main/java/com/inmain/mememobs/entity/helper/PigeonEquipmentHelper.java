package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import com.inmain.mememobs.entity.equipment.PigeonInventory;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.ItemStack;
public class PigeonEquipmentHelper {
    private static final EntityDataAccessor<CompoundTag> DATA_EQUIPMENT =
        SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private final PigeonInventory inventory;
    private final PigeonEntity pigeon;
    public PigeonEquipmentHelper(PigeonEntity pigeon) {
        this.pigeon = pigeon;
        this.inventory = new PigeonInventory();
    }
    public static void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_EQUIPMENT, new CompoundTag());
    }
    public ItemStack getEquipment(PigeonEquipmentSlot slot) {
        return inventory.getEquipment(slot);
    }
    public boolean setEquipment(PigeonEquipmentSlot slot, ItemStack stack) {
        if (pigeon.level().isClientSide) {
            return false;
        }
        ItemStack oldStack = inventory.setEquipment(slot, stack);
        if (!ItemStack.matches(oldStack, stack)) {
            syncToClient();
            onEquipmentChanged(slot, oldStack, stack);
        }
        return true;
    }
    public void loadFromNBT(CompoundTag compound) {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        if (compound.contains("Equipment", 10)) {
            inventory.loadNBT(registries, compound.getCompound("Equipment"));
        }
    }
    public void saveToNBT(CompoundTag compound) {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        if (!inventory.isEmpty()) {
            compound.put("Equipment", inventory.saveNBT(registries));
        }
    }
    public void syncToClient() {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        CompoundTag tag = inventory.saveNBT(registries);
        pigeon.getEntityData().set(DATA_EQUIPMENT, tag);
    }
    public void updateFromServer() {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        CompoundTag tag = pigeon.getEntityData().get(DATA_EQUIPMENT);
        if (tag != null && !tag.isEmpty()) {
            inventory.loadNBT(registries, tag);
        }
    }
    public boolean hasEquipment() {
        return !inventory.isEmpty();
    }
    public boolean hasEquipment(PigeonEquipmentSlot slot) {
        return !getEquipment(slot).isEmpty();
    }
    public void clearAllEquipment() {
        inventory.clear();
        syncToClient();
    }
    public void copyFrom(PigeonEquipmentHelper other) {
        inventory.copyFrom(other.inventory);
    }
    protected void onEquipmentChanged(PigeonEquipmentSlot slot,
                                    ItemStack oldStack,
                                    ItemStack newStack) {
        if (!newStack.isEmpty()) {
            pigeon.playEquipSound(newStack);
        }
        if (!pigeon.level().isClientSide) {
            pigeon.spawnEquipParticles(slot, !oldStack.isEmpty());
        }
    }
    public PigeonInventory getInventory() {
        return inventory;
    }
}

