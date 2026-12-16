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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Biome #46 Feature #10: Shimmering Blossom Fairy Ring ({@code shimmering_glade_blossom_ring}).
 *
 * <p>{@code 5-7} block diameter circular glade ring of {@code entropica:vitae_moss} and
 * anchored non-collapsing {@code entropica:glass_sand} crowned with alternating
 * {@code entropica:shimmering_mirage_blossom}, {@code entropica:amber_nectar_blossom},
 * {@code entropica:sun_dew_prism_lily}, and {@code entropica:shimmerpetal}.
 */
public class ShimmeringGladeFairyBlossomRingFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeFairyBlossomRingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeFairyBlossomRingFeature() {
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int centerGroundY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (centerGroundY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();
        BlockState glassSand = Biome46FeatureHelper.glassSand();
        BlockState vitreous = Biome46FeatureHelper.vitreousStone();
        BlockState aureateCalcite = Biome46FeatureHelper.overgrownAureateCalcite();

        // Sun-dappled central dew-stone & mossy cushion
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) {
                    continue;
                }
                int gy = Biome46FeatureHelper.findGladeGroundYNear(
                        level, center, cursor, ox + dx, centerGroundY, oz + dz, 1, 2);
                if (gy != Integer.MIN_VALUE && Math.abs(gy - centerGroundY) <= 1) {
                    BlockState centerCap = (dx == 0 && dz == 0)
                            ? aureateCalcite
                            : (random.nextBoolean() ? vitaeMoss : glassSand);
                    Biome46FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, gy, oz + dz, vitreous, centerCap, 2);
                }
            }
        }
        Biome46FeatureHelper.tryPlaceGladeFlora(
                level, center, cursor, ox, centerGroundY + 1, oz, Biome46FeatureHelper.sunDewClover());

        // 5-7 block diameter circular ring (radius 2.25 .. 3.15)
        double radius = 2.25D + random.nextDouble() * 0.90D;
        int ringSamples = 16;
        double startAngle = random.nextDouble() * Math.PI * 2.0D;

        List<BlockPos> validRingSpots = new ArrayList<>(14);
        Set<Long> visitedRingCols = new HashSet<>(16);

        for (int i = 0; i < ringSamples; i++) {
            double theta = startAngle + (Math.PI * 2.0D * i) / ringSamples;
            int rx = ox + (int) Math.round(Math.cos(theta) * radius);
            int rz = oz + (int) Math.round(Math.sin(theta) * radius);
            if (rx == ox && rz == oz) {
                continue;
            }
            long colKey = (((long) rx) << 32) ^ (rz & 0xFFFFFFFFL);
            if (!visitedRingCols.add(colKey)) {
                continue;
            }
            int gy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, rx, centerGroundY, rz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGroundY) > 2) {
                continue;
            }
            // Alternating vitae_moss and sparkling glass_sand ring tiles (anchored over vitreous_stone)
            BlockState ringGround = ((i & 1) == 0) ? vitaeMoss : glassSand;
            Biome46FeatureHelper.fillFoundationDown(level, center, cursor, rx, gy, rz, vitreous, ringGround, 3);
            validRingSpots.add(new BlockPos(rx, gy + 1, rz));
        }

        if (validRingSpots.size() < 5) {
            return true;
        }

        // Crown the ring with 6-8 alternating shimmering_mirage_blossom, amber_nectar_blossom,
        // sun_dew_prism_lily, and shimmerpetal blooms
        int targetCount = Math.min(validRingSpots.size(), 6 + random.nextInt(3)); // 6..8
        int placed = 0;
        for (int k = 0; k < targetCount; k++) {
            int idx = (k * validRingSpots.size()) / targetCount;
            BlockPos spot = validRingSpots.get(idx);
            BlockState blossom = pickAlternatingRingBlossom(k);
            if (Biome46FeatureHelper.tryPlaceGladeFlora(
                    level, center, cursor, spot.getX(), spot.getY(), spot.getZ(), blossom)) {
                placed++;
            }
        }

        for (int i = 0; i < validRingSpots.size() && placed < 6; i++) {
            BlockPos spot = validRingSpots.get(i);
            BlockState blossom = pickAlternatingRingBlossom(i + 1);
            if (Biome46FeatureHelper.tryPlaceGladeFlora(
                    level, center, cursor, spot.getX(), spot.getY(), spot.getZ(), blossom)) {
                placed++;
            }
        }

        return true;
    }

    private static BlockState pickAlternatingRingBlossom(int index) {
        return switch (index & 3) {
            case 0 -> Biome46FeatureHelper.shimmeringMirageBlossom();
            case 1 -> Biome46FeatureHelper.amberNectarBlossom();
            case 2 -> Biome46FeatureHelper.sunDewPrismLily();
            default -> Biome46FeatureHelper.shimmerpetal();
        };
    }
}
