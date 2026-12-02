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
 * Biome #25 Feature 5: {@code frost_tomb_barrow_sunken_ice_crypt_pit}
 * Collapsed permafrost sinkhole exposing {@code Blue Ice}, {@code Packed Ice}, {@code Necrotic Soil},
 * rough {@code Cobbled Deepslate} rims, {@code Rime-Cap Mushrooms}, and {@code Crypt-Grave Roots}.
 */
public class CollapsedPermafrostPitFeature extends Feature<NoneFeatureConfiguration> {

    public CollapsedPermafrostPitFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 2, 3);
        if (gy == Integer.MIN_VALUE || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState necroticSoil = Biome25FeatureHelper.necroticSoil();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 3.2D) {
                    continue;
                }
                if (dist <= 1.8D) {
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy, cz + dz, air);
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy - 1, cz + dz, air);
                    BlockState floor = (dx == 0 && dz == 0) ? blueIce : (random.nextBoolean() ? packedIce : necroticSoil);
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy - 2, cz + dz, floor);
                    if (floor == necroticSoil && random.nextBoolean()) {
                        Biome25FeatureHelper.tryPlaceBarrowFlora(
                                level, centerChunk, cursor, cx + dx, gy - 1, cz + dz, Biome25FeatureHelper.rimeCapMushroom());
                    }
                } else {
                    Biome25FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, cx + dx, gy, cz + dz, cobbledDeep,
                            random.nextBoolean() ? packedIce : cobbledDeep, 3);
                }
            }
        }
        return true;
    }
}
