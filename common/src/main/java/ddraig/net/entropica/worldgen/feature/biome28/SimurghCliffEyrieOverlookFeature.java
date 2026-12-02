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
 * Biome #28 Natural Feature #10: Simurgh Cliff Eyrie Overlook ({@code storm_swept_ridges_simurgh_overlook}).
 * Jutting {@code Aegis-Plated Stone} and {@code Andesite} cliff shelf ({@code 4x4} to {@code 5x5})
 * anchored deeply into a steep drop-off and fringed on top with glowing cyan {@code Zephyr-Glass Grass}
 * and {@code Gale-Bloom Dandelion}.
 */
public class SimurghCliffEyrieOverlookFeature extends Feature<NoneFeatureConfiguration> {

    public SimurghCliffEyrieOverlookFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int shelfY = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (shelfY == Integer.MIN_VALUE || shelfY < 114) {
            return false;
        }

        int sizeU = 4 + random.nextInt(2); // 4..5 blocks jutting length
        int sizeW = 4 + random.nextInt(2); // 4..5 blocks width

        Direction outDir = null;
        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            Direction backDir = candidate.getOpposite();
            int backGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + backDir.getStepX(), shelfY, cz + backDir.getStepZ(), 4, 4);
            if (backGy == Integer.MIN_VALUE || Math.abs(backGy - shelfY) > 4) {
                continue;
            }
            int dropGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + candidate.getStepX() * (sizeU - 1), shelfY,
                    cz + candidate.getStepZ() * (sizeU - 1), 2, 10);
            if (dropGy == Integer.MIN_VALUE || dropGy <= shelfY - 2) {
                outDir = candidate;
                break;
            }
        }
        if (outDir == null) {
            return false;
        }

        Direction sideDir = outDir.getClockWise();
        int wStart = -(sizeW / 2);
        int wEnd = wStart + sizeW - 1;

        // Ensure entire 4x4..5x5 shelf + back root fits cleanly inside write window
        for (int u = -1; u < sizeU; u++) {
            for (int w = wStart; w <= wEnd; w++) {
                int x = cx + outDir.getStepX() * u + sideDir.getStepX() * w;
                int z = cz + outDir.getStepZ() * u + sideDir.getStepZ() * w;
                if (!StormRidgeFloraMosaicFeature.isWithinWriteWindow(centerChunk, x, z)) {
                    return false;
                }
            }
        }

        BlockState aegisStone = StormRidgeFloraMosaicFeature.aegisPlatedStone();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState zephyrGrass = StormRidgeFloraMosaicFeature.zephyrGlassGrass();
        BlockState galeDandelion = StormRidgeFloraMosaicFeature.galeBloomDandelion();

        // Anchor deep back root (u = -1..1) into solid cliff rock and build corbelled cliff shelf (u = 0..sizeU-1)
        for (int w = wStart; w <= wEnd; w++) {
            int backX = cx - outDir.getStepX() + sideDir.getStepX() * w;
            int backZ = cz - outDir.getStepZ() + sideDir.getStepZ() * w;
            StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, backX, shelfY, backZ, stone, andesite, 14);

            for (int u = 0; u < sizeU; u++) {
                int x = cx + outDir.getStepX() * u + sideDir.getStepX() * w;
                int z = cz + outDir.getStepZ() * u + sideDir.getStepZ() * w;
                BlockState deckCap = random.nextFloat() < 0.62F ? aegisStone : andesite;

                if (u <= 1) {
                    // Deep cliffside anchor root so the shelf is fused solidly into the mountain
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, shelfY, z, andesite, deckCap, 14);
                } else {
                    // Tapered natural stone corbel stepping back into the anchored cliff face
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, shelfY, z, deckCap);
                    int corbelDepth = Math.max(1, sizeU - u);
                    for (int d = 1; d <= corbelDepth; d++) {
                        BlockState corbelRock = (d == 1 && random.nextBoolean()) ? aegisStone : andesite;
                        StormRidgeFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, x, shelfY - d, z, corbelRock);
                    }
                }

                // Clear loose overhang rocks 1..3 blocks above the Simurgh eyrie deck
                for (int clearY = 1; clearY <= 3; clearY++) {
                    cursor.set(x, shelfY + clearY, z);
                    if (StormRidgeFloraMosaicFeature.isNaturalRidgeGround(level.getBlockState(cursor))
                            || StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                        StormRidgeFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, x, shelfY + clearY, z, Blocks.AIR.defaultBlockState());
                    }
                }

                // Fringe perimeter of the overlook with glowing cyan Zephyr-Glass Grass & Gale-Bloom Dandelion
                boolean onFringe = (u == 0 || u == sizeU - 1 || w == wStart || w == wEnd);
                if (onFringe && random.nextFloat() < 0.58F) {
                    BlockState fringePlant = random.nextFloat() < 0.60F ? zephyrGrass : galeDandelion;
                    StormRidgeFloraMosaicFeature.tryPlaceSingleRidgeFlora(
                            level, centerChunk, cursor, random, x, shelfY + 1, z, fringePlant, true);
                }
            }
        }

        return true;
    }
}
