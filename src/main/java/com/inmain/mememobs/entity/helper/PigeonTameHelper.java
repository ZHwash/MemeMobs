package com.inmain.mememobs.entity.helper;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.world.entity.player.Player;
public class PigeonTameHelper {
    public static final int MAX_TEMPER = 100;
    public static boolean increaseTemper(PigeonEntity pigeon, int amount) {
        if (!pigeon.isTamed()) {
            int oldTemper = pigeon.getTemper();
            pigeon.setTemper(Math.min(pigeon.getTemper() + amount, MAX_TEMPER));
            if (pigeon.getTemper() >= MAX_TEMPER && !pigeon.level().isClientSide) {
                return true;
            }
        }
        return false;
    }
    public static void tryToTameWithCornBug(PigeonEntity pigeon, Player player) {
        if (pigeon.isTamed()) {
            return;
        }
        float successChance = 0.2F + (pigeon.getTemper() / (float)MAX_TEMPER) * 0.8F;
        boolean success = pigeon.getRandom().nextFloat() <= successChance;
        if (success && !net.neoforged.neoforge.event.EventHooks.onAnimalTame(pigeon, player)) {
            pigeon.tame(player);
            pigeon.getNavigation().stop();
            pigeon.setTarget(null);
            pigeon.setSitting(true);
            pigeon.level().broadcastEntityEvent(pigeon, (byte)7);
        } else {
            pigeon.level().broadcastEntityEvent(pigeon, (byte)6);
            pigeon.setTemper(Math.max(0, pigeon.getTemper() - 5));
        }
    }
    public static boolean shouldAvoidPlayer(PigeonEntity pigeon, Player player) {
        if (pigeon.isTamed()) {
            return false;
        }
        return true;
    }
    public static boolean canPlayerApproach(PigeonEntity pigeon, Player player) {
        if (pigeon.isTamed()) {
            return true;
        }
        return player.isCrouching();
    }
    public static boolean canSitOnPlayerShoulder(PigeonEntity pigeon, Player player) {
        if (!pigeon.isTamed()) {
            return false;
        }
        var passengers = pigeon.getPassengers();
        return passengers.isEmpty() || passengers.get(0) == pigeon;
    }
    public static boolean trySitOnPlayerShoulder(PigeonEntity pigeon, Player player) {
        if (!canSitOnPlayerShoulder(pigeon, player)) {
            return false;
        }
        if (!pigeon.level().isClientSide) {
            pigeon.startRiding(player);
            return true;
        }
        return false;
    }
}

