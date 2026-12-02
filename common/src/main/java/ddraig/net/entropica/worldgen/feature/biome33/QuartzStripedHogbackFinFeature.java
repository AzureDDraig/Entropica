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
 * Biome #33 Feature #3: Quartz-Striped Sanguine Hogback Fin ({@code blood_stone_ridges_quartz_hogback_fin}).
 * Steep full-cube ridge spine of Red Terracotta &amp; Sanguine Stone striped with Calcite &amp; Smooth Quartz.
 */
public class QuartzStripedHogbackFinFeature extends Feature<NoneFeatureConfiguration> {

    public QuartzStripedHogbackFinFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 6, 8);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - 7, oz - 7)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + 7, oz + 7)) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int halfLen = 4 + random.nextInt(3);
        int peakH = 5 + random.nextInt(3);

        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState redTerra = Blocks.RED_TERRACOTTA.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState aegis = BloodStoneFeatureHelper.aegisPlatedStone();

        for (int s = -halfLen; s <= halfLen; s++) {
            double norm = 1.0D - (Math.abs(s) / (double) (halfLen + 1));
            int colH = Math.max(1, (int) Math.round(peakH * norm));
            int halfW = norm > 0.55D ? 2 : 1;

            for (int w = -halfW; w <= halfW; w++) {
                int x = ox + (alongX ? s : w);
                int z = oz + (alongX ? w : s);
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 4, 6);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 5) continue;

                int localH = Math.max(1, colH - Math.abs(w) * 2);
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, redTerra, sStone, 4);
                for (int dy = 1; dy <= localH; dy++) {
                    int stripe = Math.floorMod(s + dy * 2, 5);
                    BlockState st = switch (stripe) {
                        case 0 -> quartz;
                        case 1 -> calcite;
                        case 2 -> aegis;
                        case 3 -> sStone;
                        default -> redTerra;
                    };
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, gy + dy, z, st);
                }
                if (Math.abs(w) == halfW && random.nextFloat() < 0.35F) {
                    BloodStoneFeatureHelper.tryPlaceFlora(level, center, cursor, x, gy + localH + 1, z,
                            random.nextBoolean() ? "hematite_spurge" : "red_algae");
                }
            }
        }
        return true;
    }
}
