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
 * Biome #44 Feature #11: Shepherd Wind Cairn ({@code storm_swept_plains_wind_cairn}).
 * Stacks a modest pure-cube {@link Blocks#ANDESITE} and {@code overgrown_stone} prairie
 * waymarker cairn (3-4 blocks tall). Zero stairs, slabs, walls, fences, or lanterns.
 */
public class StormPlainsShepherdWindCairnFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsShepherdWindCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        int baseY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        int height = 3 + random.nextInt(2); // 3..4 blocks tall
        if (baseY == Integer.MIN_VALUE || baseY + height + 2 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 1) {
                    return false;
                }
            }
        }
        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(ox, baseY + dy, oz);
            if (!Biome44FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState overgrown = Biome44FeatureHelper.overgrownStone();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();

        // Grounded central foundation + cardinal pure-cube buttress stones
        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, ox, baseY, oz, andesite, andesite, 3);

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bx = ox + dir.getStepX();
            int bz = oz + dir.getStepZ();
            int bgy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, bx, baseY, bz, 1, 2);
            if (bgy == Integer.MIN_VALUE) {
                continue;
            }
            if (random.nextInt(4) != 0) {
                // Low pure-cube shoulder stone around base (exposed to open sky so overgrown_stone stays mossy)
                Biome44FeatureHelper.fillFoundationDown(level, center, cursor, bx, bgy, bz, andesite, andesite, 3);
                BlockState shoulderCube = random.nextBoolean() ? overgrown : andesite;
                Biome44FeatureHelper.safeSetSoft(level, center, cursor, bx, baseY + 1, bz, shoulderCube);
            } else {
                Biome44FeatureHelper.fillFoundationDown(level, center, cursor, bx, bgy, bz, andesite, coarseDirt, 2);
            }
        }

        // Stacked 3-4 block tall pure-cube Andesite & Overgrown Stone central shaft
        for (int dy = 1; dy <= height; dy++) {
            BlockState shaftBlock;
            if (dy == height) {
                shaftBlock = overgrown;
            } else if (dy == 1 && random.nextInt(3) == 0) {
                shaftBlock = mossyCobble;
            } else {
                shaftBlock = andesite;
            }
            Biome44FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + dy, oz, shaftBlock);
        }

        return true;
    }
}
