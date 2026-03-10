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

/**
 * 鸽子装备系统助手
 * 独立管理鸽子的装备槽、数据同步和 NBT 保存
 */
public class PigeonEquipmentHelper {
    
    private final PigeonInventory inventory;
    private final PigeonEntity pigeon;
    
    public PigeonEquipmentHelper(PigeonEntity pigeon) {
        this.pigeon = pigeon;
        this.inventory = new PigeonInventory();
    }
    
    /**
     * 获取数据同步器 ID
     */
    public static EntityDataAccessor<CompoundTag> getEquipmentDataAccessor() {
        return PigeonEntity.DATA_EQUIPMENT;
    }
        
    /**
     * 初始化数据同步器
     */
    public static void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PigeonEntity.DATA_EQUIPMENT, new CompoundTag());
    }
    
    /**
     * 获取指定槽位的装备
     */
    public ItemStack getEquipment(PigeonEquipmentSlot slot) {
        return inventory.getEquipment(slot);
    }
    
    /**
     * 设置指定槽位的装备
     */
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
    
    /**
     * 从 NBT 加载装备数据
     */
    public void loadFromNBT(CompoundTag compound) {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        
        if (compound.contains("Equipment", 10)) {
            inventory.loadNBT(registries, compound.getCompound("Equipment"));
        }
    }
    
    /**
     * 保存装备数据到 NBT
     */
    public void saveToNBT(CompoundTag compound) {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        
        if (!inventory.isEmpty()) {
            compound.put("Equipment", inventory.saveNBT(registries));
        }
    }
    
    /**
     * 同步装备数据到客户端
     */
    public void syncToClient() {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        CompoundTag tag = inventory.saveNBT(registries);
        pigeon.getEntityData().set(PigeonEntity.DATA_EQUIPMENT, tag);
    }
    
    /**
     * 从服务器数据更新客户端
     * 在客户端实体上调用
     */
    public void updateFromServer() {
        if (pigeon.level() == null) return;
        HolderLookup.Provider registries = pigeon.level().registryAccess();
        CompoundTag tag = pigeon.getEntityData().get(PigeonEntity.DATA_EQUIPMENT);
        if (tag != null && !tag.isEmpty()) {
            inventory.loadNBT(registries, tag);
        }
    }
    
    /**
     * 检查是否有装备
     */
    public boolean hasEquipment() {
        return !inventory.isEmpty();
    }
    
    /**
     * 检查特定槽位是否有装备
     */
    public boolean hasEquipment(PigeonEquipmentSlot slot) {
        return !getEquipment(slot).isEmpty();
    }
    
    /**
     * 清除所有装备
     */
    public void clearAllEquipment() {
        inventory.clear();
        syncToClient();
    }
    
    /**
     * 复制另一个鸽子的装备
     */
    public void copyFrom(PigeonEquipmentHelper other) {
        inventory.copyFrom(other.inventory);
    }
    
    /**
     * 装备变化时的回调
     */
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
    
    /**
     * 获取装备库存（用于 GUI 等）
     */
    public PigeonInventory getInventory() {
        return inventory;
    }
}
