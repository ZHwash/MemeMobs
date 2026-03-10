package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.item.ModItems;
import com.inmain.mememobs.util.Constants;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 鸽子玩家交互助手
 * 处理所有与玩家右键交互相关的逻辑
 */
public class PigeonInteractionHelper {
    
    /**
     * 处理玩家与鸽子的交互（主方法）
     * @param pigeon 鸽子实体
     * @param player 玩家实体
     * @param hand 交互的手
     * @param stack 玩家手中的物品
     * @return 交互结果
     */
    public static InteractionResult handleMobInteract(PigeonEntity pigeon, Player player, 
            net.minecraft.world.InteractionHand hand, ItemStack stack) {
        if (isCornItem(stack)) {
            return handleFeeding(pigeon, player, hand, stack);
        }
        
        if (stack.is(ModItems.CORN_BUG.get())) {
            return handleTaming(pigeon, player, hand, stack);
        }
        
        if (stack.getItem() instanceof net.minecraft.world.item.DyeItem) {
            return handleDyeInteraction(pigeon, player, hand, stack);
        }
        
        if (stack.isEmpty() && pigeon.isTamed()) {
            return handleEmptyHandInteraction(pigeon, player);
        }
        
        return InteractionResult.PASS;
    }
    
    /**
     * 检查物品是否为玉米种子（公开静态方法，供外部调用）
     */
    public static boolean isCornItemStatic(ItemStack stack) {
        if (stack.is(ModItems.CORN_KERNELS.get())) {
            return true;
        }
        
        String itemName = stack.getItem().toString().toLowerCase();
        if (itemName.contains("corn") && (itemName.contains("kernel") || itemName.contains("seed"))) {
            return true;
        }
        
        return stack.is(CORN_SEEDS_TAG);
    }
    
    /**
     * 检查物品是否为玉米种子
     */
    private static boolean isCornItem(ItemStack stack) {
        if (stack.is(ModItems.CORN_KERNELS.get())) {
            return true;
        }
        
        String itemName = stack.getItem().toString().toLowerCase();
        if (itemName.contains("corn") && (itemName.contains("kernel") || itemName.contains("seed"))) {
            return true;
        }
        
        return stack.is(PigeonInteractionHelper.CORN_SEEDS_TAG);
    }
    
