package ddraig.net.entropica.worldgen.feature.biome24;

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
 * Biome #24 Feature 5: {@code lightning_peak_twin_arc_needles}
 * Paired narrow {@code Stone}, {@code Basalt Column}, and {@code Block of Raw Copper}
 * crag needles capped with {@code Lightning Rods}, with fused {@code Fulgurite Block} ground between them.
 */
public class TwinStaticArcNeedlesFeature extends Feature<NoneFeatureConfiguration> {

    public TwinStaticArcNeedlesFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int n1x = cx - dir.getStepX() * 2;
        int n1z = cz - dir.getStepZ() * 2;
        int n2x = cx + dir.getStepX() * 2;
        int n2z = cz + dir.getStepZ() * 2;

        int gy1 = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, n1x, rawOrigin.getY(), n1z, 3, 4);
        int gy2 = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, n2x, rawOrigin.getY(), n2z, 3, 4);
        if (gy1 == Integer.MIN_VALUE || gy2 == Integer.MIN_VALUE || Math.abs(gy1 - gy2) > 3) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, gy1, cz, 8)) {
            return false;
        }

        buildNeedle(level, centerChunk, cursor, n1x, gy1, n1z, 5 + random.nextInt(3), random);
        buildNeedle(level, centerChunk, cursor, n2x, gy2, n2z, 4 + random.nextInt(4), random);

        // Vitrified Fulgurite seam connecting the two needles on the ground
        BlockState fulgurite = Biome24FeatureHelper.fulguriteBlock();
        for (int s = -1; s <= 1; s++) {
            int sx = cx + dir.getStepX() * s;
            int sz = cz + dir.getStepZ() * s;
            int sgy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, (gy1 + gy2) / 2, sz, 2, 2);
            if (sgy != Integer.MIN_VALUE) {
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sgy, sz, fulgurite);
            }
        }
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
            RandomSource random
    ) {
        BlockState basaltY = Biome24FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState aegisStone = Biome24FeatureHelper.aegisPlatedStone();
        BlockState rawCopper = Blocks.RAW_COPPER_BLOCK.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();

        Biome24FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, nx, gy, nz, stone, aegisStone, 4);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                int bx = nx + side.getStepX();
                int bz = nz + side.getStepZ();
                Biome24FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, bx, gy, bz, stone, aegisStone, 3);
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, gy + 1, bz, aegisStone);
            }
        }
        for (int dy = 0; dy <= height; dy++) {
            BlockState seg = (dy == height) ? rawCopper : (dy % 2 == 0 ? basaltY : aegisStone);
            Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, gy + dy, nz, seg);
        }
        Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, nx, gy + height + 1, nz,
                Biome24FeatureHelper.lightningRod(Direction.UP));
    }
}
