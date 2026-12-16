package ddraig.net.entropica.worldgen.feature.biome37;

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
 * Biome #37 Feature #3: Sunlit Vitae-Moss Hummock ({@code mossy_meadow_sunlit_vitae_moss_hummock}).
 * Sculpts a smooth, rounded rolling hillock (radius 3-5, height 1-2) of {@code vitae_moss} and
 * {@code Blocks.MOSS_BLOCK} over an {@code overgrown_stone} core, lightly accented via
 * {@link Biome37FeatureHelper#sparseGarnishPass(RandomSource)}.
 */
public class SunlitVitaeMossHummockFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] HUMMOCK_FLORA = {
            "sun_dew_clover",
            "auroral_buttercup",
            "meadow_butter_bell",
            "shimmerpetal"
    };

    public SunlitVitaeMossHummockFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        int rx = 3 + random.nextInt(3); // 3..5
        int rz = 3 + random.nextInt(3); // 3..5
        int peakH = 1 + random.nextInt(2); // 1..2

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();

        int placedColumns = 0;
        double invRxSq = 1.0D / ((rx + 0.35D) * (rx + 0.35D));
        double invRzSq = 1.0D / ((rz + 0.35D) * (rz + 0.35D));

        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double norm = (dx * dx) * invRxSq + (dz * dz) * invRzSq;
                if (norm > 1.0D) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int gy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    continue;
                }

                int rise;
                if (peakH == 2 && norm <= 0.30D) {
                    rise = 2;
                } else if (norm <= 0.74D) {
                    rise = 1;
                } else {
                    rise = 0;
                }

                // Anchor overgrown_stone foundation beneath the hummock
                Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, overgrown, overgrown, 3);

                if (rise == 2) {
                    Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, gy + 1, wz, overgrown);
                }

                int topY = gy + rise;
                BlockState cushionCap;
                if (norm > 0.84D && random.nextInt(5) == 0) {
                    cushionCap = overgrown;
                } else {
                    cushionCap = (random.nextInt(10) < 7) ? vitaeMoss : vanillaMoss;
                }
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, topY, wz, cushionCap);
                placedColumns++;

                // Light wildflower/clover garnish strictly gated by sparseGarnishPass
                if (norm <= 0.78D && Biome37FeatureHelper.sparseGarnishPass(random) && random.nextInt(3) == 0) {
                    String floraId = HUMMOCK_FLORA[random.nextInt(HUMMOCK_FLORA.length)];
                    Biome37FeatureHelper.tryPlaceMeadowFloraDirect(level, center, cursor, random, wx, topY + 1, wz, floraId);
                }
            }
        }

        return placedColumns > 0;
    }
}
