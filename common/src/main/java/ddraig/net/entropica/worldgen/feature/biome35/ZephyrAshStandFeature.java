package ddraig.net.entropica.worldgen.feature.biome35;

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
 * Biome #35 Feature #1: Wind-Streaming Zephyr-Ash Stand ({@code aura_alpine_zephyr_ash_stand}).
 * Open, walkable subalpine stand of 1-2 wind-streaming Zephyr Whisper-Ash trees anchored on
 * vanilla grass, dirt, and calcite benches, keeping boughs strictly clear of rising slopes.
 */
public class ZephyrAshStandFeature extends Feature<NoneFeatureConfiguration> {

    public ZephyrAshStandFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int gyMain = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (gyMain == Integer.MIN_VALUE || gyMain + 18 >= level.getMaxY() - 2) {
            return false;
        }

        Direction leeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        boolean placedMain = placeWindAsh(level, center, cursor, random, ox, gyMain, oz,
                11 + random.nextInt(4), leeDir);
        if (!placedMain) {
            return false;
        }

        if (random.nextBoolean()) {
            Direction sideDir = leeDir.getClockWise();
            int sx = ox + sideDir.getStepX() * 4 - leeDir.getStepX();
            int sz = oz + sideDir.getStepZ() * 4 - leeDir.getStepZ();
            int gySub = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, sx, gyMain, sz, 3, 4);
            if (gySub != Integer.MIN_VALUE && Math.abs(gySub - gyMain) <= 3) {
                placeWindAsh(level, center, cursor, random, sx, gySub, sz, 8 + random.nextInt(3), leeDir);
            }
        }

        String[] underFlora = {"aura_wind_bell", "alpine_edelweiss", "silver_star_fern", "zephyr_glass_grass"};
        for (int i = 0; i < 6; i++) {
            int fx = ox + random.nextInt(9) - 4;
            int fz = oz + random.nextInt(9) - 4;
            int fy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, fx, gyMain, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, fx, fy + 1, fz,
                        underFlora[random.nextInt(underFlora.length)]);
            }
        }
        return true;
    }

    private static boolean placeWindAsh(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                        RandomSource random, int tx, int groundY, int tz, int height, Direction leeDir) {
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!AuraAlpineFeatureHelper.isPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState logY = AuraAlpineFeatureHelper.zephyrAshLog(Direction.Axis.Y);
        BlockState woodY = AuraAlpineFeatureHelper.zephyrAshWood(Direction.Axis.Y);
        BlockState leaves = AuraAlpineFeatureHelper.zephyrAshLeaves();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) continue;
                int ry = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap = (dx == 0 && dz == 0) ? coarseDirt
                            : (random.nextFloat() < 0.25F ? calcite : grass);
                    AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, dirt, cap, 3);
                }
            }
        }

        int lx = leeDir.getStepX();
        int lz = leeDir.getStepZ();
        Direction crossDir = leeDir.getClockWise();
        int cx = crossDir.getStepX();
        int cz = crossDir.getStepZ();

        // Windward root brace
        AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, tx - lx, groundY, tz - lz, dirt, woodY, 3);

        int leanStep = Math.max(5, height / 2);
        int curShift = 0;
        for (int dy = 0; dy <= height; dy++) {
            if (dy == leanStep) {
                AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, woodY);
                curShift = 1;
            }
            BlockState trunkSt = (dy >= height - 1) ? woodY : logY;
            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor,
                    tx + lx * curShift, groundY + dy, tz + lz * curShift, trunkSt);
        }

        int crownX = tx + lx * curShift;
        int crownZ = tz + lz * curShift;
        int boughY = groundY + Math.max(6, height - 3);

        // Slope-checked leeward streaming bough arm
        int armReach = 0;
        for (int s = 1; s <= 3; s++) {
            int ax = crownX + lx * s;
            int az = crownZ + lz * s;
            int ay = boughY + (s >= 2 ? 1 : 0);
            if (!AuraAlpineFeatureHelper.isBoughClearOfSlope(level, cursor, ax, ay, az)) {
                break;
            }
            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, ax, ay, az, woodY);
            armReach = s;
        }

        // Main crown foliage (strictly slope-checked via safeSetLeaf)
        for (int dy = -2; dy <= 2; dy++) {
            int y = groundY + height + dy;
            for (int s = -2; s <= 3; s++) {
                double sScale = (s < 0) ? 1.8D : 3.1D;
                for (int w = -2; w <= 2; w++) {
                    double norm = (s * s) / (sScale * sScale) + (w * w) / 4.6D + (dy * dy) / 5.2D;
                    if (norm <= 1.0D) {
                        int wx = crownX + lx * s + cx * w;
                        int wz = crownZ + lz * s + cz * w;
                        AuraAlpineFeatureHelper.safeSetLeaf(level, center, cursor, wx, y, wz, leaves);
                        if (dy == -1 && s >= 1 && Math.abs(w) <= 1 && random.nextFloat() < 0.22F) {
                            AuraAlpineFeatureHelper.tryHangZephyrRibbonVine(
                                    level, center, cursor, random, wx, y - 1, wz, 1 + random.nextInt(3));
                        }
                    }
                }
            }
        }

        if (armReach >= 2) {
            int px = crownX + lx * armReach;
            int pz = crownZ + lz * armReach;
            int py = boughY + 1;
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= 2) {
                            AuraAlpineFeatureHelper.safeSetLeaf(level, center, cursor, px + dx, py + dy, pz + dz, leaves);
                        }
                    }
                }
            }
        }
        return true;
    }
}
