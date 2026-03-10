package com.inmain.mememobs.block;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.block.custom.CornCropBlock;
import com.inmain.mememobs.block.custom.WildCornBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
public class ModBlocks {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MemeMobs.MOD_ID);
   public static final DeferredRegister<Item> BLOCK_ITEMS = DeferredRegister.create(Registries.ITEM, MemeMobs.MOD_ID);
   public static final Supplier<Block> CORN_CROP = BLOCKS.register("corn_crop",
            () -> new CornCropBlock(Block.Properties.of()
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(net.minecraft.world.level.block.SoundType.CROP)
                    .noOcclusion()
                    .lightLevel(state -> 0)
                    .noLootTable())
    );
   public static final Supplier<Block> WILD_CORN = BLOCKS.register("wild_corn",
            () -> new WildCornBlock(Block.Properties.of()
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(net.minecraft.world.level.block.SoundType.GRASS)
                    .noOcclusion()
                    .lightLevel(state -> 0)
                    .noLootTable())
    );
   public static final Supplier<BlockItem> WILD_CORN_ITEM = BLOCK_ITEMS.register("wild_corn",
            () -> new ItemNameBlockItem(WILD_CORN.get(), new BlockItem.Properties())
    );
  public static final Supplier<BlockItem> CORN_CROP_ITEM = BLOCK_ITEMS.register("corn_crop_icon",
            () -> new ItemNameBlockItem(CORN_CROP.get(), new BlockItem.Properties())
    );
   public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ITEMS.register(bus);
    }
}

