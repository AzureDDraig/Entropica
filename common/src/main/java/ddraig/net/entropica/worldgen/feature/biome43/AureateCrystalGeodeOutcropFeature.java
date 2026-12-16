package ddraig.net.entropica.worldgen.feature.biome43;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #11: Split Overgrown-Stone &amp; Aureate Calcite Surface Sun-Geode Outcrop.
 */
public class AureateCrystalGeodeOutcropFeature extends Feature<NoneFeatureConfiguration> {

    public AureateCrystalGeodeOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos ground = Biome43FeatureHelper.findDryGround(level, context.origin(), 6);
        if (ground == null) {
            return false;
        }

        BlockState overgrown = Biome43FeatureHelper.resolve("overgrown_stone", Blocks.STONE).defaultBlockState();
        BlockState springStone = Biome43FeatureHelper.resolve("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = Biome43FeatureHelper.resolve("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState glowstone = Blocks.GLOWSTONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    double r = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (r > 3.1D) {
                        continue;
                    }
                    // Open cracked wedge facing south-east so the golden geode interior gleams in daylight!
                    if (dy >= 0 && dx >= 0 && dz >= 0 && (dx + dz >= 2)) {
                        if (r <= 2.3D) {
                            level.setBlock(ground.offset(dx, dy, dz), air, 2);
                        }
                        continue;
                    }
                    BlockPos p = ground.offset(dx, dy, dz);
                    if (r >= 2.35D) {
                        level.setBlock(p, random.nextBoolean() ? overgrown : springStone, 2);
                    } else if (r >= 1.45D) {
                        level.setBlock(p, random.nextInt(5) == 0 ? glowstone : calcite, 2);
                    } else {
                        level.setBlock(p, air, 2);
                    }
                }
            }
        }
        return true;
    }
}
