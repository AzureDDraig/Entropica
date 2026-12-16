package ddraig.net.entropica.worldgen.feature.biome44;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #44 Feature #5: Overgrown Bluff Outcrop ({@code storm_swept_plains_bluff_outcrop}).
 * Raises a low wind-scoured {@link Blocks#ANDESITE} and {@code overgrown_stone} prairie
 * bluff tor (3-5 blocks wide, 2-4 blocks high) anchored solidly into surrounding terrain.
 */
public class StormPlainsOvergrownBluffOutcropFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsOvergrownBluffOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        int widthX = 3 + random.nextInt(3); // 3..5 blocks wide
        int widthZ = 3 + random.nextInt(3); // 3..5 blocks wide
        int peakH = 2 + random.nextInt(3);  // 2..4 blocks high
        int minDx = -(widthX / 2);
        int maxDx = minDx + widthX - 1;
        int minDz = -(widthZ / 2);
        int maxDz = minDz + widthZ - 1;

        for (int dx = minDx; dx <= maxDx; dx++) {
            for (int dz = minDz; dz <= maxDz; dz++) {
                int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    return false;
                }
            }
        }

        Direction windward = random.nextBoolean() ? Direction.WEST : Direction.NORTH;
        int windStepX = windward.getStepX();
        int windStepZ = windward.getStepZ();

        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState overgrown = Biome44FeatureHelper.overgrownStone();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();

        double halfX = Math.max(1.25D, widthX * 0.54D);
        double halfZ = Math.max(1.25D, widthZ * 0.54D);
        int placedColumns = 0;

        for (int dx = minDx; dx <= maxDx; dx++) {
            for (int dz = minDz; dz <= maxDz; dz++) {
                double shiftX = dx - windStepX * 0.25D;
                double shiftZ = dz - windStepZ * 0.25D;
                double norm = (shiftX * shiftX) / (halfX * halfX) + (shiftZ * shiftZ) / (halfZ * halfZ);
                if (norm > 1.08D) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                int colH;
                if (norm <= 0.30D) {
                    colH = peakH;
                } else if (norm <= 0.68D) {
                    colH = Math.max(1, peakH - 1);
                } else {
                    colH = 1;
                }

                boolean windScouredFace = (dx * windStepX + dz * windStepZ) > 0;
                Biome44FeatureHelper.fillFoundationDown(
                        level, center, cursor, wx, gy, wz, andesite, windScouredFace ? andesite : coarseDirt, 3);

                for (int dy = 1; dy <= colH; dy++) {
                    BlockState blockState;
                    if (dy == colH) {
                        // Exposed top block gets moss-draped overgrown_stone on sheltered side, bare scoured andesite on windward brow
                        blockState = (windScouredFace && colH < peakH && random.nextInt(3) != 0) ? andesite : overgrown;
                    } else if (dy == 1 && !windScouredFace && random.nextInt(4) == 0) {
                        blockState = mossyCobble;
                    } else {
                        blockState = andesite;
                    }
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, gy + dy, wz, blockState);
                }
                placedColumns++;
            }
        }

        return placedColumns > 0;
    }
}
