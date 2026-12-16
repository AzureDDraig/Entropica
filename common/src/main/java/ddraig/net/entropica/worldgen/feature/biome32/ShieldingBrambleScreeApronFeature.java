package ddraig.net.entropica.worldgen.feature.biome32;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #32 Natural Feature #10: Shielding-Bramble Scree Apron
 * ({@code dust_scoured_alpine_shielding_bramble_scree}).
 *
 * <p>Stepped full-cube mountain talus apron ({@code 6-9} blocks long) of {@link Blocks#GRAVEL},
 * {@link Blocks#COARSE_DIRT}, and {@code entropica:quartz_rubble} draped on top with
 * {@code entropica:shielding_bramble} (strictly {@code 0} slabs, {@code 0} stairs).</p>
 */
public class ShieldingBrambleScreeApronFeature extends Feature<NoneFeatureConfiguration> {

    public ShieldingBrambleScreeApronFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int apronLength = 6 + random.nextInt(4); // 6..9 blocks long
        int halfBack = apronLength / 2;

        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox - halfBack - 4, oz - halfBack - 4)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox + halfBack + 4, oz + halfBack + 4)) {
            return false;
        }

        int baseGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 8 >= level.getMaxY() - 1) {
            return false;
        }

        Direction downSlopeDir = detectDownslopeDirection(level, centerChunk, cursor, ox, baseGy, oz, random);
        int dxStep = downSlopeDir.getStepX();
        int dzStep = downSlopeDir.getStepZ();
        int px = (dxStep == 0) ? 1 : 0;
        int pz = (dzStep == 0) ? 1 : 0;

        BlockState deepStone = Blocks.ANDESITE.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState quartzRubble = DustScrubAegisFloraMosaicFeature.quartzRubble();

        int talusCells = 0;
        int bramblesPlaced = 0;

        // 1. Build stepped full-cube talus cone widening downslope from apex (+2 cubes) -> bench (+1 cube) -> toe fan (flush)
        for (int step = 0; step < apronLength; step++) {
            int relStep = step - halfBack;
            int halfWidth = (step <= 1) ? 1 : (step >= apronLength - 2 ? 3 : 2);

            for (int side = -halfWidth; side <= halfWidth; side++) {
                if (Math.abs(side) == halfWidth && step > 1 && random.nextFloat() < 0.28F) {
                    continue;
                }
                int x = ox + dxStep * relStep + px * side;
                int z = oz + dzStep * relStep + pz * side;
                int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 5);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 5) {
                    continue;
                }

                // Stepped full-cube talus elevation: upper talus head rises 2 full cubes, mid-apron 1 cube, lower fan flush
                int stepRaise;
                if (step < apronLength / 3) {
                    stepRaise = (Math.abs(side) == 0) ? 2 : 1;
                } else if (step < (apronLength * 2) / 3) {
                    stepRaise = (Math.abs(side) <= 1) ? 1 : 0;
                } else {
                    stepRaise = (side == 0 && step == (apronLength * 2) / 3 && random.nextBoolean()) ? 1 : 0;
                }

                // Solid stone/coarse-dirt backing beneath every column so gravity-falling Gravel & quartz_rubble never drop!
                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, deepStone, coarseDirt, 5);

                int topY = gy + stepRaise;
                for (int y = gy; y <= topY; y++) {
                    BlockState screeBlock = (y < topY)
                            ? coarseDirt
                            : pickTalusBlock(random, gravel, coarseDirt, quartzRubble);
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, y, z, screeBlock);
                }
                DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, x, topY + 1, z);
                talusCells++;

                // 2. Drape top of the full-cube scree apron with entropica:shielding_bramble
                boolean centralBrambleMat = (Math.abs(side) <= 1 && step >= 1 && step <= apronLength - 2);
                if (random.nextFloat() < (centralBrambleMat ? 0.16F : 0.08F)) {
                    if (DustScrubAegisFloraMosaicFeature.tryPlaceShieldingBramble(
                            level, centerChunk, cursor, x, topY + 1, z)) {
                        bramblesPlaced++;
                    }
                } else if (Math.abs(side) == halfWidth && random.nextFloat() < 0.20F) {
                    DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(
                            level, centerChunk, cursor, x, topY + 1, z);
                }
            }
        }

        // Guarantee deterministic shielding_bramble drape along spine if RNG was sparse
        if (bramblesPlaced < 1) {
            for (int s = -1; s <= 1; s++) {
                int bx = ox + dxStep * s;
                int bz = oz + dzStep * s;
                int bgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, bx, baseGy + 2, bz, 3, 4);
                if (bramblesPlaced < 1 && bgy != Integer.MIN_VALUE
                        && DustScrubAegisFloraMosaicFeature.tryPlaceShieldingBrambleDirect(
                                level, centerChunk, cursor, bx, bgy + 1, bz)) {
                    bramblesPlaced++;
                }
            }
        }

        return talusCells >= 8 && bramblesPlaced >= 1;
    }

    private static Direction detectDownslopeDirection(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int ox, int baseGy, int oz, RandomSource random
    ) {
        Direction bestDir = null;
        int bestDrop = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int aheadGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, ox + dir.getStepX() * 3, baseGy, oz + dir.getStepZ() * 3, 3, 5);
            int behindGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, ox - dir.getStepX() * 3, baseGy, oz - dir.getStepZ() * 3, 5, 3);
            if (aheadGy != Integer.MIN_VALUE && behindGy != Integer.MIN_VALUE) {
                int drop = behindGy - aheadGy;
                if (drop > bestDrop) {
                    bestDrop = drop;
                    bestDir = dir;
                }
            }
            if (bestDir == null) {
                bestDir = dir;
            }
        }
        return bestDir != null ? bestDir : Direction.EAST;
    }

    private static BlockState pickTalusBlock(
            RandomSource random, BlockState gravel, BlockState coarseDirt, BlockState quartzRubble
    ) {
        float r = random.nextFloat();
        if (r < 0.42F) {
            return gravel;
        }
        if (r < 0.72F) {
            return coarseDirt;
        }
        return quartzRubble;
    }
}
