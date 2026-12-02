package ddraig.net.entropica.worldgen.feature.biome20;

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
 * Biome #20 Feature #11: {@code Scree Warden Lantern Waymarker Cairn}.
 *
 * <p>Builds a grounded mountaineer trail cairn of {@code Tuff} &amp; {@code Aegis-Plated Stone},
 * a {@code 4}-high {@code Silver Pine Log} post, opposing {@code Silver Pine Fence} cross-arms
 * (supporting {@code ToughFiberRopeBlock.canSurvive} directly overhead), and a hanging retextured
 * {@code entropica:aegis_scree_lantern} that stabilizes surrounding {@code Loose Scree Slabs}!</p>
 */
public class ScreeWardenWaymarkerCairnFeature extends Feature<NoneFeatureConfiguration> {

    public ScreeWardenWaymarkerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int groundY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int ax = alongX ? 1 : 0;
        int az = alongX ? 0 : 1;

        for (int dy = 1; dy <= 7; dy++) {
            for (int step = -1; step <= 2; step++) {
                int tx = cx + step * ax;
                int tz = cz + step * az;
                cursor.set(tx, groundY + dy, tz);
                if (!Biome20FeatureHelper.isAirOrReplaceableScreeCover(level.getBlockState(cursor))) {
                    return false;
                }
            }
        }

        int ropeX = cx - ax;
        int ropeZ = cz - az;
        int ropeGroundY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, ropeX, groundY + 1, ropeZ, 2, 3);
        if (ropeGroundY == Integer.MIN_VALUE || Math.abs(ropeGroundY - groundY) > 2) {
            return false;
        }

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState aegisPlated = Biome20FeatureHelper.aegisPlatedStone();
        BlockState logY = Biome20FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState fence = Biome20FeatureHelper.silverPineFence();
        BlockState capSlab = Biome20FeatureHelper.tuffSlab(SlabType.BOTTOM);
        BlockState hangingLantern = Biome20FeatureHelper.aegisScreeLantern(true);
        BlockState rope = Biome20FeatureHelper.toughFiberRope();
        BlockState bramble = Biome20FeatureHelper.shieldingBramble();
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();

        // 1. Grounded stone cairn plinth
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor,
                            cx + dx, groundY, cz + dz, tuff, andesite, 5);
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, groundY, cz + dz, tuff);
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, groundY + 1, cz + dz,
                            (dx == 0 && dz == 0) ? aegisPlated : tuff);
                }
            }
        }
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 2, cz, tuff);

        // 2. 4-high Silver Pine Log post + Tuff Slab cap
        for (int dy = 3; dy <= 6; dy++) {
            Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + dy, cz, logY);
        }
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 7, cz, capSlab);

        // 3. Forward fence cross-arm + hanging Aegis Scree Lantern
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + ax, groundY + 6, cz + az, fence);
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + ax * 2, groundY + 6, cz + az * 2, fence);
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + ax * 2, groundY + 5, cz + az * 2, hangingLantern);

        // 4. Rear #minecraft:fences cross-arm + top-down climbable Tough Fiber Rope!
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, ropeX, groundY + 6, ropeZ, fence);
        for (int ry = groundY + 5; ry >= Math.max(ropeGroundY + 1, groundY + 2); ry--) {
            cursor.set(ropeX, ry, ropeZ);
            if (Biome20FeatureHelper.canWrite(level, centerChunk, ropeX, ry, ropeZ)
                    && Biome20FeatureHelper.isAirOrReplaceableScreeCover(level.getBlockState(cursor))) {
                Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, ropeX, ry, ropeZ, rope);
            }
        }

        int sideX = cx - az * 2;
        int sideZ = cz + ax * 2;
        int sGy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, sideX, groundY, sideZ, 2, 3);
        if (sGy != Integer.MIN_VALUE) {
            Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, sideX, sGy + 1, sideZ,
                    random.nextBoolean() ? bramble : saxifrage);
        }

        return true;
    }
}
