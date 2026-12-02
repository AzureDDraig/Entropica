package ddraig.net.entropica.worldgen.feature.biome29;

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
 * Biome #29 Natural Feature #7: Shelf-Fungus Cliff Buttress ({@code spore_wood_alpine_polypore_buttress}).
 * Natural {@code Stone}, {@code Andesite}, and {@code Tuff} valley rock buttress ({@code 5-8} blocks tall,
 * strictly {@code 0} bricks) tiered with overlapping horizontal {@code Golden Spore Polypore} &amp;
 * {@code Golden Spore Polypore Slab} shelf brackets forming climbable natural steps.
 */
public class ShelfFungusCliffButtressFeature extends Feature<NoneFeatureConfiguration> {

    public ShelfFungusCliffButtressFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 10);
        if (baseGy == Integer.MIN_VALUE || baseGy + 11 >= level.getMaxY() - 1) {
            return false;
        }

        Direction strikeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction frontDir = strikeDir.getClockWise();
        int halfLen = 2 + random.nextInt(2); // 5..7 block spine length
        int peakHeight = 5 + random.nextInt(4); // 5..8 blocks tall

        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - 5, cz - 5)
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + 5, cz + 5)) {
            return false;
        }

        int endGy1 = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor,
                cx - strikeDir.getStepX() * halfLen, baseGy, cz - strikeDir.getStepZ() * halfLen, 4, 6);
        int endGy2 = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor,
                cx + strikeDir.getStepX() * halfLen, baseGy, cz + strikeDir.getStepZ() * halfLen, 4, 6);
        if (endGy1 == Integer.MIN_VALUE || endGy2 == Integer.MIN_VALUE) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState polyporeFull = SporePodTaigaFloraMosaicFeature.goldenSporePolypore();
        BlockState polyporeBottom = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.BOTTOM);
        BlockState polyporeTop = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.TOP);
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();

        int[] spineTopY = new int[2 * halfLen + 1];
        int[] spineGroundY = new int[2 * halfLen + 1];
        int rockBlocksPlaced = 0;

        // 1. Build grounded natural Stone, Andesite & Tuff valley rock buttress
        for (int s = -halfLen; s <= halfLen; s++) {
            double norm = Math.abs(s) / (double) (halfLen + 0.75D);
            int localH = Math.max(3, Mth.floor(peakHeight * (1.0D - norm * norm * 0.55D)));
            int sx = cx + strikeDir.getStepX() * s;
            int sz = cz + strikeDir.getStepZ() * s;
            int sgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, sx, baseGy, sz, 4, 6);
            if (sgy == Integer.MIN_VALUE) {
                sgy = baseGy;
            }
            spineGroundY[s + halfLen] = sgy;
            spineTopY[s + halfLen] = sgy + localH;

            for (int t = -1; t <= 0; t++) {
                // t == 0 is sheer front cliff face; t == -1 is grounded rear rock shoulder
                int x = sx + frontDir.getStepX() * t;
                int z = sz + frontDir.getStepZ() * t;
                int colGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, sgy, z, 3, 5);
                if (colGy == Integer.MIN_VALUE) {
                    colGy = sgy;
                }
                int targetTopY = (t == 0) ? (sgy + localH) : (sgy + Math.max(2, localH - 1));

                SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, colGy, z, stone, andesite, 7);

                for (int y = colGy + 1; y <= targetTopY; y++) {
                    BlockState rock = pickNaturalButtressRock(random, y + s, stone, andesite, tuff);
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, y, z, rock);
                    rockBlocksPlaced++;
                }

                // Dust buttress crest with Frozen Spore Moss Carpet or Yellow Spore Pod
                if (t == 0 && random.nextFloat() < 0.45F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, x, targetTopY + 1, z, mossCarpet);
                } else if (t == -1 && random.nextFloat() < 0.30F) {
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, x, targetTopY, z, sporeMoss);
                    SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                            level, centerChunk, cursor, random, x, targetTopY + 1, z,
                            SporePodTaigaFloraMosaicFeature.yellowSporePod(random), false);
                }
            }
        }

        // 2. Attach overlapping climbable Golden Spore Polypore & Polypore Slab shelf steps up the front cliff face
        int shelvesPlaced = 0;
        int startFloorY = spineGroundY[0] + 1;
        for (int idx = 0; idx < 2 * halfLen + 1; idx++) {
            int s = idx - halfLen;
            int sx = cx + strikeDir.getStepX() * s + frontDir.getStepX();
            int sz = cz + strikeDir.getStepZ() * s + frontDir.getStepZ();
            int wallTopY = spineTopY[idx];

            // Ascend 1 block every 2 spine columns using BOTTOM -> TOP / FULL overlapping brackets!
            int stepBlockY = Math.min(wallTopY, startFloorY + (idx / 2));
            boolean upperHalfStep = (idx % 2 == 1);
            BlockState primaryShelf = upperHalfStep
                    ? (random.nextFloat() < 0.45F ? polyporeFull : polyporeTop)
                    : polyporeBottom;

            // Ensure unobstructed headroom for climbing onto the shelf step
            cursor.set(sx, stepBlockY, sz);
            if (SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, sx, stepBlockY, sz, primaryShelf);
                shelvesPlaced++;

                // Widen occasional main polypore shelf outward by 1 extra overlapping slab lip
                if (upperHalfStep && random.nextFloat() < 0.50F) {
                    int ox = sx + frontDir.getStepX();
                    int oz = sz + frontDir.getStepZ();
                    cursor.set(ox, stepBlockY, oz);
                    if (level.getBlockState(cursor).isAir()) {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, ox, stepBlockY, oz, polyporeTop);
                    }
                }
            }

            // Secondary high decorative polypore bracket higher on tall central cliff columns
            if (wallTopY - stepBlockY >= 3 && random.nextFloat() < 0.65F) {
                int highY = wallTopY - 1;
                cursor.set(sx, highY, sz);
                if (level.getBlockState(cursor).isAir()) {
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, sx, highY, sz, polyporeTop);
                    shelvesPlaced++;
                }
            }
        }

        return rockBlocksPlaced >= 15 && shelvesPlaced >= 2;
    }

    private BlockState pickNaturalButtressRock(
            RandomSource random, int strataSeed, BlockState stone, BlockState andesite, BlockState tuff
    ) {
        int band = Math.floorMod(strataSeed, 3);
        if (band == 0) {
            return random.nextFloat() < 0.75F ? stone : andesite;
        }
        if (band == 1) {
            return random.nextFloat() < 0.75F ? andesite : tuff;
        }
        return random.nextFloat() < 0.70F ? tuff : stone;
    }
}
