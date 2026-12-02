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
 * Biome #24 Feature 11: {@code lightning_peak_waymarker_rod_cairn}
 * Natural {@code Tuff} and {@code Cobblestone} mountain trail cairn (zero bricks!)
 * topped with a {@code Spruce Fence} arm, a {@code Lightning Rod}, and a hanging
 * {@code Aegis Scree Lantern} creating a 16-block grounded Faraday safe zone.
 */
public class FaradayWaymarkerCairnFeature extends Feature<NoneFeatureConfiguration> {

    public FaradayWaymarkerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 66 || rawOrigin.getY() >= level.getMaxY() - 10) {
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
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, gy, cz, 10)) {
            return false;
        }

        Direction armDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int ax = cx + armDir.getStepX();
        int az = cz + armDir.getStepZ();
        if (!Biome24FeatureHelper.canWrite(level, centerChunk, ax, gy + 3, az)) {
            return false;
        }
        cursor.set(ax, gy + 2, az);
        if (!Biome24FeatureHelper.isAirOrReplaceablePeakCover(level.getBlockState(cursor))) {
            return false;
        }

        BlockState cobblestone = Blocks.COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState cobbleWall = Biome24FeatureHelper.cobblestoneWall();
        BlockState spruceFence = Biome24FeatureHelper.spruceFence();

        Biome24FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, cx, gy, cz, cobblestone, tuff, 4);
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy, cz, tuff);
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 1, cz, cobblestone);
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 2, cz, cobbleWall);
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 3, cz, spruceFence);
        Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, cx, gy + 4, cz,
                Biome24FeatureHelper.lightningRod(Direction.UP));

        // Outward Spruce Fence arm & hanging Aegis Scree Lantern
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, ax, gy + 3, az, spruceFence);
        Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, ax, gy + 2, az,
                Biome24FeatureHelper.aegisScreeLantern(true));
        return true;
    }
}
