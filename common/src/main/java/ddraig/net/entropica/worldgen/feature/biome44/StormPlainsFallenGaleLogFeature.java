package ddraig.net.entropica.worldgen.feature.biome44;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #44 Feature #6: Fallen Gale Log ({@code storm_swept_plains_fallen_gale_log}).
 * Places a sideways horizontal ({@link Direction.Axis#X} or {@link Direction.Axis#Z}) fallen
 * Oak or Zephyr-Ash log (4-6 blocks long) resting on solid ground beside an exposed uprooted
 * horizontal root stump and 1-2 {@code gale_thistle} plants. Zero vertical {@code Axis.Y} logs.
 */
public class StormPlainsFallenGaleLogFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsFallenGaleLogFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 4 >= level.getMaxY() - 2) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis mainAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        Direction.Axis crossAxis = alongX ? Direction.Axis.Z : Direction.Axis.X;
        boolean useZephyrAsh = random.nextBoolean();

        BlockState logMain = useZephyrAsh
                ? Biome44FeatureHelper.zephyrAshLog(mainAxis)
                : Biome44FeatureHelper.oakLog(mainAxis);
        BlockState logCross = useZephyrAsh
                ? Biome44FeatureHelper.zephyrAshLog(crossAxis)
                : Biome44FeatureHelper.oakLog(crossAxis);

        int len = 4 + random.nextInt(3); // 4..6 blocks long
        int startOffset = -2;
        int totalSpan = len + 2; // index 0 = exposed root stump, index 1 = wind-snapped gap, 2..len+1 = fallen trunk

        for (int i = 0; i < totalSpan; i++) {
            int step = startOffset + i;
            int sx = ox + (alongX ? step : 0);
            int sz = oz + (alongX ? 0 : step);
            int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, sx, baseY, sz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 1) {
                return false;
            }
            cursor.set(sx, baseY + 1, sz);
            if (!Biome44FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState overgrown = Biome44FeatureHelper.overgrownStone();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState thistle = Biome44FeatureHelper.galeThistle();

        // 1. Exposed uprooted storm-sheared root stump at startOffset (strictly horizontal axes!)
        int stumpX = ox + (alongX ? startOffset : 0);
        int stumpZ = oz + (alongX ? 0 : startOffset);
        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, stumpX, baseY, stumpZ, andesite, coarseDirt, 3);
        Biome44FeatureHelper.safeSetBlock(level, center, cursor, stumpX, baseY + 1, stumpZ, logMain);

        Direction crossSide = alongX ? Direction.SOUTH : Direction.EAST;
        int rootSideX = stumpX + crossSide.getStepX();
        int rootSideZ = stumpZ + crossSide.getStepZ();
        int rgy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, rootSideX, baseY, rootSideZ, 1, 2);
        if (rgy != Integer.MIN_VALUE && Math.abs(rgy - baseY) <= 1) {
            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, rootSideX, baseY, rootSideZ, andesite, coarseDirt, 2);
            Biome44FeatureHelper.safeSetSoft(level, center, cursor, rootSideX, baseY + 1, rootSideZ, logCross);
        }

        // 2. Wind-torn soil scar in the 1-block snap gap between root stump and trunk
        int gapX = ox + (alongX ? (startOffset + 1) : 0);
        int gapZ = oz + (alongX ? 0 : (startOffset + 1));
        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, gapX, baseY, gapZ, andesite, coarseDirt, 3);

        // 3. Sideways horizontal 4-6 block fallen trunk resting solidly on ground
        List<int[]> flankCandidates = new ArrayList<>();
        flankCandidates.add(new int[]{stumpX - crossSide.getStepX(), stumpZ - crossSide.getStepZ()});

        for (int i = 0; i < len; i++) {
            int step = startOffset + 2 + i;
            int lx = ox + (alongX ? step : 0);
            int lz = oz + (alongX ? 0 : step);
            BlockState bed = (i == 0 || i == len - 1) ? coarseDirt : overgrown;
            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, lx, baseY, lz, andesite, bed, 3);
            Biome44FeatureHelper.safeSetBlock(level, center, cursor, lx, baseY + 1, lz, logMain);

            flankCandidates.add(new int[]{lx + crossSide.getStepX(), lz + crossSide.getStepZ()});
            flankCandidates.add(new int[]{lx - crossSide.getStepX(), lz - crossSide.getStepZ()});
        }

        // 4. Sprout 1-2 Gale-Thistles sheltered beside the fallen log and root stump
        int targetThistles = 1 + random.nextInt(2); // 1..2
        int placedThistles = 0;
        int startIdx = random.nextInt(flankCandidates.size());
        for (int i = 0; i < flankCandidates.size() && placedThistles < targetThistles; i++) {
            int[] spot = flankCandidates.get((startIdx + i * 2) % flankCandidates.size());
            int tgy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, spot[0], baseY, spot[1], 1, 2);
            if (tgy != Integer.MIN_VALUE && Math.abs(tgy - baseY) <= 1) {
                cursor.set(spot[0], tgy, spot[1]);
                if (!Biome44FeatureHelper.isPrairieFloraSoil(level.getBlockState(cursor))) {
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, spot[0], tgy, spot[1], andesite, overgrown, 2);
                }
                if (Biome44FeatureHelper.tryPlacePrairieFlower(level, center, cursor, spot[0], tgy + 1, spot[1], thistle)) {
                    placedThistles++;
                }
            }
        }

        return true;
    }
}
