package com.inmain.mememobs.entity.custom;
import com.inmain.mememobs.entity.PigeonColor;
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
    public static AttributeSupplier.Builder createAttributes() {
        return PigeonEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FLYING_SPEED, 0.6D);
    }
    public static boolean checkGiantPigeonSpawnRules(EntityType<GiantPigeonEntity> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        var existingGiants = level.getEntitiesOfClass(GiantPigeonEntity.class,
            new net.minecraft.world.phys.AABB(
                -10000, -10000, -10000,
                10000, 10000, 10000
            ));
        if (!existingGiants.isEmpty()) {
            return false;
        }
        return Animal.checkAnimalSpawnRules(type, level, spawnType, pos, random);
    }
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @javax.annotation.Nullable SpawnGroupData spawnGroupData) {
        this.setBaby(false);
        this.setColor(PigeonColor.getAdultRandom());
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }
}

