package ddraig.net.entropica.worldgen.feature.biome49;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #49 Feature #9: Sanguine Stone &amp; Iron-Oak Root Arch ({@code crimson_orchard_sanguine_root_arch}).
 */
public class CrimsonOrchardSanguineRootArchFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardSanguineRootArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardSanguineRootArchFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int lx = origin.getX() - dir.getStepX() * 2;
        int lz = origin.getZ() - dir.getStepZ() * 2;
        int rx = origin.getX() + dir.getStepX() * 2;
        int rz = origin.getZ() + dir.getStepZ() * 2;

        int gl = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, lx, origin.getY(), lz);
        int gr = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, rx, origin.getY(), rz);
        if (gl == Integer.MIN_VALUE || gr == Integer.MIN_VALUE || Math.abs(gl - gr) > 2) {
            return false;
        }

        int archTop = Math.max(gl, gr) + 3;
        BlockState stone = Biome49FeatureHelper.sanguineStone();
        BlockState wood = Biome49FeatureHelper.bloodRootIronOakWood(dir.getAxis());
        BlockState algae = Biome49FeatureHelper.redAlgae(false);

        for (int y = gl; y <= archTop - 1; y++) {
            Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(lx, y, lz), stone);
        }
        for (int y = gr; y <= archTop - 1; y++) {
            Biome49FeatureHelper.setBlockSafe(level, center, new BlockPos(rx, y, rz), stone);
        }
        for (int s = -1; s <= 1; s++) {
            BlockPos spanPos = new BlockPos(origin.getX() + dir.getStepX() * s, archTop, origin.getZ() + dir.getStepZ() * s);
            Biome49FeatureHelper.setBlockSafe(level, center, spanPos, s == 0 ? wood : stone);
            if (level.getBlockState(spanPos.above()).isAir() && algae.canSurvive(level, spanPos.above())) {
                Biome49FeatureHelper.setBlockSafe(level, center, spanPos.above(), algae);
            }
        }
        return true;
    }
}
