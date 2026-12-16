package ddraig.net.entropica.worldgen.feature.biome24;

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
 * Biome #24 Feature 12: {@code lightning_peak_conductive_flora_mosaic}
 * Sparse high-altitude conductive alpine flora patches ({@code Shielding Bramble},
 * {@code Zephyr Glass-Grass}, {@code Aegis-Spire Orchid}, {@code Static Spear-Grass},
 * and {@code Dead Bush}) rooted in dry {@code Coarse Dirt} pockets on rocky crags.
 */
public class ConductivePeakFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public ConductivePeakFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 62 || rawOrigin.getY() >= level.getMaxY() - 5) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 3, centerChunk.getMaxBlockX() - 3);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 3, centerChunk.getMaxBlockZ() - 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, centerGy, cz, 6)) {
            return false;
        }

        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState bramble = Biome24FeatureHelper.shieldingBramble();
        BlockState glassGrass = Biome24FeatureHelper.zephyrGlassGrass();
        BlockState spireOrchid = Biome24FeatureHelper.aegisSpireOrchid();
        BlockState spearGrass = Biome24FeatureHelper.staticSpearGrass();
        BlockState deadBush = Blocks.DEAD_BUSH.defaultBlockState();

        int placed = 0;
        for (int i = 0; i < 4; i++) {
            int px = cx + random.nextInt(5) - 2;
            int pz = cz + random.nextInt(5) - 2;
            int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, px, centerGy, pz, 2, 2);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            // Ensure suitable soil pocket for flower-like blocks without overwriting exposed copper veins
            cursor.set(px, gy, pz);
            BlockState below = level.getBlockState(cursor);
            boolean isCopperVein = below.is(Blocks.COPPER_ORE)
                    || below.is(Blocks.RAW_COPPER_BLOCK)
                    || below.is(Blocks.EXPOSED_COPPER)
                    || below.is(Blocks.WEATHERED_COPPER)
                    || below.is(Blocks.OXIDIZED_COPPER);
            if (!isCopperVein) {
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, px, gy, pz, coarseDirt);
            }

            int roll = random.nextInt(5);
            BlockState flora = switch (roll) {
                case 0 -> bramble;
                case 1 -> glassGrass;
                case 2 -> spireOrchid;
                case 3 -> spearGrass;
                default -> deadBush;
            };
            if (Biome24FeatureHelper.tryPlacePeakFloraDirect(level, centerChunk, cursor, px, gy + 1, pz, flora)) {
                placed++;
            }
        }
        return placed > 0;
    }
}
