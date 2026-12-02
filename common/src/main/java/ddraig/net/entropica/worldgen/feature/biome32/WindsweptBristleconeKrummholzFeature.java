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
 * Biome #32 Natural Feature #2: Windswept Bristlecone Krummholz
 * ({@code dust_scoured_alpine_bristlecone_krummholz}).
 *
 * <p>Cluster of {@code 2-3} stunted leaning {@code 1x1} {@code Bristlecone Crag-Pines}
 * ({@code 7-11} blocks tall) sheltering a leeward pocket of {@code entropica:grey_sand},
 * {@code entropica:wind_scoured_loess}, {@code entropica:wind_blown_dust_scrub}, and
 * {@code entropica:quartz_saxifrage} ({@code 100%} full cubes).</p>
 */
public class WindsweptBristleconeKrummholzFeature extends Feature<NoneFeatureConfiguration> {

    public WindsweptBristleconeKrummholzFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox - 8, oz - 8)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox + 8, oz + 8)) {
            return false;
        }

        int baseGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 15 >= level.getMaxY() - 1) {
            return false;
        }

        Direction[] dirs = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction leeDir = dirs[random.nextInt(dirs.length)];
        int wx = leeDir.getStepX();
        int wz = leeDir.getStepZ();
        int px = (wx == 0) ? 1 : 0;
        int pz = (wz == 0) ? 1 : 0;

        BlockState deepStone = Blocks.ANDESITE.defaultBlockState();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState greySand = DustScrubAegisFloraMosaicFeature.greySand();
        BlockState logY = DustScrubAegisFloraMosaicFeature.bristleconePineLog(Direction.Axis.Y);
        BlockState woodY = DustScrubAegisFloraMosaicFeature.bristleconePineWood(Direction.Axis.Y);
        BlockState armLog = DustScrubAegisFloraMosaicFeature.bristleconePineLog(
                wx != 0 ? Direction.Axis.X : Direction.Axis.Z);
        BlockState leaves = DustScrubAegisFloraMosaicFeature.bristleconePineLeaves();

        // 1. Lay sheltered leeward pocket of wind_scoured_loess and grey_sand first so trunks root cleanly into it
        for (int step = -1; step <= 5; step++) {
            int maxSide = (step <= 0 || step == 5) ? 2 : 3;
            for (int side = -maxSide; side <= maxSide; side++) {
                if (Math.abs(side) == maxSide && random.nextFloat() < 0.35F) {
                    continue;
                }
                int x = ox + wx * step + px * side;
                int z = oz + wz * step + pz * side;
                int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 3) {
                    continue;
                }
                BlockState pocketCap = (step >= 1 && (Math.abs(side) <= 1 || random.nextFloat() < 0.52F))
                        ? greySand
                        : loess;
                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, deepStone, pocketCap, 4);
                DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, x, gy + 1, z);
            }
        }

        // 2. Place 2..3 stunted leaning 1x1 Bristlecone Crag-Pines (7..11 blocks tall)
        int targetTrees = 2 + random.nextInt(2); // 2 or 3 trees
        int[][] treeOffsets = {
                {0, 0},
                {px * 2 - wx, pz * 2 - wz},
                {-px * 2, -pz * 2}
        };

        int placedTrees = 0;
        for (int ti = 0; ti < targetTrees; ti++) {
            int tx = ox + treeOffsets[ti][0];
            int tz = oz + treeOffsets[ti][1];
            int tgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx, baseGy, tz, 3, 4);
            if (tgy == Integer.MIN_VALUE || Math.abs(tgy - baseGy) > 3) {
                continue;
            }
            int height = 7 + random.nextInt(5); // 7..11 blocks tall
            if (placeStuntedLeaningBristlecone(
                    level, centerChunk, cursor, tx, tgy, tz, height,
                    wx, wz, px, pz, logY, woodY, armLog, leaves)) {
                placedTrees++;
            }
        }

        if (placedTrees == 0) {
            return false;
        }

        // 3. Populate sheltered leeward pocket with wind_blown_dust_scrub and quartz_saxifrage
        int floraCount = 0;
        for (int step = 1; step <= 5; step++) {
            for (int side = -2; side <= 2; side++) {
                if (random.nextFloat() > 0.42F) {
                    continue;
                }
                int fx = ox + wx * step + px * side;
                int fz = oz + wz * step + pz * side;
                int fgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, fx, baseGy, fz, 2, 3);
                if (fgy == Integer.MIN_VALUE) {
                    continue;
                }
                boolean placed = random.nextFloat() < 0.55F
                        ? DustScrubAegisFloraMosaicFeature.tryPlaceDustScrub(level, centerChunk, cursor, fx, fgy + 1, fz, true)
                        : DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, fx, fgy + 1, fz);
                if (placed) {
                    floraCount++;
                }
            }
        }

        if (floraCount < 2) {
            int fx = ox + wx * 2;
            int fz = oz + wz * 2;
            int fgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, fx, baseGy, fz, 2, 3);
            if (fgy != Integer.MIN_VALUE) {
                DustScrubAegisFloraMosaicFeature.tryPlaceDustScrub(level, centerChunk, cursor, fx, fgy + 1, fz, true);
            }
            int sx = ox + wx * 3 + px;
            int sz = oz + wz * 3 + pz;
            int sgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, sx, baseGy, sz, 2, 3);
            if (sgy != Integer.MIN_VALUE) {
                DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, sx, sgy + 1, sz);
            }
        }

        return true;
    }

    private static boolean placeStuntedLeaningBristlecone(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int tx, int groundY, int tz, int height,
            int wx, int wz, int px, int pz,
            BlockState logY, BlockState woodY, BlockState armLog, BlockState leaves
    ) {
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!DustScrubAegisFloraMosaicFeature.isCanopyOrCoverPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Grounded basal anchor & windward root brace
        for (int dy = -2; dy <= 1; dy++) {
            DustScrubAegisFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, tx, groundY + dy, tz, logY);
        }
        DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, tx - wx, groundY, tz - wz, Blocks.ANDESITE.defaultBlockState(), woodY, 3);

        int maxLean = (height >= 9) ? 3 : 2;
        int prevShift = 0;
        int curX = tx;
        int curZ = tz;
        for (int dy = 1; dy <= height; dy++) {
            double frac = (dy - 1) / (double) Math.max(1, height - 1);
            int shift = (int) Math.round(Math.pow(frac, 1.15D) * maxLean);
            if (shift > prevShift + 1) {
                shift = prevShift + 1;
            }
            curX = tx + wx * shift;
            curZ = tz + wz * shift;
            if (shift != prevShift) {
                // Bridge horizontal step with woodY below so 1x1 leaning trunk shares full faces!
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, curX, groundY + dy - 1, curZ, woodY);
            }
            BlockState trunkState = (shift != prevShift) ? woodY : logY;
            DustScrubAegisFloraMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, curX, groundY + dy, curZ, trunkState);
            prevShift = shift;
        }

        // Stunted downwind banner shelves
        int firstShelfY = Math.max(3, height / 2 - 1);
        for (int sy = firstShelfY; sy <= height; sy += 3) {
            double frac = (sy - 1) / (double) Math.max(1, height - 1);
            int shift = Math.min(maxLean, (int) Math.round(Math.pow(frac, 1.15D) * maxLean));
            int ax = tx + wx * shift;
            int az = tz + wz * shift;

            int bannerLen = (sy >= height - 1) ? 3 : 4;
            int armLen = Math.max(1, bannerLen - 2);
            for (int step = 1; step <= armLen; step++) {
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, ax + wx * step, groundY + sy, az + wz * step, armLog);
            }
            for (int step = 0; step <= bannerLen; step++) {
                int halfW = (step == bannerLen) ? 0 : 1;
                for (int side = -halfW; side <= halfW; side++) {
                    int lx = ax + wx * step + px * side;
                    int lz = az + wz * step + pz * side;
                    DustScrubAegisFloraMosaicFeature.safeSetLeaf(
                            level, centerChunk, cursor, lx, groundY + sy + 1, lz, leaves);
                    if (step >= 1) {
                        DustScrubAegisFloraMosaicFeature.safeSetLeaf(
                                level, centerChunk, cursor, lx, groundY + sy, lz, leaves);
                    }
                }
            }
        }

        // Windswept needle crest over top
        for (int step = 0; step <= 2; step++) {
            int halfW = (step == 2) ? 0 : 1;
            for (int side = -halfW; side <= halfW; side++) {
                DustScrubAegisFloraMosaicFeature.safeSetLeaf(
                        level, centerChunk, cursor,
                        curX + wx * step + px * side, groundY + height + 1, curZ + wz * step + pz * side, leaves);
            }
        }

        return true;
    }
}
