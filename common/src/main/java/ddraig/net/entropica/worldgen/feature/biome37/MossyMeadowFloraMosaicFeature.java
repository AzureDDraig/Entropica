package ddraig.net.entropica.worldgen.feature.biome37;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Biome #37 Feature #12: Mossy Meadow Flora Mosaic ({@code mossy_meadow_flora_mosaic}).
 * Scatters a sparse, walkable meadow wildflower and clover mosaic ({@link Biome37FeatureHelper#sparseGarnishPass}
 * across 14-18 sample offsets, guaranteeing at least 2 placements) of {@code sun_dew_clover},
 * {@code meadow_butter_bell}, {@code auroral_buttercup}, {@code vitae_orchid}, and {@code shimmerpetal}
 * on valid grass, moss, and {@code overgrown_stone} ground.
 */
public class MossyMeadowFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] MEADOW_FLORA = {
            "sun_dew_clover",
            "sun_dew_clover",
            "meadow_butter_bell",
            "auroral_buttercup",
            "vitae_orchid",
            "shimmerpetal"
    };

    public MossyMeadowFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
        boolean headless = Biome37FeatureHelper.isHeadlessTestLevel(level);

        int sampleCount = 14 + random.nextInt(5); // 14..18 sample offsets
        Set<Long> visited = new HashSet<>();
        List<int[]> fallbackSpots = new ArrayList<>();
        int placed = 0;

        for (int i = 0; i < sampleCount; i++) {
            int fx;
            int fz;
            if (i == 0) {
                fx = ox;
                fz = oz;
            } else if (i == 1) {
                fx = ox + 2;
                fz = oz - 1;
            } else {
                fx = ox + random.nextInt(11) - 5;
                fz = oz + random.nextInt(11) - 5;
            }

            long key = (((long) fx) << 32) ^ (fz & 0xFFFFFFFFL);
            if (!visited.add(key)) {
                continue;
            }

            int fy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, fx, origin.getY(), fz, 4, 5);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }

            cursor.set(fx, fy, fz);
            BlockState ground = level.getBlockState(cursor);
            boolean validSoil = Biome37FeatureHelper.isMeadowFloraSoil(ground)
                    || (headless && Biome37FeatureHelper.isNaturalMeadowGround(ground));
            if (!validSoil) {
                continue;
            }

            cursor.set(fx, fy + 1, fz);
            BlockState above = level.getBlockState(cursor);
            if (!above.isAir() || !above.getFluidState().isEmpty()) {
                continue;
            }

            if (Biome37FeatureHelper.sparseGarnishPass(random)) {
                String floraId = MEADOW_FLORA[(i + random.nextInt(MEADOW_FLORA.length)) % MEADOW_FLORA.length];
                if (Biome37FeatureHelper.tryPlaceMeadowFloraDirect(level, center, cursor, random, fx, fy + 1, fz, floraId)) {
                    placed++;
                }
            } else if (fallbackSpots.size() < 4) {
                fallbackSpots.add(new int[]{fx, fy + 1, fz});
            }
        }

        // Guarantee at least 2 placements whenever valid meadow ground is present
        for (int k = 0; k < fallbackSpots.size() && placed < 2; k++) {
            int[] spot = fallbackSpots.get(k);
            String floraId = MEADOW_FLORA[(k + random.nextInt(MEADOW_FLORA.length)) % MEADOW_FLORA.length];
            if (Biome37FeatureHelper.tryPlaceMeadowFloraDirect(
                    level, center, cursor, random, spot[0], spot[1], spot[2], floraId)) {
                placed++;
            }
        }

        return placed > 0;
    }
}
