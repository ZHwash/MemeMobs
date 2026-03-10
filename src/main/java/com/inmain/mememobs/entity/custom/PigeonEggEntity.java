package com.inmain.mememobs.entity.custom;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.helper.PigeonSpawnHelper;
import com.inmain.mememobs.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;

/**
 * 鸽子蛋投掷物实体
 * 处理鸽子蛋的投掷、碰撞和生成幼鸽逻辑
 */
public class PigeonEggEntity extends ThrowableItemProjectile {
    public PigeonEggEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }
    public PigeonEggEntity(Level level, LivingEntity shooter) {
        super(ModEntities.PIGEON_EGG.get(), shooter, level);
    }
    public PigeonEggEntity(Level level, double x, double y, double z) {
        super(ModEntities.PIGEON_EGG.get(), x, y, z, level);
    }
    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide) {
            PigeonSpawnHelper.spawnBabyPigeons(this.level(), this, isVanillaEgg());
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
    private boolean isVanillaEgg() {
        return this.getItem().getItem() == net.minecraft.world.item.Items.EGG;
    }
    @Override
    protected Item getDefaultItem() {
        return ModItems.PIGEON_EGG.get();
    }
}

