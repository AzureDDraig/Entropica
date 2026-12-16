package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.feature.DeepMossMushroomTreeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Plantable Small Deep-Moss Mushroom ({@code entropica:deep_moss_mushroom}) — spawns alongside
 * underground {@code Overgrown Deepslate} / {@code Overgrown Stone} pockets in all {@code 11}
 * {@link DeepMossType} colors &amp; glowing variants ({@code Light 8} on glowing variants).
 * Grows into a full color-matched Deep-Moss Mushroom Tree when fertilized with Bone Meal!
 */
public class DeepMossMushroomPlantBlock extends Block implements BonemealableBlock {

    public static final MapCodec<DeepMossMushroomPlantBlock> CODEC = simpleCodec(DeepMossMushroomPlantBlock::new);
    public static final EnumProperty<DeepMossType> MOSS_TYPE = OvergrownDeepslateBlock.MOSS_TYPE;
    public static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D);

    public DeepMossMushroomPlantBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MOSS_TYPE, DeepMossType.NORMAL));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOSS_TYPE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return state.getValue(MOSS_TYPE).applyToStack(new ItemStack(this), MOSS_TYPE);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        BlockItemStateProperties explicit = stack.get(DataComponents.BLOCK_STATE);
        if (explicit != null) {
            DeepMossType stackType = explicit.get(MOSS_TYPE);
            if (stackType != null) {
                return this.defaultBlockState().setValue(MOSS_TYPE, stackType);
            }
        }
        // If planted from an untagged default stack onto a colored Deep Moss or Overgrown Deepslate block, inherit its strain!
        BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
        DeepMossType inherited = detectSubstrateStrain(below);
        return this.defaultBlockState().setValue(MOSS_TYPE, inherited);
    }

    public static DeepMossType detectSubstrateStrain(BlockState below) {
        if (below == null || below.isAir()) {
            return DeepMossType.NORMAL;
        }
        if (below.getBlock() instanceof DeepMossBlock dmBlock) {
            return dmBlock.getMossType();
        }
        if (below.hasProperty(MOSS_TYPE)) {
            return below.getValue(MOSS_TYPE);
        }
        return DeepMossType.NORMAL;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below == null || below.isAir()) {
            return false;
        }
        if (below.getBlock() instanceof DeepMossBlock
                || OvergrownSpreadHelper.isOvergrownTurfBlock(below)
                || below.is(Blocks.DEEPSLATE)
                || below.is(Blocks.COBBLED_DEEPSLATE)
                || below.is(Blocks.TUFF)
                || below.is(Blocks.STONE)
                || below.is(Blocks.CALCITE)
                || below.is(Blocks.DIORITE)
                || below.is(Blocks.GRANITE)
                || below.is(Blocks.ANDESITE)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.MYCELIUM)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.MUD)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (Entropica.MODID.equals(key.getNamespace())) {
            String path = key.getPath();
            if (path.contains("moss") || path.contains("overgrown") || path.contains("turf")
                    || path.contains("loam") || path.contains("peat") || path.contains("slate")) {
                return true;
            }
        }
        try {
            if (below.is(BlockTags.MUSHROOM_GROW_BLOCK)
                    || below.is(BlockTags.DIRT)
                    || below.is(BlockTags.BASE_STONE_OVERWORLD)) {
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
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        DeepMossType strain = state.getValue(MOSS_TYPE);
        DustParticleOptions mote = strain.getParticleOptions();
        if (mote != null && random.nextInt(12) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.35D + random.nextDouble() * 0.35D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            level.addParticle(mote, x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() < 0.45F;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        DeepMossType strain = state.getValue(MOSS_TYPE);
        if (strain == DeepMossType.NORMAL) {
            DeepMossType substrateStrain = detectSubstrateStrain(level.getBlockState(pos.below()));
            if (substrateStrain != DeepMossType.NORMAL) {
                strain = substrateStrain;
            }
        }
        DeepMossMushroomTreeHelper.growFromSapling(level, random, pos, state, strain);
    }
}
