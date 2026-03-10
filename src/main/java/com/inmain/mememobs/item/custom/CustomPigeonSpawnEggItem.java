package com.inmain.mememobs.item.custom;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.ModEntities;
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
public class CustomPigeonSpawnEggItem extends DeferredSpawnEggItem {
    public CustomPigeonSpawnEggItem() {
        super(
            () -> (EntityType<? extends Mob>) ModEntities.CRAZY_PIGEON.get(),
            0x3F5FBF,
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
            boolean spawnBaby = level.getRandom().nextBoolean();
            if (spawnBaby) {
                PigeonColor color = getRandomNonChickenColor(level.getRandom());
                if (this.spawnPigeon(level, itemstack, context.getPlayer(), blockpos, vec3, true, color)) {
                    itemstack.shrink(1);
                    return InteractionResult.CONSUME;
                }
            } else {
                PigeonColor color = PigeonColor.getAdultRandom();
                if (this.spawnPigeon(level, itemstack, context.getPlayer(), blockpos, vec3, false, color)) {
                    itemstack.shrink(1);
                    return InteractionResult.CONSUME;
                }
            }
            return InteractionResult.PASS;
        }
    }
    private boolean spawnPigeon(Level level, ItemStack stack, @Nullable Player player, BlockPos pos, Vec3 spawnPosition, boolean isBaby, PigeonColor color) {
        PigeonEntity pigeon = ModEntities.CRAZY_PIGEON.get().create(level);
        if (pigeon == null) {
            return false;
        }
        BlockPos spawnPos = pos.above();
        Vec3 correctPosition = Vec3.atBottomCenterOf(spawnPos);
        pigeon.moveTo(correctPosition.x, correctPosition.y, correctPosition.z, 0.0F, 0.0F);
        pigeon.setYHeadRot(0.0F);
        pigeon.setYBodyRot(0.0F);
        pigeon.setBaby(isBaby);
        pigeon.setColor(color);
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            pigeon.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
        }
        level.addFreshEntity(pigeon);
        level.gameEvent(player, GameEvent.ENTITY_PLACE, pos);
        return true;
    }
    private PigeonColor getRandomNonChickenColor(net.minecraft.util.RandomSource random) {
        PigeonColor[] safeColors = {PigeonColor.BLUE, PigeonColor.RED, PigeonColor.CHICK};
        return safeColors[random.nextInt(safeColors.length)];
    }
}

