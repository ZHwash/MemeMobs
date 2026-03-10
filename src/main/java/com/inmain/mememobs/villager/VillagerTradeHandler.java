package com.inmain.mememobs.villager;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.item.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
@EventBusSubscriber(modid = MemeMobs.MOD_ID)
public class VillagerTradeHandler {
@SubscribeEvent
public static void onVillagerTrades(VillagerTradesEvent event) {
addVillageTrade(event, "farmer", 1,
new RandomPriceSellItemListing(new ItemStack(ModItems.CORN.get()), 1, 22, 26, 16, 2));
addVillageTrade(event, "butcher", 1,
new RandomPriceSellItemListing(new ItemStack(ModItems.PIGEON_MEAT.get()), 1, 12, 14, 16, 2));
addVillageTrade(event, "butcher", 2,
new RandomPriceOrderItemListing(new ItemStack(ModItems.ROASTED_PIGEON_MEAT.get()), 1, 8, 10, 16, 5));
addVillageTrade(event, "farmer", 2,
new RandomPriceOrderItemListing(new ItemStack(ModItems.CORN_KERNELS.get()), 1, 1, 4, 16, 5));
}
@SubscribeEvent
public static void onWandererTrades(WandererTradesEvent event) {
List<VillagerTrades.ItemListing> genericTrades = event.getGenericTrades();
genericTrades.add(new RandomPriceOrderItemListing(
new ItemStack(ModItems.CORN_KERNELS.get()), 1, 2, 8, 16, 2));
}
public static void addVillageTrade(VillagerTradesEvent event, String villager, int level,
VillagerTrades.ItemListing listing) {
Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();
VillagerProfession profession = event.getType();
if (profession.name().equals(villager)) {
trades.get(level).add(listing);
}
}
}

