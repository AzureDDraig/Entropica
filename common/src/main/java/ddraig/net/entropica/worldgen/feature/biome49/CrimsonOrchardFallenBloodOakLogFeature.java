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
 * Biome #49 Feature #7: Fallen Blood-Root Iron-Oak Nurse Log ({@code crimson_orchard_fallen_blood_oak_log}).
 */
public class CrimsonOrchardFallenBloodOakLogFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardFallenBloodOakLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardFallenBloodOakLogFeature() {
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
        int len = 4 + random.nextInt(3);
        int baseG = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (baseG == Integer.MIN_VALUE) {
            return false;
        }

        BlockPos[] positions = new BlockPos[len];
        for (int i = 0; i < len; i++) {
            int wx = origin.getX() + dir.getStepX() * i;
            int wz = origin.getZ() + dir.getStepZ() * i;
            int gy = Biome49FeatureHelper.findOrchardGroundY(level, center, cursor, wx, baseG, wz);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseG) > 1) {
                return false;
            }
            positions[i] = new BlockPos(wx, gy + 1, wz);
        }

        BlockState log = Biome49FeatureHelper.bloodRootIronOakLog(dir.getAxis());
        BlockState algae = Biome49FeatureHelper.redAlgae(false);
        Direction sideDir = dir.getClockWise();

        for (int i = 0; i < len; i++) {
            BlockPos lp = positions[i];
            Biome49FeatureHelper.setBlockSafe(level, center, lp, log);
            if (random.nextInt(3) == 0 && level.getBlockState(lp.above()).isAir() && algae.canSurvive(level, lp.above())) {
                Biome49FeatureHelper.setBlockSafe(level, center, lp.above(), algae);
            }
            if (i == len / 2) {
                BlockPos shelfPos = lp.relative(sideDir);
                BlockState shelf = Biome49FeatureHelper.sanguineFungalShelfCap(sideDir);
                if (level.getBlockState(shelfPos).isAir() && shelf.canSurvive(level, shelfPos)) {
                    Biome49FeatureHelper.setBlockSafe(level, center, shelfPos, shelf);
                }
            }
        }
        return true;
    }
}
