package com.inmain.mememobs.worldgen.biome;
import com.inmain.mememobs.MemeMobs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import java.util.List;
public class ModBiomeModifierSerializers {
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MemeMobs.MOD_ID);
    
    static {
        // 静态初始化块中注册，确保在 RegisterEvent 触发前完成
        BIOME_MODIFIER_SERIALIZERS.register("height_limited_spawn", () ->
            HeightLimitedSpawnModifier.CODEC
        );
        BIOME_MODIFIER_SERIALIZERS.register("structure_proximity_spawn", () ->
            StructureProximitySpawnModifier.CODEC
        );
        BIOME_MODIFIER_SERIALIZERS.register("giant_pigeon_spawn", () ->
                GiantPigeonSpawnModifier.CODEC
        );
    }

    public record HeightLimitedSpawnModifier(
        HolderSet<Biome> biomes,
        List<MobSpawnSettings.SpawnerData> spawners,
        int minY,
        int maxY
    ) implements BiomeModifier {
        public static final MapCodec<HeightLimitedSpawnModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                Biome.LIST_CODEC.fieldOf("biomes").forGetter(HeightLimitedSpawnModifier::biomes),
                MobSpawnSettings.SpawnerData.CODEC.listOf().fieldOf("spawners").forGetter(HeightLimitedSpawnModifier::spawners),
                Codec.INT.fieldOf("min_y").forGetter(HeightLimitedSpawnModifier::minY),
                Codec.INT.fieldOf("max_y").forGetter(HeightLimitedSpawnModifier::maxY)
            ).apply(instance, HeightLimitedSpawnModifier::new)
        );
        @Override
        public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase == Phase.ADD) {
                for (MobSpawnSettings.SpawnerData spawner : spawners) {
                    builder.getMobSpawnSettings().addSpawn(spawner.type.getCategory(), spawner);
                }
            }
        }
        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return CODEC;
        }
    }
    public record StructureProximitySpawnModifier(
        HolderSet<Biome> biomes,
        List<MobSpawnSettings.SpawnerData> spawners,
        ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> structureKey,
        int maxDistance
    ) implements BiomeModifier {
        public static final MapCodec<StructureProximitySpawnModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                Biome.LIST_CODEC.fieldOf("biomes").forGetter(StructureProximitySpawnModifier::biomes),
                MobSpawnSettings.SpawnerData.CODEC.listOf().fieldOf("spawners").forGetter(StructureProximitySpawnModifier::spawners),
                ResourceKey.codec(Registries.STRUCTURE).fieldOf("structure").forGetter(StructureProximitySpawnModifier::structureKey),
                Codec.INT.fieldOf("max_distance").forGetter(StructureProximitySpawnModifier::maxDistance)
            ).apply(instance, StructureProximitySpawnModifier::new)
        );
        @Override
        public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase == Phase.ADD) {
                for (MobSpawnSettings.SpawnerData spawner : spawners) {
                    builder.getMobSpawnSettings().addSpawn(spawner.type.getCategory(), spawner);
                }
            }
        }
        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return CODEC;
        }
    }
}

