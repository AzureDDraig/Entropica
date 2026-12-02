package ddraig.net.entropica.worldgen.feature.biome21;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #21 Feature #1 (Official {@code 3.21} Spec): {@code Hexagonal Basalt & Void-Quartz Peak Spire}
 * ({@code 12-24} blocks tall).
 *
 * <p>Implements <i>"Spires of basalt and quartz crystals rise from the peaks"</i>: clustered hexagonal
 * columns of {@code entropica:basalt_column}, {@code Polished Basalt}, and {@code entropica:chiseled_eclipse_basalt}
 * deeply rooted into local mountain rock, crowned with {@code entropica:void_quartz_block} and
 * {@code entropica:budding_void_quartz} germination hearts sprouting all 4 directional stages of Void Quartz
 * growth ({@code Small}, {@code Medium}, {@code Large} buds &amp; {@code Void Quartz Cluster}).</p>
 */
public class ShadedRidgeBasaltQuartzSpireFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeBasaltQuartzSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGroundY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 6, 8);
        if (centerGroundY == Integer.MIN_VALUE || centerGroundY + 25 >= level.getMaxY()) {
            return false;
        }

        int mainH = 12 + random.nextInt(11); // 12..22 blocks above centerGroundY (14..24 with base/crown!)
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState polBasalt = Biome21FeatureHelper.polishedBasalt(Direction.Axis.Y);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState blueMoss = Biome21FeatureHelper.blueFrozenMoss();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();

        // 1. Grounded ridge collar mosaic (Basalt Column, Deepslate, Smooth Basalt, Blue Frozen Moss)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r > 3.5D) {
                    continue;
                }
                int gx = cx + dx;
                int gz = cz + dz;
                int gy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, gx, centerGroundY, gz, 5, 6);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }
                int m = Math.floorMod(dx * 3 + dz * 5, 7);
                BlockState collar = (m <= 1) ? basaltCol : ((m <= 3) ? deepslate : ((m == 4) ? blueMoss : smoothBasalt));
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, gx, gy, gz, collar);
                if (r >= 2.2D && m == 5) {
                    Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, gx, gy + 1, gz, eclipseMoss);
                } else if (r >= 2.4D && m == 6) {
                    Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, gx, gy + 1, gz, bellwort);
                }
            }
        }

        // 2. Clustered hexagonal basalt & Void-Quartz spire columns (100% rooted into ridge bedrock)
        int[][] spireCols = {
                { 0,  0, mainH, 1},
                { 1,  0, Math.max(8, mainH - 3), 0},
                {-1,  0, Math.max(8, mainH - 2), 1},
                { 0,  1, Math.max(8, mainH - 3), 0},
                { 0, -1, Math.max(8, mainH - 2), 0},
                { 1,  1, Math.max(5, (int) (mainH * 0.58)), 1},
                {-1,  1, Math.max(6, (int) (mainH * 0.62)), 0},
                { 1, -1, Math.max(6, (int) (mainH * 0.60)), 0},
                {-1, -1, Math.max(6, (int) (mainH * 0.68)), 1},
                { 2,  0, Math.max(4, (int) (mainH * 0.40)), 0},
                {-2,  0, Math.max(4, (int) (mainH * 0.44)), 0},
                { 0,  2, Math.max(4, (int) (mainH * 0.38)), 0},
                { 0, -2, Math.max(4, (int) (mainH * 0.42)), 0}
        };

        for (int[] col : spireCols) {
            int dx = col[0];
            int dz = col[1];
            int colH = col[2];
            boolean quartzCrowned = col[3] == 1;
            int wx = cx + dx;
            int wz = cz + dz;

            int localGy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerGroundY, wz, 6, 8);
            int startY = (localGy == Integer.MIN_VALUE) ? (centerGroundY - 3) : Math.min(localGy - 2, centerGroundY - 2);
            int topY = centerGroundY + colH;

            Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, startY - 1, wz, deepslate, smoothBasalt, 8);
            for (int y = startY; y <= topY; y++) {
                BlockState blk;
                if (dx == 0 && dz == 0 && (y == topY - 1 || y == topY - 3)) {
                    blk = buddingVoidQuartz;
                } else if (quartzCrowned && y == topY - 1 && colH >= 7) {
                    blk = buddingVoidQuartz;
                } else if (quartzCrowned && y >= topY - 2) {
                    blk = voidQuartz;
                } else if (Math.floorMod(dx + y + dz, 5) == 0 && y >= centerGroundY + 3) {
                    blk = chisEclipse;
                } else if (((dx + dz) & 1) == 0) {
                    blk = basaltCol;
                } else {
                    blk = polBasalt;
                }
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
            }
        }

        // 3. Sprout all 4 stages of Void Quartz growth from Budding Void Quartz & Void Quartz Block crowns/flanks
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx, centerGroundY + mainH, cz, Direction.UP, 4);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx - 1, centerGroundY + Math.max(8, mainH - 2), cz, Direction.UP, 4);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx + 1, centerGroundY + Math.max(5, (int) (mainH * 0.58)), cz + 1, Direction.UP, 3);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx - 1, centerGroundY + Math.max(6, (int) (mainH * 0.68)), cz - 1, Direction.UP, 2);

        // Directional lateral buds on upper Budding Void Quartz & Void Quartz spire faces
        int upperHeartY = centerGroundY + mainH - 1;
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx, upperHeartY, cz, Direction.EAST, 3);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx, upperHeartY, cz, Direction.NORTH, 2);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx, upperHeartY, cz, Direction.SOUTH, 1);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx - 1,
                centerGroundY + Math.max(8, mainH - 2) - 1, cz, Direction.WEST, 2);

        return true;
    }
}
