package com.inmain.mememobs.entity.custom;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.PigeonColor;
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
            spawnBabyPigeons(this.level(), this, isVanillaEgg());
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
    private boolean isVanillaEgg() {
        return this.getItem().getItem() == net.minecraft.world.item.Items.EGG;
    }
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, this.getItem()),
                        this.getX(), this.getY(), this.getZ(),
                        (this.random.nextDouble() - 0.5D) * 0.08D,
                        (this.random.nextDouble() - 0.5D) * 0.08D,
                        (this.random.nextDouble() - 0.5D) * 0.08D
                );
            }
        }
    }
    private static void spawnBabyPigeons(Level level, net.minecraft.world.entity.Entity eggSource, boolean isVanillaEgg) {
        int spawnCount = level.random.nextInt(8) == 0 ? 1 : 0;
        if (spawnCount > 0 && level.random.nextInt(32) == 0) {
            spawnCount = 4;
        }
        for (int i = 0; i < spawnCount; i++) {
            PigeonEntity pigeon = ModEntities.CRAZY_PIGEON.get().create(level);
            if (pigeon != null) {
                pigeon.setBaby(true);
                PigeonColor color = isVanillaEgg ? getPigeonColorForVanillaEgg(level.random)
                                                  : getPigeonColorForModEgg(level.random);
                pigeon.setColor(color);
                pigeon.moveTo(eggSource.getX(), eggSource.getY(), eggSource.getZ(), eggSource.getYRot(), 0.0F);
                level.addFreshEntity(pigeon);
            }
        }
    }
    private static PigeonColor getPigeonColorForVanillaEgg(RandomSource random) {
        PigeonColor[] allBabyColors = {PigeonColor.BLUE, PigeonColor.RED, PigeonColor.CHICK};
        return allBabyColors[random.nextInt(allBabyColors.length)];
    }
    private static PigeonColor getPigeonColorForModEgg(RandomSource random) {
        PigeonColor[] nonChickColors = {PigeonColor.BLUE, PigeonColor.RED};
        return nonChickColors[random.nextInt(nonChickColors.length)];
    }
    public static void handleVanillaEggHit(net.minecraft.world.entity.projectile.ThrownEgg vanillaEgg, net.minecraft.world.level.Level level) {
        spawnBabyPigeons(level, vanillaEgg, true);
    }
    @Override
    protected Item getDefaultItem() {
        return ModItems.PIGEON_EGG.get();
    }
}

