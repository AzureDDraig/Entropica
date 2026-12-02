package ddraig.net.entropica.worldgen.feature.biome23;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #23 Feature 10: {@code boreal_heath_stunted_spruce_snag}
 * Crooked wind-sheared boreal {@code Spruce} snag anchored by gnarled {@code Spruce Wood} roots
 * and {@code Rotten Peat}, with sparse wind-flagged {@code Spruce Leaves} and {@code Blight Fungal Shelf Cap}.
 */
public class StuntedWindsweptSpruceSnagFeature extends Feature<NoneFeatureConfiguration> {

    public StuntedWindsweptSpruceSnagFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, groundY, cz, 8)) {
            return false;
        }

        int trunkHeight = 5 + random.nextInt(3); // 5..7 blocks tall
        for (int dy = 1; dy <= trunkHeight + 2; dy++) {
            cursor.set(cx, groundY + dy, cz);
            if (!Biome23FeatureHelper.isAirOrReplaceableHeathCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction leeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction sideDir = leeDir.getClockWise();

        BlockState spruceLogY = Biome23FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState strippedLogY = Biome23FeatureHelper.strippedSpruceLog(Direction.Axis.Y);
        BlockState leaves = Biome23FeatureHelper.persistentSpruceLeaves();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState necroticSoil = Biome23FeatureHelper.necroticSoil();
        BlockState root = Biome23FeatureHelper.spruceWood(Direction.Axis.Y);
        BlockState heather = Biome23FeatureHelper.borealHeather();

        // 1. Grounded trunk base + windward root buttresses
        Biome23FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, groundY, cz, rottenPeat, necroticSoil, 5);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY, cz, rottenPeat);

        for (Direction buttress : new Direction[]{leeDir.getOpposite(), sideDir.getOpposite()}) {
            int rx = cx + buttress.getStepX();
            int rz = cz + buttress.getStepZ();
            int ry = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, groundY, rz, 2, 2);
            if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 1) {
                Biome23FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, rx, ry, rz, rottenPeat, necroticSoil, 4);
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, ry + 1, rz, root);
            }
        }

        // 2. Crooked wind-bent Spruce trunk + dead stripped leader snag
        int leanStart = trunkHeight - 1;
        for (int dy = 1; dy <= leanStart; dy++) {
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + dy, cz, spruceLogY);
        }
        int leanX = cx + leeDir.getStepX();
        int leanZ = cz + leeDir.getStepZ();
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, leanX, groundY + trunkHeight, leanZ, spruceLogY);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, leanX, groundY + trunkHeight + 1, leanZ, strippedLogY);

        // 3. Asymmetric wind-flagged Spruce foliage streaming leeward (6-connected to trunk)
        int crownY = groundY + trunkHeight - 1;
        int[][] leafOffsets = {
                {0, 0, 1}, {1, 0, 0}, {2, 0, 0},
                {1, 1, 1}, {2, 1, 0}, {2, 1, -1}, {3, 1, 0}
        };
        for (int[] off : leafOffsets) {
            int lx = cx + leeDir.getStepX() * off[0] + sideDir.getStepX() * off[2];
            int ly = crownY + off[1];
            int lz = cz + leeDir.getStepZ() * off[0] + sideDir.getStepZ() * off[2];
            if (!Biome23FeatureHelper.canWrite(level, centerChunk, lx, ly, lz)) {
                continue;
            }
            cursor.set(lx, ly, lz);
            if (Biome23FeatureHelper.isAirOrReplaceableHeathCover(level.getBlockState(cursor))) {
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, ly, lz, leaves);
            }
        }

        // 4. Lower trunk Blight Fungal Shelf Cap & nearby Boreal Heather
        Biome23FeatureHelper.tryAttachBlightShelf(level, centerChunk, cursor, cx, groundY + 2, cz, sideDir);
        int hx = cx + leeDir.getStepX() + sideDir.getStepX() * 2;
        int hz = cz + leeDir.getStepZ() + sideDir.getStepZ() * 2;
        int hy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, hx, groundY, hz, 2, 2);
        if (hy != Integer.MIN_VALUE) {
            Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, hx, hy + 1, hz, heather);
        }

        return true;
    }
}
