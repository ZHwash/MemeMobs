package com.inmain.mememobs.item;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.sounds.SoundEvents;
import com.inmain.mememobs.entity.PigeonColor;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MemeMobs.MOD_ID);
    public static final Supplier<SoundEvent> PIGEON_COO_1 = SOUNDS.register("entity.pigeon.coo_1",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon.coo_1")));
    public static final Supplier<SoundEvent> CRAZY_PIGEON_DANCE_SONG = SOUNDS.register("pigeon_dance",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "music.pigeon_dance")));
    public static final ResourceKey<JukeboxSong> CRAZY_PIGEON_DANCE_SONG_KEY = createSong("pigeon_dance");
    private static ResourceKey<JukeboxSong> createSong(String name) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, name));
    }
    public static final Supplier<SoundEvent> PIGEON_COO_2 = SOUNDS.register("entity.pigeon.coo_2",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon.coo_2")));
    public static final Supplier<SoundEvent> PIGEON_COO_3 = SOUNDS.register("entity.pigeon.coo_3",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon.coo_3")));
    public static final Supplier<SoundEvent> PIGEON_COO_4 = SOUNDS.register("entity.pigeon.coo_4",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon.coo_4")));
    public static final Supplier<SoundEvent> PIGEON_COO_5 = SOUNDS.register("entity.pigeon.coo_5",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon.coo_5")));
    public static final Supplier<SoundEvent> PIGEON_CHICKEN_AMBIENT = SOUNDS.register("entity.pigeon_chicken.ambient",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chicken.ambient")));
    public static final Supplier<SoundEvent> PIGEON_CHICKEN_HURT = SOUNDS.register("entity.pigeon_chicken.hurt",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chicken.hurt")));
    public static final Supplier<SoundEvent> PIGEON_CHICKEN_DEATH = SOUNDS.register("entity.pigeon_chicken.death",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chicken.death")));
    public static final Supplier<SoundEvent> PIGEON_CHICKEN_STEP = SOUNDS.register("entity.pigeon_chicken.step",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chicken.step")));
    public static final Supplier<SoundEvent> PIGEON_CHICKEN_EGG = SOUNDS.register("entity.pigeon_chicken.egg",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chicken.egg")));
    public static final Supplier<SoundEvent> PIGEON_CHICK_AMBIENT = SOUNDS.register("entity.pigeon_chick.ambient",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chick.ambient")));
    public static final Supplier<SoundEvent> PIGEON_CHICK_HURT = SOUNDS.register("entity.pigeon_chick.hurt",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chick.hurt")));
    public static final Supplier<SoundEvent> PIGEON_CHICK_DEATH = SOUNDS.register("entity.pigeon_chick.death",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chick.death")));
    public static final Supplier<SoundEvent> PIGEON_CHICK_STEP = SOUNDS.register("entity.pigeon_chick.step",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon_chick.step")));
    public static final Supplier<SoundEvent> PIGEON_EQUIP = SOUNDS.register("entity.pigeon.equip",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entity.pigeon.equip")));
    public static SoundEvent getRandomCooSound(net.minecraft.util.RandomSource random) {
        SoundEvent[] cooSounds = {
            PIGEON_COO_1.get(),
            PIGEON_COO_2.get(),
            PIGEON_COO_3.get(),
            PIGEON_COO_4.get(),
            PIGEON_COO_5.get()
        };
        return cooSounds[random.nextInt(cooSounds.length)];
    }
    public static void playPigeonCooSound(PigeonEntity pigeon) {
        if (pigeon.level().isClientSide() || pigeon.isDancing()) return;
        net.minecraft.util.RandomSource randomSource = pigeon.level().getRandom();
        SoundEvent soundEvent = getAmbientSound(pigeon.getColor(), randomSource);
        pigeon.level().playSound(
            null,
            pigeon.getX(), pigeon.getY(), pigeon.getZ(),
            soundEvent,
            pigeon.getSoundSource(),
            0.8F,
            1.0F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F
        );
    }
    public static SoundEvent getAmbientSound(PigeonColor color, net.minecraft.util.RandomSource random) {
        if (color == PigeonColor.CHICKEN) {
            return PIGEON_CHICKEN_AMBIENT.get();
        } else if (color == PigeonColor.CHICK) {
            return PIGEON_CHICK_AMBIENT.get();
        } else {
            return getRandomCooSound(random);
        }
    }
    public static SoundEvent getHurtSound(PigeonColor color) {
        if (color == PigeonColor.CHICKEN) {
            return PIGEON_CHICKEN_HURT.get();
        } else if (color == PigeonColor.CHICK) {
            return PIGEON_CHICK_HURT.get();
        } else {
            return SoundEvents.GENERIC_HURT;
        }
    }
    public static SoundEvent getDeathSound(PigeonColor color) {
        if (color == PigeonColor.CHICKEN) {
            return PIGEON_CHICKEN_DEATH.get();
        } else if (color == PigeonColor.CHICK) {
            return PIGEON_CHICK_DEATH.get();
        } else {
            return SoundEvents.GENERIC_DEATH;
        }
    }
    public static SoundEvent getStepSound(PigeonColor color) {
        if (color == PigeonColor.CHICKEN) {
            return PIGEON_CHICKEN_STEP.get();
        } else if (color == PigeonColor.CHICK) {
            return PIGEON_CHICK_STEP.get();
        } else {
            return SoundEvents.CHICKEN_STEP;
        }
    }
    public static SoundEvent getEggSound() {
        return PIGEON_CHICKEN_EGG.get();
    }
}

