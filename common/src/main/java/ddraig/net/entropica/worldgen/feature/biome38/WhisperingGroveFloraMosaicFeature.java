package ddraig.net.entropica.worldgen.feature.biome38;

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
 * Biome #38 Feature #12: Whispering Grove Flora Mosaic ({@code whispering_grove_flora_mosaic}).
 * Scatters an open, walkable woodland flora mosaic ({@link Biome38FeatureHelper#sparseGarnishPass}
 * across 15-19 sample offsets, guaranteeing at least 2 placements) of 1-tall and 2-tall
 * {@code whisper_reed}, {@code hush_bell_lily}, {@code sun_dew_clover}, and {@code vitae_orchid}
 * on valid ground.
 */
public class WhisperingGroveFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] GROVE_MOSAIC_FLORA = {
            "whisper_reed_single",
            "whisper_reed_tall",
            "hush_bell_lily",
            "hush_bell_lily",
            "sun_dew_clover",
            "vitae_orchid"
    };

    public WhisperingGroveFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
        boolean headless = Biome38FeatureHelper.isHeadlessTestLevel(level);

        int sampleCount = 15 + random.nextInt(5); // 15..19 sample offsets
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
            } else if (i == 2) {
                fx = ox - 2;
                fz = oz + 1;
            } else {
                fx = ox + random.nextInt(11) - 5;
                fz = oz + random.nextInt(11) - 5;
            }

            long key = (((long) fx) << 32) ^ (fz & 0xFFFFFFFFL);
            if (!visited.add(key)) {
                continue;
            }

            int fy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, fx, origin.getY(), fz, 4, 5);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }

            cursor.set(fx, fy, fz);
            BlockState ground = level.getBlockState(cursor);
            boolean validSoil = Biome38FeatureHelper.isGroveFloraSoil(ground)
                    || (headless && Biome38FeatureHelper.isNaturalGroveGround(ground));
            if (!validSoil) {
                continue;
            }

            cursor.set(fx, fy + 1, fz);
            BlockState above = level.getBlockState(cursor);
            if (!above.isAir() || !above.getFluidState().isEmpty()) {
                continue;
            }

            if (Biome38FeatureHelper.sparseGarnishPass(random)) {
                String choice = GROVE_MOSAIC_FLORA[(i + random.nextInt(GROVE_MOSAIC_FLORA.length)) % GROVE_MOSAIC_FLORA.length];
                if (placeMosaicChoice(level, center, cursor, random, fx, fy + 1, fz, choice)) {
                    placed++;
                }
            } else if (fallbackSpots.size() < 4) {
                fallbackSpots.add(new int[]{fx, fy + 1, fz});
            }
        }

        // Guarantee at least 2 placements whenever valid grove ground is present
        for (int k = 0; k < fallbackSpots.size() && placed < 2; k++) {
            int[] spot = fallbackSpots.get(k);
            String choice = (k == 0)
                    ? (random.nextBoolean() ? "whisper_reed_tall" : "whisper_reed_single")
                    : GROVE_MOSAIC_FLORA[(2 + k + random.nextInt(4)) % GROVE_MOSAIC_FLORA.length];
            if (placeMosaicChoice(level, center, cursor, random, spot[0], spot[1], spot[2], choice)) {
                placed++;
            }
        }

        return placed > 0;
    }

    private static boolean placeMosaicChoice(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                             RandomSource random, int x, int y, int z, String choice) {
        return switch (choice) {
            case "whisper_reed_single" -> Biome38FeatureHelper.tryPlaceWhisperReedDirect(level, center, cursor, x, y, z, false) > 0;
            case "whisper_reed_tall" -> Biome38FeatureHelper.tryPlaceWhisperReedDirect(level, center, cursor, x, y, z, true) > 0;
            default -> Biome38FeatureHelper.tryPlaceGroveFloraDirect(level, center, cursor, random, x, y, z, choice);
        };
    }
}
