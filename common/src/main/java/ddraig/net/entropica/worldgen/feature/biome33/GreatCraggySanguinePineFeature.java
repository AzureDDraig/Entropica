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
 * Biome #33 Feature #1: Great Craggy Sanguine Red-Pine ({@code blood_stone_ridges_great_sanguine_pine}).
 * Ancient 2x2 Sanguine Red-Pine with tiered crimson-maroon bough shelves, mixed-growth Sanguine Cliff-Tendrils,
 * and Crimson Vein-Ferns &amp; Sanguine Chalice-Blooms around its roots (100% pure cubes).
 */
public class GreatCraggySanguinePineFeature extends Feature<NoneFeatureConfiguration> {

    public GreatCraggySanguinePineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int tx = origin.getX();
        int tz = origin.getZ();
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, tx - 8, tz - 8)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, tx + 9, tz + 9)) {
            return false;
        }

        int g00 = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx, origin.getY(), tz, 5, 8);
        int g10 = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx + 1, origin.getY(), tz, 5, 8);
        int g01 = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx, origin.getY(), tz + 1, 5, 8);
        int g11 = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx + 1, origin.getY(), tz + 1, 5, 8);
        if (g00 == Integer.MIN_VALUE || g10 == Integer.MIN_VALUE || g01 == Integer.MIN_VALUE || g11 == Integer.MIN_VALUE) {
            return false;
        }
        int minG = Math.min(Math.min(g00, g10), Math.min(g01, g11));
        int maxG = Math.max(Math.max(g00, g10), Math.max(g01, g11));
        if (maxG - minG > 3) {
            return false;
        }
        int groundY = minG;
        int height = 15 + random.nextInt(5);
        if (groundY <= level.getMinY() + 6 || groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }
        int[][] cliffProbes = {{-3, 0}, {4, 1}, {0, -3}, {1, 4}};
        for (int[] cp : cliffProbes) {
            int pgy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx + cp[0], groundY, tz + cp[1], 7, 5);
            if (pgy != Integer.MIN_VALUE && pgy - groundY > 5) {
                return false;
            }
        }

        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState moss = BloodStoneFeatureHelper.crimsonRidgeMoss();
        BlockState logY = BloodStoneFeatureHelper.sanguinePineLog(Direction.Axis.Y);
        BlockState woodY = BloodStoneFeatureHelper.sanguinePineWood(Direction.Axis.Y);
        BlockState leaves = BloodStoneFeatureHelper.sanguinePineLeaves();

        // Root mound of Sanguine Stone & Crimson Ridge-Moss
        for (int dx = -3; dx <= 4; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                double dist = Math.hypot(dx - 0.5D, dz - 0.5D);
                if (dist > 3.4D) continue;
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, tx + dx, groundY, tz + dz, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 4) continue;
                BlockState cap = dist <= 1.8D ? sStone : (random.nextFloat() < 0.70F ? moss : Blocks.CALCITE.defaultBlockState());
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, gy, tz + dz, sStone, cap, 4);
            }
        }

        // Gnarled 2x2 trunk + surface root spurs
        int[][] spurs = {{-1, 0}, {2, 1}, {0, -1}, {1, 2}};
        for (int[] sp : spurs) {
            BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, tx + sp[0], groundY + 1, tz + sp[1], sStone, woodY, 4);
        }
        for (int dy = -2; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, tx + dx, groundY + dy, tz + dz, dy == height ? woodY : logY);
                }
            }
        }

        // Tiered horizontal crimson bough shelves + mixed-growth Sanguine Cliff-Tendrils (raised to sy >= 7 clear of steep slopes)
        for (int sy = 7; sy <= height - 1; sy += 3) {
            int rad = (sy >= height - 2) ? 2 : 3;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockState arm = BloodStoneFeatureHelper.sanguinePineLog(dir.getAxis());
                int bx = tx + (dir.getStepX() > 0 ? 1 : 0);
                int bz = tz + (dir.getStepZ() > 0 ? 1 : 0);
                for (int step = 1; step <= rad - 1; step++) {
                    int ax = bx + dir.getStepX() * step;
                    int az = bz + dir.getStepZ() * step;
                    cursor.set(ax, groundY + sy, az);
                    if (BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor))) {
                        break;
                    }
                    cursor.set(ax, groundY + sy + 1, az);
                    if (BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor))) {
                        break;
                    }
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ax, groundY + sy, az, arm);
                }
            }
            for (int dx = -rad; dx <= rad + 1; dx++) {
                for (int dz = -rad; dz <= rad + 1; dz++) {
                    double d = Math.hypot(dx - 0.5D, dz - 0.5D);
                    if (d <= rad + 0.35D) {
                        int lx = tx + dx;
                        int lz = tz + dz;
                        cursor.set(lx, groundY + sy, lz);
                        boolean clearAtSy = !BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor));
                        cursor.set(lx, groundY + sy + 2, lz);
                        boolean clearAboveTop = !BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor));
                        cursor.set(lx, groundY + sy - 1, lz);
                        boolean clearBelow = !BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor));
                        cursor.set(lx, groundY + sy + 1, lz);
                        boolean clearAtTop = !BloodStoneFeatureHelper.isNaturalRidgeGround(level.getBlockState(cursor));
                        if (clearAtSy && clearAboveTop) {
                            BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, lx, groundY + sy + 1, lz, leaves);
                        }
                        if (clearBelow && clearAtTop && d >= 1.2D && d <= rad - 0.2D) {
                            BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, lx, groundY + sy, lz, leaves);
                            if (sy <= 10 && random.nextFloat() < 0.16F) {
                                BloodStoneFeatureHelper.tryHangMixedCliffTendril(
                                        level, center, cursor, random, lx, groundY + sy - 1, lz, 1 + random.nextInt(3));
                            }
                        }
                    }
                }
            }
        }

        // Crown spire cap
        for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                if (Math.hypot(dx - 0.5D, dz - 0.5D) <= 1.8D) {
                    BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, tx + dx, groundY + height + 1, tz + dz, leaves);
                }
            }
        }
        BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, tx, groundY + height + 2, tz, leaves);
        BloodStoneFeatureHelper.safeSetLeaf(level, center, cursor, tx + 1, groundY + height + 2, tz + 1, leaves);

        // Root flora
        for (int i = 0; i < 6; i++) {
            int fx = tx + random.nextInt(7) - 3;
            int fz = tz + random.nextInt(7) - 3;
            int fgy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, fx, groundY + 1, fz, 2, 3);
            if (fgy != Integer.MIN_VALUE) {
                BloodStoneFeatureHelper.tryPlaceFlora(level, center, cursor, fx, fgy + 1, fz,
                        i % 2 == 0 ? "crimson_vein_fern" : "sanguine_chalice_bloom");
            }
        }
        return true;
    }
}
