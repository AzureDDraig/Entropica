package ddraig.net.entropica.block.biome41;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

/**
 * Heather-Flecked Barrow Turf ({@code entropica:barrow_heath_turf}) — Row 1 Option A
 * temperate moorland sod of {@code 4.41 Barrow Heath} ({@code Barrow + Overgrowth} Materia).
 * <ul>
 *   <li>Spreads naturally onto adjacent exposed {@code Dirt} in light {@code >= 9}, and
 *       reverts to {@code Dirt} when smothered beneath opaque blocks or water.</li>
 *   <li>Bone Meal sprouts {@code Cairn Bell-Heather}, {@code Boreal Heather}, and moorland ferns.</li>
 * </ul>
 */
public class BarrowHeathTurfBlock extends Block implements BonemealableBlock {

    public static final MapCodec<BarrowHeathTurfBlock> CODEC = simpleCodec(BarrowHeathTurfBlock::new);

    public BarrowHeathTurfBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    private static boolean canBeTurf(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState above = level.getBlockState(abovePos);
        if (above.is(Blocks.SNOW) && above.getValue(SnowLayerBlock.LAYERS) == 1) {
            return true;
        }
        if (above.getFluidState().getAmount() == 8) {
            return false;
        }
        int blocked = LightEngine.getLightBlockInto(state, above, Direction.UP, above.getLightBlock());
        return blocked < 15;
    }

    private static boolean canPropagate(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        return canBeTurf(state, level, pos) && !level.getFluidState(abovePos).is(FluidTags.WATER);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canBeTurf(state, level, pos)) {
            level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
            return;
        }
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9) {
            BlockState defaultState = this.defaultBlockState();
            for (int i = 0; i < 4; i++) {
                BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                if (level.getBlockState(target).is(Blocks.DIRT) && canPropagate(defaultState, level, target)) {
                    level.setBlockAndUpdate(target, defaultState);
                }
            }
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        Block cairnHeather = BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "cairn_bell_heather"))
                .orElse(Blocks.FERN);
        Block borealHeather = BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "boreal_heather"))
                .orElse(Blocks.SHORT_GRASS);

        for (int i = 0; i < 16; i++) {
            BlockPos target = pos.above().offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (!level.getBlockState(target).isAir()) {
                continue;
            }
            BlockState soil = level.getBlockState(target.below());
            if (!soil.is(this) && !soil.is(Blocks.GRASS_BLOCK)) {
                continue;
            }
            int roll = random.nextInt(10);
            BlockState plant = roll < 5
                    ? cairnHeather.defaultBlockState()
                    : (roll < 7 ? borealHeather.defaultBlockState() : Blocks.FERN.defaultBlockState());
            if (plant.canSurvive(level, target)) {
                level.setBlock(target, plant, 3);
            }
        }
    }
}
