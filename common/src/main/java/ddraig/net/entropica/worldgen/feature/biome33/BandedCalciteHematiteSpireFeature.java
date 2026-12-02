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
 * Biome #33 Feature #10: Banded Calcite &amp; Hematite Spire ({@code blood_stone_ridges_calcite_spire}).
 * Narrow jagged full-cube pinnacle of Sanguine Stone, Red Terracotta, white Calcite stripes &amp; Aegis-Plated Stone.
 */
public class BandedCalciteHematiteSpireFeature extends Feature<NoneFeatureConfiguration> {

    public BandedCalciteHematiteSpireFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int h = 8 + random.nextInt(4);
        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState redTerra = Blocks.RED_TERRACOTTA.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState aegis = BloodStoneFeatureHelper.aegisPlatedStone();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 2.25D) continue;
                int x = ox + dx;
                int z = oz + dz;
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE) continue;

                int colH = dist < 0.5D ? h : (dist <= 1.1D ? (h * 2) / 3 : Math.max(1, h / 3));
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, redTerra, sStone, 4);
                for (int dy = 1; dy <= colH; dy++) {
                    BlockState st = switch (Math.floorMod(dy + dx, 5)) {
                        case 0 -> calcite;
                        case 1 -> quartz;
                        case 2 -> aegis;
                        case 3 -> sStone;
                        default -> redTerra;
                    };
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, gy + dy, z, st);
                }
                if (dist >= 1.4D && random.nextFloat() < 0.45F) {
                    BloodStoneFeatureHelper.tryPlaceFlora(level, center, cursor, x, gy + colH + 1, z, "hematite_spurge");
                }
            }
        }
        return true;
    }
}
