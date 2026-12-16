package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #50 Feature #6: Larger Sunken {@code Astral Marble} Boulders ({@code astral_grove_large_marble_boulder}).
 * <p>
 * Places {@code 5x4x5} to {@code 8x6x7} erratic outcrops of {@code Astral Marble} veined with
 * {@code Runed Astral Marble} and {@code Budding Astral Marble}, sunken {@code 2} blocks into the
 * starlit turf ({@code 0} floating boulders!) and skirted by {@code Auroral Feather-Moss} &amp; {@code Vitae Moss}.
 */
public class AstralGroveLargeMarbleBoulderFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveLargeMarbleBoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveLargeMarbleBoulderFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        int gy = Biome50FeatureHelper.findGroveGroundY(level, origin.getX(), origin.getZ());
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        double rx = 2.6D + random.nextDouble() * 1.4D; // diameter 5.2 .. 8.0
        double ry = 2.1D + random.nextDouble() * 1.0D; // height 4.2 .. 6.2
        double rz = 2.5D + random.nextDouble() * 1.2D; // diameter 5.0 .. 7.4

        // Verify surrounding ground isn't a sheer cliff so the boulder never overhangs air
        int minGroundY = gy;
        for (int sx : new int[]{-2, 2}) {
            for (int sz : new int[]{-2, 2}) {
                int cy = Biome50FeatureHelper.findGroveGroundY(level, origin.getX() + sx, origin.getZ() + sz);
                if (cy == Integer.MIN_VALUE || Math.abs(cy - gy) > 3) {
                    return false;
                }
                minGroundY = Math.min(minGroundY, cy);
            }
        }

        BlockPos boulderCenter = new BlockPos(origin.getX(), minGroundY + 1, origin.getZ());
        double yaw = random.nextDouble() * Math.PI;
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);

        BlockState marble = Biome50FeatureHelper.astralMarble();
        BlockState runed = Biome50FeatureHelper.runedAstralMarble();
        BlockState budding = Biome50FeatureHelper.buddingAstralMarble();
        int placed = 0;

        int maxH = (int) Math.ceil(Math.max(rx, rz)) + 1;
        int maxV = (int) Math.ceil(ry) + 1;

        for (int dx = -maxH; dx <= maxH; dx++) {
            for (int dz = -maxH; dz <= maxH; dz++) {
                double lx = (dx * cos - dz * sin) / rx;
                double lz = (dx * sin + dz * cos) / rz;
                boolean columnHasBoulder = false;

                for (int dy = -2; dy <= maxV; dy++) {
                    double ly = dy / ry;
                    double warp = 0.08D * Math.sin(dx * 0.9D + dy * 0.7D) + 0.07D * Math.cos(dz * 0.85D - dy * 0.6D);
                    if (lx * lx + ly * ly + lz * lz + warp <= 1.0D) {
                        BlockPos p = boulderCenter.offset(dx, dy, dz);
                        int roll = random.nextInt(100);
                        BlockState st = roll < 10 ? budding : (roll < 24 ? runed : marble);
                        if (Biome50FeatureHelper.safeSetBlock(level, center, p, st)) {
                            placed++;
                            columnHasBoulder = true;
                        }
                    }
                }

                // Ground every column down into the soil so zero blocks ever overhang slopes!
                if (columnHasBoulder) {
                    int wx = boulderCenter.getX() + dx;
                    int wz = boulderCenter.getZ() + dz;
                    for (int fy = boulderCenter.getY() - 2; fy >= minGroundY - 3; fy--) {
                        BlockPos below = new BlockPos(wx, fy, wz);
                        if (level.getBlockState(below).blocksMotion()) {
                            break;
                        }
                        Biome50FeatureHelper.safeSetBlock(level, center, below, marble);
                    }
                    // Crown moss cap & occasional Stardust Crystal bud on upper boulder shoulders
                    for (int ty = boulderCenter.getY() + maxV; ty >= boulderCenter.getY(); ty--) {
                        BlockPos check = new BlockPos(wx, ty, wz);
                        if (level.getBlockState(check).is(marble.getBlock()) || level.getBlockState(check).is(runed.getBlock())) {
                            if (level.getBlockState(check.above()).isAir()) {
                                if (random.nextInt(4) == 0) {
                                    Biome50FeatureHelper.safeSetBlock(level, center, check,
                                            random.nextBoolean() ? Biome50FeatureHelper.auroralFeatherMoss() : Biome50FeatureHelper.vitaeMoss());
                                } else if (random.nextInt(14) == 0) {
                                    Biome50FeatureHelper.safeSetBlock(level, center, check.above(),
                                            Biome50FeatureHelper.directionalCluster("stardust_crystal_cluster", Direction.UP));
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }

        return placed > 0;
    }
}
