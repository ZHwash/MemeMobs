package com.inmain.mememobs.item.custom;

import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.custom.GiantPigeonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import javax.annotation.Nullable;

public class CustomGiantPigeonSpawnEggItem extends DeferredSpawnEggItem {
    public CustomGiantPigeonSpawnEggItem() {
        super(
            () -> (EntityType<? extends Mob>) ModEntities.GIANT_PIGEON.get(),
            0x7FBFDF,
            0xFFFFFF,
            new Properties()
        );
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        } else {
            ItemStack itemstack = context.getItemInHand();
            BlockPos blockpos = context.getClickedPos();
            PigeonColor color = PigeonColor.getAdultRandom();
            if (this.spawnGiantPigeon(level, itemstack, context.getPlayer(), blockpos, color)) {
                itemstack.shrink(1);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
    }
    private boolean spawnGiantPigeon(Level level, ItemStack stack, @Nullable Player player, BlockPos pos, PigeonColor color) {
        var existingGiants = level.getEntitiesOfClass(GiantPigeonEntity.class,
            new net.minecraft.world.phys.AABB(
                -1000000, -1000000, -1000000,
                1000000, 1000000, 1000000
            ));
        
        // 如果已加载区域中有巨型鸽子，则不允许生成
        if (!existingGiants.isEmpty()) {
            if (player != null && !level.isClientSide) {
                player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("§c 世界上已经存在巨型鸽子了！"), 
                    true
                );
            }
            return false;
        }
        if (!level.isClientSide && level.getServer() != null) {
            var scoreboard = level.getServer().getScoreboard();
            var objectiveName = "giant_pigeon_spawned";
            if (scoreboard.getObjective(objectiveName) != null) {
                if (player != null) {
                    player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("§c 世界上已经存在巨型鸽子了！（数据标记）"), 
                        true
                    );
                }
                return false;
            }
        }
        
        GiantPigeonEntity giantPigeon = ModEntities.GIANT_PIGEON.get().create(level);
        if (giantPigeon == null) {
            return false;
        }

        BlockPos spawnPos = pos.above();
        Vec3 correctPosition = Vec3.atBottomCenterOf(spawnPos);
        giantPigeon.moveTo(correctPosition.x, correctPosition.y, correctPosition.z, 0.0F, 0.0F);
        giantPigeon.setYHeadRot(0.0F);
        giantPigeon.setYBodyRot(0.0F);
        giantPigeon.setBaby(false);
        giantPigeon.setColor(color);
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            giantPigeon.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
        }
        level.addFreshEntity(giantPigeon);
        level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        if (!level.isClientSide && level.getServer() != null) {
            var scoreboard = level.getServer().getScoreboard();
            var objectiveName = "giant_pigeon_spawned";
            var objective = scoreboard.getObjective(objectiveName);
            if (objective == null) {
                // 使用 ObjectiveCriteria.DUMMY 和正确的 RenderType
                objective = scoreboard.addObjective(
                    objectiveName,
                    net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY,
                    net.minecraft.network.chat.Component.literal("巨型鸽子生成标记"),
                    net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.INTEGER,
                    false,
                    null
                );
            }
            var scoreHolder = net.minecraft.world.scores.ScoreHolder.forNameOnly("global_flag");
            var scoreAccess = scoreboard.getOrCreatePlayerScore(scoreHolder, objective, true);
            scoreAccess.set(1);
        }
        
        return true;
    }
}
