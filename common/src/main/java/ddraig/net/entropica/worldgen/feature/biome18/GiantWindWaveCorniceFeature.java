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
 * Biome #18 Large Cliff Overhang #2: {@code Giant Breaking Wind-Wave Cornice} ({@code 18-28L}).
 *
 * <p>Scans for a real mountain cliff crest ({@code 6+} blocks solid windward ridge and {@code >= 12}
 * blocks open leeward cliff drop), welds a {@code 6}-block windward ramp into the mountain crest,
 * and curls an overhanging {@code 8-12}-block wave lip of {@code Snow Block}, {@code Mirage Ice},
 * {@code Zephyr Ice}, and {@code Blue Ice} out over the sheer drop with {@code Glacial Heart-Root} fringes.</p>
 */
public class GiantWindWaveCorniceFeature extends Feature<NoneFeatureConfiguration> {

    public GiantWindWaveCorniceFeature(Codec<NoneFeatureConfiguration> codec) {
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
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();

        int halfLen = 9 + random.nextInt(4);      // w = -9..+9 up to -12..+12 (19..25L inside ±14 window)
        int maxLipOut = 8 + random.nextInt(3);    // u = 1..8..10 curling out over leeward cliff (+6 root = 15..17d)
        int baseCrestY = cliff.lipY();
        double phase = random.nextDouble() * Math.PI * 2.0D;

        int placed = 0;

        for (int w = -halfLen; w <= halfLen; w++) {
            double endTaper = 1.0D - 0.32D * Math.pow(Math.abs(w) / (double) Math.max(1, halfLen), 2.2D);
            double waveCurve = Math.sin(w * 0.25D + phase) * 1.2D;

            // 1. Windward slope (-6..0) welded deep into the solid uphill ridge
            for (int u = -6; u <= 0; u++) {
                int topRel = (int) Math.round(3.0D + u * 0.55D + waveCurve * 0.35D);
                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);
                for (int dy = -6; dy <= topRel; dy++) {
                    BlockState state;
                    if (dy >= topRel - 1) {
                        state = snow;
                    } else if (dy >= -2) {
                        state = packedIce;
                    } else {
                        state = (u <= -3) ? stone : blueIce;
                    }
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, baseCrestY + dy, wz, state, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
            }

            // 2. Curling overhanging wave lip jutting out over empty cliff air (u = 1..maxLipOut)
            int localMaxU = Math.max(5, (int) Math.round(maxLipOut * endTaper * (0.92D + 0.08D * Math.cos(w * 0.7D))));
            for (int u = 1; u <= localMaxU; u++) {
                double reach = u / (double) maxLipOut;
                int lipTopRel = (int) Math.round(3.6D - Math.pow(reach, 1.8D) * 4.2D + waveCurve * 0.45D);
                int lipBotRel = (int) Math.round(-3.2D + reach * 2.1D + waveCurve * 0.30D);
                if (lipBotRel > lipTopRel) {
                    lipBotRel = lipTopRel;
                }

                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);

                for (int dy = lipBotRel; dy <= lipTopRel; dy++) {
                    BlockState state;
                    if (dy == lipTopRel) {
                        state = (u < localMaxU - 2) ? snow : mirageIce;
                    } else if (u >= localMaxU - 2 || dy == lipBotRel) {
                        state = (((u + w + dy) & 1) == 0) ? mirageIce : zephyrIce;
                    } else {
                        state = blueIce;
                    }
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, baseCrestY + dy, wz, state, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }

                // Icicle teeth & Glacial Heart-Root fringe along the curling wave lip
                if ((u == localMaxU - 1 || u == localMaxU - 2) && Math.floorMod(w, 3) == 0) {
                    int fringeLen = 4 + Math.floorMod(Math.abs(w) + u, 4); // 4..7 blocks
                    placed += Biome18FeatureHelper.placeHeartRootCurtain(
                            level, rawOrigin, centerChunk, cursor, wx, baseCrestY + lipBotRel - 1, wz, fringeLen);
                }
            }
        }

        return placed >= 50;
    }
}
