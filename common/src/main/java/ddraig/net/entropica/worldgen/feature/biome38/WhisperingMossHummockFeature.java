package ddraig.net.entropica.worldgen.feature.biome38;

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
 * Biome #38 Feature #4: Whispering-Moss Hummock ({@code whispering_grove_whispering_moss_hummock}).
 * Sculpts a smooth rounded woodland mound (radius 3-5, height 1-2) of {@code whispering_moss}
 * over an {@code abyssal_root_stone} core, accented sparsely with {@code hush_bell_lily} via
 * {@link Biome38FeatureHelper#sparseGarnishPass(RandomSource)}.
 */
public class WhisperingMossHummockFeature extends Feature<NoneFeatureConfiguration> {

    public WhisperingMossHummockFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        int rx = 3 + random.nextInt(3); // 3..5
        int rz = 3 + random.nextInt(3); // 3..5
        int peakH = 1 + random.nextInt(2); // 1..2

        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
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
                int gy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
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

                // Anchor abyssal_root_stone foundation beneath the mound
                Biome38FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, rootStone, rootStone, 3);

                if (rise == 2) {
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, gy + 1, wz, rootStone);
                }

                int topY = gy + rise;
                BlockState cushionCap;
                if (norm > 0.85D && random.nextInt(5) == 0) {
                    cushionCap = rootStone;
                } else {
                    cushionCap = (random.nextInt(10) < 8) ? whisperMoss : vanillaMoss;
                }
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, topY, wz, cushionCap);
                placedColumns++;

                // Sparse hush_bell_lily garnish gated by sparseGarnishPass
                if (norm <= 0.78D && Biome38FeatureHelper.sparseGarnishPass(random) && random.nextInt(3) == 0) {
                    Biome38FeatureHelper.tryPlaceGroveFloraDirect(
                            level, center, cursor, random, wx, topY + 1, wz, "hush_bell_lily");
                }
            }
        }

        return placedColumns > 0;
    }
}
