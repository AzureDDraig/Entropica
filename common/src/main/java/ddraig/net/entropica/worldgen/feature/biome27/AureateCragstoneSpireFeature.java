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
 * Biome #27 Natural Feature #3: Aureate Cragstone Spire ({@code luminous_crags_aureate_cragstone_spire}).
 * Needle-sharp pale-gold glowing {@code Aureate Calcite}, {@code Calcite}, and {@code Aegis-Plated Stone}
 * summit spires rising from high mountain ridges and crag shoulders (0 bricks!).
 */
public class AureateCragstoneSpireFeature extends Feature<NoneFeatureConfiguration> {

    public AureateCragstoneSpireFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (gy == Integer.MIN_VALUE || gy < 118) {
            return false;
        }

        int height = 9 + random.nextInt(8); // 9..16 blocks tall
        double leanX = (random.nextDouble() - 0.5D) * 0.24D;
        double leanZ = (random.nextDouble() - 0.5D) * 0.24D;

        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aegisStone = Biome27FeatureHelper.aegisPlatedStone();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();

        // Anchor natural root buttresses down into the slope so spire never floats on steep crags
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 2.35D) {
                    continue;
                }
                int bgy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, gy, cz + dz, 4, 8);
                int topRootY = (bgy == Integer.MIN_VALUE) ? gy - 1 : Math.max(bgy, gy - 1);
                BlockState cap = dist < 1.2D ? aureate : (random.nextBoolean() ? aegisStone : calcite);
                Biome27FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, cx + dx, topRootY, cz + dz, aegisStone, cap, 6);
            }
        }

        // Tapered spire shaft up to needle-sharp tip
        for (int h = 0; h < height; h++) {
            double progress = (double) h / (double) height;
            double radius = (1.0D - progress) * 2.15D;
            int sx = cx + Mth.floor(leanX * h);
            int sz = cz + Mth.floor(leanZ * h);
            int sy = gy + h;

            int rCeil = Mth.ceil(radius);
            for (int dx = -rCeil; dx <= rCeil; dx++) {
                for (int dz = -rCeil; dz <= rCeil; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > radius + 0.15D) {
                        continue;
                    }
                    BlockState block;
                    if (progress > 0.68D) {
                        block = (h == height - 1 || random.nextFloat() < 0.72F) ? aureate : calcite;
                    } else if (progress > 0.32D) {
                        float roll = random.nextFloat();
                        block = roll < 0.45F ? aureate : (roll < 0.80F ? calcite : aegisStone);
                    } else {
                        float roll = random.nextFloat();
                        block = roll < 0.42F ? aegisStone : (roll < 0.76F ? calcite : (roll < 0.90F ? aureate : diorite));
                    }
                    Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx + dx, sy, sz + dz, block);
                }
            }
        }

        // Occasional Gold-Veined Aegis Cluster glinting near the spire crown
        int tipX = cx + Mth.floor(leanX * (height - 1));
        int tipZ = cz + Mth.floor(leanZ * (height - 1));
        int tipY = gy + height - 1;
        if (random.nextFloat() < 0.65F) {
            Biome27FeatureHelper.tryPlaceCluster(level, centerChunk, cursor, tipX, tipY + 1, tipZ, Direction.UP);
        }
        return true;
    }
}
