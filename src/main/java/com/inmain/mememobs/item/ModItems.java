package com.inmain.mememobs.item;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.block.ModBlocks;
import com.inmain.mememobs.item.custom.PigeonEggItem;
import com.inmain.mememobs.item.custom.CustomPigeonSpawnEggItem;
import com.inmain.mememobs.item.custom.CustomGiantPigeonSpawnEggItem;
import com.inmain.mememobs.item.ModSounds;
import com.inmain.mememobs.item.custom.CornKernelsItem;
import com.inmain.mememobs.item.equipment.PigeonLegBandItem;
import com.inmain.mememobs.item.equipment.PigeonBackpackItem;
import com.inmain.mememobs.item.equipment.PigeonGogglesItem;
import com.inmain.mememobs.item.equipment.PigeonHelmetItem;
import com.inmain.mememobs.item.custom.CreativeTabIconItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public class ModItems {
public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MemeMobs.MOD_ID);
public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MemeMobs.MOD_ID);
public static final Supplier<Item> CORN_KERNELS = ITEMS.register("corn_kernels",
() -> new CornKernelsItem(ModBlocks.CORN_CROP.get(), new Item.Properties().stacksTo(64))
);
public static final Supplier<Item> CORN = ITEMS.register("corn",
() -> new Item(new Item.Properties().food(
new FoodProperties.Builder()
.nutrition(2)
.saturationModifier(0.3F)
.build()
))
);
public static final Supplier<Item> ROASTED_CORN = ITEMS.register("roasted_corn",
() -> new Item(new Item.Properties().food(
new FoodProperties.Builder()
.nutrition(5)
.saturationModifier(0.6F)
.build()
))
);
public static final Supplier<Item> PIGEON_EGG = ITEMS.register("pigeon_egg",
() -> new PigeonEggItem(new Item.Properties().stacksTo(16))
);
public static final Supplier<Item> CRAZY_PIGEON_SPAWN_EGG = ITEMS.register("crazy_pigeon_spawn_egg",
CustomPigeonSpawnEggItem::new
);
public static final Supplier<Item> GIANT_PIGEON_SPAWN_EGG = ITEMS.register("giant_pigeon_spawn_egg",
CustomGiantPigeonSpawnEggItem::new
);
public static final Supplier<Item> CRAZY_PIGEON_DANCE_MUSIC_DISC = ITEMS.register("pigeon_dance_music_disc",
() -> new Item(new Item.Properties().jukeboxPlayable(ModSounds.CRAZY_PIGEON_DANCE_SONG_KEY).stacksTo(1)));
public static final Supplier<Item> PIGEON_MEAT = ITEMS.register("pigeon_meat",
() -> new Item(new Item.Properties().food(
new FoodProperties.Builder()
.nutrition(2)
.saturationModifier(0.6F)
.build()
))
);
public static final Supplier<Item> ROASTED_PIGEON_MEAT = ITEMS.register("roasted_pigeon_meat",
() -> new Item(new Item.Properties().food(
new FoodProperties.Builder()
.nutrition(6)
.saturationModifier(7.2F)
.build()
))
);
public static final Supplier<Item> WORMED_CORN = ITEMS.register("wormed_corn",
() -> new Item(new Item.Properties())
);
public static final Supplier<Item> CORN_BUG = ITEMS.register("corn_bug",
() -> new Item(new Item.Properties())
);
public static final Supplier<Item> CREATIVE_TAB_ICON = ITEMS.register("creative_tab_icon",
() -> new CreativeTabIconItem(new Item.Properties())
);
public static final Supplier<Item> PIGEON_LEG_BAND = ITEMS.register("pigeon_leg_band",
() -> new PigeonLegBandItem(new Item.Properties(), net.minecraft.world.item.DyeColor.WHITE)
);
public static final Supplier<Item> PIGEON_BACKPACK = ITEMS.register("pigeon_backpack",
() -> new PigeonBackpackItem(new Item.Properties(), 9)
    );
public static final Supplier<Item> PIGEON_GOGGLES = ITEMS.register("pigeon_goggles",
() -> new PigeonGogglesItem(new Item.Properties(), PigeonGogglesItem.GoggleType.NORMAL)
);
public static final Supplier<Item> PIGEON_HELMET = ITEMS.register("pigeon_helmet",
() -> new PigeonHelmetItem(new Item.Properties(), PigeonHelmetItem.HelmetMaterial.LEATHER)
);
public static final Supplier<CreativeModeTab> MEME_MOBS_TAB = CREATIVE_TABS.register("meme_mobs_tab",
() -> CreativeModeTab.builder()
.title(Component.translatable("itemGroup.meme_mobs.tab"))
.withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
.icon(() -> {
return CREATIVE_TAB_ICON.get().getDefaultInstance();
})
.displayItems((parameters, output) -> {
output.accept(CORN_KERNELS.get());
output.accept(CORN.get());
output.accept(ROASTED_CORN.get());
output.accept(WORMED_CORN.get());
output.accept(CORN_BUG.get());
net.minecraft.world.item.BlockItem wildCornItem =
(net.minecraft.world.item.BlockItem) com.inmain.mememobs.block.ModBlocks.WILD_CORN_ITEM.get();
if (wildCornItem != null) {
output.accept(wildCornItem);
}
output.accept(PIGEON_EGG.get());
output.accept(CRAZY_PIGEON_SPAWN_EGG.get());
output.accept(GIANT_PIGEON_SPAWN_EGG.get());
output.accept(CRAZY_PIGEON_DANCE_MUSIC_DISC.get());
output.accept(PIGEON_MEAT.get());
output.accept(ROASTED_PIGEON_MEAT.get());
output.accept(PIGEON_LEG_BAND.get());
output.accept(PIGEON_BACKPACK.get());
output.accept(PIGEON_GOGGLES.get());
output.accept(PIGEON_HELMET.get());
}).build()
);
}

