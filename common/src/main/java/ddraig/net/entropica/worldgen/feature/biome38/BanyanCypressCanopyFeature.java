package ddraig.net.entropica.worldgen.feature.biome38;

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
 * Biome #38 Feature #1: Banyan-Cypress Canopy Clump ({@code whispering_grove_banyan_cypress_canopy}).
 * Places a walk-through buttressed {@code lagoon_banyan_log}/{@code _wood} and
 * {@code abyssal_spore_cypress_log}/{@code _wood} canopy clump with at least 4 blocks of clear
 * headroom beneath lower branches, {@code whispering_moss} and {@code abyssal_root_stone} root collars,
 * persistent {@code lagoon_banyan_leaves} and {@code abyssal_spore_cypress_leaves}, and hanging
 * 2-block {@code canopy_whisper_tendril} and {@code moss_curtain_vine} strands.
 */
public class BanyanCypressCanopyFeature extends Feature<NoneFeatureConfiguration> {

    public BanyanCypressCanopyFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 10, oz - 10)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 10, oz + 10)) {
            return false;
        }

        int gyMain = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (gyMain == Integer.MIN_VALUE || gyMain + 16 >= level.getMaxY() - 2) {
            return false;
        }

        boolean banyanFirst = random.nextBoolean();
        int mainHeight = banyanFirst ? (10 + random.nextInt(3)) : (11 + random.nextInt(3));
        if (!placeCanopyTree(level, center, cursor, random, ox, gyMain, oz, mainHeight, banyanFirst)) {
            return false;
        }

        // Pair a companion tree of the complementary species 5-6 blocks away when gentle terrain permits
        Direction startDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int attempt = 0; attempt < 4; attempt++) {
            Direction dir = attempt == 0 ? startDir
                    : (attempt == 1 ? startDir.getClockWise()
                    : (attempt == 2 ? startDir.getOpposite() : startDir.getCounterClockWise()));
            Direction side = dir.getClockWise();
            int dist = 5 + (attempt == 0 ? random.nextInt(2) : 0);
            int lateral = (attempt == 0) ? (random.nextInt(3) - 1) : 0;
            int sx = ox + dir.getStepX() * dist + side.getStepX() * lateral;
            int sz = oz + dir.getStepZ() * dist + side.getStepZ() * lateral;
            int gySub = Biome38FeatureHelper.findGroundYNear(level, center, cursor, sx, gyMain, sz, 3, 4);
            if (gySub != Integer.MIN_VALUE && Math.abs(gySub - gyMain) <= 2 && gySub + 15 < level.getMaxY() - 2) {
                int subHeight = (!banyanFirst) ? (9 + random.nextInt(2)) : (10 + random.nextInt(3));
                if (placeCanopyTree(level, center, cursor, random, sx, gySub, sz, subHeight, !banyanFirst)) {
                    break;
                }
            }
        }

        return true;
    }

    private static boolean placeCanopyTree(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           RandomSource random, int tx, int groundY, int tz,
                                           int height, boolean isBanyan) {
        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome38FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();

        BlockState logY = isBanyan
                ? Biome38FeatureHelper.lagoonBanyanLog(Direction.Axis.Y)
                : Biome38FeatureHelper.abyssalSporeCypressLog(Direction.Axis.Y);
        BlockState woodY = isBanyan
                ? Biome38FeatureHelper.lagoonBanyanWood(Direction.Axis.Y)
                : Biome38FeatureHelper.abyssalSporeCypressWood(Direction.Axis.Y);
        BlockState woodX = isBanyan
                ? Biome38FeatureHelper.lagoonBanyanWood(Direction.Axis.X)
                : Biome38FeatureHelper.abyssalSporeCypressWood(Direction.Axis.X);
        BlockState woodZ = isBanyan
                ? Biome38FeatureHelper.lagoonBanyanWood(Direction.Axis.Z)
                : Biome38FeatureHelper.abyssalSporeCypressWood(Direction.Axis.Z);
        BlockState leaves = isBanyan
                ? Biome38FeatureHelper.lagoonBanyanLeaves()
                : Biome38FeatureHelper.abyssalSporeCypressLeaves();

        // Grounded whispering_moss & abyssal_root_stone root collar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 5) {
                    continue;
                }
                int ry = Biome38FeatureHelper.findGroundYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState cap;
                    if (distSq <= 1) {
                        cap = random.nextBoolean() ? whisperMoss : rootStone;
                    } else {
                        int roll = random.nextInt(6);
                        cap = (roll < 3) ? whisperMoss : (roll < 5 ? rootStone : vanillaMoss);
                    }
                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, rootStone, cap, 3);
                }
            }
        }

        // Buttressed wood root ribs hugging the trunk base (keeping clear walk-around headroom)
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + dir.getStepX();
            int rz = tz + dir.getStepZ();
            Biome38FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 1, rz, woodY);
            if (isBanyan && (dir.get2DDataValue() & 1) == 0) {
                Biome38FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 2, rz, woodY);
            } else if (random.nextInt(3) == 0) {
                Biome38FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 2, rz, whisperMoss);
            }
        }

        // Full-cube vertical trunk
        for (int dy = 0; dy <= height - 2; dy++) {
            BlockState trunkSeg = (dy == height - 2) ? woodY : logY;
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, trunkSeg);
        }

        // Lower branches start at groundY + 5..6 (>= 4 full blocks of unobstructed headroom underneath)
        int lowerBranchOffset = 5;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int stepX = dir.getStepX();
            int stepZ = dir.getStepZ();
            BlockState axisWood = (dir.getAxis() == Direction.Axis.X) ? woodX : woodZ;
            int startY = groundY + lowerBranchOffset + (dir.get2DDataValue() & 1);
            int reach = isBanyan ? 3 : (2 + random.nextInt(2));

            int actualReach = 0;
            for (int r = 1; r <= reach; r++) {
                int bx = tx + stepX * r;
                int bz = tz + stepZ * r;
                int by = startY + (r >= 2 ? 1 : 0);
                if (!Biome38FeatureHelper.isBoughClearOfSlope(level, cursor, bx, by, bz)) {
                    break;
                }
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, bx, by, bz, r == reach ? woodY : axisWood);
                actualReach = r;
            }

            if (actualReach >= 1) {
                int tipX = tx + stepX * actualReach;
                int tipZ = tz + stepZ * actualReach;
                int tipY = startY + (actualReach >= 2 ? 1 : 0);
                for (int dy = 0; dy <= 1; dy++) {
                    int ly = Math.max(groundY + 5, tipY + dy);
                    int padR = (dy == 0) ? 2 : 1;
                    for (int lx = -padR; lx <= padR; lx++) {
                        for (int lz = -padR; lz <= padR; lz++) {
                            if (lx * lx + lz * lz <= padR * padR + 1) {
                                Biome38FeatureHelper.safeSetLeaf(level, center, cursor, tipX + lx, ly, tipZ + lz, leaves);
                            }
                        }
                    }
                }
            }
        }

        // Upper persistent foliage dome / layered cypress crown
        int crownCenterY = groundY + height - 1;
        int minDy = -2;
        int maxDy = isBanyan ? 2 : 3;
        for (int dy = minDy; dy <= maxDy; dy++) {
            int ly = crownCenterY + dy;
            if (ly < groundY + 6) {
                continue;
            }
            double rHoriz;
            if (isBanyan) {
                rHoriz = switch (dy) {
                    case -2 -> 3.4D;
                    case -1 -> 4.0D;
                    case 0 -> 3.6D;
                    case 1 -> 2.7D;
                    default -> 1.6D;
                };
            } else {
                rHoriz = switch (dy) {
                    case -2 -> 3.0D;
                    case -1 -> 3.4D;
                    case 0 -> 2.8D;
                    case 1 -> 2.2D;
                    case 2 -> 1.5D;
                    default -> 0.8D;
                };
            }
            int bound = (int) Math.ceil(rHoriz);
            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    double distSq = dx * dx + dz * dz;
                    if (distSq <= rHoriz * rHoriz) {
                        if (distSq > (rHoriz - 0.55D) * (rHoriz - 0.55D) && random.nextInt(4) == 0) {
                            continue;
                        }
                        Biome38FeatureHelper.safeSetLeaf(level, center, cursor, tx + dx, ly, tz + dz, leaves);
                    }
                }
            }
        }
        if (!isBanyan) {
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, tx, crownCenterY, tz, woodY);
        }

        // Hang 2-block canopy_whisper_tendril and moss_curtain_vine strands from outer canopy (>= 4 clear below)
        int strandsHung = 0;
        int targetStrands = 4 + random.nextInt(3);
        for (int attempt = 0; attempt < 24 && strandsHung < targetStrands; attempt++) {
            int dx = random.nextInt(7) - 3;
            int dz = random.nextInt(7) - 3;
            if (dx * dx + dz * dz < 4) {
                continue;
            }
            for (int scanY = crownCenterY; scanY >= groundY + 7; scanY--) {
                cursor.set(tx + dx, scanY, tz + dz);
                if (Biome38FeatureHelper.isLeaves(level.getBlockState(cursor))) {
                    cursor.set(tx + dx, scanY - 1, tz + dz);
                    if (level.getBlockState(cursor).isAir()) {
                        boolean useWhisperTendril = ((strandsHung & 1) == 0) || random.nextBoolean();
                        int hung = useWhisperTendril
                                ? Biome38FeatureHelper.hangCanopyWhisperTendrilDirect(
                                        level, center, cursor, random, tx + dx, scanY - 1, tz + dz, 2)
                                : Biome38FeatureHelper.hangMossCurtainVineDirect(
                                        level, center, cursor, random, tx + dx, scanY - 1, tz + dz, 2);
                        if (hung > 0) {
                            strandsHung++;
                        }
                        break;
                    }
                }
            }
        }

        // Sparse hush_bell_lily / sun_dew_clover garnish around the mossy root collar
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int fx = tx + dir.getStepX() * 2;
            int fz = tz + dir.getStepZ() * 2;
            int fy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, fx, groundY, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome38FeatureHelper.tryPlaceGroveFlora(level, center, cursor, random, fx, fy + 1, fz,
                        random.nextBoolean() ? "hush_bell_lily" : "sun_dew_clover");
            }
        }

        return true;
    }
}
