package ddraig.net.entropica.worldgen.feature.biome39;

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
import java.util.List;

/**
 * Biome #39 Feature #11: Static Steppe Flora Mosaic ({@code static_steppe_flora_mosaic}).
 * Scatters a sparse walkable prairie mix (3-6 plants per placement across {@code r = 5}) of
 * {@code static_spear_grass}, 1-tall and 2-tall {@code galvanic_feather_grass}
 * ({@code GrassShape.SINGLE}, or {@code GrassShape.LOWER} + {@code GrassShape.UPPER}),
 * {@code spark_thistle}, and {@code lodestone_lichen_mat}.
 */
public class StaticSteppeFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] STEPPE_FLORA_POOL = {
            "galvanic_feather_single",
            "galvanic_feather_tall",
            "static_spear_grass",
            "spark_thistle",
            "lodestone_lichen_mat"
    };

    public StaticSteppeFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
        boolean headless = Biome39FeatureHelper.isHeadlessTestLevel(level);

        int targetPlants = 3 + random.nextInt(4); // 3..6 plants per placement
        int placed = 0;
        List<int[]> placedCoords = new ArrayList<>();

        int attempts = 24;
        int startKind = random.nextInt(STEPPE_FLORA_POOL.length);

        for (int i = 0; i < attempts && placed < targetPlants; i++) {
            int dx;
            int dz;
            if (i == 0) {
                dx = 0;
                dz = 0;
            } else if (i == 1) {
                dx = 2;
                dz = -2;
            } else if (i == 2) {
                dx = -2;
                dz = 2;
            } else {
                dx = random.nextInt(11) - 5; // -5..5 (r = 5)
                dz = random.nextInt(11) - 5;
            }

            if (dx * dx + dz * dz > 25) {
                continue;
            }

            int fx = ox + dx;
            int fz = oz + dz;
            if (isTooClose(placedCoords, fx, fz, i < 16 ? 2 : 1)) {
                continue;
            }

            int fy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, fx, origin.getY(), fz, 4, 5);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }

            cursor.set(fx, fy, fz);
            BlockState ground = level.getBlockState(cursor);
            boolean validGround = Biome39FeatureHelper.isSteppeLichenSubstrate(ground)
                    || (headless && Biome39FeatureHelper.isNaturalSteppeGround(ground));
            if (!validGround) {
                continue;
            }

            cursor.set(fx, fy + 1, fz);
            BlockState above = level.getBlockState(cursor);
            if (!above.isAir() || !above.getFluidState().isEmpty()) {
                continue;
            }

            String choice = STEPPE_FLORA_POOL[(startKind + placed + (i / 3)) % STEPPE_FLORA_POOL.length];
            if (placeSteppePlant(level, center, cursor, fx, fy + 1, fz, choice)) {
                placed++;
                placedCoords.add(new int[]{fx, fz});
            }
        }

        return placed > 0;
    }

    private static boolean isTooClose(List<int[]> placed, int x, int z, int minDist) {
        int minDistSq = minDist * minDist;
        for (int[] p : placed) {
            int dx = p[0] - x;
            int dz = p[1] - z;
            if (dx * dx + dz * dz < minDistSq) {
                return true;
            }
        }
        return false;
    }

    private static boolean placeSteppePlant(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                            int x, int y, int z, String choice) {
        return switch (choice) {
            case "galvanic_feather_single" ->
                    Biome39FeatureHelper.tryPlaceGalvanicFeatherGrassDirect(level, center, cursor, x, y, z, false) > 0;
            case "galvanic_feather_tall" ->
                    Biome39FeatureHelper.tryPlaceGalvanicFeatherGrassDirect(level, center, cursor, x, y, z, true) > 0;
            case "static_spear_grass" ->
                    Biome39FeatureHelper.tryPlaceStaticSpearGrassDirect(level, center, cursor, x, y, z);
            case "spark_thistle" ->
                    Biome39FeatureHelper.tryPlaceSparkThistleDirect(level, center, cursor, x, y, z);
            case "lodestone_lichen_mat" ->
                    Biome39FeatureHelper.tryPlaceLodestoneLichenMatDirect(level, center, cursor, x, y, z);
            default -> false;
        };
    }
}
