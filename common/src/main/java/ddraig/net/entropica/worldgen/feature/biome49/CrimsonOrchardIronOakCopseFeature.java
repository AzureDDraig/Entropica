package ddraig.net.entropica.worldgen.feature.biome49;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #49 Feature #3: Blood-Root Iron-Oak Orchard Copse ({@code crimson_orchard_iron_oak_copse}).
 * Places 2-3 spaced mid-sized crimson orchard oaks strictly on natural ground with zero stacking.
 */
public class CrimsonOrchardIronOakCopseFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardIronOakCopseFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardIronOakCopseFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int placed = 0;
        int[][] offsets = {{0, 0}, {5, -3}, {-4, 4}};
        for (int[] off : offsets) {
            int tx = origin.getX() + off[0];
            int tz = origin.getZ() + off[1];
            int gy = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, tx, origin.getY(), tz);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            BlockPos base = new BlockPos(tx, gy + 1, tz);
            if (Biome49FeatureHelper.placeBloodRootIronOakTree(level, center, random, base, 5 + random.nextInt(3), false)) {
                placed++;
            }
        }
        return placed > 0;
    }
}
