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
 * Biome #47 Feature #10: Vitae-Moss &amp; Amber-Tear Orchid Blossom Ring ({@code amber_glade_nectar_fairy_ring}).
 */
public class AmberGladeNectarFairyRingFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeNectarFairyRingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeNectarFairyRingFeature() {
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
                int d2 = dx * dx + dz * dz;
                if (d2 < 2 || d2 > 6) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }
                Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(x, gy, z), Biome47FeatureHelper.vitaeMoss());
                if (random.nextInt(100) < 65) {
                    BlockState fl = switch (random.nextInt(3)) {
                        case 0 -> Biome47FeatureHelper.amberTearOrchid();
                        case 1 -> Biome47FeatureHelper.amberNectarBlossom();
                        default -> Biome47FeatureHelper.meadowButterBell();
                    };
                    if (Biome47FeatureHelper.tryPlaceGladePlant(level, center, new BlockPos(x, gy + 1, z), fl)) {
                        placed++;
                    }
                }
            }
        }
        return placed > 0;
    }
}
