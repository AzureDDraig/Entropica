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
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #22 Feature 12: {@code vaporous_alpine_flora_mosaic}
 * Lush geothermal meadow mosaic of {@code Alpine Mist-Bell}, {@code Mist-Veil Fern},
 * {@code Vapor-Weaver Lichen}, {@code Auroral Buttercup}, {@code Moss Carpet}, and {@code Short Grass}.
 */
public class AlpineVaporFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public AlpineVaporFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 66 || rawOrigin.getY() >= level.getMaxY() - 6) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 4);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        BlockState buttercup = Biome22FeatureHelper.auroralButtercup();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState sinter = Biome22FeatureHelper.geyserSinter();

        // Subtle warm Geyser Sinter micro-patch in 35% of meadow clusters
        if (random.nextFloat() < 0.35F
                && !Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, centerY, cz, 5)) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > 1 && random.nextBoolean()) {
                        continue;
                    }
                    int gy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, centerY, cz + dz, 2, 2);
                    if (gy != Integer.MIN_VALUE) {
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy, cz + dz, sinter);
                    }
                }
            }
        }

        int placed = 0;
        for (int i = 0; i < 6; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            int wx = cx + dx;
            int wz = cz + dz;
            int gy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 3, 3);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            float roll = random.nextFloat();
            if (roll < 0.28F) {
                Biome22FeatureHelper.tryPlaceAlpineFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, mistBell);
                placed++;
            } else if (roll < 0.54F) {
                Biome22FeatureHelper.tryPlaceAlpineFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, fern);
                placed++;
            } else if (roll < 0.70F) {
                Biome22FeatureHelper.tryClingVaporLichen(level, centerChunk, cursor, wx, gy + 1, wz, Direction.DOWN);
                placed++;
            } else if (roll < 0.80F) {
                Biome22FeatureHelper.tryPlaceAlpineFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, buttercup);
                placed++;
            } else if (roll < 0.92F) {
                Biome22FeatureHelper.tryPlaceAlpineFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, shortGrass);
                placed++;
            } else {
                Biome22FeatureHelper.tryPlaceAlpineFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, mossCarpet);
                placed++;
            }
        }

        return placed > 0;
    }
}
