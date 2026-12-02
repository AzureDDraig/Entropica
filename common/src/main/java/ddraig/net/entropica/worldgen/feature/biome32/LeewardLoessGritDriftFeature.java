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
 * Biome #32 Natural Feature #4: Leeward Loess &amp; Grit Drift
 * ({@code dust_scoured_alpine_leeward_grit_drift}).
 *
 * <p>Full-cube {@link Blocks#ANDESITE} &amp; {@link Blocks#TUFF} windbreak boulder ({@code 3-4}
 * blocks tall) with a stepped downwind tail of {@code entropica:wind_scoured_loess},
 * {@code entropica:grey_sand}, and {@code entropica:abrasive_grit_drift} pockets
 * ({@code 100%} full cubes; {@code 0} slabs, {@code 0} stairs, {@code 0} snow layers).</p>
 */
public class LeewardLoessGritDriftFeature extends Feature<NoneFeatureConfiguration> {

    public LeewardLoessGritDriftFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox - 7, oz - 7)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox + 8, oz + 8)) {
            return false;
        }

        int baseGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 8 >= level.getMaxY() - 1) {
            return false;
        }

        Direction[] dirs = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction leeDir = dirs[random.nextInt(dirs.length)];
        int wx = leeDir.getStepX();
        int wz = leeDir.getStepZ();
        int px = (wx == 0) ? 1 : 0;
        int pz = (wz == 0) ? 1 : 0;

        BlockState deepStone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState greySand = DustScrubAegisFloraMosaicFeature.greySand();
        BlockState gritDrift = DustScrubAegisFloraMosaicFeature.abrasiveGritDrift();

        // 1. Build 3..4 block tall full-cube Andesite & Tuff windbreak boulder slightly windward of origin
        int bx = ox - wx;
        int bz = oz - wz;
        int boulderHeight = 3 + random.nextInt(2); // 3..4 blocks tall
        int boulderPlaced = 0;

        for (int s = -1; s <= 1; s++) {
            for (int w = -1; w <= 1; w++) {
                boolean isCorner = (Math.abs(s) == 1 && Math.abs(w) == 1);
                if (isCorner && s == -1 && random.nextBoolean()) {
                    continue;
                }
                int x = bx + wx * s + px * w;
                int z = bz + wz * s + pz * w;
                int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 3) {
                    continue;
                }

                int colH;
                if (s == 0 && w == 0) {
                    colH = boulderHeight;
                } else if (Math.abs(s) + Math.abs(w) == 1) {
                    colH = boulderHeight - (w != 0 && random.nextBoolean() ? 1 : 0);
                } else {
                    colH = Math.max(1, boulderHeight - 2);
                }

                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, deepStone, andesite, 5);
                for (int dy = 1; dy <= colH; dy++) {
                    BlockState rock = (dy == 1 || random.nextFloat() < 0.45F) ? tuff : andesite;
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, x, gy + dy, z, rock);
                    boulderPlaced++;
                }
            }
        }

        if (boulderPlaced < 6) {
            return false;
        }

        // 2. Build stepped downwind drift tail (6..8 blocks streaming toward leeDir) of loess, grey_sand, & abrasive_grit_drift
        int tailLength = 6 + random.nextInt(3); // 6..8 blocks downwind from boulder lee face
        int driftCells = 0;

        for (int step = 1; step <= tailLength; step++) {
            int maxSide = (step <= 2) ? 2 : (step <= tailLength - 2 ? 1 : 0);
            for (int side = -maxSide; side <= maxSide; side++) {
                if (Math.abs(side) == 2 && step == 2 && random.nextBoolean()) {
                    continue;
                }
                int x = bx + wx * (step + 1) + px * side;
                int z = bz + wz * (step + 1) + pz * side;
                int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 3) {
                    continue;
                }

                // Stepped full-cube drift height: 2 blocks right behind boulder, stepping down to 1 block, then flush pocket
                int driftRaise;
                if (step <= 2 && Math.abs(side) <= 1) {
                    driftRaise = (side == 0 && step == 1) ? 2 : 1;
                } else if (step <= 4 && side == 0) {
                    driftRaise = 1;
                } else {
                    driftRaise = 0;
                }

                // Solid stone/loess sub-foundation so gravity-affected grey_sand / abrasive_grit_drift never falls into air!
                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, deepStone, loess, 4);

                for (int dy = 0; dy <= driftRaise; dy++) {
                    BlockState layerState;
                    if (dy < driftRaise) {
                        layerState = loess;
                    } else {
                        layerState = pickDriftSurfaceBlock(step, side, random, loess, greySand, gritDrift);
                    }
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, x, gy + dy, z, layerState);
                }
                DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, x, gy + driftRaise + 1, z);
                driftCells++;
            }
        }

        // Guarantee at least one explicit pocket each of grey_sand and abrasive_grit_drift along the lee spine
        int midX = bx + wx * 3;
        int midZ = bz + wz * 3;
        int midGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, midX, baseGy + 1, midZ, 2, 3);
        if (midGy != Integer.MIN_VALUE) {
            DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, midX, midGy, midZ, loess, gritDrift, 3);
        }
        int tipX = bx + wx * 5;
        int tipZ = bz + wz * 5;
        int tipGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, tipX, baseGy + 1, tipZ, 2, 3);
        if (tipGy != Integer.MIN_VALUE) {
            DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, tipX, tipGy, tipZ, loess, greySand, 3);
            DustScrubAegisFloraMosaicFeature.tryPlaceDustScrub(
                    level, centerChunk, cursor, tipX, tipGy + 1, tipZ, true);
        }

        return driftCells >= 5;
    }

    private static BlockState pickDriftSurfaceBlock(
            int step, int side, RandomSource random,
            BlockState loess, BlockState greySand, BlockState gritDrift
    ) {
        float r = random.nextFloat();
        // Coarser abrasive grit settles closer to the eddy behind the boulder; finer grey sand & loess stream further downwind
        if (step <= 3) {
            if (r < 0.38F) {
                return gritDrift;
            }
            if (r < 0.72F) {
                return loess;
            }
            return greySand;
        }
        if (Math.abs(side) >= 1 && r < 0.30F) {
            return gritDrift;
        }
        return r < 0.54F ? loess : greySand;
    }
}
