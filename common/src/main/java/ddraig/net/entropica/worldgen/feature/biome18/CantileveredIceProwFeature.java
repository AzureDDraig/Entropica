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
 * Biome #18 Large Cliff Overhang #5: {@code Cantilevered Eagle's-Beak Ice Prow & Flying Buttresses} ({@code 16-22L}).
 *
 * <p>Welds {@code 6} blocks deep into a verified sheer cliff wall and sweeps an upward-angling
 * {@code Calcite}, {@code Mirage Ice}, and {@code Zephyr Ice} spur out over open mountain air,
 * braced underneath by twin arched {@code Blue Ice} flying-buttress ribs and crowned with
 * {@code Aura-Drift Sedge}.</p>
 */
public class CantileveredIceProwFeature extends Feature<NoneFeatureConfiguration> {

    public CantileveredIceProwFeature(Codec<NoneFeatureConfiguration> codec) {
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
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();

        int prowTipOut = 10 + random.nextInt(3); // u = -6..+10..+12 -> 17..19-block total spur inside ±14 window!
        int lipY = cliff.lipY();
        int placed = 0;

        // 1. Deep 6-block rock & calcite anchor welded into the uphill cliff wall (-6..-2)
        for (int u = -6; u <= -2; u++) {
            for (int w = -4; w <= 4; w++) {
                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);
                for (int dy = -9; dy <= 0; dy++) {
                    BlockState rootState = (dy < -3) ? stone : calcite;
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, lipY + dy, wz, rootState, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
            }
        }

        // 2. Diagonal upward-and-outward soaring Calcite & Mirage-Ice eagle's-beak prow (-3..prowTipOut)
        int apexTopY = lipY;
        int apexU = prowTipOut - 1;
        for (int u = -3; u <= prowTipOut; u++) {
            double t = (u + 3) / (double) (prowTipOut + 3);
            int prowTopRel = (int) Math.round(t * 4.5D);
            int prowBotRel = (int) Math.round(-7.0D + Math.pow(t, 0.85D) * 9.8D);
            if (prowBotRel > prowTopRel) {
                prowBotRel = prowTopRel;
            }
            double halfW = Math.max(0.6D, 4.2D * (1.0D - t * 0.82D));
            int wBound = (int) Math.ceil(halfW);

            for (int w = -wBound; w <= wBound; w++) {
                double absW = Math.abs(w);
                if (absW > halfW) {
                    continue;
                }
                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);

                for (int dy = prowBotRel; dy <= prowTopRel; dy++) {
                    BlockState state;
                    if (dy == prowTopRel) {
                        state = (u >= 4) ? mirageIce : snow;
                    } else if (absW >= halfW - 0.9D || dy == prowBotRel) {
                        state = (((u + dy) & 1) == 0) ? mirageIce : blueIce;
                    } else {
                        state = (u < 5) ? calcite : zephyrIce;
                    }
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, lipY + dy, wz, state, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
            }

            if (u == apexU) {
                apexTopY = lipY + prowTopRel;
            }
        }

        // 3. Twin arched Blue-Ice & Zephyr-Ice flying-buttress ribs bracing the underside (-3..+6)
        for (int step = 0; step < 9; step++) {
            int bu = -2 + step;
            int byRel = -9 + (int) Math.round(step * 1.05D);
            double maxButtressW = Math.max(1.0D, 4.2D * (1.0D - (bu + 3) / (double) (prowTipOut + 3)) + 0.6D);
            for (int bw : new int[]{-2, 2}) {
                if (Math.abs(bw) <= maxButtressW) {
                    int wx = cliff.worldX(bu, bw);
                    int wz = cliff.worldZ(bu, bw);
                    Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, lipY + byRel, wz, blueIce, Block.UPDATE_CLIENTS);
                    Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, lipY + byRel + 1, wz, zephyrIce, Block.UPDATE_CLIENTS);
                }
            }
        }

        // 4. Hanging Glacial Heart-Root curtains along the prow keel + Aura-Drift Sedge near apex!
        for (int hu : new int[]{3, 6, 8}) {
            if (hu <= prowTipOut - 1) {
                double t = (hu + 3) / (double) (prowTipOut + 3);
                int prowBotRel = (int) Math.round(-7.0D + Math.pow(t, 0.85D) * 9.8D);
                int wx = cliff.worldX(hu, 0);
                int wz = cliff.worldZ(hu, 0);
                placed += Biome18FeatureHelper.placeHeartRootCurtain(
                        level, rawOrigin, centerChunk, cursor, wx, lipY + prowBotRel - 1, wz, 3 + random.nextInt(3));
            }
        }

        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cliff.worldX(apexU, 0), apexTopY + 1, cliff.worldZ(apexU, 0),
                Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cliff.worldX(2, 0), lipY + 2, cliff.worldZ(2, 0),
                Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);

        return placed >= 42;
    }
}
