package ddraig.net.entropica.worldgen.feature.biome46;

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
 * Biome #46 Feature #5: Fallen Birch Nurse Log ({@code shimmering_glade_fallen_birch_log}).
 *
 * <p>Horizontal ({@code AXIS=X} or {@code Z}, {@code 4-6} blocks long) ground-draped fallen
 * {@link Blocks#BIRCH_LOG} nurse log dusted with {@code entropica:vitae_moss} /
 * {@link Blocks#MOSS_CARPET} and flanked by {@code entropica:shimmerpetal} &amp;
 * {@code entropica:amber_nectar_blossom} — favorite sunlit glade perch of {@code Mossy-Log Owls}
 * and {@code Mossy Bark-Chameleons}.
 */
public class ShimmeringGladeFallenBirchLogFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeFallenBirchLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeFallenBirchLogFeature() {
        super(NoneFeatureConfiguration.CODEC);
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int baseGroundY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseGroundY == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        Direction stepDir = alongX ? Direction.EAST : Direction.SOUTH;
        Direction sideA = alongX ? Direction.NORTH : Direction.WEST;
        Direction sideB = sideA.getOpposite();

        int length = 4 + random.nextInt(3); // 4..6 blocks long
        int startOffset = -(length / 2);

        int[] segX = new int[length];
        int[] segY = new int[length];
        int[] segZ = new int[length];

        for (int i = 0; i < length; i++) {
            int t = startOffset + i;
            int px = ox + stepDir.getStepX() * t;
            int pz = oz + stepDir.getStepZ() * t;
            int gy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, px, baseGroundY, pz, 1, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGroundY) > 1) {
                return false;
            }
            cursor.set(px, gy + 1, pz);
            if (!Biome46FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
            segX[i] = px;
            segY[i] = gy + 1;
            segZ[i] = pz;
        }

        for (int i = 1; i < length; i++) {
            if (Math.abs(segY[i] - segY[i - 1]) > 1) {
                return false;
            }
        }

        BlockState birchHoriz = Biome46FeatureHelper.birchLog(axis);
        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();
        BlockState aureateCalcite = Biome46FeatureHelper.overgrownAureateCalcite();
        BlockState overgrown = Biome46FeatureHelper.overgrownStone();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();

        // Optional single moss-softened decayed segment near one end on 5-6 block logs
        int mossySegmentIdx = (length >= 5 && random.nextBoolean()) ? (length - 2) : -1;

        for (int i = 0; i < length; i++) {
            BlockState bedSoil = ((i & 1) == 0) ? vitaeMoss : aureateCalcite;
            Biome46FeatureHelper.fillFoundationDown(
                    level, center, cursor, segX[i], segY[i] - 1, segZ[i], overgrown, bedSoil, 2);

            if (i == mossySegmentIdx) {
                Biome46FeatureHelper.safeSetBlock(level, center, cursor, segX[i], segY[i], segZ[i], vitaeMoss);
            } else {
                Biome46FeatureHelper.safeSetBlock(level, center, cursor, segX[i], segY[i], segZ[i], birchHoriz);
            }
        }

        // Dust 1-3 segments with moss_carpet while leaving open birch bark perch spots for Owls & Chameleons
        int carpetsPlaced = 0;
        for (int i = 0; i < length; i++) {
            if (i == mossySegmentIdx) {
                if (random.nextBoolean()) {
                    Biome46FeatureHelper.tryPlaceGladeFlora(
                            level, center, cursor, segX[i], segY[i] + 1, segZ[i], Biome46FeatureHelper.shimmerpetal());
                }
                continue;
            }
            if ((i == 0 || random.nextInt(3) == 0) && carpetsPlaced < 2) {
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, segX[i], segY[i] + 1, segZ[i], mossCarpet);
                carpetsPlaced++;
            }
        }

        // Flank both sides of the nurse log with 2-4 shimmerpetal & amber_nectar_blossom blooms
        int targetFlankBlooms = 2 + random.nextInt(3); // 2..4
        int placedBlooms = 0;
        for (int pass = 0; pass < 2 && placedBlooms < targetFlankBlooms; pass++) {
            for (int i = 0; i < length && placedBlooms < targetFlankBlooms; i++) {
                Direction flank = (((i + pass) & 1) == 0) ? sideA : sideB;
                int fx = segX[i] + flank.getStepX();
                int fz = segZ[i] + flank.getStepZ();
                int fy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, fx, segY[i] - 1, fz, 1, 1);
                if (fy == Integer.MIN_VALUE || Math.abs(fy - (segY[i] - 1)) > 1) {
                    continue;
                }
                Biome46FeatureHelper.fillFoundationDown(level, center, cursor, fx, fy, fz, overgrown, vitaeMoss, 2);
                BlockState bloom = ((placedBlooms & 1) == 0)
                        ? Biome46FeatureHelper.shimmerpetal()
                        : Biome46FeatureHelper.amberNectarBlossom();
                if (Biome46FeatureHelper.tryPlaceGladeFlora(level, center, cursor, fx, fy + 1, fz, bloom)) {
                    placedBlooms++;
                }
            }
        }

        return true;
    }
}
