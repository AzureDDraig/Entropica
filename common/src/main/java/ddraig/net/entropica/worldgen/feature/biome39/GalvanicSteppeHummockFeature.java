package ddraig.net.entropica.worldgen.feature.biome39;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #39 Feature #9: Galvanic Steppe Hummock ({@code static_steppe_galvanic_hummock}).
 * Sculpts a rounded low prairie barrow mound ({@code r = 2..3}, height {@code 1..2}) of
 * {@code steppe_turf_stone} and {@code Blocks.COARSE_DIRT} accented with 1-2
 * {@code spark_thistle}s and 1-2 {@code lodestone_lichen_mat}s.
 */
public class GalvanicSteppeHummockFeature extends Feature<NoneFeatureConfiguration> {

    public GalvanicSteppeHummockFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int radius = 2 + random.nextInt(2); // r = 2..3
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - (radius + 2), oz - (radius + 2))
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + (radius + 2), oz + (radius + 2))) {
            return false;
        }

        int baseY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        int crestH = 1 + random.nextInt(2); // height 1..2
        if (baseY == Integer.MIN_VALUE || baseY + crestH + 3 >= level.getMaxY() - 2) {
            return false;
        }

        cursor.set(ox, baseY + 1, oz);
        if (!Biome39FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
            return false;
        }

        BlockState turfStone = Biome39FeatureHelper.steppeTurfStone();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();

        List<int[]> crestSpots = new ArrayList<>();
        List<int[]> shoulderSpots = new ArrayList<>();
        boolean placedCoarseDirt = false;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                int maxDistSq = radius * radius + 1;
                if (distSq > maxDistSq) {
                    continue;
                }
                if (distSq == maxDistSq && random.nextBoolean()) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    continue;
                }

                int localRise = (crestH == 2 && distSq <= 2) ? 2 : 1;
                int topY = baseY + localRise;

                // Seal underlying slope foundation cleanly down into natural steppe stone
                Biome39FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, stoneFill, coarseDirt, 3);

                for (int y = Math.min(gy + 1, baseY + 1); y <= topY; y++) {
                    boolean isTop = (y == topY);
                    BlockState state;
                    if (!isTop) {
                        state = coarseDirt;
                    } else if (!placedCoarseDirt && distSq >= 2) {
                        state = coarseDirt;
                        placedCoarseDirt = true;
                    } else {
                        state = (distSq >= 2 && random.nextInt(4) == 0) ? coarseDirt : turfStone;
                    }
                    Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, y, wz, state);
                }

                if (distSq <= 2) {
                    crestSpots.add(new int[]{wx, topY + 1, wz});
                } else {
                    shoulderSpots.add(new int[]{wx, topY + 1, wz});
                }
            }
        }

        // Accent crest/upper hummock with 1-2 spark_thistles
        int targetThistles = 1 + random.nextInt(2);
        int placedThistles = 0;
        List<int[]> allSpots = new ArrayList<>(crestSpots);
        allSpots.addAll(shoulderSpots);
        if (!allSpots.isEmpty()) {
            int start = random.nextInt(Math.max(1, crestSpots.size()));
            for (int i = 0; i < allSpots.size() && placedThistles < targetThistles; i++) {
                int[] spot = allSpots.get((start + i * 2) % allSpots.size());
                if (Biome39FeatureHelper.tryPlaceSparkThistleDirect(level, center, cursor, spot[0], spot[1], spot[2])) {
                    placedThistles++;
                }
            }
        }

        // Accent shoulders/rim with 1-2 lodestone_lichen_mats
        int targetLichen = 1 + random.nextInt(2);
        int placedLichen = 0;
        List<int[]> lichenPool = shoulderSpots.isEmpty() ? allSpots : shoulderSpots;
        if (!lichenPool.isEmpty()) {
            int start = random.nextInt(lichenPool.size());
            int step = Math.max(1, lichenPool.size() / (targetLichen + 1));
            for (int i = 0; i < lichenPool.size() && placedLichen < targetLichen; i++) {
                int[] spot = lichenPool.get((start + i * step) % lichenPool.size());
                if (Biome39FeatureHelper.tryPlaceLodestoneLichenMatDirect(
                        level, center, cursor, spot[0], spot[1], spot[2])) {
                    placedLichen++;
                }
            }
        }

        return true;
    }
}
