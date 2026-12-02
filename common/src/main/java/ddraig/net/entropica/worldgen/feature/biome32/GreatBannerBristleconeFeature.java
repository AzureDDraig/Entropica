package ddraig.net.entropica.worldgen.feature.biome32;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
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
 * Biome #32 Natural Feature #1: Great Banner Bristlecone Crag-Pine
 * ({@code dust_scoured_alpine_great_banner_bristlecone}).
 *
 * <p>Ancient {@code 2x2} Great Banner {@code Bristlecone Crag-Pine} ({@code 13-17} blocks tall)
 * rooted on an {@link Blocks#ANDESITE} and {@code entropica:wind_scoured_loess} root mound,
 * with a sun-bleached {@code bristlecone_pine_log} / {@code bristlecone_pine_wood} trunk curving
 * slightly into the wind and horizontal downwind {@code bristlecone_pine_leaves} banner shelves
 * ({@code 100%} full cubes; {@code 0} stairs, {@code 0} slabs, {@code 0} fences, {@code 0} bricks).</p>
 */
public class GreatBannerBristleconeFeature extends Feature<NoneFeatureConfiguration> {

    public GreatBannerBristleconeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int tx = origin.getX();
        int tz = origin.getZ();

        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, tx - 9, tz - 9)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, tx + 10, tz + 10)) {
            return false;
        }

        int g00 = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx, origin.getY(), tz, 5, 8);
        int g10 = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx + 1, origin.getY(), tz, 5, 8);
        int g01 = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx, origin.getY(), tz + 1, 5, 8);
        int g11 = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx + 1, origin.getY(), tz + 1, 5, 8);
        if (g00 == Integer.MIN_VALUE || g10 == Integer.MIN_VALUE || g01 == Integer.MIN_VALUE || g11 == Integer.MIN_VALUE) {
            return false;
        }

        int minG = Math.min(Math.min(g00, g10), Math.min(g01, g11));
        int maxG = Math.max(Math.max(g00, g10), Math.max(g01, g11));
        if (maxG - minG > 3) {
            return false;
        }
        int groundY = minG;

        int height = 13 + random.nextInt(5); // 13..17 blocks tall
        if (groundY <= level.getMinY() + 6 || groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!DustScrubAegisFloraMosaicFeature.isCanopyOrCoverPassThrough(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        Direction[] cardinals = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction leeDir = cardinals[random.nextInt(cardinals.length)];
        int wx = leeDir.getStepX();
        int wz = leeDir.getStepZ();
        int px = (wx == 0) ? 1 : 0;
        int pz = (wz == 0) ? 1 : 0;

        BlockState deepStone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState logY = DustScrubAegisFloraMosaicFeature.bristleconePineLog(Direction.Axis.Y);
        BlockState woodY = DustScrubAegisFloraMosaicFeature.bristleconePineWood(Direction.Axis.Y);
        BlockState armLog = DustScrubAegisFloraMosaicFeature.bristleconePineLog(
                wx != 0 ? Direction.Axis.X : Direction.Axis.Z);
        BlockState armWood = DustScrubAegisFloraMosaicFeature.bristleconePineWood(
                wx != 0 ? Direction.Axis.X : Direction.Axis.Z);
        BlockState leaves = DustScrubAegisFloraMosaicFeature.bristleconePineLeaves();

        // 1. Build grounded Andesite + wind_scoured_loess root mound around the 2x2 base
        int moundRadius = 3;
        for (int dx = -moundRadius; dx <= moundRadius + 1; dx++) {
            for (int dz = -moundRadius; dz <= moundRadius + 1; dz++) {
                double dist = Math.hypot(dx - 0.5D, dz - 0.5D);
                if (dist > moundRadius + 0.45D) {
                    continue;
                }
                int x = tx + dx;
                int z = tz + dz;
                int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, groundY, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 4) {
                    continue;
                }
                cursor.set(x, gy, z);
                if (EntropicaFloraGroundHelper.isAnyIce(level.getBlockState(cursor))) {
                    continue;
                }

                boolean innerMound = dist <= 2.15D;
                BlockState cap = (random.nextFloat() < (innerMound ? 0.55F : 0.35F)) ? andesite : loess;
                int targetTop = innerMound ? Math.max(gy, groundY + 1) : gy;
                for (int y = gy; y <= targetTop; y++) {
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, y, z, deepStone, cap, 4);
                }
                DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, x, targetTop + 1, z);
            }
        }

        // 2. Gnarled windward & lateral full-cube bristlecone_pine_wood root spurs gripping the mound
        int[][] rootSpurs = {
                {-wx, 0},
                {-wx, 1},
                {px == 1 ? -1 : 0, pz == 1 ? -1 : 0},
                {px == 1 ? 2 : 1, pz == 1 ? 2 : 1}
        };
        for (int[] spur : rootSpurs) {
            int rx = tx + spur[0];
            int rz = tz + spur[1];
            DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, groundY + 1, rz, andesite, woodY, 4);
            if (spur[0] == -wx || spur[1] == -wz) {
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, rx, groundY + 2, rz, woodY);
            }
        }

        // 3. Ancient 2x2 trunk: braces/curves slightly into the wind (-1 windward bow) on lower-mid bole,
        //    then sweeps gracefully back (+1..+2 downwind) into the upper banner crown!
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= 1; dy++) {
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }

        int prevShift = 0;
        for (int dy = 1; dy <= height; dy++) {
            int shift = computeWindBowShift(dy, height);
            int curX = tx + wx * shift;
            int curZ = tz + wz * shift;
            boolean shiftedThisStep = (shift != prevShift);

            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    boolean windwardFace = (wx > 0 && dx == 0) || (wx < 0 && dx == 1)
                            || (wz > 0 && dz == 0) || (wz < 0 && dz == 1);
                    BlockState trunkState = (shiftedThisStep || (windwardFace && dy % 3 == 0)) ? woodY : logY;
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, curX + dx, groundY + dy, curZ + dz, trunkState);
                }
            }
            prevShift = shift;
        }

        // 4. Horizontal downwind bristlecone_pine_leaves banner shelves (3..4 tiers + windswept crest)
        int firstShelfY = Math.max(5, height / 3 + 1);
        for (int sy = firstShelfY; sy <= height; sy += 3) {
            int shift = computeWindBowShift(sy, height);
            int ax = tx + wx * shift + (wx > 0 ? 1 : 0);
            int az = tz + wz * shift + (wz > 0 ? 1 : 0);

            int bannerLen = (sy >= height - 1) ? 4 : (sy == firstShelfY ? 5 : 6);
            int armLen = Math.max(2, bannerLen - 2);

            for (int step = 1; step <= armLen; step++) {
                BlockState boughState = (step == armLen) ? armWood : armLog;
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, ax + wx * step, groundY + sy, az + wz * step, boughState);
            }

            // Stream flat sage-green needle banner strictly downwind
            for (int step = 0; step <= bannerLen; step++) {
                int halfW = (step == 0 || step == bannerLen) ? 1 : 2;
                for (int side = -halfW; side <= halfW; side++) {
                    int lx = ax + wx * step + px * side + (px != 0 && side > 0 ? 0 : 0);
                    int lz = az + wz * step + pz * side;
                    DustScrubAegisFloraMosaicFeature.safeSetLeaf(
                            level, centerChunk, cursor, lx, groundY + sy + 1, lz, leaves);
                    if (step >= 1 && (Math.abs(side) < halfW || step < bannerLen)) {
                        DustScrubAegisFloraMosaicFeature.safeSetLeaf(
                                level, centerChunk, cursor, lx, groundY + sy, lz, leaves);
                    }
                    if (step >= bannerLen - 1 && Math.abs(side) <= 1 && random.nextBoolean()) {
                        DustScrubAegisFloraMosaicFeature.safeSetLeaf(
                                level, centerChunk, cursor, lx, groundY + sy - 1, lz, leaves);
                    }
                }
            }
        }

        // Crown crest streaming downwind above the top of the 2x2 trunk
        int topShift = computeWindBowShift(height, height);
        int topX = tx + wx * topShift + (wx > 0 ? 1 : 0);
        int topZ = tz + wz * topShift + (wz > 0 ? 1 : 0);
        for (int step = -1; step <= 4; step++) {
            int halfW = (step <= 0 || step == 4) ? 1 : 2;
            for (int side = -halfW; side <= halfW; side++) {
                if (step == -1 && Math.abs(side) > 0) {
                    continue;
                }
                DustScrubAegisFloraMosaicFeature.safeSetLeaf(
                        level, centerChunk, cursor,
                        topX + wx * step + px * side, groundY + height + 1, topZ + wz * step + pz * side, leaves);
            }
        }

        // Light scatter of hardy quartz_saxifrage on the Andesite + loess root mound
        for (int i = 0; i < 4; i++) {
            int fx = tx + random.nextInt(7) - 3;
            int fz = tz + random.nextInt(7) - 3;
            int fgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, fx, groundY + 1, fz, 2, 3);
            if (fgy != Integer.MIN_VALUE) {
                DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, fx, fgy + 1, fz);
            }
        }

        return true;
    }

    /**
     * Curves slightly into the wind (-1 windward bow across lower-mid trunk) before sweeping
     * back downwind (+1..+2) into the upper crown, changing by at most 1 block per Y step.
     */
    private static int computeWindBowShift(int dy, int height) {
        double t = (dy - 1) / (double) Math.max(1, height - 1);
        if (t < 0.18D) {
            return 0;
        }
        if (t < 0.48D) {
            return -1;
        }
        if (t < 0.68D) {
            return 0;
        }
        if (t < 0.86D) {
            return 1;
        }
        return 2;
    }
}
