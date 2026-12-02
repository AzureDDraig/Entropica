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
 * Biome #33 Feature #2: Clinging Sanguine-Pine Ridge Stand ({@code blood_stone_ridges_clinging_pine_stand}).
 * Cluster of 2-3 S-curved 1x1 Sanguine Red-Pines gripping Sanguine Stone &amp; Calcite ledges.
 */
public class ClingingSanguinePineStandFeature extends Feature<NoneFeatureConfiguration> {

    public ClingingSanguinePineStandFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - 7, oz - 7)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + 7, oz + 7)) {
            return false;
        }

        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState moss = BloodStoneFeatureHelper.crimsonRidgeMoss();
        BlockState logY = BloodStoneFeatureHelper.sanguinePineLog(Direction.Axis.Y);
        BlockState woodY = BloodStoneFeatureHelper.sanguinePineWood(Direction.Axis.Y);
        BlockState leaves = BloodStoneFeatureHelper.sanguinePineLeaves();

        int count = 1 + random.nextInt(2);
        int placedTrees = 0;
        int[][] offsets = {{0, 0}, {4, -3}};
        int[] treeX = new int[count];
        int[] treeZ = new int[count];
        int[] treeGy = new int[count];

        // Pass 1: Establish all root pads BEFORE placing any trunks or leaves
        for (int t = 0; t < count; t++) {
            int tx = ox + offsets[t][0];
            int tz = oz + offsets[t][1];
            int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx, origin.getY(), tz, 5, 7);
            treeX[t] = tx;
            treeZ[t] = tz;
            treeGy[t] = gy;
            if (gy == Integer.MIN_VALUE || gy + 14 >= level.getMaxY() - 1) {
                treeGy[t] = Integer.MIN_VALUE;
                continue;
            }
            boolean jammedAgainstCliff = false;
            for (Direction cand : Direction.Plane.HORIZONTAL) {
                int ngy = BloodStoneFeatureHelper.findGroundYNear(
                        level, center, cursor, tx + cand.getStepX() * 2, gy, tz + cand.getStepZ() * 2, 6, 4);
                if (ngy != Integer.MIN_VALUE && ngy - gy > 4) {
                    jammedAgainstCliff = true;
                    break;
                }
            }
            if (jammedAgainstCliff) {
                treeGy[t] = Integer.MIN_VALUE;
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int mgy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx + dx, gy, tz + dz, 2, 3);
                    if (mgy != Integer.MIN_VALUE && Math.abs(mgy - gy) <= 2) {
                        BlockState cap = (dx == 0 && dz == 0) ? sStone
                                : (random.nextBoolean() ? moss : Blocks.CALCITE.defaultBlockState());
                        BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, mgy, tz + dz, sStone, cap, 3);
                    }
                }
            }
        }

        // Pass 2: Place S-curved trunks leaning away from steep uphill cliff walls, with raised boughs (dy >= 5)
        for (int t = 0; t < count; t++) {
            int gy = treeGy[t];
            if (gy == Integer.MIN_VALUE) continue;
            int tx = treeX[t];
            int tz = treeZ[t];
            int h = 9 + random.nextInt(4);

            // Pick lean direction away from the highest adjacent cliff wall (outward over the drop)
            Direction outward = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int lowestAdj = Integer.MAX_VALUE;
            for (Direction cand : Direction.Plane.HORIZONTAL) {
                int ngy = BloodStoneFeatureHelper.findGroundYNear(
                        level, center, cursor, tx + cand.getStepX() * 2, gy, tz + cand.getStepZ() * 2, 4, 4);
                if (ngy != Integer.MIN_VALUE && ngy < lowestAdj) {
                    lowestAdj = ngy;
                    outward = cand;
                }
            }

            int cx = tx;
            int cz = tz;
            for (int dy = 0; dy <= h; dy++) {
                if (dy == h / 3) {
                    cx += outward.getStepX();
                    cz += outward.getStepZ();
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, cx, gy + dy, cz, woodY);
                } else if (dy == (2 * h) / 3) {
                    cx -= outward.getStepX();
                    cz -= outward.getStepZ();
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, cx, gy + dy, cz, woodY);
                } else {
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, cx, gy + dy, cz, logY);
                }

                if (dy >= 5 && (dy - 5) % 2 == 0) {
                    int r = (dy >= h - 1) ? 1 : 2;
                    for (int lx = -r; lx <= r; lx++) {
                        for (int lz = -r; lz <= r; lz++) {
                            if (Math.abs(lx) + Math.abs(lz) <= r + 1) {
                                int px = cx + lx;
                                int py = gy + dy;
                                int pz = cz + lz;
                                // Keep clearance above rising mountain ground and away from cliff overhangs
                                cursor.set(px, py - 1, pz);
                                boolean clearBelow = !BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor));
                                cursor.set(px, py + 1, pz);
                                boolean clearAbove = !BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor));
                                if (clearBelow && clearAbove) {
                                    BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, px, py, pz, leaves);
                                }
                            }
                        }
                    }
                }
            }
            BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, cx, gy + h + 1, cz, leaves);
            BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, cx + 1, gy + h + 1, cz, leaves);
            BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, cx - 1, gy + h + 1, cz, leaves);
            BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, cx, gy + h + 1, cz + 1, leaves);
            BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, cx, gy + h + 1, cz - 1, leaves);
            placedTrees++;
        }

        if (placedTrees == 0) {
            return false;
        }

        for (int i = 0; i < 5; i++) {
            int fx = ox + random.nextInt(9) - 4;
            int fz = oz + random.nextInt(9) - 4;
            int fgy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, fx, origin.getY(), fz, 4, 5);
            if (fgy != Integer.MIN_VALUE) {
                BloodStoneFeatureHelper.tryPlaceFlora(level, center, cursor, fx, fgy + 1, fz,
                        i % 2 == 0 ? "hematite_spurge" : "crimson_vein_fern");
            }
        }
        return true;
    }
}
