package com.inmain.mememobs.entity.custom;
import com.inmain.mememobs.entity.PigeonColor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
public class GiantPigeonEntity extends PigeonEntity {
    public GiantPigeonEntity(EntityType<? extends GiantPigeonEntity> entityType, Level level) {
        super(entityType, level);
        setColor(PigeonColor.getAdultRandom());
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }
    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return super.isFood(stack);
    }
    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        net.minecraft.world.item.ItemStack itemstack = player.getItemInHand(hand);
        if (this.isFood(itemstack)) {
            if (!this.level().isClientSide && !this.isBaby() && !this.isInLove()) {
                this.playCooSound();
                this.spawnFeedingParticles();
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    @Override
    public void aiStep() {
        super.aiStep();
    }

    /**
     * 生成喂食粒子效果
     */
    private void spawnFeedingParticles() {
        for (int i = 0; i < 5; i++) {
            double x = this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
            double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
            double z = this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
            this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 0.1, 0);
        }
    }
    public static AttributeSupplier.Builder createAttributes() {
        return PigeonEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.MOVEMENT_SPEED, 1D)
                .add(Attributes.FLYING_SPEED, 2D);
    }
    public static boolean checkGiantPigeonSpawnRules(EntityType<GiantPigeonEntity> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        var existingGiants = level.getEntitiesOfClass(GiantPigeonEntity.class,
            new net.minecraft.world.phys.AABB(
                    -1000000, -1000000, -1000000,
                    1000000, 1000000, 1000000
            ));
        if (!existingGiants.isEmpty()) {
            return false;
        }
        if (level instanceof ServerLevelAccessor serverLevel) {
            var scoreboard = serverLevel.getServer().getScoreboard();
            var objectiveName = "giant_pigeon_spawned";
            if (scoreboard.getObjective(objectiveName) != null) {
                return false;
            }
        }
        return Animal.checkAnimalSpawnRules(type, level, spawnType, pos, random);
    }
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @javax.annotation.Nullable SpawnGroupData spawnGroupData) {
        this.setBaby(false);
        this.setColor(PigeonColor.getAdultRandom());
        // 设置世界标记：巨型鸽子已生成（防止无限生成）
        var scoreboard = level.getServer().getScoreboard();
        var objectiveName = "giant_pigeon_spawned";
        // 创建或获取计分板目标
        var objective = scoreboard.getObjective(objectiveName);
        if (objective == null) {
            objective = scoreboard.addObjective(
                    objectiveName,
                    net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY,
                    net.minecraft.network.chat.Component.literal("巨型鸽子生成标记"),
                    net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.INTEGER,
                    false,
                    null
            );
        }
        // 设置标记值为 1（表示已生成）
        var scoreHolder = net.minecraft.world.scores.ScoreHolder.forNameOnly("global_flag");
        var scoreAccess = scoreboard.getOrCreatePlayerScore(scoreHolder, objective, true);
        scoreAccess.set(1);

        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }
}

