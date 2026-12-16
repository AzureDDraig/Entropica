package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #47 Feature #11: Flush Vitae-Moss &amp; Overgrown Stone Patch ({@code amber_glade_vitae_moss_carpet}).
 */
public class AmberGladeVitaeMossCarpetFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeVitaeMossCarpetFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeVitaeMossCarpetFeature() {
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
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5 || random.nextInt(4) == 0) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
                if (gy != Integer.MIN_VALUE) {
                    if (Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(x, gy, z),
                            random.nextInt(4) == 0 ? Biome47FeatureHelper.overgrownStone() : Biome47FeatureHelper.vitaeMoss())) {
                        placed++;
                    }
                }
            }
        }
        return placed > 0;
    }
}
