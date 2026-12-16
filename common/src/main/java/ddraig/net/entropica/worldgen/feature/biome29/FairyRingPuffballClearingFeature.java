package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #29 Natural Feature #8: Fairy-Ring Puffball Clearing ({@code spore_wood_alpine_fairy_ring}).
 * {@code 7x7} circular forest ring of {@code Frozen Spore Moss} and {@code Yellow Spore Pod}s encircling
 * a weathered central glacial boulder erratic of {@code Mossy Cobblestone}, {@code Tuff}, and {@code Stone}
 * ({@code 0} bricks) seated on {@code Mycelial Taiga Loam} &amp; {@code Podzol}.
 */
public class FairyRingPuffballClearingFeature extends Feature<NoneFeatureConfiguration> {

    public FairyRingPuffballClearingFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int centerGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 5, 10);
        if (centerGy == Integer.MIN_VALUE || centerGy + 6 >= level.getMaxY() - 1) {
            return false;
        }

        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - 4, cz - 4)
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + 4, cz + 4)) {
            return false;
        }

        // Verify gentle slope across the 7x7 clearing (-3..3)
        int minGy = centerGy;
        int maxGy = centerGy;
        for (int dx = -3; dx <= 3; dx += 3) {
            for (int dz = -3; dz <= 3; dz += 3) {
                int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, centerGy, cz + dz, 2, 3);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minGy = Math.min(minGy, gy);
                maxGy = Math.max(maxGy, gy);
            }
        }
        if (maxGy - minGy > 3) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();
        BlockState needleCarpet = SporePodTaigaFloraMosaicFeature.silverNeedleCarpet();
        BlockState puffball = SporePodTaigaFloraMosaicFeature.sporeBurstPuffball();

        int ringFloraPlaced = 0;

        // 1. Lay the 7x7 circular Mycelial Taiga Loam / Podzol clearing and outer Frozen Spore Moss fairy ring
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 3.65D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, centerGy, z, 2, 3);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                boolean isOuterRing = dist >= 2.15D && dist <= 3.55D;
                if (isOuterRing) {
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, gy, z, stone, sporeMoss, 4);

                    float ringRoll = random.nextFloat();
                    if (ringRoll < 0.24F) {
                        if (SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFloraDirect(
                                level, centerChunk, cursor, random, x, gy + 1, z,
                                SporePodTaigaFloraMosaicFeature.yellowSporePod(random), false)) {
                            ringFloraPlaced++;
                        }
                    } else if (ringRoll < 0.34F) {
                        if (SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFloraDirect(
                                level, centerChunk, cursor, random, x, gy + 1, z, puffball, false)) {
                            ringFloraPlaced++;
                        }
                    } else if (ringRoll < 0.92F) {
                        SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                                level, centerChunk, cursor, x, gy + 1, z, mossCarpet);
                    }
                } else {
                    BlockState innerSoil = random.nextFloat() < 0.60F ? loam : podzol;
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, gy, z, stone, innerSoil, 4);
                    if (dist >= 1.35D && random.nextFloat() < 0.45F) {
                        SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                                level, centerChunk, cursor, x, gy + 1, z, needleCarpet);
                    }
                }
            }
        }

        // 2. Weathered central glacial boulder erratic of Mossy Cobblestone, Tuff, and Stone (0 bricks!)
        int boulderHeight = 2 + random.nextInt(2); // 2..3 blocks tall at center
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean isCenter = (dx == 0 && dz == 0);
                boolean isCorner = (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                if (isCorner && random.nextFloat() < 0.65F) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                int bgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, bx, centerGy, bz, 2, 2);
                if (bgy == Integer.MIN_VALUE) {
                    bgy = centerGy;
                }

                int colH = isCenter ? boulderHeight : (isCorner ? 1 : (1 + random.nextInt(2)));
                SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, bgy, bz, stone, pickErraticStone(random, mossyCobble, tuff, stone), 4);

                for (int h = 1; h <= colH; h++) {
                    BlockState boulderBlock = pickErraticStone(random, mossyCobble, tuff, stone);
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, bx, bgy + h, bz, boulderBlock);
                }

                // Mossy cushion cap on top of the weathered boulder erratic
                if (random.nextFloat() < 0.55F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, bx, bgy + colH + 1, bz, mossCarpet);
                }
            }
        }

        return ringFloraPlaced >= 1 || boulderHeight >= 2;
    }

    private BlockState pickErraticStone(
            RandomSource random, BlockState mossyCobble, BlockState tuff, BlockState stone
    ) {
        float roll = random.nextFloat();
        if (roll < 0.44F) {
            return mossyCobble;
        }
        return roll < 0.76F ? tuff : stone;
    }
}
