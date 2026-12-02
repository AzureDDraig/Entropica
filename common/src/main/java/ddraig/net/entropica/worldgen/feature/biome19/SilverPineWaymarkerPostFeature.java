package ddraig.net.entropica.worldgen.feature.biome19;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #19 Feature #9: {@code Woodsman Waymarker Lantern Post}.
 *
 * <p>Builds a grounded forester trail cairn of {@code Mossy Cobblestone} &amp; {@code Tuff},
 * a {@code 4}-block {@code Silver Pine Log} post, opposing {@code Silver Pine Fence} cross-arms
 * (satisfying {@code ToughFiberRopeBlock.canSurvive} directly above the {@code Tough Fiber Rope}
 * guy-line!), and a hanging {@code entropica:silver_pine_lantern}.</p>
 */
public class SilverPineWaymarkerPostFeature extends Feature<NoneFeatureConfiguration> {

    public SilverPineWaymarkerPostFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 3, centerChunk.getMaxBlockX() - 3);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 3, centerChunk.getMaxBlockZ() - 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        // Verify 7-block vertical clearance for post, cross-arms, lantern & rope
        for (int dy = 1; dy <= 7; dy++) {
            for (int dx = -1; dx <= 2; dx++) {
                cursor.set(cx + dx, groundY + dy, cz);
                if (!Biome19FeatureHelper.isAirOrSoftGroundCover(level.getBlockState(cursor))) {
                    return false;
                }
            }
        }
        // Verify ground under rope (-1, 0) so rope reaches down cleanly
        int ropeGroundY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 1, groundY + 1, cz, 1, 2);
        if (ropeGroundY == Integer.MIN_VALUE || Math.abs(ropeGroundY - groundY) > 1) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int ax = alongX ? 1 : 0;
        int az = alongX ? 0 : 1;

        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState logY = Biome19FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState fence = Biome19FeatureHelper.silverPineFence();
        BlockState slabBot = Biome19FeatureHelper.silverPineSlab(SlabType.BOTTOM);
        BlockState hangingLantern = Biome19FeatureHelper.silverPineLantern(true);
        BlockState rope = Biome19FeatureHelper.toughFiberRope();

        // 1. Grounded stone cairn plinth (rooted 1 block into soil)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, groundY, cz + dz, tuff);
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, groundY + 1, cz + dz,
                            (dx == 0 && dz == 0) ? tuff : mossyCobble);
                }
            }
        }
        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 2, cz, tuff);

        // 2. 4-high Silver Pine Log post + snow-shedding slab cap
        for (int dy = 3; dy <= 6; dy++) {
            Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + dy, cz, logY);
        }
        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 7, cz, slabBot);

        // 3. Forward fence arm + hanging Silver-Pine Warden Lantern
        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + ax, groundY + 6, cz + az, fence);
        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + ax * 2, groundY + 6, cz + az * 2, fence);
        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + ax * 2, groundY + 5, cz + az * 2, hangingLantern);

        // 4. Rear #minecraft:fences arm at (cx - ax, groundY + 6, cz - az) + top-down Tough Fiber Rope column!
        int rx = cx - ax;
        int rz = cz - az;
        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, groundY + 6, rz, fence);
        for (int ry = groundY + 5; ry >= groundY + 2; ry--) {
            cursor.set(rx, ry, rz);
            if (Biome19FeatureHelper.canWrite(level, centerChunk, rx, ry, rz)
                    && Biome19FeatureHelper.isAirOrSoftGroundCover(level.getBlockState(cursor))
                    && rope.canSurvive(level, cursor)) {
                level.setBlock(cursor, rope, 2);
            }
        }

        return true;
    }
}
