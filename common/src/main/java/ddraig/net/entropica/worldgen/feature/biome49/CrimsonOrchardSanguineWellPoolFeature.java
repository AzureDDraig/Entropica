package ddraig.net.entropica.worldgen.feature.biome49;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #49 Feature #4: Canonical Sanguine Well Pool ({@code crimson_orchard_sanguine_well_pool}).
 * Watertight {@code Sanguine Stone} &amp; {@code Red Clay Sand} spring basin filled with harmless red-tinted
 * {@link Blocks#WATER}, crowned with floating {@code Sanguine Lilies} and {@code Red Algae} stone rims.
 */
public class CrimsonOrchardSanguineWellPoolFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardSanguineWellPoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardSanguineWellPoolFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int rad = 2 + random.nextInt(2); // 2..3 radius
        int minG = Integer.MAX_VALUE;
        int maxG = Integer.MIN_VALUE;
        for (int dx = -rad - 1; dx <= rad + 1; dx++) {
            for (int dz = -rad - 1; dz <= rad + 1; dz++) {
                int gy = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, origin.getX() + dx, origin.getY(), origin.getZ() + dz);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minG = Math.min(minG, gy);
                maxG = Math.max(maxG, gy);
            }
        }
        if (maxG - minG > 2) {
            return false;
        }

        int waterY = minG;
        BlockState sanguineStone = Biome49FeatureHelper.sanguineStone();
        BlockState redClay = Biome49FeatureHelper.redClaySand();
        BlockState lily = Biome49FeatureHelper.sanguineLily();
        BlockState algae = Biome49FeatureHelper.redAlgae(false);

        for (int dx = -rad - 1; dx <= rad + 1; dx++) {
            for (int dz = -rad - 1; dz <= rad + 1; dz++) {
                double d = Math.hypot(dx, dz);
                int wx = origin.getX() + dx;
                int wz = origin.getZ() + dz;
                if (d <= rad - 0.35D) {
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY - 2, wz), sanguineStone);
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY - 1, wz),
                            random.nextBoolean() ? sanguineStone : redClay);
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY, wz), Blocks.WATER.defaultBlockState());
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY + 1, wz), Blocks.AIR.defaultBlockState());
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY + 2, wz), Blocks.AIR.defaultBlockState());
                    if (random.nextInt(5) < 2) {
                        BlockPos lilyPos = new BlockPos(wx, waterY + 1, wz);
                        if (lily.canSurvive(level, lilyPos)) {
                            Biome49FeatureHelper.setBlockSafe(level, center, lilyPos, lily);
                        }
                    }
                } else if (d <= rad + 0.85D) {
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY - 1, wz), sanguineStone);
                    BlockState rim = (random.nextInt(3) == 0) ? redClay : sanguineStone;
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY, wz), rim);
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, waterY + 1, wz), Blocks.AIR.defaultBlockState());
                    if (rim == sanguineStone && random.nextInt(3) == 0) {
                        BlockPos algaePos = new BlockPos(wx, waterY + 1, wz);
                        if (algae.canSurvive(level, algaePos)) {
                            Biome49FeatureHelper.setBlockSafe(level, center, algaePos, algae);
                        }
                    } else if (rim == redClay && random.nextInt(4) == 0) {
                        Biome49FeatureHelper.tryPlaceOrchardPlant(level, center, new BlockPos(wx, waterY + 1, wz),
                                Biome49FeatureHelper.bloodRootSucculent());
                    }
                }
            }
        }
        return true;
    }
}
