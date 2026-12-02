package ddraig.net.entropica.worldgen.feature.biome25;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
 * Biome #25 Feature 8: {@code frost_tomb_barrow_frozen_crypt_tarn}
 * Shallow ice-rimmed forest tarn ({@code Water} &amp; {@code Packed Ice} / {@code Ice} shelf
 * bordered by {@code Coarse Gravel}, {@code Cobbled Deepslate}, and {@code Podzol}).
 */
public class FrozenPermafrostTarnFeature extends Feature<NoneFeatureConfiguration> {

    public FrozenPermafrostTarnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 62 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 2, 3);
        if (centerGy == Integer.MIN_VALUE
                || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, centerGy, cz, 10)) {
            return false;
        }

        int rad = 3;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (Math.hypot(dx, dz) <= rad + 0.3D) {
                    int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, centerGy, cz + dz, 1, 1);
                    if (gy != centerGy) {
                        return false;
                    }
                }
            }
        }

        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState ice = Blocks.ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState coarseGravel = Biome25FeatureHelper.coarseGravel();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();

        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > rad + 0.3D) {
                    continue;
                }
                if (dist <= 1.9D) {
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, centerGy + 1, cz + dz, Blocks.AIR.defaultBlockState());
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, centerGy, cz + dz,
                            (dist >= 1.2D || random.nextFloat() < 0.45F) ? ice : water);
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, centerGy - 1, cz + dz,
                            (dx == 0 && dz == 0) ? packedIce : coarseGravel);
                } else {
                    BlockState rim = (random.nextFloat() < 0.40F) ? packedIce : ((random.nextBoolean()) ? coarseGravel : cobbledDeep);
                    Biome25FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, cx + dx, centerGy, cz + dz, cobbledDeep, rim, 3);
                }
            }
        }
        return true;
    }
}
