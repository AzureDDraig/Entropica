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
 * Feature #9: Organic pure-cube {@code Void Stone}, {@code Fissured Void-Rock}, &amp;
 * {@code Singularity Clover-Turf} natural prairie arch.
 */
public class NaturalVoidStoneRootArchFeature extends Feature<NoneFeatureConfiguration> {

    public NaturalVoidStoneRootArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Biome42FeatureHelper.findDryGround(level, context.origin(), 5);
        if (base == null || base.getY() + 8 >= level.getMaxY()) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        BlockState voidStone = Biome42FeatureHelper.resolve("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoid = Biome42FeatureHelper.resolve("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState cloverTurf = Biome42FeatureHelper.resolve("null_clover_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();

        for (int s : new int[]{-3, 3}) {
            BlockPos foot = alongX ? base.offset(s, 0, 0) : base.offset(0, 0, s);
            level.setBlock(foot.below(), voidStone, 2);
            for (int y = 0; y <= 3; y++) {
                Biome42FeatureHelper.setIfAirOrReplaceable(level, foot.above(y), y == 2 ? fissuredVoid : voidStone);
            }
        }
        for (int s : new int[]{-2, 2}) {
            BlockPos shoulder = alongX ? base.offset(s, 3, 0) : base.offset(0, 3, s);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, shoulder, voidStone);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, shoulder.above(), moss);
        }
        for (int s = -1; s <= 1; s++) {
            BlockPos span = alongX ? base.offset(s, 4, 0) : base.offset(0, 4, s);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, span, s == 0 ? fissuredVoid : voidStone);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, span.above(), cloverTurf);
        }
        return true;
    }
}
