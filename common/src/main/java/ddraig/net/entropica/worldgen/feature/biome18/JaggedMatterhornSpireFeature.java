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
 * Biome #18 Feature #7: {@code Jagged Calcite & Stone Matterhorn Ridge Spire} ({@code 16-28} blocks tall).
 *
 * <p>Sculpts asymmetric wind-carved alpine horn spires of {@code Calcite}, {@code Stone}, {@code Blue Ice},
 * and {@code Mirage Ice} rooted firmly into high mountain ridges ({@code Y >= 108}).</p>
 */
public class JaggedMatterhornSpireFeature extends Feature<NoneFeatureConfiguration> {

    public JaggedMatterhornSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 108 || rawOrigin.getY() >= level.getMaxY() - 30) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int baseGroundY = Biome18FeatureHelper.findHighestSolidCliffY(
                level, cursor, cx, rawOrigin.getY() + 5, rawOrigin.getY() - 6, cz);
        if (baseGroundY == Integer.MIN_VALUE) {
            return false;
        }

        // Verify firm ridge footing on all 4 sides so spires never float in air
        for (int[] off : new int[][]{{-2, 0}, {2, 0}, {0, -2}, {0, 2}}) {
            int flankY = Biome18FeatureHelper.findHighestSolidCliffY(
                    level, cursor, cx + off[0], baseGroundY + 6, baseGroundY - 8, cz + off[1]);
            if (flankY == Integer.MIN_VALUE) {
                return false;
            }
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();

        int spireHeight = 16 + random.nextInt(13); // 16..28 blocks tall!
        int leanDirX = random.nextBoolean() ? 1 : -1;
        int leanDirZ = (random.nextInt(3) == 0) ? (random.nextBoolean() ? 1 : -1) : 0;

        int placed = 0;

        // Anchor 6 blocks downward into the mountain ridge and taper sharply upward to a razor horn apex
        for (int dy = -6; dy < spireHeight; dy++) {
            double progress = Math.max(0.0D, dy / (double) Math.max(1, spireHeight - 1));
            double rad = Math.max(0.55D, 4.4D * (1.0D - progress * 0.88D));
            int leanStep = (dy > 0) ? (int) Math.floor(dy * 0.14D) : 0;

            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (Math.abs(dx) * 0.85D + Math.abs(dz) * 1.05D > rad) {
                        continue;
                    }
                    int wx = cx + dx + leanStep * leanDirX;
                    int wz = cz + dz + (leanStep / 2) * leanDirZ;
                    int wy = baseGroundY + dy;

                    BlockState state;
                    if ((dx * leanDirX + dz) > 0 && dy < spireHeight - 3) {
                        state = (((dy + dx) & 1) == 0) ? blueIce : mirageIce;
                    } else if (Math.floorMod(wx + dy, 3) == 0 || dy >= spireHeight - 3) {
                        state = calcite;
                    } else {
                        state = stone;
                    }

                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, wy, wz, state, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
            }
        }

        return placed >= 45;
    }
}
