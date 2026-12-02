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
 * Biome #33 Feature #7: Natural Blood-Stone &amp; Quartz Arch ({@code blood_stone_ridges_quartz_arch}).
 * Wind-carved full-cube arch of Sanguine Stone &amp; Red Terracotta striped with Calcite &amp; Smooth Quartz,
 * draped underneath with mixed-growth Sanguine Cliff-Tendrils (0 bricks, 0 stairs/slabs!).
 */
public class BloodStoneQuartzArchFeature extends Feature<NoneFeatureConfiguration> {

    public BloodStoneQuartzArchFeature(Codec<NoneFeatureConfiguration> codec) {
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
        boolean alongX = random.nextBoolean();
        int halfSpan = 4;
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int leftX = ox + (alongX ? -halfSpan : 0);
        int leftZ = oz + (alongX ? 0 : -halfSpan);
        int rightX = ox + (alongX ? halfSpan : 0);
        int rightZ = oz + (alongX ? 0 : halfSpan);

        int gyL = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, leftX, origin.getY(), leftZ, 5, 7);
        int gyR = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, rightX, origin.getY(), rightZ, 5, 7);
        if (gyL == Integer.MIN_VALUE || gyR == Integer.MIN_VALUE || Math.abs(gyL - gyR) > 4) {
            return false;
        }

        int baseY = Math.min(gyL, gyR);
        int archH = 6;
        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState redTerra = Blocks.RED_TERRACOTTA.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();

        for (int s = -halfSpan; s <= halfSpan; s++) {
            double u = s / (double) halfSpan;
            int topDy = archH - (int) Math.round(u * u * 2.0D);
            int openTopDy = (Math.abs(s) <= 2) ? (archH - 2 - (Math.abs(s) == 2 ? 1 : 0)) : 0;

            for (int w = -1; w <= 1; w++) {
                if (Math.abs(w) == 1 && Math.abs(s) == 0 && random.nextBoolean()) continue;
                int x = ox + (alongX ? s : w);
                int z = oz + (alongX ? w : s);

                if (Math.abs(s) >= 3) {
                    BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, baseY, z, redTerra, sStone, 5);
                }
                for (int dy = Math.max(1, openTopDy + 1); dy <= topDy; dy++) {
                    BlockState st = ((dy + s) % 3 == 0) ? (dy % 2 == 0 ? quartz : calcite)
                            : (dy % 2 == 0 ? sStone : redTerra);
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, baseY + dy, z, st);
                }

                // Hang mixed-growth Sanguine Cliff-Tendrils from arch soffit!
                if (openTopDy >= 2 && w == 0 && random.nextFloat() < 0.75F) {
                    BloodStoneFeatureHelper.tryHangMixedCliffTendril(
                            level, center, cursor, random, x, baseY + openTopDy, z, 1 + random.nextInt(3));
                }
            }
        }
        return true;
    }
}
