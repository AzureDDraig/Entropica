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
 * Biome #49 Feature #10: Sinew-Blade Turf &amp; Crimson Ridge Moss Knoll ({@code crimson_orchard_crimson_moss_knoll}).
 */
public class CrimsonOrchardCrimsonMossKnollFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardCrimsonMossKnollFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardCrimsonMossKnollFeature() {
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

        BlockState turf = Biome49FeatureHelper.sinewBladeTurf();
        BlockState slab = Biome49FeatureHelper.sinewBladeTurfSlab();
        BlockState moss = Biome49FeatureHelper.crimsonRidgeMoss();
        int placed = 0;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 2.35D) {
                    continue;
                }
                int wx = origin.getX() + dx;
                int wz = origin.getZ() + dz;
                int localG = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, wx, gy, wz);
                if (localG == Integer.MIN_VALUE || Math.abs(localG - gy) > 1) {
                    continue;
                }
                BlockPos groundPos = new BlockPos(wx, localG, wz);
                if (d < 1.2D) {
                    Biome49FeatureHelper.setBlockSafe(level, center, groundPos, random.nextInt(3) == 0 ? moss : turf);
                    if (random.nextInt(3) == 0) {
                        Biome49FeatureHelper.tryPlaceOrchardPlant(level, center, groundPos.above(),
                                random.nextBoolean() ? Biome49FeatureHelper.sanguineChaliceBloom() : Biome49FeatureHelper.crimsonVeinFern());
                    }
                    placed++;
                } else if (random.nextBoolean() && Biome49FeatureHelper.isOrchardFloraOrAir(level.getBlockState(groundPos.above()))) {
                    Biome49FeatureHelper.setBlockSafe(level, center, groundPos.above(), slab);
                    placed++;
                }
            }
        }
        return placed > 0;
    }
}
