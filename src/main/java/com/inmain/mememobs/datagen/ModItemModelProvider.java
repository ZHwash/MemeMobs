package com.inmain.mememobs.datagen;
import com.inmain.mememobs.item.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
public class ModItemModelProvider extends ItemModelProvider {
public ModItemModelProvider(PackOutput output, String modid, ExistingFileHelper existingFileHelper) {
super(output, modid, existingFileHelper);
}
@Override
protected void registerModels() {
basicItem(ModItems.CORN_KERNELS.get());
basicItem(ModItems.CORN.get());
basicItem(ModItems.PIGEON_EGG.get());
basicItem(ModItems.CRAZY_PIGEON_SPAWN_EGG.get());
basicItem(ModItems.CRAZY_PIGEON_DANCE_MUSIC_DISC.get());
}
}

