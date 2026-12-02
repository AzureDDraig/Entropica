package ddraig.net.entropica.worldgen.feature.biome31;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #31 Natural Feature #2: Ponderosa Amber-Pine Stand
 * ({@code amber_pine_vale_ponderosa_stand}).
 *
 * <p>Places {@code 2-3} tall {@code 1x1} Ponderosa {@code amber_pine_log} + {@code amber_pine_leaves}
 * spire pines and {@code 1} {@code silver_pine_log} + {@code silver_pine_leaves} conifer over
 * {@code entropica:resinous_pine_duff}, {@link Blocks#PODZOL}, {@code entropica:silver_needle_carpet},
 * and light outer {@link Blocks#SNOW} layers ({@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class PonderosaAmberPineStandFeature extends Feature<NoneFeatureConfiguration> {

    public PonderosaAmberPineStandFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 6, 9);
        if (baseGy == Integer.MIN_VALUE || baseGy + 22 >= level.getMaxY() - 1) {
            return false;
        }

        int standRadius = 6 + random.nextInt(2); // 6..7 stand floor radius
        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox - standRadius - 4, oz - standRadius - 4)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox + standRadius + 4, oz + standRadius + 4)) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState needleCarpet = TaigaMarginPineBerryMosaicFeature.silverNeedleCarpet();
        BlockState amberLogY = TaigaMarginPineBerryMosaicFeature.amberPineLog(Direction.Axis.Y);
        BlockState amberLeaves = TaigaMarginPineBerryMosaicFeature.amberPineLeavesDecayable(1);
        BlockState silverLogY = TaigaMarginPineBerryMosaicFeature.silverPineLog(Direction.Axis.Y);
        BlockState silverLeaves = TaigaMarginPineBerryMosaicFeature.silverPineLeavesDecayable(1);

        // 1. Lay natural stand floor of Resinous Pine Duff & Podzol
        List<BlockPos> innerFloor = new ArrayList<>();
        List<BlockPos> outerMargin = new ArrayList<>();
        for (int dx = -standRadius; dx <= standRadius; dx++) {
            for (int dz = -standRadius; dz <= standRadius; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > standRadius + 0.25D) {
                    continue;
                }
                int x = ox + dx;
                int z = oz + dz;
                int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                    continue;
                }
                cursor.set(x, gy, z);
                if (EntropicaFloraGroundHelper.isAnyIce(level.getBlockState(cursor))) {
                    continue;
                }

                boolean isOuter = dist >= standRadius - 1.35D;
                BlockState floorState = (!isOuter && random.nextFloat() < 0.58F) ? duff : podzol;
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, stone, floorState, 4);

                if (isOuter) {
                    outerMargin.add(new BlockPos(x, gy + 1, z));
                } else {
                    TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, x, gy + 1, z);
                    innerFloor.add(new BlockPos(x, gy + 1, z));
                }
            }
        }

        // 2. Select well-spaced trunk anchors for 2..3 Ponderosa Amber Pines + 1 Silver Pine
        int targetAmberPines = 2 + random.nextInt(2); // 2..3 Ponderosa spire pines
        List<BlockPos> trunkSpots = new ArrayList<>();
        int[][] offsets = {
                {-3, -3}, {4, -2}, {-3, 3}, {3, 3},
                {0, -4}, {-4, 0}, {4, 1}, {0, 4}, {0, 0}
        };

        List<int[]> shuffledOffsets = new ArrayList<>(List.of(offsets));
        java.util.Collections.shuffle(shuffledOffsets, new java.util.Random(random.nextLong()));

        for (int[] off : shuffledOffsets) {
            if (trunkSpots.size() >= targetAmberPines + 1) {
                break;
            }
            int tx = ox + off[0];
            int tz = oz + off[1];
            int tgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, tx, baseGy, tz, 3, 4);
            if (tgy == Integer.MIN_VALUE || Math.abs(tgy - baseGy) > 3) {
                continue;
            }
            boolean spaced = true;
            for (BlockPos existing : trunkSpots) {
                int dx = tx - existing.getX();
                int dz = tz - existing.getZ();
                if (dx * dx + dz * dz < 14) {
                    spaced = false;
                    break;
                }
            }
            if (spaced && hasClearTrunkColumn(level, cursor, tx, tgy, tz, 17)) {
                trunkSpots.add(new BlockPos(tx, tgy, tz));
            }
        }

        if (trunkSpots.size() < 3) {
            return false;
        }

        List<BlockPos> placedLogs = new ArrayList<>();
        List<BlockPos> placedLeaves = new ArrayList<>();
        int amberPlaced = 0;

        // Place 2..3 Ponderosa Amber-Pine spires + 1 Silver-Pine conifer on the final anchor
        for (int i = 0; i < trunkSpots.size(); i++) {
            BlockPos anchor = trunkSpots.get(i);
            boolean isSilverPine = (i == trunkSpots.size() - 1);
            if (isSilverPine) {
                int sHeight = 12 + random.nextInt(4); // 12..15 block Silver-Pine conifer
                placeSpireConifer(
                        level, centerChunk, cursor, anchor.getX(), anchor.getY(), anchor.getZ(),
                        sHeight, 0.36D, 2.15D, silverLogY, silverLeaves, placedLogs, placedLeaves);
            } else {
                int aHeight = 15 + random.nextInt(5); // 15..19 block Ponderosa Amber-Pine spire
                placeSpireConifer(
                        level, centerChunk, cursor, anchor.getX(), anchor.getY(), anchor.getZ(),
                        aHeight, 0.38D, 2.55D, amberLogY, amberLeaves, placedLogs, placedLeaves);
                amberPlaced++;
            }
        }

        if (amberPlaced < 2) {
            return false;
        }

        TaigaMarginPineBerryMosaicFeature.refreshDecayableLeafDistances(level, centerChunk, placedLogs, placedLeaves);

        // 3. Carpet sheltered under-crown floor with Silver Needle Carpet
        for (BlockPos spot : innerFloor) {
            if (random.nextFloat() < 0.34F) {
                TaigaMarginPineBerryMosaicFeature.tryPlaceNeedleCarpet(
                        level, centerChunk, cursor, spot.getX(), spot.getY(), spot.getZ(), needleCarpet);
            }
        }

        // 4. Light outer Blocks.SNOW dusting along the cool perimeter of the stand
        for (BlockPos rim : outerMargin) {
            if (random.nextFloat() < 0.48F) {
                TaigaMarginPineBerryMosaicFeature.tryDustSnowLayer(
                        level, centerChunk, cursor, rim.getX(), rim.getY(), rim.getZ());
            }
        }

        return true;
    }

    private static boolean hasClearTrunkColumn(
            WorldGenLevel level, BlockPos.MutableBlockPos cursor, int tx, int gy, int tz, int height
    ) {
        if (gy + height + 3 >= level.getMaxY() - 1) {
            return false;
        }
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, gy + dy, tz);
            if (!TaigaMarginPineBerryMosaicFeature.isCanopyOrCoverPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }
        return true;
    }

    private static void placeSpireConifer(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int tx, int groundY, int tz, int height, double crownStartFrac, double baseRad,
            BlockState logY, BlockState leaves,
            List<BlockPos> placedLogs, List<BlockPos> placedLeaves
    ) {
        TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, tx, groundY, tz, Blocks.STONE.defaultBlockState(), logY, 3);
        placedLogs.add(new BlockPos(tx, groundY, tz));

        for (int dy = 1; dy <= height - 1; dy++) {
            TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, tx, groundY + dy, tz, logY);
            placedLogs.add(new BlockPos(tx, groundY + dy, tz));
        }

        int crownStart = Math.max(6, (int) Math.round(height * crownStartFrac));
        for (int dy = crownStart; dy <= height; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, height - crownStart);
            double whorlMod = ((dy - crownStart) % 3 == 2) ? 0.62D : (((dy - crownStart) % 3 == 1) ? 0.85D : 1.0D);
            double maxRad = (baseRad * (1.0D - Math.pow(prog, 0.88D)) + 0.55D) * whorlMod;
            int bound = (int) Math.ceil(maxRad);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= height - 1) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= maxRad) {
                        int lx = tx + dx;
                        int ly = groundY + dy;
                        int lz = tz + dz;
                        if (TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, lx, lz)) {
                            cursor.set(lx, ly, lz);
                            BlockState cur = level.getBlockState(cursor);
                            if (cur.getFluidState().isEmpty()
                                    && TaigaMarginPineBerryMosaicFeature.isCanopyOrCoverPassThrough(cur)
                                    && !TaigaMarginPineBerryMosaicFeature.isLogBlock(cur)) {
                                level.setBlock(cursor, leaves, 2);
                                placedLeaves.add(new BlockPos(lx, ly, lz));
                            }
                        }
                    }
                }
            }
        }

        for (int sy = height; sy <= height + 2; sy++) {
            cursor.set(tx, groundY + sy, tz);
            BlockState cur = level.getBlockState(cursor);
            if (cur.getFluidState().isEmpty()
                    && TaigaMarginPineBerryMosaicFeature.isCanopyOrCoverPassThrough(cur)
                    && !TaigaMarginPineBerryMosaicFeature.isLogBlock(cur)) {
                level.setBlock(cursor, leaves, 2);
                placedLeaves.add(new BlockPos(tx, groundY + sy, tz));
            }
        }
    }
}
