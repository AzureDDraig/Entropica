package ddraig.net.entropica.worldgen.feature.biome36;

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
 * Biome #36 Feature #1: Petrified Stone-Pine Stand ({@code cold_abyssal_chasm_petrified_stone_pine_stand}).
 * Places 1-2 spaced subterranean Stone-Pines with 1x1 and 2x2 fluted basalt and polished basalt trunks,
 * deep-sea slate root buttresses, high walkable lower boughs, and tiered tuff/andesite conifer whorls
 * lightly dusted on top with snow and packed-ice frost caps.
 */
public class PetrifiedStonePineStandFeature extends Feature<NoneFeatureConfiguration> {

    public PetrifiedStonePineStandFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 10, oz - 10)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 10, oz + 10)) {
            return false;
        }

        int gyMain = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, ox, origin.getY(), oz);
        if (gyMain == Integer.MIN_VALUE) {
            return false;
        }

        int clearanceMain = Biome36FeatureHelper.measureVerticalClearance(level, cursor, ox, gyMain, oz, 18);
        if (clearanceMain < 9) {
            return false;
        }

        boolean grand2x2 = clearanceMain >= 13 && random.nextInt(3) == 0;
        int desiredMainH = grand2x2 ? (12 + random.nextInt(4)) : (10 + random.nextInt(4));
        int mainH = Math.min(desiredMainH, clearanceMain - 2);

        boolean placedMain = grand2x2
                ? placeGrand2x2StonePine(level, center, cursor, random, ox, gyMain, oz, mainH)
                : placeSingleStonePine(level, center, cursor, random, ox, gyMain, oz, mainH);
        if (!placedMain) {
            return false;
        }

        if (random.nextBoolean()) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            Direction ortho = side.getClockWise();
            int sx = ox + side.getStepX() * 6 + ortho.getStepX() * 2;
            int sz = oz + side.getStepZ() * 6 + ortho.getStepZ() * 2;
            int gySub = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, sx, gyMain, sz, 4, 5);
            if (gySub != Integer.MIN_VALUE && Math.abs(gySub - gyMain) <= 3) {
                int clearSub = Biome36FeatureHelper.measureVerticalClearance(level, cursor, sx, gySub, sz, 14);
                if (clearSub >= 9) {
                    int subH = Math.min(8 + random.nextInt(4), clearSub - 2);
                    placeSingleStonePine(level, center, cursor, random, sx, gySub, sz, subH);
                }
            }
        }

        for (int i = 0; i < 3; i++) {
            int fx = ox + random.nextInt(9) - 4;
            int fz = oz + random.nextInt(9) - 4;
            int fy = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, fx, gyMain, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome36FeatureHelper.tryPlaceCaveFlora(level, center, cursor, fx, fy + 1, fz,
                        i == 0 ? "rime_cap_mushroom" : "silver_star_fern");
            }
        }
        return true;
    }

    private static boolean placeSingleStonePine(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                RandomSource random, int tx, int groundY, int tz, int height) {
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState basaltY = Biome36FeatureHelper.basalt(Direction.Axis.Y);
        BlockState polishedBasaltY = Biome36FeatureHelper.polishedBasalt(Direction.Axis.Y);
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState snow = Blocks.SNOW.defaultBlockState();

        // Ground root apron
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 4) continue;
                int ry = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap = (random.nextInt(3) == 0) ? moss : slate;
                    Biome36FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, slate, cap, 3);
                }
            }
        }

        // Cardinal deep-sea slate & fluted basalt root buttresses
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + dir.getStepX();
            int rz = tz + dir.getStepZ();
            Biome36FeatureHelper.fillFoundationDown(level, center, cursor, rx, groundY, rz, slate, slate, 3);
            Biome36FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 1, rz, slate);
            if (random.nextBoolean()) {
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 2, rz, basaltY);
            }
        }

        // Fluted basalt / polished basalt trunk
        for (int dy = 0; dy <= height; dy++) {
            BlockState trunk = ((dy & 1) == 0) ? polishedBasaltY : basaltY;
            Biome36FeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, trunk);
        }

        // High lower boughs (dy >= 5) for walkability + stepped stone conifer whorls
        int lowerTierY = groundY + Math.max(5, height - 5);
        placeStoneWhorl(level, center, cursor, random, tx, lowerTierY, tz, 2, tuff, andesite, packedIce, snow);

        int midTierY = lowerTierY + 2;
        if (midTierY <= groundY + height - 2) {
            placeStoneWhorl(level, center, cursor, random, tx, midTierY, tz, 2, tuff, andesite, packedIce, snow);
        }

        int upperTierY = groundY + height - 1;
        placeStoneWhorl(level, center, cursor, random, tx, upperTierY, tz, 1, tuff, andesite, packedIce, snow);

        // Pointed frost-capped stone spire apex
        Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx, groundY + height + 1, tz, tuff);
        Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx, groundY + height + 2, tz, packedIce);
        return true;
    }

    private static boolean placeGrand2x2StonePine(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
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
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState basaltY = Biome36FeatureHelper.basalt(Direction.Axis.Y);
        BlockState polishedBasaltY = Biome36FeatureHelper.polishedBasalt(Direction.Axis.Y);
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState snow = Blocks.SNOW.defaultBlockState();

        for (int dx = -2; dx <= 3; dx++) {
            for (int dz = -2; dz <= 3; dz++) {
                double dSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (dSq > 6.5D) continue;
                int ry = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap = (random.nextInt(3) == 0) ? moss : slate;
                    Biome36FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, slate, cap, 3);
                }
            }
        }

        int[][] buttresses = {
                {-1, 0}, {-1, 1}, {2, 0}, {2, 1},
                {0, -1}, {1, -1}, {0, 2}, {1, 2}
        };
        for (int i = 0; i < buttresses.length; i++) {
            int bx = tx + buttresses[i][0];
            int bz = tz + buttresses[i][1];
            int bh = (i % 2 == 0) ? 2 : 1;
            Biome36FeatureHelper.fillFoundationDown(level, center, cursor, bx, groundY, bz, slate, slate, 3);
            for (int dy = 1; dy <= bh; dy++) {
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, bx, groundY + dy, bz, dy == bh ? basaltY : slate);
            }
        }

        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = 0; dy <= height; dy++) {
                    BlockState trunk = (((dx + dz + dy) & 1) == 0) ? polishedBasaltY : basaltY;
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, tx + dx, groundY + dy, tz + dz, trunk);
                }
            }
        }

        // High walkable lower whorl at dy >= 5
        int lowerY = groundY + Math.max(5, height - 6);
        place2x2StoneWhorl(level, center, cursor, random, tx, lowerY, tz, 2.8D, tuff, andesite, packedIce, snow);

        int midY = lowerY + 3;
        if (midY <= groundY + height - 2) {
            place2x2StoneWhorl(level, center, cursor, random, tx, midY, tz, 2.2D, tuff, andesite, packedIce, snow);
        }

        place2x2StoneWhorl(level, center, cursor, random, tx, groundY + height, tz, 1.5D, tuff, andesite, packedIce, snow);
        Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx, groundY + height + 1, tz, tuff);
        Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + 1, groundY + height + 1, tz, packedIce);
        Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx, groundY + height + 2, tz, packedIce);
        return true;
    }

    private static void placeStoneWhorl(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                        RandomSource random, int cx, int y, int cz, int radius,
                                        BlockState tuff, BlockState andesite, BlockState packedIce, BlockState snow) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz == 0) continue;
                int absX = Math.abs(dx);
                int absZ = Math.abs(dz);
                if (radius >= 2 && absX == radius && absZ == radius) continue;
                if (absX + absZ > radius + 1) continue;

                int bx = cx + dx;
                int bz = cz + dz;
                if (!Biome36FeatureHelper.isClearOfCaveWall(level, cursor, bx, y, bz)) {
                    continue;
                }
                boolean iceTip = (absX == radius || absZ == radius) && random.nextInt(5) == 0;
                BlockState bough = iceTip ? packedIce : (random.nextBoolean() ? tuff : andesite);
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, bx, y, bz, bough);
                if (!iceTip && random.nextInt(3) == 0) {
                    cursor.set(bx, y, bz);
                    if (level.getBlockState(cursor).is(bough.getBlock())) {
                        cursor.set(bx, y + 1, bz);
                        if (level.getBlockState(cursor).isAir()) {
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, bx, y + 1, bz, snow);
                        }
                    }
                }
            }
        }
    }

    private static void place2x2StoneWhorl(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           RandomSource random, int tx, int y, int tz, double radius,
                                           BlockState tuff, BlockState andesite, BlockState packedIce, BlockState snow) {
        int min = (int) Math.floor(0.5D - radius);
        int max = (int) Math.ceil(0.5D + radius);
        for (int dx = min; dx <= max; dx++) {
            for (int dz = min; dz <= max; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) continue;
                double dSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (dSq > radius * radius) continue;

                int bx = tx + dx;
                int bz = tz + dz;
                if (!Biome36FeatureHelper.isClearOfCaveWall(level, cursor, bx, y, bz)) {
                    continue;
                }
                boolean iceTip = dSq >= (radius - 0.5D) * (radius - 0.5D) && random.nextInt(5) == 0;
                BlockState bough = iceTip ? packedIce : (random.nextBoolean() ? tuff : andesite);
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, bx, y, bz, bough);
                if (!iceTip && random.nextInt(3) == 0) {
                    cursor.set(bx, y, bz);
                    if (level.getBlockState(cursor).is(bough.getBlock())) {
                        cursor.set(bx, y + 1, bz);
                        if (level.getBlockState(cursor).isAir()) {
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, bx, y + 1, bz, snow);
                        }
                    }
                }
            }
        }
    }
}
