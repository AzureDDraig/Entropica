package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * Biome #20 Feature #6: {@code Slope-Welded Stepped Quartz-Dike Overhang & Tortoise Ledge}.
 *
 * <p>Welds an {@code Andesite} &amp; {@code Tuff} crag rib {@code 5} blocks into an existing hillside
 * slope (zero floating blocks!), cross-cut by a diagonal {@code Quartz Block} &amp;
 * {@code entropica:aegis_quartz_block} mineral dike that forms a sheltered dry grazing hollow.</p>
 */
public class SteppedQuartzDikeLedgeFeature extends Feature<NoneFeatureConfiguration> {

    public SteppedQuartzDikeLedgeFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        // Detect uphill direction so the back wall welds directly into real rising slope!
        Direction bestOut = null;
        int bestSlope = 1;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int backY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                    cx - dir.getStepX() * 4, centerY, cz - dir.getStepZ() * 4, 8, 6);
            int frontY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                    cx + dir.getStepX() * 3, centerY, cz + dir.getStepZ() * 3, 6, 8);
            if (backY != Integer.MIN_VALUE && frontY != Integer.MIN_VALUE) {
                int delta = backY - frontY;
                if (delta >= bestSlope) {
                    bestSlope = delta;
                    bestOut = dir;
                }
            }
        }
        if (bestOut == null) {
            bestOut = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        }

        int fx = bestOut.getStepX();
        int fz = bestOut.getStepZ();
        int rx = -fz;
        int rz = fx;

        int floorY = centerY;
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState quartzBlock = Blocks.QUARTZ_BLOCK.defaultBlockState();
        BlockState aegisQuartz = Biome20FeatureHelper.aegisQuartzBlock();
        BlockState aegisCluster = Biome20FeatureHelper.aegisQuartzCluster(Direction.UP);
        BlockState screeSlab = Biome20FeatureHelper.reinforcedLooseScreeSlab(SlabType.BOTTOM);
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();
        BlockState bramble = Biome20FeatureHelper.shieldingBramble();

        // 1. Slope-welded back wall (u = -4..-1) + sheltered scree floor (u = 0..3)
        for (int u = -4; u <= 3; u++) {
            for (int v = -3; v <= 3; v++) {
                int wx = cx + u * fx + v * rx;
                int wz = cz + u * fz + v * rz;
                Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, floorY - 1, wz, tuff, andesite, 7);

                if (u <= -1) {
                    int topDy = (u <= -3) ? 5 : 4;
                    for (int dy = 0; dy <= topDy; dy++) {
                        boolean isDike = Math.abs((dy - 2.0D) - v * 0.45D) < 0.78D;
                        BlockState blk = isDike
                                ? (Math.floorMod(u + v, 3) == 0 ? aegisQuartz : quartzBlock)
                                : ((((u + dy + v) & 1) == 0) ? andesite : tuff);
                        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + dy, wz, blk);
                    }
                } else {
                    BlockState floorBlk = (((u + v) & 1) == 0) ? coarseGravel : coarseDirt;
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, floorY, wz, floorBlk);
                    // Clear 3-block shelter hollow under brow
                    for (int dy = 1; dy <= 3; dy++) {
                        if (Math.abs(v) <= 2 && u <= 2) {
                            Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + dy, wz, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
        }

        // 2. Side buttresses (v = -3, +3 for u = 0..1) + cantilevered quartz-veined rock brow (dy = 4)
        for (int vSide : new int[]{-3, 3}) {
            for (int u = 0; u <= 1; u++) {
                int wx = cx + u * fx + vSide * rx;
                int wz = cz + u * fz + vSide * rz;
                for (int dy = 1; dy <= 3; dy++) {
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + dy, wz, tuff);
                }
            }
        }

        for (int u = 0; u <= 2; u++) {
            for (int v = -3; v <= 3; v++) {
                if (Math.hypot(u * 0.9D, v * 0.85D) <= 3.1D) {
                    int wx = cx + u * fx + v * rx;
                    int wz = cz + u * fz + v * rz;
                    BlockState brow = (Math.abs(v) <= 1) ? quartzBlock : andesite;
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, floorY + 4, wz, brow);
                    if (u <= 1 && !(u == 0 && v == 0)) {
                        Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, floorY + 5, wz, screeSlab);
                    }
                }
            }
        }

        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, floorY + 5, cz, aegisCluster);
        Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor,
                cx + 2 * fx + 2 * rx, floorY + 1, cz + 2 * fz + 2 * rz, saxifrage);
        Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor,
                cx + 3 * fx - 2 * rx, floorY + 1, cz + 3 * fz - 2 * rz, bramble);

        return true;
    }
}
