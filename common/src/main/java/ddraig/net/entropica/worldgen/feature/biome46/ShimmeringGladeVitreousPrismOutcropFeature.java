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
 * Biome #46 Feature #7: Vitreous Prism Outcrop ({@code shimmering_glade_vitreous_outcrop}).
 *
 * <p>Pure-cube {@code entropica:vitreous_stone}, {@link Blocks#CALCITE}, and
 * {@code entropica:overgrown_aureate_calcite} sun-refracting rock spirelet ({@code 3-4} blocks
 * tall above terrain, {@code 0} bricks, {@code 0} tiles, {@code 0} stairs, {@code 0} fences).
 */
public class ShimmeringGladeVitreousPrismOutcropFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeVitreousPrismOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeVitreousPrismOutcropFeature() {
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        int baseY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    return false;
                }
            }
        }

        int spireHeight = 3 + random.nextInt(2); // 3..4 blocks tall above baseY
        for (int dy = 1; dy <= spireHeight; dy++) {
            cursor.set(ox, baseY + dy, oz);
            if (!Biome46FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState vitreous = Biome46FeatureHelper.vitreousStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureateCalcite = Biome46FeatureHelper.overgrownAureateCalcite();

        // 1. Anchor asymmetric pure-cube 3x3 mineral collar into terrain
        Direction[] horiz = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        Direction tallShoulderDir = horiz[random.nextInt(horiz.length)];
        Direction lowShoulderDir = tallShoulderDir.getClockWise();

        Biome46FeatureHelper.fillFoundationDown(level, center, cursor, ox, baseY, oz, calcite, vitreous, 4);

        for (Direction dir : horiz) {
            int sx = ox + dir.getStepX();
            int sz = oz + dir.getStepZ();
            int sgy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, sx, baseY, sz, 2, 2);
            if (sgy == Integer.MIN_VALUE) {
                continue;
            }
            int shoulderBase = Math.max(sgy, baseY - 1);
            BlockState baseCap = (dir == tallShoulderDir || dir == lowShoulderDir) ? calcite : aureateCalcite;
            Biome46FeatureHelper.fillFoundationDown(level, center, cursor, sx, shoulderBase, sz, calcite, baseCap, 3);

            if (dir == tallShoulderDir) {
                // Secondary 2-block prism facet beside the main spirelet
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, sx, baseY + 1, sz, aureateCalcite);
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, sx, baseY + 2, sz,
                        random.nextBoolean() ? vitreous : calcite);
            } else if (dir == lowShoulderDir || random.nextBoolean()) {
                // Stepped 1-block overgrown aureate calcite shoulder
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, sx, baseY + 1, sz,
                        random.nextBoolean() ? aureateCalcite : calcite);
            }
        }

        // 2. Central 3-4 block sun-refracting vitreous_stone & calcite prism spirelet
        for (int dy = 1; dy <= spireHeight; dy++) {
            BlockState spireMat;
            if (dy == 1) {
                spireMat = random.nextBoolean() ? aureateCalcite : calcite;
            } else if (dy == spireHeight) {
                spireMat = vitreous;
            } else {
                spireMat = (dy % 2 == 0) ? vitreous : calcite;
            }
            Biome46FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + dy, oz, spireMat);
        }

        // 3. Single crystalline bloom nestled at the sunlit mineral foot
        Direction bloomSide = tallShoulderDir.getOpposite();
        int bx = ox + bloomSide.getStepX() * 2;
        int bz = oz + bloomSide.getStepZ() * 2;
        int bgy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, bx, baseY, bz, 1, 2);
        if (bgy != Integer.MIN_VALUE) {
            BlockState bloom = random.nextBoolean()
                    ? Biome46FeatureHelper.shimmerpetal()
                    : Biome46FeatureHelper.shimmeringMirageBlossom();
            Biome46FeatureHelper.tryPlaceGladeFlora(level, center, cursor, bx, bgy + 1, bz, bloom);
        }

        return true;
    }
}
