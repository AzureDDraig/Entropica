package ddraig.net.entropica.worldgen.feature.biome38;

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
 * Biome #38 Feature #8: Moss-Mantled Tuff Erratic ({@code whispering_grove_moss_mantled_tuff_erratic}).
 * Places a weather-rounded woodland boulder (radius 2, height 2-3) built strictly of full
 * {@code abyssal_root_stone}, {@code Blocks.TUFF}, and {@code Blocks.STONE} cubes blanketed across
 * its top with {@code whispering_moss}.
 */
public class MossMantledTuffErraticFeature extends Feature<NoneFeatureConfiguration> {

    public MossMantledTuffErraticFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        int boulderHeight = 2 + random.nextInt(2); // 2..3 blocks above ground
        boolean bandAlongX = random.nextBoolean();

        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();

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
                int gy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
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

                // Anchor boulder base into grove soil
                BlockState baseMat = pickErraticRock(random, dx, dz, 0, bandAlongX, rootStone, tuff, stone);
                Biome38FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, rootStone, baseMat, 3);

                for (int dy = 1; dy <= colHeight; dy++) {
                    boolean isTopBlock = (dy == colHeight);
                    BlockState blockState;
                    if (isTopBlock && (distSq <= 2 || random.nextInt(4) != 0)) {
                        blockState = whisperMoss;
                    } else {
                        blockState = pickErraticRock(random, dx, dz, dy, bandAlongX, rootStone, tuff, stone);
                    }
                    Biome38FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + dy, wz, blockState);
                    placed++;
                }

                if (distSq <= 1) {
                    int topY = gy + colHeight;
                    Biome38FeatureHelper.tryPlaceGroveFlora(level, center, cursor, random,
                            wx, topY + 1, wz, "hush_bell_lily");
                }
            }
        }

        return placed > 0;
    }

    private static BlockState pickErraticRock(RandomSource random, int dx, int dz, int dy, boolean bandAlongX,
                                              BlockState rootStone, BlockState tuff, BlockState stone) {
        int bandCoord = (bandAlongX ? dz : dx) + (dy == 2 ? 1 : 0);
        if (bandCoord == 0 && random.nextInt(5) < 3) {
            return tuff;
        }
        int roll = random.nextInt(10);
        if (roll < 5) {
            return rootStone;
        } else if (roll < 8) {
            return tuff;
        } else {
            return stone;
        }
    }
}
