package ddraig.net.entropica.worldgen.feature.biome42;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #8: Fallen {@code Eclipse Ebony} nurse log draped in {@code Moss},
 * {@code Verdant Parasol Mushroom}, and {@code Phase-Snap Bellflower}.
 */
public class FallenHollowEclipseEbonyLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenHollowEclipseEbonyLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Biome42FeatureHelper.findDryGround(level, context.origin(), 5);
        if (base == null) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        Block ebonyLogBlock = Biome42FeatureHelper.resolve("eclipse_ebony_log", Blocks.DARK_OAK_LOG);
        BlockState logState = Biome42FeatureHelper.axis(ebonyLogBlock, axis);
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState parasol = Biome42FeatureHelper.resolve("verdant_parasol_mushroom", Blocks.BROWN_MUSHROOM).defaultBlockState();
        BlockState bellflower = Biome42FeatureHelper.resolve("phase_snap_bellflower", Blocks.CORNFLOWER).defaultBlockState();

        int len = 4 + random.nextInt(3);
        int placed = 0;
        for (int i = -len / 2; i <= len / 2; i++) {
            BlockPos p = alongX ? base.offset(i, 0, 0) : base.offset(0, 0, i);
            if (!Biome42FeatureHelper.isPrairieGround(level.getBlockState(p.below()))) {
                continue;
            }
            Biome42FeatureHelper.setIfAirOrReplaceable(level, p, i == 0 ? moss : logState);
            placed++;
            if (i == 0) {
                Biome42FeatureHelper.setFloraIfValid(level, p.above(), parasol);
            }
        }
        BlockPos flowerPos = Biome42FeatureHelper.findDryGround(level, base.offset(alongX ? 0 : 1, 0, alongX ? 1 : 0), 2);
        if (flowerPos != null) {
            Biome42FeatureHelper.setFloraIfValid(level, flowerPos, bellflower);
        }
        return placed >= 2;
    }
}
