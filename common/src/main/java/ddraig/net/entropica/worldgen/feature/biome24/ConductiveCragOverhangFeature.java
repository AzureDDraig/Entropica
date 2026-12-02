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
 * Biome #24 Feature 10: {@code lightning_peak_overhang_crag_ledge}
 * Dry wind-carved {@code Andesite}, {@code Stone}, and {@code Aegis-Plated Stone} crag overhang
 * with hanging {@code Aegis Quartz Clusters} underneath.
 */
public class ConductiveCragOverhangFeature extends Feature<NoneFeatureConfiguration> {

    public ConductiveCragOverhangFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 70 || rawOrigin.getY() >= level.getMaxY() - 10) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 4);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        Direction jutDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction crossDir = jutDir.getClockWise();

        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState aegisStone = Biome24FeatureHelper.aegisPlatedStone();
        BlockState rawCopper = Blocks.RAW_COPPER_BLOCK.defaultBlockState();

        // Anchored rear buttress
        for (int w = -1; w <= 1; w++) {
            int bx = cx + crossDir.getStepX() * w;
            int bz = cz + crossDir.getStepZ() * w;
            Biome24FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, bx, gy, bz, stone, andesite, 5);
            for (int dy = 0; dy <= 3; dy++) {
                BlockState seg = (dy == 3 && w == 0) ? rawCopper : (dy >= 2 ? aegisStone : andesite);
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, gy + dy, bz, seg);
            }
        }

        // Cantilevered crag brow jutting 2 blocks forward
        for (int step = 1; step <= 2; step++) {
            int browY = gy + 2 + (step == 2 ? 1 : 0);
            for (int w = -1; w <= 1; w++) {
                if (step == 2 && Math.abs(w) == 1 && random.nextBoolean()) {
                    continue;
                }
                int ox = cx + jutDir.getStepX() * step + crossDir.getStepX() * w;
                int oz = cz + jutDir.getStepZ() * step + crossDir.getStepZ() * w;
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, ox, browY, oz,
                        (step == 2) ? aegisStone : andesite);
                if (w == 0 && step == 1) {
                    Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, ox, browY - 1, oz,
                            Biome24FeatureHelper.aegisQuartzCluster(Direction.DOWN));
                }
            }
        }
        return true;
    }
}
