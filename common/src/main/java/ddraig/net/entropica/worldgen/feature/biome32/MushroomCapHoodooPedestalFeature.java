package ddraig.net.entropica.worldgen.feature.biome32;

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
 * Biome #32 Natural Feature #5: Mushroom-Cap Hoodoo Pedestal
 * ({@code dust_scoured_alpine_hoodoo_pedestal}).
 *
 * <p>Wind-undercut {@link Blocks#TUFF} &amp; {@link Blocks#ANDESITE} column ({@code 5-8} blocks
 * tall, narrower {@code 1x1}/{@code 2x2} neck) supporting a wider {@code 3x3} full-cube cap of
 * durable {@code entropica:aegis_plated_stone} &amp; {@link Blocks#CALCITE}
 * (strictly {@code 0} stairs, {@code 0} slabs, {@code 0} walls).</p>
 */
public class MushroomCapHoodooPedestalFeature extends Feature<NoneFeatureConfiguration> {

    public MushroomCapHoodooPedestalFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - 5, cz - 5)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + 5, cz + 5)) {
            return false;
        }

        int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, cx, origin.getY(), cz, 5, 8);
        if (gy == Integer.MIN_VALUE || gy <= level.getMinY() + 6) {
            return false;
        }

        int totalHeight = 5 + random.nextInt(4); // 5..8 blocks tall
        if (gy + totalHeight + 3 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int ngy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, gy, cz + dz, 2, 3);
                if (ngy == Integer.MIN_VALUE || Math.abs(ngy - gy) > 2) {
                    return false;
                }
            }
        }

        for (int dy = 1; dy <= totalHeight; dy++) {
            cursor.set(cx, gy + dy, cz);
            if (!DustScrubAegisFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState deepStone = Blocks.STONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aegisPlated = DustScrubAegisFloraMosaicFeature.aegisPlatedStone();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState greySand = DustScrubAegisFloraMosaicFeature.greySand();

        // 1. Wind-scoured abrasion collar around the pedestal base (2-block radius)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                int bgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 2, 3);
                if (bgy == Integer.MIN_VALUE || Math.abs(bgy - gy) > 2) {
                    continue;
                }
                BlockState collarCap = (Math.abs(dx) + Math.abs(dz) <= 1)
                        ? (random.nextBoolean() ? andesite : tuff)
                        : (random.nextFloat() < 0.65F ? loess : greySand);
                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, bgy, bz, deepStone, collarCap, 5);
                DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, bx, bgy + 1, bz);
            }
        }

        // 2. Basal pedestal plinth (dy = 1) + wind-undercut Tuff & Andesite neck (1x1 or 2x2 narrowing to 1x1 throat)
        int capMainY = gy + totalHeight - 1;
        boolean widerLowerShaft = totalHeight >= 7;

        // Cardinal full-cube plinth buttresses at gy + 1
        int[][] plinthOffsets = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] off : plinthOffsets) {
            if ((off[0] != 0 || off[1] != 0) && random.nextFloat() < 0.25F) {
                continue;
            }
            BlockState baseRock = random.nextBoolean() ? andesite : tuff;
            DustScrubAegisFloraMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, cx + off[0], gy + 1, cz + off[1], baseRock);
        }

        // Narrow wind-abraded neck up to capMainY - 1
        for (int dy = 1; dy <= totalHeight - 2; dy++) {
            int y = gy + dy;
            BlockState shaftState = (dy >= totalHeight - 3)
                    ? tuff // Softer Tuff horizon where sandblasting undercuts the throat
                    : (random.nextFloat() < 0.55F ? tuff : andesite);
            DustScrubAegisFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, cx, y, cz, shaftState);

            // Taller 7..8 block hoodoos carry a 2x2 lower shaft before narrowing to a 1x1 undercut throat
            if (widerLowerShaft && dy <= totalHeight - 4) {
                for (int dx = 0; dx <= 1; dx++) {
                    for (int dz = 0; dz <= 1; dz++) {
                        if (dx == 0 && dz == 0) {
                            continue;
                        }
                        BlockState flankState = random.nextBoolean() ? andesite : tuff;
                        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, cx + dx, y, cz + dz, flankState);
                    }
                }
            }
        }

        // 3. Wider 3x3 full-cube cap of durable aegis_plated_stone & Calcite at capMainY, crowned at gy + totalHeight
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean isCenterOrCardinal = (Math.abs(dx) + Math.abs(dz) <= 1);
                BlockState capBlock = isCenterOrCardinal
                        ? (random.nextFloat() < 0.65F ? aegisPlated : calcite)
                        : (random.nextFloat() < 0.55F ? calcite : aegisPlated);
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, cx + dx, capMainY, cz + dz, capBlock);
            }
        }

        // Crown boss at gy + totalHeight so total height is strictly 5..8 full cubes
        int crownY = gy + totalHeight;
        DustScrubAegisFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, cx, crownY, cz, aegisPlated);
        for (int[] card : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            if (random.nextFloat() < 0.65F) {
                BlockState crestBlock = random.nextBoolean() ? calcite : aegisPlated;
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, cx + card[0], crownY, cz + card[1], crestBlock);
            }
        }

        // Hardy quartz_saxifrage perched atop the durable cap or sheltered at the base
        if (random.nextBoolean()) {
            DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, cx, crownY + 1, cz);
        }

        return true;
    }
}
