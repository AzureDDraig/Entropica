package ddraig.net.entropica.worldgen.feature.biome36;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;

/**
 * Biome #36 Feature #12: Abyssal Chasm Flora Mosaic ({@code cold_abyssal_chasm_flora_mosaic}).
 * Places a sparse, breathable cavern-floor mosaic (5-7 direct placements) of {@code abyssal_chasm_moss},
 * {@code abyssal_lichen}, {@code hadal_bell_anemone}, {@code rime_cap_mushroom}, and {@code silver_star_fern}.
 */
public class AbyssalChasmFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public AbyssalChasmFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int attempts = 5 + random.nextInt(3); // 5..7 modest direct attempts
        int placed = 0;

        for (int i = 0; i < attempts; i++) {
            int fx = (i == 0) ? ox : (ox + random.nextInt(9) - 4);
            int fz = (i == 0) ? oz : (oz + random.nextInt(9) - 4);
            int fy = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor, fx, origin.getY(), fz, 6, 8);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }

            cursor.set(fx, fy + 1, fz);
            BlockState above = level.getBlockState(cursor);
            boolean inWater = above.is(Blocks.WATER) || above.getFluidState().is(Fluids.WATER);

            if (inWater) {
                if ((i & 1) == 0) {
                    if (Biome36FeatureHelper.tryPlaceAnemoneDirect(level, center, cursor, fx, fy + 1, fz, true)) {
                        placed++;
                    }
                } else {
                    if (Biome36FeatureHelper.tryPlaceLichenDirect(level, center, cursor, fx, fy + 1, fz, Direction.DOWN, true)) {
                        placed++;
                    }
                }
                continue;
            }

            int choice = (i + random.nextInt(5)) % 5;
            switch (choice) {
                case 0 -> {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, fx, fy, fz, Biome36FeatureHelper.abyssalChasmMoss());
                    placed++;
                }
                case 1 -> {
                    if (Biome36FeatureHelper.tryPlaceLichenDirect(level, center, cursor, fx, fy + 1, fz, Direction.DOWN, false)) {
                        placed++;
                    }
                }
                case 2 -> {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, fx, fy, fz, Biome36FeatureHelper.abyssalChasmMoss());
                    if (Biome36FeatureHelper.tryPlaceAnemoneDirect(level, center, cursor, fx, fy + 1, fz, false)) {
                        placed++;
                    } else {
                        placed++;
                    }
                }
                case 3 -> {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, fx, fy, fz, Biome36FeatureHelper.abyssalChasmMoss());
                    if (Biome36FeatureHelper.tryPlaceCaveFloraDirect(level, center, cursor, fx, fy + 1, fz, "rime_cap_mushroom")) {
                        placed++;
                    } else {
                        placed++;
                    }
                }
                default -> {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, fx, fy, fz, Biome36FeatureHelper.abyssalChasmMoss());
                    if (Biome36FeatureHelper.tryPlaceCaveFloraDirect(level, center, cursor, fx, fy + 1, fz, "silver_star_fern")) {
                        placed++;
                    } else {
                        placed++;
                    }
                }
            }
        }
        return placed > 0;
    }
}
