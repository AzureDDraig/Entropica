package ddraig.net.entropica.worldgen.feature.biome30;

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
import java.util.Collections;
import java.util.List;

/**
 * Biome #30 Natural Feature #5: Mirror-Glaze Alpine Tarn ({@code mirage_peaks_mirror_glaze_tarn}).
 * Cold mountain meltwater tarn ({@code 4-6} radius strictly two-pass watertight basin with a solid
 * stone &amp; calcite rim around every water cell so water never spills off cliffs) filled with
 * {@code Water} (plus {@code 1-2} floating {@code mirage_ice} edge crystals at {@code Y >= 150}),
 * ringed in {@code Calcite}, {@code Podzol}, {@code Mossy Cobblestone}, and {@code 2-4}
 * {@code shimmering_mirage_blossom} blooms.
 */
public class MirrorGlazeAlpineTarnFeature extends Feature<NoneFeatureConfiguration> {

    public MirrorGlazeAlpineTarnFeature(Codec<NoneFeatureConfiguration> codec) {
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
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 10);
        if (centerGy == Integer.MIN_VALUE || centerGy <= level.getMinY() + 8) {
            return false;
        }

        int outerRx = 4 + random.nextInt(3); // 4..6 total tarn basin radius
        int outerRz = Math.max(4, Math.min(6, outerRx + random.nextInt(3) - 1));

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx - (outerRx + 2), cz - (outerRz + 2))
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx + (outerRx + 2), cz + (outerRz + 2))) {
            return false;
        }

        // Verify surrounding basin terrain has gentle slope & zero sheer cliff drops just outside the rim
        int minEdgeY = centerGy;
        int maxEdgeY = centerGy;
        for (int sx = -1; sx <= 1; sx++) {
            for (int sz = -1; sz <= 1; sz++) {
                if (sx == 0 && sz == 0) {
                    continue;
                }
                int ex = cx + sx * outerRx;
                int ez = cz + sz * outerRz;
                int ey = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, ex, centerGy, ez, 4, 5);
                if (ey == Integer.MIN_VALUE) {
                    return false;
                }
                minEdgeY = Math.min(minEdgeY, ey);
                maxEdgeY = Math.max(maxEdgeY, ey);

                int beyondX = cx + sx * (outerRx + 1);
                int beyondZ = cz + sz * (outerRz + 1);
                int by = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, beyondX, ey, beyondZ, 3, 4);
                if (by == Integer.MIN_VALUE || by < ey - 2) {
                    return false;
                }
            }
        }
        if (maxEdgeY - minEdgeY > 4) {
            return false;
        }

        int waterY = minEdgeY;
        if (waterY <= level.getMinY() + 6) {
            return false;
        }

        int gridW = 2 * outerRx + 1;
        int gridD = 2 * outerRz + 1;
        boolean[][] inFootprint = new boolean[gridW][gridD];
        boolean[][] isWaterCell = new boolean[gridW][gridD];

        for (int dx = -outerRx; dx <= outerRx; dx++) {
            for (int dz = -outerRz; dz <= outerRz; dz++) {
                double norm = (dx * dx) / (double) (outerRx * outerRx)
                        + (dz * dz) / (double) (outerRz * outerRz);
                if (norm <= 1.0D) {
                    inFootprint[dx + outerRx][dz + outerRz] = true;
                }
            }
        }

        // Interior water cells are strictly inset inside the footprint so EVERY water cell has a
        // guaranteed solid rim or water neighbor on all 4 cardinal sides!
        for (int dx = -(outerRx - 1); dx <= (outerRx - 1); dx++) {
            for (int dz = -(outerRz - 1); dz <= (outerRz - 1); dz++) {
                int ix = dx + outerRx;
                int iz = dz + outerRz;
                if (!inFootprint[ix][iz]) {
                    continue;
                }
                double norm = (dx * dx) / (double) (outerRx * outerRx)
                        + (dz * dz) / (double) (outerRz * outerRz);
                if (norm <= 0.54D
                        && inFootprint[ix - 1][iz]
                        && inFootprint[ix + 1][iz]
                        && inFootprint[ix][iz - 1]
                        && inFootprint[ix][iz + 1]) {
                    isWaterCell[ix][iz] = true;
                }
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState vitreous = MirageBlossomTaigaCushionFeature.vitreousStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState mirageIce = MirageBlossomTaigaCushionFeature.mirageIce();
        BlockState mirageBlossom = MirageBlossomTaigaCushionFeature.shimmeringMirageBlossom();
        BlockState wintergreen = MirageBlossomTaigaCushionFeature.silverWintergreen(true);
        BlockState fern = Blocks.FERN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        List<BlockPos> shorelineCells = new ArrayList<>();
        List<BlockPos> waterEdgeCells = new ArrayList<>();

        // Pass 1: Build 100% sealed rock/calcite basin bed and solid shoreline rim collar before adding water
        for (int dx = -outerRx; dx <= outerRx; dx++) {
            for (int dz = -outerRz; dz <= outerRz; dz++) {
                int ix = dx + outerRx;
                int iz = dz + outerRz;
                if (!inFootprint[ix][iz]) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;

                if (isWaterCell[ix][iz]) {
                    BlockState bedRock = pickBasinBed(random, calcite, vitreous, diorite, stone);
                    MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY - 1, wz, stone, bedRock, 7);
                    // Temporary solid calcite seal plug during Pass 1
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, calcite);
                    for (int clearH = 1; clearH <= 3; clearH++) {
                        cursor.set(wx, waterY + clearH, wz);
                        BlockState above = level.getBlockState(cursor);
                        if (!above.isAir()
                                && (MirageBlossomTaigaCushionFeature.isNaturalMiragePeakGround(above)
                                || MirageBlossomTaigaCushionFeature.isReplaceableAirOrCover(above))) {
                            MirageBlossomTaigaCushionFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, waterY + clearH, wz, air);
                        }
                    }

                    if (!isWaterCell[ix - 1][iz]
                            || !isWaterCell[ix + 1][iz]
                            || !isWaterCell[ix][iz - 1]
                            || !isWaterCell[ix][iz + 1]) {
                        waterEdgeCells.add(new BlockPos(wx, waterY, wz));
                    }
                } else {
                    BlockState rimMat = pickShorelineRim(random, calcite, podzol, mossyCobble);
                    MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY, wz, stone, rimMat, 7);
                    for (int clearH = 1; clearH <= 2; clearH++) {
                        cursor.set(wx, waterY + clearH, wz);
                        BlockState above = level.getBlockState(cursor);
                        if (!above.isAir()
                                && (MirageBlossomTaigaCushionFeature.isNaturalMiragePeakGround(above)
                                || MirageBlossomTaigaCushionFeature.isReplaceableAirOrCover(above))) {
                            MirageBlossomTaigaCushionFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, waterY + clearH, wz, air);
                        }
                    }
                    shorelineCells.add(new BlockPos(wx, waterY, wz));
                }
            }
        }

        // Pass 2: Fill watertight interior with clear meltwater (and 1..2 floating mirage_ice crystals at Y >= 150)
        int waterPlaced = 0;
        for (int dx = -(outerRx - 1); dx <= (outerRx - 1); dx++) {
            for (int dz = -(outerRz - 1); dz <= (outerRz - 1); dz++) {
                if (!isWaterCell[dx + outerRx][dz + outerRz]) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                if (isWaterCellCompletelySealed(level, cursor, wx, waterY, wz)) {
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, water);
                    waterPlaced++;
                } else {
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, calcite);
                }
            }
        }

        if (waterY >= 150 && !waterEdgeCells.isEmpty()) {
            Collections.shuffle(waterEdgeCells, new java.util.Random(random.nextLong()));
            int iceCount = 1 + random.nextInt(2); // 1..2 floating mirage_ice edge crystals at Y >= 150
            int placedIce = 0;
            for (BlockPos edgePos : waterEdgeCells) {
                if (placedIce >= iceCount) {
                    break;
                }
                cursor.set(edgePos);
                if (level.getBlockState(cursor).is(Blocks.WATER)) {
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor,
                            edgePos.getX(), edgePos.getY(), edgePos.getZ(), mirageIce);
                    placedIce++;
                }
            }
        }

        // Pass 3: Ring shoreline with 2..4 Shimmering Mirage Blossoms + sparse Silver Wintergreen & Fern
        if (!shorelineCells.isEmpty()) {
            Collections.shuffle(shorelineCells, new java.util.Random(random.nextLong()));
            int targetBlossoms = 2 + random.nextInt(3); // 2..4 shimmering_mirage_blossom blooms
            int blossomsPlaced = 0;
            for (BlockPos bank : shorelineCells) {
                int bx = bank.getX();
                int by = bank.getY() + 1;
                int bz = bank.getZ();
                if (blossomsPlaced < targetBlossoms) {
                    if (MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, random, bx, by, bz, mirageBlossom, true)) {
                        blossomsPlaced++;
                        continue;
                    }
                }
                float roll = random.nextFloat();
                if (roll < 0.16F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, random, bx, by, bz, wintergreen, false);
                } else if (roll < 0.28F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, random, bx, by, bz, fern, false);
                } else if (waterY + 1 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y && roll < 0.45F) {
                    MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                            level, centerChunk, cursor, bx, by, bz);
                }
            }
        }

        return waterPlaced >= 4;
    }

    private boolean isWaterCellCompletelySealed(
            WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int waterY, int z
    ) {
        cursor.set(x, waterY - 1, z);
        if (!isWatertightSealBlock(level.getBlockState(cursor), false)) {
            return false;
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            cursor.set(x + dir.getStepX(), waterY, z + dir.getStepZ());
            if (!isWatertightSealBlock(level.getBlockState(cursor), true)) {
                return false;
            }
        }
        return true;
    }

    private boolean isWatertightSealBlock(BlockState state, boolean allowContainedWater) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (allowContainedWater && state.is(Blocks.WATER)) {
            return true;
        }
        String p = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (allowContainedWater && "mirage_ice".equals(p)) {
            return true;
        }
        return state.getFluidState().isEmpty() && MirageBlossomTaigaCushionFeature.isNaturalMiragePeakGround(state);
    }

    private BlockState pickBasinBed(
            RandomSource random, BlockState calcite, BlockState vitreous, BlockState diorite, BlockState stone
    ) {
        float roll = random.nextFloat();
        if (roll < 0.36F) {
            return calcite;
        }
        if (roll < 0.64F) {
            return vitreous;
        }
        return roll < 0.84F ? diorite : stone;
    }

    private BlockState pickShorelineRim(
            RandomSource random, BlockState calcite, BlockState podzol, BlockState mossyCobble
    ) {
        float roll = random.nextFloat();
        if (roll < 0.40F) {
            return calcite;
        }
        if (roll < 0.78F) {
            return podzol;
        }
        return mossyCobble;
    }
}
