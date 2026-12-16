package ddraig.net.entropica.worldgen.feature.biome42;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #11: Split prairie geode pocket of {@code Tuff}, {@code Calcite}, {@code Void Stone},
 * {@code Void Crystal Block}, and upward {@code Void Crystal Cluster}.
 */
public class SplitVoidCrystalPrairieOutcropFeature extends Feature<NoneFeatureConfiguration> {

    public SplitVoidCrystalPrairieOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos base = Biome42FeatureHelper.findDryGround(level, context.origin(), 5);
        if (base == null || base.getY() + 6 >= level.getMaxY()) {
            return false;
        }

        BlockState voidStone = Biome42FeatureHelper.resolve("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState voidCrystal = Biome42FeatureHelper.resolve("void_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
        BlockState cluster = Biome42FeatureHelper.resolve("void_crystal_cluster", Blocks.AMETHYST_CLUSTER).defaultBlockState();
        if (cluster.hasProperty(BlockStateProperties.FACING)) {
            cluster = cluster.setValue(BlockStateProperties.FACING, Direction.UP);
        }
        if (cluster.hasProperty(BlockStateProperties.WATERLOGGED)) {
            cluster = cluster.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > 5) {
                    continue;
                }
                level.setBlock(base.offset(dx, -1, dz), d2 <= 1 ? calcite : tuff, 2);
                if (d2 == 0) {
                    Biome42FeatureHelper.setIfAirOrReplaceable(level, base, voidCrystal);
                    Biome42FeatureHelper.setIfAirOrReplaceable(level, base.above(), cluster);
                } else if (d2 <= 2 && (dx >= 0 || dz <= 0)) {
                    Biome42FeatureHelper.setIfAirOrReplaceable(level, base.offset(dx, 0, dz), calcite);
                    if (dx == 1 && dz == -1) {
                        Biome42FeatureHelper.setIfAirOrReplaceable(level, base.offset(dx, 1, dz), voidStone);
                    }
                } else if (d2 >= 4) {
                    Biome42FeatureHelper.setIfAirOrReplaceable(level, base.offset(dx, 0, dz), tuff);
                }
            }
        }
        return true;
    }
}
