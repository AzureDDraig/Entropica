package ddraig.net.entropica.worldgen.feature.biome18;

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
 * Biome #18 Large Cliff Overhang #1: {@code Grand Cantilevered Glacier Balcony} ({@code 16-24w x 10-14d}).
 *
 * <p>Scans horizontally for a verified sheer mountain cliff edge ({@code 6+} blocks solid uphill wall
 * and {@code >= 12} blocks open air drop downhill), welds a {@code 6}-block-deep ice/calcite anchor root
 * into the uphill cliff wall, and cantilevers a sculpted {@code Snow Block} / {@code Mirage Ice} /
 * {@code Blue Ice} / {@code Zephyr Ice} balcony with a corbeled tapered keel and {@code 4-9} block
 * chained {@code Glacial Heart-Root} curtains underneath.</p>
 */
public class GrandGlacierBalconyFeature extends Feature<NoneFeatureConfiguration> {

    public GrandGlacierBalconyFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        Biome18FeatureHelper.CliffAnchor cliff = Biome18FeatureHelper.findVerifiedCliffEdge(
                level, rawOrigin, random, 6, 12);
        if (cliff == null) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();

        int halfWidth = 8 + random.nextInt(4);      // 8..11 -> 17..23w (clamped to ±14 window)
        int cantileverOut = 9 + random.nextInt(3);  // u = 0..9..11 -> 10..12 blocks beyond cliff lip (+6 root = 16..18 total)
        int rootDepth = 6;                          // u = -6..-1 welded deep into uphill cliff wall
        int deckY = cliff.lipY();

        int placed = 0;

        // 1. Deep 6-block uphill cliff anchor root (-6..-1) welded into the mountain wall
        for (int u = -rootDepth; u <= -1; u++) {
            int rootHalfW = Math.max(4, halfWidth - 1);
            for (int w = -rootHalfW; w <= rootHalfW; w++) {
                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);
                for (int dy = -7; dy <= 0; dy++) {
                    BlockState rootState = (dy == 0)
                            ? snow
                            : ((u <= -4 && dy <= -3) ? calcite : (((u + dy + w) & 1) == 0 ? blueIce : packedIce));
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, deckY + dy, wz, rootState, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
            }
        }

        // 2. Massive cantilevered glacier shelf + corbeled tapered keel (7 blocks thick at lip -> 3 blocks at outer rim)
        for (int u = -2; u <= cantileverOut; u++) {
            double reach = (u + 2) / (double) (cantileverOut + 2);
            double maxW = halfWidth * Math.sqrt(Math.max(0.06D, 1.0D - Math.pow(reach, 1.7D) * 0.72D));
            int keelBottomOffset = -(int) Math.round(6.6D - reach * 4.0D); // -7 near cliff root -> -3 at outer lip

            int wBound = (int) Math.ceil(maxW);
            for (int w = -wBound; w <= wBound; w++) {
                double absW = Math.abs(w);
                if (absW > maxW) {
                    continue;
                }
                // Irregular jagged serac notches along the outer rim
                boolean outerNotch = (((w * 3 + u * 5) % 5) == 0) && (absW > maxW - 1.1D) && (u > cantileverOut - 4);
                if (outerNotch) {
                    continue;
                }

                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);

                // Top balcony deck
                BlockState topState = (absW < maxW - 1.2D && u < cantileverOut - 2) ? snow : mirageIce;
                if (Biome18FeatureHelper.safeSetBlock(
                        level, rawOrigin, centerChunk, cursor, wx, deckY, wz, topState, Block.UPDATE_CLIENTS)) {
                    placed++;
                }

                // Corbeled structural keel underneath
                for (int dy = keelBottomOffset; dy < 0; dy++) {
                    BlockState keelState;
                    if (dy == keelBottomOffset || absW >= maxW - 1.0D || u >= cantileverOut - 2) {
                        int mod = Math.floorMod(u + dy + w, 3);
                        keelState = (mod == 0) ? mirageIce : ((mod == 1) ? zephyrIce : blueIce);
                    } else {
                        keelState = packedIce;
                    }
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, deckY + dy, wz, keelState, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }

                // Fluted underside Blue Ice stalactite ribs + 4-9 block chained Glacial Heart-Root curtains!
                if (u >= 1 && Math.floorMod(u * 3 + w * 7, 6) == 0) {
                    int ribY = deckY + keelBottomOffset - 1;
                    if (Biome18FeatureHelper.safeSetIfAir(
                            level, rawOrigin, centerChunk, cursor, wx, ribY, wz, blueIce, Block.UPDATE_CLIENTS)) {
                        int curtainLen = 4 + Math.floorMod(u + Math.abs(w) + random.nextInt(3), 6); // 4..9 blocks!
                        placed += Biome18FeatureHelper.placeHeartRootCurtain(
                                level, rawOrigin, centerChunk, cursor, wx, ribY - 1, wz, curtainLen);
                    }
                }
            }
        }

        // Accent summit flora on sheltered rear balcony snow
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cliff.worldX(1, -2), deckY + 1, cliff.worldZ(1, -2),
                Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cliff.worldX(2, 2), deckY + 1, cliff.worldZ(2, 2),
                Biome18FeatureHelper.ZEPHYR_GLASS_GRASS_ID);

        return placed >= 48;
    }
}
