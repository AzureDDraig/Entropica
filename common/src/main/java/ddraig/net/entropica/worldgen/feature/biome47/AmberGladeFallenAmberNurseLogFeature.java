package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #47 Feature #5: Moss-Dusted Fallen Amber-Wood Nurse-Log ({@code amber_glade_fallen_amber_nurse_log}).
 */
public class AmberGladeFallenAmberNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeFallenAmberNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeFallenAmberNurseLogFeature() {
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
        int len = 3 + random.nextInt(3);
        int baseG = Biome47FeatureHelper.findGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (baseG == Integer.MIN_VALUE) {
            return false;
        }

        int placed = 0;
        for (int i = 0; i < len; i++) {
            int lx = origin.getX() + dir.getStepX() * i;
            int lz = origin.getZ() + dir.getStepZ() * i;
            int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, lx, baseG, lz);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseG) > 1) {
                break;
            }
            BlockPos logPos = new BlockPos(lx, gy + 1, lz);
            if (Biome47FeatureHelper.setBlockSafe(level, center, logPos, Biome47FeatureHelper.amberLog(dir.getAxis()))) {
                placed++;
                if (random.nextInt(3) == 0 && level.getBlockState(logPos.above()).isAir()) {
                    Biome47FeatureHelper.setBlockSafe(level, center, logPos.above(), Biome47FeatureHelper.vitaeMossSlab());
                }
                Direction flank = random.nextBoolean() ? dir.getClockWise() : dir.getCounterClockWise();
                int fx = lx + flank.getStepX();
                int fz = lz + flank.getStepZ();
                int fgy = Biome47FeatureHelper.findGroundY(level, center, cursor, fx, gy, fz);
                if (fgy != Integer.MIN_VALUE && random.nextBoolean()) {
                    Biome47FeatureHelper.tryPlaceGladePlant(level, center, new BlockPos(fx, fgy + 1, fz),
                            random.nextBoolean() ? Biome47FeatureHelper.amberTearOrchid() : Biome47FeatureHelper.meadowButterBell());
                }
            }
        }
        return placed >= 2;
    }
}
