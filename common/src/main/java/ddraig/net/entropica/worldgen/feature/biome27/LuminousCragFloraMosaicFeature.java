package ddraig.net.entropica.worldgen.feature.biome27;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #27 Natural Feature #12: Luminous Crag Flora Mosaic ({@code luminous_crags_flora_mosaic}).
 * High-altitude botanical mosaics weaving BOTH {@code 1-tall} and {@code 2-tall} {@code Aegis Rose}
 * ({@code aegis_rose} + {@code tall_aegis_rose}), {@code 1-tall} and {@code 2-tall} {@code Vitae Orchid}
 * ({@code vitae_orchid} + {@code tall_vitae_orchid}), {@code Aegis Spire Orchid} ({@code aegis_spire_orchid}
 * + {@code tall_aegis_spire_orchid}), {@code Frostbite Blossom} ({@code rimebloom}), and
 * {@code Shielding Bramble} ({@code shielding_bramble}) across sunlit crag shelves — setting
 * {@code DoublePlantBlock.HALF = LOWER + UPPER} cleanly for all 2-tall bushes!
 */
public class LuminousCragFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public LuminousCragFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int baseGy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 6, 8);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }

        BlockState aegisRose = Biome27FeatureHelper.aegisRose();
        Block tallAegisRose = Biome27FeatureHelper.tallAegisRoseBlock();
        BlockState vitaeOrchid = Biome27FeatureHelper.vitaeOrchid();
        Block tallVitaeOrchid = Biome27FeatureHelper.tallVitaeOrchidBlock();
        BlockState aegisSpireOrchid = Biome27FeatureHelper.aegisSpireOrchid();
        Block tallAegisSpireOrchid = Biome27FeatureHelper.tallAegisSpireOrchidBlock();
        BlockState frostbiteBlossom = Biome27FeatureHelper.frostbiteBlossom();
        BlockState shieldingBramble = Biome27FeatureHelper.shieldingBramble();

        int attempts = 5 + random.nextInt(3);
        int placed = 0;

        for (int i = 0; i < attempts; i++) {
            int dx = random.nextInt(11) - 5;
            int dz = random.nextInt(11) - 5;
            if (dx * dx + dz * dz > 28) {
                continue;
            }
            int x = ox + dx;
            int z = oz + dz;
            int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 4, 5);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            int plantY = gy + 1;

            float roll = random.nextFloat();
            boolean ok;
            if (roll < 0.18F) {
                // 1-tall Vitae Orchid
                ok = Biome27FeatureHelper.tryPlaceSingleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, vitaeOrchid, true);
            } else if (roll < 0.30F) {
                // 2-tall Vitae Orchid (LOWER + UPPER)
                ok = Biome27FeatureHelper.tryPlaceDoubleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, tallVitaeOrchid);
            } else if (roll < 0.48F) {
                // 1-tall Aegis Rose
                ok = Biome27FeatureHelper.tryPlaceSingleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, aegisRose, true);
            } else if (roll < 0.60F) {
                // 2-tall Aegis Rose (LOWER + UPPER)
                ok = Biome27FeatureHelper.tryPlaceDoubleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, tallAegisRose);
            } else if (roll < 0.72F) {
                // 1-tall Aegis Spire Orchid
                ok = Biome27FeatureHelper.tryPlaceSingleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, aegisSpireOrchid, true);
            } else if (roll < 0.82F) {
                // 2-tall Aegis Spire Orchid (LOWER + UPPER)
                ok = Biome27FeatureHelper.tryPlaceDoubleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, tallAegisSpireOrchid);
            } else if (roll < 0.91F) {
                // Frostbite Blossom (Rimebloom) on high windswept crags
                ok = Biome27FeatureHelper.tryPlaceSingleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, frostbiteBlossom, true);
            } else {
                // Shielding Bramble tuft anchoring loose crag scree
                ok = Biome27FeatureHelper.tryPlaceSingleCragFloraDirect(
                        level, centerChunk, cursor, x, plantY, z, shieldingBramble, false);
            }

            if (ok) {
                placed++;
            }
        }

        return placed >= 1;
    }
}
