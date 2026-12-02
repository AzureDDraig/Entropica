package ddraig.net.entropica.worldgen.feature.biome21;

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
 * Biome #21 Feature #7: {@code Ink-Slate Alpine Tarn & Blue-Moss Cushion Basin}.
 *
 * <p>Carves a watertight cold {@code #1E243B} mountain tarn only on sufficiently level high-ridge
 * shoulders (preventing mountainside water spills), lined with {@code Smooth Basalt}, {@code Coarse Gravel},
 * {@code Void Quartz Block}, and waterlogged Void Quartz buds, and rimmed with fall-cushioning
 * {@code entropica:blue_frozen_moss}, {@code Blue Frozen Moss Carpet}, {@code Penumbra Bellwort},
 * and {@code Aegis-Spire Orchid}.</p>
 */
public class ShadedRidgeAlpineTarnBasinFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeAlpineTarnBasinFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerY == Integer.MIN_VALUE || centerY <= 68 || centerY + 6 >= level.getMaxY()) {
            return false;
        }

        // Verify surrounding rim is solid and close in elevation so tarn water stays 100% enclosed
        int minRimY = centerY;
        int maxRimY = centerY;
        for (int[] sample : new int[][]{{-4, 0}, {4, 0}, {0, -4}, {0, 4}, {-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
            int gy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor,
                    cx + sample[0], centerY, cz + sample[1], 4, 4);
            if (gy == Integer.MIN_VALUE) {
                return false;
            }
            minRimY = Math.min(minRimY, gy);
            maxRimY = Math.max(maxRimY, gy);
        }
        if (maxRimY - minRimY > 3) {
            return false;
        }

        int waterY = minRimY;
        double phase = random.nextDouble() * Math.PI * 2.0D;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState coarseGravel = Biome21FeatureHelper.coarseGravel();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState blueMoss = Biome21FeatureHelper.blueFrozenMoss();
        BlockState blueCarpet = Biome21FeatureHelper.blueFrozenMossCarpet();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();
        BlockState orchid = Biome21FeatureHelper.aegisSpireOrchid();

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double r = Math.hypot(dx * 0.96D, dz * 1.04D) + 0.22D * Math.sin(dx * 0.8D - dz * 0.7D + phase);
                if (r > 5.0D) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;

                Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, waterY - 3, wz, deepslate, smoothBasalt, 8);
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 2, wz, deepslate);

                if (r <= 2.65D) {
                    // Enclosed tarn pool bed + ink-slate water
                    BlockState bed = (dx == 0 && dz == 0) ? buddingVoidQuartz
                            : ((Math.abs(dx) + Math.abs(dz) == 1) ? voidQuartz
                            : ((((dx + dz) & 1) == 0) ? smoothBasalt : coarseGravel));
                    Biome21FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, waterY - 1, wz, bed);
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, water);
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, air);
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 2, wz, air);
                } else {
                    // Watertight Smooth Basalt / Blue Frozen Moss / Basalt Column rim strictly at waterY
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 1, wz, smoothBasalt);
                    BlockState rim;
                    if (r <= 3.95D) {
                        rim = (Math.floorMod(dx + dz, 3) != 0) ? blueMoss : smoothBasalt;
                    } else {
                        rim = (((dx + dz) & 1) == 0) ? basaltCol : deepslate;
                    }
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, rim);
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, air);

                    if (r >= 3.0D && r <= 4.1D && Math.floorMod(dx * 2 + dz, 4) == 0) {
                        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, waterY + 1, wz, blueCarpet);
                    }
                }
            }
        }

        // Submerged waterlogged Void Quartz Cluster & Medium Bud at tarn center + shoreline flora
        Biome21FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor,
                cx, waterY, cz, Biome21FeatureHelper.voidQuartzGrowth(4, Direction.UP, true));
        Biome21FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor,
                cx + 1, waterY, cz, Biome21FeatureHelper.voidQuartzGrowth(2, Direction.UP, true));

        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx - 3, waterY + 1, cz + 1, bellwort);
        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx + 2, waterY + 1, cz - 3, orchid);
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx - 2, waterY, cz - 3, voidQuartz);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx - 2, waterY, cz - 3, Direction.UP, 3);

        return true;
    }
}
