package com.inmain.mememobs.event;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import java.util.List;
import java.util.Objects;
@EventBusSubscriber(modid = MemeMobs.MOD_ID)
public class JukeboxEventHandler {
    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        BlockState placedState = event.getPlacedBlock();
        BlockPos pos = event.getPos();
        Level level = (Level) event.getLevel();
        if (placedState.getBlock() instanceof net.minecraft.world.level.block.JukeboxBlock) {
            PigeonDanceManager.handleJukeboxStateChange(
                level,
                pos,
                event.getEntity() instanceof Player ? (Player) event.getEntity() : null,
                ItemStack.EMPTY
            );
        }
    }
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        BlockState brokenState = event.getState();
        BlockPos pos = event.getPos();
        Level level = (Level) event.getLevel();
        if (brokenState.getBlock() instanceof net.minecraft.world.level.block.JukeboxBlock) {
            PigeonDanceManager.handleJukeboxStateChange(
                level,
                pos,
                event.getPlayer(),
                ItemStack.EMPTY
            );
        }
    }
    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (level.isClientSide()) {
            return;
        }
        if (state.getBlock() instanceof net.minecraft.world.level.block.JukeboxBlock) {
            ItemStack heldItem = player.getItemInHand(event.getHand());
            PigeonDanceManager.handleJukeboxStateChange(level, pos, player, heldItem);
            checkAndUnlockDanceTogetherAdvancement((ServerPlayer) player, heldItem, level, pos);
        }
    }
    private static void checkAndUnlockDanceTogetherAdvancement(ServerPlayer player, ItemStack disc, Level level, BlockPos jukeboxPos) {
        if (!disc.is(ModItems.CRAZY_PIGEON_DANCE_MUSIC_DISC.get())) {
            return;
        }
        AABB searchBox = new AABB(
            jukeboxPos.getX() - 5.0D,
            jukeboxPos.getY() - 5.0D,
            jukeboxPos.getZ() - 5.0D,
            jukeboxPos.getX() + 5.0D,
            jukeboxPos.getY() + 5.0D,
            jukeboxPos.getZ() + 5.0D
        );
        List<PigeonEntity> nearbyPigeons = level.getEntitiesOfClass(PigeonEntity.class, searchBox)
            .stream()
            .filter(LivingEntity::isAlive)
            .filter(PigeonEntity::isTamed)
            .toList();
        if (!nearbyPigeons.isEmpty()) {
            var advancements = player.getAdvancements();
            var advancementManager = Objects.requireNonNull(level.getServer()).getAdvancements();
            var advancement = advancementManager.get(ResourceLocation.parse("meme_mobs:pigeon/dance_together"));
            if (advancement != null) {
                advancements.award(advancement, "play_disc");
            }
        }
    }
}

