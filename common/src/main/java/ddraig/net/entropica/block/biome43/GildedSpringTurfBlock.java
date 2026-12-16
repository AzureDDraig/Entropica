package ddraig.net.entropica.block.biome43;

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
 * Gilded Spring-Turf ({@code entropica:gilded_vitae_turf}) — Row 1 Option C
 * sunlit emerald-gold meadow sod rooted over {@code Aureate Calcite} in
 * {@code 4.43 Radiant Fields} ({@code Vitae + Overgrowth} Materia).
 * <ul>
 *   <li>Emits warm {@code Light 4} and cushions falls by {@code -20%}.</li>
 *   <li>Spreads naturally onto adjacent exposed {@code Dirt} or {@code Aureate Calcite} in light {@code >= 9}.</li>
 *   <li>Bone Meal sprouts {@code Sun-Chalice Lily}, {@code Golden Pollen-Plume Grass}, and meadow clover.</li>
 * </ul>
 */
public class GildedSpringTurfBlock extends Block implements BonemealableBlock {

    public static final MapCodec<GildedSpringTurfBlock> CODEC = simpleCodec(GildedSpringTurfBlock::new);

    private static final ResourceLocation AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "aureate_calcite");
    private static final ResourceLocation SUN_CHALICE_LILY_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "sun_chalice_lily");
    private static final ResourceLocation GOLDEN_POLLEN_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "golden_pollen_grass");
    private static final ResourceLocation SUN_DEW_CLOVER_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "sun_dew_clover");

    public GildedSpringTurfBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance * 0.80D);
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
        Block aureateCalcite = BuiltInRegistries.BLOCK.getOptional(AUREATE_CALCITE_ID).orElse(Blocks.CALCITE);
        if (!canBeTurf(state, level, pos)) {
            level.setBlockAndUpdate(pos, aureateCalcite.defaultBlockState());
            return;
        }
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9) {
            BlockState defaultState = this.defaultBlockState();
            for (int i = 0; i < 4; i++) {
                BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                BlockState targetState = level.getBlockState(target);
                if ((targetState.is(Blocks.DIRT) || targetState.is(aureateCalcite)) && canPropagate(defaultState, level, target)) {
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
        Block lily = BuiltInRegistries.BLOCK.getOptional(SUN_CHALICE_LILY_ID).orElse(Blocks.DANDELION);
        Block clover = BuiltInRegistries.BLOCK.getOptional(SUN_DEW_CLOVER_ID).orElse(Blocks.SHORT_GRASS);
        Block pollenGrass = BuiltInRegistries.BLOCK.getOptional(GOLDEN_POLLEN_GRASS_ID).orElse(null);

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
            if (roll < 3 && pollenGrass instanceof DoublePlantBlock && level.getBlockState(target.above()).isAir()) {
                DoublePlantBlock.placeAt(level, pollenGrass.defaultBlockState(), target, 2);
            } else if (roll < 6) {
                BlockState fl = lily.defaultBlockState();
                if (fl.canSurvive(level, target)) {
                    level.setBlock(target, fl, 3);
                }
            } else if (roll < 8) {
                BlockState cl = clover.defaultBlockState();
                if (cl.canSurvive(level, target)) {
                    level.setBlock(target, cl, 3);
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
