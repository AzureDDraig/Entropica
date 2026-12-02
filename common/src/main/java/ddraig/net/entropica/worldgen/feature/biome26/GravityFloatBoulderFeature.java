package ddraig.net.entropica.worldgen.feature.biome26;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #26 Feature 3: {@code void_cracked_alpine_levitating_erratic}
 * Gravity-inverted {@code void_stone} + {@code aegis_plated_stone} + {@code void_crystal_cluster}
 * erratic boulder hovering {@code 4–6} blocks above a torn {@code fissured_void_rock} & {@code void_sand_turf} crater.
 */
public class GravityFloatBoulderFeature extends Feature<NoneFeatureConfiguration> {

    public GravityFloatBoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 56 || rawOrigin.getY() >= level.getMaxY() - 18) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 5);
        if (gy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, gy, cz, 9)) {
            return false;
        }

        for (Direction d : Direction.Plane.HORIZONTAL) {
            int eGy = Biome26FeatureHelper.findGroundYNear(
                    level, centerChunk, cursor, cx + d.getStepX() * 3, gy, cz + d.getStepZ() * 3, 3, 4);
            if (eGy == Integer.MIN_VALUE || Math.abs(eGy - gy) > 3) {
                return false;
            }
        }

        BlockState voidStone = Biome26FeatureHelper.voidStone();
        BlockState aegisStone = Biome26FeatureHelper.aegisPlatedStone();
        BlockState fissured = Biome26FeatureHelper.fissuredVoidRock();
        BlockState turf = Biome26FeatureHelper.voidSandTurf();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Torn lift crater below (radius 3.5)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 3.8D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                if (dist <= 2.2D) {
                    Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, gy, z, air);
                    Biome26FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, gy - 1, z, voidStone,
                            dist <= 1.2D ? fissured : voidStone, 3);
                } else {
                    BlockState rim = ((dx * 5 + dz * 3) & 1) == 0 ? turf : fissured;
                    Biome26FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, gy, z, voidStone, rim, 3);
                }
            }
        }
        Biome26FeatureHelper.tryPlaceCrystalCluster(level, centerChunk, cursor, cx, gy, cz, Direction.UP, false);

        // 2. Hovering angular boulder 4..6 blocks above ground
        int hoverGap = 4 + random.nextInt(3); // 4..6 blocks clear air gap
        int boulderBottomY = gy + 1 + hoverGap;
        double rx = 2.1D + random.nextDouble() * 0.7D;
        double ry = 1.8D + random.nextDouble() * 0.6D;
        double rz = 2.1D + random.nextDouble() * 0.7D;
        int midY = boulderBottomY + Mth.ceil(ry);

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    double norm = (dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) + (dz * dz) / (rz * rz);
                    double facetJitter = ((Math.floorMod(dx * 17 + dy * 29 + dz * 13, 7)) - 3) * 0.05D;
                    if (norm + facetJitter <= 1.0D) {
                        BlockState body = (dy >= 1 && ((dx + dz) & 1) == 0) ? aegisStone
                                : ((dy == -2 && dx == 0 && dz == 0) ? fissured : voidStone);
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, midY + dy, cz + dz, body);
                    }
                }
            }
        }

        // 3. Downward-pointing Void Crystal clusters beneath the hovering boulder belly
        for (int[] off : new int[][]{{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            int bx = cx + off[0];
            int bz = cz + off[1];
            for (int y = midY - 3; y <= midY; y++) {
                cursor.set(bx, y, bz);
                if (!level.getBlockState(cursor).isAir()) {
                    Biome26FeatureHelper.tryPlaceCrystalCluster(
                            level, centerChunk, cursor, bx, y - 1, bz, Direction.DOWN, false);
                    break;
                }
            }
        }

        // Crown crystal on top of the boulder
        for (int y = midY + 3; y >= midY; y--) {
            cursor.set(cx, y, cz);
            if (!level.getBlockState(cursor).isAir()) {
                Biome26FeatureHelper.tryPlaceCrystalCluster(
                        level, centerChunk, cursor, cx, y + 1, cz, Direction.UP, false);
                break;
            }
        }

        return true;
    }
}
