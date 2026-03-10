package com.inmain.mememobs;
import com.inmain.mememobs.entity.client.PigeonEggRenderer;
import com.inmain.mememobs.entity.client.PigeonRenderer;
import com.inmain.mememobs.entity.client.GiantPigeonRenderer;
import com.inmain.mememobs.entity.custom.PigeonEntity;
import com.inmain.mememobs.entity.custom.GiantPigeonEntity;
import com.inmain.mememobs.event.JukeboxEventHandler;
import com.inmain.mememobs.event.ServerTickHandler;
import com.inmain.mememobs.block.ModBlocks;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.item.ModItems;
import com.inmain.mememobs.worldgen.biome.ModBiomeModifierSerializers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Mod(MemeMobs.MOD_ID)
public class MemeMobs {
    public static final String MOD_ID = "meme_mobs";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public MemeMobs(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        ModItems.CREATIVE_TABS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlocks.BLOCK_ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        com.inmain.mememobs.item.ModSounds.SOUNDS.register(modEventBus);
        ModBiomeModifierSerializers.register();
        modEventBus.register(this);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.register(ClientEventHandler.class);
        }
        NeoForge.EVENT_BUS.register(JukeboxEventHandler.class);
        NeoForge.EVENT_BUS.register(ServerTickHandler.class);
        NeoForge.EVENT_BUS.register(new ForgeEventHandler());
        NeoForge.EVENT_BUS.register(new VanillaEggEventHandler());
    }
    @SubscribeEvent
    public void onCommonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("迷因生物 Mod 加载成功！");
    }
    @SubscribeEvent
    public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ModEntities.CRAZY_PIGEON.get(), PigeonEntity.createAttributes().build());
        event.put(ModEntities.GIANT_PIGEON.get(), GiantPigeonEntity.createAttributes().build());
    }
    @SubscribeEvent
    public void onSpawnPlacementRegistration(RegisterSpawnPlacementsEvent event) {
        event.register(
            ModEntities.CRAZY_PIGEON.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            PigeonEntity::checkPigeonSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
            ModEntities.GIANT_PIGEON.get(),
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            GiantPigeonEntity::checkGiantPigeonSpawnRules,
            RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }
    public static class ForgeEventHandler {
        @SubscribeEvent
        public void onRegisterCommands(RegisterCommandsEvent event) {
            event.getDispatcher().register(
                net.minecraft.commands.Commands.literal("mememobs")
                    .requires(source -> source.hasPermission(2))
                    .then(net.minecraft.commands.Commands.literal("help")
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("=== 迷因生物 Mod 调试命令 ==="), false);
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("/mememobs help - 显示此帮助信息"), false);
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("/mememobs locate pigeon - 定位最近的普通鸽子"), false);
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("/mememobs locate pigeon_giant - 定位最近的巨型鸽子"), false);
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("/mememobs locate corn - 定位最近的玉米作物"), false);
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("/mememobs locate corn_wild - 定位最近的野生玉米"), false);
                            return 1;
                        })
                    )
                    .then(net.minecraft.commands.Commands.literal("locate")
                        .then(net.minecraft.commands.Commands.literal("pigeon")
                            .executes(context -> locateNearestPigeon(context.getSource(), false))
                        )
                        .then(net.minecraft.commands.Commands.literal("pigeon_giant")
                            .executes(context -> locateNearestPigeon(context.getSource(), true))
                        )
                        .then(net.minecraft.commands.Commands.literal("corn")
                            .executes(context -> locateNearestCorn(context.getSource(), false))
                        )
                        .then(net.minecraft.commands.Commands.literal("corn_wild")
                            .executes(context -> locateNearestCorn(context.getSource(), true))
                        )
                    )
                    .then(net.minecraft.commands.Commands.literal("check_advancement")
                        .executes(context -> checkRootAdvancement(context.getSource()))
                    )
            );
        }
        private int locateNearestPigeon(net.minecraft.commands.CommandSourceStack source, boolean isGiant) {
            var player = source.getPlayer();
            if (player == null) {
                source.sendFailure(net.minecraft.network.chat.Component.literal("该命令只能由玩家执行"));
                return 0;
            }
            var entityType = isGiant ? ModEntities.GIANT_PIGEON.get() : ModEntities.CRAZY_PIGEON.get();
            String typeName = isGiant ? "巨型鸽子" : "普通鸽子";
            var nearbyEntities = player.level().getEntitiesOfClass(
                entityType.getBaseClass(),
                player.getBoundingBox().inflate(1000),
                e -> entityType.equals(e.getType())
            );
            if (nearbyEntities.isEmpty()) {
                source.sendFailure(net.minecraft.network.chat.Component.literal("附近没有找到" + typeName));
                return 0;
            }
            var nearest = nearbyEntities.stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(player)))
                .orElse(null);
            double distance = player.distanceTo(nearest);
            var coordsText = net.minecraft.network.chat.Component.literal(
                String.format("%.1f, %.1f, %.1f", nearest.getX(), nearest.getY(), nearest.getZ())
            ).withStyle(net.minecraft.ChatFormatting.AQUA)
             .withStyle(style -> style.withClickEvent(new net.minecraft.network.chat.ClickEvent(
                 net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND,
                 String.format("/tp %.1f %.1f %.1f", nearest.getX(), nearest.getY() + 1, nearest.getZ())
             )));
            var message = net.minecraft.network.chat.Component.literal(
                String.format("最近的%s位于：", typeName)
            ).append(coordsText).append(net.minecraft.network.chat.Component.literal(
                String.format("（距离：%.1f 方块）", distance)
            ));
            source.sendSuccess(() -> message, false);
            spawnLocatorParticles(player.level(), nearest.blockPosition());
            return 1;
        }
        private int locateNearestCorn(net.minecraft.commands.CommandSourceStack source, boolean isWild) {
            var player = source.getPlayer();
            if (player == null) {
                source.sendFailure(net.minecraft.network.chat.Component.literal("该命令只能由玩家执行"));
                return 0;
            }
            var blockType = isWild ? ModBlocks.WILD_CORN.get() : ModBlocks.CORN_CROP.get();
            String typeName = isWild ? "野生玉米" : "玉米作物";
            var searchRadius = 64;
            var playerPos = player.blockPosition();
            for (int x = playerPos.getX() - searchRadius; x <= playerPos.getX() + searchRadius; x++) {
                for (int z = playerPos.getZ() - searchRadius; z <= playerPos.getZ() + searchRadius; z++) {
                    for (int y = playerPos.getY() - 8; y <= playerPos.getY() + 32; y++) {
                        var pos = new net.minecraft.core.BlockPos(x, y, z);
                        var state = player.level().getBlockState(pos);
                        if (state.getBlock() == blockType) {
                            double distance = Math.sqrt(playerPos.distSqr(pos));
                            var coordsText = net.minecraft.network.chat.Component.literal(
                                String.format("%d, %d, %d", pos.getX(), pos.getY(), pos.getZ())
                            ).withStyle(net.minecraft.ChatFormatting.AQUA)
                             .withStyle(style -> style.withClickEvent(new net.minecraft.network.chat.ClickEvent(
                                 net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND,
                                 String.format("/tp %d %d %d", pos.getX(), pos.getY() + 1, pos.getZ())
                             )));
                            var message = net.minecraft.network.chat.Component.literal(
                                String.format("最近的%s位于：", typeName)
                            ).append(coordsText).append(net.minecraft.network.chat.Component.literal(
                                String.format("（距离：%.1f 方块）", distance)
                            ));
                            source.sendSuccess(() -> message, false);
                            spawnLocatorParticles(player.level(), pos);
                            return 1;
                        }
                    }
                }
            }
            source.sendFailure(net.minecraft.network.chat.Component.literal(
                "在 " + (searchRadius * 2) + "x" + (searchRadius * 2) + " 范围内没有找到" + typeName));
            return 0;
        }
        private void spawnLocatorParticles(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
            if (level.isClientSide) return;
            for (int i = 0; i < 20; i++) {
                var particlePos = pos.above(i);
                level.addParticle(
                    net.minecraft.core.particles.ParticleTypes.END_ROD,
                    particlePos.getX() + 0.5,
                    particlePos.getY() + 0.5,
                    particlePos.getZ() + 0.5,
                    0, 0.1, 0
                );
            }
            for (int i = 0; i < 16; i++) {
                double angle = (2 * Math.PI * i) / 16;
                double radius = 0.5;
                level.addParticle(
                    net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5 + Math.cos(angle) * radius,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5 + Math.sin(angle) * radius,
                    0, 0, 0
                );
            }
        }
        private int checkRootAdvancement(net.minecraft.commands.CommandSourceStack source) {
            var player = source.getPlayer();
            if (player == null) {
                source.sendFailure(net.minecraft.network.chat.Component.literal("该命令只能由玩家执行"));
                return 0;
            }
            var advancementManager = source.getServer().getAdvancements();
            var rootAdvancementHolder = advancementManager.get(net.minecraft.resources.ResourceLocation.parse("meme_mobs:root"));
            if (rootAdvancementHolder == null) {
                source.sendFailure(net.minecraft.network.chat.Component.literal("未找到根进度！"));
                return 0;
            }
            var rootAdvancement = rootAdvancementHolder.value();
            var progress = player.getAdvancements().getOrStartProgress(rootAdvancementHolder);
            var completedSet = new java.util.HashSet<String>();
            for (String s : progress.getCompletedCriteria()) {
                completedSet.add(s);
            }
            source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("=== 根进度检测 ==="), false);
            source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("已完成：" + (progress.isDone() ? "✅ 是" : "❌ 否")), false);
            source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("已完成的条件数：" + completedSet.size()), false);
            rootAdvancement.criteria().forEach((criteriaName, criteriaCondition) -> {
                boolean completed = completedSet.contains(criteriaName);
                String status = completed ? "✅ 已完成" : "❌ 未完成";
                source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("  - " + criteriaName + ": " + status), false);
            });
            return 1;
        }
    }
    public static class VanillaEggEventHandler {
        @SubscribeEvent
        public void onProjectileImpact(ProjectileImpactEvent event) {
            if (event.getProjectile() instanceof net.minecraft.world.entity.projectile.ThrownEgg vanillaEgg) {
                if (vanillaEgg.level().isClientSide) {
                    return;
                }
                int spawnCount = vanillaEgg.getRandom().nextInt(2) == 0 ? 1 : 0;
                if (spawnCount > 0 && vanillaEgg.getRandom().nextInt(32) == 0) {
                    spawnCount = 4;
                }
                if (spawnCount > 0) {
                    for (int i = 0; i < spawnCount; i++) {
                        com.inmain.mememobs.entity.custom.PigeonEntity pigeon = com.inmain.mememobs.entity.ModEntities.CRAZY_PIGEON.get().create(vanillaEgg.level());
                        if (pigeon != null) {
                            pigeon.setBaby(true);
                            pigeon.setColor(com.inmain.mememobs.entity.PigeonColor.CHICK);
                            pigeon.moveTo(vanillaEgg.getX(), vanillaEgg.getY(), vanillaEgg.getZ(), vanillaEgg.getYRot(), 0.0F);
                            vanillaEgg.level().addFreshEntity(pigeon);
                        }
                    }
                    event.setCanceled(true);
                }
            }
        }
    }
    @OnlyIn(Dist.CLIENT)
    public static class ClientEventHandler {
        @SubscribeEvent
        public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.CRAZY_PIGEON.get(), PigeonRenderer::new);
            event.registerEntityRenderer(ModEntities.GIANT_PIGEON.get(), GiantPigeonRenderer::new);
            event.registerEntityRenderer(ModEntities.PIGEON_EGG.get(), PigeonEggRenderer::new);
        }
    }
}

