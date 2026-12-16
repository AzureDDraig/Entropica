package ddraig.net.entropica.worldgen.feature.biome36;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #36 Feature #2: Subterranean Barrow-Pine Copse ({@code cold_abyssal_chasm_subterranean_barrow_pine_copse}).
 * Places 1-2 walkable 1x1 or 2x2 subterranean {@code barrow_pine_log} and {@code barrow_pine_leaves}
 * conifers rooted in {@code abyssal_chasm_moss} with sparse {@code rime_cap_mushroom} garnish.
 */
public class SubterraneanBarrowPineCopseFeature extends Feature<NoneFeatureConfiguration> {

    public SubterraneanBarrowPineCopseFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int gyMain = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, ox, origin.getY(), oz);
        if (gyMain == Integer.MIN_VALUE) {
            return false;
        }

        int clearMain = Biome36FeatureHelper.measureVerticalClearance(level, cursor, ox, gyMain, oz, 18);
        if (clearMain < 9) {
            return false;
        }

        boolean grand2x2 = clearMain >= 13 && random.nextInt(3) == 0;
        int desiredH = grand2x2 ? (11 + random.nextInt(4)) : (9 + random.nextInt(5));
        int mainH = Math.min(desiredH, clearMain - 2);

        boolean placed = grand2x2
                ? place2x2BarrowPine(level, center, cursor, random, ox, gyMain, oz, mainH)
                : place1x1BarrowPine(level, center, cursor, random, ox, gyMain, oz, mainH);
        if (!placed) {
            return false;
        }

        if (random.nextBoolean()) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int sx = ox + side.getStepX() * 5 + side.getClockWise().getStepX() * 2;
            int sz = oz + side.getStepZ() * 5 + side.getClockWise().getStepZ() * 2;
            int gySub = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, sx, gyMain, sz, 3, 4);
            if (gySub != Integer.MIN_VALUE && Math.abs(gySub - gyMain) <= 3) {
                int clearSub = Biome36FeatureHelper.measureVerticalClearance(level, cursor, sx, gySub, sz, 14);
                if (clearSub >= 8) {
                    place1x1BarrowPine(level, center, cursor, random, sx, gySub, sz, Math.min(8 + random.nextInt(3), clearSub - 2));
                }
            }
        }

        for (int i = 0; i < 3; i++) {
            int fx = ox + random.nextInt(9) - 4;
            int fz = oz + random.nextInt(9) - 4;
            int fy = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, fx, gyMain, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome36FeatureHelper.safeSetBlock(level, center, cursor, fx, fy, fz, Biome36FeatureHelper.abyssalChasmMoss());
                Biome36FeatureHelper.tryPlaceCaveFlora(level, center, cursor, fx, fy + 1, fz, "rime_cap_mushroom");
            }
        }
        return true;
    }

    private static boolean place1x1BarrowPine(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                              RandomSource random, int tx, int groundY, int tz, int height) {
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState chasmMoss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState barrowMoss = Biome36FeatureHelper.barrowMoss();
        BlockState logY = Biome36FeatureHelper.barrowPineLog(Direction.Axis.Y);
        BlockState woodY = Biome36FeatureHelper.barrowPineWood(Direction.Axis.Y);
        BlockState leaves = Biome36FeatureHelper.barrowPineLeaves();

        // Abyssal Chasm Moss root bed
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) continue;
                int ry = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap = (random.nextInt(4) == 0) ? barrowMoss : chasmMoss;
                    Biome36FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, slate, cap, 3);
                }
            }
        }

        // Subtle root flares
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                Biome36FeatureHelper.fillFoundationDown(level, center, cursor,
                        tx + dir.getStepX(), groundY, tz + dir.getStepZ(), slate, woodY, 2);
            }
        }

        for (int dy = 0; dy <= height - 1; dy++) {
            Biome36FeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, logY);
        }

        // Walkable lower skirt starting at dy = 4
        int crownStart = Math.min(4, Math.max(3, height - 4));
        for (int dy = crownStart; dy <= height; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, height - crownStart);
            double radius = (prog < 0.28D)
                    ? (1.75D + prog * 1.6D)
                    : (2.20D * (1.0D - Math.pow((prog - 0.28D) / 0.72D, 0.90D)) + 0.55D);
            if ((dy & 1) == 1 && prog > 0.35D) {
                radius *= 0.84D;
            }
            int bound = (int) Math.ceil(radius);
            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= height - 1) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= radius) {
                        Biome36FeatureHelper.safeSetCaveLeaf(level, center, cursor, tx + dx, groundY + dy, tz + dz, leaves);
                    }
                }
            }
        }

        Biome36FeatureHelper.safeSetCaveLeaf(level, center, cursor, tx, groundY + height + 1, tz, leaves);
        Biome36FeatureHelper.safeSetCaveLeaf(level, center, cursor, tx, groundY + height + 2, tz, leaves);
        return true;
    }

    private static boolean place2x2BarrowPine(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                              RandomSource random, int tx, int groundY, int tz, int height) {
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState chasmMoss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState logY = Biome36FeatureHelper.barrowPineLog(Direction.Axis.Y);
        BlockState woodY = Biome36FeatureHelper.barrowPineWood(Direction.Axis.Y);
        BlockState leaves = Biome36FeatureHelper.barrowPineLeaves();

        for (int dx = -2; dx <= 3; dx++) {
            for (int dz = -2; dz <= 3; dz++) {
                double dSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (dSq > 7.5D) continue;
                int ry = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    Biome36FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, slate, chasmMoss, 3);
                }
            }
        }

        int[][] roots = {{-1, 0}, {2, 1}, {0, -1}, {1, 2}};
        for (int[] r : roots) {
            Biome36FeatureHelper.fillFoundationDown(level, center, cursor, tx + r[0], groundY, tz + r[1], slate, woodY, 3);
            Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + r[0], groundY + 1, tz + r[1], woodY);
        }

        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = 0; dy <= height - 1; dy++) {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }

        // High walkable boughs starting at dy = 5
        int crownStart = 5;
        for (int dy = crownStart; dy <= height; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, height - crownStart);
            double radius = (prog < 0.25D)
                    ? (2.4D + prog * 2.0D)
                    : (2.9D * (1.0D - Math.pow((prog - 0.25D) / 0.75D, 0.90D)) + 0.85D);
            if ((dy % 3) == 1 && prog > 0.30D) {
                radius *= 0.82D;
            }
            int min = (int) Math.floor(0.5D - radius);
            int max = (int) Math.ceil(0.5D + radius);
            for (int dx = min; dx <= max; dx++) {
                for (int dz = min; dz <= max; dz++) {
                    if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1 && dy <= height - 1) {
                        continue;
                    }
                    double d = Math.hypot(dx - 0.5D, dz - 0.5D);
                    if (d <= radius) {
                        Biome36FeatureHelper.safeSetCaveLeaf(level, center, cursor, tx + dx, groundY + dy, tz + dz, leaves);
                    }
                }
            }
        }

        Biome36FeatureHelper.safeSetCaveLeaf(level, center, cursor, tx, groundY + height + 1, tz, leaves);
        Biome36FeatureHelper.safeSetCaveLeaf(level, center, cursor, tx + 1, groundY + height + 1, tz, leaves);
        Biome36FeatureHelper.safeSetCaveLeaf(level, center, cursor, tx, groundY + height + 2, tz, leaves);
        return true;
    }
}
