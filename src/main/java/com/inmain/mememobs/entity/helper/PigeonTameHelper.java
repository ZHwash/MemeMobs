package com.inmain.mememobs.entity.helper;

import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import java.util.List;
import java.util.UUID;

/**
 * 鸽子驯服系统助手
 * 处理所有与驯服相关的逻辑
 */
public class PigeonTameHelper {
    
    private static final double TELEPORT_DISTANCE = 32.0D;
    
    /**
     * 检查鸽子是否可以被玩家驯服
     */
    public static boolean canBeTamedBy(PigeonEntity pigeon, Player player) {
        if (pigeon.isTamed()) {
            UUID owner = pigeon.getOwnerUUID();
            return owner != null && owner.equals(player.getUUID());
        }
        return true;
    }
    
    /**
     * 执行驯服操作
     */
    public static void tame(PigeonEntity pigeon, Player player) {
        pigeon.setTamed(true);
        pigeon.setOwnerUUID(player.getUUID());
    }
    
    /**
     * 获取鸽子的主人实体
     */
    public static Player getOwner(PigeonEntity pigeon, Level level) {
        UUID uuid = pigeon.getOwnerUUID();
        if (uuid == null || level == null) {
            return null;
        }
        return level.getPlayerByUUID(uuid);
    }
    
    /**
     * 检查主人是否在线且存活
     */
    public static boolean isOwnerAlive(PigeonEntity pigeon, Level level) {
        Player owner = getOwner(pigeon, level);
        return owner != null && owner.isAlive();
    }
    
    /**
     * 传送到主人身边
     */
    public static void teleportToOwner(PigeonEntity pigeon, Player owner) {
        double teleportDistance = 2.5D;
        double angle = pigeon.getRandom().nextDouble() * Math.PI * 2;
        double teleportX = owner.getX() + Math.cos(angle) * teleportDistance;
        double teleportZ = owner.getZ() + Math.sin(angle) * teleportDistance;
        double teleportY = owner.getY();
        
        BlockPos teleportPos = BlockPos.containing(teleportX, teleportY, teleportZ);
        if (pigeon.level().isLoaded(teleportPos)) {
            pigeon.moveTo(teleportX, teleportY, teleportZ, pigeon.yRotO, pigeon.xRotO);
        }
        if (pigeon.isFlyingToOwner()) {
            pigeon.setFlyingToOwner(false);
        }
    }
    
    /**
     * 检查是否需要传送（距离过远）
     */
    public static boolean shouldTeleport(PigeonEntity pigeon, Player owner) {
        return pigeon.distanceTo(owner) > TELEPORT_DISTANCE;
    }
}
