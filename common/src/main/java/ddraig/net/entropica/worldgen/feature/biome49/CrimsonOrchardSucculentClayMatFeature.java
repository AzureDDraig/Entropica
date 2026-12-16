package ddraig.net.entropica.worldgen.feature.biome49;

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
 * Biome #49 Feature #11: Blood-Root Succulent Clay Mat ({@code crimson_orchard_succulent_clay_mat}).
 */
public class CrimsonOrchardSucculentClayMatFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardSucculentClayMatFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardSucculentClayMatFeature() {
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
        BlockState succulent = Biome49FeatureHelper.bloodRootSucculent();
        BlockState bramble = Biome49FeatureHelper.bloodTendrilBramble(Direction.UP);
        int placed = 0;

        for (int i = 0; i < 9; i++) {
            int wx = origin.getX() + random.nextInt(5) - 2;
            int wz = origin.getZ() + random.nextInt(5) - 2;
            int localG = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, wx, gy, wz);
            if (localG == Integer.MIN_VALUE || Math.abs(localG - gy) > 2) {
                continue;
            }
            BlockPos top = new BlockPos(wx, localG, wz);
            if (Biome49FeatureHelper.setSupportedClayOrTurf(level, center, top, clay)) {
                if (random.nextInt(3) < 2) {
                    Biome49FeatureHelper.tryPlaceOrchardPlant(level, center, top.above(),
                            random.nextInt(5) == 0 ? bramble : succulent);
                }
                placed++;
            }
        }
        return placed > 0;
    }
}
