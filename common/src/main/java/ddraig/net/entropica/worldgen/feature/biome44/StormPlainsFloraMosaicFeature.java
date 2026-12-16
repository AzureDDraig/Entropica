package ddraig.net.entropica.worldgen.feature.biome44;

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
 * Biome #44 Feature #12: Storm-Swept Plains Flora Mosaic ({@code storm_swept_plains_flora_mosaic}).
 * Scatters a sparse, wide-open walkable prairie patch (4-7 plants max per placement) of
 * {@code static_spear_grass}, {@code gale_thistle}, {@code gale_bloom_dandelion}, and
 * water-edge {@code fulgurite_reed}.
 */
public class StormPlainsFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState thistle = Biome44FeatureHelper.galeThistle();
        BlockState dandelion = Biome44FeatureHelper.galeBloomDandelion();

        int maxPlants = 4 + random.nextInt(4); // Strictly 4..7 plants max per patch!
        int placed = 0;
        List<int[]> placedXZ = new ArrayList<>();

        for (int attempt = 0; attempt < 26 && placed < maxPlants; attempt++) {
            int dx;
            int dz;
            if (attempt == 0) {
                dx = 0;
                dz = 0;
            } else if (attempt == 1) {
                dx = 3;
                dz = -2;
            } else if (attempt == 2) {
                dx = -3;
                dz = 2;
            } else if (attempt == 3) {
                dx = 2;
                dz = 3;
            } else {
                dx = random.nextInt(13) - 6; // -6..6
                dz = random.nextInt(13) - 6;
            }

            if (dx * dx + dz * dz > 38) {
                continue;
            }

            int fx = ox + dx;
            int fz = oz + dz;
            if (isTooClose(placedXZ, fx, fz, attempt < 18 ? 2 : 1)) {
                continue;
            }

            int fy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, fx, origin.getY(), fz, 4, 5);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }

            int plantY = fy + 1;
            cursor.set(fx, plantY, fz);
            BlockState above = level.getBlockState(cursor);
            if (!above.isAir() || !above.getFluidState().isEmpty()) {
                continue;
            }

            boolean didPlace = false;
            // Water-side cells sprout Fulgurite Reed stalks (1-2 blocks tall)
            if (Biome44FeatureHelper.bordersWaterAt(level, center, cursor, fx, fy, fz)) {
                didPlace = Biome44FeatureHelper.tryPlaceFulguriteReed(
                        level, center, cursor, fx, plantY, fz, 1 + random.nextInt(2)) > 0;
            }

            if (!didPlace) {
                cursor.set(fx, fy, fz);
                BlockState ground = level.getBlockState(cursor);
                if (Biome44FeatureHelper.isPrairieFloraSoil(ground)) {
                    int roll = (placed + random.nextInt(10)) % 10;
                    if (roll < 4) {
                        didPlace = Biome44FeatureHelper.tryPlaceStaticSpearGrass(level, center, cursor, fx, plantY, fz);
                    } else if (roll < 8) {
                        didPlace = Biome44FeatureHelper.tryPlacePrairieFlower(level, center, cursor, fx, plantY, fz, dandelion);
                    } else {
                        didPlace = Biome44FeatureHelper.tryPlacePrairieFlower(level, center, cursor, fx, plantY, fz, thistle);
                    }
                } else {
                    // Rocky prairie pockets support Static Spear-Grass natively
                    didPlace = Biome44FeatureHelper.tryPlaceStaticSpearGrass(level, center, cursor, fx, plantY, fz);
                }
            }

            if (didPlace) {
                placed++;
                placedXZ.add(new int[]{fx, fz});
            }
        }

        return placed > 0;
    }

    private static boolean isTooClose(List<int[]> placedXZ, int x, int z, int minDist) {
        int minSq = minDist * minDist;
        for (int[] p : placedXZ) {
            int dx = p[0] - x;
            int dz = p[1] - z;
            if (dx * dx + dz * dz < minSq) {
                return true;
            }
        }
        return false;
    }
}
