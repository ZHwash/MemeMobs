package com.inmain.mememobs.entity.custom;


import com.inmain.mememobs.entity.DanceType;
import com.inmain.mememobs.entity.ModEntities;
import com.inmain.mememobs.entity.PigeonColor;
import com.inmain.mememobs.entity.equipment.PigeonEquipmentSlot;
import com.inmain.mememobs.entity.helper.*;
import com.inmain.mememobs.event.PigeonDanceManager;
import com.inmain.mememobs.item.ModItems;
import com.inmain.mememobs.item.ModSounds;
import com.inmain.mememobs.util.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PigeonEntity extends TamableAnimal implements GeoEntity, IPigeonFlightState {
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache(this);
    private int danceStartTick = 0;
    private final Map<Integer, Integer> dancePlayCounts = new HashMap<>();
    private static final double WALK_SPEED_THRESHOLD = 0.05D;
    private static final double RUN_SPEED_THRESHOLD = 0.15D;
    private static final int MOVE_STATE_CHECK_INTERVAL = 5;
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
    private int phase1StartTime = 0;
    
    private int temper = 0;
    private static final int MAX_TEMPER = 100;
    
    public int getTemper() {
        return this.temper;
    }
    
    public void setTemper(int value) {
        this.temper = value;
    }
    
    public double parabolicX = 0;
    public double parabolicPeakHeight = 0;
    public double parabolicTargetZ = 0;
    
    private double landingTargetX = 0;
    private double landingTargetZ = 0;
    private int lastOwnerCheckTick = 0;
    private double lastOwnerX = 0;
    private double lastOwnerZ = 0;
    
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
        return this.entityData.get(DATA_FLIGHT_PHASE);
    }
    
    @Override
    public void setFlightPhase(int phase) {
        this.entityData.set(DATA_FLIGHT_PHASE, phase);
    }
    
    public int getFlightSubPhase() {
        return flightSubPhase;
    }
    
    public void setFlightSubPhase(int subPhase) {
        this.flightSubPhase = subPhase;
    }
    
    public int getPhase1StartTime() {
        return phase1StartTime;
    }
    
    public void setPhase1StartTime(int startTime) {
        this.phase1StartTime = startTime;
    }
    
    public double getLandingTargetX() {
        return landingTargetX;
    }
    
    public void setLandingTargetX(double x) {
        this.landingTargetX = x;
    }
    
    public double getLandingTargetZ() {
        return landingTargetZ;
    }
    
    public void setLandingTargetZ(double z) {
        this.landingTargetZ = z;
    }
    
    public int getLastOwnerCheckTick() {
        return lastOwnerCheckTick;
    }
    
    public void setLastOwnerCheckTick(int tick) {
        this.lastOwnerCheckTick = tick;
    }
    
    public double getLastOwnerX() {
        return lastOwnerX;
    }
    
    public void setLastOwnerX(double x) {
        this.lastOwnerX = x;
    }
    
    public double getLastOwnerZ() {
        return lastOwnerZ;
    }
    
    public void setLastOwnerZ(double z) {
        this.lastOwnerZ = z;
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
    
    /**
     * 获取装备助手
     */
    public PigeonEquipmentHelper getEquipmentHelper() {
        return this.equipmentHelper;
    }
    
    /**
     * 初始化装备系统（在构造函数中调用）
     */
    private void initEquipment() {
        this.equipmentHelper = new PigeonEquipmentHelper(this);
    }


    public static final EntityDataAccessor<Integer> DATA_EGG_LAY_TIME = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    private static final int EGG_LAY_TIME_MIN = 1200;
    private static final int EGG_LAY_TIME_MAX = 2400;
    private static final EntityDataAccessor<Long> DATA_LAST_AMBIENT_SOUND_TIME = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.LONG);
    public static final long AMBIENT_SOUND_COOLDOWN = 15000L;
    
    private static final EntityDataAccessor<Integer> DATA_LEG_BAND_COLOR = 
        SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    
    private static final EntityDataAccessor<Boolean> DATA_IS_FLYING_TO_OWNER = 
        SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);
    
    private static final EntityDataAccessor<Integer> DATA_FLIGHT_PHASE = 
        SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    
    public static final EntityDataAccessor<CompoundTag> DATA_EQUIPMENT = 
        SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.COMPOUND_TAG);
    
    private int flightSubPhase = 0;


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
        builder.define(DATA_FLIGHT_PHASE, 0);
        PigeonEquipmentHelper.defineSynchedData(builder);
        builder.define(DATA_EGG_LAY_TIME, this.random.nextInt(EGG_LAY_TIME_MAX - EGG_LAY_TIME_MIN) + EGG_LAY_TIME_MIN);
        builder.define(DATA_LAST_AMBIENT_SOUND_TIME, 0L);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide) {
            boolean hasNearbyMusic = this.isNearbyPlayingJukebox();

            if (hasNearbyMusic && this.isTamed()) {
                if (!this.isDancing() || this.getDanceType() != DanceType.JUKEBOX) {
                    this.startDancing(DanceType.JUKEBOX, Constants.JUKEBOX_DANCE_DURATION);
                    PigeonAnimationState.selectInitialDanceAnimation(this);
                } else {
                    // 每 2 tick 检查一次舞蹈同步，确保快速响应领头鸽的切换
                    if (this.tickCount % 2 == 0) {
                        PigeonAnimationState.handleAutonomousDanceSwitching(this);
                    }
                }
            } else {
                if (this.isDancing() && this.getDanceType() == DanceType.JUKEBOX) {
                    this.stopDancing();
                }
            }
        }
        
        if (this.level().isClientSide && this.equipmentHelper != null) {
            this.equipmentHelper.updateFromServer();
        }

        if (!this.level().isClientSide && this.tickCount % (1800 + this.random.nextInt(34200)) == 0 && !this.isDancing()) {
            this.playCooSound();
        }

        if (!this.level().isClientSide && !this.isBaby() && this.isAlive()) {
            this.handleEggLaying();
        }

        if (this.isDancing()) {
            if (!this.level().isClientSide) {
                this.getNavigation().stop();
            }
            this.setDeltaMovement(Vec3.ZERO);
        }
        
        if (this.isSitting()) {
            if (!this.level().isClientSide) {
                this.getNavigation().stop();
            }
            this.setDeltaMovement(Vec3.ZERO);
        }
        
        if (!this.level().isClientSide && this.isTamed() && !this.isSitting() && !this.isDancing()) {
            Player owner = PigeonTameHelper.getOwner(this, this.level());
            if (owner != null) {
                double distance = this.distanceTo(owner);
                if (this.isFlyingToOwner()) {
                    this.handleFollowingMode();
                } else if (distance > 12.0D) {
                    this.handleFollowingMode();
                }
            }
        }

        if (this.isFlyingToOwner() && this.isTamed()) {
            Player owner = PigeonTameHelper.getOwner(this, this.level());
            if (owner != null && owner.isAlive()) {
                double dx = owner.getX() - this.getX();
                double dz = owner.getZ() - this.getZ();
                float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
                this.setYRot(targetYaw);
                this.yHeadRot = targetYaw;
                this.yBodyRot = targetYaw;
            }
        }

        PigeonGlidingHelper.applyGliding(this);
        if (!this.level().isClientSide && !this.isDancing()) {
            if (this.tickCount % 2 == 0) {
                this.updateMoveAnimationState();
            }
        }
    }

    public boolean isNearbyPlayingJukebox() {
        return PigeonDanceManager.isNearbyPlayingJukebox(this);
    }
    
    /**
     * 查找附近的唱片机位置
     * @return 唱片机位置，如果没有则返回 null
     */
    public BlockPos findNearbyJukebox() {
        if (this.level().isClientSide()) return null;
        
        BlockPos pos = this.blockPosition();
        int searchRange = 16;
        
        for (int x = -searchRange; x <= searchRange; x++) {
            for (int y = -8; y <= 8; y++) {
                for (int z = -searchRange; z <= searchRange; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState state = this.level().getBlockState(checkPos);
                    if (state.getBlock() instanceof net.minecraft.world.level.block.JukeboxBlock) {
                        if (state.getValue(net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD)) {
                            return checkPos;
                        }
                    }
                }
            }
        }
        return null;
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
        this.entityData.set(DATA_IS_DANCING, true);
        this.entityData.set(DATA_DANCE_TYPE, type.name());
        this.entityData.set(DATA_DANCE_END_TICK, this.tickCount + durationTicks);
            
        if (type == DanceType.JUKEBOX) {
            this.setDanceSwitchCounter(0);
            PigeonAnimationState.selectInitialDanceAnimation(this);
        }
    }
    
    /**
     * 自主管理舞蹈切换逻辑（委托给 PigeonAnimationState）
     */
    private void handleAutonomousDanceSwitching() {
        PigeonAnimationState.handleAutonomousDanceSwitching(this);
    }

    public void stopDancing() {
        this.entityData.set(DATA_IS_DANCING, false);
        this.entityData.set(DATA_DANCE_TYPE, DanceType.NONE.name());
        this.entityData.set(DATA_DANCE_END_TICK, 0);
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
        this.dancePlayCounts.clear();
    }
    public int getDanceStartTick() { return this.danceStartTick; }
    public void setDanceStartTick(int tick) { this.danceStartTick = tick; }
    
    public Integer getDancePlayCount(int danceId) { 
        return this.dancePlayCounts.get(danceId); 
    }
    public void incrementDancePlayCount(int danceId) {
        this.dancePlayCounts.put(danceId, this.dancePlayCounts.getOrDefault(danceId, 0) + 1);
    }
    public void resetDancePlayCount(int danceId) {
        this.dancePlayCounts.put(danceId, 0);
    }
    private void clearAllMoveStates() {
        PigeonMovementHelper.clearAllMoveStates(this);
    }
    private void updateMoveAnimationState() {
        PigeonMovementHelper.updateMoveAnimationState(this);
    }
    
    /**
     * 判断是否正在跟随玉米粒
     * @return true 如果正在跟随玉米粒
     */
    public boolean isFollowingCorn() {
        if (this.level().isClientSide) return false;
        if (this.isDancing()) return false;

        Player nearestPlayer = this.level().getNearestPlayer(this, Constants.FOLLOW_CORN_RANGE);
        if (nearestPlayer == null) return false;
        
        return PigeonInteractionHelper.isCornItemStatic(nearestPlayer.getMainHandItem()) || 
               PigeonInteractionHelper.isCornItemStatic(nearestPlayer.getOffhandItem());
    }
    
    /**
     * 判断是否已到达目标位置（停止跟随）
     * @return true 如果已到达玩家附近
     */
    public boolean hasReachedTarget() {
        if (this.level().isClientSide) return false;
        
        Player nearestPlayer = this.level().getNearestPlayer(this, Constants.STOP_DISTANCE_FROM_PLAYER * 2);
        if (nearestPlayer == null) return false;
        
        double distance = this.distanceToSqr(nearestPlayer);
        double stopDistance = Constants.STOP_DISTANCE_FROM_PLAYER * Constants.STOP_DISTANCE_FROM_PLAYER;
        return distance <= stopDistance;
    }
    
    /**
     * @return true 如果正在短距离散步（速度 >= 0.08）
     */
    public boolean isWalking() { return this.entityData.get(DATA_IS_WALKING); }
    
    /**
     * @return true 如果正在长距离移动（速度 >= 0.15）
     */
    public boolean isRunning() { return this.entityData.get(DATA_IS_RUNNING); }
    
    /**
     * @return true 如果正在跟随玉米粒（优先级最高）
     */
    public boolean isFollowing() { return this.entityData.get(DATA_IS_FOLLOWING); }
    
    /**
     * 设置行走状态（服务端同步到客户端）
     */
    public void setWalking(boolean walking) { 
        this.entityData.set(DATA_IS_WALKING, walking); 
    }
    
    /**
     * 设置奔跑状态（服务端同步到客户端）
     */
    public void setRunning(boolean running) { 
        this.entityData.set(DATA_IS_RUNNING, running); 
    }
    
    /**
     * 设置跟随状态（服务端同步到客户端）
     */
    public void setFollowing(boolean following) { 
        this.entityData.set(DATA_IS_FOLLOWING, following); 
    }
    
    /**
     * @return true 如果正在爬升/降落（在空中垂直移动）
     */
    public boolean isClimbing() { return this.entityData.get(DATA_IS_CLIMBING); }
    
    /**
     * 设置爬升状态（服务端同步到客户端）
     */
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

    /**
     * 增加驯服好感度
     */
    public boolean increaseTemper(int amount) {
        if (!this.isTamed()) {
            this.temper = Math.min(this.temper + amount, MAX_TEMPER);
            
            if (this.temper >= MAX_TEMPER && !this.level().isClientSide) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 尝试驯服鸽子
     */
    public boolean tryToTameWithCornBug(Player player) {
        if (this.isTamed()) {
            return false;
        }
        
        float successChance = 0.2F + (this.temper / (float)MAX_TEMPER) * 0.8F;
        boolean success = this.random.nextFloat() <= successChance;
        
        if (!success) {
            this.temper = Math.max(0, this.temper - 5);
        }
        
        return success;
    }
    
    /**
     * 尝试驯服鸽子
     * @deprecated 已废弃，使用 {@link #tryToTameWithCornBug(Player)} 代替
     */
    @Deprecated
    public boolean tryToTame(Player player) {
        if (this.isTamed()) {
            return false;
        }
        
        float successChance = 0.2F + (this.temper / (float)MAX_TEMPER) * 0.8F;
        boolean success = this.random.nextFloat() <= successChance;
        
        if (success && !net.neoforged.neoforge.event.EventHooks.onAnimalTame(this, player)) {
            this.setTamed(true);
            this.setOwnerUUID(player.getUUID());
            this.navigation.stop();
            this.setTarget(null);
            this.setSitting(true);
            this.spawnTamingParticles(true);
            return true;
        } else {
            this.spawnTamingParticles(false);
            this.temper = Math.max(0, this.temper - 5);
            return false;
        }
    }
    
    /**
     * 生成驯服粒子效果
     */
    @Override
    public void spawnTamingParticles(boolean tamed) {
        ParticleOptions particleoptions = tamed ? ParticleTypes.HEART : ParticleTypes.SMOKE;
        
        for (int i = 0; i < 7; i++) {
            double d0 = this.random.nextGaussian() * 0.02;
            double d1 = this.random.nextGaussian() * 0.02;
            double d2 = this.random.nextGaussian() * 0.02;
            this.level().addAlwaysVisibleParticle(particleoptions, 
                this.getRandomX(1.0), 
                this.getRandomY() + 0.5, 
                this.getRandomZ(1.0), 
                d0, d1, d2);
        }
        
        if (tamed) {
            this.playCooSoundTamedSuccess();
        } else {
            this.playCooSoundTamedFail();
        }
    }
    
    /**
     * 未驯服时是否会躲避玩家
     */
    public boolean shouldAvoidPlayer(Player player) {
        if (this.isTamed()) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 检查玩家是否可以靠近
     */
    public boolean canPlayerApproach(Player player) {
        if (this.isTamed()) {
            return true;
        }
        
        return player.isCrouching();
    }

    /**
     * 🔥 关键修复：重写传送判定方法，将传送距离从默认的 12D 改为 32D
     * @return true 如果应该尝试传送到主人身边
     */
    @Override
    public boolean shouldTryTeleportToOwner() {
        Player owner = PigeonTameHelper.getOwner(this, this.level());
        if (owner == null || !owner.isAlive()) {
            return false;
        }
        
        double distance = this.distanceTo(owner);
        return distance > 32.0D;
    }

    /**
     * 重写传送方法，确保传送到主人身边
     */
    @Override
    public void tryToTeleportToOwner() {
        Player owner = PigeonTameHelper.getOwner(this, this.level());
        if (owner != null && owner.isAlive()) {
            PigeonTameHelper.teleportToOwner(this, owner);
        }
    }
    
    /**
     * 检查鸽子是否可以站在玩家肩膀上
     */
    public boolean canSitOnPlayerShoulder(Player player) {
        if (!this.isTamed()) {
            return false;
        }
        
        List<Entity> passengers = this.getPassengers();
        return passengers.isEmpty() || passengers.get(0) == this;
    }
    
    /**
     * 处理站在玩家肩膀上的逻辑
     */
    public boolean trySitOnPlayerShoulder(Player player) {
        if (!this.canSitOnPlayerShoulder(player)) {
            return false;
        }
        
        if (!this.level().isClientSide) {
            this.startRiding(player);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean isFood(ItemStack stack) { 
        return PigeonInteractionHelper.isCornItemStatic(stack);
    }
    private boolean isMoving() { return this.getDeltaMovement().horizontalDistanceSqr() > 0.01D; }
    public boolean isMovingPublic() { return isMoving(); }
    
    /**
     * 🔥 处理驯服鸽子的跟随模式（委托给 PigeonFlightHelper）
     */
    private void handleFollowingMode() {
        if (!this.isTamed()) return;
        
        Player owner = PigeonTameHelper.getOwner(this, this.level());
        if (owner != null) {
            PigeonFlightHelper.updateFlight(this, owner);
        }
    }
    
    /**
     * 播放装备穿戴音效
     */
    public void playEquipSound(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.playSound(ModSounds.PIGEON_EQUIP.get(), 1.0F, 1.0F);
        }
    }
    
    /**
     * 生成装备穿戴/卸下粒子效果
     */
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
            this.setColor(PigeonSpawnHelper.getAppropriateSpawnColor(this, level, spawnType));
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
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

    /**
     * 🔥 关键修复：实现正确的附着点，让鸽子位于玩家头顶
     * @param vehicle 骑乘的实体（玩家）
     * @return 相对于骑乘者的偏移向量
     */
    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        if (vehicle instanceof Player) {
            return new Vec3(0.0, vehicle.getBbHeight() + 0.2, 0.0);
        }
        return super.getVehicleAttachmentPoint(vehicle);
    }

    /**
     * 注册鸽子的 AI 行为目标（委托给 PigeonAIGoalsConfig）
     * <p>
     * 按优先级顺序添加各种行为 Goal，包括：
     * - 基础生存行为（漂浮、恐慌、繁殖、诱惑）
     * - 社交与群体行为（同伴跟随、群体移动）
     * - 交互行为（观察玩家、随机观察）
     * <p>
     * 所有行为都会在鸽子跳舞时被禁用，确保舞蹈动画的正常播放
     */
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
        try {
            String colorName = tag.getString("PigeonColor");
            if (!colorName.isEmpty()) {
                this.setColor(PigeonColor.valueOf(colorName));
            } else {
                PigeonColor defaultColor = PigeonColor.getAdultRandom();
                this.setColor(defaultColor);
            }

            boolean isDancing = tag.getBoolean("IsDancing");
            int danceEndTick = tag.getInt("DanceEndTick");
            String danceTypeName = tag.getString("DanceType");

            this.entityData.set(DATA_IS_DANCING, isDancing);
            this.entityData.set(DATA_DANCE_END_TICK, danceEndTick);

            if (!danceTypeName.isEmpty()) {
                try {
                    DanceType danceType = DanceType.valueOf(danceTypeName);
                    this.entityData.set(DATA_DANCE_TYPE, danceType.name());
                } catch (IllegalArgumentException e) {
                    this.entityData.set(DATA_DANCE_TYPE, DanceType.NONE.name());
                }
            } else {
                this.entityData.set(DATA_DANCE_TYPE, DanceType.NONE.name());
            }

            int currentDanceAnimation = tag.getInt("CurrentDanceAnimation");
            int lastDanceAnimation = tag.getInt("LastDanceAnimation");
            int danceSwitchCounter = tag.getInt("DanceSwitchCounter");
            
            if (currentDanceAnimation >= 1 && currentDanceAnimation <= 4) {
                this.entityData.set(DATA_CURRENT_DANCE_ANIMATION, currentDanceAnimation);
            } else {
                this.entityData.set(DATA_CURRENT_DANCE_ANIMATION, 1);
            }
            
            if (lastDanceAnimation >= 0 && lastDanceAnimation <= 4) {
                this.entityData.set(DATA_LAST_DANCE_ANIMATION, lastDanceAnimation);
            } else {
                this.entityData.set(DATA_LAST_DANCE_ANIMATION, 0);
            }
            
            this.entityData.set(DATA_DANCE_SWITCH_COUNTER, Math.max(danceSwitchCounter, 0));
            
            this.entityData.set(DATA_IS_WALKING, tag.getBoolean("IsWalking"));
            this.entityData.set(DATA_IS_RUNNING, tag.getBoolean("IsRunning"));
            this.entityData.set(DATA_IS_FOLLOWING, tag.getBoolean("IsFollowing"));
            
            PigeonNBTHelper.loadTameData(this, tag);
            this.temper = tag.getInt("Temper");
            
            if (tag.contains("LegBandColor", 99)) {
                this.setLegBandColor(net.minecraft.world.item.DyeColor.byId(tag.getInt("LegBandColor")));
            }
            
            if (this.equipmentHelper != null) {
                this.equipmentHelper.loadFromNBT(tag);
            }
        } catch (Exception e) {
            PigeonColor defaultColor = PigeonColor.getAdultRandom();
            this.setColor(defaultColor);
        }
    }

    @Override
    public PigeonEntity getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        if (!(otherParent instanceof PigeonEntity otherPigeon)) {
            return null;
        }

        PigeonEntity baby = ModEntities.CRAZY_PIGEON.get().create(level);
        if (baby == null) {
            return null;
        }

        baby.setBaby(true);
        PigeonColor thisColor = this.getColor();
        PigeonColor otherColor = otherPigeon.getColor();

        if (thisColor == PigeonColor.CHICK || otherColor == PigeonColor.CHICK) {
            return null;
        }
        if (thisColor == PigeonColor.CHICKEN && otherColor == PigeonColor.CHICKEN) {
            baby.setColor(PigeonColor.CHICK);
        }
        else if ((thisColor == PigeonColor.BLUE || thisColor == PigeonColor.RED)
                && (otherColor == PigeonColor.BLUE || otherColor == PigeonColor.RED)) {
            baby.setColor(this.random.nextBoolean() ? thisColor : otherColor);
        }
        else {
            return null;
        }

        return baby;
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

    /**
     * 播放鸽子叫声（统一调用 ModSounds）
     */
    public void playCooSound() {
        if (this.isDancing()) return;
        
        long lastSoundTime = this.entityData.get(DATA_LAST_AMBIENT_SOUND_TIME);
        if (this.tickCount - lastSoundTime < AMBIENT_SOUND_COOLDOWN) {
            return;
        }
        
        this.entityData.set(DATA_LAST_AMBIENT_SOUND_TIME, (long) this.tickCount);
        SoundEvent soundEvent = ModSounds.getRandomCooSound(this.random);
        this.playSound(soundEvent, 1.0F, 1.0F);
    }
    
    /**
     * 驯服成功时播放的变调叫声
     */
    public void playCooSoundTamedSuccess() {
        SoundEvent soundEvent = ModSounds.getRandomCooSound(this.random);
        float pitch = 1.2F + this.random.nextFloat() * 0.3F;
        this.playSound(soundEvent, 1.0F, pitch);
    }
    
    /**
     * 驯服失败时播放的变调叫声
     */
    public void playCooSoundTamedFail() {
        SoundEvent soundEvent = ModSounds.getRandomCooSound(this.random);
        float pitch = 0.8F + this.random.nextFloat() * 0.1F;
        this.playSound(soundEvent, 1.0F, pitch);
    }
    
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isDancing()) return null;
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
    
    /**
     * 处理产卵逻辑
     */
    private void handleEggLaying() {
        int eggLayTime = this.entityData.get(DATA_EGG_LAY_TIME);
        if (eggLayTime > 0) {
            this.entityData.set(DATA_EGG_LAY_TIME, eggLayTime - 1);
        } else {
            if (this.random.nextInt(1200) == 0) {
                this.layEgg();
                this.entityData.set(DATA_EGG_LAY_TIME, this.random.nextInt(EGG_LAY_TIME_MAX - EGG_LAY_TIME_MIN) + EGG_LAY_TIME_MIN);
            }
        }
    }
    
    /**
     * 产卵方法
     */
    private void layEgg() {
        var eggItem = (this.getColor() == PigeonColor.CHICKEN) 
            ? net.minecraft.world.item.Items.EGG 
            : ModItems.PIGEON_EGG.get();
        var eggStack = new ItemStack(eggItem, 1);
        this.spawnAtLocation(eggStack);
    }
    
    /**
     * 自定义死亡掉落物
     */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean causedByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, causedByPlayer);
        if (!this.isBaby() && causedByPlayer && this.random.nextInt(60) == 0) {
            var recordItem = ModItems.CRAZY_PIGEON_DANCE_MUSIC_DISC.get();
            var recordStack = new ItemStack(recordItem, 1);
            this.spawnAtLocation(recordStack);
        }
        
        if (this.random.nextInt(3) == 0) {
            var featherItem = net.minecraft.world.item.Items.FEATHER;
            var featherStack = new ItemStack(featherItem, 1);
            this.spawnAtLocation(featherStack);
        }
    }
        
    /**
     * 缓降效果：免疫从高空落下的伤害（类似原版鸡）
     */
    @Override
    public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }
        
    /**
     * 受伤时在客户端播放 climb 动画，通过 AnimationController 自然过渡
     */
    @Override
    public void handleEntityEvent(byte eventId) {
        super.handleEntityEvent(eventId);
            
        if (eventId == 2) {
            if (this.level().isClientSide) {
                boolean wasClimbing = this.isClimbing();
                this.setClimbing(true);
                this.tickCount += 0;
            }
        }
    }
}