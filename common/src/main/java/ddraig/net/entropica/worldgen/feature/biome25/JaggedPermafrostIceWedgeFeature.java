package ddraig.net.entropica.worldgen.feature.biome25;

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
 * Biome #25 Feature 9: {@code frost_tomb_barrow_permafrost_ice_wedge}
 * Jagged frost-heave wedge of {@code Packed Ice} &amp; {@code Blue Ice} erupting out of
 * {@code Cobbled Deepslate} and {@code Necrotic Soil}.
 */
public class JaggedPermafrostIceWedgeFeature extends Feature<NoneFeatureConfiguration> {

    public JaggedPermafrostIceWedgeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 10) {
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

        Direction tilt = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Biome25FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, cx + dx, gy, cz + dz, cobbledDeep,
                        (dx == 0 && dz == 0) ? blueIce : cobbledDeep, 3);
            }
        }

        int h = 4 + random.nextInt(3); // 4..6 tall
        for (int dy = 1; dy <= h; dy++) {
            int ox = (dy >= 3) ? tilt.getStepX() : 0;
            int oz = (dy >= 3) ? tilt.getStepZ() : 0;
            BlockState core = (dy <= 2 || dy == h) ? blueIce : packedIce;
            Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + ox, gy + dy, cz + oz, core);
            if (dy <= h - 2) {
                Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor,
                        cx + ox - tilt.getStepX(), gy + dy, cz + oz - tilt.getStepZ(), packedIce);
            }
        }
        return true;
    }
}
