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
 * Biome #24 Feature 9: {@code lightning_peak_stunted_fulgurite_snag}
 * Wind-twisted standing {@code Fulgurite Pine} snag with sparse persistent
 * {@code Fulgurite Pine Leaves} clinging to a dry {@code Tuff} and {@code Coarse Dirt} crag
 * (zero snow or ice).
 */
public class StuntedFulguritePineSnagFeature extends Feature<NoneFeatureConfiguration> {

    public StuntedFulguritePineSnagFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 64 || rawOrigin.getY() >= level.getMaxY() - 12) {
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

        BlockState logY = Biome24FeatureHelper.fulguritePineLog(Direction.Axis.Y);
        BlockState leaves = Biome24FeatureHelper.fulguritePineLeaves();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();

        Biome24FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, cx, gy, cz, tuff, coarseDirt, 4);
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy, cz, coarseDirt);

        int height = 4 + random.nextInt(3); // 4..6
        Direction windDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int tx = cx;
        int tz = cz;

        for (int dy = 1; dy <= height; dy++) {
            if (dy == height - 1) {
                tx += windDir.getStepX();
                tz += windDir.getStepZ();
            }
            Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx, gy + dy, tz, logY);
            if (dy == 2 && random.nextBoolean()) {
                Biome24FeatureHelper.tryAttachStaticShelf(level, centerChunk, cursor, tx, gy + dy, tz, windDir.getClockWise());
            }
        }

        // Sparse wind-sheared Fulgurite Pine needle tufts
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (side == windDir.getOpposite() && random.nextBoolean()) {
                continue;
            }
            int lx = tx + side.getStepX();
            int lz = tz + side.getStepZ();
            int ly = gy + height - 1;
            if (Biome24FeatureHelper.canWrite(level, centerChunk, lx, ly, lz)) {
                cursor.set(lx, ly, lz);
                if (Biome24FeatureHelper.isAirOrReplaceablePeakCover(level.getBlockState(cursor))) {
                    Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, lx, ly, lz, leaves);
                }
            }
        }
        Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, tx, gy + height + 1, tz, leaves);
        return true;
    }
}
