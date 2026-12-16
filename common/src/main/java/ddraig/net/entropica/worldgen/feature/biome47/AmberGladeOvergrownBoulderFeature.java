package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #47 Feature #9: Mossy Overgrown Stone &amp; Calcite Boulder ({@code amber_glade_overgrown_boulder}).
 */
public class AmberGladeOvergrownBoulderFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeOvergrownBoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeOvergrownBoulderFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        int placed = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) {
                    continue;
                }
                int bgy = Biome47FeatureHelper.findGroundY(level, center, cursor, origin.getX() + dx, gy, origin.getZ() + dz);
                if (bgy == Integer.MIN_VALUE || Math.abs(bgy - gy) > 1) {
                    continue;
                }
                BlockState rock = (dx == 0 && dz == 0)
                        ? Biome47FeatureHelper.overgrownStone()
                        : (random.nextBoolean() ? Biome47FeatureHelper.overgrownAureateCalcite() : Biome47FeatureHelper.overgrownStone());
                if (Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(origin.getX() + dx, bgy + 1, origin.getZ() + dz), rock)) {
                    placed++;
                }
            }
        }
        if (placed > 0 && level.getBlockState(new BlockPos(origin.getX(), gy + 2, origin.getZ())).isAir()) {
            Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(origin.getX(), gy + 2, origin.getZ()),
                    Biome47FeatureHelper.overgrownStoneSlab());
        }
        return placed > 0;
    }
}
