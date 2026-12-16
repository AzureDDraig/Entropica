package ddraig.net.entropica.worldgen.feature.biome46;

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
 * Biome #46 Feature #6: Sun-Warmed Glass-Sand Bar ({@code shimmering_glade_glass_sand_bar}).
 *
 * <p>Sun-warmed {@code 4x5} elliptical lens of {@code entropica:glass_sand} &amp;
 * {@code entropica:vitreous_stone} flush with the meadow floor (every {@code glass_sand}
 * cell anchored directly over solid {@code vitreous_stone} so it never collapses), accented
 * by {@code 1-2} {@code entropica:shimmering_mirage_blossom} blooms.
 */
public class ShimmeringGladeGlassSandBarFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeGlassSandBarFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeGlassSandBarFeature() {
        super(NoneFeatureConfiguration.CODEC);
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int minDx = alongX ? -2 : -1;
        int maxDx = 2; // span 5 (-2..2) along major axis, span 4 (-1..2) along minor axis
        int minDz = alongX ? -1 : -2;
        int maxDz = 2;

        double centerShiftX = alongX ? 0.0D : 0.5D;
        double centerShiftZ = alongX ? 0.5D : 0.0D;
        double radX = alongX ? 2.45D : 1.95D;
        double radZ = alongX ? 1.95D : 2.45D;

        BlockState glassSand = Biome46FeatureHelper.glassSand();
        BlockState vitreous = Biome46FeatureHelper.vitreousStone();

        List<BlockPos> lensTopSpots = new ArrayList<>(16);

        for (int dx = minDx; dx <= maxDx; dx++) {
            for (int dz = minDz; dz <= maxDz; dz++) {
                double norm = Math.pow((dx - centerShiftX) / radX, 2) + Math.pow((dz - centerShiftZ) / radZ, 2);
                if (norm > 1.0D) {
                    continue;
                }
                int px = ox + dx;
                int pz = oz + dz;
                int localG = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, px, baseY, pz, 1, 2);
                if (localG == Integer.MIN_VALUE || Math.abs(localG - baseY) > 1) {
                    continue;
                }

                // Flush with the meadow floor: ~70% sparkling glass_sand + ~30% vitreous_stone,
                // always backed directly below by solid vitreous_stone so glass_sand can never collapse
                BlockState surfaceMat = (random.nextInt(10) < 7) ? glassSand : vitreous;
                Biome46FeatureHelper.fillFoundationDown(level, center, cursor, px, localG, pz, vitreous, surfaceMat, 3);
                lensTopSpots.add(new BlockPos(px, localG + 1, pz));
            }
        }

        if (lensTopSpots.isEmpty()) {
            return false;
        }

        // Accent the sun-warmed lens with 1-2 shimmering_mirage_blossom blooms
        int targetBlooms = 1 + random.nextInt(2); // 1..2
        int placedBlooms = 0;
        int startIdx = random.nextInt(lensTopSpots.size());
        for (int i = 0; i < lensTopSpots.size() && placedBlooms < targetBlooms; i++) {
            BlockPos spot = lensTopSpots.get((startIdx + i * 3) % lensTopSpots.size());
            if (Biome46FeatureHelper.tryPlaceGladeFlora(
                    level, center, cursor, spot.getX(), spot.getY(), spot.getZ(),
                    Biome46FeatureHelper.shimmeringMirageBlossom())) {
                placedBlooms++;
            }
        }

        return true;
    }
}
