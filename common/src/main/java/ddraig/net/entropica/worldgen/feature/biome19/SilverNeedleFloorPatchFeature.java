package ddraig.net.entropica.worldgen.feature.biome19;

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
 * Biome #19 Feature #10a: {@code Silver-Needle Carpet & Boreal Moss Floor Patch}.
 *
 * <p>Lays natural forest-floor drifts of pure woven {@code silver_needle_carpet},
 * {@code moss_carpet}, and {@code blue_frozen_moss_carpet} across {@code Moss Block},
 * {@code Coarse Dirt}, and {@code Podzol}.</p>
 */
public class SilverNeedleFloorPatchFeature extends Feature<NoneFeatureConfiguration> {

    public SilverNeedleFloorPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockState needleCarpet = Biome19FeatureHelper.silverNeedleCarpet();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState blueMossCarpet = Biome19FeatureHelper.blueFrozenMossCarpet();

        int placed = 0;
        for (int i = 0; i < 18; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            if (dx * dx + dz * dz > 18) {
                continue;
            }
            int wx = rawOrigin.getX() + dx;
            int wz = rawOrigin.getZ() + dz;
            int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, rawOrigin.getY(), wz, 2, 3);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            float roll = random.nextFloat();
            BlockState chosen = (roll < 0.65F) ? needleCarpet : ((roll < 0.85F) ? mossCarpet : blueMossCarpet);
            cursor.set(wx, gy + 1, wz);
            if (Biome19FeatureHelper.canWrite(level, centerChunk, wx, gy + 1, wz)
                    && (level.getBlockState(cursor).isAir() || level.getBlockState(cursor).is(Blocks.SNOW))
                    && chosen.canSurvive(level, cursor)) {
                level.setBlock(cursor, chosen, 2);
                placed++;
            }
        }

        return placed > 0;
    }
}
