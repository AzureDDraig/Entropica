package ddraig.net.entropica.worldgen.feature.biome47;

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
 * Biome #47 Feature #6: Flush Vitae Spring-Stone &amp; Overgrown Aureate Calcite Shelf ({@code amber_glade_spring_travertine_shelf}).
 */
public class AmberGladeSpringTravertineShelfFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeSpringTravertineShelfFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeSpringTravertineShelfFeature() {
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
        int rad = 2 + random.nextInt(2);
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (dx * dx + dz * dz > rad * rad + 1) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }
                BlockState st = (dx * dx + dz * dz <= 2)
                        ? Biome47FeatureHelper.vitaeSpringStone()
                        : (random.nextBoolean() ? Biome47FeatureHelper.overgrownAureateCalcite() : Biome47FeatureHelper.vitaeMoss());
                if (Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(x, gy, z), st)) {
                    placed++;
                }
            }
        }
        return placed > 0;
    }
}
