package ddraig.net.entropica.worldgen.feature.biome22;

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
 * Biome #22 Feature 11: {@code vaporous_alpine_trail_lantern_post}
 * Natural {@code Basalt Column}, {@code Tuff}, {@code Tuff Wall}, and {@code Silver Pine}
 * mountaineer trail post suspending an {@code Alpine Vapor Lantern} and {@code Tough Fiber Rope}
 * guy-line beside {@code Geyser Sinter} stepping stones.
 */
public class VaporLanternTrailPostFeature extends Feature<NoneFeatureConfiguration> {

    public VaporLanternTrailPostFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 14) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, groundY, cz, 10)) {
            return false;
        }

        Direction armDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction guyDir = armDir.getClockWise();

        // Check vertical clearance for the 8-block post & lantern arm
        for (int dy = 1; dy <= 8; dy++) {
            if (!Biome22FeatureHelper.canWrite(level, centerChunk, cx, groundY + dy, cz)) {
                return false;
            }
            cursor.set(cx, groundY + dy, cz);
            if (!Biome22FeatureHelper.isAirOrReplaceableAlpineCover(level.getBlockState(cursor))) {
                return false;
            }
        }
        int lanX = cx + armDir.getStepX() * 2;
        int lanZ = cz + armDir.getStepZ() * 2;
        if (!Biome22FeatureHelper.canWrite(level, centerChunk, lanX, groundY + 7, lanZ)) {
            return false;
        }
        cursor.set(lanX, groundY + 6, lanZ);
        if (!Biome22FeatureHelper.isAirOrReplaceableAlpineCover(level.getBlockState(cursor))) {
            return false;
        }

        BlockState basaltCol = Biome22FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState tuffWall = Biome22FeatureHelper.tuffWall();
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState logY = Biome22FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState slabBottom = Biome22FeatureHelper.silverPineSlab(SlabType.BOTTOM);
        BlockState fence = Biome22FeatureHelper.silverPineFence();
        BlockState hangingLantern = Biome22FeatureHelper.alpineVaporLantern(true);
        BlockState rope = Biome22FeatureHelper.toughFiberRope();
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();

        // 1. Natural Basalt Column & Tuff cairn base
        Biome22FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, groundY, cz, basaltCol, tuff, 6);
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 1, cz, basaltCol);
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 2, cz, basaltCol);
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 3, cz, tuffWall);

        for (Direction card : Direction.Plane.HORIZONTAL) {
            int bx = cx + card.getStepX();
            int bz = cz + card.getStepZ();
            int by = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, groundY, bz, 2, 2);
            if (by != Integer.MIN_VALUE && Math.abs(by - groundY) <= 1) {
                Biome22FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, by, bz, tuff, basaltCol, 5);
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, groundY + 1, bz, tuff);
            }
        }

        // 2. Silver Pine timber mast & cap (dy = 4..8)
        for (int dy = 4; dy <= 7; dy++) {
            Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + dy, cz, logY);
        }
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 8, cz, slabBottom);

        // 3. Cantilevered Silver Pine Fence arm + Hanging Alpine Vapor Lantern
        Biome22FeatureHelper.safeSetBlock(
                level, centerChunk, cursor, cx + armDir.getStepX(), groundY + 7, cz + armDir.getStepZ(), fence);
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, lanX, groundY + 7, lanZ, fence);
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, lanX, groundY + 6, lanZ, hangingLantern);
        BlockPos lanternPos = new BlockPos(lanX, groundY + 6, lanZ);
        level.scheduleTick(lanternPos, hangingLantern.getBlock(), 20);

        // 4. Orthogonal Silver Pine Fence + Top-Supported Tough Fiber Rope guy-line
        int guyX = cx + guyDir.getStepX();
        int guyZ = cz + guyDir.getStepZ();
        if (Biome22FeatureHelper.canWrite(level, centerChunk, guyX, groundY + 7, guyZ)) {
            Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, guyX, groundY + 7, guyZ, fence);
            for (int ry = groundY + 6; ry >= groundY + 2; ry--) {
                cursor.set(guyX, ry, guyZ);
                if (!level.getBlockState(cursor).isAir() && !level.getBlockState(cursor).is(Blocks.SNOW)) {
                    break;
                }
                Biome22FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, guyX, ry, guyZ, rope);
            }
        }

        // 5. Natural Geyser Sinter stepping stones & roadside Mist-Bell / Fern tufts
        for (int step = -2; step <= 2; step++) {
            int sx = cx + armDir.getStepX() * 2 + guyDir.getStepX() * step;
            int sz = cz + armDir.getStepZ() * 2 + guyDir.getStepZ() * step;
            int sy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, groundY, sz, 2, 2);
            if (sy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sy, sz, sinter);
            }
        }

        for (int i = 0; i < 3; i++) {
            int fx = cx + random.nextInt(7) - 3;
            int fz = cz + random.nextInt(7) - 3;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY + 1, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? mistBell : fern);
            }
        }

        return true;
    }
}