    private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> CORN_SEEDS_TAG = 
        net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, 
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("forge", "seeds/corn"));
    
    /**
     * 处理喂食逻辑（手持玉米粒）
     */
    private static InteractionResult handleFeeding(PigeonEntity pigeon, Player player, 
            net.minecraft.world.InteractionHand hand, ItemStack stack) {
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        
        if (!pigeon.level().isClientSide) {
            pigeon.playCooSound();
        }
        
        if (pigeon.level().isClientSide) {
            spawnFeedingParticles(pigeon);
        }
        
        if (pigeon.getColor() == PigeonColor.CHICK) {
            if (pigeon.isBaby()) {
                int currentAge = pigeon.getAge();
                int ticksUntilAdult = -currentAge;
                int secondsToGrow = AgeableMob.getSpeedUpSecondsWhenFeeding(ticksUntilAdult);
                
                pigeon.ageUp(secondsToGrow);
            } else {
                handleChickEvolution(pigeon);
            }
        } else if (pigeon.isBaby()) {
            int currentAge = pigeon.getAge();
            int ticksUntilAdult = -currentAge;
            int secondsToGrow = AgeableMob.getSpeedUpSecondsWhenFeeding(ticksUntilAdult);
            
            pigeon.ageUp(secondsToGrow);
        } else {
            if (pigeon.getAge() == 0 && !pigeon.isInLove()) {
                pigeon.setInLove(player);
            }
        }
        
        return InteractionResult.SUCCESS;
    }
    
    /**
     * 处理驯服逻辑（手持玉米虫） - 使用 TamableAnimal 原生机制
     */
    private static InteractionResult handleTaming(PigeonEntity pigeon, Player player, 
            net.minecraft.world.InteractionHand hand, ItemStack stack) {
        if (!pigeon.level().isClientSide) {
            if (pigeon.isTamed()) {
                var ownerUUID = pigeon.getOwnerUUID();
                if (ownerUUID != null && ownerUUID.equals(player.getUUID())) {
                    return InteractionResult.SUCCESS;
                } else {
                    return InteractionResult.FAIL;
                }
            }
                
            if (!player.isCreative()) {
                stack.shrink(1);
            }
                
            pigeon.increaseTemper(10);
                
            boolean tamed = pigeon.tryToTameWithCornBug(player);
                
            if (tamed) {
                pigeon.tame(player);
                
                pigeon.setSitting(true);
                pigeon.getNavigation().stop();
                
                pigeon.level().broadcastEntityEvent(pigeon, (byte)7);
            } else {
                pigeon.level().broadcastEntityEvent(pigeon, (byte)6);
            }
        }
            
        return InteractionResult.sidedSuccess(pigeon.level().isClientSide);
    }
    
    /**
     * 处理空手右键交互（切换坐下/跟随状态）
     */
    private static InteractionResult handleEmptyHandInteraction(PigeonEntity pigeon, Player player) {
        var ownerUUID = pigeon.getOwnerUUID();
        if (ownerUUID != null && ownerUUID.equals(player.getUUID())) {
            if (!pigeon.level().isClientSide) {
                if (pigeon.isSitting()) {
                    pigeon.setSitting(false);
                } else {
                    pigeon.setSitting(true);
                    pigeon.setFlyingToOwner(false);
                    pigeon.getNavigation().stop();
                    pigeon.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                }
            }
            return InteractionResult.sidedSuccess(pigeon.level().isClientSide);
        }
        return InteractionResult.PASS;
    }
    
    /**
     * 处理手持染料右键驯服鸽子的逻辑（脚环染色）
     */
    private static InteractionResult handleDyeInteraction(PigeonEntity pigeon, Player player, 
            net.minecraft.world.InteractionHand hand, ItemStack stack) {
        if (!(stack.getItem() instanceof net.minecraft.world.item.DyeItem dyeitem)) {
            return InteractionResult.PASS;
        }
        
        if (!pigeon.isTamed()) {
            return InteractionResult.PASS;
        }
        
        var ownerUUID = pigeon.getOwnerUUID();
        if (ownerUUID == null || !ownerUUID.equals(player.getUUID())) {
            return InteractionResult.PASS;
        }
        
        if (!pigeon.level().isClientSide) {
            net.minecraft.world.item.DyeColor dyecolor = dyeitem.getDyeColor();
            
            if (dyecolor != pigeon.getLegBandColor()) {
                pigeon.setLegBandColor(dyecolor);
                
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                
                return InteractionResult.SUCCESS;
            }
        }
        
        return InteractionResult.sidedSuccess(pigeon.level().isClientSide);
    }
    
    /**
     * 生成喂食粒子效果
     */
    private static void spawnFeedingParticles(PigeonEntity pigeon) {
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create();
        for (int i = 0; i < Constants.FEEDING_PARTICLE_COUNT; i++) {
            double x = pigeon.getX() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
            double y = pigeon.getY() + random.nextDouble() * pigeon.getBbHeight();
            double z = pigeon.getZ() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
            pigeon.level().addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 
                0, Constants.PARTICLE_Y_VELOCITY, 0);
        }
    }
    
    /**
     * 生成驯服粒子效果
     */
    private static void spawnTamingParticles(PigeonEntity pigeon) {
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create();
        for (int i = 0; i < Constants.HAPPY_PARTICLE_COUNT; i++) {
            double x = pigeon.getX() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
            double y = pigeon.getY() + random.nextDouble() * pigeon.getBbHeight();
            double z = pigeon.getZ() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
            pigeon.level().addParticle(ParticleTypes.HEART, x, y, z, 
                0, Constants.PARTICLE_Y_VELOCITY, 0);
        }
    }
    
    /**
     * 处理 chick 进化为 chicken 的逻辑
     */
    private static void handleChickEvolution(PigeonEntity pigeon) {
        pigeon.setColor(PigeonColor.CHICKEN);
        pigeon.setBaby(false);
        
        if (pigeon.level().isClientSide) {
            net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create();
            for (int i = 0; i < Constants.HAPPY_PARTICLE_COUNT * 3; i++) {
                double x = pigeon.getX() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
                double y = pigeon.getY() + random.nextDouble() * pigeon.getBbHeight();
                double z = pigeon.getZ() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
                pigeon.level().addParticle(ParticleTypes.HEART, x, y, z, 
                    0, Constants.PARTICLE_Y_VELOCITY * 2, 0);
            }
            for (int i = 0; i < Constants.HAPPY_PARTICLE_COUNT; i++) {
                double x = pigeon.getX() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
                double y = pigeon.getY() + random.nextDouble() * pigeon.getBbHeight();
                double z = pigeon.getZ() + (random.nextDouble() - 0.5) * pigeon.getBbWidth();
                pigeon.level().addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 
                    0, Constants.PARTICLE_Y_VELOCITY * 1.5, 0);
            }
        }
    }
}
