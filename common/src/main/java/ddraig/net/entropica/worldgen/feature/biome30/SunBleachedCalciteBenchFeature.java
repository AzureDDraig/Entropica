package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #30 Natural Feature #11: Sun-Bleached Calcite Bench ({@code mirage_peaks_calcite_bench}).
 * High-altitude ({@code Y >= 120}) natural stepped mountainside shelf ({@code 4-6} radius) of
 * sun-bleached {@code Calcite}, {@code vitreous_stone}, and walkable {@code mirage_strata_slab}
 * terrace risers.
 */
public class SunBleachedCalciteBenchFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MIN_CALCITE_BENCH_Y = 120;

    public SunBleachedCalciteBenchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int centerGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (centerGy == Integer.MIN_VALUE
                || centerGy < MIN_CALCITE_BENCH_Y
                || centerGy + 5 >= level.getMaxY() - 1) {
            return false;
        }

        int radius = 4 + random.nextInt(3); // 4..6 block shelf radius
        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx - radius - 1, cz - radius - 1)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx + radius + 1, cz + radius + 1)) {
            return false;
        }

        // Detect natural upslope -> downslope axis so the stepped bench follows the mountain contour!
        Direction upslopeDir = Direction.NORTH;
        int bestSlopeDiff = Integer.MIN_VALUE;
        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int upY = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + candidate.getStepX() * 3, centerGy, cz + candidate.getStepZ() * 3, 5, 5);
            int downY = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx - candidate.getStepX() * 3, centerGy, cz - candidate.getStepZ() * 3, 5, 5);
            if (upY == Integer.MIN_VALUE || downY == Integer.MIN_VALUE) {
                continue;
            }
            int diff = upY - downY;
            if (diff > bestSlopeDiff && Math.abs(diff) <= 6) {
                bestSlopeDiff = diff;
                upslopeDir = candidate;
            }
        }
        if (bestSlopeDiff == Integer.MIN_VALUE) {
            return false;
        }

        Direction contourDir = upslopeDir.getClockWise();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState vitreous = MirageBlossomTaigaCushionFeature.vitreousStone();
        BlockState strataStone = MirageBlossomTaigaCushionFeature.mirageStrataStone();
        BlockState strataSlabBot = MirageBlossomTaigaCushionFeature.mirageStrataSlab(SlabType.BOTTOM);
        BlockState air = Blocks.AIR.defaultBlockState();

        int acrossRadius = Math.max(3, radius - 1);
        int cellsPlaced = 0;

        for (int u = -acrossRadius; u <= acrossRadius; u++) {
            for (int w = -radius; w <= radius; w++) {
                double norm = (u * u) / (double) (acrossRadius * acrossRadius)
                        + (w * w) / (double) (radius * radius);
                if (norm > 1.0D) {
                    continue;
                }

                int wx = cx + upslopeDir.getStepX() * u + contourDir.getStepX() * w;
                int wz = cz + upslopeDir.getStepZ() * u + contourDir.getStepZ() * w;
                int localGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, wx, centerGy, wz, 5, 6);
                if (localGy == Integer.MIN_VALUE || Math.abs(localGy - centerGy) > 5) {
                    continue;
                }

                // 3 crisp geological terrace treads stepping upslope: lower (-1), middle (0), upper (+1)
                int terraceTier;
                boolean slabRiserLip = false;
                if (u <= -2) {
                    terraceTier = -1;
                    slabRiserLip = (u == -2);
                } else if (u <= 1) {
                    terraceTier = 0;
                    slabRiserLip = (u == 1);
                } else {
                    terraceTier = 1;
                }

                int benchY = Mth.clamp(centerGy + terraceTier, localGy - 1, localGy + 2);
                BlockState treadBlock = pickBenchRock(random, terraceTier, calcite, vitreous, strataStone);

                // Root bench solidly down into the mountainside so outer bench edges never float!
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, benchY, wz, stone, treadBlock, 8);
                cellsPlaced++;

                // Clear loose rocks/cover 1..2 blocks above the sun-bleached terrace tread
                for (int clearH = 1; clearH <= 2; clearH++) {
                    cursor.set(wx, benchY + clearH, wz);
                    BlockState above = level.getBlockState(cursor);
                    if (!above.isAir()
                            && (MirageBlossomTaigaCushionFeature.isNaturalMiragePeakGround(above)
                            || MirageBlossomTaigaCushionFeature.isReplaceableAirOrCover(above))) {
                        MirageBlossomTaigaCushionFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, benchY + clearH, wz, air);
                    }
                }

                // Walkable half-step Mirage Strata Slab transition along terrace riser lips
                if (slabRiserLip && random.nextFloat() < 0.72F) {
                    MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, wx, benchY + 1, wz, strataSlabBot);
                } else if (benchY + 1 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                        && random.nextFloat() < 0.34F) {
                    MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                            level, centerChunk, cursor, wx, benchY + 1, wz);
                }
            }
        }

        return cellsPlaced >= 10;
    }

    private BlockState pickBenchRock(
            RandomSource random, int tier,
            BlockState calcite, BlockState vitreous, BlockState strataStone
    ) {
        float roll = random.nextFloat();
        if (tier == 0) {
            return roll < 0.64F ? calcite : (roll < 0.86F ? vitreous : strataStone);
        }
        return roll < 0.52F ? calcite : (roll < 0.80F ? vitreous : strataStone);
    }
}
