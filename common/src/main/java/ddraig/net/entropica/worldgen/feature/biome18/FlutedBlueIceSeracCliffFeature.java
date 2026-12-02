package ddraig.net.entropica.worldgen.feature.biome18;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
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
 * Biome #18 Feature #6: {@code Sheer Fluted Blue-Ice Serac Cliff Columns} ({@code 16-32} blocks tall).
 *
 * <p>Anchors vertical organ-pipe clusters of {@code Blue Ice}, {@code Zephyr Ice}, and {@code Mirage Ice}
 * serac columns directly into steep mountain slopes ({@code >= 4} blocks local relief).</p>
 */
public class FlutedBlueIceSeracCliffFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] ORGAN_PIPE_OFFSETS = {
            {-3, -2, 4}, {-2, -2, 8}, {-1, -2, 6}, {0, -2, 9}, {1, -2, 7}, {2, -2, 3},
            {-3, -1, 2}, {-2, -1, 6}, {-1, -1, 4}, {0, -1, 7}, {1, -1, 5}, {2, -1, 1},
            {-2,  0, 0}, {-1,  0, 2}, {0,  0, 4},  {1,  0, 1},
            {-1,  1, -3}, {0,  1, -1}, {1,  1, -4}
    };

    public FlutedBlueIceSeracCliffFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 96 || rawOrigin.getY() >= level.getMaxY() - 34) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGroundY = Biome18FeatureHelper.findHighestSolidCliffY(
                level, cursor, cx, rawOrigin.getY() + 6, rawOrigin.getY() - 8, cz);
        if (centerGroundY == Integer.MIN_VALUE) {
            return false;
        }

        // Verify steep slope relief (>= 4 blocks height difference across ±3 blocks) and no water
        int minGround = centerGroundY;
        int maxGround = centerGroundY;
        for (int[] off : new int[][]{{-3, 0}, {3, 0}, {0, -3}, {0, 3}}) {
            int gy = Biome18FeatureHelper.findHighestSolidCliffY(
                    level, cursor, cx + off[0], centerGroundY + 12, centerGroundY - 12, cz + off[1]);
            if (gy == Integer.MIN_VALUE) {
                minGround = Math.min(minGround, centerGroundY - 6);
            } else {
                minGround = Math.min(minGround, gy);
                maxGround = Math.max(maxGround, gy);
            }
        }
        if (maxGround - minGround < 4) {
            return false;
        }

        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();

        int baseColumnHeight = 16 + random.nextInt(8); // tallest pipes reach 25..32 blocks!
        int rot = random.nextInt(4);
        int placed = 0;

        for (int[] pipe : ORGAN_PIPE_OFFSETS) {
            int ox = pipe[0];
            int oz = pipe[1];
            int rx;
            int rz;
            switch (rot) {
                case 1 -> { rx = -oz; rz = ox; }
                case 2 -> { rx = -ox; rz = -oz; }
                case 3 -> { rx = oz; rz = -ox; }
                default -> { rx = ox; rz = oz; }
            }

            int wx = cx + rx;
            int wz = cz + rz;
            int colGroundY = Biome18FeatureHelper.findHighestSolidCliffY(
                    level, cursor, wx, centerGroundY + 10, centerGroundY - 14, wz);
            if (colGroundY == Integer.MIN_VALUE) {
                continue;
            }

            int colHeight = Math.max(8, baseColumnHeight + pipe[2] - random.nextInt(3));
            // Anchor 4 blocks down into solid slope + rise colHeight above
            for (int dy = -4; dy < colHeight; dy++) {
                int wy = colGroundY + dy;
                BlockState state;
                if (dy < 0) {
                    state = packedIce;
                } else if (dy == colHeight - 1) {
                    state = (((ox + oz) & 1) == 0) ? snow : mirageIce;
                } else if (dy >= colHeight - 4 && Math.floorMod(ox + dy, 3) == 0) {
                    state = mirageIce;
                } else if (Math.floorMod(ox * 3 + dy, 4) == 0) {
                    state = zephyrIce;
                } else {
                    state = blueIce;
                }
                if (Biome18FeatureHelper.safeSetBlock(
                        level, rawOrigin, centerChunk, cursor, wx, wy, wz, state, Block.UPDATE_CLIENTS)) {
                    placed++;
                }
            }
        }

        return placed >= 40;
    }
}
