package ddraig.net.entropica.block.biome42;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

/**
 * Singularity Clover-Turf ({@code entropica:null_clover_turf}) — Row 1 Option C
 * star-speckled deep clover sod rooted over dark {@code Void Stone} in
 * {@code 4.42 Void-Touched Grasslands} ({@code Null-U + Overgrowth} Materia).
 * <ul>
 *   <li>Emits soft star-speckled {@code Light 3} and cushions falls by {@code -25%}.</li>
 *   <li>Spreads naturally onto adjacent exposed {@code Dirt} or {@code Void Stone} in light {@code >= 9},
 *       and remains stable when suspended on floating spires or inverted ceiling gardens!</li>
 *   <li>Bone Meal sprouts {@code Phase-Snap Bellflower}, {@code Rift-Plume Prairie Grass}, and prairie flora.</li>
 * </ul>
 */
public class SingularityCloverTurfBlock extends Block implements BonemealableBlock {

    public static final MapCodec<SingularityCloverTurfBlock> CODEC = simpleCodec(SingularityCloverTurfBlock::new);

    private static final ResourceLocation VOID_STONE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "void_stone");
    private static final ResourceLocation BELLFLOWER_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "phase_snap_bellflower");
    private static final ResourceLocation PLUME_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "rift_plume_grass");

    public SingularityCloverTurfBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance * 0.75D);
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
            // Preserve upside-down ceiling garden turf when open air is directly underneath!
            if (level.getBlockState(pos.below()).isAir()) {
                return;
            }
            Block voidStone = BuiltInRegistries.BLOCK.getOptional(VOID_STONE_ID).orElse(Blocks.DIRT);
            level.setBlockAndUpdate(pos, voidStone.defaultBlockState());
            return;
        }
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9) {
            BlockState defaultState = this.defaultBlockState();
            for (int i = 0; i < 4; i++) {
                BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                BlockState targetState = level.getBlockState(target);
                if (targetState.is(Blocks.DIRT) && canPropagate(defaultState, level, target)) {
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
        Block bellflower = BuiltInRegistries.BLOCK.getOptional(BELLFLOWER_ID).orElse(Blocks.CORNFLOWER);
        Block plumeGrass = BuiltInRegistries.BLOCK.getOptional(PLUME_GRASS_ID).orElse(null);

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
            if (!soil.is(this) && !soil.is(Blocks.GRASS_BLOCK) && !soil.is(Blocks.MOSS_BLOCK)) {
                continue;
            }
            int roll = random.nextInt(10);
            if (roll < 3 && plumeGrass instanceof DoublePlantBlock && level.getBlockState(target.above()).isAir()) {
                DoublePlantBlock.placeAt(level, plumeGrass.defaultBlockState(), target, 2);
            } else if (roll < 6) {
                BlockState fl = bellflower.defaultBlockState();
                if (fl.canSurvive(level, target)) {
                    level.setBlock(target, fl, 3);
                }
            } else {
                BlockState gr = Blocks.SHORT_GRASS.defaultBlockState();
                if (gr.canSurvive(level, target)) {
                    level.setBlock(target, gr, 3);
                }
            }
        }
    }
}
