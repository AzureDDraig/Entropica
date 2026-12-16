package ddraig.net.entropica.worldgen.feature.biome33;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #33 Feature #12: Crimson-Moss, Algae &amp; Sanguine/Aegis Flora Mosaic ({@code blood_stone_ridges_flora_mosaic}).
 * Patchwork of Crimson Ridge-Moss &amp; Red Clay Sand dotted with Sanguine Chalice-Blooms, Crimson Vein-Ferns,
 * Hematite Spurge, Red Algae, Blood-Root Succulents, and Aegis Roses (0 sedge!).
 */
public class BloodStoneFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] SINGLE_FLORA = {
            "sanguine_chalice_bloom",
            "crimson_vein_fern",
            "hematite_spurge",
            "red_algae",
            "blood_root_succulent",
            "aegis_rose"
    };

    public BloodStoneFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }
        int rad = 5 + random.nextInt(3);
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - rad - 1, oz - rad - 1)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + rad + 1, oz + rad + 1)) {
            return false;
        }

        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState moss = BloodStoneFeatureHelper.crimsonRidgeMoss();
        BlockState clay = BloodStoneFeatureHelper.redClaySand();

        int cells = 0;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > rad * rad) continue;
                int x = ox + dx;
                int z = oz + dz;
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) continue;

                BlockState cap = random.nextFloat() < 0.72F ? moss : clay;
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, sStone, cap, 3);
                cells++;

                if (random.nextFloat() < 0.08F) {
                    if (random.nextFloat() < 0.14F) {
                        BloodStoneFeatureHelper.tryPlaceTallFloraDirect(level, center, cursor, x, gy + 1, z, "tall_aegis_rose");
                    } else {
                        String fl = SINGLE_FLORA[random.nextInt(SINGLE_FLORA.length)];
                        BloodStoneFeatureHelper.tryPlaceFloraDirect(level, center, cursor, x, gy + 1, z, fl);
                    }
                }
            }
        }
        return cells >= 10;
    }
}
