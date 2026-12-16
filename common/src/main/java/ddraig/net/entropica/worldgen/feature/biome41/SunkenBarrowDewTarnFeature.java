package ddraig.net.entropica.worldgen.feature.biome41;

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
 * Biome #41 Feature #8: {@code Sunken Barrow-Moss Dew Tarn} ({@code entropica:barrow_heath_sunken_dew_tarn}).
 * Watertight moorland dew pool cradled in {@code Barrow Moss}, {@code Rotten Peat}, and {@code Tuff}
 * bank boulders (zero bricks, zero checkerboards).
 */
public class SunkenBarrowDewTarnFeature extends Feature<NoneFeatureConfiguration> {

    public SunkenBarrowDewTarnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int rimY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx, origin.getY(), cz, 6, 12);
        if (rimY == Integer.MIN_VALUE) {
            return false;
        }

        // Verify watertight level rim across 7x7 footprint so water never spills downhill
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 11) continue;
                int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx + dx, rimY, cz + dz, 2, 2);
                if (gY == Integer.MIN_VALUE || gY < rimY) {
                    return false;
                }
            }
        }

        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState peat = Biome41FeatureHelper.rottenPeat();
        BlockState moss = Biome41FeatureHelper.barrowMoss();
        BlockState turf = Biome41FeatureHelper.barrowHeathTurf();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState heather = Biome41FeatureHelper.cairnBellHeather();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int dSq = dx * dx + dz * dz;
                if (dSq > 11) continue;
                int x = cx + dx;
                int z = cz + dz;
                if (dSq <= 4) {
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY - 1, z), peat);
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY, z), water);
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY + 1, z), air);
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY + 2, z), air);
                } else {
                    BlockState bank = (dx >= 0 && dz >= 0) ? moss : turf;
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY - 1, z), peat);
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY, z), bank);
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY + 1, z), air);
                    if (dx == -2 && dz == -2) {
                        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(x, rimY + 1, z), tuff);
                    } else if (random.nextInt(3) == 0) {
                        Biome41FeatureHelper.tryPlaceDryFlora(level, center, cursor, x, rimY, z, heather);
                    }
                }
            }
        }
        return true;
    }
}
