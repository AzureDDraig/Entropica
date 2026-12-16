package ddraig.net.entropica.worldgen.feature.biome37;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #37 Feature #5: Moss-Draped Stone Erratic ({@code mossy_meadow_moss_draped_stone_erratic}).
 * Places a weather-rounded {@code overgrown_stone}, {@code Blocks.CALCITE}, and {@code Blocks.TUFF}
 * meadow boulder (radius 2, height 2-3, 100% full cubes) blanketed across its crown with {@code vitae_moss}.
 */
public class MossDrapedStoneErraticFeature extends Feature<NoneFeatureConfiguration> {

    public MossDrapedStoneErraticFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        int boulderHeight = 2 + random.nextInt(2); // 2..3 blocks above ground
        boolean veinAlongX = random.nextBoolean();

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();

        int placed = 0;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 5) {
                    continue;
                }
                if (distSq == 5 && random.nextInt(3) == 0) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int gy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    continue;
                }

                int colHeight;
                if (distSq == 0) {
                    colHeight = boulderHeight;
                } else if (distSq == 1) {
                    colHeight = (boulderHeight == 3) ? (2 + random.nextInt(2)) : 2;
                } else if (distSq == 2) {
                    colHeight = (boulderHeight == 3) ? 2 : (1 + random.nextInt(2));
                } else {
                    colHeight = 1;
                }

                // Anchor boulder base into meadow soil
                BlockState baseMat = pickErraticStone(random, dx, dz, 0, veinAlongX, overgrown, calcite, tuff);
                Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, overgrown, baseMat, 3);

                for (int dy = 1; dy <= colHeight; dy++) {
                    boolean isTopBlock = (dy == colHeight);
                    BlockState blockState;
                    if (isTopBlock && (distSq <= 2 || random.nextInt(4) != 0)) {
                        blockState = vitaeMoss;
                    } else {
                        blockState = pickErraticStone(random, dx, dz, dy, veinAlongX, overgrown, calcite, tuff);
                    }
                    Biome37FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + dy, wz, blockState);
                    placed++;
                }

                if (distSq <= 1) {
                    int topY = gy + colHeight;
                    Biome37FeatureHelper.tryPlaceMeadowFlora(level, center, cursor, random,
                            wx, topY + 1, wz, "sun_dew_clover");
                }
            }
        }

        return placed > 0;
    }

    private static BlockState pickErraticStone(RandomSource random, int dx, int dz, int dy, boolean veinAlongX,
                                               BlockState overgrown, BlockState calcite, BlockState tuff) {
        int bandCoord = (veinAlongX ? dz : dx) + (dy == 2 ? 1 : 0);
        if (bandCoord == 0 && random.nextInt(5) < 3) {
            return calcite;
        }
        int roll = random.nextInt(10);
        if (roll < 5) {
            return overgrown;
        } else if (roll < 8) {
            return tuff;
        } else {
            return calcite;
        }
    }
}
