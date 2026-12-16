package ddraig.net.entropica.worldgen.feature.biome36;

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
 * Biome #36 Feature #7: Deep-Sea Slate Chasm Arch ({@code cold_abyssal_chasm_deep_sea_slate_chasm_arch}).
 * Builds a weather- and water-worn full-cube {@code deep_sea_slate} and {@code Blocks.BASALT} arch
 * spanning 7-10 blocks over cavern terrain or water, draped underneath with mixed-growth
 * {@code abyss_rime_tendril} ({@code _plant} + tip) and {@code abyssal_weeproot}.
 */
public class DeepSeaSlateChasmArchFeature extends Feature<NoneFeatureConfiguration> {

    public DeepSeaSlateChasmArchFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 9, oz - 9)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 9, oz + 9)) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int span = 7 + random.nextInt(4); // 7..10 blocks
        int halfA = span / 2;
        int halfB = span - halfA;

        int ax = ox - (alongX ? halfA : 0);
        int az = oz - (alongX ? 0 : halfA);
        int bx = ox + (alongX ? halfB : 0);
        int bz = oz + (alongX ? 0 : halfB);

        int gyCenter = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor, ox, origin.getY(), oz, 14, 18);
        if (gyCenter == Integer.MIN_VALUE) {
            return false;
        }
        int gyA = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor, ax, gyCenter, az, 5, 6);
        int gyB = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor, bx, gyCenter, bz, 5, 6);
        if (gyA == Integer.MIN_VALUE || gyB == Integer.MIN_VALUE || Math.abs(gyA - gyB) > 5) {
            return false;
        }

        int baseY = Math.max(gyA, gyB);
        int rise = 4 + random.nextInt(3); // 4..6 blocks arch rise
        if (baseY + rise + 3 >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(ox, baseY + rise, oz);
        if (!Biome36FeatureHelper.isPassThroughOrWater(level.getBlockState(cursor))) {
            return false;
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState basaltY = Biome36FeatureHelper.basalt(Direction.Axis.Y);
        BlockState basaltSpan = Biome36FeatureHelper.basalt(alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();

        // Anchor both piers firmly into cave ground
        for (int end = 0; end < 2; end++) {
            int px = (end == 0) ? ax : bx;
            int pz = (end == 0) ? az : bz;
            int py = (end == 0) ? gyA : gyB;
            for (int w = -1; w <= 1; w++) {
                int wx = alongX ? px : (px + w);
                int wz = alongX ? (pz + w) : pz;
                Biome36FeatureHelper.fillFoundationDown(level, center, cursor, wx, baseY, wz, slate,
                        w == 0 ? slate : basaltY, Math.max(4, (baseY - py) + 3));
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, wx, baseY + 1, wz, w == 0 ? slate : basaltY);
            }
        }

        int[] soffitYs = new int[span + 1];
        for (int step = 0; step <= span; step++) {
            double u = (2.0D * step / (double) span) - 1.0D; // -1..+1
            double archCurve = Math.max(0.0D, 1.0D - u * u);
            int yArch = baseY + (int) Math.round(rise * archCurve);
            soffitYs[step] = yArch;

            int sx = ax + (alongX ? step : 0);
            int sz = az + (alongX ? 0 : step);

            int halfWidth = (Math.abs(u) > 0.62D || Math.abs(u) < 0.22D) ? 1 : 0;
            for (int w = -1; w <= 1; w++) {
                if (Math.abs(w) > halfWidth && random.nextBoolean()) {
                    continue;
                }
                int wx = alongX ? sx : (sx + w);
                int wz = alongX ? (sz + w) : sz;

                BlockState lowerSeg = (Math.abs(u) > 0.65D && w != 0) ? basaltY : slate;
                BlockState upperSeg = (Math.abs(u) < 0.45D && w == 0) ? basaltSpan
                        : (random.nextInt(5) == 0 ? packedIce : slate);

                Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, yArch, wz, lowerSeg);
                Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, yArch + 1, wz, upperSeg);
                if (Math.abs(u) > 0.55D) {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, Math.max(baseY + 1, yArch - 1), wz, slate);
                    soffitYs[step] = Math.min(soffitYs[step], Math.max(baseY + 1, yArch - 1));
                } else if (w == 0 && random.nextInt(3) == 0) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, wx, yArch + 2, wz, moss);
                }
            }
        }

        // Drape mixed-growth abyss_rime_tendril (_plant + tip) and abyssal_weeproot under the arch span
        int midStep = span / 2;
        Biome36FeatureHelper.tryHangTendrilDirect(level, center, cursor, random,
                ax + (alongX ? midStep : 0), soffitYs[midStep] - 1, az + (alongX ? 0 : midStep),
                2 + random.nextInt(2));

        int weeprootStep = Math.max(2, midStep - 1);
        Biome36FeatureHelper.tryHangWeeprootDirect(level, center, cursor, random,
                ax + (alongX ? weeprootStep : 0), soffitYs[weeprootStep] - 1, az + (alongX ? 0 : weeprootStep),
                1 + random.nextInt(3));

        for (int step = 2; step <= span - 2; step++) {
            if (step == midStep || step == weeprootStep) {
                continue;
            }
            int sx = ax + (alongX ? step : 0);
            int sz = az + (alongX ? 0 : step);
            int hangY = soffitYs[step] - 1;
            if ((step & 1) == 0) {
                Biome36FeatureHelper.tryHangTendril(level, center, cursor, random, sx, hangY, sz, 1 + random.nextInt(3));
            } else {
                Biome36FeatureHelper.tryHangWeeproot(level, center, cursor, random, sx, hangY, sz, 1 + random.nextInt(2));
            }
        }
        return true;
    }
}
