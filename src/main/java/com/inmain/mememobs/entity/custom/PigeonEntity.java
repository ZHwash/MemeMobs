package com.inmain.mememobs.entity.custom;
import java.util.List;
import com.inmain.mememobs.MemeMobs;
import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.ai.PigeonFlockMovementGoal;
import com.inmain.mememobs.entity.ai.PigeonFollowCompanionGoal;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import com.inmain.mememobs.item.ModItems;
import com.inmain.mememobs.item.ModSounds;
import com.inmain.mememobs.util.Constants;
import com.inmain.mememobs.event.PigeonDanceManager;
import com.inmain.mememobs.entity.helper.PigeonFlightHelper;
import com.inmain.mememobs.entity.helper.IPigeonFlightState;
import com.inmain.mememobs.entity.helper.PigeonDanceHelper;
import com.inmain.mememobs.entity.helper.PigeonMovementHelper;
import com.inmain.mememobs.entity.helper.PigeonGlidingHelper;
import com.inmain.mememobs.entity.helper.PigeonSpawnHelper;
import com.inmain.mememobs.entity.helper.PigeonNBTHelper;
import com.inmain.mememobs.entity.helper.PigeonAIGoalsConfig;
import com.inmain.mememobs.entity.helper.PigeonInteractionHelper;
import com.inmain.mememobs.entity.helper.PigeonAnimationState;
import com.inmain.mememobs.entity.helper.PigeonEquipmentHelper;
import com.inmain.mememobs.entity.helper.PigeonBreedingHelper;
import com.inmain.mememobs.entity.helper.PigeonEggLayingHelper;
import com.inmain.mememobs.entity.helper.PigeonItemHelper;
import com.inmain.mememobs.entity.helper.PigeonTameHelper;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Arrays;
public class PigeonEntity extends TamableAnimal implements GeoEntity, FlyingAnimal, IPigeonFlightState {
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
    private static final TagKey<Item> CORN_SEEDS_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "seeds/corn"));
    private static final TagKey<Item> CORN_CROP_TAG = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "crops/corn"));
    private int danceStartTick = 0;
    private final int[] dancePlayCounts = new int[5];
    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    private float flapping = 1.0F;
    private float nextFlap = 1.0F;
    private static boolean isCornItem(ItemStack stack) {
        return PigeonItemHelper.isCornItem(stack);
    }
    public static final EntityDataAccessor<Boolean> DATA_IS_DANCING = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> DATA_DANCE_END_TICK = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<String> DATA_DANCE_TYPE = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Integer> DATA_CURRENT_DANCE_ANIMATION = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_LAST_DANCE_ANIMATION = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_DANCE_SWITCH_COUNTER = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_PIGEON_COLOR = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Boolean> DATA_IS_WALKING = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_IS_RUNNING = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_IS_FOLLOWING = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> DATA_IS_CLIMBING = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);
    private int followDelayTimer = 0;
    private int flightPhase = 0;
    private int temper = 0;
    public int getTemper() {
        return this.temper;
    }
    public void setTemper(int value) {
        this.temper = value;
    }
    public double parabolicX = 0;
    public double parabolicPeakHeight = 0;
    public double parabolicTargetX = 0;
    @Override
    public int getFollowDelayTimer() {
        return followDelayTimer;
    }
    @Override
    public void setFollowDelayTimer(int timer) {
        this.followDelayTimer = timer;
    }
    @Override
    public int getFlightPhase() {
        return flightPhase;
    }
    @Override
    public void setFlightPhase(int phase) {
        this.flightPhase = phase;
    }
    @Override
    public float yHeadRot() {
        return this.yHeadRot;
    }
    @Override
    public void setYHeadRot(float rot) {
        this.yHeadRot = rot;
    }
    @Override
    public float yBodyRot() {
        return this.yBodyRot;
    }
    @Override
    public void setYBodyRot(float rot) {
        this.yBodyRot = rot;
    }
    private PigeonEquipmentHelper equipmentHelper;
    public PigeonEquipmentHelper getEquipmentHelper() {
        return this.equipmentHelper;
    }
    private void initEquipment() {
        this.equipmentHelper = new PigeonEquipmentHelper(this);
    }
    public static final EntityDataAccessor<Integer> DATA_EGG_LAY_TIME = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> DATA_LAST_AMBIENT_SOUND_TIME = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.LONG);
    public static final long AMBIENT_SOUND_COOLDOWN = 15000L;
    private static final int RECORD_DROP_CHANCE = 60;
    private static final int FEATHER_DROP_CHANCE = 3;
    private static final EntityDataAccessor<Integer> DATA_LEG_BAND_COLOR =
        SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_IS_FLYING_TO_OWNER =
        SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);
    public PigeonEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        setColor(PigeonColor.getAdultRandom());
        initEquipment();
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_IS_DANCING, false);
        builder.define(DATA_DANCE_END_TICK, 0);
        builder.define(DATA_DANCE_TYPE, DanceType.NONE.name());
        builder.define(DATA_CURRENT_DANCE_ANIMATION, 1);
        builder.define(DATA_LAST_DANCE_ANIMATION, 0);
        builder.define(DATA_DANCE_SWITCH_COUNTER, 0);
        builder.define(DATA_PIGEON_COLOR, PigeonColor.BLUE.name());
        builder.define(DATA_IS_WALKING, false);
        builder.define(DATA_IS_RUNNING, false);
        builder.define(DATA_IS_FOLLOWING, false);
        builder.define(DATA_IS_CLIMBING, false);
        builder.define(DATA_LEG_BAND_COLOR, net.minecraft.world.item.DyeColor.RED.getId());
        builder.define(DATA_IS_FLYING_TO_OWNER, false);
        PigeonEquipmentHelper.defineSynchedData(builder);
        builder.define(DATA_EGG_LAY_TIME, this.random.nextInt(Constants.EGG_LAY_TIME_MAX - Constants.EGG_LAY_TIME_MIN) + Constants.EGG_LAY_TIME_MIN);
        builder.define(DATA_LAST_AMBIENT_SOUND_TIME, 0L);
    }
    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        flyingPathNavigation.setCanPassDoors(true);
        return flyingPathNavigation;
    }
    @Override
    public void aiStep() {
        super.aiStep();
        this.calculateFlapping();
        if (!this.level().isClientSide) {
            handleJukeboxDanceLogic();
            if (this.tickCount % (1800 + this.random.nextInt(34200)) == 0 && !this.isDancing()) {
                this.playCooSound();
            }
            if (!this.isBaby() && this.isAlive()) {
                PigeonEggLayingHelper.handleEggLaying(this);
            }
            if (this.isDancing() || this.isSitting()) {
                this.getNavigation().stop();
                this.setDeltaMovement(Vec3.ZERO);
            }
            if (this.isTamed() && !this.isSitting() && !this.isDancing()) {
                this.handleFollowingMode();
            }
            if (!this.isDancing() && this.tickCount % 2 == 0) {
                this.updateMoveAnimationState();
            }
            if (!this.isDancing() && !this.isFollowingCorn() && this.tickCount % 10 == 0) {
                this.updateSocialBehavior();
            }
        }
        if (this.level().isClientSide && this.equipmentHelper != null) {
            this.equipmentHelper.updateFromServer();
        }
        PigeonGlidingHelper.applyGliding(this);
    }
    private void calculateFlapping() {
        this.oFlap = this.flap;
        this.oFlapSpeed = this.flapSpeed;
        this.flapSpeed = this.flapSpeed + (float)(!this.onGround() && !this.isPassenger() ? 4 : -1) * 0.3F;
        this.flapSpeed = Mth.clamp(this.flapSpeed, 0.0F, 1.0F);
        if (!this.onGround() && this.flapping < 1.0F) {
            this.flapping = 1.0F;
        }
        this.flapping *= 0.9F;
        Vec3 vec3 = this.getDeltaMovement();
        if (!this.onGround() && vec3.y < 0.0) {
            this.setDeltaMovement(vec3.multiply(1.0, 0.6, 1.0));
        }
        this.flap = this.flap + this.flapping * 2.0F;
    }
    @Override
    public boolean isFlying() {
        return !this.onGround();
    }
    @Override
    protected boolean canFlyToOwner() {
        return true;
    }
    private void handleJukeboxDanceLogic() {
        boolean hasNearbyMusic = PigeonDanceHelper.isNearbyPlayingJukebox(this);
        if (hasNearbyMusic && this.isTamed()) {
            if (!this.isDancing() || this.getDanceType() != DanceType.JUKEBOX) {
                PigeonDanceHelper.startDancing(this, DanceType.JUKEBOX, Constants.JUKEBOX_DANCE_DURATION);
            } else {
                if (this.tickCount % 10 == 0) {
                    PigeonDanceHelper.handleAutonomousDanceSwitching(this);
                }
            }
        } else {
            if (this.isDancing() && this.getDanceType() == DanceType.JUKEBOX) {
                PigeonDanceHelper.stopDancing(this);
            }
        }
    }
    public boolean isNearbyPlayingJukebox() {
        return PigeonDanceHelper.isNearbyPlayingJukebox(this);
    }
    public BlockPos findNearbyJukebox() {
        return PigeonDanceHelper.findNearbyJukebox(this);
    }
    public boolean isDancing() { return this.entityData.get(DATA_IS_DANCING); }
    public int getDanceEndTick() { return this.entityData.get(DATA_DANCE_END_TICK); }
    public DanceType getDanceType() {
        try {
            return DanceType.valueOf(this.entityData.get(DATA_DANCE_TYPE));
        } catch (IllegalArgumentException e) {
            return DanceType.NONE;
        }
    }
    public boolean isSitting() { return this.isInSittingPose(); }
    public void setSitting(boolean sitting) { this.setInSittingPose(sitting); }
    public boolean isFlyingToOwner() { return this.entityData.get(DATA_IS_FLYING_TO_OWNER); }
    public void setFlyingToOwner(boolean flying) { this.entityData.set(DATA_IS_FLYING_TO_OWNER, flying); }
    public int getCurrentDanceAnimation() { return this.entityData.get(DATA_CURRENT_DANCE_ANIMATION); }
    public int getLastDanceAnimation() { return this.entityData.get(DATA_LAST_DANCE_ANIMATION); }
    public int getDanceSwitchCounter() { return this.entityData.get(DATA_DANCE_SWITCH_COUNTER); }
    public void setCurrentDanceAnimation(int animationIndex) {
        this.entityData.set(DATA_CURRENT_DANCE_ANIMATION, animationIndex);
    }
    public void setLastDanceAnimation(int animationIndex) {
        this.entityData.set(DATA_LAST_DANCE_ANIMATION, animationIndex);
    }
    public void setDanceSwitchCounter(int counter) {
        this.entityData.set(DATA_DANCE_SWITCH_COUNTER, counter);
    }
    public void incrementDanceSwitchCounter() {
        int current = this.getDanceSwitchCounter();
        this.entityData.set(DATA_DANCE_SWITCH_COUNTER, current + 1);
    }
    public void startDancing(DanceType type, int durationTicks) {
        PigeonDanceHelper.startDancing(this, type, durationTicks);
    }
    private void handleAutonomousDanceSwitching() {
        PigeonDanceHelper.handleAutonomousDanceSwitching(this);
    }
    public void stopDancing() {
        PigeonDanceHelper.stopDancing(this);
    }
    public void setDancing(boolean dancing) {
        this.entityData.set(DATA_IS_DANCING, dancing);
    }
    public void setDanceType(DanceType type) {
        this.entityData.set(DATA_DANCE_TYPE, type.name());
    }
    public void setDanceEndTick(int tick) {
        this.entityData.set(DATA_DANCE_END_TICK, tick);
    }
    public void resetAllDancePlayCounts() {
        Arrays.fill(dancePlayCounts, 0);
    }
    public int getDanceStartTick() { return this.danceStartTick; }
    public void setDanceStartTick(int tick) { this.danceStartTick = tick; }
    public Integer getDancePlayCount(int danceId) {
        return this.dancePlayCounts[danceId];
    }
    public void incrementDancePlayCount(int danceId) {
        this.dancePlayCounts[danceId]++;
    }
    public void resetDancePlayCount(int danceId) {
        this.dancePlayCounts[danceId] = 0;
    }
    private void clearAllMoveStates() {
        PigeonMovementHelper.clearAllMoveStates(this);
    }
    private void updateMoveAnimationState() {
        Player nearestPlayer = null;
        boolean isFollowingCorn = false;
        if (!this.level().isClientSide) {
            nearestPlayer = this.level().getNearestPlayer(this, Math.max(
                Constants.FOLLOW_CORN_RANGE,
                Constants.STOP_DISTANCE_FROM_PLAYER * 2
            ));
            isFollowingCorn = this.isFollowingCorn(nearestPlayer);
        }
        PigeonMovementHelper.updateMoveAnimationState(this, isFollowingCorn, nearestPlayer);
    }
    public boolean isFollowingCorn() {
        if (this.level().isClientSide) return false;
        if (this.isDancing()) return false;
        Player nearestPlayer = this.level().getNearestPlayer(this, Constants.FOLLOW_CORN_RANGE);
        if (nearestPlayer == null) return false;
        return PigeonItemHelper.hasCornInHand(nearestPlayer);
    }
    public boolean isFollowingCorn(Player nearestPlayer) {
        if (this.level().isClientSide) return false;
        if (this.isDancing()) return false;
        if (nearestPlayer == null) return false;
        return PigeonItemHelper.hasCornInHand(nearestPlayer);
    }
    public boolean hasReachedTarget() {
        if (this.level().isClientSide) return false;
        Player nearestPlayer = this.level().getNearestPlayer(this, Constants.STOP_DISTANCE_FROM_PLAYER * 2);
        if (nearestPlayer == null) return false;
        double distance = this.distanceToSqr(nearestPlayer);
        double stopDistance = Constants.STOP_DISTANCE_FROM_PLAYER * Constants.STOP_DISTANCE_FROM_PLAYER;
        return distance <= stopDistance;
    }
    public boolean hasReachedTarget(Player nearestPlayer) {
        if (this.level().isClientSide) return false;
        if (nearestPlayer == null) return false;
        double distance = this.distanceToSqr(nearestPlayer);
        double stopDistance = Constants.STOP_DISTANCE_FROM_PLAYER * Constants.STOP_DISTANCE_FROM_PLAYER;
        return distance <= stopDistance;
    }
    public boolean isWalking() { return this.entityData.get(DATA_IS_WALKING); }
    public boolean isRunning() { return this.entityData.get(DATA_IS_RUNNING); }
    public boolean isFollowing() { return this.entityData.get(DATA_IS_FOLLOWING); }
    public void setWalking(boolean walking) {
        this.entityData.set(DATA_IS_WALKING, walking);
    }
    public void setRunning(boolean running) {
        this.entityData.set(DATA_IS_RUNNING, running);
    }
    public void setFollowing(boolean following) {
        this.entityData.set(DATA_IS_FOLLOWING, following);
    }
    public boolean isClimbing() { return this.entityData.get(DATA_IS_CLIMBING); }
    public void setClimbing(boolean climbing) {
        this.entityData.set(DATA_IS_CLIMBING, climbing);
    }
    public boolean isTamed() {
        return this.isTame();
    }
    public void setTamed(boolean tamed) {
        this.setTame(tamed, true);
    }
    public UUID getOwnerUUID() {
        return super.getOwnerUUID();
    }
    public void setOwnerUUID(UUID uuid) {
        super.setOwnerUUID(uuid);
    }
    public net.minecraft.world.item.DyeColor getLegBandColor() {
        return net.minecraft.world.item.DyeColor.byId(this.entityData.get(DATA_LEG_BAND_COLOR));
    }
    public void setLegBandColor(net.minecraft.world.item.DyeColor color) {
        this.entityData.set(DATA_LEG_BAND_COLOR, color.getId());
    }
    public Player getOwner(Level level) {
        UUID uuid = getOwnerUUID();
        if (uuid == null || level == null) {
            return null;
        }
        return level.getPlayerByUUID(uuid);
    }
    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        if (this.isBaby()) {
            return null;
        }
        if (this.getColor() == PigeonColor.CHICKEN) {
            var lootTable = ResourceKey.create(
                Registries.LOOT_TABLE,
                ResourceLocation.parse("minecraft:entities/chicken")
            );
            return lootTable;
        }
        var lootTable = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(MemeMobs.MOD_ID, "entities/crazy_pigeon")
        );
        return lootTable;
    }
    @Override
    public void ageUp(int seconds) {
        super.ageUp(seconds);
        if (this.level().isClientSide) {
            for (int i = 0; i < Constants.HAPPY_PARTICLE_COUNT; i++) {
                double x = this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
                double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
                double z = this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, Constants.PARTICLE_Y_VELOCITY, 0);
            }
        }
    }
    public boolean increaseTemper(int amount) {
        return PigeonTameHelper.increaseTemper(this, amount);
    }
    public void tryToTameWithCornBug(Player player) {
        PigeonTameHelper.tryToTameWithCornBug(this, player);
    }
    public boolean shouldAvoidPlayer(Player player) {
        return PigeonTameHelper.shouldAvoidPlayer(this, player);
    }
    public boolean canPlayerApproach(Player player) {
        return PigeonTameHelper.canPlayerApproach(this, player);
    }
    public boolean canSitOnPlayerShoulder(Player player) {
        return PigeonTameHelper.canSitOnPlayerShoulder(this, player);
    }
    public boolean trySitOnPlayerShoulder(Player player) {
        return PigeonTameHelper.trySitOnPlayerShoulder(this, player);
    }
    @Override
    public boolean isFood(ItemStack stack) {
        return isCornItem(stack);
    }
    private boolean isMoving() { return this.getDeltaMovement().horizontalDistanceSqr() > 0.01D; }
    public boolean isMovingPublic() { return isMoving(); }
    public void spawnFeedingParticles() {
        for (int i = 0; i < 5; i++) {
            double x = this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
            double y = this.getY() + this.random.nextDouble() * this.getBbHeight();
            double z = this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 0.1, 0);
        }
    }
    private void updateSocialBehavior() {
    }
    private void handleFollowingMode() {
        if (!this.isTamed()) return;
        Player owner = this.getOwner(this.level());
        PigeonFlightHelper.updateFlight(this, owner);
    }
    public void playEquipSound(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.playSound(ModSounds.PIGEON_EQUIP.get(), 1.0F, 1.0F);
        }
    }
    public void spawnEquipParticles(PigeonEquipmentSlot slot, boolean isEquipping) {
        var particleOptions = isEquipping ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SMOKE;
        for (int i = 0; i < 5; i++) {
            double d0 = this.random.nextGaussian() * 0.02;
            double d1 = this.random.nextGaussian() * 0.02;
            double d2 = this.random.nextGaussian() * 0.02;
            this.level().addParticle(particleOptions,
                this.getRandomX(1.0),
                this.getRandomY() + 0.5,
                this.getRandomZ(1.0),
                d0, d1, d2);
        }
    }
    public static boolean checkPigeonSpawnRules(EntityType<PigeonEntity> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return PigeonSpawnHelper.checkPigeonSpawnRules(type, level, spawnType, pos, random);
    }
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @javax.annotation.Nullable SpawnGroupData spawnGroupData) {
        if (spawnType == MobSpawnType.SPAWN_EGG || spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
            if (level.getRandom().nextBoolean()) {
                this.setBaby(true);
            } else {
                this.setBaby(false);
            }
        } else if (spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.STRUCTURE) {
            this.setBaby(false);
        }
        boolean isBredOffspring = spawnType == MobSpawnType.BREEDING;
        if (!isBredOffspring) {
            this.setColor(getAppropriateSpawnColor(level, spawnType));
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }
    @Deprecated(since = "1.21.1-0.0.3", forRemoval = true)
    private PigeonColor getAppropriateSpawnColor(ServerLevelAccessor level, MobSpawnType spawnType) {
        return PigeonNBTHelper.getAppropriateSpawnColor(this, level, spawnType);
    }
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "pigeon_controller", 0, this::handleAnimation));
    }
    private PlayState handleAnimation(AnimationState<PigeonEntity> state) {
        return PigeonAnimationState.handleAnimation(this, state);
    }
    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.animatableCache; }
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return PigeonInteractionHelper.handleMobInteract(this, player, hand, stack);
    }
    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        if (vehicle instanceof Player) {
            return new Vec3(0.0, vehicle.getBbHeight() + 0.2, 0.0);
        }
        return super.getVehicleAttachmentPoint(vehicle);
    }
    @Override
    protected void registerGoals() {
        PigeonAIGoalsConfig.registerAllGoals(this);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, Constants.MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, Constants.MOVEMENT_SPEED)
                .add(Attributes.FOLLOW_RANGE, Constants.FOLLOW_RANGE)
                .add(Attributes.STEP_HEIGHT, Constants.STEP_HEIGHT);
    }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        PigeonColor actualColor = this.getColor();
        tag.putString("PigeonColor", actualColor.name());
        PigeonNBTHelper.saveDanceData(this, tag);
        PigeonNBTHelper.saveMovementData(this, tag);
        PigeonNBTHelper.saveTameData(this, tag);
        tag.putInt("Temper", this.temper);
        tag.putInt("LegBandColor", this.getLegBandColor().getId());
        if (this.equipmentHelper != null) {
            this.equipmentHelper.saveToNBT(tag);
        }
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        PigeonNBTHelper.loadAllData(this, tag);
    }
    @Override
    public PigeonEntity getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return PigeonBreedingHelper.getBreedOffspring(this, (PigeonEntity) otherParent, level);
    }
    public PigeonColor getColor() {
        try {
            return PigeonColor.valueOf(this.entityData.get(DATA_PIGEON_COLOR));
        } catch (IllegalArgumentException e) {
            PigeonColor defaultColor = PigeonColor.BLUE;
            this.entityData.set(DATA_PIGEON_COLOR, defaultColor.name());
            return defaultColor;
        }
    }
    public void setColor(PigeonColor color) {
        if (color == null) {
            color = PigeonColor.BLUE;
        }
        this.entityData.set(DATA_PIGEON_COLOR, color.name());
    }
    public void playCooSound() {
        long lastSoundTime = this.entityData.get(DATA_LAST_AMBIENT_SOUND_TIME);
        if (this.tickCount - lastSoundTime < AMBIENT_SOUND_COOLDOWN) {
            return;
        }
        this.entityData.set(DATA_LAST_AMBIENT_SOUND_TIME, (long) this.tickCount);
        SoundEvent soundEvent = ModSounds.getRandomCooSound(this.random);
        this.playSound(soundEvent, 1.0F, 1.0F);
    }
    public void playCooSoundTamedSuccess() {
        float pitch = 1.2F + this.random.nextFloat() * 0.3F;
        playTamedSoundWithPitch(pitch);
    }
    public void playCooSoundTamedFail() {
        float pitch = 0.8F + this.random.nextFloat() * 0.1F;
        playTamedSoundWithPitch(pitch);
    }
    private void playTamedSoundWithPitch(float pitch) {
        long lastSoundTime = this.entityData.get(DATA_LAST_AMBIENT_SOUND_TIME);
        if (this.tickCount - lastSoundTime < 300) {
            return;
        }
        this.entityData.set(DATA_LAST_AMBIENT_SOUND_TIME, (long) this.tickCount);
        SoundEvent soundEvent = ModSounds.getRandomCooSound(this.random);
        this.playSound(soundEvent, 1.0F, pitch);
    }
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isDancing()) return null;
        long lastSoundTime = this.entityData.get(DATA_LAST_AMBIENT_SOUND_TIME);
        if (this.tickCount - lastSoundTime < 18000) {
            return null;
        }
        this.entityData.set(DATA_LAST_AMBIENT_SOUND_TIME, (long) this.tickCount);
        return ModSounds.getAmbientSound(this.getColor(), this.random);
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.getHurtSound(this.getColor());
    }
    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.getDeathSound(this.getColor());
    }
    @Override
    protected void playStepSound(BlockPos pos, BlockState blockState) {
        SoundEvent stepSound = ModSounds.getStepSound(this.getColor());
        this.playSound(stepSound, 0.5F, 1.0F);
    }
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean causedByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, causedByPlayer);
        if (!this.isBaby() && causedByPlayer && this.random.nextInt(RECORD_DROP_CHANCE) == 0) {
            var recordItem = ModItems.CRAZY_PIGEON_DANCE_MUSIC_DISC.get();
            var recordStack = new ItemStack(recordItem, 1);
            this.spawnAtLocation(recordStack);
        }
        if (this.random.nextInt(FEATHER_DROP_CHANCE) == 0) {
            var featherItem = net.minecraft.world.item.Items.FEATHER;
            var featherStack = new ItemStack(featherItem, 1);
            this.spawnAtLocation(featherStack);
        }
    }
    @Override
    public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }
    @Override
    public void handleEntityEvent(byte eventId) {
        super.handleEntityEvent(eventId);
        if (eventId == 2 && this.level().isClientSide) {
            this.triggerAnim("pigeon_controller", "animation.pigeon.climb");
        }
    }
}

