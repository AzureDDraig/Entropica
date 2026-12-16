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
 * Biome #49 Feature #5: Red-Algae Sanguine Stone Boulder ({@code crimson_orchard_red_algae_boulder}).
 * Dark oxblood {@code Sanguine Stone} outcrop encrusted on top with {@code Red Algae} and skirted by {@code Sinew-Blade Turf Slabs}.
 */
public class CrimsonOrchardRedAlgaeBoulderFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardRedAlgaeBoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardRedAlgaeBoulderFeature() {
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

        BlockState stone = Biome49FeatureHelper.sanguineStone();
        BlockState algae = Biome49FeatureHelper.redAlgae(false);
        BlockState slab = Biome49FeatureHelper.sinewBladeTurfSlab();
        boolean placedAny = false;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 2.2D) {
                    continue;
                }
                int wx = origin.getX() + dx;
                int wz = origin.getZ() + dz;
                int localG = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, wx, gy, wz);
                if (localG == Integer.MIN_VALUE || Math.abs(localG - gy) > 2) {
                    continue;
                }
                int h = (d < 0.95D) ? 2 : (d < 1.65D ? 1 : 0);
                if (h == 0) {
                    if (random.nextBoolean() && Biome49FeatureHelper.isOrchardFloraOrAir(level.getBlockState(new BlockPos(wx, localG + 1, wz)))) {
                        Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, localG + 1, wz), slab);
                    }
                    continue;
                }
                for (int dy = 0; dy <= h; dy++) {
                    Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(wx, localG + dy, wz), stone);
                    placedAny = true;
                }
                BlockPos topAbove = new BlockPos(wx, localG + h + 1, wz);
                if (random.nextInt(3) < 2 && level.getBlockState(topAbove).isAir() && algae.canSurvive(level, topAbove)) {
                    Biome49FeatureHelper.setBlockSafe(level, center, topAbove, algae);
                }
            }
        }
        return placedAny;
    }
}
