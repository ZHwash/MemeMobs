package com.inmain.mememobs.entity;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.custom.PigeonEggEntity;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.custom.GiantPigeonEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MemeMobs.MOD_ID);
    public static final Supplier<EntityType<PigeonEntity>> CRAZY_PIGEON = ENTITY_TYPES.register("crazy_pigeon",
            () -> EntityType.Builder.of(PigeonEntity::new, MobCategory.CREATURE)
                    .sized(0.4F, 1.0F)
                    .clientTrackingRange(8)
                    .build("crazy_pigeon")
    );
    public static final Supplier<EntityType<GiantPigeonEntity>> GIANT_PIGEON = ENTITY_TYPES.register("giant_pigeon",
            () -> EntityType.Builder.of(GiantPigeonEntity::new, MobCategory.CREATURE)
                    .sized(4.0F, 7.0F)
                    .clientTrackingRange(128)
                    .build("giant_pigeon")
    );
    public static final Supplier<EntityType<PigeonEggEntity>> PIGEON_EGG = ENTITY_TYPES.register("pigeon_egg",
            () -> EntityType.Builder.<PigeonEggEntity>of(PigeonEggEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .build("pigeon_egg")
    );
}

