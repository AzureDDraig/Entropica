package ddraig.net.entropica.worldgen.feature.biome27;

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
 * Biome #27 Natural Feature #6: Sideways Fallen Crag Pine ({@code luminous_crags_sideways_fallen_crag_pine}).
 * Weathered {@code Silver-Pine} trunks laid strictly sideways ({@code AXIS = X} or {@code AXIS = Z}),
 * grounded solidly at every single block along mountain shelves (never floating!) and draped in
 * glowing {@code Golden Lichen} and {@code Glow Lichen}.
 */
public class SidewaysFallenCragPineFeature extends Feature<NoneFeatureConfiguration> {

    public SidewaysFallenCragPineFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int startGroundY = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 6, 8);
        if (startGroundY == Integer.MIN_VALUE || startGroundY > 196) {
            return false;
        }

        // Pick whichever horizontal direction has the longest gentle grounded shelf
        Direction bestDir = null;
        int bestLen = 0;
        int targetLen = 4 + random.nextInt(3); // 4..6 blocks

        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int valid = measureGroundedRun(level, centerChunk, cursor, ox, startGroundY, oz, candidate, targetLen);
            if (valid > bestLen) {
                bestLen = valid;
                bestDir = candidate;
            }
        }

        if (bestDir == null || bestLen < 3) {
            return false;
        }

        Direction.Axis horizAxis = bestDir.getAxis(); // strictly X or Z!
        BlockState barkLog = Biome27FeatureHelper.silverPineLogHorizontal(horizAxis);
        BlockState strippedLog = Biome27FeatureHelper.strippedSilverPineLogHorizontal(horizAxis);
        Direction sideLeft = bestDir.getCounterClockWise();
        Direction sideRight = bestDir.getClockWise();

        int prevGroundY = startGroundY;
        for (int i = 0; i < bestLen; i++) {
            int lx = ox + bestDir.getStepX() * i;
            int lz = oz + bestDir.getStepZ() * i;
            int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, prevGroundY, lz, 1, 1);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - prevGroundY) > 1) {
                break;
            }
            prevGroundY = gy;
            int logY = gy + 1;

            // Ensure solid natural bed directly underneath this log segment so it NEVER floats!
            Biome27FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, gy, lz,
                    Blocks.CALCITE.defaultBlockState(),
                    random.nextFloat() < 0.35F ? Blocks.MOSS_BLOCK.defaultBlockState() : level.getBlockState(new BlockPos(lx, gy, lz)),
                    3);

            BlockState segState = (i > 0 && i < bestLen - 1 && random.nextFloat() < 0.30F) ? strippedLog : barkLog;
            Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, logY, lz, segState);

            // Cling Golden Lichen & Glow Lichen on the top and flanks of the fallen trunk
            if (random.nextFloat() < 0.65F) {
                Biome27FeatureHelper.tryAttachLichen(
                        level, centerChunk, cursor, lx, logY + 1, lz, Direction.DOWN, random.nextFloat() < 0.80F);
            }
            if (random.nextFloat() < 0.45F) {
                Direction flank = random.nextBoolean() ? sideLeft : sideRight;
                Biome27FeatureHelper.tryAttachLichen(
                        level, centerChunk, cursor,
                        lx + flank.getStepX(), logY, lz + flank.getStepZ(),
                        flank.getOpposite(), random.nextFloat() < 0.75F);
            }
        }

        return true;
    }

    private int measureGroundedRun(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int ox, int startGroundY, int oz, Direction dir, int maxLen
    ) {
        int prevY = startGroundY;
        int len = 0;
        for (int i = 0; i < maxLen; i++) {
            int lx = ox + dir.getStepX() * i;
            int lz = oz + dir.getStepZ() * i;
            int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, prevY, lz, 1, 1);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - prevY) > 1) {
                break;
            }
            cursor.set(lx, gy + 1, lz);
            if (!Biome27FeatureHelper.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                break;
            }
            prevY = gy;
            len++;
        }
        return len;
    }
}
