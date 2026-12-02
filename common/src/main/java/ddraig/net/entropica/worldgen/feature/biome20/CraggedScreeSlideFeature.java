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
 * Biome #20 Feature #1 (Official {@code 3.20} Spec): {@code 45-Degree Cragged Scree Gravel Slide}.
 *
 * <p>Generates a cascading diagonal talus slide ({@code 12-18} blocks long) of {@code Coarse Gravel},
 * {@code Gravel}, {@code Quartz Rubble}, {@code Coarse Dirt}, and live step-collapsible
 * {@code entropica:loose_scree_slab}s spilling down existing mountain-base slopes.</p>
 */
public class CraggedScreeSlideFeature extends Feature<NoneFeatureConfiguration> {

    public CraggedScreeSlideFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 5, 6);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        // Find steepest downhill direction across 5-block probe
        Direction downhill = null;
        int bestDrop = 1;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int upY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                    cx - dir.getStepX() * 5, centerY, cz - dir.getStepZ() * 5, 8, 8);
            int downY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                    cx + dir.getStepX() * 5, centerY, cz + dir.getStepZ() * 5, 8, 8);
            if (upY != Integer.MIN_VALUE && downY != Integer.MIN_VALUE && (upY - downY) >= bestDrop) {
                bestDrop = upY - downY;
                downhill = dir;
            }
        }
        if (downhill == null) {
            return false;
        }

        int dxStep = downhill.getStepX();
        int dzStep = downhill.getStepZ();
        int lxStep = -dzStep;
        int lzStep = dxStep;

        int halfLen = 6 + random.nextInt(3); // 13..17 blocks total length
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState quartzRubble = Biome20FeatureHelper.quartzRubble();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState looseScreeSlab = Biome20FeatureHelper.looseScreeSlab(SlabType.BOTTOM);

        int placedCount = 0;
        for (int s = -halfLen; s <= halfLen; s++) {
            double progress = (s + halfLen) / (double) (2 * halfLen);
            // Fan widens smoothly from narrow couloir throat (width 2) to piedmont apron (width 4)
            double halfWidth = 1.6D + 2.4D * progress;
            int wBound = (int) Math.ceil(halfWidth);

            for (int w = -wBound; w <= wBound; w++) {
                if (Math.abs(w) > halfWidth) {
                    continue;
                }
                int wx = cx + s * dxStep + w * lxStep;
                int wz = cz + s * dzStep + w * lzStep;
                int gy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY - (s / 2), wz, 8, 8);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                int stripe = Math.floorMod(w * 2 + (s / 3), 6);
                BlockState surface;
                if (s <= -halfLen + 1 && Math.abs(w) <= 1) {
                    surface = andesite;
                } else if (stripe == 0) {
                    surface = quartzRubble;
                } else if (stripe <= 2) {
                    surface = coarseGravel;
                } else if (stripe <= 4) {
                    surface = gravel;
                } else {
                    surface = coarseDirt;
                }

                Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy, wz, surface);
                if (gy - 1 > level.getMinY() + 2) {
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy - 1, wz, coarseGravel);
                }

                // Place live step-collapsible Loose Scree Slabs across the slide!
                if (s > -halfLen + 1 && (((s + w) & 1) == 0 || random.nextFloat() < 0.35F)) {
                    cursor.set(wx, gy + 1, wz);
                    if (Biome20FeatureHelper.canWrite(level, centerChunk, wx, gy + 1, wz)
                            && level.getBlockState(cursor).isAir()) {
                        Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy + 1, wz, looseScreeSlab);
                    }
                }
                placedCount++;
            }
        }

        return placedCount > 8;
    }
}
