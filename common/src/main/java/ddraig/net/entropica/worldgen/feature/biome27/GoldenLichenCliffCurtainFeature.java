package ddraig.net.entropica.worldgen.feature.biome27;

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
 * Biome #27 Natural Feature #8: Golden Lichen Cliff Curtain ({@code luminous_crags_golden_lichen_cliff_curtain}).
 * Cascading curtains of glowing {@code Golden Lichen}, {@code Glow Lichen}, and warm {@code Aureate Calcite}
 * pockets illuminating sheer crag walls across mountain passes.
 */
public class GoldenLichenCliffCurtainFeature extends Feature<NoneFeatureConfiguration> {

    public GoldenLichenCliffCurtainFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int oy = origin.getY();
        int oz = origin.getZ();

        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();

        int placed = 0;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx * dx + dz * dz > 18) {
                    continue;
                }
                int x = ox + dx;
                int z = oz + dz;
                if (!Biome27FeatureHelper.isWithinWriteWindow(centerChunk, x, z)) {
                    continue;
                }

                for (int dy = -6; dy <= 6; dy++) {
                    int y = oy + dy;
                    if (y <= level.getMinY() + 6 || y >= level.getMaxY() - 6) {
                        continue;
                    }
                    cursor.set(x, y, z);
                    if (!level.getBlockState(cursor).isAir()) {
                        continue;
                    }

                    for (Direction wallDir : Direction.Plane.HORIZONTAL) {
                        int wx = x + wallDir.getStepX();
                        int wz = z + wallDir.getStepZ();
                        if (!Biome27FeatureHelper.isWithinWriteWindow(centerChunk, wx, wz)) {
                            continue;
                        }
                        cursor.set(wx, y, wz);
                        BlockState wallState = level.getBlockState(cursor);
                        if (!Biome27FeatureHelper.isNaturalCragGround(wallState)) {
                            continue;
                        }

                        // Embed warm Aureate Calcite / Calcite pockets right behind the lichen curtain
                        if (random.nextFloat() < 0.32F) {
                            Biome27FeatureHelper.safeSetBlock(
                                    level, centerChunk, cursor, wx, y, wz,
                                    random.nextFloat() < 0.72F ? aureate : calcite);
                        }

                        if (random.nextFloat() < 0.56F) {
                            boolean golden = random.nextFloat() < 0.80F;
                            if (Biome27FeatureHelper.tryAttachLichen(
                                    level, centerChunk, cursor, x, y, z, wallDir, golden)) {
                                placed++;
                            }
                        }
                    }
                }
            }
        }

        return placed >= 4;
    }
}
