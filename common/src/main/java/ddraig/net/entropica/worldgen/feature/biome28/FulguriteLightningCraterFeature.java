package ddraig.net.entropica.worldgen.feature.biome28;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #28 Natural Feature #2: Fulgurite Lightning Crater ({@code storm_swept_ridges_lightning_crater}).
 * Shallow {@code 3-5} radius vitrified blast ring of {@code Wind-Sheared Fulgurite}, {@code Fulgurite Block},
 * {@code Tuff}, and glowing {@code Charged Fulgurite} spark pockets on high storm ridges ({@code Y >= 116}).
 */
public class FulguriteLightningCraterFeature extends Feature<NoneFeatureConfiguration> {

    public FulguriteLightningCraterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int centerY = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (centerY == Integer.MIN_VALUE || centerY < 116) {
            return false;
        }

        int radius = 3 + random.nextInt(3); // 3..5 blocks radius
        int minPerimeterY = centerY;
        int maxPerimeterY = centerY;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int py = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + dir.getStepX() * radius, centerY, cz + dir.getStepZ() * radius, 4, 5);
            if (py == Integer.MIN_VALUE) {
                return false;
            }
            minPerimeterY = Math.min(minPerimeterY, py);
            maxPerimeterY = Math.max(maxPerimeterY, py);
        }
        if (maxPerimeterY - minPerimeterY > 5) {
            return false;
        }

        BlockState shearedFulgurite = StormRidgeFloraMosaicFeature.windShearedFulgurite();
        BlockState fulguriteBlock = StormRidgeFloraMosaicFeature.fulguriteBlock();
        BlockState chargedFulgurite = StormRidgeFloraMosaicFeature.chargedFulgurite();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState bramble = StormRidgeFloraMosaicFeature.fulguriteBramble();

        int bowlRefY = minPerimeterY;
        int placed = 0;

        for (int dx = -(radius + 1); dx <= (radius + 1); dx++) {
            for (int dz = -(radius + 1); dz <= (radius + 1); dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > radius + 0.55D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, centerY, z, 4, 5);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                if (dist <= radius - 1.25D) {
                    // Shallow vitrified impact floor with glowing Charged Fulgurite spark pockets
                    int floorY = Math.max(level.getMinY() + 2, Math.min(gy, bowlRefY) - (dist < 1.6D ? 1 : 0));
                    BlockState floorCap;
                    if (dx == 0 && dz == 0 || (dist < 1.8D && random.nextFloat() < 0.28F)) {
                        floorCap = chargedFulgurite;
                    } else {
                        float roll = random.nextFloat();
                        floorCap = roll < 0.42F ? shearedFulgurite : (roll < 0.74F ? fulguriteBlock : tuff);
                    }
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, floorY, z, tuff, floorCap, 5);
                    for (int clearY = floorY + 1; clearY <= gy + 2; clearY++) {
                        cursor.set(x, clearY, z);
                        if (StormRidgeFloraMosaicFeature.isNaturalRidgeGround(level.getBlockState(cursor))
                                || StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                            StormRidgeFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, x, clearY, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                    placed++;
                } else {
                    // Raised vitrified blast lip anchored solidly into the surrounding ridge
                    int rimTopY = gy + (random.nextFloat() < 0.65F ? 1 : 0);
                    float roll = random.nextFloat();
                    BlockState rimCap = roll < 0.14F ? chargedFulgurite
                            : (roll < 0.52F ? shearedFulgurite : (roll < 0.80F ? fulguriteBlock : tuff));
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, rimTopY, z, stone, rimCap, 5);
                    if (random.nextFloat() < 0.22F) {
                        StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, x, rimTopY + 1, z, shearedFulgurite);
                    } else if (random.nextFloat() < 0.18F) {
                        StormRidgeFloraMosaicFeature.tryPlaceSingleRidgeFlora(
                                level, centerChunk, cursor, random, x, rimTopY + 1, z, bramble, true);
                    }
                    placed++;
                }
            }
        }

        return placed >= 12;
    }
}
