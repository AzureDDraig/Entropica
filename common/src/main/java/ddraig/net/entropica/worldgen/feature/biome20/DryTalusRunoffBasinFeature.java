package ddraig.net.entropica.worldgen.feature.biome20;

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
 * Biome #20 Feature #8: {@code Cold Mineral-Slate Talus Runoff Basin}.
 *
 * <p>Carves a grounded, watertight fractured {@code Andesite} &amp; {@code Tuff} basin at flat
 * mountain-toe benches ({@code maxDelta <= 2}), catching cold {@code #3D5A6C} mineral-slate
 * runoff water over a {@code Coarse Gravel} &amp; {@code Quartz Rubble} bed.</p>
 */
public class DryTalusRunoffBasinFeature extends Feature<NoneFeatureConfiguration> {

    public DryTalusRunoffBasinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerY == Integer.MIN_VALUE || centerY <= 63) {
            return false;
        }

        // Require a gentle piedmont bench so water stays 100% contained inside solid stone walls!
        int minRim = centerY;
        int maxRim = centerY;
        for (int[] probe : new int[][]{{-4, 0}, {4, 0}, {0, -4}, {0, 4}, {-3, -3}, {3, 3}}) {
            int py = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                    cx + probe[0], centerY, cz + probe[1], 4, 4);
            if (py == Integer.MIN_VALUE) {
                return false;
            }
            minRim = Math.min(minRim, py);
            maxRim = Math.max(maxRim, py);
        }
        if (maxRim - minRim > 2) {
            return false;
        }

        int waterY = minRim;
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState quartzRubble = Biome20FeatureHelper.quartzRubble();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState screeSlab = Biome20FeatureHelper.reinforcedLooseScreeSlab(SlabType.BOTTOM);
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();
        BlockState bramble = Biome20FeatureHelper.shieldingBramble();

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double r = Math.hypot(dx * 0.95D, dz * 1.05D) + 0.28D * Math.sin(dx * 0.8D - dz * 0.7D);
                if (r > 5.1D) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;

                Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, waterY - 3, wz, stone, tuff, 6);
                Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 2, wz, stone);

                if (r <= 2.9D) {
                    BlockState bed = (((dx + dz) % 3 == 0) ? quartzRubble : coarseGravel);
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, waterY - 1, wz, bed);
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, water);
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, Blocks.AIR.defaultBlockState());
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 2, wz, Blocks.AIR.defaultBlockState());
                } else {
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 1, wz, tuff);
                    BlockState rim = (((dx + dz) % 3 == 0) ? andesite : (((dx + dz) & 1) == 0 ? coarseGravel : tuff));
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, waterY, wz, rim);
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, Blocks.AIR.defaultBlockState());
                    if (r > 3.8D && Math.floorMod(dx * 2 + dz, 3) == 0) {
                        Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, waterY + 1, wz, screeSlab);
                    }
                }
            }
        }

        Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, cx - 3, waterY + 1, cz + 2, saxifrage);
        Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, cx + 3, waterY + 1, cz - 2, bramble);
        if (random.nextBoolean()) {
            Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, cx + 2, waterY + 1, cz + 3, saxifrage);
        }

        return true;
    }
}
