package ddraig.net.entropica.worldgen.feature.biome42;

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
 * Feature #6: Cluster of {@code 2–3} small levitating {@code Void Stone}, {@code Tuff}, &amp;
 * {@code Moss} erratic boulders hovering {@code 2–5} blocks above the grassland.
 */
public class HoveringErraticBoulderClusterFeature extends Feature<NoneFeatureConfiguration> {

    public HoveringErraticBoulderClusterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Biome42FeatureHelper.findDryGround(level, context.origin(), 6);
        if (base == null || base.getY() + 8 >= level.getMaxY()) {
            return false;
        }

        BlockState voidStone = Biome42FeatureHelper.resolve("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoid = Biome42FeatureHelper.resolve("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState cloverTurf = Biome42FeatureHelper.resolve("null_clover_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();

        int count = 2 + random.nextInt(2);
        for (int i = 0; i < count; i++) {
            int ox = (i == 0) ? 0 : (random.nextInt(5) - 2);
            int oz = (i == 0) ? 0 : (random.nextInt(5) - 2);
            int oy = 2 + i + random.nextInt(3);
            BlockPos c = base.offset(ox, oy, oz);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, c, i == 0 ? fissuredVoid : voidStone);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, c.east(), tuff);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, c.above(), cloverTurf);
        }
        level.setBlock(base.below(), voidStone, 2);
        return true;
    }
}
