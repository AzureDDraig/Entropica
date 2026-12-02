package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biome #29 Natural Feature #4: Colossal Golden Puffball Mound ({@code spore_wood_alpine_colossal_puffball}).
 * Rounded {@code 3x3x3} to {@code 5x4x5} dimpled giant puffball mound built of {@code Golden Spore Polypore}
 * &amp; {@code Golden Spore Polypore Slab} nestled in a grounded cushion of {@code Frozen Spore Moss},
 * {@code Mycelial Taiga Loam}, and {@code Yellow Spore Pod}s.
 */
public class ColossalGoldenPuffballMoundFeature extends Feature<NoneFeatureConfiguration> {

    public ColossalGoldenPuffballMoundFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 5, 10);
        if (baseGy == Integer.MIN_VALUE || baseGy + 8 >= level.getMaxY() - 1) {
            return false;
        }

        boolean largeMound = random.nextBoolean(); // false -> 3x3x3, true -> 5x4x5
        int radius = largeMound ? 2 : 1;
        int collarRadius = radius + 2;

        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - collarRadius, cz - collarRadius)
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + collarRadius, cz + collarRadius)) {
            return false;
        }

        // Verify gentle terrain contour across the puffball footprint
        int minGy = baseGy;
        int maxGy = baseGy;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, baseGy, cz + dz, 2, 3);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minGy = Math.min(minGy, gy);
                maxGy = Math.max(maxGy, gy);
            }
        }
        if (maxGy - minGy > 2) {
            return false;
        }

        int moundBaseY = maxGy;
        for (int dy = 1; dy <= (largeMound ? 5 : 4); dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    cursor.set(cx + dx, moundBaseY + dy, cz + dz);
                    if (!SporePodTaigaFloraMosaicFeature.isCanopyOrFoliagePassThrough(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState polypore = SporePodTaigaFloraMosaicFeature.goldenSporePolypore();
        BlockState slabBottom = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.BOTTOM);
        BlockState slabTop = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.TOP);
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();
        BlockState puffballFlora = SporePodTaigaFloraMosaicFeature.sporeBurstPuffball();

        // 1. Grounded cushion of Frozen Spore Moss & Mycelial Taiga Loam beneath and around the puffball
        List<BlockPos> cushionRing = new ArrayList<>();
        for (int dx = -collarRadius; dx <= collarRadius; dx++) {
            for (int dz = -collarRadius; dz <= collarRadius; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > collarRadius + 0.25D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                if (Math.abs(dx) <= radius && Math.abs(dz) <= radius) {
                    BlockState underCap = (Math.abs(dx) == radius || Math.abs(dz) == radius) ? sporeMoss : loam;
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, moundBaseY, z, stone, underCap, 5);
                } else {
                    int cgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                            level, centerChunk, cursor, x, moundBaseY, z, 2, 3);
                    if (cgy != Integer.MIN_VALUE && Math.abs(cgy - moundBaseY) <= 2) {
                        BlockState ringMat = random.nextFloat() < 0.62F ? sporeMoss : loam;
                        SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                                level, centerChunk, cursor, x, cgy, z, stone, ringMat, 4);
                        cushionRing.add(new BlockPos(x, cgy, z));
                    }
                }
            }
        }

        // 2. Build the rounded dimpled Golden Spore Polypore puffball body
        if (!largeMound) {
            // Compact 3x3x3 rounded dimpled puffball
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    boolean corner = Math.abs(dx) == 1 && Math.abs(dz) == 1;
                    int x = cx + dx;
                    int z = cz + dz;

                    // dy = 1: tucked rounded lower base
                    BlockState y1 = corner ? slabTop : polypore;
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 1, z, y1);

                    // dy = 2: full plump equatorial belly
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 2, z, polypore);

                    // dy = 3: rounded crown with dimpled central ostiole (recessed BOTTOM slab surrounded by full cardinal lip / bevel corners)
                    if (dx == 0 && dz == 0) {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 3, z, slabBottom);
                    } else if (!corner) {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 3, z, polypore);
                    } else {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 3, z, slabBottom);
                    }
                }
            }
        } else {
            // Grand 5x4x5 rounded dimpled puffball mound
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int ax = Math.abs(dx);
                    int az = Math.abs(dz);
                    if (ax == 2 && az == 2) {
                        continue; // Smooth circular 5x5 silhouette
                    }
                    int x = cx + dx;
                    int z = cz + dz;

                    // dy = 1: tucked lower curve
                    if (ax <= 1 && az <= 1) {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 1, z, polypore);
                    } else {
                        BlockState skirt = (ax == 2 && az == 0) || (ax == 0 && az == 2) ? polypore : slabTop;
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 1, z, skirt);
                    }

                    // dy = 2: full wide 5x5 belly
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 2, z, polypore);

                    // dy = 3: upper rounded dome shoulder (dimpled center starts forming at dy = 4)
                    if (ax <= 1 && az <= 1) {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 3, z, polypore);
                    } else {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 3, z, slabBottom);
                    }

                    // dy = 4: 3x3 crown with recessed dimpled ostiole pore at (0, 0)
                    if (ax <= 1 && az <= 1) {
                        if (dx == 0 && dz == 0) {
                            // Central dimple (half-block lower than surrounding cardinal polypore rim!)
                            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 4, z, slabBottom);
                        } else if (ax + az == 1) {
                            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 4, z, polypore);
                        } else {
                            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, moundBaseY + 4, z, slabBottom);
                        }
                    }
                }
            }
        }

        // 3. Dot the surrounding mossy cushion with Yellow Spore Pods, Spore-Burst Puffballs & Moss Carpet
        if (!cushionRing.isEmpty()) {
            Collections.shuffle(cushionRing, new java.util.Random(random.nextLong()));
            int podTarget = 3 + random.nextInt(4); // 3..6 Yellow Spore Pods
            int podsPlaced = 0;
            for (BlockPos pos : cushionRing) {
                int px = pos.getX();
                int py = pos.getY() + 1;
                int pz = pos.getZ();
                if (podsPlaced < podTarget && random.nextFloat() < 0.55F) {
                    if (SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                            level, centerChunk, cursor, random, px, py, pz,
                            SporePodTaigaFloraMosaicFeature.yellowSporePod(random), false)) {
                        podsPlaced++;
                    }
                } else if (random.nextFloat() < 0.18F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                            level, centerChunk, cursor, random, px, py, pz, puffballFlora, false);
                } else if (random.nextFloat() < 0.40F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, px, py, pz, mossCarpet);
                }
            }
        }

        return true;
    }
}
