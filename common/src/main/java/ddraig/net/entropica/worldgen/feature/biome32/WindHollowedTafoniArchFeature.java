package ddraig.net.entropica.worldgen.feature.biome32;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #32 Natural Feature #7: Wind-Hollowed Tafoni Arch
 * ({@code dust_scoured_alpine_tafoni_arch}).
 *
 * <p>Natural wind-eroded full-cube arch ({@code 7-9} block span, {@code 5-6} blocks tall) of
 * {@link Blocks#TUFF}, {@link Blocks#ANDESITE}, and {@code entropica:wind_scoured_loess}
 * (strictly {@code 0} bricks, {@code 0} stairs, {@code 0} slabs) sheltering
 * {@code entropica:quartz_saxifrage} on {@code entropica:wind_scoured_loess} underneath.</p>
 */
public class WindHollowedTafoniArchFeature extends Feature<NoneFeatureConfiguration> {

    public WindHollowedTafoniArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int span = 7 + random.nextInt(3);       // 7..9 block total arch span
        int archHeight = 5 + random.nextInt(2); // 5..6 blocks tall
        int halfSpan = span / 2;

        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox - halfSpan - 2, oz - halfSpan - 2)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox + halfSpan + 2, oz + halfSpan + 2)) {
            return false;
        }

        int baseGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + archHeight + 3 >= level.getMaxY() - 1) {
            return false;
        }

        boolean spanAlongX = random.nextBoolean();
        int sxStep = spanAlongX ? 1 : 0;
        int szStep = spanAlongX ? 0 : 1;
        int txStep = spanAlongX ? 0 : 1;
        int tzStep = spanAlongX ? 1 : 0;

        // Verify both outer pier bases rest on valid mountain ground within 3 blocks of baseGy
        int leftPierGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox - sxStep * halfSpan, baseGy, oz - szStep * halfSpan, 3, 4);
        int rightPierGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox + sxStep * (span - 1 - halfSpan), baseGy, oz + szStep * (span - 1 - halfSpan), 3, 4);
        if (leftPierGy == Integer.MIN_VALUE || rightPierGy == Integer.MIN_VALUE
                || Math.abs(leftPierGy - rightPierGy) > 3) {
            return false;
        }
        int floorY = Math.min(baseGy, Math.min(leftPierGy, rightPierGy));

        BlockState deepStone = Blocks.STONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Lay sheltered wind_scoured_loess floor across the tunnel and pier apron, clearing tunnel air
        for (int u = 0; u < span; u++) {
            int relU = u - halfSpan;
            boolean inWindow = (u >= 2 && u <= span - 3);
            for (int v = -1; v <= 1; v++) {
                int x = ox + sxStep * relU + txStep * v;
                int z = oz + szStep * relU + tzStep * v;
                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, floorY, z, deepStone, loess, 5);
                if (inWindow) {
                    int clearTop = (u == 2 || u == span - 3) ? (archHeight - 3) : (archHeight - 2);
                    for (int dy = 1; dy <= clearTop; dy++) {
                        cursor.set(x, floorY + dy, z);
                        if (!DustScrubAegisFloraMosaicFeature.isProtectedBlock(level.getBlockState(cursor))) {
                            level.setBlock(cursor, air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                        }
                    }
                }
            }
        }

        // 2. Build full-cube Tuff & Andesite piers with recessed tafoni wind-pits + corbeled bridge + loess mantle
        for (int u = 0; u < span; u++) {
            int relU = u - halfSpan;
            boolean isOuterPier = (u == 0 || u == span - 1);
            boolean isInnerPier = (u == 1 || u == span - 2);
            boolean isCorbelShoulder = (u == 2 || u == span - 3);

            for (int v = -1; v <= 1; v++) {
                int x = ox + sxStep * relU + txStep * v;
                int z = oz + szStep * relU + tzStep * v;

                if (isOuterPier || isInnerPier) {
                    int pierTop = isOuterPier ? (archHeight - 1) : archHeight;
                    for (int dy = 0; dy <= pierTop; dy++) {
                        // Carve 1-block shallow tafoni honeycomb wind-pits on outer v == +-1 faces (keeping v == 0 solid core)
                        if (v != 0 && dy >= 2 && dy <= pierTop - 1 && ((u + dy + (v > 0 ? 1 : 0)) % 3 == 0)) {
                            continue;
                        }
                        if (isOuterPier && Math.abs(v) == 1 && dy == pierTop) {
                            continue;
                        }
                        BlockState rock = pickArchRock(dy, pierTop, random, tuff, andesite, loess);
                        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, x, floorY + dy, z, rock);
                    }
                } else {
                    // Central arch span (u in 2 .. span - 3)
                    // Corbel shoulder at dy = archHeight - 2 narrows the top corners of the wind window naturally
                    if (isCorbelShoulder && Math.abs(v) <= (v == 0 ? 0 : 1)) {
                        if (v == 0 || random.nextFloat() < 0.65F) {
                            BlockState corbel = random.nextBoolean() ? tuff : andesite;
                            DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, x, floorY + archHeight - 2, z, corbel);
                        }
                    }

                    // Continuous full-cube bridge lintel at dy = archHeight - 1 and weathered crest at dy = archHeight
                    if (v == 0 || random.nextFloat() < 0.72F) {
                        BlockState lintel = random.nextFloat() < 0.55F ? andesite : tuff;
                        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, x, floorY + archHeight - 1, z, lintel);
                    }
                    if (v == 0 || (Math.abs(relU) <= 1 && random.nextFloat() < 0.45F)) {
                        BlockState cap = random.nextFloat() < 0.52F ? loess : (random.nextBoolean() ? tuff : andesite);
                        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, x, floorY + archHeight, z, cap);
                    }
                }
            }
        }

        // 3. Shelter hardy quartz_saxifrage directly on the wind_scoured_loess floor beneath the arch
        int saxPlaced = 0;
        for (int u = 2; u <= span - 3; u++) {
            int relU = u - halfSpan;
            for (int v = -1; v <= 1; v++) {
                if (random.nextFloat() > 0.45F) {
                    continue;
                }
                int fx = ox + sxStep * relU + txStep * v;
                int fz = oz + szStep * relU + tzStep * v;
                if (DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, fx, floorY + 1, fz)) {
                    saxPlaced++;
                }
            }
        }
        if (saxPlaced == 0) {
            DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, ox, floorY + 1, oz);
        }

        return true;
    }

    private static BlockState pickArchRock(
            int dy, int topDy, RandomSource random,
            BlockState tuff, BlockState andesite, BlockState loess
    ) {
        if (dy == topDy && random.nextFloat() < 0.42F) {
            return loess;
        }
        return random.nextFloat() < 0.58F ? tuff : andesite;
    }
}
