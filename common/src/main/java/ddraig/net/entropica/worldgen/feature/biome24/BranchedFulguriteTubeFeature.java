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
 * Biome #24 Feature 8: {@code lightning_peak_fulgurite_glass_tube}
 * Branched vitrified lightning-glass fulgurite finger ({@code 3..5} blocks tall) built from
 * glowing {@code Fulgurite Block} and {@code Quartz Rubble} (zero ice).
 */
public class BranchedFulguriteTubeFeature extends Feature<NoneFeatureConfiguration> {

    public BranchedFulguriteTubeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 66 || rawOrigin.getY() >= level.getMaxY() - 9) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        BlockState fulgurite = Biome24FeatureHelper.fulguriteBlock();
        BlockState quartzRubble = Biome24FeatureHelper.quartzRubble();
        BlockState tuff = Blocks.TUFF.defaultBlockState();

        Biome24FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, cx, gy, cz, fulgurite, tuff, 4);

        int height = 3 + random.nextInt(3); // 3..5
        Direction branchDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);

        for (int dy = 0; dy <= height; dy++) {
            Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + dy, cz, fulgurite);
        }
        // Forked fulgurite side-finger
        int forkY = gy + Math.max(2, height - 1);
        int fx = cx + branchDir.getStepX();
        int fz = cz + branchDir.getStepZ();
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, fx, forkY, fz, fulgurite);
        Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, fx, forkY + 1, fz,
                Biome24FeatureHelper.aegisQuartzCluster(Direction.UP));

        // Base vitrified gravel collar
        for (Direction side : Direction.Plane.HORIZONTAL) {
            int sx = cx + side.getStepX();
            int sz = cz + side.getStepZ();
            int sgy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, gy, sz, 2, 2);
            if (sgy != Integer.MIN_VALUE) {
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sgy, sz,
                        random.nextBoolean() ? fulgurite : quartzRubble);
            }
        }
        return true;
    }
}
