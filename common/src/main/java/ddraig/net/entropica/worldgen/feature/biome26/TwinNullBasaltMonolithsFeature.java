package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 7: {@code void_cracked_alpine_twin_null_monoliths}
 * Twin towering {@code basalt_column} + {@code aegis_plated_stone} needles flanking an exposed
 * {@code void_crystal_block} & {@code fissured_void_rock} resonance rift.
 */
public class TwinNullBasaltMonolithsFeature extends Feature<NoneFeatureConfiguration> {

    public TwinNullBasaltMonolithsFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 56 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        Direction axisDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int nx1 = cx - axisDir.getStepX() * 2;
        int nz1 = cz - axisDir.getStepZ() * 2;
        int nx2 = cx + axisDir.getStepX() * 2;
        int nz2 = cz + axisDir.getStepZ() * 2;

        int gyCenter = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 5);
        int gy1 = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, nx1, rawOrigin.getY(), nz1, 3, 5);
        int gy2 = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, nx2, rawOrigin.getY(), nz2, 3, 5);
        if (gyCenter == Integer.MIN_VALUE || gy1 == Integer.MIN_VALUE || gy2 == Integer.MIN_VALUE) {
            return false;
        }
        if (Math.abs(gy1 - gy2) > 4 || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, gyCenter, cz, 8)) {
            return false;
        }

        BlockState basaltY = Biome26FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState aegis = Biome26FeatureHelper.aegisPlatedStone();
        BlockState crystalBlock = Biome26FeatureHelper.voidCrystalBlock();
        BlockState fissured = Biome26FeatureHelper.fissuredVoidRock();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();

        // Central Void Crystal Block & Fissured Void Rock seam between the twin needles
        for (int s = -1; s <= 1; s++) {
            int sx = cx + axisDir.getStepX() * s;
            int sz = cz + axisDir.getStepZ() * s;
            Biome26FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, sx, gyCenter, sz, cobbledDeep,
                    s == 0 ? crystalBlock : fissured, 4);
        }
        Biome26FeatureHelper.tryPlaceCrystalCluster(level, centerChunk, cursor, cx, gyCenter + 1, cz, Direction.UP, false);

        // Erect the two flanking Basalt & Aegis needles (8..12 blocks tall)
        int h1 = 8 + random.nextInt(5);
        int h2 = 7 + random.nextInt(5);
        buildNeedle(level, centerChunk, cursor, nx1, gy1, nz1, h1, axisDir, basaltY, aegis, cobbledDeep);
        buildNeedle(level, centerChunk, cursor, nx2, gy2, nz2, h2, axisDir.getOpposite(), basaltY, aegis, cobbledDeep);

        return true;
    }

    private static void buildNeedle(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int nx,
            int gy,
            int nz,
            int height,
            Direction inwardDir,
            BlockState basaltY,
            BlockState aegis,
            BlockState cobbledDeep
    ) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (d == inwardDir) {
                continue;
            }
            int bx = nx + d.getStepX();
            int bz = nz + d.getStepZ();
            int bGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 2, 3);
            if (bGy != Integer.MIN_VALUE) {
                Biome26FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, bx, bGy, bz, cobbledDeep, aegis, 4);
                Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, bGy + 1, bz, aegis);
                if (d == inwardDir.getOpposite()) {
                    Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, bGy + 2, bz, basaltY);
                }
            }
        }

        Biome26FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, nx, gy, nz, cobbledDeep, aegis, 5);
        for (int dy = 1; dy <= height; dy++) {
            BlockState seg = (dy == 1 || dy == height - 1) ? aegis : basaltY;
            Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, gy + dy, nz, seg);
        }
        Biome26FeatureHelper.tryPlaceCrystalCluster(
                level, centerChunk, cursor,
                nx + inwardDir.getStepX(), gy + height / 2, nz + inwardDir.getStepZ(),
                inwardDir, false);
    }
}
