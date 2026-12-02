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
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #24 Feature 2: {@code lightning_peak_fulgurite_strike_crater}
 * Dry lightning-blast impact bowl floored with glowing {@code Fulgurite Block},
 * {@code Quartz Rubble}, and {@code Coarse Gravel}, rimmed with {@code Tuff} and {@code Andesite}
 * (strictly ZERO ice or snow).
 */
public class VitrifiedFulguriteCraterFeature extends Feature<NoneFeatureConfiguration> {

    public VitrifiedFulguriteCraterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 64 || rawOrigin.getY() >= level.getMaxY() - 8) {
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
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, centerGy, cz, 9)) {
            return false;
        }

        int radius = 2 + random.nextInt(2); // 2..3 -> 5..7 diameter
        for (int dx = -radius; dx <= radius; dx += radius) {
            for (int dz = -radius; dz <= radius; dz += radius) {
                int edgeGy = Biome24FeatureHelper.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, centerGy, cz + dz, 3, 3);
                if (edgeGy == Integer.MIN_VALUE || Math.abs(edgeGy - centerGy) > 2) {
                    return false;
                }
            }
        }

        BlockState fulgurite = Biome24FeatureHelper.fulguriteBlock();
        BlockState quartzRubble = Biome24FeatureHelper.quartzRubble();
        BlockState coarseGravel = Biome24FeatureHelper.coarseGravel();
        BlockState screeBottom = Biome24FeatureHelper.looseScreeSlab(SlabType.BOTTOM);
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -radius - 1; dx <= radius + 1; dx++) {
            for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > radius + 1.15D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                Biome24FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, centerGy - 1, z, tuff, andesite, 5);

                if (dist <= radius - 0.65D) {
                    // Vitrified crater bowl floor
                    BlockState floor = (dist <= 1.25D || random.nextFloat() < 0.55F)
                            ? fulgurite
                            : (random.nextBoolean() ? quartzRubble : coarseGravel);
                    Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, centerGy - 1, z, floor);
                    Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, centerGy, z, air);
                    Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, centerGy + 1, z, air);
                } else {
                    // Scorched rocky crater rim
                    BlockState rim = (random.nextFloat() < 0.35F) ? fulgurite : (random.nextBoolean() ? tuff : andesite);
                    Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, centerGy, z, rim);
                    if (random.nextFloat() < 0.45F) {
                        Biome24FeatureHelper.safeSetNoShapeUpdate(
                                level, centerChunk, cursor, x, centerGy + 1, z, screeBottom);
                    }
                }
            }
        }

        // Central fused fulgurite spike
        Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, centerGy, cz, fulgurite);
        if (random.nextBoolean()) {
            Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, cx, centerGy + 1, cz,
                    Biome24FeatureHelper.aegisQuartzCluster(Direction.UP));
        }
        return true;
    }
}
