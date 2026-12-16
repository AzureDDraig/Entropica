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
 * Biome #49 Feature #2: Great Blood-Root Iron-Oak ({@code crimson_orchard_great_blood_oak}).
 * Strict ground-only anti-stacking gnarled crimson oak tree with flared buttress roots and shelf fungi.
 */
public class CrimsonOrchardGreatBloodOakFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardGreatBloodOakFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardGreatBloodOakFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        int height = 7 + random.nextInt(4); // 7..10m tall
        return Biome49FeatureHelper.placeBloodRootIronOakTree(level, center, random, origin, height, true);
    }
}
