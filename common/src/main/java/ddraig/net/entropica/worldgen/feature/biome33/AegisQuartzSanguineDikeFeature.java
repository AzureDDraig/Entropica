package ddraig.net.entropica.worldgen.feature.biome33;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #33 Feature #4: Aegis-Quartz &amp; Sanguine Dike Outcrop ({@code blood_stone_ridges_aegis_quartz_dike}).
 * Diagonal mineral rib of Sanguine Stone, Aegis-Plated Stone, Smooth Quartz, and glowing Aegis Quartz clusters.
 */
public class AegisQuartzSanguineDikeFeature extends Feature<NoneFeatureConfiguration> {

    public AegisQuartzSanguineDikeFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int dirZ = random.nextBoolean() ? 1 : -1;
        int halfLen = 3 + random.nextInt(2);
        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState aegisStone = BloodStoneFeatureHelper.aegisPlatedStone();
        BlockState aegisQuartz = BloodStoneFeatureHelper.aegisQuartzBlock();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();

        for (int t = -halfLen; t <= halfLen; t++) {
            int x = ox + t;
            int z = oz + (t * dirZ) / 2;
            int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 3, 5);
            if (gy == Integer.MIN_VALUE) continue;

            int ribH = 2 + (halfLen - Math.abs(t));
            BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, sStone, aegisStone, 4);
            for (int dy = 1; dy <= ribH; dy++) {
                BlockState st = (dy == ribH) ? aegisQuartz : (dy % 2 == 0 ? smoothQuartz : sStone);
                BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, gy + dy, z, st);
            }
            if (Math.abs(t) <= 1) {
                BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, gy + ribH + 1, z,
                        BloodStoneFeatureHelper.aegisQuartzCluster(Direction.UP));
            }
            // Flank buttress
            int fx = x;
            int fz = z + 1;
            int fgy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, fx, gy, fz, 2, 3);
            if (fgy != Integer.MIN_VALUE) {
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, fx, fgy + 1, fz, sStone,
                        t % 2 == 0 ? aegisStone : sStone, 3);
                if (random.nextFloat() < 0.40F) {
                    BloodStoneFeatureHelper.tryPlaceFlora(level, center, cursor, fx, fgy + 2, fz, "aegis_spire_orchid");
                }
            }
        }
        return true;
    }
}
