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

/**
 * Biome #39 Feature #2: Steppe Zephyr-Ash Stand ({@code static_steppe_zephyr_ash_stand}).
 * Places a breezy 8-11 block wind-leaning pure-cube {@code zephyr_ash_log} trunk with
 * leeward-streaming {@code zephyr_ash_leaves} plumes anchored over a small
 * {@code steppe_turf_stone} root collar.
 */
public class SteppeZephyrAshStandFeature extends Feature<NoneFeatureConfiguration> {

    public SteppeZephyrAshStandFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int groundY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        int height = 8 + random.nextInt(4); // 8..11 blocks tall
        if (groundY == Integer.MIN_VALUE || groundY + height + 3 >= level.getMaxY() - 2) {
            return false;
        }

        Direction leeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        if (!placeLeaningZephyrAsh(level, center, cursor, random, ox, groundY, oz, height, leeDir)) {
            return false;
        }

        // Occasional smaller companion sapling-pole 5 blocks crosswind in gentle steppe hollows
        if (random.nextInt(3) == 0) {
            Direction sideDir = leeDir.getClockWise();
            int sx = ox + sideDir.getStepX() * 5 - leeDir.getStepX();
            int sz = oz + sideDir.getStepZ() * 5 - leeDir.getStepZ();
            int subGroundY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, sx, groundY, sz, 2, 3);
            if (subGroundY != Integer.MIN_VALUE && Math.abs(subGroundY - groundY) <= 2
                    && subGroundY + 12 < level.getMaxY() - 2) {
                placeLeaningZephyrAsh(level, center, cursor, random, sx, subGroundY, sz,
                        8 + random.nextInt(2), leeDir);
            }
        }

        return true;
    }

    private static boolean placeLeaningZephyrAsh(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                 RandomSource random, int tx, int groundY, int tz,
                                                 int height, Direction leeDir) {
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome39FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState turfStone = Biome39FeatureHelper.steppeTurfStone();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();
        BlockState logY = Biome39FeatureHelper.zephyrAshLog(Direction.Axis.Y);
        BlockState logLee = Biome39FeatureHelper.zephyrAshLog(leeDir.getAxis());
        BlockState leaves = Biome39FeatureHelper.zephyrAshLeaves();

        // Small grounded steppe_turf_stone root collar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 4) {
                    continue;
                }
                int ry = Biome39FeatureHelper.findGroundYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap = (dx == 0 && dz == 0) ? coarseDirt : turfStone;
                    Biome39FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, stoneFill, cap, 3);
                }
            }
        }

        int lx = leeDir.getStepX();
        int lz = leeDir.getStepZ();
        Direction crossDir = leeDir.getClockWise();
        int cx = crossDir.getStepX();
        int cz = crossDir.getStepZ();

        // Windward root anchor cube hugging the trunk base
        Biome39FeatureHelper.safeSetSoft(level, center, cursor, tx - lx, groundY + 1, tz - lz, logY);

        // Wind-leaning pure-cube zephyr_ash_log trunk with connected elbow steps
        int firstLeanDy = Math.max(4, height / 2);
        int secondLeanDy = (height >= 10) ? (firstLeanDy + 3) : (height + 5);
        int shift = 0;

        for (int dy = 0; dy <= height; dy++) {
            if (dy == firstLeanDy || dy == secondLeanDy) {
                Biome39FeatureHelper.safeSetBlock(level, center, cursor,
                        tx + lx * shift, groundY + dy, tz + lz * shift, logLee);
                shift++;
            }
            Biome39FeatureHelper.safeSetBlock(level, center, cursor,
                    tx + lx * shift, groundY + dy, tz + lz * shift, logY);
        }

        int crownX = tx + lx * shift;
        int crownZ = tz + lz * shift;

        // Leeward-streaming bough arm (>= 5 blocks above ground for wide open steppe sightlines)
        int boughY = groundY + Math.max(5, height - 3);
        int boughBaseShift = (boughY >= secondLeanDy) ? 2 : (boughY >= firstLeanDy ? 1 : 0);
        int boughBaseX = tx + lx * boughBaseShift;
        int boughBaseZ = tz + lz * boughBaseShift;
        int boughReach = 0;
        for (int s = 1; s <= 3; s++) {
            int bx = boughBaseX + lx * s;
            int bz = boughBaseZ + lz * s;
            int by = boughY + (s == 3 ? 1 : 0);
            if (!Biome39FeatureHelper.isBoughClearOfSlope(level, cursor, bx, by, bz)) {
                break;
            }
            Biome39FeatureHelper.safeSetBlock(level, center, cursor, bx, by, bz, s == 3 ? logY : logLee);
            boughReach = s;
        }

        // Upper leeward-streaming zephyr_ash_leaves plume
        for (int dy = -2; dy <= 2; dy++) {
            int ly = groundY + height + dy;
            if (ly < groundY + 5) {
                continue;
            }
            for (int s = -1; s <= 4; s++) {
                double sScale = (s < 0) ? 1.5D : 3.6D;
                for (int w = -2; w <= 2; w++) {
                    double norm = (s * s) / (sScale * sScale) + (w * w) / 4.2D + (dy * dy) / 4.8D;
                    if (norm <= 1.0D) {
                        if (s >= 3 && Math.abs(w) == 2 && random.nextBoolean()) {
                            continue;
                        }
                        int wx = crownX + lx * s + cx * w;
                        int wz = crownZ + lz * s + cz * w;
                        Biome39FeatureHelper.safeSetLeaf(level, center, cursor, wx, ly, wz, leaves);
                    }
                }
            }
        }

        // Lower trailing leaf plume around the leeward bough tip
        if (boughReach >= 2) {
            int px = boughBaseX + lx * boughReach;
            int pz = boughBaseZ + lz * boughReach;
            int py = boughY + (boughReach == 3 ? 1 : 0);
            for (int dy = -1; dy <= 1; dy++) {
                int ly = py + dy;
                if (ly < groundY + 5) {
                    continue;
                }
                for (int s = -1; s <= 2; s++) {
                    for (int w = -1; w <= 1; w++) {
                        if (Math.abs(dy) + Math.abs(w) <= 1 || (dy == 0 && s >= 0)) {
                            Biome39FeatureHelper.safeSetLeaf(
                                    level, center, cursor, px + lx * s + cx * w, ly, pz + lz * s + cz * w, leaves);
                        }
                    }
                }
            }
        }

        return true;
    }
}
