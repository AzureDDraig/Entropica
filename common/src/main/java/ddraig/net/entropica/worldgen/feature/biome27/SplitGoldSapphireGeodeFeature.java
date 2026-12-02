package ddraig.net.entropica.worldgen.feature.biome27;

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
 * Biome #27 Natural Feature #11: Split Gold-Sapphire Geode ({@code luminous_crags_split_gold_sapphire_geode}).
 * Open cliffside and crag-shelf geode pockets with a rough {@code Tuff} outer rind, {@code Calcite}
 * and {@code Aureate Calcite} middle shell, and a faceted {@code Gold-Veined Aegis Crystal} +
 * directional {@code Gold-Veined Aegis Cluster} inner cavity (0 bricks!).
 */
public class SplitGoldSapphireGeodeFeature extends Feature<NoneFeatureConfiguration> {

    public SplitGoldSapphireGeodeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, origin.getY(), cz, 8, 10);
        if (gy == Integer.MIN_VALUE || gy < 100) {
            return false;
        }

        int centerY = gy + 1;
        Direction openDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int radius = 3;

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState crystal = Biome27FeatureHelper.goldVeinedAegisCrystal();
        BlockState sapphireOre = Biome27FeatureHelper.kintsugiSapphireOre();

        // Ground underneath the split geode pocket
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= radius * radius) {
                    Biome27FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, cx + dx, gy - 1, cz + dz, tuff, tuff, 5);
                }
            }
        }

        // Build concentric geode layers with a cleaved open front facing openDir + upward cleft
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -2; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > radius + 0.35D) {
                        continue;
                    }

                    int dotOpen = dx * openDir.getStepX() + dz * openDir.getStepZ();
                    boolean inFrontMouth = (dotOpen >= 1 && dy >= -1) || (dotOpen >= 0 && dy >= 2);

                    int x = cx + dx;
                    int y = centerY + dy;
                    int z = cz + dz;

                    if (dist <= 1.35D || inFrontMouth) {
                        // Hollow crystal mouth
                        Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, y, z, Blocks.AIR.defaultBlockState());
                    } else if (dist <= 2.15D) {
                        // Inner crystal wall (rare Kintsugi Sapphire Ore heart at high mountaintop elevations!)
                        BlockState inner = (y >= 134 && random.nextFloat() < 0.08F) ? sapphireOre : crystal;
                        Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, y, z, inner);
                    } else if (dist <= 2.75D) {
                        // Middle Calcite & Aureate Calcite shell
                        Biome27FeatureHelper.safeSetBlock(
                                level, centerChunk, cursor, x, y, z,
                                random.nextFloat() < 0.42F ? aureate : calcite);
                    } else {
                        // Outer rough Tuff rind
                        Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, y, z, tuff);
                    }
                }
            }
        }

        // Grow inward-pointing Gold-Veined Aegis Clusters inside the split cavity
        int innerR = Mth.ceil(2.15D);
        for (int dx = -innerR; dx <= innerR; dx++) {
            for (int dy = -1; dy <= innerR; dy++) {
                for (int dz = -innerR; dz <= innerR; dz++) {
                    int x = cx + dx;
                    int y = centerY + dy;
                    int z = cz + dz;
                    if (!Biome27FeatureHelper.isWithinWriteWindow(centerChunk, x, z)) {
                        continue;
                    }
                    cursor.set(x, y, z);
                    if (!level.getBlockState(cursor).is(crystal.getBlock())) {
                        continue;
                    }
                    for (Direction inward : Direction.values()) {
                        int ax = x + inward.getStepX();
                        int ay = y + inward.getStepY();
                        int az = z + inward.getStepZ();
                        double centerDist = Math.sqrt((ax - cx) * (ax - cx) + (ay - centerY) * (ay - centerY) + (az - cz) * (az - cz));
                        if (centerDist <= 1.65D && random.nextFloat() < 0.48F) {
                            Biome27FeatureHelper.tryPlaceCluster(level, centerChunk, cursor, ax, ay, az, inward);
                        }
                    }
                }
            }
        }

        return true;
    }
}
