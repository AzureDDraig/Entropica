package ddraig.net.entropica.worldgen.feature.biome22;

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
 * Biome #22 Feature 9: {@code vaporous_alpine_calcite_tuff_erratic}
 * Moss-and-lichen-capped natural {@code Calcite}, {@code Tuff}, and {@code Geyser Sinter}
 * glacial-geothermal boulder cluster anchored cleanly into meadow slopes.
 */
public class CalciteTuffSinterErraticFeature extends Feature<NoneFeatureConfiguration> {

    public CalciteTuffSinterErraticFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 10) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, groundY, cz, 7)) {
            return false;
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState mossBlock = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState blueMossCarpet = Biome22FeatureHelper.blueFrozenMossCarpet();
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();

        double rx = 2.4D + random.nextDouble() * 0.6D;
        double ry = 2.1D + random.nextDouble() * 0.5D;
        double rz = 2.2D + random.nextDouble() * 0.6D;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean anyColumn = false;
                int topPlacedY = Integer.MIN_VALUE;
                int wx = cx + dx;
                int wz = cz + dz;

                for (int dy = 0; dy <= 4; dy++) {
                    double ellip = (dx / rx) * (dx / rx)
                            + ((dy - 1.2D) / ry) * ((dy - 1.2D) / ry)
                            + (dz / rz) * (dz / rz);
                    if (ellip > 1.02D) {
                        continue;
                    }
                    if (!anyColumn) {
                        Biome22FeatureHelper.fillNaturalFoundationDown(
                                level, centerChunk, cursor, wx, groundY, wz, tuff, calcite, 8);
                        anyColumn = true;
                    }
                    BlockState blk;
                    double band = Math.sin(wx * 0.68D + dy * 0.55D) + Math.cos(wz * 0.64D - dy * 0.35D);
                    if (dy >= 3 && band > 0.35D) {
                        blk = mossBlock;
                    } else if (band > 0.25D) {
                        blk = sinter;
                    } else if (band > -0.35D) {
                        blk = calcite;
                    } else {
                        blk = tuff;
                    }
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + dy, wz, blk);
                    topPlacedY = groundY + dy;
                }

                if (topPlacedY != Integer.MIN_VALUE && random.nextFloat() < 0.45F) {
                    if (random.nextBoolean()) {
                        Biome22FeatureHelper.tryPlaceAlpineFlora(
                                level, centerChunk, cursor, wx, topPlacedY + 1, wz, mossCarpet);
                    } else {
                        Biome22FeatureHelper.tryClingVaporLichen(
                                level, centerChunk, cursor, wx, topPlacedY + 1, wz, Direction.DOWN);
                    }
                }
            }
        }

        // Basal flora & blue moss cushions around the boulder skirt
        for (int i = 0; i < 5; i++) {
            int fx = cx + random.nextInt(7) - 3;
            int fz = cz + random.nextInt(7) - 3;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY + 1, fz, 3, 4);
            if (fy != Integer.MIN_VALUE) {
                BlockState flora = (i == 0) ? blueMossCarpet : ((i % 2 == 0) ? mistBell : fern);
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, fx, fy + 1, fz, flora);
            }
        }

        return true;
    }
}
