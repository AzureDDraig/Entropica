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
 * Biome #46 Feature #2: Golden Birch Glade Tree ({@code shimmering_glade_golden_birch}).
 *
 * <p>Strict ground-only graceful {@code 7-10} block {@code minecraft:birch_log} glade tree
 * with a layered golden {@code minecraft:birch_leaves[persistent=false]} ({@code 85%}) +
 * {@code entropica:aureate_pear_leaves[persistent=false]} ({@code 15%}) crown and {@code 1-3}
 * hanging vanilla Glowberry Vines ({@code minecraft:cave_vines_plant} / {@code minecraft:cave_vines}
 * with glowing berries) strictly underneath solid outer boughs.
 */
public class ShimmeringGladeGoldenBirchFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeGoldenBirchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeGoldenBirchFeature() {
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 7, oz - 7)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 7, oz + 7)) {
            return false;
        }

        int height = 7 + random.nextInt(4); // 7..10 blocks tall
        int groundY = Biome46FeatureHelper.findStrictTreeGroundY(level, center, cursor, ox, origin.getY(), oz, height);
        if (groundY == Integer.MIN_VALUE || groundY + height + 5 >= level.getMaxY() - 2) {
            return false;
        }

        cursor.set(ox, groundY, oz);
        if (!Biome46FeatureHelper.isStrictTreeNaturalGround(level.getBlockState(cursor))
                || Biome46FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, center, cursor, ox, groundY, oz, height)) {
            return false;
        }

        for (int dy = 1; dy <= height + 2; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome46FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState birchLogY = Biome46FeatureHelper.birchLog(Direction.Axis.Y);
        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();
        BlockState overgrown = Biome46FeatureHelper.overgrownStone();

        // Anchor fertile mossy soil beneath the birch base
        Biome46FeatureHelper.fillFoundationDown(level, center, cursor, ox, groundY, oz, overgrown, vitaeMoss, 3);

        // Subtle mossy root cushions on 1-2 sides
        Direction[] horiz = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        int startDirIdx = random.nextInt(horiz.length);
        for (int i = 0; i < 2; i++) {
            Direction dir = horiz[(startDirIdx + i) % horiz.length];
            int rx = ox + dir.getStepX();
            int rz = oz + dir.getStepZ();
            int ry = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, rx, groundY, rz, 1, 2);
            if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 1) {
                Biome46FeatureHelper.fillFoundationDown(level, center, cursor, rx, ry, rz, overgrown, vitaeMoss, 2);
                if (random.nextBoolean()) {
                    BlockState rootBloom = random.nextBoolean()
                            ? Biome46FeatureHelper.shimmeringMirageBlossom()
                            : Biome46FeatureHelper.sunDewPrismLily();
                    Biome46FeatureHelper.tryPlaceGladeFlora(level, center, cursor, rx, ry + 1, rz, rootBloom);
                }
            }
        }

        // Graceful slender birch trunk with optional gentle 1-block upper sway on tall 9-10 block trees
        Direction swayDir = horiz[random.nextInt(horiz.length)];
        boolean hasGentleSway = height >= 9 && random.nextBoolean();
        int swayDy = height - 2;
        int curX = ox;
        int curZ = oz;

        for (int dy = 1; dy <= height; dy++) {
            if (hasGentleSway && dy == swayDy) {
                Biome46FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ, birchLogY);
                curX += swayDir.getStepX();
                curZ += swayDir.getStepZ();
            }
            Biome46FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ, birchLogY);
        }

        int crownX = curX;
        int crownY = groundY + height;
        int crownZ = curZ;

        // 4 graceful spreading boughs (birch_log accented at outer tips with aureate_pear_log)
        // Ensures every non-persistent leaf is within 1-3 blocks of wood and provides solid anchors for Glowberry Vines
        List<BlockPos> outerBoughAnchors = new ArrayList<>(8);
        for (Direction dir : horiz) {
            int boughY = (dir == swayDir || dir == swayDir.getOpposite())
                    ? (crownY - 1)
                    : Math.max(groundY + 5, crownY - 2);
            BlockState innerLimb = Biome46FeatureHelper.birchLog(dir.getAxis());
            BlockState outerLimb = (random.nextInt(3) == 0)
                    ? Biome46FeatureHelper.aureatePearLog(dir.getAxis())
                    : Biome46FeatureHelper.birchLog(dir.getAxis());

            int bx1 = crownX + dir.getStepX();
            int bz1 = crownZ + dir.getStepZ();
            int bx2 = crownX + dir.getStepX() * 2;
            int bz2 = crownZ + dir.getStepZ() * 2;

            Biome46FeatureHelper.safeSetSoft(level, center, cursor, bx1, boughY, bz1, innerLimb);
            Biome46FeatureHelper.safeSetSoft(level, center, cursor, bx2, boughY, bz2, outerLimb);
            outerBoughAnchors.add(new BlockPos(bx2, boughY, bz2));
        }

        // Layered golden birch crown: 85% birch_leaves[persistent=false] + 15% aureate_pear_leaves[persistent=false]
        int minLeafY = groundY + 4;
        for (int dy = -2; dy <= 2; dy++) {
            int ly = crownY + dy;
            if (ly < minLeafY) {
                continue;
            }
            double horizRad = switch (dy) {
                case 2 -> 1.15D;
                case 1 -> 2.35D;
                case 0 -> 3.35D;
                case -1 -> 3.55D;
                default -> 2.75D;
            };
            double radSq = horizRad * horizRad;
            int span = (int) Math.ceil(horizRad);
            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    double dSq = dx * dx + dz * dz;
                    if (dSq > radSq) {
                        continue;
                    }
                    if (dy == -2 && dSq < 1.9D) {
                        continue; // airy inner glade canopy hollow around trunk
                    }
                    if (dy <= 0 && dSq > radSq * 0.80D && random.nextInt(4) == 0) {
                        continue; // dappled sunlit birch rim
                    }
                    Biome46FeatureHelper.safeSetLeaf(
                            level, center, cursor,
                            crownX + dx, ly, crownZ + dz,
                            Biome46FeatureHelper.goldenBirchCanopyLeaf(random));
                }
            }
        }

        // 1-3 hanging vanilla Glowberry Vines (1-3 blocks long) strictly underneath solid outer boughs
        int targetVines = 1 + random.nextInt(3); // 1..3
        int placedVines = 0;

        int boughOffset = random.nextInt(outerBoughAnchors.size());
        for (int i = 0; i < outerBoughAnchors.size() && placedVines < targetVines; i++) {
            BlockPos boughTip = outerBoughAnchors.get((boughOffset + i) % outerBoughAnchors.size());
            int strandLen = 1 + random.nextInt(3); // 1..3 blocks
            boolean forceFirstGlow = (placedVines == 0);
            if (Biome46FeatureHelper.tryHangGlowberryStrand(
                    level, center, cursor, random,
                    boughTip.getX(), boughTip.getY(), boughTip.getZ(),
                    strandLen, forceFirstGlow)) {
                placedVines++;
            }
        }

        // Secondary outer canopy-bough scan if any primary bough tip lacked downward clearance
        for (int attempt = 0; attempt < 18 && placedVines < targetVines; attempt++) {
            int vx = crownX + random.nextInt(7) - 3;
            int vz = crownZ + random.nextInt(7) - 3;
            if (Math.abs(vx - crownX) <= 1 && Math.abs(vz - crownZ) <= 1) {
                continue;
            }
            for (int vy = crownY - 2; vy <= crownY - 1; vy++) {
                if (vy < minLeafY) {
                    continue;
                }
                cursor.set(vx, vy, vz);
                if (level.getBlockState(cursor).getBlock() instanceof LeavesBlock) {
                    int strandLen = 1 + random.nextInt(3);
                    boolean forceFirstGlow = (placedVines == 0);
                    if (Biome46FeatureHelper.tryHangGlowberryStrand(
                            level, center, cursor, random, vx, vy, vz, strandLen, forceFirstGlow)) {
                        placedVines++;
                    }
                    break;
                }
            }
        }

        return true;
    }
}
