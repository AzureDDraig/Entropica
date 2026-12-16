package ddraig.net.entropica.worldgen.feature.biome35;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #35 Feature #12: Zephyr &amp; Aegis Alpine Flora Mosaic ({@code aura_alpine_zephyr_flora_mosaic}).
 * Open subalpine meadow and crag wildflower mosaic placing {@code aegis_spire_orchid},
 * {@code tall_aegis_spire_orchid}, {@code zephyr_glass_grass}, {@code aura_drift_sedge},
 * {@code silver_star_fern}, {@code alpine_edelweiss}, and {@code aura_wind_bell}.
 */
public class ZephyrFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] SHORT_FLORA = {
            "alpine_edelweiss",
            "aura_wind_bell",
            "aegis_spire_orchid",
            "zephyr_glass_grass",
            "aura_drift_sedge",
            "silver_star_fern"
    };

    public ZephyrFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int placed = 0;
        for (int i = 0; i < 5; i++) {
            int fx = origin.getX() + random.nextInt(9) - 4;
            int fz = origin.getZ() + random.nextInt(9) - 4;
            int fy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, fx, origin.getY(), fz, 4, 5);
            if (fy != Integer.MIN_VALUE) {
                if (random.nextInt(6) == 0) {
                    AuraAlpineFeatureHelper.tryPlaceTallFloraDirect(
                            level, center, cursor, fx, fy + 1, fz, "tall_aegis_spire_orchid");
                } else {
                    String floraId = SHORT_FLORA[(i + random.nextInt(SHORT_FLORA.length)) % SHORT_FLORA.length];
                    AuraAlpineFeatureHelper.tryPlaceFloraDirect(level, center, cursor, fx, fy + 1, fz, floraId);
                }
                placed++;
            }
        }
        return placed > 0;
    }
}
