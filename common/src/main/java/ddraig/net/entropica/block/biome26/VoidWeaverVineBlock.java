package ddraig.net.entropica.block.biome26;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Void-Weaver Vine ({@code entropica:void_weaver_vine}) — climbable deep-fissure purple vine
 * dotted with glowing gravity-defying spatial nodes.
 * <ul>
 *   <li>Hangs downward from sturdy stone ceilings or another Void-Weaver Vine above.</li>
 *   <li>Grows downward naturally on random ticks ({@code 12%} chance up to {@code 14} natural length)
 *       and extends {@code 1–3} blocks downward when fertilized with Bone Meal!</li>
 * </ul>
 */
public class VoidWeaverVineBlock extends Block implements BonemealableBlock, SimpleWaterloggedBlock {
    public static final MapCodec<VoidWeaverVineBlock> CODEC = simpleCodec(VoidWeaverVineBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D);
    public static final int MAX_NATURAL_GROWTH_LENGTH = 14;

    public VoidWeaverVineBlock(Properties properties) {
        super(properties.noCollision().randomTicks());
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        BlockState state = this.defaultBlockState().setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public boolean isSupportedAbove(LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState above = level.getBlockState(abovePos);
        return above.is(this)
                || Block.canSupportCenter(level, abovePos, Direction.DOWN)
                || above.isFaceSturdy(level, abovePos, Direction.DOWN);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return isSupportedAbove(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction == Direction.UP && !state.canSurvive(level, pos)) {
            tickAccess.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() >= 0.12F) {
            return;
        }
        BlockPos below = pos.below();
        if (below.getY() < level.getMinY() || !level.getBlockState(below).isAir()) {
            return;
        }
        int vinesAbove = 0;
        BlockPos check = pos.above();
        while (vinesAbove < MAX_NATURAL_GROWTH_LENGTH && level.getBlockState(check).is(this)) {
            vinesAbove++;
            check = check.above();
        }
        if (vinesAbove < MAX_NATURAL_GROWTH_LENGTH) {
            level.setBlock(below, this.defaultBlockState(), 2);
        }
    }

    private BlockPos findBottomTip(LevelReader level, BlockPos start) {
        BlockPos tip = start;
        while (tip.below().getY() >= level.getMinY() && level.getBlockState(tip.below()).is(this)) {
            tip = tip.below();
        }
        return tip;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        BlockPos tip = findBottomTip(level, pos);
        BlockPos below = tip.below();
        if (below.getY() < level.getMinY()) {
            return false;
        }
        BlockState belowState = level.getBlockState(below);
        return belowState.isAir() || belowState.is(Blocks.WATER);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos tip = findBottomTip(level, pos);
        int toGrow = 1 + random.nextInt(3);
        for (int i = 1; i <= toGrow; i++) {
            BlockPos target = tip.below(i);
            if (target.getY() < level.getMinY()) {
                break;
            }
            BlockState existing = level.getBlockState(target);
            if (existing.isAir() || existing.is(Blocks.WATER)) {
                boolean waterlogged = existing.getFluidState().getType() == Fluids.WATER;
                level.setBlock(target, this.defaultBlockState().setValue(WATERLOGGED, waterlogged), 2);
            } else {
                break;
            }
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() == this.asItem()) {
            BlockPos tip = findBottomTip(level, pos);
            BlockPos below = tip.below();
            if (below.getY() >= level.getMinY()) {
                BlockState belowState = level.getBlockState(below);
                if (belowState.isAir() || belowState.is(Blocks.WATER)) {
                    if (!level.isClientSide()) {
                        boolean waterlogged = belowState.getFluidState().getType() == Fluids.WATER;
                        level.setBlock(below, this.defaultBlockState().setValue(WATERLOGGED, waterlogged), 3);
                        level.playSound(null, below, SoundEvents.WEEPING_VINES_PLACE, SoundSource.BLOCKS, 0.9F, 1.0F);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(14) == 0) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.20D + random.nextDouble() * 0.65D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            level.addParticle(ParticleTypes.REVERSE_PORTAL, x, y, z, 0.0D, 0.012D, 0.0D);
        }
    }
}
