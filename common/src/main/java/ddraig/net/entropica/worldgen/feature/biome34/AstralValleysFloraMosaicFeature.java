package ddraig.net.entropica.worldgen.feature.biome34;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #34 Feature #12: Astral Lupine & Stardust-Bell Mosaic ({@code astral_valleys_flora_mosaic}).
 * Lush valley-floor wildflower carpet blending Astral Lupine, Silver-Star Fern, Stardust Bell,
 * Stardust Aloe, Rime-Star Tussock, and Rimebloom.
 */
public class AstralValleysFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] SHORT_FLORA = {
            "astral_lupine",
            "silver_star_fern",
            "stardust_aloe",
            "rime_star_tussock",
            "rimebloom"
    };

    public AstralValleysFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
            int fy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, fx, origin.getY(), fz, 4, 5);
            if (fy != Integer.MIN_VALUE) {
                if (random.nextInt(5) == 0) {
                    AstralValleysFeatureHelper.tryPlaceTallFloraDirect(level, center, cursor, fx, fy + 1, fz, "stardust_bell");
                } else {
                    String fl = SHORT_FLORA[random.nextInt(SHORT_FLORA.length)];
                    AstralValleysFeatureHelper.tryPlaceFloraDirect(level, center, cursor, fx, fy + 1, fz, fl);
                }
                placed++;
            }
        }
        return placed > 0;
    }
}
