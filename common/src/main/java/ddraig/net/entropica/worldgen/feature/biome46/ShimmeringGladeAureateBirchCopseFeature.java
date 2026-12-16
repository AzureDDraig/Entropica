package ddraig.net.entropica.worldgen.feature.biome46;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #46 Feature #3: Aureate-Birch Companion Copse ({@code shimmering_glade_aureate_copse}).
 *
 * <p>Strict ground-only {@code 6-8} block {@code entropica:aureate_pear_log} / {@code minecraft:birch_log}
 * companion tree paired ({@code 3-4} blocks apart, both strictly ground-checked &amp; non-overlapping)
 * with a low mossy aureate-birch bush, {@code entropica:amber_nectar_blossom} blooms at the roots,
 * and {@code 1-2} hanging vanilla Glowberry Vines under outer boughs.
 */
public class ShimmeringGladeAureateBirchCopseFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] COMPANION_OFFSETS = {
            {3, 1}, {3, -1}, {-3, 1}, {-3, -1},
            {1, 3}, {-1, 3}, {1, -3}, {-1, -3},
            {4, 0}, {-4, 0}, {0, 4}, {0, -4},
            {3, 2}, {-3, 2}, {2, 3}, {-2, -3}
    };

    public ShimmeringGladeAureateBirchCopseFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeAureateBirchCopseFeature() {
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int treeHeight = 6 + random.nextInt(3); // 6..8 blocks tall
        int groundY = Biome46FeatureHelper.findStrictTreeGroundY(level, center, cursor, ox, origin.getY(), oz, treeHeight);
        if (groundY == Integer.MIN_VALUE || groundY + treeHeight + 4 >= level.getMaxY() - 2) {
            return false;
        }

        cursor.set(ox, groundY, oz);
        if (!Biome46FeatureHelper.isStrictTreeNaturalGround(level.getBlockState(cursor))
                || Biome46FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, center, cursor, ox, groundY, oz, treeHeight)) {
            return false;
        }

        for (int dy = 1; dy <= treeHeight + 1; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome46FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Pre-verify ground-only, non-overlapping companion bush spot 3-4 blocks away BEFORE placing the primary tree
        int startIdx = random.nextInt(COMPANION_OFFSETS.length);
        int sx = Integer.MIN_VALUE;
        int sz = Integer.MIN_VALUE;
        int bushGroundY = Integer.MIN_VALUE;
        for (int i = 0; i < COMPANION_OFFSETS.length; i++) {
            int[] off = COMPANION_OFFSETS[(startIdx + i) % COMPANION_OFFSETS.length];
            int cx = ox + off[0];
            int cz = oz + off[1];
            if (!Biome46FeatureHelper.isWithinWriteWindow(center, cx - 2, cz - 2)
                    || !Biome46FeatureHelper.isWithinWriteWindow(center, cx + 2, cz + 2)) {
                continue;
            }
            int gy = Biome46FeatureHelper.findStrictTreeGroundY(level, center, cursor, cx, groundY + 1, cz, 4);
            if (gy != Integer.MIN_VALUE && Math.abs(gy - groundY) <= 2) {
                cursor.set(cx, gy, cz);
                if (Biome46FeatureHelper.isStrictTreeNaturalGround(level.getBlockState(cursor))) {
                    sx = cx;
                    sz = cz;
                    bushGroundY = gy;
                    break;
                }
            }
        }

        if (bushGroundY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState aureateLogY = Biome46FeatureHelper.aureatePearLog(Direction.Axis.Y);
        BlockState birchLogY = Biome46FeatureHelper.birchLog(Direction.Axis.Y);
        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();
        BlockState overgrownCalcite = Biome46FeatureHelper.overgrownAureateCalcite();
        BlockState overgrown = Biome46FeatureHelper.overgrownStone();

        // 1. Place 6-8 block Aureate-Pear / Birch companion tree at (ox, groundY, oz)
        Biome46FeatureHelper.fillFoundationDown(level, center, cursor, ox, groundY, oz, overgrown, overgrownCalcite, 3);
        boolean aureatePrimaryTrunk = random.nextBoolean();
        for (int dy = 1; dy <= treeHeight; dy++) {
            BlockState segLog = (aureatePrimaryTrunk || dy >= treeHeight - 1) ? aureateLogY : birchLogY;
            Biome46FeatureHelper.safeSetBlock(level, center, cursor, ox, groundY + dy, oz, segLog);
        }

        int crownY = groundY + treeHeight;
        List<BlockPos> boughTips = new ArrayList<>(4);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int limbY = (dir.getAxis() == Direction.Axis.X) ? (crownY - 1) : Math.max(groundY + 4, crownY - 2);
            BlockState limbLog = Biome46FeatureHelper.aureatePearLog(dir.getAxis());
            int bx1 = ox + dir.getStepX();
            int bz1 = oz + dir.getStepZ();
            int bx2 = ox + dir.getStepX() * 2;
            int bz2 = oz + dir.getStepZ() * 2;
            Biome46FeatureHelper.safeSetSoft(level, center, cursor, bx1, limbY, bz1, limbLog);
            if (dir.getAxis() == Direction.Axis.X || random.nextBoolean()) {
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, bx2, limbY, bz2, limbLog);
                boughTips.add(new BlockPos(bx2, limbY, bz2));
            } else {
                boughTips.add(new BlockPos(bx1, limbY, bz1));
            }
        }

        for (int dy = -2; dy <= 1; dy++) {
            int ly = crownY + dy;
            if (ly < groundY + 4) {
                continue;
            }
            double rad = switch (dy) {
                case 1 -> 1.85D;
                case 0 -> 2.75D;
                case -1 -> 2.95D;
                default -> 2.25D;
            };
            double radSq = rad * rad;
            int span = (int) Math.ceil(rad);
            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    double dSq = dx * dx + dz * dz;
                    if (dSq > radSq) {
                        continue;
                    }
                    if (dy == -2 && dSq < 1.5D) {
                        continue;
                    }
                    if (dSq > radSq * 0.80D && random.nextInt(4) == 0) {
                        continue;
                    }
                    Biome46FeatureHelper.safeSetLeaf(
                            level, center, cursor,
                            ox + dx, ly, oz + dz,
                            Biome46FeatureHelper.aureateCopseCanopyLeaf(random));
                }
            }
        }

        // Hang 1-2 vanilla Glowberry Vines strictly under solid outer boughs
        int targetVines = 1 + random.nextInt(2); // 1..2
        int placedVines = 0;
        for (BlockPos tip : boughTips) {
            if (placedVines >= targetVines) {
                break;
            }
            if (Math.abs(tip.getX() - ox) + Math.abs(tip.getZ() - oz) < 2) {
                continue;
            }
            int len = 1 + random.nextInt(2); // 1..2 blocks
            if (Biome46FeatureHelper.tryHangGlowberryStrand(
                    level, center, cursor, random, tip.getX(), tip.getY(), tip.getZ(), len, placedVines == 0)) {
                placedVines++;
            }
        }
        for (int attempt = 0; attempt < 14 && placedVines < targetVines; attempt++) {
            int vx = ox + random.nextInt(5) - 2;
            int vz = oz + random.nextInt(5) - 2;
            if (Math.abs(vx - ox) <= 1 && Math.abs(vz - oz) <= 1) {
                continue;
            }
            int vy = crownY - 1;
            cursor.set(vx, vy, vz);
            if (level.getBlockState(cursor).getBlock() instanceof LeavesBlock) {
                if (Biome46FeatureHelper.tryHangGlowberryStrand(
                        level, center, cursor, random, vx, vy, vz, 1 + random.nextInt(2), placedVines == 0)) {
                    placedVines++;
                }
            }
        }

        // 2. Place paired low mossy bush 3-4 blocks away at (sx, bushGroundY, sz)
        Biome46FeatureHelper.fillFoundationDown(level, center, cursor, sx, bushGroundY, sz, overgrown, vitaeMoss, 2);
        int bushCoreH = 1 + random.nextInt(2); // 1..2 block woody core
        BlockState bushWood = random.nextBoolean() ? aureateLogY : birchLogY;
        for (int dy = 1; dy <= bushCoreH; dy++) {
            Biome46FeatureHelper.safeSetBlock(level, center, cursor, sx, bushGroundY + dy, sz, bushWood);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            Biome46FeatureHelper.safeSetLeaf(
                    level, center, cursor,
                    sx + dir.getStepX(), bushGroundY + bushCoreH, sz + dir.getStepZ(),
                    Biome46FeatureHelper.aureateCopseCanopyLeaf(random));
        }
        Biome46FeatureHelper.safeSetLeaf(
                level, center, cursor,
                sx, bushGroundY + bushCoreH + 1, sz,
                Biome46FeatureHelper.aureatePearLeaves());

        // 3. Nestle 2-3 Amber Nectar Blossoms around the roots of the copse
        int targetBlooms = 2 + random.nextInt(2); // 2..3
        int placedBlooms = 0;
        int midX = (ox + sx) / 2;
        int midZ = (oz + sz) / 2;
        int[][] rootProbes = {
                {ox + 1, oz}, {ox - 1, oz}, {ox, oz + 1}, {ox, oz - 1},
                {midX, midZ}, {sx + 1, sz + 1}, {sx - 1, sz + 1}, {ox + 2, oz - 1}
        };
        int probeStart = random.nextInt(rootProbes.length);
        for (int i = 0; i < rootProbes.length && placedBlooms < targetBlooms; i++) {
            int[] rp = rootProbes[(probeStart + i) % rootProbes.length];
            int by = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, rp[0], groundY, rp[1], 2, 2);
            if (by != Integer.MIN_VALUE) {
                if (Biome46FeatureHelper.tryPlaceGladeFlora(
                        level, center, cursor, rp[0], by + 1, rp[1], Biome46FeatureHelper.amberNectarBlossom())) {
                    placedBlooms++;
                }
            }
        }

        return true;
    }
}
