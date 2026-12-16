package ddraig.net.entropica.worldgen.feature.biome49;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #49 Feature #6: Red-Clay Gorge Bank Shelf ({@code crimson_orchard_red_clay_gorge_shelf}).
 * Solid-backed {@code Red Clay Sand} &amp; {@code Sanguine Stone} valley shelf lined with {@code Blood-Root Succulents}.
 */
public class CrimsonOrchardRedClayGorgeShelfFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardRedClayGorgeShelfFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardRedClayGorgeShelfFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        BlockState clay = Biome49FeatureHelper.redClaySand();
        BlockState stone = Biome49FeatureHelper.sanguineStone();
        BlockState succulent = Biome49FeatureHelper.bloodRootSucculent();
        int placed = 0;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                double d = Math.hypot(dx * 0.8D, dz * 1.1D);
                if (d > 2.7D) {
                    continue;
                }
                int wx = origin.getX() + dx;
                int wz = origin.getZ() + dz;
                int localG = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, wx, gy, wz);
                if (localG == Integer.MIN_VALUE || Math.abs(localG - gy) > 2) {
                    continue;
                }
                BlockPos topPos = new BlockPos(wx, localG, wz);
                BlockState surface = (d > 2.0D && random.nextBoolean()) ? stone : clay;
                if (Biome49FeatureHelper.setSupportedClayOrTurf(level, center, topPos, surface)) {
                    placed++;
                    if (random.nextInt(5) == 0) {
                        Biome49FeatureHelper.tryPlaceOrchardPlant(level, center, topPos.above(), succulent);
                    }
                }
            }
        }
        return placed > 0;
    }
}
