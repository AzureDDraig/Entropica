package ddraig.net.entropica.worldgen.feature.biome28;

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
 * Biome #28 Natural Feature #11: Frozen Storm-Water Ledge Tarn ({@code storm_swept_ridges_ledge_tarn}).
 * Watertight alpine basin rimmed with {@code Coarse Gravel}, {@code Andesite}, {@code Packed Ice},
 * and {@code 1-2} {@code Charged Fulgurite} boulders holding still {@code Water} and a partial
 * {@code Packed Ice} rim — engineered with two-pass basin sealing and explicit neighbor verification
 * so {@code 0} leaking waterfalls can ever form.
 */
public class FrozenStormWaterLedgeTarnFeature extends Feature<NoneFeatureConfiguration> {

    public FrozenStormWaterLedgeTarnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int rimY = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (rimY == Integer.MIN_VALUE || rimY < 100) {
            return false;
        }

        int rx = 3 + random.nextInt(2); // 3..4
        int rz = 3 + random.nextInt(2); // 3..4

        // Require the entire basin + outer rim collar to lie strictly within the 3x3 chunk write window
        if (!StormRidgeFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - (rx + 2), cz - (rz + 2))
                || !StormRidgeFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + (rx + 2), cz + (rz + 2))) {
            return false;
        }

        int minEdgeY = rimY;
        int maxEdgeY = rimY;
        for (int sx = -1; sx <= 1; sx++) {
            for (int sz = -1; sz <= 1; sz++) {
                if (sx == 0 && sz == 0) {
                    continue;
                }
                int ey = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + sx * rx, rimY, cz + sz * rz, 4, 5);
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

        BlockState coarseGravel = StormRidgeFloraMosaicFeature.coarseGravel();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState chargedFulgurite = StormRidgeFloraMosaicFeature.chargedFulgurite();
        BlockState shearedFulgurite = StormRidgeFloraMosaicFeature.windShearedFulgurite();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState cryoShrub = StormRidgeFloraMosaicFeature.cryoStaticShrub();

        int spanX = 2 * (rx + 1) + 1;
        int spanZ = 2 * (rz + 1) + 1;
        boolean[][] interiorMask = new boolean[spanX][spanZ];
        List<BlockPos> rimCandidates = new ArrayList<>();

        // Pass 1: Build 100% solid floor and sealed outer rim before placing any liquid water
        for (int dx = -(rx + 1); dx <= (rx + 1); dx++) {
            for (int dz = -(rz + 1); dz <= (rz + 1); dz++) {
                double outerNorm = (dx * dx) / (double) ((rx + 1) * (rx + 1))
                        + (dz * dz) / (double) ((rz + 1) * (rz + 1));
                if (outerNorm > 1.08D) {
                    continue;
                }

                double innerNorm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                boolean isInterior = Math.abs(dx) < rx && Math.abs(dz) < rz && innerNorm <= 0.66D;
                interiorMask[dx + rx + 1][dz + rz + 1] = isInterior;

                int x = cx + dx;
                int z = cz + dz;

                if (isInterior) {
                    BlockState floorCap = random.nextFloat() < 0.48F
                            ? coarseGravel
                            : (random.nextFloat() < 0.78F ? andesite : packedIce);
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY - 1, z, andesite, floorCap, 6);
                    // Temporarily seal interior at waterY with Packed Ice while rim finishes building
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, packedIce);
                    for (int clearY = 1; clearY <= 3; clearY++) {
                        cursor.set(x, waterY + clearY, z);
                        if (!level.getBlockState(cursor).isAir()
                                && (StormRidgeFloraMosaicFeature.isNaturalRidgeGround(level.getBlockState(cursor))
                                || StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor)))) {
                            StormRidgeFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, x, waterY + clearY, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                } else {
                    float roll = random.nextFloat();
                    BlockState rimBlock = roll < 0.42F ? coarseGravel : (roll < 0.76F ? andesite : packedIce);
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY, z, stone, rimBlock, 6);
                    for (int clearY = 1; clearY <= 2; clearY++) {
                        cursor.set(x, waterY + clearY, z);
                        if (StormRidgeFloraMosaicFeature.isNaturalRidgeGround(level.getBlockState(cursor))
                                || StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                            StormRidgeFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, x, waterY + clearY, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                    if (innerNorm > 0.70D && outerNorm <= 0.98D) {
                        rimCandidates.add(new BlockPos(x, waterY, z));
                    }
                }
            }
        }

        // Pass 2: Place Water + partial Packed Ice shelf ONLY after verifying floor & all 4 neighbors are solid
        int waterPlaced = 0;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                if (!interiorMask[dx + rx + 1][dz + rz + 1]) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                double innerNorm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);

                // Partial Packed Ice rim shelf around outer edge of the tarn water
                if (innerNorm > 0.40D && random.nextFloat() < 0.42F) {
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, packedIce);
                    continue;
                }

                if (isWaterCellCompletelySealed(level, cursor, x, waterY, z)) {
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, water);
                    waterPlaced++;
                } else {
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, waterY, z, packedIce);
                }
            }
        }

        // Pass 3: Place 1..2 Charged Fulgurite boulders grounded on the sealed tarn rim
        int targetBoulders = 1 + random.nextInt(2); // 1..2 boulders
        int bouldersPlaced = 0;
        if (!rimCandidates.isEmpty()) {
            for (int attempt = 0; attempt < 8 && bouldersPlaced < targetBoulders; attempt++) {
                BlockPos rimPos = rimCandidates.get(random.nextInt(rimCandidates.size()));
                int bx = rimPos.getX();
                int bz = rimPos.getZ();
                StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, waterY, bz, andesite, chargedFulgurite, 6);
                StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, bx, waterY + 1, bz,
                        random.nextFloat() < 0.75F ? chargedFulgurite : shearedFulgurite);
                bouldersPlaced++;
            }

            // Sparse Cryo-Static Shrub tufts on remaining gravel/soil rim spots
            for (BlockPos rimPos : rimCandidates) {
                if (random.nextFloat() < 0.16F) {
                    StormRidgeFloraMosaicFeature.tryPlaceSingleRidgeFlora(
                            level, centerChunk, cursor, random,
                            rimPos.getX(), waterY + 1, rimPos.getZ(), cryoShrub, true);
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
        return state.getFluidState().isEmpty() && StormRidgeFloraMosaicFeature.isNaturalRidgeGround(state);
    }
}
