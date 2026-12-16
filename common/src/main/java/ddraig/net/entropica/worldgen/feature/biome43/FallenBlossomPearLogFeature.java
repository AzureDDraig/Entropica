package ddraig.net.entropica.worldgen.feature.biome43;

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
 * Feature #7: Moss-draped Fallen Aureate Blossom-Pear Nurse Log sprouting Sun-Chalice Lilies.
 */
public class FallenBlossomPearLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenBlossomPearLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos ground = Biome43FeatureHelper.findDryGround(level, context.origin(), 5);
        if (ground == null) {
            return false;
        }

        Block pearLogBlk = Biome43FeatureHelper.resolve("aureate_pear_log", Blocks.OAK_LOG);
        boolean alongX = random.nextBoolean();
        BlockState logAxis = Biome43FeatureHelper.axis(pearLogBlk, alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState stumpLog = Biome43FeatureHelper.axis(pearLogBlk, Direction.Axis.Y);
        BlockState leaves = Biome43FeatureHelper.persistentLeaves(Biome43FeatureHelper.resolve("aureate_pear_leaves", Blocks.AZALEA_LEAVES));
        BlockState moss = Biome43FeatureHelper.resolve("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState lily = Biome43FeatureHelper.resolve("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();

        // Rooted stump + 1-block gap + 4-6 block fallen trunk
        level.setBlock(ground, stumpLog, 2);
        Biome43FeatureHelper.setIfAirOrReplaceable(level, ground.above(), moss);

        int len = 4 + random.nextInt(3);
        for (int i = 2; i < 2 + len; i++) {
            BlockPos seg = alongX ? ground.offset(i, 0, 0) : ground.offset(0, 0, i);
            BlockPos segGround = Biome43FeatureHelper.findDryGround(level, seg, 2);
            if (segGround == null) {
                continue;
            }
            level.setBlock(segGround, logAxis, 2);
            if (i % 2 == 0) {
                BlockPos flank = Biome43FeatureHelper.findDryGround(level, alongX ? segGround.south() : segGround.west(), 2);
                if (flank != null) {
                    Biome43FeatureHelper.setFloraIfValid(level, flank, lily);
                }
            } else if (random.nextBoolean()) {
                BlockPos side = alongX ? segGround.north() : segGround.east();
                Biome43FeatureHelper.setIfAirOrReplaceable(level, side, leaves);
            }
        }
        return true;
    }
}
