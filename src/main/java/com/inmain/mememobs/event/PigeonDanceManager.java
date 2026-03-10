package com.inmain.mememobs.event;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.item.ModItems;
import com.inmain.mememobs.util.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.WeakHashMap;
public class PigeonDanceManager {
    public static final Map<String, Long> playingJukeboxes = new ConcurrentHashMap<>();
    public static final Map<String, Integer> jukeboxDanceAnimations = new ConcurrentHashMap<>();
    public static final Map<String, Integer> jukeboxDanceCounters = new ConcurrentHashMap<>();
    public static final Map<String, Long> jukeboxLastSwitchTimes = new ConcurrentHashMap<>();
    public static final Map<String, Long> jukeboxStopTimes = new ConcurrentHashMap<>();
    public static final Map<String, UUID> jukeboxLeadPigeons = new ConcurrentHashMap<>();
    public static final Map<String, Map<Integer, Integer>> jukeboxDancePlayCounts = new ConcurrentHashMap<>();
    private static final Map<UUID, JukeboxCacheEntry> jukeboxCache = new WeakHashMap<>();
    private static final int CACHE_DURATION_TICKS = 20;
    private static class JukeboxCacheEntry {
        final BlockPos jukeboxPos;
        final long timestamp;
        JukeboxCacheEntry(BlockPos pos, long time) {
            this.jukeboxPos = pos;
            this.timestamp = time;
        }
        boolean isValid(long currentTick) {
            return currentTick - timestamp < CACHE_DURATION_TICKS;
        }
    }
    public static String posToKey(BlockPos pos) {
        return pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }
    private static BlockPos parseKeyToPos(String key) {
        try {
            String[] parts = key.split(",");
            if (parts.length == 3) {
                return new BlockPos(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2])
                );
            }
        } catch (NumberFormatException e) {
        }
        return null;
    }
    private static final Map<Integer, Integer> DANCE_DURATIONS = new ConcurrentHashMap<>();
    static {
        DANCE_DURATIONS.put(1, 10);
        DANCE_DURATIONS.put(2, 60);
        DANCE_DURATIONS.put(3, 10);
        DANCE_DURATIONS.put(4, 10);
    }
    public static int getDanceDuration(int danceId) {
        return DANCE_DURATIONS.getOrDefault(danceId, 10);
    }
    public static void handleJukeboxStateChange(Level level, BlockPos pos, Player player, ItemStack heldItem) {
       if (level.isClientSide()) {
           return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof JukeboxBlock)) {
            return;
        }
        boolean hasRecord = state.getValue(JukeboxBlock.HAS_RECORD);
        if (player != null && heldItem != null && !heldItem.isEmpty()) {
            if (heldItem.is(ModItems.CRAZY_PIGEON_DANCE_MUSIC_DISC.get())) {
                jukeboxStopTimes.remove(posToKey(pos));
                recordAndStartJukeboxDance(serverLevel, pos);
                return;
            } else {
                if (hasRecord) {
                    jukeboxStopTimes.put(posToKey(pos), System.currentTimeMillis());
                    stopJukeboxDance(pos);
                }
            }
        }
        if (hasRecord) {
            if (isModJukeboxPlaying(serverLevel, pos)) {
                jukeboxStopTimes.remove(posToKey(pos));
            } else {
                jukeboxStopTimes.put(posToKey(pos), System.currentTimeMillis());
                stopJukeboxDance(pos);
            }
        } else {
            jukeboxStopTimes.put(posToKey(pos), System.currentTimeMillis());
        }
    }
    private static List<PigeonEntity> initializeJukeboxDance(ServerLevel level, BlockPos jukeboxPos,
                                                              String jukeboxKey, boolean isNewJukebox) {
        AABB searchBox = new AABB(
            jukeboxPos.getX() - Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getY() - 8,
            jukeboxPos.getZ() - Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getX() + Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getY() + 8,
            jukeboxPos.getZ() + Constants.JUKEBOX_SEARCH_RANGE
        );
        List<PigeonEntity> nearbyPigeons = level.getEntitiesOfClass(PigeonEntity.class, searchBox)
            .stream()
            .filter(LivingEntity::isAlive)
            .filter(pigeon -> pigeon.isTamed())
            .toList();
        if (isNewJukebox && !nearbyPigeons.isEmpty()) {
        }
        if (isNewJukebox) {
            PigeonEntity leadPigeon = null;
            double minDistance = Double.MAX_VALUE;
            long selectionTime = System.currentTimeMillis();
            for (PigeonEntity pigeon : nearbyPigeons) {
                double distance = pigeon.distanceToSqr(jukeboxPos.getX() + 0.5, jukeboxPos.getY() + 0.5, jukeboxPos.getZ() + 0.5);
                if (distance < minDistance) {
                    minDistance = distance;
                    leadPigeon = pigeon;
                }
            }
            if (leadPigeon != null) {
               jukeboxLeadPigeons.put(jukeboxKey, leadPigeon.getUUID());
            }
            Map<Integer, Integer> playCounts = new ConcurrentHashMap<>();
            for (int i = 1; i <= 4; i++) {
                playCounts.put(i, 0);
            }
            jukeboxDancePlayCounts.put(jukeboxKey, playCounts);
            jukeboxLastSwitchTimes.put(jukeboxKey, level.getGameTime());
            nearbyPigeons.forEach(pigeon -> {
               int durationTicks = getDanceDuration(1);
               pigeon.startDancing(DanceType.JUKEBOX, durationTicks);
           });
            if (nearbyPigeons.isEmpty()) {
                searchLargeAreaForPigeons(level, jukeboxPos);
            }
        }
        return nearbyPigeons;
    }
    private static void searchLargeAreaForPigeons(ServerLevel level, BlockPos jukeboxPos) {
        AABB largerSearchBox = new AABB(
            jukeboxPos.getX() - Constants.JUKEBOX_SEARCH_RANGE * 2,
            jukeboxPos.getY() - 16,
            jukeboxPos.getZ() - Constants.JUKEBOX_SEARCH_RANGE * 2,
            jukeboxPos.getX() + Constants.JUKEBOX_SEARCH_RANGE * 2,
            jukeboxPos.getY() + 16,
            jukeboxPos.getZ() + Constants.JUKEBOX_SEARCH_RANGE * 2
        );
        List<PigeonEntity> distantPigeons = level.getEntitiesOfClass(PigeonEntity.class, largerSearchBox)
            .stream()
            .filter(pigeon -> !pigeon.isBaby() && pigeon.isAlive())
            .limit(10)
            .toList();
        distantPigeons.forEach(pigeon -> {
            if (pigeon.isTamed()) {
                int durationTicks = getDanceDuration(1);
                pigeon.startDancing(DanceType.JUKEBOX, durationTicks);
            }
        });
    }
    private static void handleExistingJukeboxNewPigeons(ServerLevel level, BlockPos jukeboxPos,
                                                         List<PigeonEntity> nearbyPigeons) {
        nearbyPigeons.stream()
            .filter(pigeon -> !pigeon.isDancing())
            .filter(pigeon -> pigeon.isTamed())
            .forEach(pigeon -> {
                int durationTicks = getDanceDuration(1);
                pigeon.startDancing(DanceType.JUKEBOX, durationTicks);
            });
    }
    private static void stopJukeboxDance(BlockPos jukeboxPos) {
        String jukeboxKey = posToKey(jukeboxPos);
        playingJukeboxes.remove(jukeboxKey);
        jukeboxDanceAnimations.remove(jukeboxKey);
        jukeboxDanceCounters.remove(jukeboxKey);
        jukeboxLastSwitchTimes.remove(jukeboxKey);
        jukeboxLeadPigeons.remove(jukeboxKey);
        jukeboxDancePlayCounts.remove(jukeboxKey);
    }
    public static void checkJukeboxStates(ServerLevel level) {
        long currentTime = System.currentTimeMillis();
        playingJukeboxes.keySet().removeIf(jukeboxKey -> {
            BlockPos pos = parseKeyToPos(jukeboxKey);
            if (pos == null) return true;
            if (level.isLoaded(pos)) {
                BlockState state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof JukeboxBlock)) {
                    return true;
                }
                boolean isModRecordPlaying = isModJukeboxPlaying(level, pos);
                Long stopTime = jukeboxStopTimes.get(jukeboxKey);
                if (stopTime != null && currentTime - stopTime >= 500) {
                    stopJukeboxDance(pos);
                    return true;
                }
                if (!isModRecordPlaying) {
                    if (!jukeboxStopTimes.containsKey(jukeboxKey)) {
                        jukeboxStopTimes.put(jukeboxKey, currentTime);
                    }
                    return false;
                } else {
                    jukeboxStopTimes.remove(pos);
                }
                return false;
            }
            return true;
        });
        scanAllJukeboxesForStop(level);
        checkDelayedStops(level, currentTime);
    }
    private static void checkDelayedStops(ServerLevel level, long currentTime) {
        jukeboxStopTimes.entrySet().removeIf(entry -> {
            String jukeboxKey = entry.getKey();
            long stopTime = entry.getValue();
            BlockPos pos = parseKeyToPos(jukeboxKey);
            if (pos == null) {
                return true;
            }
            if (currentTime - stopTime >= 500) {
                if (level.isLoaded(pos)) {
                    stopDancingPigeonsNearJukebox(level, pos);
                }
                playingJukeboxes.remove(jukeboxKey);
                jukeboxDanceAnimations.remove(jukeboxKey);
                jukeboxDanceCounters.remove(jukeboxKey);
                jukeboxLastSwitchTimes.remove(jukeboxKey);
                return true;
            }
            return false;
        });
    }
    private static void scanAllJukeboxesForStop(ServerLevel level) {
        for (String jukeboxKey : new HashSet<>(playingJukeboxes.keySet())) {
            BlockPos jukeboxPos = parseKeyToPos(jukeboxKey);
            if (jukeboxPos == null) continue;
            if (level.isLoaded(jukeboxPos)) {
                BlockState state = level.getBlockState(jukeboxPos);
                if (!(state.getBlock() instanceof JukeboxBlock)) {
                    continue;
                }
                boolean isModRecordPlaying = isModJukeboxPlaying(level, jukeboxPos);
                if (!isModRecordPlaying) {
                    stopDancingPigeonsNearJukebox(level, jukeboxPos);
                }
            }
        }
    }
    private static void stopDancingPigeonsNearJukebox(ServerLevel level, BlockPos jukeboxPos) {
        AABB searchBox = new AABB(
            jukeboxPos.getX() - Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getY() - 8,
            jukeboxPos.getZ() - Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getX() + Constants.JUKEBOX_SEARCH_RANGE,
            jukeboxPos.getY() + 8,
            jukeboxPos.getZ() + Constants.JUKEBOX_SEARCH_RANGE
        );
        level.getEntitiesOfClass(PigeonEntity.class, searchBox)
            .stream()
            .filter(pigeon -> pigeon.isDancing() && pigeon.getDanceType() == DanceType.JUKEBOX)
            .forEach(PigeonEntity::stopDancing);
    }
    public static void cleanupExpiredJukeboxes() {
        long currentTime = System.currentTimeMillis();
        long timeout = 30000;
        playingJukeboxes.entrySet().removeIf(entry ->
            currentTime - entry.getValue() > timeout);
        jukeboxDanceAnimations.entrySet().removeIf(entry ->
            currentTime - playingJukeboxes.getOrDefault(entry.getKey(), 0L) > timeout);
        jukeboxDanceCounters.entrySet().removeIf(entry ->
            currentTime - playingJukeboxes.getOrDefault(entry.getKey(), 0L) > timeout);
        jukeboxLastSwitchTimes.entrySet().removeIf(entry ->
            currentTime - playingJukeboxes.getOrDefault(entry.getKey(), 0L) > timeout);
        jukeboxLeadPigeons.entrySet().removeIf(entry ->
            currentTime - playingJukeboxes.getOrDefault(entry.getKey(), 0L) > timeout);
        jukeboxDancePlayCounts.entrySet().removeIf(entry ->
            currentTime - playingJukeboxes.getOrDefault(entry.getKey(), 0L) > timeout);
        jukeboxStopTimes.entrySet().removeIf(entry ->
            currentTime - entry.getValue() > timeout);
    }
    private static void startDancingWithSyncedAnimation(PigeonEntity pigeon, DanceType danceType,
                                                        int danceAnimation) {
        int durationTicks = getDanceDuration(danceAnimation);
        pigeon.startDancing(danceType, durationTicks);
        pigeon.setCurrentDanceAnimation(danceAnimation);
        pigeon.setLastDanceAnimation(danceAnimation);
    }
    public static void recordAndStartJukeboxDance(ServerLevel level, BlockPos jukeboxPos) {
        String jukeboxKey = posToKey(jukeboxPos);
        boolean isNewJukebox = !playingJukeboxes.containsKey(jukeboxKey);
        if (isNewJukebox) {
            playingJukeboxes.put(jukeboxKey, level.getGameTime());
        } else {
        }
        List<PigeonEntity> nearbyPigeons = initializeJukeboxDance(level, jukeboxPos, jukeboxKey, isNewJukebox);
        if (!isNewJukebox && !nearbyPigeons.isEmpty()) {
            handleExistingJukeboxNewPigeons(level, jukeboxPos, nearbyPigeons);
        }
    }
    private static void triggerDanceAdvancementForNearbyPlayers(ServerLevel level, BlockPos jukeboxPos, List<PigeonEntity> dancingPigeons) {
        long tamedDancingCount = dancingPigeons.stream()
            .filter(PigeonEntity::isTamed)
            .filter(PigeonEntity::isDancing)
            .count();
        if (tamedDancingCount == 0) {
            return;
        }
        double triggerRange = 5.0;
        double centerX = jukeboxPos.getX() + 0.5;
        double centerY = jukeboxPos.getY() + 0.5;
        double centerZ = jukeboxPos.getZ() + 0.5;
        for (var player : level.players()) {
            if (player instanceof ServerPlayer serverPlayer) {
                double distance = serverPlayer.distanceToSqr(centerX, centerY, centerZ);
                if (distance <= (triggerRange * triggerRange)) {
                    serverPlayer.giveExperiencePoints(200);
                    var advancements = serverPlayer.getAdvancements();
                    var advancementManager = serverPlayer.server.getAdvancements();
                    var advancementId = net.minecraft.resources.ResourceLocation.parse("meme_mobs:pigeon/dance_together");
                    var advancementHolder = advancementManager.get(advancementId);
                    if (advancementHolder != null) {
                        advancements.award(advancementHolder, "tick");
                    }
                }
            }
        }
    }
    public static void scanNearbyJukeboxes(ServerLevel level) {
        int foundJukeboxes = 0;
        int modJukeboxes = 0;
        for (var player : level.players()) {
            BlockPos center = player.blockPosition();
            int range = 128;
            int minY = center.getY() - 32;
            int maxY = center.getY() + 32;
            int[] counts = scanJukeboxesInArea(level, center, range, minY, maxY);
            foundJukeboxes += counts[0];
            modJukeboxes += counts[1];
        }
        if (level.players().isEmpty()) {
            BlockPos center = level.getSharedSpawnPos();
            int spawnRange = 64;
            int minY = Math.max(level.getMinBuildHeight(), 0);
            int maxY = Math.min(level.getMaxBuildHeight(), 256);
            int[] counts = scanJukeboxesInArea(level, center, spawnRange, minY, maxY);
            foundJukeboxes += counts[0];
            modJukeboxes += counts[1];
        }
    }
    private static int[] scanJukeboxesInArea(ServerLevel level, BlockPos center,
                                              int range, int minY, int maxY) {
        int foundJukeboxes = 0;
        int modJukeboxes = 0;
        for (int x = center.getX() - range; x <= center.getX() + range; x++) {
            for (int z = center.getZ() - range; z <= center.getZ() + range; z++) {
                for (int y = Math.max(level.getMinBuildHeight(), minY);
                     y < Math.min(level.getMaxBuildHeight(), maxY); y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.isLoaded(pos)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof JukeboxBlock && state.getValue(JukeboxBlock.HAS_RECORD)) {
                        foundJukeboxes++;
                        if (isModJukeboxPlaying(level, pos)) {
                            modJukeboxes++;
                            String jukeboxKey = posToKey(pos);
                            if (!playingJukeboxes.containsKey(jukeboxKey)) {
                                recordAndStartJukeboxDance(level, pos);
                            }
                        }
                    }
                }
            }
        }
        return new int[]{foundJukeboxes, modJukeboxes};
    }
    public static boolean isModJukeboxPlaying(ServerLevel level, BlockPos jukeboxPos) {
        if (!level.isLoaded(jukeboxPos)) {
            return false;
        }
        BlockState state = level.getBlockState(jukeboxPos);
        if (!(state.getBlock() instanceof JukeboxBlock)) {
            return false;
        }
        boolean hasRecord = state.getValue(JukeboxBlock.HAS_RECORD);
        if (!hasRecord) {
            return false;
        }
        var blockEntity = level.getBlockEntity(jukeboxPos);
        if (blockEntity instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jukeboxEntity) {
            try {
                var container = (net.minecraft.world.Container) jukeboxEntity;
                if (container.getContainerSize() > 0) {
                    ItemStack recordStack = container.getItem(0);
                    if (!recordStack.isEmpty()) {
                        boolean isModDisc = recordStack.is(ModItems.CRAZY_PIGEON_DANCE_MUSIC_DISC.get());
                        return isModDisc;
                    }
                }
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }
    public static boolean isNearbyPlayingJukebox(PigeonEntity pigeon) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int range = Constants.JUKEBOX_DETECTION_RANGE;
        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    pos.set(pigeon.getX() + x, pigeon.getY() + y, pigeon.getZ() + z);
                    BlockState state = pigeon.level().getBlockState(pos);
                    if (state.getBlock() instanceof JukeboxBlock && state.getValue(JukeboxBlock.HAS_RECORD)) {
                        if (pigeon.level() instanceof ServerLevel serverLevel) {
                            if (isModJukeboxPlaying(serverLevel, pos.immutable())) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    public static BlockPos findNearbyJukebox(PigeonEntity pigeon) {
        UUID pigeonUuid = pigeon.getUUID();
        long currentTick = pigeon.tickCount;
        JukeboxCacheEntry entry = jukeboxCache.get(pigeonUuid);
        if (entry != null && entry.isValid(currentTick)) {
            return entry.jukeboxPos;
        }
        BlockPos result = performJukeboxSearch(pigeon);
        if (result != null) {
            jukeboxCache.put(pigeonUuid, new JukeboxCacheEntry(result, currentTick));
        } else {
            jukeboxCache.put(pigeonUuid, new JukeboxCacheEntry(null, currentTick));
        }
        return result;
    }
    private static BlockPos performJukeboxSearch(PigeonEntity pigeon) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int range = Constants.JUKEBOX_DETECTION_RANGE;
        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    pos.set(pigeon.getX() + x, pigeon.getY() + y, pigeon.getZ() + z);
                    BlockState state = pigeon.level().getBlockState(pos);
                    if (state.getBlock() instanceof JukeboxBlock && state.getValue(JukeboxBlock.HAS_RECORD)) {
                        if (pigeon.level() instanceof ServerLevel serverLevel) {
                            if (isModJukeboxPlaying(serverLevel, pos.immutable())) {
                                return pos.immutable();
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
}

