package ddraig.net.entropica.worldgen.feature.biome25;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #25 Feature 12: {@code frost_tomb_barrow_jericho_flora_mosaic}
 * Cold boreal tomb-floor groundcover mosaic featuring {@code Necrotic Rose-of-Jericho},
 * {@code Tall Necrotic Rose-of-Jericho}, {@code Rime-Cap Mushroom}, {@code Grave-Moss},
 * {@code Crypt-Grave Root}, {@code Barrow Moss Carpet}, {@code Silver Needle Carpet}, and {@code Fern}.
 */
public class FrostBarrowJerichoMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public FrostBarrowJerichoMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 6) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGy == Integer.MIN_VALUE) {
            return false;
        }

        int placed = 0;
        int attempts = 5 + random.nextInt(3);
        for (int i = 0; i < attempts; i++) {
            int ox = random.nextInt(9) - 4;
            int oz = random.nextInt(9) - 4;
            if (ox * ox + oz * oz > 18) {
                continue;
            }
            int x = cx + ox;
            int z = cz + oz;
            int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, x, centerGy, z, 2, 3);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            int roll = random.nextInt(100);
            if (roll < 16) {
                Biome25FeatureHelper.tryPlaceBarrowFloraDirect(
                        level, centerChunk, cursor, x, gy + 1, z, Biome25FeatureHelper.necroticRoseOfJericho(random.nextFloat() < 0.45F));
                placed++;
            } else if (roll < 24) {
                Biome25FeatureHelper.tryPlaceTallJerichoDirect(level, centerChunk, cursor, x, gy + 1, z);
                placed++;
            } else if (roll < 40) {
                Biome25FeatureHelper.tryPlaceBarrowFloraDirect(
                        level, centerChunk, cursor, x, gy + 1, z, Biome25FeatureHelper.rimeCapMushroom());
                placed++;
            } else if (roll < 56) {
                Biome25FeatureHelper.tryPlaceBarrowFloraDirect(
                        level, centerChunk, cursor, x, gy + 1, z, Biome25FeatureHelper.barrowMossCarpet());
                placed++;
            } else if (roll < 70) {
                Biome25FeatureHelper.tryPlaceBarrowFloraDirect(
                        level, centerChunk, cursor, x, gy + 1, z, Biome25FeatureHelper.silverNeedleCarpet());
                placed++;
            } else if (roll < 82) {
                Biome25FeatureHelper.tryPlaceBarrowFloraDirect(
                        level, centerChunk, cursor, x, gy + 1, z, Biome25FeatureHelper.graveMoss());
                placed++;
            } else if (roll < 90) {
                Biome25FeatureHelper.tryPlaceBarrowFloraDirect(
                        level, centerChunk, cursor, x, gy + 1, z, Biome25FeatureHelper.cryptGraveRoot());
                placed++;
            } else {
                BlockState fern = Blocks.FERN.defaultBlockState();
                Biome25FeatureHelper.tryPlaceBarrowFloraDirect(level, centerChunk, cursor, x, gy + 1, z, fern);
                placed++;
            }
        }
        return placed > 0;
    }
}
