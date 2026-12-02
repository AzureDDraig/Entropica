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
 * Biome #24 Feature 1: {@code lightning_peak_copper_vein_spire}
 * Jagged dry grey {@code Stone}, {@code Andesite}, {@code Tuff}, and {@code Aegis-Plated Stone}
 * summit spire banded with natural {@code Block of Raw Copper} and {@code Copper Ore} strata
 * (strictly zero solid smelted copper blocks, zero cut copper, zero ice/snow, zero bricks).
 */
public class JaggedCopperVeinSpireFeature extends Feature<NoneFeatureConfiguration> {

    public JaggedCopperVeinSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, gy, cz, 9)) {
            return false;
        }

        int height = (gy >= 140 ? 9 : 7) + random.nextInt(5); // up to 13 blocks above Y=140

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState aegisStone = Biome24FeatureHelper.aegisPlatedStone();
        BlockState copperOre = Blocks.COPPER_ORE.defaultBlockState();
        BlockState rawCopper = Blocks.RAW_COPPER_BLOCK.defaultBlockState();

        // Two tilted geological strata band heights cutting cleanly across the stone spire
        int band1 = 2;
        int band2 = Math.max(5, height - 3);
        int tiltSignX = random.nextBoolean() ? 1 : -1;

        for (int dy = -2; dy <= height; dy++) {
            float t = Math.max(0.0F, (float) dy / (float) height);
            float radius = (1.0F - t * 0.82F) * 2.35F + 0.45F;
            int rCeil = Mth.ceil(radius);
            int y = gy + dy;

            for (int dx = -rCeil; dx <= rCeil; dx++) {
                for (int dz = -rCeil; dz <= rCeil; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    double jitter = (Math.sin((cx + dx) * 0.9D + dy * 0.7D) + Math.cos((cz + dz) * 0.9D)) * 0.22D;
                    if (dist > radius + jitter) {
                        continue;
                    }

                    int tiltedDy = dy + ((dx * tiltSignX + dz) > 0 ? 1 : 0);
                    BlockState block;
                    if (tiltedDy == band1 || tiltedDy == band2) {
                        block = random.nextFloat() < 0.65F ? rawCopper : copperOre;
                    } else if (Math.abs(tiltedDy - band1) == 1 && random.nextFloat() < 0.35F) {
                        block = copperOre;
                    } else if (dy >= height - 1 && random.nextFloat() < 0.50F) {
                        block = aegisStone;
                    } else {
                        int r = random.nextInt(5);
                        block = (r == 0) ? aegisStone : (r <= 2) ? andesite : (r == 3) ? tuff : stone;
                    }

                    if (dy == -2) {
                        Biome24FeatureHelper.fillNaturalFoundationDown(
                                level, centerChunk, cursor, cx + dx, y, cz + dz, stone, tuff, 5);
                    }
                    Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, y, cz + dz, block);
                }
            }
        }

        // Crown spire tip with a natural Lightning Rod or upward Aegis Quartz Cluster
        int tipY = gy + height + 1;
        BlockState cap = random.nextBoolean()
                ? Biome24FeatureHelper.lightningRod(Direction.UP)
                : Biome24FeatureHelper.aegisQuartzCluster(Direction.UP);
        Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, cx, tipY, cz, cap);
        return true;
    }
}
