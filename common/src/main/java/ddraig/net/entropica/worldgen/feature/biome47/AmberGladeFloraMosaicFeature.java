package ddraig.net.entropica.worldgen.feature.biome47;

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
 * Biome #47 Feature #12: Open Walkable Glade Flora Mosaic ({@code amber_glade_flora_mosaic}, ~1/6 density).
 * Scatters {@code F1 Amber-Tear Orchid}, {@code Amber Nectar Blossom}, {@code Meadow Butter-Bell},
 * {@code Amber Sundew}, {@code Sun-Dew Clover}, short grass, and ferns cleanly on solid ground.
 */
public class AmberGladeFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeFloraMosaicFeature() {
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
        int attempts = 9;
        for (int i = 0; i < attempts; i++) {
            int x = origin.getX() + random.nextInt(9) - 4;
            int z = origin.getZ() + random.nextInt(9) - 4;
            int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            int roll = random.nextInt(100);
            BlockState plant;
            if (roll < 22) {
                plant = Biome47FeatureHelper.amberTearOrchid();
            } else if (roll < 42) {
                plant = Biome47FeatureHelper.amberNectarBlossom();
            } else if (roll < 58) {
                plant = Biome47FeatureHelper.meadowButterBell();
            } else if (roll < 68) {
                plant = Biome47FeatureHelper.amberSundew();
            } else if (roll < 78) {
                plant = Biome47FeatureHelper.sunDewClover();
            } else if (roll < 90) {
                plant = Blocks.SHORT_GRASS.defaultBlockState();
            } else {
                plant = Blocks.FERN.defaultBlockState();
            }
            if (Biome47FeatureHelper.tryPlaceGladePlant(level, center, new BlockPos(x, gy + 1, z), plant)) {
                placed++;
            }
        }
        return placed > 0;
    }
}
