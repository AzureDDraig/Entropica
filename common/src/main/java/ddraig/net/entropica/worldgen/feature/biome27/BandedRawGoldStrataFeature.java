package ddraig.net.entropica.worldgen.feature.biome27;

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
 * Biome #27 Natural Feature #2: Banded Aureate Calcite Strata ({@code luminous_crags_banded_raw_gold_strata}).
 * Natural diagonal geological strata of {@code Aureate Calcite} and {@code Calcite} slicing across exposed
 * crag cliffs and ridges — strictly 0 bricks, 0 {@code gold_block}, 0 {@code raw_gold_block}, and 0 surface
 * {@code gold_ore} so mountain cliffs do not flood progression with free gold!
 */
public class BandedRawGoldStrataFeature extends Feature<NoneFeatureConfiguration> {

    public BandedRawGoldStrataFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome27FeatureHelper.findGroundYNear(
                level, centerChunk, cursor, origin.getX(), origin.getY(), origin.getZ(), 10, 12);
        if (gy == Integer.MIN_VALUE || gy < 112) {
            return false;
        }

        double angle = random.nextDouble() * Math.PI * 2.0D;
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);
        double dipSlope = 0.35D + random.nextDouble() * 0.35D;
        int halfLength = 5 + random.nextInt(4); // 5..8 blocks either way

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();

        int placed = 0;
        for (int s = -halfLength; s <= halfLength; s++) {
            for (int w = -1; w <= 1; w++) {
                int x = Mth.floor(origin.getX() + dirX * s - dirZ * w);
                int z = Mth.floor(origin.getZ() + dirZ * s + dirX * w);
                if (!Biome27FeatureHelper.isWithinWriteWindow(centerChunk, x, z)) {
                    continue;
                }

                int centerY = Mth.floor(gy + s * dipSlope);
                for (int dy = -2; dy <= 2; dy++) {
                    int y = centerY + dy;
                    if (y <= level.getMinY() + 4 || y >= level.getMaxY() - 4) {
                        continue;
                    }
                    cursor.set(x, y, z);
                    BlockState existing = level.getBlockState(cursor);
                    if (!Biome27FeatureHelper.isNaturalCragGround(existing)) {
                        continue;
                    }

                    // Core seam (dy == 0, w == 0): Aureate Calcite (0 surface Gold Ore!)
                    // Inner sheath (|dy| <= 1, |w| <= 1): Aureate Calcite & Calcite
                    // Outer sheath: Calcite
                    BlockState replacement;
                    if (dy == 0 && w == 0) {
                        replacement = aureate;
                    } else if (Math.abs(dy) <= 1 && Math.abs(w) <= 1) {
                        replacement = random.nextFloat() < 0.65F ? aureate : calcite;
                    } else {
                        replacement = calcite;
                    }

                    Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, y, z, replacement);
                    placed++;
                }
            }
        }

        return placed >= 12;
    }
}
