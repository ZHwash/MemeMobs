package com.inmain.mememobs.item.custom;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.ModEntities;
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
            Vec3 vec3 = Vec3.atBottomCenterOf(blockpos);
            PigeonColor color = PigeonColor.getAdultRandom();
            if (this.spawnGiantPigeon(level, itemstack, context.getPlayer(), blockpos, vec3, color)) {
                itemstack.shrink(1);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
    }
    private boolean spawnGiantPigeon(Level level, ItemStack stack, @Nullable Player player, BlockPos pos, Vec3 spawnPosition, PigeonColor color) {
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
        return true;
    }
}

