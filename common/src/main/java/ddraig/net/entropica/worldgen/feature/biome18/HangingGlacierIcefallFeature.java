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
 * Biome #18 Large Cliff Overhang #4: {@code Hanging Glacier Serac Icefall}.
 *
 * <p>Welds {@code 6} blocks deep into a verified steep mountain cliff wall and spills a fractured
 * {@code Blue Ice} / {@code Mirage Ice} / {@code Zephyr Ice} glacier tongue out over a sheer drop,
 * terminating in a jagged vertically-crevassed calving serac snout draped with {@code Glacial Heart-Root} curtains.</p>
 */
public class HangingGlacierIcefallFeature extends Feature<NoneFeatureConfiguration> {

    public HangingGlacierIcefallFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int lipY = cliff.lipY();
        int snoutReach = 7 + random.nextInt(3); // u = -3..+7..+9 (+6 cliff root = 13..15d)
        int placed = 0;

        // 1. Deep 6-block rock & calcite cliff root (-6..-2) anchoring the hanging glacier into the mountain face
        for (int u = -6; u <= -2; u++) {
            for (int w = -5; w <= 5; w++) {
                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);
                for (int dy = -8; dy <= 3; dy++) {
                    BlockState wallState = (Math.floorMod(u + dy, 3) == 0) ? calcite : stone;
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, lipY + dy, wz, wallState, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
            }
        }

        // 2. Cascading fractured glacier tongue & overhanging calving serac snout (-3..snoutReach)
        for (int u = -3; u <= snoutReach; u++) {
            double t = (u + 3) / (double) (snoutReach + 3);
            double halfW = 4.8D - t * 1.4D;
            int topRel = (int) Math.round(4.0D - t * 4.6D);
            int botRel = (int) Math.round(-6.5D + t * 2.0D);

            int wBound = (int) Math.ceil(halfW);
            for (int w = -wBound; w <= wBound; w++) {
                int absW = Math.abs(w);
                if (absW > halfW) {
                    continue;
                }
                // Fractured calving serac teeth along the outer snout
                if (u == snoutReach && (absW & 1) == 1) {
                    continue;
                }
                int colDrop = (u >= snoutReach - 3) ? Math.floorMod(absW * 3 + u * 5, 4) : 0;

                int wx = cliff.worldX(u, w);
                int wz = cliff.worldZ(u, w);
                int colBot = botRel - colDrop;

                for (int dy = colBot; dy <= topRel; dy++) {
                    BlockState state;
                    if (dy == topRel) {
                        state = (u < 2) ? snow : mirageIce;
                    } else if (((u + w) & 1) == 0) {
                        state = blueIce;
                    } else {
                        state = (Math.floorMod(dy, 3) == 0) ? mirageIce : zephyrIce;
                    }
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, lipY + dy, wz, state, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }

                // Hanging Glacial Heart-Root curtains beneath the fractured calving serac snout
                if (u >= 2 && Math.floorMod(u + w, 3) == 0) {
                    placed += Biome18FeatureHelper.placeHeartRootCurtain(
                            level, rawOrigin, centerChunk, cursor, wx, lipY + colBot - 1, wz, 3 + random.nextInt(4));
                }
            }
        }

        return placed >= 48;
    }
}
