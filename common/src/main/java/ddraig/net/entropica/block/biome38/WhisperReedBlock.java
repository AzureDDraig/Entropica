package ddraig.net.entropica.block.biome38;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Whisper-Reed ({@code entropica:whisper_reed}) — Waterloggable 1-or-2-block-tall segmented
 * sea-jade stream &amp; shallow-pool reed crowned with Light-3D cyan hush-plumes ({@code Light 5}).
 * <ul>
 *   <li>Grows from {@code shape=single} (1 block tall) into {@code shape=lower} + {@code shape=upper}
 *       (2 blocks tall) via {@code randomTick} or {@link BonemealableBlock}!</li>
 *   <li>Supports {@code waterlogged=true} so reeds root naturally in shallow 1-block grove pools
 *       and send their glowing 2nd-block plume crown above the water surface.</li>
 *   <li>Shears collect intact; breaking by hand drops {@code entropica:abyssal_tendril};
 *       right-clicking with a {@link Items#GLASS_BOTTLE} gathers {@code entropica:acidic_spore_nectar}.</li>
 * </ul>
 */
public class WhisperReedBlock extends Block implements BonemealableBlock, SimpleWaterloggedBlock {

    public static final MapCodec<WhisperReedBlock> CODEC = simpleCodec(WhisperReedBlock::new);

    public enum ReedShape implements StringRepresentable {
        SINGLE("single"),
        LOWER("lower"),
        UPPER("upper");

        private final String serialized;

        ReedShape(String serialized) {
            this.serialized = serialized;
        }

        @Override
        public String getSerializedName() {
            return this.serialized;
        }
    }

    public static final EnumProperty<ReedShape> SHAPE = EnumProperty.create("shape", ReedShape.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    protected static final VoxelShape SHAPE_LOWER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    protected static final VoxelShape SHAPE_TOP = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 15.0D, 14.0D);

    private static final long NECTAR_COOLDOWN_TICKS = 6000L;
    private static final Map<BlockPos, Long> NECTAR_COOLDOWNS = new ConcurrentHashMap<>();

    private static final DustParticleOptions REED_CYAN_SPARK =
            new DustParticleOptions(0x7EF4EE, 0.50F);

    public WhisperReedBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(SHAPE, ReedShape.SINGLE)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE, WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape base = state.getValue(SHAPE) == ReedShape.LOWER ? SHAPE_LOWER : SHAPE_TOP;
        return base.move(state.getOffset(pos));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        BlockPos belowPos = context.getClickedPos().below();
        BlockState below = context.getLevel().getBlockState(belowPos);
        if (below.is(this) && below.getValue(SHAPE) == ReedShape.SINGLE) {
            return this.defaultBlockState()
                    .setValue(SHAPE, ReedShape.UPPER)
                    .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
        }
        return this.defaultBlockState()
                .setValue(SHAPE, ReedShape.SINGLE)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (state.getValue(SHAPE) == ReedShape.UPPER) {
            BlockPos belowPos = pos.below();
            BlockState below = level.getBlockState(belowPos);
            if (below.is(this) && below.getValue(SHAPE) == ReedShape.SINGLE) {
                level.setBlock(belowPos, below.setValue(SHAPE, ReedShape.LOWER), 3);
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        ReedShape shape = state.getValue(SHAPE);
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (shape == ReedShape.UPPER) {
            return below.is(this) && below.getValue(SHAPE) == ReedShape.LOWER;
        }
        if (below == null
                || below.isAir()
                || !below.getFluidState().isEmpty()
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLeavesBlock(below)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLogOrWoodOrPlanks(below)) {
            return false;
        }
        String belowPath = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if ("whispering_moss".equals(belowPath)
                || "abyssal_root_stone".equals(belowPath)
                || "lagoon_turf_moss".equals(belowPath)
                || "lagoon_overgrown_stone".equals(belowPath)
                || "overgrown_stone".equals(belowPath)
                || "vitae_moss".equals(belowPath)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.MUD)
                || below.is(Blocks.CLAY)
                || below.is(Blocks.SAND)
                || below.is(Blocks.GRAVEL)
                || below.is(Blocks.CALCITE)) {
            return true;
        }
        try {
            if (below.is(BlockTags.DIRT) || below.is(BlockTags.SAND)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return below.isFaceSturdy(level, belowPos, Direction.UP);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess tickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        ReedShape shape = state.getValue(SHAPE);
        if (direction == Direction.UP && shape == ReedShape.LOWER) {
            if (!neighborState.is(this) || neighborState.getValue(SHAPE) != ReedShape.UPPER) {
                return state.setValue(SHAPE, ReedShape.SINGLE);
            }
        }
        if (direction == Direction.DOWN) {
            if (!this.canSurvive(state, level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(SHAPE) == ReedShape.SINGLE && random.nextInt(8) == 0) {
            tryGrowTwoTall(level, pos, state);
        }
    }

    private boolean canGrowIntoAbove(LevelReader level, BlockPos abovePos) {
        BlockState above = level.getBlockState(abovePos);
        return above.isAir() || above.is(Blocks.WATER);
    }

    public boolean tryGrowTwoTall(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(SHAPE) != ReedShape.SINGLE) {
            return false;
        }
        BlockPos abovePos = pos.above();
        if (!canGrowIntoAbove(level, abovePos)) {
            return false;
        }
        boolean waterAbove = level.getFluidState(abovePos).getType() == Fluids.WATER;
        level.setBlock(pos, state.setValue(SHAPE, ReedShape.LOWER), 3);
        level.setBlock(abovePos, this.defaultBlockState()
                .setValue(SHAPE, ReedShape.UPPER)
                .setValue(WATERLOGGED, waterAbove), 3);
        return true;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.GLASS_BOTTLE)) {
            BlockPos basePos = state.getValue(SHAPE) == ReedShape.UPPER ? pos.below() : pos;
            long now = level.getGameTime();
            Long last = NECTAR_COOLDOWNS.get(basePos);
            if (last != null && (now - last) < NECTAR_COOLDOWN_TICKS) {
                return InteractionResult.PASS;
            }
            NECTAR_COOLDOWNS.put(basePos.immutable(), now);
            if (!level.isClientSide() && ModItems.ACIDIC_SPORE_NECTAR.isBound()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack nectar = new ItemStack(ModItems.ACIDIC_SPORE_NECTAR.get());
                if (!player.getInventory().add(nectar)) {
                    player.drop(nectar, false);
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.9F, 1.18F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(SHAPE) != ReedShape.LOWER && random.nextInt(14) == 0) {
            level.addParticle(
                    REED_CYAN_SPARK,
                    pos.getX() + 0.25D + random.nextDouble() * 0.50D,
                    pos.getY() + 0.65D + random.nextDouble() * 0.35D,
                    pos.getZ() + 0.25D + random.nextDouble() * 0.50D,
                    0.0D, 0.008D, 0.0D
            );
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        if (state.getValue(SHAPE) == ReedShape.SINGLE) {
            return canGrowIntoAbove(level, pos.above());
        }
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (state.getValue(SHAPE) == ReedShape.SINGLE && tryGrowTwoTall(level, pos, state)) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            BlockPos spread = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            BlockState cur = level.getBlockState(spread);
            if ((cur.isAir() || cur.is(Blocks.WATER))) {
                boolean wl = level.getFluidState(spread).getType() == Fluids.WATER;
                BlockState placed = this.defaultBlockState().setValue(SHAPE, ReedShape.SINGLE).setValue(WATERLOGGED, wl);
                if (placed.canSurvive(level, spread)) {
                    level.setBlock(spread, placed, 3);
                    break;
                }
            }
        }
    }
}
