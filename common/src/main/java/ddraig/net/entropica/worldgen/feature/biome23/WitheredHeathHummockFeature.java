package ddraig.net.entropica.worldgen.feature.biome23;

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
 * Biome #23 Feature 6: {@code boreal_heath_turf_hummocks}
 * Wind-scoured boreal moorland sod tussocks built from withered-tinted {@code Grass Block},
 * {@code Rotten Peat}, and {@code Barrow Moss}, crowned with {@code Boreal Heather} and sedge.
 */
public class WitheredHeathHummockFeature extends Feature<NoneFeatureConfiguration> {

    public WitheredHeathHummockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, groundY, cz, 8)) {
            return false;
        }

        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState mossCarpet = Biome23FeatureHelper.barrowMossCarpet();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        BlockState fern = Blocks.FERN.defaultBlockState();

        // Main hummock mound + smaller satellite tussock
        double offX = (random.nextBoolean() ? 1.8D : -1.8D);
        double offZ = (random.nextBoolean() ? 1.5D : -1.5D);
        int placed = 0;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, groundY, wz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 2) {
                    continue;
                }

                double dMain = (dx * dx) + (dz * dz);
                double dSat = (dx - offX) * (dx - offX) + (dz - offZ) * (dz - offZ);

                if (dMain <= 2.2D) {
                    Biome23FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, gy, wz, rottenPeat, grassBlock, 4);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, rottenPeat);
                    BlockState crest = (random.nextInt(3) == 0) ? barrowMoss : grassBlock;
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 2, wz, crest);
                    Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, wx, gy + 3, wz,
                            (dx == 0 && dz == 0) ? heather : (random.nextBoolean() ? shortGrass : mossCarpet));
                    placed++;
                } else if (dMain <= 6.2D || dSat <= 2.3D) {
                    Biome23FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, gy, wz, rottenPeat, grassBlock, 4);
                    BlockState sod = (random.nextInt(4) == 0) ? barrowMoss
                            : (random.nextInt(3) == 0 ? rottenPeat : grassBlock);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, sod);
                    if (random.nextFloat() < 0.48F) {
                        BlockState flora = (random.nextInt(3) == 0) ? heather
                                : (random.nextBoolean() ? shortGrass : fern);
                        Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, wx, gy + 2, wz, flora);
                    }
                    placed++;
                }
            }
        }

        return placed > 0;
    }
}
