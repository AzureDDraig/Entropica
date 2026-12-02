package ddraig.net.entropica.worldgen.feature.biome24;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
 * Biome #24 Feature 7: {@code lightning_peak_scree_quartz_talus}
 * Dry wind-scoured mountain talus apron of {@code Loose Scree Slab}, {@code Quartz Rubble},
 * {@code Coarse Gravel}, and {@code Andesite} (zero snow or ice).
 */
public class DryScreeQuartzTalusFeature extends Feature<NoneFeatureConfiguration> {

    public DryScreeQuartzTalusFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 64 || rawOrigin.getY() >= level.getMaxY() - 6) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, centerGy, cz, 7)) {
            return false;
        }

        BlockState quartzRubble = Biome24FeatureHelper.quartzRubble();
        BlockState coarseGravel = Biome24FeatureHelper.coarseGravel();
        BlockState screeSlab = Biome24FeatureHelper.looseScreeSlab(SlabType.BOTTOM);
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();

        int placed = 0;
        int radius = 2 + random.nextInt(2);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > radius + 0.45D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, x, centerGy, z, 3, 3);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }
                BlockState ground = (dist <= 1.2D) ? quartzRubble : (random.nextBoolean() ? coarseGravel : andesite);
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, gy, z, ground);
                if (random.nextFloat() < 0.55F) {
                    Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, x, gy + 1, z, screeSlab);
                }
                placed++;
            }
        }
        return placed >= 5;
    }
}
