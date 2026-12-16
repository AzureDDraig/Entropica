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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #39 Feature #8: Fallen Steppe Ash Log ({@code static_steppe_fallen_ash_log}).
 * Lays a horizontal 4-6 block lightning-split fallen {@code zephyr_ash_log} (with matching
 * horizontal {@code AXIS}) plus a charred {@code fulgurite_pine_log} fork segment resting on
 * ground, accented with 1-2 cardinal-mounted {@code static_fungal_shelf_cap}s and 1 nearby
 * {@code spark_thistle}.
 */
public class FallenSteppeAshLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenSteppeAshLogFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 4 >= level.getMaxY() - 2) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis mainAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        int len = 4 + random.nextInt(3); // 4..6 blocks long
        int start = -(len / 2);

        for (int i = 0; i < len; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);
            int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, lx, baseY, lz, 2, 3);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                return false;
            }
            cursor.set(lx, baseY + 1, lz);
            if (!Biome39FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState ashLog = Biome39FeatureHelper.zephyrAshLog(mainAxis);
        BlockState turfStone = Biome39FeatureHelper.steppeTurfStone();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();

        List<int[]> mainLogBlocks = new ArrayList<>();
        for (int i = 0; i < len; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);

            BlockState bedCap = (i == len - 1) ? coarseDirt : turfStone;
            Biome39FeatureHelper.fillFoundationDown(level, center, cursor, lx, baseY, lz, stoneFill, bedCap, 3);
            Biome39FeatureHelper.safeSetBlock(level, center, cursor, lx, baseY + 1, lz, ashLog);
            mainLogBlocks.add(new int[]{lx, baseY + 1, lz});
        }

        // Charred lightning-split fulgurite_pine_log fork segment branching off near one end
        Direction sideA = alongX ? Direction.NORTH : Direction.WEST;
        Direction sideB = alongX ? Direction.SOUTH : Direction.EAST;
        Direction forkDir = random.nextBoolean() ? sideA : sideB;
        BlockState pineForkLog = Biome39FeatureHelper.fulguritePineLog(forkDir.getAxis());

        int splitIndex = Math.max(1, len - 2);
        int[] splitAnchor = mainLogBlocks.get(splitIndex);
        int forkLen = 1 + random.nextInt(2); // 1..2 block fork segment
        for (int f = 1; f <= forkLen; f++) {
            int fx = splitAnchor[0] + forkDir.getStepX() * f + (f == 2 ? (alongX ? 1 : 0) : 0);
            int fz = splitAnchor[2] + forkDir.getStepZ() * f + (f == 2 ? (alongX ? 0 : 1) : 0);
            int fgy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, fx, baseY, fz, 2, 2);
            if (fgy != Integer.MIN_VALUE && Math.abs(fgy - baseY) <= 1) {
                Biome39FeatureHelper.fillFoundationDown(level, center, cursor, fx, baseY, fz, stoneFill, coarseDirt, 3);
                Biome39FeatureHelper.safeSetSoft(level, center, cursor, fx, baseY + 1, fz, pineForkLog);
            }
        }

        // Attach 1-2 cardinal-mounted static_fungal_shelf_cap brackets facing outward on log bark sides
        Direction[] barkSides = {sideA, sideB};
        int targetShelves = 1 + random.nextInt(2);
        int placedShelves = 0;
        for (int i = 1; i < len - 1 && placedShelves < targetShelves; i++) {
            int[] seg = mainLogBlocks.get(i);
            Direction pref = barkSides[(i + random.nextInt(2)) & 1];
            Direction alt = (pref == sideA) ? sideB : sideA;
            if (Biome39FeatureHelper.tryAttachStaticShelfCap(level, center, cursor, seg[0], seg[1], seg[2], pref)
                    || Biome39FeatureHelper.tryAttachStaticShelfCap(level, center, cursor, seg[0], seg[1], seg[2], alt)) {
                placedShelves++;
            }
        }
        if (placedShelves == 0) {
            for (int[] seg : mainLogBlocks) {
                if (Biome39FeatureHelper.tryAttachStaticShelfCap(level, center, cursor, seg[0], seg[1], seg[2], sideA)
                        || Biome39FeatureHelper.tryAttachStaticShelfCap(level, center, cursor, seg[0], seg[1], seg[2], sideB)) {
                    break;
                }
            }
        }

        // Place 1 nearby spark_thistle beside the fallen trunk
        Direction thistleSide = forkDir.getOpposite();
        boolean placedThistle = false;
        for (int i = 0; i < len && !placedThistle; i++) {
            int[] seg = mainLogBlocks.get((i + 1) % len);
            int tx = seg[0] + thistleSide.getStepX();
            int tz = seg[2] + thistleSide.getStepZ();
            int tgy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, tx, baseY, tz, 1, 2);
            if (tgy != Integer.MIN_VALUE && Math.abs(tgy - baseY) <= 1) {
                Biome39FeatureHelper.fillFoundationDown(level, center, cursor, tx, tgy, tz, stoneFill, turfStone, 2);
                placedThistle = Biome39FeatureHelper.tryPlaceSparkThistleDirect(level, center, cursor, tx, tgy + 1, tz);
            }
        }

        return true;
    }
}
