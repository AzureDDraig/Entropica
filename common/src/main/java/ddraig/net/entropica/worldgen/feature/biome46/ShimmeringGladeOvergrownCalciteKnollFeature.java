package ddraig.net.entropica.worldgen.feature.biome46;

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
 * Biome #46 Feature #9: Overgrown Aureate Calcite Knoll ({@code shimmering_glade_calcite_knoll}).
 *
 * <p>Rounded walkable glade knoll sculpted strictly from {@code entropica:overgrown_aureate_calcite}
 * ({@code + overgrown_aureate_calcite_slab}), {@code entropica:overgrown_stone}
 * ({@code + overgrown_stone_slab}), and {@code entropica:vitae_moss} ({@code + vitae_moss_slab})
 * over a solid {@link Blocks#CALCITE} / {@link Blocks#STONE} core ({@code 0} bricks, {@code 0} tiles,
 * {@code 0} stairs, {@code 0} fences).
 */
public class ShimmeringGladeOvergrownCalciteKnollFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeOvergrownCalciteKnollFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeOvergrownCalciteKnollFeature() {
        super(NoneFeatureConfiguration.CODEC);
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int baseY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState calciteCore = Blocks.CALCITE.defaultBlockState();
        BlockState stoneCore = Blocks.STONE.defaultBlockState();
        BlockState aureateCalcite = Biome46FeatureHelper.overgrownAureateCalcite();
        BlockState aureateCalciteSlab = Biome46FeatureHelper.overgrownAureateCalciteSlab();
        BlockState overgrown = Biome46FeatureHelper.overgrownStone();
        BlockState overgrownSlab = Biome46FeatureHelper.overgrownStoneSlab();
        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();
        BlockState vitaeMossSlab = Biome46FeatureHelper.vitaeMossSlab();

        double rx = 2.45D + random.nextDouble() * 0.80D; // 2.45 .. 3.25
        double rz = 2.45D + random.nextDouble() * 0.80D;
        int spanX = (int) Math.ceil(rx);
        int spanZ = (int) Math.ceil(rz);

        int placedBlocks = 0;

        for (int dx = -spanX; dx <= spanX; dx++) {
            for (int dz = -spanZ; dz <= spanZ; dz++) {
                double norm = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz);
                if (norm > 1.0D) {
                    continue;
                }
                int px = ox + dx;
                int pz = oz + dz;
                int localG = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, px, baseY, pz, 2, 3);
                if (localG == Integer.MIN_VALUE || Math.abs(localG - baseY) > 2) {
                    continue;
                }

                int paletteRoll = random.nextInt(10);
                BlockState fullCap;
                BlockState slabLedge;
                BlockState coreMat;
                if (paletteRoll < 5) {
                    fullCap = aureateCalcite;
                    slabLedge = aureateCalciteSlab;
                    coreMat = calciteCore;
                } else if (paletteRoll < 8) {
                    fullCap = vitaeMoss;
                    slabLedge = vitaeMossSlab;
                    coreMat = stoneCore;
                } else {
                    fullCap = overgrown;
                    slabLedge = overgrownSlab;
                    coreMat = stoneCore;
                }

                if (norm <= 0.30D) {
                    // Rounded central knoll crown: full cube at max(localG, baseY) + 1 with optional natural slab cap
                    int topCubeY = Math.max(localG, baseY) + 1;
                    Biome46FeatureHelper.fillFoundationDown(level, center, cursor, px, topCubeY, pz, coreMat, fullCap, 4);
                    if ((dx == 0 && dz == 0) || random.nextInt(3) == 0) {
                        Biome46FeatureHelper.safeSetSoft(level, center, cursor, px, topCubeY + 1, pz, slabLedge);
                    } else if (random.nextInt(3) == 0) {
                        Biome46FeatureHelper.tryPlaceGladeFlora(
                                level, center, cursor, px, topCubeY + 1, pz, Biome46FeatureHelper.sunDewClover());
                    }
                    placedBlocks++;
                } else if (norm <= 0.62D) {
                    // Mid shoulder: full cube step or gentle half-slab ledge
                    if (norm <= 0.45D && random.nextBoolean()) {
                        Biome46FeatureHelper.fillFoundationDown(level, center, cursor, px, localG + 1, pz, coreMat, fullCap, 3);
                    } else {
                        Biome46FeatureHelper.fillFoundationDown(level, center, cursor, px, localG, pz, coreMat, fullCap, 3);
                        Biome46FeatureHelper.safeSetSoft(level, center, cursor, px, localG + 1, pz, slabLedge);
                    }
                    placedBlocks++;
                } else {
                    // Outer sunlit calcite & moss skirt blending seamlessly into the glade turf
                    Biome46FeatureHelper.fillFoundationDown(level, center, cursor, px, localG, pz, coreMat, fullCap, 2);
                    if (norm <= 0.80D && random.nextInt(3) == 0) {
                        Biome46FeatureHelper.safeSetSoft(level, center, cursor, px, localG + 1, pz, slabLedge);
                    }
                    placedBlocks++;
                }
            }
        }

        return placedBlocks > 0;
    }
}
