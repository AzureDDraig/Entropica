package ddraig.net.entropica.worldgen.feature.biome37;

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
 * Biome #37 Feature #1: Moss-Rooted Meadow Oak Clump ({@code mossy_meadow_oak_clump}).
 * Places 1-2 airy, wide-crowned Oak and {@code materia_echo} meadow trees using strictly full
 * log and wood cubes, lower boughs starting >= 4 blocks above ground, thick {@code vitae_moss}
 * and {@code overgrown_stone} root collars, 2-block {@code moss_curtain_vine} strands, and an
 * occasional {@code Blocks.BEE_NEST} tucked beneath a sheltered bough.
 */
public class MossRootedMeadowOakClumpFeature extends Feature<NoneFeatureConfiguration> {

    public MossRootedMeadowOakClumpFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 9, oz - 9)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 9, oz + 9)) {
            return false;
        }

        int gyMain = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (gyMain == Integer.MIN_VALUE || gyMain + 15 >= level.getMaxY() - 2) {
            return false;
        }

        boolean mainEcho = random.nextBoolean();
        int mainHeight = 9 + random.nextInt(3); // 9..11
        boolean allowMainBeeNest = random.nextInt(3) == 0;
        if (!placeMeadowTree(level, center, cursor, random, ox, gyMain, oz, mainHeight, mainEcho, allowMainBeeNest)) {
            return false;
        }

        // Optional second companion tree (1-2 trees per clump)
        if (random.nextBoolean()) {
            Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            Direction side = dir.getClockWise();
            int dist = 5 + random.nextInt(2); // 5..6 blocks apart for airy spacing
            int sx = ox + dir.getStepX() * dist + side.getStepX() * (random.nextInt(3) - 1);
            int sz = oz + dir.getStepZ() * dist + side.getStepZ() * (random.nextInt(3) - 1);
            int gySub = Biome37FeatureHelper.findGroundYNear(level, center, cursor, sx, gyMain, sz, 3, 4);
            if (gySub != Integer.MIN_VALUE && Math.abs(gySub - gyMain) <= 2 && gySub + 13 < level.getMaxY() - 2) {
                placeMeadowTree(level, center, cursor, random, sx, gySub, sz,
                        8 + random.nextInt(2), !mainEcho, !allowMainBeeNest && random.nextInt(4) == 0);
            }
        }

        return true;
    }

    private static boolean placeMeadowTree(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           RandomSource random, int tx, int groundY, int tz,
                                           int height, boolean useMateriaEcho, boolean placeBeeNest) {
        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome37FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState logY = useMateriaEcho
                ? Biome37FeatureHelper.materiaEchoLog(Direction.Axis.Y)
                : Biome37FeatureHelper.oakLog(Direction.Axis.Y);
        BlockState woodY = useMateriaEcho
                ? Biome37FeatureHelper.materiaEchoWood(Direction.Axis.Y)
                : Biome37FeatureHelper.oakWood(Direction.Axis.Y);
        BlockState woodX = useMateriaEcho
                ? Biome37FeatureHelper.materiaEchoWood(Direction.Axis.X)
                : Biome37FeatureHelper.oakWood(Direction.Axis.X);
        BlockState woodZ = useMateriaEcho
                ? Biome37FeatureHelper.materiaEchoWood(Direction.Axis.Z)
                : Biome37FeatureHelper.oakWood(Direction.Axis.Z);
        BlockState leaves = useMateriaEcho
                ? Biome37FeatureHelper.materiaEchoLeaves()
                : Biome37FeatureHelper.oakLeaves();

        // Thick vitae_moss & overgrown_stone root collar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 5) {
                    continue;
                }
                int ry = Biome37FeatureHelper.findGroundYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap;
                    if (distSq <= 1) {
                        cap = random.nextBoolean() ? vitaeMoss : overgrown;
                    } else {
                        int roll = random.nextInt(5);
                        cap = (roll < 2) ? vitaeMoss : (roll < 4 ? overgrown : vanillaMoss);
                    }
                    Biome37FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, overgrown, cap, 3);
                }
            }
        }

        // Raised mossy root toes hugging the trunk base (leaving full walking room around it)
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + dir.getStepX();
            int rz = tz + dir.getStepZ();
            if (random.nextInt(3) != 0) {
                BlockState rootToe = random.nextBoolean() ? vitaeMoss : overgrown;
                Biome37FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 1, rz, rootToe);
            }
        }

        // Full-cube vertical trunk
        for (int dy = 0; dy <= height - 2; dy++) {
            BlockState seg = (dy == height - 2) ? woodY : logY;
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, seg);
        }

        // Lower branches strictly >= 4 blocks above ground for clear meadow walkability
        int lowerBranchOffset = 4 + (height >= 10 ? 1 : 0); // 4 or 5 blocks above groundY
        Direction nestCandidateDir = null;

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int stepX = dir.getStepX();
            int stepZ = dir.getStepZ();
            BlockState axisWood = (dir.getAxis() == Direction.Axis.X) ? woodX : woodZ;
            int startY = groundY + lowerBranchOffset + (dir.get2DDataValue() & 1);
            int reach = 2 + random.nextInt(2); // 2..3 blocks wide

            int actualReach = 0;
            for (int r = 1; r <= reach; r++) {
                int bx = tx + stepX * r;
                int bz = tz + stepZ * r;
                int by = startY + (r >= 2 ? 1 : 0);
                if (!Biome37FeatureHelper.isBoughClearOfSlope(level, cursor, bx, by, bz)) {
                    break;
                }
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, bx, by, bz, r == reach ? woodY : axisWood);
                actualReach = r;
            }

            if (actualReach >= 2 && nestCandidateDir == null && startY == groundY + lowerBranchOffset) {
                nestCandidateDir = dir;
            }

            if (actualReach >= 1) {
                int tipX = tx + stepX * actualReach;
                int tipZ = tz + stepZ * actualReach;
                int tipY = startY + (actualReach >= 2 ? 1 : 0);
                // Airy bough foliage pad (always >= groundY + 4)
                for (int dy = 0; dy <= 1; dy++) {
                    int ly = Math.max(groundY + 4, tipY + dy);
                    int padR = (dy == 0) ? 2 : 1;
                    for (int lx = -padR; lx <= padR; lx++) {
                        for (int lz = -padR; lz <= padR; lz++) {
                            if (lx * lx + lz * lz <= padR * padR + 1) {
                                Biome37FeatureHelper.safeSetLeaf(level, center, cursor, tipX + lx, ly, tipZ + lz, leaves);
                            }
                        }
                    }
                }
            }
        }

        // Broad, sunlit upper crown (strictly above lowerBranchOffset)
        int crownCenterY = groundY + height - 1;
        for (int dy = -2; dy <= 2; dy++) {
            int ly = crownCenterY + dy;
            if (ly < groundY + 5) {
                continue;
            }
            double rHoriz = switch (dy) {
                case -2 -> 3.2D;
                case -1 -> 3.8D;
                case 0 -> 3.5D;
                case 1 -> 2.6D;
                default -> 1.6D;
            };
            int bound = (int) Math.ceil(rHoriz);
            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    double distSq = dx * dx + dz * dz;
                    if (distSq <= rHoriz * rHoriz) {
                        if (distSq > (rHoriz - 0.55D) * (rHoriz - 0.55D) && random.nextInt(4) == 0) {
                            continue;
                        }
                        Biome37FeatureHelper.safeSetLeaf(level, center, cursor, tx + dx, ly, tz + dz, leaves);
                    }
                }
            }
        }

        // Hang 2-block moss_curtain_vine_plant + moss_curtain_vine strands from outer canopy (>= groundY + 5)
        int vinesHung = 0;
        int targetVines = 3 + random.nextInt(3); // 3..5 airy 2-block strands
        for (int attempt = 0; attempt < 18 && vinesHung < targetVines; attempt++) {
            int dx = random.nextInt(7) - 3;
            int dz = random.nextInt(7) - 3;
            if (dx * dx + dz * dz < 4) {
                continue;
            }
            for (int scanY = crownCenterY; scanY >= groundY + 5; scanY--) {
                cursor.set(tx + dx, scanY, tz + dz);
                if (Biome37FeatureHelper.isLeaves(level.getBlockState(cursor))) {
                    cursor.set(tx + dx, scanY - 1, tz + dz);
                    if (level.getBlockState(cursor).isAir()) {
                        int hung = Biome37FeatureHelper.hangMossCurtainVineDirect(
                                level, center, cursor, random, tx + dx, scanY - 1, tz + dz, 2);
                        if (hung > 0) {
                            vinesHung++;
                        }
                        break;
                    }
                }
            }
        }

        // Occasional Blocks.BEE_NEST tucked cleanly under a horizontal bough
        if (placeBeeNest && nestCandidateDir != null) {
            int nx = tx + nestCandidateDir.getStepX();
            int nz = tz + nestCandidateDir.getStepZ();
            int ny = groundY + lowerBranchOffset - 1;
            cursor.set(nx, ny, nz);
            if (level.getBlockState(cursor).isAir()) {
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, nx, ny, nz,
                        Biome37FeatureHelper.beeNest(nestCandidateDir));
            }
        }

        // Light sparse garnish on the mossy root collar
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int fx = tx + dir.getStepX() * 2;
            int fz = tz + dir.getStepZ() * 2;
            int fy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, fx, groundY, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome37FeatureHelper.tryPlaceMeadowFlora(level, center, cursor, random, fx, fy + 1, fz,
                        random.nextBoolean() ? "sun_dew_clover" : "auroral_buttercup");
            }
        }

        return true;
    }
}
