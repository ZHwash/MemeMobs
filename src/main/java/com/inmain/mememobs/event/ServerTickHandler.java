package com.inmain.mememobs.event;
import com.inmain.mememobs.MemeMobs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
@EventBusSubscriber(modid = MemeMobs.MOD_ID)
public class ServerTickHandler {
    private static int tickCounter = 0;
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        tickCounter++;
        MinecraftServer server = event.getServer();
        if (tickCounter % 120 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
                scanNearbyJukeboxes(level);
                PigeonDanceManager.checkJukeboxStates(level);
            }
            if (tickCounter % 600 == 0) {
                PigeonDanceManager.cleanupExpiredJukeboxes();
            }
        }
    }
    private static void scanNearbyJukeboxes(ServerLevel level) {
        PigeonDanceManager.scanNearbyJukeboxes(level);
    }
}

