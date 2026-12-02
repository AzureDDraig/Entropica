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
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #23 Feature 1: {@code boreal_heath_hollow_spruce_stumps}
 * Grounded hollow ring of weathered {@code Spruce Log} and {@code Stripped Spruce Log} stumps
 * buttressed by gnarled {@code Spruce Wood} roots, filled with damp {@code Rotten Peat}, and
 * colonized by glowing {@code Blight Fungal Shelf Caps} and {@code Soot-Veil Blight-Caps}.
 */
public class TwistedHollowSpruceStumpFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] RING_OFFSETS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},           {1, 0},
            {-1, 1},  {0, 1},  {1, 1}
    };

    public TwistedHollowSpruceStumpFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 10) {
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
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, groundY, cz, 8)) {
            return false;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, groundY, cz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 2) {
                    return false;
                }
            }
        }

        BlockState spruceLogY = Biome23FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState strippedLogY = Biome23FeatureHelper.strippedSpruceLog(Direction.Axis.Y);
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState necroticSoil = Biome23FeatureHelper.necroticSoil();
        BlockState barrowMossCarpet = Biome23FeatureHelper.barrowMossCarpet();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState root = Biome23FeatureHelper.spruceWood(Direction.Axis.Y);
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Hollow central humus bowl
        Biome23FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, groundY, cz, rottenPeat, necroticSoil, 5);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY, cz, rottenPeat);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 1, cz, air);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 2, cz, air);
        Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, cx, groundY + 1, cz, sootCap);

        // 2. Jagged hollow 3x3 Spruce stump wall (with 1 low breach so the hollow interior is visible)
        int breachIdx = random.nextInt(RING_OFFSETS.length);
        for (int i = 0; i < RING_OFFSETS.length; i++) {
            int rx = cx + RING_OFFSETS[i][0];
            int rz = cz + RING_OFFSETS[i][1];
            Biome23FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, groundY, rz, rottenPeat, necroticSoil, 5);
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, groundY, rz,
                    (i % 2 == 0) ? rottenPeat : necroticSoil);

            int height = (i == breachIdx) ? 1 : (2 + random.nextInt(3));
            for (int dy = 1; dy <= height; dy++) {
                BlockState logState = (dy == height && random.nextBoolean()) ? strippedLogY : spruceLogY;
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, groundY + dy, rz, logState);
            }
            if (height >= 2 && random.nextInt(3) == 0) {
                Biome23FeatureHelper.tryPlaceHeathFlora(
                        level, centerChunk, cursor, rx, groundY + height + 1, rz, barrowMossCarpet);
            }
        }

        // 3. Grounded Spruce Wood root flares & outward Blight Fungal Shelf Caps
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int logX = cx + dir.getStepX();
            int logZ = cz + dir.getStepZ();
            int rootX = cx + dir.getStepX() * 2;
            int rootZ = cz + dir.getStepZ() * 2;
            int rootGy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, rootX, groundY, rootZ, 2, 3);
            if (rootGy != Integer.MIN_VALUE && Math.abs(rootGy - groundY) <= 2) {
                if (random.nextFloat() < 0.75F) {
                    Biome23FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, rootX, rootGy, rootZ, rottenPeat, necroticSoil, 4);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rootX, rootGy + 1, rootZ, root);
                }
            }
            int shelfY = groundY + 1 + random.nextInt(2);
            if (random.nextFloat() < 0.65F) {
                Biome23FeatureHelper.tryAttachBlightShelf(level, centerChunk, cursor, logX, shelfY, logZ, dir);
            }
        }

        // 4. Perimeter Boreal Heather & Soot-Veil Blight-Cap tufts
        for (int i = 0; i < 4; i++) {
            int fx = cx + random.nextInt(7) - 3;
            int fz = cz + random.nextInt(7) - 3;
            if (Math.abs(fx - cx) <= 1 && Math.abs(fz - cz) <= 1) {
                continue;
            }
            int fy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome23FeatureHelper.tryPlaceHeathFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? heather : sootCap);
            }
        }

        return true;
    }
}
