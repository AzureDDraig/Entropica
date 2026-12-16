package ddraig.net.entropica.worldgen.feature.biome42;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #10: Unlit shepherd trail waymarker cairn of {@code Void Stone}, {@code Tuff},
 * {@code Moss}, and a single {@code Void Crystal} cap.
 */
public class PrairieWaymarkerCairnFeature extends Feature<NoneFeatureConfiguration> {

    public PrairieWaymarkerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();

        level.setBlock(base.below(), voidStone, 2);
        Biome42FeatureHelper.setIfAirOrReplaceable(level, base, voidStone);
        Biome42FeatureHelper.setIfAirOrReplaceable(level, base.north(), tuff);
        Biome42FeatureHelper.setIfAirOrReplaceable(level, base.east(), moss);
        Biome42FeatureHelper.setIfAirOrReplaceable(level, base.above(1), tuff);
        Biome42FeatureHelper.setIfAirOrReplaceable(level, base.above(2), voidStone);
        Biome42FeatureHelper.setIfAirOrReplaceable(level, base.above(3), voidCrystal);
        return true;
    }
}
