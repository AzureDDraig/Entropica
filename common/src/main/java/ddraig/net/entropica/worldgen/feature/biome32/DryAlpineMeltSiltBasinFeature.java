package ddraig.net.entropica.worldgen.feature.biome32;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #32 Natural Feature #9: Dry Alpine Melt-Silt Basin
 * ({@code dust_scoured_alpine_melt_silt_basin}).
 *
 * <p>Shallow stone-rimmed mountain depression ({@code 5x5} to {@code 7x7}) holding clear
 * {@link Blocks#WATER} ({@code 1-2} blocks deep, hermetically sealed on all sides and underneath
 * so water never spills!) rimmed strictly by full cubes of {@code entropica:wind_scoured_loess},
 * {@link Blocks#GRAVEL}, and {@code entropica:quartz_rubble}
 * (strictly {@code 0} sedge, {@code 0} slabs, {@code 0} stairs).</p>
 */
public class DryAlpineMeltSiltBasinFeature extends Feature<NoneFeatureConfiguration> {

    public DryAlpineMeltSiltBasinFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int size = 5 + random.nextInt(3); // 5x5, 6x6, or 7x7 outer depression footprint
        int minX = ox - size / 2;
        int maxX = minX + size - 1;
        int minZ = oz - size / 2;
        int maxZ = minZ + size - 1;

        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, minX - 2, minZ - 2)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, maxX + 2, maxZ + 2)) {
            return false;
        }

        int baseGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 8 || baseGy + 6 >= level.getMaxY() - 1) {
            return false;
        }

        int[][] groundHeights = new int[size][size];
        int minRimY = Integer.MAX_VALUE;
        int maxRimY = Integer.MIN_VALUE;

        for (int ix = 0; ix < size; ix++) {
            for (int iz = 0; iz < size; iz++) {
                int x = minX + ix;
                int z = minZ + iz;
                int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 2) {
                    return false;
                }
                for (int dy = -3; dy <= 2; dy++) {
                    cursor.set(x, gy + dy, z);
                    if (DustScrubAegisFloraMosaicFeature.isProtectedBlock(level.getBlockState(cursor))) {
                        return false;
                    }
                }
                groundHeights[ix][iz] = gy;
                minRimY = Math.min(minRimY, gy);
                maxRimY = Math.max(maxRimY, gy);
            }
        }

        if (maxRimY - minRimY > 2) {
            return false;
        }

        int waterY = minRimY;
        BlockState solidBedrockStone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState quartzRubble = DustScrubAegisFloraMosaicFeature.quartzRubble();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Build sealed perimeter containment rim + 1..2 block deep clear water interior
        int waterPlaced = 0;
        for (int ix = 0; ix < size; ix++) {
            for (int iz = 0; iz < size; iz++) {
                int x = minX + ix;
                int z = minZ + iz;
                int gy = groundHeights[ix][iz];

                boolean onOuterEdge = (ix == 0 || ix == size - 1 || iz == 0 || iz == size - 1);
                boolean roundedInnerCorner = (size >= 6)
                        && (ix == 1 || ix == size - 2)
                        && (iz == 1 || iz == size - 2);
                boolean isRim = onOuterEdge || roundedInnerCorner;

                if (isRim) {
                    // Solid non-falling stone core from waterY - 4 to waterY - 1 seals deeper water horizontally
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY - 4, z, solidBedrockStone, solidBedrockStone, 3);
                    for (int sy = waterY - 3; sy <= waterY - 1; sy++) {
                        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, x, sy, z, (sy == waterY - 1) ? andesite : solidBedrockStone);
                    }

                    // Full-cube rim cap of wind_scoured_loess, Gravel, and quartz_rubble (100% supported from below!)
                    int rimTopY = Math.max(gy, waterY);
                    if (onOuterEdge && !(ix == 0 && iz == 0) && random.nextFloat() < 0.34F) {
                        rimTopY = Math.max(rimTopY, waterY + 1);
                    }
                    for (int ry = waterY; ry <= rimTopY; ry++) {
                        BlockState rimState = pickBasinRimBlock(random, loess, gravel, quartzRubble);
                        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, x, ry, z, rimState);
                    }
                    for (int cy = rimTopY + 1; cy <= waterY + 3; cy++) {
                        cursor.set(x, cy, z);
                        if (!DustScrubAegisFloraMosaicFeature.isProtectedBlock(level.getBlockState(cursor))) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                        }
                    }
                } else {
                    // Interior pool cell: 2 blocks deep in center, 1 block deep along inner shelf
                    boolean deepCenter = (Math.abs(x - ox) <= (size == 7 ? 1 : 0))
                            && (Math.abs(z - oz) <= (size == 7 ? 1 : 0));
                    int depth = deepCenter ? 2 : 1;
                    int floorY = waterY - depth;

                    // Solid stone sub-base beneath the silt/gravel basin bed so bed blocks can never fall
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, floorY - 2, z, solidBedrockStone, solidBedrockStone, 3);
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, x, floorY - 1, z, andesite);
                    BlockState bedState = pickBasinRimBlock(random, loess, gravel, quartzRubble);
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, x, floorY, z, bedState);

                    for (int wy = floorY + 1; wy <= waterY; wy++) {
                        level.setBlock(new BlockPos(x, wy, z), water, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                        waterPlaced++;
                    }
                    for (int cy = waterY + 1; cy <= waterY + 3; cy++) {
                        cursor.set(x, cy, z);
                        if (!DustScrubAegisFloraMosaicFeature.isProtectedBlock(level.getBlockState(cursor))) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                        }
                    }
                }
            }
        }

        // 2. Blend outer scree/loess margin collar (1 block outside rim) with sparse quartz_saxifrage (0 sedge!)
        for (int x = minX - 1; x <= maxX + 1; x++) {
            for (int z = minZ - 1; z <= maxZ + 1; z++) {
                if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) {
                    continue;
                }
                if ((x == minX - 1 || x == maxX + 1) && (z == minZ - 1 || z == maxZ + 1)) {
                    continue;
                }
                if (random.nextFloat() > 0.58F) {
                    continue;
                }
                int mgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, waterY, z, 2, 2);
                if (mgy != Integer.MIN_VALUE && mgy >= waterY) {
                    BlockState collarState = pickBasinRimBlock(random, loess, gravel, quartzRubble);
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, mgy, z, solidBedrockStone, collarState, 4);
                    DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, x, mgy + 1, z);
                    if (random.nextFloat() < 0.22F) {
                        DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, x, mgy + 1, z);
                    }
                }
            }
        }

        return waterPlaced >= 5;
    }

    private static BlockState pickBasinRimBlock(
            RandomSource random, BlockState loess, BlockState gravel, BlockState quartzRubble
    ) {
        float r = random.nextFloat();
        if (r < 0.44F) {
            return loess;
        }
        if (r < 0.76F) {
            return gravel;
        }
        return quartzRubble;
    }
}
