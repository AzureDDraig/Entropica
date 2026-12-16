package ddraig.net.entropica.worldgen.feature.biome39;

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
 * Biome #39 Feature #1: Split Fulgurite-Pine Clump ({@code static_steppe_split_fulgurite_pine_clump}).
 * Places a stunted 6-9 block {@code fulgurite_pine_log} tree with a lightning-split forked twin
 * trunk (2 stepped pure-cube log forks), layered {@code fulgurite_pine_leaves} crowns, and 1-3
 * directional {@code static_fungal_shelf_cap} brackets facing outward on cardinal trunk sides.
 */
public class SplitFulguritePineClumpFeature extends Feature<NoneFeatureConfiguration> {

    public SplitFulguritePineClumpFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int groundY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        int height = 6 + random.nextInt(4); // 6..9 blocks tall
        if (groundY == Integer.MIN_VALUE || groundY + height + 3 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome39FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState turfStone = Biome39FeatureHelper.steppeTurfStone();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState shatteredFulgurite = Biome39FeatureHelper.shatteredFulgurite();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();
        BlockState logY = Biome39FeatureHelper.fulguritePineLog(Direction.Axis.Y);
        BlockState leaves = Biome39FeatureHelper.fulguritePineLeaves();

        // Grounded steppe_turf_stone & coarse_dirt root collar with a lightning-scarred root stone
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 4) {
                    continue;
                }
                int ry = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, groundY, oz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap = (dx == 0 && dz == 0) ? coarseDirt
                            : (distSq == 1 && random.nextInt(4) == 0 ? shatteredFulgurite
                            : (random.nextInt(4) == 0 ? coarseDirt : turfStone));
                    Biome39FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, ry, oz + dz, stoneFill, cap, 3);
                }
            }
        }

        Direction forkDirA = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction forkDirB = random.nextInt(3) == 0 ? forkDirA.getClockWise() : forkDirA.getOpposite();
        BlockState logAxisA = Biome39FeatureHelper.fulguritePineLog(forkDirA.getAxis());
        BlockState logAxisB = Biome39FeatureHelper.fulguritePineLog(forkDirB.getAxis());

        int splitY = (height <= 7) ? 2 : 3;
        List<int[]> lowerTrunkLogs = new ArrayList<>();

        // Shared lower vertical trunk before lightning split
        for (int dy = 0; dy <= splitY; dy++) {
            Biome39FeatureHelper.safeSetBlock(level, center, cursor, ox, groundY + dy, oz, logY);
            if (dy >= 1) {
                lowerTrunkLogs.add(new int[]{ox, groundY + dy, oz});
            }
        }

        // Low root buttress on one non-fork side
        Direction braceDir = forkDirA.getCounterClockWise();
        Biome39FeatureHelper.safeSetSoft(level, center, cursor,
                ox + braceDir.getStepX(), groundY + 1, oz + braceDir.getStepZ(), logY);

        // Twin Fork A: taller primary fork stepping outward 1-2 blocks
        int topDyA = height;
        int midStepDyA = splitY + Math.max(2, (topDyA - splitY) / 2);
        int tipXA = ox;
        int tipZA = oz;
        Biome39FeatureHelper.safeSetBlock(level, center, cursor,
                ox + forkDirA.getStepX(), groundY + splitY, oz + forkDirA.getStepZ(), logAxisA);
        for (int dy = splitY + 1; dy <= topDyA; dy++) {
            int reach = (height >= 8 && dy >= midStepDyA) ? 2 : 1;
            if (height >= 8 && dy == midStepDyA) {
                Biome39FeatureHelper.safeSetBlock(level, center, cursor,
                        ox + forkDirA.getStepX(), groundY + dy, oz + forkDirA.getStepZ(), logAxisA);
            }
            tipXA = ox + forkDirA.getStepX() * reach;
            tipZA = oz + forkDirA.getStepZ() * reach;
            Biome39FeatureHelper.safeSetBlock(level, center, cursor, tipXA, groundY + dy, tipZA, logY);
            if (dy == splitY + 1) {
                lowerTrunkLogs.add(new int[]{tipXA, groundY + dy, tipZA});
            }
        }

        // Twin Fork B: secondary lightning-split fork stepping outward 1-2 blocks
        int topDyB = Math.max(splitY + 2, height - 1);
        int midStepDyB = splitY + Math.max(2, (topDyB - splitY) / 2);
        int tipXB = ox;
        int tipZB = oz;
        Biome39FeatureHelper.safeSetBlock(level, center, cursor,
                ox + forkDirB.getStepX(), groundY + splitY, oz + forkDirB.getStepZ(), logAxisB);
        for (int dy = splitY + 1; dy <= topDyB; dy++) {
            int reach = (height >= 9 && dy >= midStepDyB) ? 2 : 1;
            if (height >= 9 && dy == midStepDyB) {
                Biome39FeatureHelper.safeSetBlock(level, center, cursor,
                        ox + forkDirB.getStepX(), groundY + dy, oz + forkDirB.getStepZ(), logAxisB);
            }
            tipXB = ox + forkDirB.getStepX() * reach;
            tipZB = oz + forkDirB.getStepZ() * reach;
            Biome39FeatureHelper.safeSetBlock(level, center, cursor, tipXB, groundY + dy, tipZB, logY);
            if (dy == splitY + 1) {
                lowerTrunkLogs.add(new int[]{tipXB, groundY + dy, tipZB});
            }
        }

        // Layered fulgurite_pine_leaves conifer crowns around both forks (kept clear above lower trunk)
        int minCrownY = groundY + splitY + 2;
        placeLayeredPineCrown(level, center, cursor, random, tipXA, groundY + topDyA, tipZA, minCrownY, leaves, true);
        placeLayeredPineCrown(level, center, cursor, random, tipXB, groundY + topDyB, tipZB, minCrownY, leaves, false);

        // Attach 1-3 directional static_fungal_shelf_cap brackets facing outward on cardinal trunk sides
        int targetShelves = 1 + random.nextInt(3); // 1..3 brackets
        int placedShelves = 0;
        Direction[] cardinals = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        int dirOffset = random.nextInt(cardinals.length);

        for (int pass = 0; pass < lowerTrunkLogs.size() && placedShelves < targetShelves; pass++) {
            int[] logPos = lowerTrunkLogs.get((pass + random.nextInt(lowerTrunkLogs.size())) % lowerTrunkLogs.size());
            for (int d = 0; d < cardinals.length && placedShelves < targetShelves; d++) {
                Direction outward = cardinals[(dirOffset + pass + d) % cardinals.length];
                if (Biome39FeatureHelper.tryAttachStaticShelfCap(
                        level, center, cursor, logPos[0], logPos[1], logPos[2], outward)) {
                    placedShelves++;
                    break;
                }
            }
        }
        if (placedShelves == 0) {
            for (int[] logPos : lowerTrunkLogs) {
                for (Direction outward : cardinals) {
                    if (Biome39FeatureHelper.tryAttachStaticShelfCap(
                            level, center, cursor, logPos[0], logPos[1], logPos[2], outward)) {
                        placedShelves++;
                        break;
                    }
                }
                if (placedShelves > 0) {
                    break;
                }
            }
        }

        return true;
    }

    private static void placeLayeredPineCrown(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                              RandomSource random, int cx, int apexLogY, int cz,
                                              int minCrownY, BlockState leaves, boolean primary) {
        int lowTierY = Math.max(minCrownY, apexLogY - 2);
        // Lower tier: radius 2 conifer ring with trimmed corners
        if (lowTierY <= apexLogY - 1) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int distSq = dx * dx + dz * dz;
                    if (distSq <= 5 && !(Math.abs(dx) == 2 && Math.abs(dz) == 2)) {
                        if (distSq == 5 && random.nextInt(3) == 0) {
                            continue;
                        }
                        Biome39FeatureHelper.safeSetLeaf(level, center, cursor, cx + dx, lowTierY, cz + dz, leaves);
                    }
                }
            }
        }

        // Mid tier: compact 3x3 pad around upper fork log
        int midY = Math.max(minCrownY, apexLogY - 1);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!primary && Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) {
                    continue;
                }
                Biome39FeatureHelper.safeSetLeaf(level, center, cursor, cx + dx, midY, cz + dz, leaves);
            }
        }

        // Apex collar: cardinal cross around top log
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            Biome39FeatureHelper.safeSetLeaf(level, center, cursor,
                    cx + dir.getStepX(), apexLogY, cz + dir.getStepZ(), leaves);
        }

        // Conifer leader tip above apex log
        Biome39FeatureHelper.safeSetLeaf(level, center, cursor, cx, apexLogY + 1, cz, leaves);
        if (primary) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (random.nextBoolean()) {
                    Biome39FeatureHelper.safeSetLeaf(level, center, cursor,
                            cx + dir.getStepX(), apexLogY + 1, cz + dir.getStepZ(), leaves);
                }
            }
        }
    }
}
