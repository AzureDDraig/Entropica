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
 * Biome #23 Feature 12: {@code boreal_heath_flora_mosaic}
 * Cold decaying moorland botanical mosaic of {@code Boreal Heather}, {@code Barrow Moss Carpet},
 * {@code Grave Moss}, {@code Soot-Veil Blight-Cap}, {@code Necrotic Rose of Jericho},
 * {@code Short Grass}, and {@code Fern}.
 */
public class BorealHeatherMossMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public BorealHeatherMossMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 6) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 4);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState barrowCarpet = Biome23FeatureHelper.barrowMossCarpet();
        BlockState graveMoss = Biome23FeatureHelper.graveMoss();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();
        BlockState roseOfJericho = Biome23FeatureHelper.necroticRoseOfJericho();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        BlockState fern = Blocks.FERN.defaultBlockState();

        // Subtle Barrow Moss & Rotten Peat micro-patch in 35% of moorland clusters
        if (random.nextFloat() < 0.35F
                && !Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, centerY, cz, 5)) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > 1 && random.nextBoolean()) {
                        continue;
                    }
                    int gy = Biome23FeatureHelper.findGroundYNear(
                            level, centerChunk, cursor, cx + dx, centerY, cz + dz, 2, 2);
                    if (gy != Integer.MIN_VALUE) {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy, cz + dz,
                                random.nextBoolean() ? barrowMoss : rottenPeat);
                    }
                }
            }
        }

        int placed = 0;
        for (int i = 0; i < 6; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            int wx = cx + dx;
            int wz = cz + dz;
            int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 3, 3);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            float roll = random.nextFloat();
            BlockState chosen;
            if (roll < 0.30F) {
                chosen = heather;
            } else if (roll < 0.48F) {
                chosen = barrowCarpet;
            } else if (roll < 0.60F) {
                chosen = graveMoss;
            } else if (roll < 0.70F) {
                chosen = sootCap;
            } else if (roll < 0.78F) {
                chosen = roseOfJericho;
            } else if (roll < 0.90F) {
                chosen = shortGrass;
            } else {
                chosen = fern;
            }

            if (Biome23FeatureHelper.tryPlaceHeathFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, chosen)) {
                placed++;
            }
        }

        return placed > 0;
    }
}
