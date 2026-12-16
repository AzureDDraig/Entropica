package ddraig.net.entropica.worldgen.feature.biome39;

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
 * Biome #39 Feature #7: Steppe Watering Hole ({@code static_steppe_watering_hole}).
 * Sculpts a watertight recessed 1-block-deep prairie spring pool (3x3 to 4x4 water) enclosed by a
 * solid {@code steppe_turf_stone}, {@code Blocks.CLAY}, and {@code Blocks.CALCITE} collar at
 * {@code waterY} so water never leaks, accented with 1-2 {@code fulgurite_reed}s and 1-2
 * {@code galvanic_feather_grass} (1-tall {@code single} or 2-tall {@code lower}+{@code upper}).
 */
public class SteppeWateringHoleFeature extends Feature<NoneFeatureConfiguration> {

    public SteppeWateringHoleFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int anchorY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 5 || anchorY >= level.getMaxY() - 5) {
            return false;
        }

        int poolSpan = 3 + random.nextInt(2); // 3 -> 3x3, 4 -> 4x4
        int minPool = -1;
        int maxPool = (poolSpan == 3) ? 1 : 2;
        int minCollar = minPool - 1;
        int maxCollar = maxPool + 1;

        int waterY = anchorY;
        for (int dx = minCollar; dx <= maxCollar; dx++) {
            for (int dz = minCollar; dz <= maxCollar; dz++) {
                int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, anchorY, oz + dz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                    return false;
                }
                waterY = Math.min(waterY, gy);
            }
        }
        if (waterY <= level.getMinY() + 5) {
            return false;
        }

        BlockState turfStone = Biome39FeatureHelper.steppeTurfStone();
        BlockState clay = Blocks.CLAY.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        boolean[][] isWaterCell = new boolean[maxCollar - minCollar + 1][maxCollar - minCollar + 1];
        for (int dx = minPool; dx <= maxPool; dx++) {
            for (int dz = minPool; dz <= maxPool; dz++) {
                // Softly round at most 2 opposite corners on 4x4 pools while keeping 3x3 crisp
                boolean roundedCorner = (poolSpan == 4)
                        && ((dx == minPool && dz == minPool) || (dx == maxPool && dz == maxPool))
                        && random.nextBoolean();
                if (!roundedCorner) {
                    isWaterCell[dx - minCollar][dz - minCollar] = true;
                }
            }
        }

        List<int[]> orthogonalShoreSpots = new ArrayList<>();
        List<int[]> featherGrassSpots = new ArrayList<>();
        boolean placedClayCollar = false;
        boolean placedCalciteCollar = false;

        // Pass 1: Build solid watertight collar at waterY and sealed basin floor at waterY - 1
        for (int dx = minCollar; dx <= maxCollar; dx++) {
            for (int dz = minCollar; dz <= maxCollar; dz++) {
                int wx = ox + dx;
                int wz = oz + dz;
                boolean waterHere = isWaterCell[dx - minCollar][dz - minCollar];

                if (waterHere) {
                    BlockState bedMat = switch (random.nextInt(4)) {
                        case 0, 1 -> clay;
                        case 2 -> calcite;
                        default -> turfStone;
                    };
                    Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, bedMat);
                    Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, stoneFill);
                } else {
                    BlockState collarTop;
                    if (!placedClayCollar) {
                        collarTop = clay;
                        placedClayCollar = true;
                    } else if (!placedCalciteCollar) {
                        collarTop = calcite;
                        placedCalciteCollar = true;
                    } else {
                        int roll = random.nextInt(6);
                        collarTop = (roll < 3) ? turfStone : (roll < 5 ? clay : calcite);
                    }

                    Biome39FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, stoneFill, collarTop, 4);
                    Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, turfStone);

                    for (int clearDy = 1; clearDy <= 2; clearDy++) {
                        cursor.set(wx, waterY + clearDy, wz);
                        if (!level.getBlockState(cursor).isAir()) {
                            Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + clearDy, wz, air);
                        }
                    }

                    if (collarTop != calcite) {
                        featherGrassSpots.add(new int[]{wx, waterY + 1, wz});
                    }
                }
            }
        }

        // Pass 2: Fill 1-block-deep water and clear headroom above pool
        for (int dx = minPool; dx <= maxPool; dx++) {
            for (int dz = minPool; dz <= maxPool; dz++) {
                if (!isWaterCell[dx - minCollar][dz - minCollar]) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;
                Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY, wz, water);
                for (int clearDy = 1; clearDy <= 3; clearDy++) {
                    cursor.set(wx, waterY + clearDy, wz);
                    if (!level.getBlockState(cursor).isAir()) {
                        Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + clearDy, wz, air);
                    }
                }
            }
        }

        // Collect collar cells orthogonally adjacent to water for fulgurite_reed
        for (int dx = minCollar; dx <= maxCollar; dx++) {
            for (int dz = minCollar; dz <= maxCollar; dz++) {
                if (isWaterCell[dx - minCollar][dz - minCollar]) {
                    continue;
                }
                boolean bordersWater = false;
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    int nx = dx + dir.getStepX();
                    int nz = dz + dir.getStepZ();
                    if (nx >= minCollar && nx <= maxCollar && nz >= minCollar && nz <= maxCollar
                            && isWaterCell[nx - minCollar][nz - minCollar]) {
                        bordersWater = true;
                        break;
                    }
                }
                if (bordersWater) {
                    orthogonalShoreSpots.add(new int[]{ox + dx, waterY + 1, oz + dz});
                }
            }
        }

        // Accent shoreline with 1-2 fulgurite_reed stalks
        int targetReeds = 1 + random.nextInt(2);
        int placedReeds = 0;
        if (!orthogonalShoreSpots.isEmpty()) {
            int start = random.nextInt(orthogonalShoreSpots.size());
            int step = Math.max(1, orthogonalShoreSpots.size() / (targetReeds + 1));
            for (int i = 0; i < orthogonalShoreSpots.size() && placedReeds < targetReeds; i++) {
                int[] spot = orthogonalShoreSpots.get((start + i * step) % orthogonalShoreSpots.size());
                int reedH = 1 + random.nextInt(2);
                if (Biome39FeatureHelper.tryPlaceFulguriteReedDirect(
                        level, center, cursor, spot[0], spot[1], spot[2], reedH) > 0) {
                    placedReeds++;
                }
            }
        }

        // Accent shoreline with 1-2 galvanic_feather_grass (1-tall single or 2-tall lower+upper)
        int targetFeather = 1 + random.nextInt(2);
        int placedFeather = 0;
        if (!featherGrassSpots.isEmpty()) {
            int start = random.nextInt(featherGrassSpots.size());
            int step = Math.max(1, featherGrassSpots.size() / (targetFeather + 2));
            for (int i = 0; i < featherGrassSpots.size() && placedFeather < targetFeather; i++) {
                int[] spot = featherGrassSpots.get((start + i * step) % featherGrassSpots.size());
                boolean twoTall = (placedFeather == 0) || random.nextBoolean();
                if (Biome39FeatureHelper.tryPlaceGalvanicFeatherGrassDirect(
                        level, center, cursor, spot[0], spot[1], spot[2], twoTall) > 0) {
                    placedFeather++;
                }
            }
        }

        return true;
    }
}
