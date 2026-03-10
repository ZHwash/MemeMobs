package com.inmain.mememobs.worldgen.biome;

import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.ModEntities;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;


public class GiantPigeonSpawnModifier implements BiomeModifier {
    
    private final HolderSet<Biome> biomes;
    private final int weight;
    
    public static final MapCodec<GiantPigeonSpawnModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(GiantPigeonSpawnModifier::getBiomes),
            Codec.intRange(1, 100).fieldOf("weight").orElse(1).forGetter(GiantPigeonSpawnModifier::getWeight)
        ).apply(instance, GiantPigeonSpawnModifier::new)
    );
    
    public GiantPigeonSpawnModifier(HolderSet<Biome> biomes, int weight) {
        this.biomes = biomes;
        this.weight = weight;
    }
    
    public HolderSet<Biome> getBiomes() {
        return biomes;
    }
    
    public int getWeight() {
        return weight;
    }
    
    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD) {
            // 🔥 关键修复：检查当前生物群系是否在配置列表中
            if (!biomes.contains(biome)) {
                return; // 不在列表中，不添加生成
            }
            
            // 添加巨型鸽子到刷怪池，权重为配置的权重值
            // 实际生成数量由 checkGiantPigeonSpawnRules 控制（整个世界只生成一只）
            builder.getMobSpawnSettings().addSpawn(
                    net.minecraft.world.entity.MobCategory.CREATURE,
                    new MobSpawnSettings.SpawnerData(
                            ModEntities.GIANT_PIGEON.get(),
                            weight,  // 权重
                            1,       // minCount
                            1        // maxCount
                    )
            );
            MemeMobs.LOGGER.info("在生物群系 {} 中添加巨型鸽子生成，权重：{}", 
                biome.unwrapKey().map(k -> k.location().toString()).orElse("unknown"), weight);
        }
    }
    
    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return GiantPigeonSpawnModifier.CODEC;
    }
}
