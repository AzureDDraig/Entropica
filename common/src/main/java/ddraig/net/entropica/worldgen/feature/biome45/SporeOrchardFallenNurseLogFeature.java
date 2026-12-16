package ddraig.net.entropica.worldgen.feature.biome45;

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
 * Biome #45 Feature #5: Fallen Spore-Wood Nurse Log ({@code spore_orchard_fallen_nurse_log}).
 *
 * <p>Horizontal ({@code AXIS=X} or {@code Z}, {@code 4-6} blocks long) ground-draped fallen
 * {@code spore_wood_log} nurse log topped with {@code vitae_moss} / {@code moss_carpet},
 * {@code 1-2} {@code brown_mushroom} / {@code red_mushroom} / {@code verdant_parasol_mushroom},
 * and side-mounted {@code spore_fungal_shelf_cap} brackets.
 */
public class SporeOrchardFallenNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardFallenNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardFallenNurseLogFeature() {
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int baseGroundY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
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
            int gy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, px, baseGroundY, pz, 1, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGroundY) > 1) {
                return false;
            }
            cursor.set(px, gy + 1, pz);
            if (!Biome45FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
            segX[i] = px;
            segY[i] = gy + 1;
            segZ[i] = pz;
        }

        // Prevent gentle slopes from making consecutive segments jump by > 1 block
        for (int i = 1; i < length; i++) {
            if (Math.abs(segY[i] - segY[i - 1]) > 1) {
                return false;
            }
        }

        BlockState logHoriz = Biome45FeatureHelper.sporeWoodLog(axis);
        BlockState barkHoriz = Biome45FeatureHelper.sporeWood(axis);
        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();

        List<Integer> logSegments = new ArrayList<>(length);
        int mossyRottedIdx = (length >= 5 && random.nextBoolean()) ? (length - 2) : -1;

        for (int i = 0; i < length; i++) {
            BlockState bedSoil = (i % 2 == 0) ? loam : vitaeMoss;
            Biome45FeatureHelper.fillFoundationDown(
                    level, center, cursor, segX[i], segY[i] - 1, segZ[i], overgrown, bedSoil, 2);

            if (i == mossyRottedIdx) {
                // One deeply moss-blanketed nurse segment where mushrooms root directly into vitae_moss
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, segX[i], segY[i], segZ[i], vitaeMoss);
            } else {
                BlockState logBlock = (i == 0) ? barkHoriz : logHoriz;
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, segX[i], segY[i], segZ[i], logBlock);
                logSegments.add(i);
            }
        }

        // Top 1-2 segments with moss_carpet and 1-2 mushrooms (verdant_parasol_mushroom / brown / red mushroom)
        int targetTopMushrooms = 1 + random.nextInt(2); // 1..2
        int placedMushrooms = 0;

        if (mossyRottedIdx >= 0) {
            int mx = segX[mossyRottedIdx];
            int my = segY[mossyRottedIdx] + 1;
            int mz = segZ[mossyRottedIdx];
            if (Biome45FeatureHelper.tryPlaceOrchardFlora(
                    level, center, cursor, mx, my, mz, Biome45FeatureHelper.verdantParasolMushroom())) {
                placedMushrooms++;
            }
        }

        for (int i = 0; i < length; i++) {
            if (i == mossyRottedIdx) {
                continue;
            }
            int tx = segX[i];
            int ty = segY[i] + 1;
            int tz = segZ[i];
            cursor.set(tx, ty, tz);
            if (!level.getBlockState(cursor).isAir()) {
                continue;
            }
            if (placedMushrooms < targetTopMushrooms && i > 0 && i < length - 1) {
                BlockState topShroom = pickLogTopMushroom(level, tx, ty, tz, random);
                if (topShroom != null) {
                    Biome45FeatureHelper.safeSetBlock(level, center, cursor, tx, ty, tz, topShroom);
                    placedMushrooms++;
                    continue;
                }
            }
            if (random.nextBoolean()) {
                Biome45FeatureHelper.safeSetSoft(level, center, cursor, tx, ty, tz, mossCarpet);
            }
        }

        // Ensure at least 1-2 brown/red/verdant mushrooms along the moist duff right beside the nurse log if needed
        for (int i = 1; i < length && placedMushrooms < targetTopMushrooms; i++) {
            Direction flank = (i % 2 == 0) ? sideA : sideB;
            int fx = segX[i] + flank.getStepX();
            int fz = segZ[i] + flank.getStepZ();
            int fy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, fx, segY[i] - 1, fz, 1, 1);
            if (fy != Integer.MIN_VALUE) {
                BlockState shroom = switch (random.nextInt(3)) {
                    case 0 -> Blocks.BROWN_MUSHROOM.defaultBlockState();
                    case 1 -> Blocks.RED_MUSHROOM.defaultBlockState();
                    default -> Biome45FeatureHelper.verdantParasolMushroom();
                };
                if (Biome45FeatureHelper.tryPlaceOrchardFlora(level, center, cursor, fx, fy + 1, fz, shroom)) {
                    placedMushrooms++;
                }
            }
        }

        // Side-mounted spore_fungal_shelf_cap brackets on both flanks of the horizontal log
        int targetShelves = 2 + random.nextInt(2); // 2..3
        int placedShelves = 0;
        for (int idx : logSegments) {
            if (placedShelves >= targetShelves) {
                break;
            }
            Direction primarySide = ((idx & 1) == 0) ? sideA : sideB;
            if (Biome45FeatureHelper.tryMountFungalShelf(
                    level, center, cursor, segX[idx], segY[idx], segZ[idx], primarySide)) {
                placedShelves++;
            } else if (Biome45FeatureHelper.tryMountFungalShelf(
                    level, center, cursor, segX[idx], segY[idx], segZ[idx], primarySide.getOpposite())) {
                placedShelves++;
            }
        }

        return true;
    }

    private static BlockState pickLogTopMushroom(WorldGenLevel level, int x, int y, int z, RandomSource random) {
        List<BlockState> candidates = List.of(
                Blocks.BROWN_MUSHROOM.defaultBlockState(),
                Blocks.RED_MUSHROOM.defaultBlockState(),
                Biome45FeatureHelper.yellowSporePod()
        );
        int start = random.nextInt(candidates.size());
        BlockPos pos = new BlockPos(x, y, z);
        for (int i = 0; i < candidates.size(); i++) {
            BlockState cand = candidates.get((start + i) % candidates.size());
            if (Biome45FeatureHelper.isHeadlessTestLevel(level)) {
                return cand;
            }
            try {
                if (cand.canSurvive(level, pos)) {
                    return cand;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
