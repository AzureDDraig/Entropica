package ddraig.net.entropica.worldgen.feature.biome19;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
 * Biome #19 Feature #7: {@code Hillside-Anchored Whaleback Ledge & Lynx Root Hollow}.
 *
 * <p>Welds a glacier-smoothed {@code Tuff} &amp; {@code Mossy Cobblestone} whaleback rock brow
 * solidly into a real hillside slope (verified uphill terrain + grounded side buttresses — strictly
 * ZERO floating islands!), forming a sheltered {@code silver_needle_carpet}-lined Lynx den hollow.</p>
 */
public class BorealWhalebackLedgeFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] CARDINAL_DIRS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };

    public BorealWhalebackLedgeFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int frontY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (frontY == Integer.MIN_VALUE) {
            return false;
        }

        // Locate a genuine hillside direction where terrain rises >= 2 blocks behind (-dir)
        int startIdx = random.nextInt(4);
        int dirX = 0;
        int dirZ = 0;
        boolean foundSlope = false;

        for (int i = 0; i < 4; i++) {
            int[] d = CARDINAL_DIRS[(startIdx + i) & 3];
            int backX = cx - d[0] * 4;
            int backZ = cz - d[1] * 4;
            int backY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, backX, frontY + 4, backZ, 4, 2);
            int downX = cx + d[0] * 3;
            int downZ = cz + d[1] * 3;
            int downY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, downX, frontY + 1, downZ, 2, 4);

            if (backY != Integer.MIN_VALUE && downY != Integer.MIN_VALUE
                    && (backY - downY >= 2) && (backY - downY <= 6)) {
                dirX = d[0];
                dirZ = d[1];
                frontY = downY;
                foundSlope = true;
                break;
            }
        }
        if (!foundSlope) {
            return false;
        }

        int perpX = -dirZ;
        int perpZ = dirX;

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState blueMoss = Biome19FeatureHelper.blueFrozenMoss();
        BlockState needleCarpet = Biome19FeatureHelper.silverNeedleCarpet();
        BlockState snow = Biome19FeatureHelper.snowLayers(1);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Solid uphill rock anchor (-4..-1) welded down to real groundY - 2
        for (int u = -4; u <= -1; u++) {
            for (int w = -3; w <= 3; w++) {
                int wx = cx + dirX * u + perpX * w;
                int wz = cz + dirZ * u + perpZ * w;
                for (int dy = -2; dy <= 4; dy++) {
                    BlockState st = (dy == 4)
                            ? (((u + w) & 1) == 0 ? moss : blueMoss)
                            : (dy >= 2 && ((u + w) & 1) == 0 ? mossyCobble : tuff);
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY + dy, wz, st);
                }
            }
        }

        // 2. Grounded side rock buttresses (w = -3 and w = +3, u = 0..2) anchored down to frontY - 2
        for (int wSide : new int[]{-3, 3}) {
            for (int u = 0; u <= 2; u++) {
                int wx = cx + dirX * u + perpX * wSide;
                int wz = cz + dirZ * u + perpZ * wSide;
                for (int dy = -2; dy <= 3; dy++) {
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY + dy, wz,
                            dy == 3 ? mossyCobble : tuff);
                }
            }
        }

        // 3. Overhanging whaleback rock brow (u = 0..2, w = -2..2, dy = 3..4) + sheltered Lynx den floor below!
        for (int u = 0; u <= 2; u++) {
            for (int w = -2; w <= 2; w++) {
                int wx = cx + dirX * u + perpX * w;
                int wz = cz + dirZ * u + perpZ * w;

                // Grounded den floor
                Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY - 1, wz, tuff);
                Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY, wz, moss);

                // Dry 2-block den interior (dy = 1..2) lined with pure pine-needles layer!
                Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY + 1, wz, air);
                Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY + 2, wz, air);
                Biome19FeatureHelper.tryPlaceCarpetOrSnow(level, centerChunk, cursor, wx, frontY, wz, needleCarpet);

                // Whaleback roof slab (dy = 3..4)
                if (Math.hypot(u * 0.9D, w * 0.85D) <= 2.65D) {
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY + 3, wz,
                            u == 2 ? mossyCobble : tuff);
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, frontY + 4, wz,
                            ((u + w) & 1) == 0 ? moss : blueMoss);
                    if (u <= 1 && ((u + w) & 1) == 0) {
                        Biome19FeatureHelper.tryPlaceCarpetOrSnow(level, centerChunk, cursor, wx, frontY + 4, wz, snow);
                    }
                }
            }
        }

        return true;
    }
}
