package com.inmain.mememobs.block.custom;
import com.inmain.mememobs.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
public class CornCropBlock extends CropBlock implements BonemealableBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 7);
    public static final EnumProperty<DoubleBlockHalf> HALF = EnumProperty.create("half", DoubleBlockHalf.class);
    public static final int TWO_BLOCK_AGE_THRESHOLD = 3;
    private static final float GROWTH_SPEED = 1.0f;
    private static final VoxelShape[] LOWER_SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 8.0D, 12.0D),
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D)
    };
    private static final VoxelShape[] UPPER_SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D),
            Block.box(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D),
            Block.box(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D),
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 15.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D),
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D)
    };
    public CornCropBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(AGE, 0)
                .setValue(HALF, DoubleBlockHalf.LOWER));
    }
    private BlockPos getLowerPos(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        DoubleBlockHalf half = state.getValue(HALF);
        int age = state.getValue(AGE);
        return half == DoubleBlockHalf.LOWER ? LOWER_SHAPE_BY_AGE[age] : UPPER_SHAPE_BY_AGE[age];
    }
    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) != DoubleBlockHalf.LOWER) {
            BlockState belowState = level.getBlockState(pos.below());
            return belowState.is(this) && belowState.getValue(HALF) == DoubleBlockHalf.LOWER;
        } else {
            return this.mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
        }
    }
    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }
    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.CORN_KERNELS.get();
    }
    public int getAge(BlockState state) {
        return state.getValue(this.getAgeProperty());
    }
    public BlockState getStateForAge(int age) {
        return this.defaultBlockState().setValue(this.getAgeProperty(), age);
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, HALF);
    }
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        int age = state.getValue(AGE);
        if (age >= TWO_BLOCK_AGE_THRESHOLD) {
            BlockPos upperPos = pos.above();
            level.setBlock(upperPos, this.defaultBlockState().setValue(AGE, age).setValue(HALF, DoubleBlockHalf.UPPER), 2);
        }
    }
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (direction == (half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN) && !neighborState.is(this)) {
            level.destroyBlock(currentPos, true);
            return Blocks.AIR.defaultBlockState();
        }
        if (half == DoubleBlockHalf.UPPER) {
            BlockState lowerState = level.getBlockState(currentPos.below());
            if (lowerState.is(this) && !state.getValue(AGE).equals(lowerState.getValue(AGE))) {
                return state.setValue(AGE, lowerState.getValue(AGE));
            }
        } else {
            BlockState upperState = level.getBlockState(currentPos.above());
            if (upperState.is(this) && upperState.getValue(HALF) == DoubleBlockHalf.UPPER && !upperState.getValue(AGE).equals(state.getValue(AGE))) {
                level.setBlock(currentPos.above(), upperState.setValue(AGE, state.getValue(AGE)), 2);
            }
        }
        return super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
    }
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) >= 9 && !isMaxAge(state)) {
            int currentAge = getAge(state);
            float growthChance = GROWTH_SPEED / (currentAge + 1);
            if (random.nextFloat() < growthChance * 0.2f) {
                int newAge = currentAge + 1;
                BlockPos lowerPos = getLowerPos(pos, state);
                BlockState lowerState = level.getBlockState(lowerPos);
                if (lowerState.is(this) && lowerState.getValue(HALF) == DoubleBlockHalf.LOWER) {
                    level.setBlock(lowerPos, lowerState.setValue(AGE, newAge), 2);
                    if (newAge >= TWO_BLOCK_AGE_THRESHOLD) {
                        BlockPos upperPos = lowerPos.above();
                        if (!level.getBlockState(upperPos).is(this)) {
                            level.setBlock(upperPos, defaultBlockState().setValue(AGE, newAge).setValue(HALF, DoubleBlockHalf.UPPER), 2);
                        } else {
                            level.setBlock(upperPos, level.getBlockState(upperPos).setValue(AGE, newAge), 2);
                        }
                    }
                }
            }
        }
    }
    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int age = state.getValue(AGE);
        BlockPos lowerPos = getLowerPos(pos, state);
        if (age >= getMaxAge()) {
            if (!level.isClientSide) {
                int cornCount = 1 + level.random.nextInt(3);
                popResource(level, lowerPos, new ItemStack(ModItems.CORN.get(), cornCount));
                if (level.random.nextInt(2) == 0) {
                    int seedCount = 1 + level.random.nextInt(2);
                    popResource(level, lowerPos, new ItemStack(getBaseSeedId(), seedCount));
                }
                if (level.random.nextInt(33) == 0) {
                    popResource(level, lowerPos, new ItemStack(ModItems.WORMED_CORN.get(), 1));
                }
                level.setBlock(lowerPos, getStateForAge(0).setValue(HALF, DoubleBlockHalf.LOWER), 2);
                BlockPos upperPos = lowerPos.above();
                if (level.getBlockState(upperPos).is(this)) {
                    level.destroyBlock(upperPos, false);
                }
                level.levelEvent(2001, lowerPos, Block.getId(state));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack stack) {
        super.playerDestroy(level, player, pos, state, blockEntity, stack);
        BlockPos lowerPos = getLowerPos(pos, state);
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            int age = state.getValue(AGE);
            if (age >= 1) {
                if (age == getMaxAge()) {
                    popResource(level, lowerPos, new ItemStack(ModItems.CORN.get(), 1 + level.random.nextInt(3)));
                    popResource(level, lowerPos, new ItemStack(getBaseSeedId(), 1));
                    if (level.random.nextInt(33) == 0) {
                        popResource(level, lowerPos, new ItemStack(ModItems.WORMED_CORN.get(), 1));
                    }
                } else {
                    popResource(level, lowerPos, new ItemStack(getBaseSeedId(), 1));
                }
            }
        }
    }
    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return !isMaxAge(state);
    }
    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }
    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int currentAge = getAge(state);
        int maxAge = getMaxAge();
        BlockPos lowerPos = getLowerPos(pos, state);
        if (currentAge < maxAge) {
            int growthAmount = Math.min(random.nextInt(2) + 1, maxAge - currentAge);
            int newAge = currentAge + growthAmount;
            level.setBlock(lowerPos, getStateForAge(newAge).setValue(HALF, DoubleBlockHalf.LOWER), 2);
            if (newAge >= TWO_BLOCK_AGE_THRESHOLD) {
                BlockPos upperPos = lowerPos.above();
                if (!level.getBlockState(upperPos).is(this)) {
                    level.setBlock(upperPos, defaultBlockState().setValue(AGE, newAge).setValue(HALF, DoubleBlockHalf.UPPER), 2);
                } else {
                    level.setBlock(upperPos, level.getBlockState(upperPos).setValue(AGE, newAge), 2);
                }
            }
        }
    }
}

