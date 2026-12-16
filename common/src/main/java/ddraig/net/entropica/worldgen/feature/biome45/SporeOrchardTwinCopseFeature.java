package ddraig.net.entropica.worldgen.feature.biome45;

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
 * Biome #45 Feature #4: Twin Spore-Wood Orchard Copse ({@code spore_orchard_twin_copse}).
 *
 * <p>Ground-only compact {@code 5-6} block young {@code Spore-Wood} orchard tree paired
 * ({@code 3-4} blocks away, also ground-verified &amp; non-overlapping) with a low mossy
 * {@code Spore-Wood} shrub and {@code 1-2} {@code yellow_spore_pod} / {@code verdant_parasol_mushroom}
 * blooms.
 */
public class SporeOrchardTwinCopseFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] COMPANION_OFFSETS = {
            {3, 1}, {3, -1}, {-3, 1}, {-3, -1},
            {1, 3}, {-1, 3}, {1, -3}, {-1, -3},
            {4, 0}, {-4, 0}, {0, 4}, {0, -4},
            {3, 2}, {-3, 2}, {2, 3}, {-2, -3}
    };

    public SporeOrchardTwinCopseFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardTwinCopseFeature() {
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int treeHeight = 5 + random.nextInt(2); // 5..6 blocks tall
        int groundY = Biome45FeatureHelper.findStrictTreeGroundY(level, center, cursor, ox, origin.getY(), oz, treeHeight);
        if (groundY == Integer.MIN_VALUE || groundY + treeHeight + 3 >= level.getMaxY() - 2) {
            return false;
        }

        cursor.set(ox, groundY, oz);
        if (!Biome45FeatureHelper.isStrictTreeNaturalGround(level.getBlockState(cursor))
                || Biome45FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, center, cursor, ox, groundY, oz, treeHeight)) {
            return false;
        }

        for (int dy = 1; dy <= treeHeight + 1; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome45FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Pre-verify a ground-only, non-overlapping companion spot 3-4 blocks away BEFORE placing the primary tree
        int startIdx = random.nextInt(COMPANION_OFFSETS.length);
        int sx = Integer.MIN_VALUE;
        int sz = Integer.MIN_VALUE;
        int shrubGroundY = Integer.MIN_VALUE;
        for (int i = 0; i < COMPANION_OFFSETS.length; i++) {
            int[] off = COMPANION_OFFSETS[(startIdx + i) % COMPANION_OFFSETS.length];
            int cx = ox + off[0];
            int cz = oz + off[1];
            if (!Biome45FeatureHelper.isWithinWriteWindow(center, cx - 2, cz - 2)
                    || !Biome45FeatureHelper.isWithinWriteWindow(center, cx + 2, cz + 2)) {
                continue;
            }
            int gy = Biome45FeatureHelper.findStrictTreeGroundY(level, center, cursor, cx, groundY + 1, cz, 4);
            if (gy != Integer.MIN_VALUE && Math.abs(gy - groundY) <= 2) {
                cursor.set(cx, gy, cz);
                if (Biome45FeatureHelper.isStrictTreeNaturalGround(level.getBlockState(cursor))) {
                    sx = cx;
                    sz = cz;
                    shrubGroundY = gy;
                    break;
                }
            }
        }

        if (shrubGroundY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState logY = Biome45FeatureHelper.sporeWoodLog(Direction.Axis.Y);
        BlockState barkY = Biome45FeatureHelper.sporeWood(Direction.Axis.Y);
        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();

        // 1. Place compact 5-6 block young Spore-Wood orchard tree at (ox, groundY, oz)
        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, ox, groundY, oz, overgrown, loam, 3);
        for (int dy = 1; dy <= treeHeight; dy++) {
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, ox, groundY + dy, oz,
                    dy == treeHeight ? barkY : logY);
        }

        int crownY = groundY + treeHeight;
        Direction limbAxisDir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        BlockState limbWood = Biome45FeatureHelper.sporeWood(limbAxisDir.getAxis());
        Biome45FeatureHelper.safeSetSoft(level, center, cursor,
                ox + limbAxisDir.getStepX(), crownY - 1, oz + limbAxisDir.getStepZ(), limbWood);
        Biome45FeatureHelper.safeSetSoft(level, center, cursor,
                ox - limbAxisDir.getStepX(), crownY - 1, oz - limbAxisDir.getStepZ(), limbWood);

        for (int dy = -1; dy <= 1; dy++) {
            int ly = crownY + dy;
            int rad = (dy == 1) ? 1 : 2;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) == rad && Math.abs(dz) == rad && (dy == 1 || random.nextBoolean())) {
                        continue;
                    }
                    Biome45FeatureHelper.safeSetLeaf(level, center, cursor,
                            ox + dx, ly, oz + dz,
                            Biome45FeatureHelper.orchardCanopyLeaf(random));
                }
            }
        }

        // Single shelf bracket on young trunk
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (Biome45FeatureHelper.tryMountFungalShelf(level, center, cursor, ox, groundY + 2, oz, dir)) {
                break;
            }
        }

        // 2. Place paired low mossy Spore-Wood shrub 3-4 blocks away at (sx, shrubGroundY, sz)
        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, sx, shrubGroundY, sz, overgrown, vitaeMoss, 2);
        int shrubCoreH = 1 + random.nextInt(2); // 1..2 block woody core
        for (int dy = 1; dy <= shrubCoreH; dy++) {
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, sx, shrubGroundY + dy, sz, barkY);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            Biome45FeatureHelper.safeSetLeaf(level, center, cursor,
                    sx + dir.getStepX(), shrubGroundY + shrubCoreH, sz + dir.getStepZ(),
                    Biome45FeatureHelper.orchardCanopyLeaf(random));
        }
        Biome45FeatureHelper.safeSetLeaf(level, center, cursor,
                sx, shrubGroundY + shrubCoreH + 1, sz,
                Biome45FeatureHelper.orchardCanopyLeaf(random));

        // 3. 1-2 yellow_spore_pod / verdant_parasol_mushroom blooms around the copse floor
        int targetBlooms = 1 + random.nextInt(2); // 1..2
        int placedBlooms = 0;
        int midX = (ox + sx) / 2;
        int midZ = (oz + sz) / 2;
        int[][] bloomProbes = {
                {midX, midZ},
                {sx + 1, sz + 1},
                {sx - 1, sz + 1},
                {ox + 2, oz - 1},
                {ox - 2, oz + 1}
        };
        for (int[] bp : bloomProbes) {
            if (placedBlooms >= targetBlooms) {
                break;
            }
            int by = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, bp[0], shrubGroundY, bp[1], 2, 2);
            if (by != Integer.MIN_VALUE) {
                BlockState bloom = (placedBlooms == 0 && random.nextBoolean())
                        ? Biome45FeatureHelper.yellowSporePod()
                        : Biome45FeatureHelper.verdantParasolMushroom();
                if (Biome45FeatureHelper.tryPlaceOrchardFlora(level, center, cursor, bp[0], by + 1, bp[1], bloom)) {
                    placedBlooms++;
                }
            }
        }

        return true;
    }
}
