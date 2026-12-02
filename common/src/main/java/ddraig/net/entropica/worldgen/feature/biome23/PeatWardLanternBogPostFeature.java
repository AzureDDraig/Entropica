package ddraig.net.entropica.worldgen.feature.biome23;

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
 * Biome #23 Feature 11: {@code boreal_heath_ward_lantern_post}
 * Natural {@code Tuff}, {@code Mossy Cobblestone}, {@code Spruce Log}, and {@code Spruce Fence}
 * bog-trail post suspending {@code 1} glowing {@code Peat-Ward Lantern} (Light 15) above
 * moorland stepping stones (strictly zero cut-masonry variants).
 */
public class PeatWardLanternBogPostFeature extends Feature<NoneFeatureConfiguration> {

    public PeatWardLanternBogPostFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, groundY, cz, 10)) {
            return false;
        }

        Direction armDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction guyDir = armDir.getClockWise();

        for (int dy = 1; dy <= 7; dy++) {
            if (!Biome23FeatureHelper.canWrite(level, centerChunk, cx, groundY + dy, cz)) {
                return false;
            }
            cursor.set(cx, groundY + dy, cz);
            if (!Biome23FeatureHelper.isAirOrReplaceableHeathCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        int lanX = cx + armDir.getStepX() * 2;
        int lanZ = cz + armDir.getStepZ() * 2;
        if (!Biome23FeatureHelper.canWrite(level, centerChunk, lanX, groundY + 6, lanZ)) {
            return false;
        }
        cursor.set(lanX, groundY + 5, lanZ);
        if (!Biome23FeatureHelper.isAirOrReplaceableHeathCover(level.getBlockState(cursor))) {
            return false;
        }

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuffWall = Biome23FeatureHelper.tuffWall();
        BlockState spruceLogY = Biome23FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState spruceFence = Biome23FeatureHelper.spruceFence();
        BlockState spruceSlab = Biome23FeatureHelper.spruceSlab(SlabType.BOTTOM);
        BlockState hangingLantern = Biome23FeatureHelper.peatWardLantern(true);
        BlockState rope = Biome23FeatureHelper.toughFiberRope();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();

        // 1. Natural Tuff & Mossy Cobblestone cairn collar
        Biome23FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, groundY, cz, tuff, mossyCobble, 6);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 1, cz, mossyCobble);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 2, cz, tuffWall);

        for (Direction card : Direction.Plane.HORIZONTAL) {
            int bx = cx + card.getStepX();
            int bz = cz + card.getStepZ();
            int by = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, groundY, bz, 2, 2);
            if (by != Integer.MIN_VALUE && Math.abs(by - groundY) <= 1 && random.nextBoolean()) {
                Biome23FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, by, bz, tuff, rottenPeat, 5);
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, groundY + 1, bz, tuff);
            }
        }

        // 2. Spruce Log mast & Spruce Fence cross-arm (dy = 3..7)
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 3, cz, spruceLogY);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 4, cz, spruceLogY);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 5, cz, spruceFence);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 6, cz, spruceFence);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 7, cz, spruceSlab);

        // 3. Cantilevered Spruce Fence arm + 1 Hanging Peat-Ward Lantern
        Biome23FeatureHelper.safeSetBlock(
                level, centerChunk, cursor, cx + armDir.getStepX(), groundY + 6, cz + armDir.getStepZ(), spruceFence);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, lanX, groundY + 6, lanZ, spruceFence);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, lanX, groundY + 5, lanZ, hangingLantern);
        BlockPos lanternPos = new BlockPos(lanX, groundY + 5, lanZ);
        level.scheduleTick(lanternPos, hangingLantern.getBlock(), 20);

        // 4. Orthogonal Spruce Fence + Top-Supported Tough Fiber Rope guy-line
        int guyX = cx + guyDir.getStepX();
        int guyZ = cz + guyDir.getStepZ();
        if (Biome23FeatureHelper.canWrite(level, centerChunk, guyX, groundY + 6, guyZ)) {
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, guyX, groundY + 6, guyZ, spruceFence);
            for (int ry = groundY + 5; ry >= groundY + 2; ry--) {
                cursor.set(guyX, ry, guyZ);
                if (!level.getBlockState(cursor).isAir() && !level.getBlockState(cursor).is(Blocks.SNOW)) {
                    break;
                }
                Biome23FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, guyX, ry, guyZ, rope);
            }
        }

        // 5. Roadside Tuff stepping stones & Boreal Heather / Soot-Veil Blight-Cap tufts
        for (int step = -1; step <= 1; step++) {
            int sx = cx + armDir.getStepX() * 2 + guyDir.getStepX() * step;
            int sz = cz + armDir.getStepZ() * 2 + guyDir.getStepZ() * step;
            int sy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, groundY, sz, 2, 2);
            if (sy != Integer.MIN_VALUE) {
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sy, sz,
                        (step == 0) ? mossyCobble : tuff);
            }
        }

        for (int i = 0; i < 3; i++) {
            int fx = cx + random.nextInt(7) - 3;
            int fz = cz + random.nextInt(7) - 3;
            int fy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY + 1, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome23FeatureHelper.tryPlaceHeathFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? heather : sootCap);
            }
        }

        return true;
    }
}
