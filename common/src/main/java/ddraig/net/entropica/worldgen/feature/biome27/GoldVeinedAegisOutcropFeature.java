package ddraig.net.entropica.worldgen.feature.biome27;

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
 * Biome #27 Natural Feature #1: Gold-Veined Aegis Outcrop ({@code luminous_crags_gold_veined_aegis_outcrop}).
 * Faceted cobalt-and-gold {@code gold_veined_aegis_crystal} veins and directional {@code gold_veined_aegis_cluster}
 * prisms jutting organically from cliff walls and sunlit mountain ledges, framed in {@code Aureate Calcite} and {@code Calcite}.
 */
public class GoldVeinedAegisOutcropFeature extends Feature<NoneFeatureConfiguration> {

    public GoldVeinedAegisOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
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

        // Try cliff-wall outcrop first if origin is along a steep crag face
        for (int dy = -6; dy <= 6; dy++) {
            int y = origin.getY() + dy;
            if (y <= level.getMinY() + 8 || y >= level.getMaxY() - 8) {
                continue;
            }
            cursor.set(ox, y, oz);
            if (!Biome27FeatureHelper.isNaturalCragGround(level.getBlockState(cursor))) {
                continue;
            }
            for (Direction outDir : Direction.Plane.HORIZONTAL) {
                int ax = ox + outDir.getStepX();
                int az = oz + outDir.getStepZ();
                if (!Biome27FeatureHelper.isWithinWriteWindow(centerChunk, ax, az)) {
                    continue;
                }
                cursor.set(ax, y, az);
                if (level.getBlockState(cursor).isAir() && level.getBlockState(cursor.below()).isAir()) {
                    return buildCliffOutcrop(level, centerChunk, cursor, random, ox, y, oz, outDir);
                }
            }
        }

        // Otherwise build an angled mountain ledge outcrop
        int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 8, 10);
        if (gy == Integer.MIN_VALUE || gy < 96) {
            return false;
        }
        return buildLedgeOutcrop(level, centerChunk, cursor, random, ox, gy, oz);
    }

    private boolean buildCliffOutcrop(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            RandomSource random, int wx, int wy, int wz, Direction outDir
    ) {
        Direction sideDir = outDir.getClockWise();
        BlockState crystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();

        // Collar of Aureate Calcite & Calcite embedded into the cliff wall
        for (int s = -1; s <= 1; s++) {
            for (int v = -1; v <= 1; v++) {
                int cx = wx + sideDir.getStepX() * s;
                int cy = wy + v;
                int cz = wz + sideDir.getStepZ() * s;
                if (s == 0 && v == 0) {
                    Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, cy, cz, crystal);
                } else if (random.nextFloat() < 0.78F) {
                    Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, cy, cz,
                            random.nextBoolean() ? aureate : calcite);
                }
            }
        }

        // Jutting crystal rib 2-3 blocks outward and slightly upward
        int reach = 2 + random.nextInt(2);
        for (int step = 1; step <= reach; step++) {
            int jx = wx + outDir.getStepX() * step;
            int jy = wy + (step - 1) / 2;
            int jz = wz + outDir.getStepZ() * step;
            Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, jx, jy, jz, crystal);

            if (step == 1) {
                Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, jx, jy - 1, jz, aureate);
            }
            for (Direction clusterDir : Direction.values()) {
                if (clusterDir == outDir.getOpposite()) {
                    continue;
                }
                if (step == reach && clusterDir == outDir) {
                    Biome27FeatureHelper.tryPlaceCluster(level, centerChunk, cursor,
                            jx + clusterDir.getStepX(), jy + clusterDir.getStepY(), jz + clusterDir.getStepZ(), clusterDir);
                } else if (random.nextFloat() < 0.42F) {
                    Biome27FeatureHelper.tryPlaceCluster(level, centerChunk, cursor,
                            jx + clusterDir.getStepX(), jy + clusterDir.getStepY(), jz + clusterDir.getStepZ(), clusterDir);
                }
            }
        }
        return true;
    }

    private boolean buildLedgeOutcrop(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            RandomSource random, int cx, int gy, int cz
    ) {
        BlockState crystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();

        Direction tilt = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int height = 3 + random.nextInt(3);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 1 && random.nextBoolean()) {
                    continue;
                }
                int bgy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, gy, cz + dz, 3, 4);
                if (bgy != Integer.MIN_VALUE) {
                    Biome27FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor,
                            cx + dx, bgy, cz + dz, calcite, random.nextBoolean() ? aureate : calcite, 3);
                }
            }
        }

        for (int h = 0; h < height; h++) {
            int shift = h / 2;
            int px = cx + tilt.getStepX() * shift;
            int py = gy + 1 + h;
            int pz = cz + tilt.getStepZ() * shift;
            Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, px, py, pz, crystal);

            if (h < height - 1) {
                Direction flank = tilt.getClockWise();
                if (random.nextFloat() < 0.65F) {
                    Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor,
                            px + flank.getStepX(), py - (h > 0 ? 1 : 0), pz + flank.getStepZ(), crystal);
                }
            }

            for (Direction dir : Direction.values()) {
                if (dir == Direction.DOWN) {
                    continue;
                }
                if ((h == height - 1 && dir == Direction.UP) || random.nextFloat() < 0.36F) {
                    Biome27FeatureHelper.tryPlaceCluster(level, centerChunk, cursor,
                            px + dir.getStepX(), py + dir.getStepY(), pz + dir.getStepZ(), dir);
                }
            }
        }
        return true;
    }
}
