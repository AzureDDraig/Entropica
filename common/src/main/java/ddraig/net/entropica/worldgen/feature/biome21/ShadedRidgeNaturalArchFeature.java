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
 * Biome #21 Feature #6: {@code Natural Basalt & Void-Quartz Ridge Arch} ({@code 11} blocks wide).
 *
 * <p>Builds a grounded twin-buttressed {@code Basalt Column}, {@code Polished Basalt}, {@code Deepslate},
 * and {@code Chiseled Eclipse Basalt} span bridging high ridge saddles. Both piers verify real terrain
 * height and anchor {@code 4+} blocks into solid mountain rock (strictly zero floating islands), meeting
 * at a {@code Void Quartz Block} &amp; {@code Budding Void Quartz} keystone crowned and hung with crystals.</p>
 */
public class ShadedRidgeNaturalArchFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeNaturalArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 5, 6);
        if (centerY == Integer.MIN_VALUE || centerY + 12 >= level.getMaxY()) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int ax = alongX ? 1 : 0;
        int az = alongX ? 0 : 1;
        int px = -az;
        int pz = ax;

        int leftPierY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 5 * ax, centerY, cz - 5 * az, 6, 7);
        int rightPierY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 5 * ax, centerY, cz + 5 * az, 6, 7);
        if (leftPierY == Integer.MIN_VALUE || rightPierY == Integer.MIN_VALUE
                || Math.abs(leftPierY - rightPierY) > 6) {
            return false;
        }

        int archDatumY = Math.max(centerY, Math.min(leftPierY, rightPierY));
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState polBasalt = Biome21FeatureHelper.polishedBasalt(alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState blueCarpet = Biome21FeatureHelper.blueFrozenMossCarpet();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState orchid = Biome21FeatureHelper.aegisSpireOrchid();

        // u = -5..+5 (11-block grounded span) with continuous 6-connected pier -> haunch -> keystone geometry
        for (int u = -5; u <= 5; u++) {
            int absU = Math.abs(u);
            for (int w = -1; w <= 1; w++) {
                int wx = cx + u * ax + w * px;
                int wz = cz + u * az + w * pz;

                if (absU >= 3) {
                    int localGy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, archDatumY, wz, 6, 8);
                    int pierBase = (localGy == Integer.MIN_VALUE) ? (archDatumY - 3) : Math.min(localGy - 2, archDatumY - 2);
                    int pierTop = archDatumY + ((absU == 3) ? 5 : ((absU == 4) ? 4 : 2));
                    Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, pierBase - 1, wz, deepslate, basalt, 10);
                    for (int y = pierBase; y <= pierTop; y++) {
                        BlockState blk = (((u + y + w) & 1) == 0) ? basaltCol : deepslate;
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
                    }
                } else if (w == 0 || absU == 2) {
                    int spanLo = archDatumY + ((absU <= 1) ? 5 : 4);
                    int spanHi = archDatumY + ((absU <= 1) ? 6 : 5);
                    for (int y = spanLo; y <= spanHi; y++) {
                        BlockState blk;
                        if (u == 0 && w == 0 && y == spanLo) {
                            blk = buddingVoidQuartz;
                        } else if (absU <= 1 && y == spanHi) {
                            blk = (u == 0) ? voidQuartz : chisEclipse;
                        } else {
                            blk = (((u + y) & 1) == 0) ? basaltCol : polBasalt;
                        }
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
                    }
                }
            }
        }

        // Crown keystone & hanging Void Quartz crystals + moss carpet along arch spine
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx, archDatumY + 6, cz, Direction.UP, 4);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx, archDatumY + 5, cz, Direction.DOWN, 4);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor,
                cx + ax, archDatumY + 5, cz + az, Direction.DOWN, 2);

        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor,
                cx - ax, archDatumY + 7, cz - az, blueCarpet);
        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor,
                cx + ax, archDatumY + 7, cz + az, eclipseMoss);

        int underGy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                cx + 2 * px, archDatumY, cz + 2 * pz, 4, 5);
        if (underGy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor,
                    cx + 2 * px, underGy + 1, cz + 2 * pz, orchid);
        }

        return true;
    }
}
