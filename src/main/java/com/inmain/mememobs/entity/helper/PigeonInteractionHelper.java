package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.item.ModItems;
import com.inmain.mememobs.util.Constants;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
public class PigeonInteractionHelper {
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
    private static boolean isCornItem(ItemStack stack) {
        return PigeonItemHelper.isCornItem(stack);
    }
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
            PigeonTameHelper.increaseTemper(pigeon, 10);
            PigeonTameHelper.tryToTameWithCornBug(pigeon, player);
        }
        return InteractionResult.sidedSuccess(pigeon.level().isClientSide);
    }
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
                MemeMobs.LOGGER.info("玩家 {} 将鸽子 {} 的脚环染成了 {} 色",
                    player.getName().getString(), pigeon.getUUID(), dyecolor.getName());
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(pigeon.level().isClientSide);
    }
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

