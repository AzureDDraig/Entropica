package ddraig.net.entropica.worldgen.feature.biome32;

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

/**
 * Biome #32 Natural Feature #3: Fluted Aegis Yardang Fin
 * ({@code dust_scoured_alpine_fluted_yardang_fin}).
 *
 * <p>Streamlined wind-carved ridge fin ({@code 9-14} blocks long, {@code 4-7} blocks tall,
 * {@code 2-3} blocks wide) aligned along a wind axis, built strictly of full-cube
 * {@link Blocks#ANDESITE}, {@link Blocks#TUFF}, {@link Blocks#CALCITE}, and cyan-veined
 * {@code entropica:aegis_plated_stone} skirted by {@code entropica:wind_scoured_loess}
 * ({@code 100%} full cubes; {@code 0} stairs, {@code 0} slabs, {@code 0} walls).</p>
 */
public class FlutedAegisYardangFinFeature extends Feature<NoneFeatureConfiguration> {

    public FlutedAegisYardangFinFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int finLength = 9 + random.nextInt(6);   // 9..14 blocks long
        int peakHeight = 4 + random.nextInt(4);  // 4..7 blocks tall
        int maxWidth = 2 + random.nextInt(2);    // 2..3 blocks wide

        int halfBack = finLength / 2;
        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox - halfBack - 3, oz - halfBack - 3)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox + halfBack + 4, oz + halfBack + 4)) {
            return false;
        }

        int baseGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + peakHeight + 3 >= level.getMaxY() - 1) {
            return false;
        }

        Direction[] dirs = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction windDir = dirs[random.nextInt(dirs.length)];
        int wx = windDir.getStepX();
        int wz = windDir.getStepZ();
        int px = (wx == 0) ? 1 : 0;
        int pz = (wz == 0) ? 1 : 0;

        BlockState deepStone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aegisPlated = DustScrubAegisFloraMosaicFeature.aegisPlatedStone();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();

        int startIdx = -halfBack;
        int placedColumns = 0;

        // 1. Lay wind-scoured loess apron skirt around the streamlined yardang footprint
        for (int i = -1; i <= finLength; i++) {
            int stepOffset = startIdx + i;
            for (int w = -2; w <= 2; w++) {
                int sx = ox + wx * stepOffset + px * w;
                int sz = oz + wz * stepOffset + pz * w;
                int sgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, sx, baseGy, sz, 3, 4);
                if (sgy == Integer.MIN_VALUE || Math.abs(sgy - baseGy) > 4) {
                    continue;
                }
                if (Math.abs(w) <= 1 || random.nextFloat() < 0.58F) {
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, sx, sgy, sz, deepStone, loess, 4);
                    DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, sx, sgy + 1, sz);
                }
            }
        }

        // 2. Sculpt streamlined teardrop yardang fin (blunt windward prow -> tall crest -> tapering leeward tail)
        for (int i = 0; i < finLength; i++) {
            double t = i / (double) Math.max(1, finLength - 1);
            // Asymmetric whaleback envelope: steep windward prow peaking around t = 0.28, long fluted leeward taper
            double envelope;
            if (t <= 0.28D) {
                envelope = 0.45D + 0.55D * Math.sin((t / 0.28D) * (Math.PI * 0.5D));
            } else {
                double leeFrac = (t - 0.28D) / 0.72D;
                envelope = Math.max(0.18D, Math.pow(1.0D - leeFrac, 0.88D));
            }

            int spineHeight = Math.max(1, (int) Math.round(peakHeight * envelope));
            int curWidth = (t >= 0.12D && t <= 0.68D) ? maxWidth : Math.max(1, maxWidth - 1);
            int wMin = (curWidth == 3) ? -1 : 0;
            int wMax = (curWidth >= 2) ? 1 : 0;

            int stepOffset = startIdx + i;
            for (int w = wMin; w <= wMax; w++) {
                int x = ox + wx * stepOffset + px * w;
                int z = oz + wz * stepOffset + pz * w;
                int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                    continue;
                }

                boolean isSpine = (curWidth == 3) ? (w == 0) : (w == 0);
                // Wind-fluted side ribs step 1-2 blocks lower than the durable Aegis-plated crest spine
                int colHeight = isSpine ? spineHeight : Math.max(1, spineHeight - 1 - ((i % 3 == 1) ? 1 : 0));

                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, deepStone, andesite, 5);

                for (int dy = 1; dy <= colHeight; dy++) {
                    BlockState finBlock = pickYardangStratum(dy, colHeight, isSpine, i, random,
                            andesite, tuff, calcite, aegisPlated);
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, x, gy + dy, z, finBlock);
                }
                placedColumns++;
            }
        }

        // 3. Occasional hardy quartz_saxifrage tucked along the leeward loess skirt
        for (int s = 0; s < 3; s++) {
            int lx = ox + wx * (startIdx + finLength - 1 - s) + px * (s % 2 == 0 ? 2 : -1);
            int lz = oz + wz * (startIdx + finLength - 1 - s) + pz * (s % 2 == 0 ? 2 : -1);
            int lgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, lx, baseGy, lz, 2, 3);
            if (lgy != Integer.MIN_VALUE) {
                DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, lx, lgy + 1, lz);
            }
        }

        return placedColumns >= 8;
    }

    private static BlockState pickYardangStratum(
            int dy, int colHeight, boolean isSpine, int stepIdx, RandomSource random,
            BlockState andesite, BlockState tuff, BlockState calcite, BlockState aegisPlated
    ) {
        // Durable caprock & cyan-veined ribs resist wind erosion along the upper crest
        if (dy == colHeight && isSpine) {
            return (stepIdx % 3 == 1) ? calcite : aegisPlated;
        }
        if (dy == colHeight - 1 && isSpine && colHeight >= 3) {
            return random.nextFloat() < 0.55F ? calcite : aegisPlated;
        }
        // Horizontal sedimentary/metamorphic fluting bands along the flanks
        if (dy == 2 && (stepIdx % 2 == 0)) {
            return calcite;
        }
        if (dy <= 2) {
            return random.nextFloat() < 0.58F ? tuff : andesite;
        }
        float r = random.nextFloat();
        if (r < 0.42F) {
            return andesite;
        }
        if (r < 0.78F) {
            return tuff;
        }
        return aegisPlated;
    }
}
