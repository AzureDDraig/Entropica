package ddraig.net.entropica.worldgen.feature.biome29;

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
import java.util.Collections;
import java.util.List;

/**
 * Biome #29 Natural Feature #6: Spore-Glazed Meltwater Tarn ({@code spore_wood_alpine_meltwater_tarn}).
 * Recessed {@code 5x5} to {@code 7x7} mountain tarn basin filled with {@code Water} and patches of
 * {@code Spore-Glazed Ice} &amp; {@code Packed Ice} ({@code 0} floating water — strict two-pass watertight
 * rim containment), edged in {@code Mycelial Taiga Loam}, {@code Gravel}, and {@code Spore-Bearing Pitcher}s.
 */
public class SporeGlazedMeltwaterTarnFeature extends Feature<NoneFeatureConfiguration> {

    public SporeGlazedMeltwaterTarnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int rimY = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 10);
        if (rimY == Integer.MIN_VALUE || rimY <= level.getMinY() + 8) {
            return false;
        }

        int rx = 2 + random.nextInt(2); // 2..3 -> 5x5 to 7x7 tarn footprint
        int rz = 2 + random.nextInt(2);

        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - (rx + 2), cz - (rz + 2))
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + (rx + 2), cz + (rz + 2))) {
            return false;
        }

        int minEdgeY = rimY;
        int maxEdgeY = rimY;
        for (int sx = -1; sx <= 1; sx++) {
            for (int sz = -1; sz <= 1; sz++) {
                if (sx == 0 && sz == 0) {
                    continue;
                }
                int ey = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + sx * (rx + 1), rimY, cz + sz * (rz + 1), 4, 5);
                if (ey == Integer.MIN_VALUE) {
                    return false;
                }
                minEdgeY = Math.min(minEdgeY, ey);
                maxEdgeY = Math.max(maxEdgeY, ey);
            }
        }
        if (maxEdgeY - minEdgeY > 4) {
            return false;
        }

        int waterY = minEdgeY;
        if (waterY <= level.getMinY() + 6) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState sporeGlazedIce = SporePodTaigaFloraMosaicFeature.sporeGlazedIce();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState pitcher = SporePodTaigaFloraMosaicFeature.sporeBearingPitcherUp();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();

        int spanX = 2 * (rx + 1) + 1;
        int spanZ = 2 * (rz + 1) + 1;
        boolean[][] interiorMask = new boolean[spanX][spanZ];
        List<BlockPos> shorelineBanks = new ArrayList<>();

        // Pass 1: Construct 100% watertight solid floor and sealed outer bank collar before placing liquid water
        for (int dx = -(rx + 1); dx <= (rx + 1); dx++) {
            for (int dz = -(rz + 1); dz <= (rz + 1); dz++) {
                double outerNorm = (dx * dx) / (double) ((rx + 1) * (rx + 1))
                        + (dz * dz) / (double) ((rz + 1) * (rz + 1));
                if (outerNorm > 1.12D) {
                    continue;
                }

                double innerNorm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                boolean isInterior = Math.abs(dx) <= rx - 1 && Math.abs(dz) <= rz - 1 || innerNorm <= 0.65D;
                if (Math.abs(dx) >= rx + 1 || Math.abs(dz) >= rz + 1) {
                    isInterior = false;
                }
                interiorMask[dx + rx + 1][dz + rz + 1] = isInterior;

                int x = cx + dx;
                int z = cz + dz;

                if (isInterior) {
                    BlockState bedBlock = random.nextFloat() < 0.45F
                            ? gravel
                            : (random.nextFloat() < 0.78F ? andesite : packedIce);
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY - 1, z, stone, bedBlock, 6);
                    // Temporary solid ice plug while outer rim finishes sealing
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, packedIce);
                    for (int clearY = 1; clearY <= 3; clearY++) {
                        cursor.set(x, waterY + clearY, z);
                        BlockState above = level.getBlockState(cursor);
                        if (!above.isAir()
                                && (SporePodTaigaFloraMosaicFeature.isNaturalAlpineGround(above)
                                || SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(above))) {
                            SporePodTaigaFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, x, waterY + clearY, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                } else {
                    float roll = random.nextFloat();
                    BlockState bankBlock = roll < 0.48F ? loam : (roll < 0.82F ? gravel : sporeMoss);
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY, z, stone, bankBlock, 6);
                    for (int clearY = 1; clearY <= 2; clearY++) {
                        cursor.set(x, waterY + clearY, z);
                        BlockState above = level.getBlockState(cursor);
                        if (SporePodTaigaFloraMosaicFeature.isNaturalAlpineGround(above)
                                || SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(above)) {
                            SporePodTaigaFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, x, waterY + clearY, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                    if (!EntropicaFloraGroundHelper.isIceOrSnowLayer(bankBlock)) {
                        shorelineBanks.add(new BlockPos(x, waterY, z));
                    }
                }
            }
        }

        // Pass 2: Fill interior with Water + Spore-Glazed Ice & Packed Ice shelves ONLY where 100% sealed
        int waterPlaced = 0;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                if (!interiorMask[dx + rx + 1][dz + rz + 1]) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                double innerNorm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);

                // Partial frost-crust patches of Spore-Glazed Ice & Packed Ice near the tarn rim
                if (innerNorm > 0.34D && random.nextFloat() < 0.42F) {
                    BlockState icePatch = random.nextFloat() < 0.68F ? sporeGlazedIce : packedIce;
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, icePatch);
                    continue;
                }

                if (isWaterCellCompletelySealed(level, cursor, x, waterY, z)) {
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, water);
                    waterPlaced++;
                } else {
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, sporeGlazedIce);
                }
            }
        }

        // Pass 3: Edge the Mycelial Taiga Loam & Gravel shoreline with Spore-Bearing Pitchers & Yellow Spore Pods
        if (!shorelineBanks.isEmpty()) {
            Collections.shuffle(shorelineBanks, new java.util.Random(random.nextLong()));
            int pitcherTarget = 2 + random.nextInt(3); // 2..4 Spore-Bearing Pitchers
            int pitchersPlaced = 0;
            for (BlockPos bank : shorelineBanks) {
                int bx = bank.getX();
                int by = bank.getY() + 1;
                int bz = bank.getZ();
                if (pitchersPlaced < pitcherTarget && random.nextFloat() < 0.55F) {
                    if (SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                            level, centerChunk, cursor, random, bx, by, bz, pitcher, false)) {
                        pitchersPlaced++;
                    }
                } else if (random.nextFloat() < 0.24F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                            level, centerChunk, cursor, random, bx, by, bz,
                            SporePodTaigaFloraMosaicFeature.yellowSporePod(random), false);
                } else if (random.nextFloat() < 0.28F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, bx, by, bz, mossCarpet);
                }
            }
        }

        return waterPlaced >= 1;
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
        return state.getFluidState().isEmpty() && SporePodTaigaFloraMosaicFeature.isNaturalAlpineGround(state);
    }
}
