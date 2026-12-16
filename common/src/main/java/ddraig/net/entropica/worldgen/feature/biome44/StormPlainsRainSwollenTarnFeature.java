package ddraig.net.entropica.worldgen.feature.biome44;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #44 Feature #4: Rain-Swollen Prairie Tarn ({@code storm_swept_plains_rain_tarn}).
 * Sculpts a 100% watertight rain-filled prairie hollow filled strictly with regular
 * {@link Blocks#WATER}, rimmed with {@link Blocks#GRAVEL}, {@link Blocks#CLAY},
 * {@code fulgurite_gravel_glass}, and {@code overgrown_stone}, and accented with
 * 2-4 {@code fulgurite_reed} stalks at the water's edge.
 */
public class StormPlainsRainSwollenTarnFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsRainSwollenTarnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int rx = 2 + random.nextInt(2); // 2..3
        int rz = 2 + random.nextInt(2); // 2..3
        int boundX = rx + 1;
        int boundZ = rz + 1;

        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - boundX - 1, oz - boundZ - 1)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + boundX + 1, oz + boundZ + 1)) {
            return false;
        }

        int anchorY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 5 || anchorY >= level.getMaxY() - 6) {
            return false;
        }

        int waterY = anchorY;
        for (int dx = -boundX; dx <= boundX; dx++) {
            for (int dz = -boundZ; dz <= boundZ; dz++) {
                int gy = Biome44FeatureHelper.findPrairieGroundYNear(
                        level, center, cursor, ox + dx, anchorY, oz + dz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                    return false;
                }
                waterY = Math.min(waterY, gy);
            }
        }
        if (waterY <= level.getMinY() + 5) {
            return false;
        }

        int gridW = boundX * 2 + 1;
        int gridD = boundZ * 2 + 1;
        boolean[][] waterMask = new boolean[gridW][gridD];
        boolean[][] collarMask = new boolean[gridW][gridD];

        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double norm = (dx * dx) / ((rx + 0.35D) * (rx + 0.35D))
                        + (dz * dz) / ((rz + 0.35D) * (rz + 0.35D));
                if (norm <= 0.92D) {
                    waterMask[dx + boundX][dz + boundZ] = true;
                }
            }
        }
        waterMask[boundX][boundZ] = true;

        // Build complete orthogonal + diagonal watertight collar around every water cell
        for (int dx = -boundX; dx <= boundX; dx++) {
            for (int dz = -boundZ; dz <= boundZ; dz++) {
                if (waterMask[dx + boundX][dz + boundZ]) {
                    continue;
                }
                boolean nearWater = false;
                for (int ndx = -1; ndx <= 1 && !nearWater; ndx++) {
                    for (int ndz = -1; ndz <= 1; ndz++) {
                        int ix = dx + ndx + boundX;
                        int iz = dz + ndz + boundZ;
                        if (ix >= 0 && ix < gridW && iz >= 0 && iz < gridD && waterMask[ix][iz]) {
                            nearWater = true;
                            break;
                        }
                    }
                }
                if (nearWater) {
                    collarMask[dx + boundX][dz + boundZ] = true;
                }
            }
        }

        BlockState clay = Blocks.CLAY.defaultBlockState();
        BlockState gravelGlass = Biome44FeatureHelper.fulguriteGravelGlass();
        BlockState overgrown = Biome44FeatureHelper.overgrownStone();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        boolean hasGravelRim = false;
        boolean hasClayRim = false;
        boolean hasGlassRim = false;
        boolean hasOvergrownRim = false;

        List<int[]> orthogonalShoreSpots = new ArrayList<>();

        // Pass 1: Sealed basin bed at waterY - 1 and watertight rim collar at waterY
        for (int dx = -boundX; dx <= boundX; dx++) {
            for (int dz = -boundZ; dz <= boundZ; dz++) {
                int wx = ox + dx;
                int wz = oz + dz;
                int gx = dx + boundX;
                int gz = dz + boundZ;

                if (waterMask[gx][gz]) {
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, andesite);
                    int bedRoll = random.nextInt(5);
                    if (bedRoll < 2) {
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, clay);
                    } else if (bedRoll < 4) {
                        Biome44FeatureHelper.placeSupportedGravel(level, center, cursor, wx, waterY - 1, wz);
                    } else {
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, gravelGlass);
                    }
                } else if (collarMask[gx][gz]) {
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, andesite);
                    if (!hasOvergrownRim) {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, andesite, overgrown, 4);
                        hasOvergrownRim = true;
                    } else if (!hasClayRim) {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, andesite, clay, 4);
                        hasClayRim = true;
                    } else if (!hasGlassRim) {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, andesite, gravelGlass, 4);
                        hasGlassRim = true;
                    } else if (!hasGravelRim) {
                        Biome44FeatureHelper.placeSupportedGravel(level, center, cursor, wx, waterY, wz);
                        hasGravelRim = true;
                    } else {
                        int pick = random.nextInt(7);
                        if (pick < 3) {
                            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, andesite, overgrown, 4);
                        } else if (pick < 5) {
                            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, andesite, clay, 4);
                        } else if (pick == 5) {
                            Biome44FeatureHelper.placeSupportedGravel(level, center, cursor, wx, waterY, wz);
                        } else {
                            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, andesite, gravelGlass, 4);
                        }
                    }

                    for (int clearDy = 1; clearDy <= 2; clearDy++) {
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + clearDy, wz, air);
                    }

                    boolean orthoWater = false;
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        int nx = gx + dir.getStepX();
                        int nz = gz + dir.getStepZ();
                        if (nx >= 0 && nx < gridW && nz >= 0 && nz < gridD && waterMask[nx][nz]) {
                            orthoWater = true;
                            break;
                        }
                    }
                    if (orthoWater) {
                        orthogonalShoreSpots.add(new int[]{wx, waterY + 1, wz});
                    }
                }
            }
        }

        // Pass 2: Fill watertight pool with regular Blocks.WATER and clear headroom
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                if (!waterMask[dx + boundX][dz + boundZ]) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;
                Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY, wz, water);
                for (int clearDy = 1; clearDy <= 3; clearDy++) {
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + clearDy, wz, air);
                }
            }
        }

        // Pass 3: Place 2-4 Fulgurite Reeds rooted on overgrown_stone at the water's edge
        int targetReeds = 2 + random.nextInt(3); // 2..4 stalks
        int placedReeds = 0;
        if (!orthogonalShoreSpots.isEmpty()) {
            int start = random.nextInt(orthogonalShoreSpots.size());
            int step = Math.max(1, orthogonalShoreSpots.size() / (targetReeds + 1));
            for (int i = 0; i < orthogonalShoreSpots.size() && placedReeds < targetReeds; i++) {
                int[] spot = orthogonalShoreSpots.get((start + i * step) % orthogonalShoreSpots.size());
                // Ensure overgrown_stone soil directly beneath the reed stalk while preserving rim variety elsewhere
                Biome44FeatureHelper.safeSetBlock(level, center, cursor, spot[0], spot[1] - 1, spot[2], overgrown);
                int reedH = 1 + random.nextInt(3); // 1..3 blocks tall
                if (Biome44FeatureHelper.tryPlaceFulguriteReed(
                        level, center, cursor, spot[0], spot[1], spot[2], reedH) > 0) {
                    placedReeds++;
                }
            }
        }

        return true;
    }
}
