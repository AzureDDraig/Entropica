package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #20 Feature #5: {@code Shattered Talus Arch / Natural Scree Bridge} ({@code 9} blocks wide).
 *
 * <p>Builds a grounded weather-carved {@code Tuff} &amp; {@code Andesite} stone arch with twin thick
 * piers rooted {@code 4+} blocks into local slope strata (strictly zero floating blocks), dusted along
 * its crest with {@code Loose Scree Slabs} and {@code Quartz Rock-Saxifrage}.</p>
 */
public class ShatteredScreeArchFeature extends Feature<NoneFeatureConfiguration> {

    public ShatteredScreeArchFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 6);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int ax = alongX ? 1 : 0;
        int az = alongX ? 0 : 1;
        int px = -az;
        int pz = ax;

        int leftPierY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 4 * ax, centerY, cz - 4 * az, 6, 6);
        int rightPierY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 4 * ax, centerY, cz + 4 * az, 6, 6);
        if (leftPierY == Integer.MIN_VALUE || rightPierY == Integer.MIN_VALUE
                || Math.abs(leftPierY - rightPierY) > 6) {
            return false;
        }

        int archDatumY = Math.max(centerY, Math.min(leftPierY, rightPierY));
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState screeSlab = Biome20FeatureHelper.reinforcedLooseScreeSlab(SlabType.BOTTOM);
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();
        BlockState bramble = Biome20FeatureHelper.shieldingBramble();

        for (int u = -4; u <= 4; u++) {
            int archY = (int) Math.round(4.2D * Math.cos(u * 0.34D));
            for (int w = -1; w <= 1; w++) {
                int wx = cx + u * ax + w * px;
                int wz = cz + u * az + w * pz;

                if (Math.abs(u) >= 3) {
                    int localGy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, archDatumY, wz, 6, 8);
                    int pierBase = (localGy == Integer.MIN_VALUE) ? (archDatumY - 3) : Math.min(localGy - 1, archDatumY - 1);
                    int pierTop = archDatumY + Math.max(2, archY + 2);
                    Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, pierBase - 1, wz, tuff, andesite, 8);
                    for (int y = pierBase; y <= pierTop; y++) {
                        BlockState blk = (((u + y + w) & 1) == 0) ? tuff : andesite;
                        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
                    }
                } else if (w == 0 || Math.abs(u) == 2) {
                    int spanLo = archDatumY + ((Math.abs(u) <= 1) ? 4 : 3);
                    int spanHi = archDatumY + ((Math.abs(u) <= 1) ? 5 : 4);
                    for (int y = spanLo; y <= spanHi; y++) {
                        BlockState blk = (((u + y) & 1) == 0) ? andesite : tuff;
                        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
                    }
                    if (w == 0 && (u == -2 || u == 0 || u == 2)) {
                        Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, spanHi + 1, wz, screeSlab);
                    }
                }
            }
        }

        Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor,
                cx - ax, archDatumY + 6, cz - az, saxifrage);
        int bgY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                cx + 2 * px, archDatumY, cz + 2 * pz, 4, 4);
        if (bgY != Integer.MIN_VALUE) {
            Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor,
                    cx + 2 * px, bgY + 1, cz + 2 * pz, bramble);
        }

        return true;
    }
}
