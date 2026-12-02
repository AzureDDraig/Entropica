package ddraig.net.entropica.worldgen.feature.biome30;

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
 * Biome #30 Natural Feature #7: Polarized Prism Ridge Fin ({@code mirage_peaks_prism_ridge_fin}).
 * Diagonal or axis-swept sun-fused fin ({@code 6-9} blocks long, {@code 3-5} blocks high) of
 * translucent {@code entropica:mirage_glass} (feathered on axis tips with connected
 * {@code entropica:mirage_glass_pane}) anchored deeply into a {@code Calcite} &amp;
 * {@code vitreous_stone} ridge spine.
 */
public class PolarizedPrismRidgeFinFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] STRIKE_VECTORS = new int[][]{
            {1, 0}, {0, 1}, {1, 1}, {1, -1}
    };

    public PolarizedPrismRidgeFinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = Mth.clamp(origin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(origin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);

        int finLength = 6 + random.nextInt(4);  // 6..9 blocks long
        int crestHeight = 3 + random.nextInt(3); // 3..5 blocks high above basal ground
        int negSteps = finLength / 2;
        int posSteps = (finLength - 1) - negSteps;

        int[] strike = STRIKE_VECTORS[random.nextInt(STRIKE_VECTORS.length)];
        int sx = strike[0];
        int sz = strike[1];
        boolean isDiagonal = (sx != 0 && sz != 0);

        int startX = cx - sx * negSteps;
        int startZ = cz - sz * negSteps;
        int endX = cx + sx * posSteps;
        int endZ = cz + sz * posSteps;

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, Math.min(startX, endX) - 2, Math.min(startZ, endZ) - 2)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, Math.max(startX, endX) + 2, Math.max(startZ, endZ) + 2)) {
            return false;
        }

        int[] spineGroundY = new int[finLength];
        int minGy = Integer.MAX_VALUE;
        int maxGy = Integer.MIN_VALUE;
        for (int i = 0; i < finLength; i++) {
            int step = i - negSteps;
            int gx = cx + sx * step;
            int gz = cz + sz * step;
            int gy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, gx, origin.getY(), gz, 6, 8);
            if (gy == Integer.MIN_VALUE) {
                return false;
            }
            spineGroundY[i] = gy;
            minGy = Math.min(minGy, gy);
            maxGy = Math.max(maxGy, gy);
        }
        if (maxGy - minGy > 6 || maxGy + crestHeight + 3 >= level.getMaxY() - 1) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState vitreous = MirageBlossomTaigaCushionFeature.vitreousStone();
        BlockState mirageGlass = MirageBlossomTaigaCushionFeature.mirageGlass();
        BlockState miragePane = MirageBlossomTaigaCushionFeature.mirageGlassPane();

        // Orthogonal side vector for basal Calcite & Vitreous Stone anchor collar
        int perpX = -sz;
        int perpZ = sx;

        int minPlacedX = cx;
        int maxPlacedX = cx;
        int minPlacedZ = cz;
        int maxPlacedZ = cz;
        int minPlacedY = minGy;
        int maxPlacedY = maxGy + crestHeight + 1;

        for (int i = 0; i < finLength; i++) {
            int step = i - negSteps;
            int gx = cx + sx * step;
            int gz = cz + sz * step;
            int gy = spineGroundY[i];

            // Normalized position along the fin (0 at tips -> 1 at swept crest)
            double u = (finLength <= 1) ? 0.5D : (double) i / (double) (finLength - 1);
            // Slightly asymmetric wind-swept prism profile peaking around u = 0.58
            double archFactor = Math.sin(Math.PI * Math.pow(u, 0.85D));
            int localFinTop = Mth.clamp(Mth.floor(1.0D + archFactor * crestHeight), 2, crestHeight);

            // 1. Anchor ridge spine 5 blocks deep into mountainside + flanking rock jaw along middle
            BlockState spineCap = (i % 2 == 0) ? calcite : vitreous;
            MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, gx, gy, gz, stone, spineCap, 6);

            // For diagonal fins, bridge the stepped 45-degree corner at (gx - sx, gz) so the glass fin
            // forms a continuous fused sheet without air gaps!
            if (isDiagonal && i > 0) {
                int bridgeX = gx - sx;
                int bridgeZ = gz;
                int bridgeGy = Math.min(gy, spineGroundY[i - 1]);
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bridgeX, bridgeGy, bridgeZ, stone, calcite, 5);
                MirageBlossomTaigaCushionFeature.safeSetBlock(
                        level, centerChunk, cursor, bridgeX, bridgeGy + 1, bridgeZ, vitreous);
                int bridgeGlassTop = Math.max(2, localFinTop - 1);
                for (int h = 2; h <= bridgeGlassTop; h++) {
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, bridgeX, bridgeGy + h, bridgeZ, mirageGlass);
                }
                minPlacedX = Math.min(minPlacedX, bridgeX);
                maxPlacedX = Math.max(maxPlacedX, bridgeX);
                minPlacedZ = Math.min(minPlacedZ, bridgeZ);
                maxPlacedZ = Math.max(maxPlacedZ, bridgeZ);
            }

            // Flanking Calcite & Vitreous Stone basal ridge jaw along central 60% of spine
            if (archFactor >= 0.48D) {
                for (int side : new int[]{-1, 1}) {
                    if (random.nextFloat() < 0.72F) {
                        int jx = gx + perpX * side;
                        int jz = gz + perpZ * side;
                        int jgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                                level, centerChunk, cursor, jx, gy, jz, 2, 3);
                        if (jgy != Integer.MIN_VALUE && Math.abs(jgy - gy) <= 2) {
                            BlockState jawRock = random.nextFloat() < 0.55F ? calcite : (random.nextBoolean() ? vitreous : diorite);
                            MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                                    level, centerChunk, cursor, jx, jgy, jz, stone, jawRock, 5);
                            if (archFactor >= 0.78D && random.nextFloat() < 0.50F) {
                                MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                                        level, centerChunk, cursor, jx, jgy + 1, jz,
                                        random.nextBoolean() ? calcite : vitreous);
                            }
                            if (jgy + 1 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                                    && random.nextFloat() < 0.35F) {
                                MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                                        level, centerChunk, cursor, jx, jgy + 1, jz);
                            }
                        }
                    }
                }
            }

            // 2. Basal rock socket (h == 1 on ends/lower spine) transitioning into translucent Mirage Glass fin
            for (int h = 1; h <= localFinTop; h++) {
                BlockState finBlock;
                if (h == 1 && (i == 0 || i == finLength - 1 || random.nextFloat() < 0.45F)) {
                    finBlock = random.nextBoolean() ? vitreous : calcite;
                } else if (!isDiagonal && (i == 0 || i == finLength - 1) && h == localFinTop) {
                    // Razor-thin connected Mirage Glass Pane feathering on axis-aligned fin ends
                    finBlock = miragePane;
                } else {
                    finBlock = mirageGlass;
                }
                MirageBlossomTaigaCushionFeature.safeSetBlock(
                        level, centerChunk, cursor, gx, gy + h, gz, finBlock);
            }

            minPlacedX = Math.min(minPlacedX, gx - 1);
            maxPlacedX = Math.max(maxPlacedX, gx + 1);
            minPlacedZ = Math.min(minPlacedZ, gz - 1);
            maxPlacedZ = Math.max(maxPlacedZ, gz + 1);
            maxPlacedY = Math.max(maxPlacedY, gy + localFinTop + 1);
        }

        if (!isDiagonal) {
            MirageBlossomTaigaCushionFeature.connectGlassPanesInRegion(
                    level, centerChunk, minPlacedX, minPlacedY, minPlacedZ, maxPlacedX, maxPlacedY, maxPlacedZ);
        }

        return true;
    }
}
