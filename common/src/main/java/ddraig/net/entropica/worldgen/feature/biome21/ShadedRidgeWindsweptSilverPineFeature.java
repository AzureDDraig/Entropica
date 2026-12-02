package ddraig.net.entropica.worldgen.feature.biome21;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #21 Feature #10: {@code Windswept Timberline Silver-Pine Crag Tree} ({@code 6-11} blocks tall).
 *
 * <p>Places a sparse, wind-sculpted high-timberline {@code Silver Pine} gripping lower and mid ridge
 * basalt shoulders. Uses vertical {@code Axis.Y} {@code entropica:silver_pine_log} segments (preserving
 * unsplit concentric log end-grain) and persistent {@code entropica:silver_pine_leaves} tinted cool
 * shadowed slate-indigo ({@code #465466}) by the biome.</p>
 */
public class ShadedRidgeWindsweptSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeWindsweptSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (gy == Integer.MIN_VALUE || gy > 142 || gy + 13 >= level.getMaxY()) {
            return false;
        }

        // Check trunk clearance
        int totalH = 6 + random.nextInt(5); // 6..10 trunk + crown = 7..11 blocks tall
        for (int dy = 1; dy <= totalH; dy++) {
            cursor.set(cx, gy + dy, cz);
            if (!Biome21FeatureHelper.isAirOrReplaceableRidgeCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction windDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int wxOff = windDir.getStepX();
        int wzOff = windDir.getStepZ();

        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState blueMoss = Biome21FeatureHelper.blueFrozenMoss();
        BlockState logY = Biome21FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState leaves = Biome21FeatureHelper.persistentSilverPineLeaves();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();

        // 1. Grounded crag root pad
        Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, cx, gy, cz, basaltCol, deepslate, 6);
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy, cz, blueMoss);
        int rx = cx - wxOff;
        int rz = cz - wzOff;
        int rgy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, gy, rz, 3, 4);
        if (rgy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, rx, rgy, rz, basaltCol, deepslate, 5);
            Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, rgy + 1, rz, basaltCol);
        }

        // 2. Windswept stepped trunk (6-connected vertical Axis.Y logs with unsplit concentric end-grain)
        int bendY = Math.max(3, totalH / 2 + 1);
        for (int dy = 1; dy <= bendY; dy++) {
            Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + dy, cz, logY);
        }
        for (int dy = bendY; dy <= totalH; dy++) {
            Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + wxOff, gy + dy, cz + wzOff, logY);
        }

        // 3. Asymmetric windswept alpine needle boughs
        int lowerTierY = Math.max(3, bendY - 1);
        placeLeafIfAir(level, centerChunk, cursor, cx - wxOff, gy + lowerTierY, cz - wzOff, leaves);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            placeLeafIfAir(level, centerChunk, cursor, cx + side.getStepX(), gy + lowerTierY, cz + side.getStepZ(), leaves);
            placeLeafIfAir(level, centerChunk, cursor,
                    cx + wxOff + side.getStepX(), gy + bendY + 1, cz + wzOff + side.getStepZ(), leaves);
        }
        placeLeafIfAir(level, centerChunk, cursor, cx + wxOff * 2, gy + lowerTierY, cz + wzOff * 2, leaves);
        placeLeafIfAir(level, centerChunk, cursor, cx + wxOff * 2, gy + bendY, cz + wzOff * 2, leaves);
        placeLeafIfAir(level, centerChunk, cursor, cx + wxOff * 3, gy + bendY + 1, cz + wzOff * 3, leaves);

        // Upper crown spire
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (side != windDir.getOpposite()) {
                placeLeafIfAir(level, centerChunk, cursor,
                        cx + wxOff + side.getStepX(), gy + totalH - 1, cz + wzOff + side.getStepZ(), leaves);
            }
        }
        placeLeafIfAir(level, centerChunk, cursor, cx + wxOff, gy + totalH + 1, cz + wzOff, leaves);
        placeLeafIfAir(level, centerChunk, cursor, cx + wxOff * 2, gy + totalH, cz + wzOff * 2, leaves);

        // Understory moss & bellwort
        int fgy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 2, gy, cz - 1, 3, 4);
        if (fgy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx + 2, fgy + 1, cz - 1, bellwort);
        }
        int mgy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 2, gy, cz + 1, 3, 4);
        if (mgy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx - 2, mgy + 1, cz + 1, eclipseMoss);
        }

        return true;
    }

    private static void placeLeafIfAir(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState leaves
    ) {
        if (!Biome21FeatureHelper.canWrite(level, centerChunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        if (Biome21FeatureHelper.isAirOrReplaceableRidgeCover(level.getBlockState(cursor))) {
            level.setBlock(cursor, leaves, 2);
        }
    }
}
