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
 * Feature #5: Steppedleaning pure-cube {@code Void Stone}, {@code Fissured Void-Rock}, &amp;
 * {@code Moss} prairie menhir crowned with a glowing {@code Void Crystal}.
 */
public class TiltedVoidRootMenhirFeature extends Feature<NoneFeatureConfiguration> {

    public TiltedVoidRootMenhirFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Biome42FeatureHelper.findDryGround(level, context.origin(), 6);
        if (base == null || base.getY() + 9 >= level.getMaxY()) {
            return false;
        }

        BlockState voidStone = Biome42FeatureHelper.resolve("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoid = Biome42FeatureHelper.resolve("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState voidCrystal = Biome42FeatureHelper.resolve("void_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState bellflower = Biome42FeatureHelper.resolve("phase_snap_bellflower", Blocks.CORNFLOWER).defaultBlockState();

        int leanX = random.nextBoolean() ? 1 : -1;
        int height = 5 + random.nextInt(3);

        level.setBlock(base.below(), voidStone, 2);
        level.setBlock(base.offset(-leanX, 0, 0), moss, 2);
        level.setBlock(base.offset(0, 0, 1), voidStone, 2);

        for (int y = 0; y < height; y++) {
            int ox = (y >= height / 2) ? leanX : 0;
            BlockPos p = base.offset(ox, y, 0);
            BlockState st = (y == height - 1) ? voidCrystal : (y == 2 ? fissuredVoid : voidStone);
            Biome42FeatureHelper.setIfAirOrReplaceable(level, p, st);
            if (y == 1) {
                Biome42FeatureHelper.setIfAirOrReplaceable(level, p.north(), moss);
            }
        }
        if (bellflower.canSurvive(level, base.offset(-leanX, 1, 0))) {
            Biome42FeatureHelper.setIfAirOrReplaceable(level, base.offset(-leanX, 1, 0), bellflower);
        }
        return true;
    }
}
