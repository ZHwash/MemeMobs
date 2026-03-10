package com.inmain.mememobs.worldgen.biome;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.ModEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.List;
public class ModBiomeModifiers {
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MemeMobs.MOD_ID);
    public static final ResourceKey<BiomeModifier> PIGEON_PLAINS_SPAWN = createKey("pigeon_plains_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_SUNFLOWER_PLAINS_SPAWN = createKey("pigeon_sunflower_plains_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_MEADOW_SPAWN = createKey("pigeon_meadow_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_RIVER_SPAWN = createKey("pigeon_river_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_BEACH_SPAWN = createKey("pigeon_beach_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_BIRCH_FOREST_SPAWN = createKey("pigeon_birch_forest_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_FLOWER_FOREST_SPAWN = createKey("pigeon_flower_forest_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_SAVANNA_SPAWN = createKey("pigeon_savanna_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_MANGROVE_SWAMP_SPAWN = createKey("pigeon_mangrove_swamp_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_VILLAGE_SPAWN = createKey("pigeon_village_spawn");
    public static final ResourceKey<BiomeModifier> PIGEON_PILLAGER_OUTPOST_SPAWN = createKey("pigeon_pillager_outpost_spawn");
    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        registerCoreSpawns(context, biomes);
        registerSecondarySpawns(context, biomes);
        registerStructureSpawns(context, biomes);
    }
    private static void registerCoreSpawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
        MobSpawnSettings.SpawnerData pigeonSpawner = createPigeonSpawner(20, 2, 4);
        context.register(PIGEON_PLAINS_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS)),
            pigeonSpawner
        ));
        context.register(PIGEON_SUNFLOWER_PLAINS_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.SUNFLOWER_PLAINS)),
            pigeonSpawner
        ));
        context.register(PIGEON_MEADOW_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.MEADOW)),
            pigeonSpawner
        ));
        context.register(PIGEON_RIVER_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.RIVER)),
            pigeonSpawner
        ));
        context.register(PIGEON_BEACH_SPAWN, createBiomeModifier(
            getSafeBeachBiomes(biomes),
            pigeonSpawner
        ));
    }
    private static void registerSecondarySpawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
        MobSpawnSettings.SpawnerData pigeonSpawner = createPigeonSpawner(10, 2, 4);
        context.register(PIGEON_BIRCH_FOREST_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST)),
            pigeonSpawner
        ));
        context.register(PIGEON_FLOWER_FOREST_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
            pigeonSpawner
        ));
        context.register(PIGEON_SAVANNA_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.SAVANNA)),
            pigeonSpawner
        ));
        context.register(PIGEON_MANGROVE_SWAMP_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)),
            pigeonSpawner
        ));
    }
    private static void registerStructureSpawns(BootstrapContext<BiomeModifier> context, HolderGetter<Biome> biomes) {
        MobSpawnSettings.SpawnerData villagePigeonSpawner = createPigeonSpawner(30, 2, 4);
        context.register(PIGEON_VILLAGE_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS)),
            villagePigeonSpawner
        ));
        context.register(PIGEON_PILLAGER_OUTPOST_SPAWN, createBiomeModifier(
            HolderSet.direct(biomes.getOrThrow(Biomes.PLAINS)),
            villagePigeonSpawner
        ));
    }
    private static MobSpawnSettings.SpawnerData createPigeonSpawner(int weight, int minCount, int maxCount) {
        return new MobSpawnSettings.SpawnerData(
            ModEntities.CRAZY_PIGEON.get(),
            weight,
            minCount,
            maxCount
        );
    }
    private static BiomeModifiers.AddSpawnsBiomeModifier createBiomeModifier(
            HolderSet<Biome> biomes,
            MobSpawnSettings.SpawnerData spawner) {
        return new BiomeModifiers.AddSpawnsBiomeModifier(
            biomes,
            List.of(spawner)
        );
    }
    private static HolderSet<Biome> getSafeBeachBiomes(HolderGetter<Biome> biomes) {
        return HolderSet.direct(
            biomes.getOrThrow(Biomes.BEACH),
            biomes.getOrThrow(Biomes.SNOWY_BEACH)
        );
    }
    private static ResourceKey<BiomeModifier> createKey(String name) {
        return ResourceKey.create(
            NeoForgeRegistries.Keys.BIOME_MODIFIERS,
            ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, name)
        );
    }
}

