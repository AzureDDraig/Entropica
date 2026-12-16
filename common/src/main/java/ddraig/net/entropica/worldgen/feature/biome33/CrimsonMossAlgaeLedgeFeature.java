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
 * Biome #33 Feature #5: Crimson-Moss &amp; Red-Algae Terraced Ledge ({@code blood_stone_ridges_crimson_moss_ledge}).
 * Natural full-cube stepped ledge of Sanguine Stone &amp; Red Clay Sand blanketed in Crimson Ridge-Moss &amp; Red Algae (0 slabs).
 */
public class CrimsonMossAlgaeLedgeFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonMossAlgaeLedgeFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 5, 7);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }
        int rad = 4 + random.nextInt(3);
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - rad - 1, oz - rad - 1)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + rad + 1, oz + rad + 1)) {
            return false;
        }

        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState moss = BloodStoneFeatureHelper.crimsonRidgeMoss();
        BlockState clay = BloodStoneFeatureHelper.redClaySand();

        int placed = 0;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > rad + 0.3D) continue;
                int x = ox + dx;
                int z = oz + dz;
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) continue;

                int stepUp = dist < rad * 0.45D ? 1 : 0;
                int topY = gy + stepUp;
                BlockState cap = (dist > rad - 1.1D) ? sStone : (random.nextFloat() < 0.72F ? moss : clay);
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, topY, z, sStone, cap, 4);
                placed++;

                if (cap == moss && random.nextFloat() < 0.08F) {
                    String f = switch (random.nextInt(3)) {
                        case 0 -> "red_algae";
                        case 1 -> "crimson_vein_fern";
                        default -> "sanguine_chalice_bloom";
                    };
                    BloodStoneFeatureHelper.tryPlaceFloraDirect(level, center, cursor, x, topY + 1, z, f);
                }
            }
        }
        return placed >= 8;
    }
}
