package ddraig.net.entropica.worldgen.feature.biome28;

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
 * Biome #28 Natural Feature #8: Raw Copper Fulgurite Vein ({@code storm_swept_ridges_copper_fulgurite_vein}).
 * Exposed diagonal ridge outcrop seam of {@code Raw Copper Block}, {@code Copper Ore},
 * {@code Wind-Sheared Fulgurite}, and {@code Fulgurite Block} embedded into {@code Stone} and
 * {@code Andesite} ({@code Y >= 118}).
 */
public class RawCopperFulguriteVeinFeature extends Feature<NoneFeatureConfiguration> {

    public RawCopperFulguriteVeinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, origin.getX(), origin.getY(), origin.getZ(), 8, 10);
        if (gy == Integer.MIN_VALUE || gy < 118) {
            return false;
        }

        double angle = random.nextDouble() * Math.PI * 2.0D;
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);
        double dipSlope = 0.28D + random.nextDouble() * 0.34D;
        int halfLen = 4 + random.nextInt(3); // 9..13 block diagonal seam

        BlockState rawCopperBlock = Blocks.RAW_COPPER_BLOCK.defaultBlockState();
        BlockState copperOre = Blocks.COPPER_ORE.defaultBlockState();
        BlockState shearedFulgurite = StormRidgeFloraMosaicFeature.windShearedFulgurite();
        BlockState fulguriteBlock = StormRidgeFloraMosaicFeature.fulguriteBlock();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();

        int placed = 0;
        for (int s = -halfLen; s <= halfLen; s++) {
            for (int w = -1; w <= 1; w++) {
                int x = Mth.floor(origin.getX() + dirX * s - dirZ * w);
                int z = Mth.floor(origin.getZ() + dirZ * s + dirX * w);
                if (!StormRidgeFloraMosaicFeature.isWithinWriteWindow(centerChunk, x, z)) {
                    continue;
                }

                int localGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, gy, z, 5, 6);
                if (localGy == Integer.MIN_VALUE) {
                    continue;
                }

                // Ensure solid Stone/Andesite host rock underneath so the vein is genuinely embedded
                StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, localGy, z, stone, andesite, 4);

                int targetSeamY = Mth.clamp(Mth.floor(gy + s * dipSlope), localGy - 2, localGy);
                for (int dy = -1; dy <= 1; dy++) {
                    int y = targetSeamY + dy;
                    if (y <= level.getMinY() + 3 || y > localGy + 1) {
                        continue;
                    }
                    // Only let the core spine breach 1 block above localGy as an exposed ridge outcrop tooth
                    if (y == localGy + 1 && (w != 0 || Math.abs(s) > halfLen - 2 || random.nextFloat() > 0.45F)) {
                        continue;
                    }
                    if (y <= localGy) {
                        cursor.set(x, y, z);
                        if (!StormRidgeFloraMosaicFeature.isNaturalRidgeGround(level.getBlockState(cursor))) {
                            continue;
                        }
                    }

                    BlockState veinBlock;
                    if (w == 0 && dy == 0) {
                        float roll = random.nextFloat();
                        if (roll < 0.28F) {
                            veinBlock = rawCopperBlock;
                        } else if (roll < 0.64F) {
                            veinBlock = copperOre;
                        } else if (roll < 0.84F) {
                            veinBlock = fulguriteBlock;
                        } else {
                            veinBlock = shearedFulgurite;
                        }
                    } else {
                        float roll = random.nextFloat();
                        if (roll < 0.34F) {
                            veinBlock = shearedFulgurite;
                        } else if (roll < 0.62F) {
                            veinBlock = copperOre;
                        } else if (roll < 0.82F) {
                            veinBlock = andesite;
                        } else {
                            veinBlock = stone;
                        }
                    }

                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, y, z, veinBlock);
                    placed++;
                }
            }
        }

        return placed >= 10;
    }
}
