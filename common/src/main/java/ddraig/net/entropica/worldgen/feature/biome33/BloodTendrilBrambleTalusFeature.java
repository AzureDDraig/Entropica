package ddraig.net.entropica.worldgen.feature.biome33;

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
 * Biome #33 Feature #9: Blood-Tendril &amp; Shielding-Bramble Talus ({@code blood_stone_ridges_bramble_talus}).
 * Full-cube scree apron of Sanguine Stone, Red Clay Sand &amp; Quartz Rubble draped in Blood-Tendril &amp; Shielding Bramble (0 slabs).
 */
public class BloodTendrilBrambleTalusFeature extends Feature<NoneFeatureConfiguration> {

    public BloodTendrilBrambleTalusFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int rad = 4;
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - rad - 1, oz - rad - 1)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + rad + 1, oz + rad + 1)) {
            return false;
        }

        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState clay = BloodStoneFeatureHelper.redClaySand();
        BlockState rubble = BloodStoneFeatureHelper.quartzRubble();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();

        int placed = 0;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > rad + 0.25D) continue;
                int x = ox + dx;
                int z = oz + dz;
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 3, 5);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 5) continue;

                BlockState cap = switch (random.nextInt(4)) {
                    case 0 -> sStone;
                    case 1 -> clay;
                    case 2 -> rubble;
                    default -> calcite;
                };
                int bump = (dist < 1.6D && random.nextBoolean()) ? 1 : 0;
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, gy + bump, z, sStone, cap, 4);
                placed++;

                if (random.nextFloat() < 0.08F) {
                    String bramble = switch (random.nextInt(3)) {
                        case 0 -> "blood_tendril_bramble";
                        case 1 -> "shielding_bramble";
                        default -> "hematite_spurge";
                    };
                    BloodStoneFeatureHelper.tryPlaceFloraDirect(level, center, cursor, x, gy + bump + 1, z, bramble);
                }
            }
        }
        return placed >= 8;
    }
}
