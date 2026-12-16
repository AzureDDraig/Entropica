package ddraig.net.entropica.block.biome39;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Galvanic Feather-Grass ({@code entropica:galvanic_feather_grass}) — 1-to-2-block-tall steppe
 * feather-grass styled after vanilla {@code tall_grass} in {@code static_spear_grass}'s copper-bronze
 * to electric-cyan palette ({@code Light 4}).
 */
public class GalvanicFeatherGrassBlock extends Block implements BonemealableBlock {

    public enum GrassShape implements StringRepresentable {
        SINGLE("single"),
        LOWER("lower"),
        UPPER("upper");

        private final String name;

        GrassShape(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final MapCodec<GalvanicFeatherGrassBlock> CODEC = simpleCodec(GalvanicFeatherGrassBlock::new);
    public static final EnumProperty<GrassShape> SHAPE = EnumProperty.create("shape", GrassShape.class);
    private static final VoxelShape SHAPE_LOWER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final VoxelShape SHAPE_TOP = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);

    private static final long NECTAR_COOLDOWN_TICKS = 6000L;
    private static final Map<BlockPos, Long> NECTAR_COOLDOWNS = new ConcurrentHashMap<>();

    public GalvanicFeatherGrassBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SHAPE, GrassShape.SINGLE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape base = state.getValue(SHAPE) == GrassShape.LOWER ? SHAPE_LOWER : SHAPE_TOP;
        return base.move(state.getOffset(pos));
    }

    @Override
    public long getSeed(BlockState state, BlockPos pos) {
        return Mth.getSeed(pos.getX(), pos.below(state.getValue(SHAPE) == GrassShape.UPPER ? 1 : 0).getY(), pos.getZ());
    }

    public static boolean isValidSoil(BlockState below) {
        if (below == null || below.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if ("steppe_turf_stone".equals(path)
                || "magnetic_iron_sand".equals(path)
                || "overgrown_stone".equals(path)
                || "vitae_moss".equals(path)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.SAND)) {
            return true;
        }
        try {
            return below.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        GrassShape shape = state.getValue(SHAPE);
        if (shape == GrassShape.UPPER) {
            BlockState below = level.getBlockState(pos.below());
            return below.is(this) && below.getValue(SHAPE) == GrassShape.LOWER;
        }
        return isValidSoil(level.getBlockState(pos.below()));
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        GrassShape shape = state.getValue(SHAPE);
        if (shape == GrassShape.LOWER && direction == Direction.UP) {
            if (!neighborState.is(this) || neighborState.getValue(SHAPE) != GrassShape.UPPER) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && state.getValue(SHAPE) == GrassShape.UPPER) {
            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            if (belowState.is(this) && belowState.getValue(SHAPE) == GrassShape.LOWER) {
                level.setBlock(belowPos, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, belowPos, Block.getId(belowState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.GLASS_BOTTLE)) {
            BlockPos basePos = state.getValue(SHAPE) == GrassShape.UPPER ? pos.below() : pos;
            long now = level.getGameTime();
            Long last = NECTAR_COOLDOWNS.get(basePos);
            if (last != null && (now - last) < NECTAR_COOLDOWN_TICKS) {
                return InteractionResult.PASS;
            }
            NECTAR_COOLDOWNS.put(basePos.immutable(), now);
            if (!level.isClientSide() && ModItems.FULGURITE_NECTAR.isBound()) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack nectar = new ItemStack(ModItems.FULGURITE_NECTAR.get());
                if (!player.getInventory().add(nectar)) {
                    player.drop(nectar, false);
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.85F, 1.2F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(SHAPE) != GrassShape.LOWER && random.nextInt(20) == 0) {
            level.addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.25D + random.nextDouble() * 0.5D,
                    pos.getY() + 0.65D + random.nextDouble() * 0.3D,
                    pos.getZ() + 0.25D + random.nextDouble() * 0.5D,
                    0.0D, 0.01D, 0.0D
            );
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        if (state.getValue(SHAPE) == GrassShape.SINGLE) {
            return level.getBlockState(pos.above()).isAir();
        }
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (state.getValue(SHAPE) == GrassShape.SINGLE && level.getBlockState(pos.above()).isAir()) {
            level.setBlock(pos, this.defaultBlockState().setValue(SHAPE, GrassShape.LOWER), 3);
            level.setBlock(pos.above(), this.defaultBlockState().setValue(SHAPE, GrassShape.UPPER), 3);
            return;
        }
        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (level.getBlockState(target).isAir() && this.defaultBlockState().canSurvive(level, target)) {
                level.setBlock(target, this.defaultBlockState().setValue(SHAPE, GrassShape.SINGLE), 3);
                return;
            }
        }
    }
}
