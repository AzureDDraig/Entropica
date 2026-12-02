package ddraig.net.entropica.worldgen.feature.biome31;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biome #31 Natural Feature #3: Steaming Vitae Meltwater Tarn
 * ({@code amber_pine_vale_steaming_vitae_tarn}).
 *
 * <p>Carves a natural {@code 5-8} radius unfrozen warm mineral pond (two-pass 100% watertight
 * basin so water never spills off slopes) lined with {@code entropica:resinous_pine_duff},
 * {@link Blocks#GRAVEL}, {@link Blocks#PODZOL}, and glowing {@code entropica:vitae_spring_stone}
 * on the pool bed, topped with {@code entropica:auroral_lily_pad} on the water and
 * {@code entropica:amber_sundew} + {@code entropica:amber_nectar_blossom} along the warm shore
 * ({@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class SteamingVitaeMeltwaterTarnFeature extends Feature<NoneFeatureConfiguration> {

    public SteamingVitaeMeltwaterTarnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int centerGy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 10);
        if (centerGy == Integer.MIN_VALUE || centerGy <= level.getMinY() + 8) {
            return false;
        }

        int outerRx = 5 + random.nextInt(4); // 5..8 radius warm mineral tarn
        int outerRz = Mth.clamp(outerRx + random.nextInt(3) - 1, 5, 8);

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, cx - (outerRx + 2), cz - (outerRz + 2))
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, cx + (outerRx + 2), cz + (outerRz + 2))) {
            return false;
        }

        // Verify surrounding valley pocket has gentle relief and no sheer cliff drop right outside the rim
        int minEdgeY = centerGy;
        int maxEdgeY = centerGy;
        for (int sx = -1; sx <= 1; sx++) {
            for (int sz = -1; sz <= 1; sz++) {
                if (sx == 0 && sz == 0) {
                    continue;
                }
                int ex = cx + sx * outerRx;
                int ez = cz + sz * outerRz;
                int ey = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, ex, centerGy, ez, 4, 5);
                if (ey == Integer.MIN_VALUE) {
                    return false;
                }
                minEdgeY = Math.min(minEdgeY, ey);
                maxEdgeY = Math.max(maxEdgeY, ey);

                int beyondX = cx + sx * (outerRx + 1);
                int beyondZ = cz + sz * (outerRz + 1);
                int by = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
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
        boolean[][] isDeepVentCell = new boolean[gridW][gridD];

        for (int dx = -outerRx; dx <= outerRx; dx++) {
            for (int dz = -outerRz; dz <= outerRz; dz++) {
                double norm = (dx * dx) / (double) (outerRx * outerRx)
                        + (dz * dz) / (double) (outerRz * outerRz);
                if (norm <= 1.0D) {
                    inFootprint[dx + outerRx][dz + outerRz] = true;
                }
            }
        }

        for (int dx = -(outerRx - 1); dx <= (outerRx - 1); dx++) {
            for (int dz = -(outerRz - 1); dz <= (outerRz - 1); dz++) {
                int ix = dx + outerRx;
                int iz = dz + outerRz;
                if (!inFootprint[ix][iz]) {
                    continue;
                }
                double norm = (dx * dx) / (double) (outerRx * outerRx)
                        + (dz * dz) / (double) (outerRz * outerRz);
                if (norm <= 0.56D
                        && inFootprint[ix - 1][iz]
                        && inFootprint[ix + 1][iz]
                        && inFootprint[ix][iz - 1]
                        && inFootprint[ix][iz + 1]) {
                    isWaterCell[ix][iz] = true;
                    if (norm <= 0.22D) {
                        isDeepVentCell[ix][iz] = true;
                    }
                }
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState springStone = TaigaMarginPineBerryMosaicFeature.vitaeSpringStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState lilyPad = TaigaMarginPineBerryMosaicFeature.auroralLilyPad();
        BlockState sundew = TaigaMarginPineBerryMosaicFeature.amberSundew();
        BlockState blossom = TaigaMarginPineBerryMosaicFeature.amberNectarBlossom();
        BlockState air = Blocks.AIR.defaultBlockState();

        List<BlockPos> shorelineCells = new ArrayList<>();
        List<BlockPos> openWaterSurface = new ArrayList<>();

        // Pass 1: Build 100% sealed Vitae Spring-Stone / Gravel basin bed and warm Duff/Podzol/Gravel shore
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
                    BlockState bedMat = random.nextFloat() < 0.72F ? springStone : gravel;
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY - 2, wz, stone, springStone, 6);
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY - 1, wz, bedMat);
                    // Temporary solid seal plug during Pass 1
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, springStone);

                    for (int clearH = 1; clearH <= 4; clearH++) {
                        cursor.set(wx, waterY + clearH, wz);
                        BlockState above = level.getBlockState(cursor);
                        if (!above.isAir()
                                && (TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(above)
                                || TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(above))) {
                            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, waterY + clearH, wz, air);
                        }
                    }
                } else {
                    BlockState rimMat = pickWarmShoreline(random, duff, podzol, gravel, springStone);
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY, wz, stone, rimMat, 7);
                    for (int clearH = 1; clearH <= 3; clearH++) {
                        cursor.set(wx, waterY + clearH, wz);
                        BlockState above = level.getBlockState(cursor);
                        if (!above.isAir()
                                && (TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(above)
                                || TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(above))) {
                            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, waterY + clearH, wz, air);
                        }
                    }
                    shorelineCells.add(new BlockPos(wx, waterY, wz));
                }
            }
        }

        // Pass 2: Fill watertight interior with warm unfrozen water (2 blocks deep over central Vitae vents)
        int waterPlaced = 0;
        for (int dx = -(outerRx - 1); dx <= (outerRx - 1); dx++) {
            for (int dz = -(outerRz - 1); dz <= (outerRz - 1); dz++) {
                int ix = dx + outerRx;
                int iz = dz + outerRz;
                if (!isWaterCell[ix][iz]) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                if (isWaterCellCompletelySealed(level, cursor, wx, waterY, wz)) {
                    if (isDeepVentCell[ix][iz]
                            && isWaterCell[ix - 1][iz]
                            && isWaterCell[ix + 1][iz]
                            && isWaterCell[ix][iz - 1]
                            && isWaterCell[ix][iz + 1]
                            && isWaterCellCompletelySealed(level, cursor, wx, waterY - 1, wz)) {
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, waterY - 2, wz, springStone);
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, waterY - 1, wz, water);
                    }
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, water);
                    openWaterSurface.add(new BlockPos(wx, waterY + 1, wz));
                    waterPlaced++;
                } else {
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, springStone);
                }
            }
        }

        if (waterPlaced < 6) {
            return false;
        }

        // Pass 3: Float 2..5 glowing Auroral Lily-Pads atop the steaming tarn surface
        if (!openWaterSurface.isEmpty()) {
            Collections.shuffle(openWaterSurface, new java.util.Random(random.nextLong()));
            int targetLilies = 2 + random.nextInt(4); // 2..5 Auroral Lily-Pads
            int liliesPlaced = 0;
            for (BlockPos padPos : openWaterSurface) {
                if (liliesPlaced >= targetLilies) {
                    break;
                }
                if (level.getBlockState(padPos).isAir()
                        && level.getBlockState(padPos.below()).is(Blocks.WATER)
                        && TaigaMarginPineBerryMosaicFeature.safeCanSurvive(lilyPad, level, padPos)) {
                    level.setBlock(padPos, lilyPad, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    liliesPlaced++;
                }
            }
        }

        // Pass 4: Bloom Amber Sundew & Amber Nectar Blossom along the warm snow-free shore
        if (!shorelineCells.isEmpty()) {
            Collections.shuffle(shorelineCells, new java.util.Random(random.nextLong()));
            int targetFlora = 5 + random.nextInt(5); // 5..9 warm shoreline blooms
            int floraPlaced = 0;
            for (BlockPos shore : shorelineCells) {
                if (floraPlaced >= targetFlora) {
                    break;
                }
                BlockState bloom = (floraPlaced % 2 == 0) ? sundew : blossom;
                if (TaigaMarginPineBerryMosaicFeature.tryPlaceValeFlora(
                        level, centerChunk, cursor, random,
                        shore.getX(), shore.getY() + 1, shore.getZ(), bloom, true)) {
                    floraPlaced++;
                }
            }
        }

        return true;
    }

    private static boolean isWaterCellCompletelySealed(
            WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int waterY, int z
    ) {
        cursor.set(x, waterY - 1, z);
        if (!isWatertightSealBlock(level.getBlockState(cursor), true)) {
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

    private static boolean isWatertightSealBlock(BlockState state, boolean allowContainedWater) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (allowContainedWater && state.is(Blocks.WATER)) {
            return true;
        }
        return state.getFluidState().isEmpty() && TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(state);
    }

    private static BlockState pickWarmShoreline(
            RandomSource random, BlockState duff, BlockState podzol, BlockState gravel, BlockState springStone
    ) {
        float roll = random.nextFloat();
        if (roll < 0.36F) {
            return duff;
        }
        if (roll < 0.64F) {
            return podzol;
        }
        if (roll < 0.86F) {
            return gravel;
        }
        return springStone;
    }
}
