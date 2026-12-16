package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #47 Feature #4: Watertight Unfrozen Thermal Amber Spring Pool ({@code amber_glade_thermal_spring_pool}).
 * Regular clear {@link Blocks#WATER} only, rimmed in {@code Vitae Spring Stone}, {@code Overgrown Stone},
 * and {@code Vitae Moss}, dotted with floating {@code Mist-Veil Marshmallows} and {@code Amber Nectar Blossoms}.
 */
public class AmberGladeThermalSpringPoolFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeThermalSpringPoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeThermalSpringPoolFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int rimY = Biome47FeatureHelper.findGroundY(level, center, cursor, ox, origin.getY(), oz);
        if (rimY == Integer.MIN_VALUE || rimY < 61) {
            return false;
        }

        // Verify level basin so water is 100% watertight on all sides
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, ox + dx, rimY, oz + dz);
                if (gy == Integer.MIN_VALUE || gy < rimY || gy > rimY + 1) {
                    return false;
                }
            }
        }

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 10) {
                    continue;
                }
                BlockPos rimPos = new BlockPos(ox + dx, rimY, oz + dz);
                BlockPos floorPos = rimPos.below();
                if (distSq <= 4) {
                    Biome47FeatureHelper.setBlockSafe(level, center, floorPos, Biome47FeatureHelper.vitaeSpringStone());
                    Biome47FeatureHelper.setBlockSafe(level, center, rimPos, Blocks.WATER.defaultBlockState());
                    Biome47FeatureHelper.setBlockSafe(level, center, rimPos.above(), Blocks.AIR.defaultBlockState());
                    if (random.nextInt(100) < 35) {
                        BlockState pad = Biome47FeatureHelper.mistVeilMarshmallow();
                        if (pad.canSurvive(level, rimPos.above())) {
                            Biome47FeatureHelper.setBlockSafe(level, center, rimPos.above(), pad);
                        }
                    }
                } else {
                    BlockState bank = switch (random.nextInt(4)) {
                        case 0 -> Biome47FeatureHelper.overgrownStone();
                        case 1 -> Biome47FeatureHelper.vitaeMoss();
                        default -> Biome47FeatureHelper.vitaeSpringStone();
                    };
                    Biome47FeatureHelper.setBlockSafe(level, center, floorPos, Biome47FeatureHelper.vitaeSpringStone());
                    Biome47FeatureHelper.setBlockSafe(level, center, rimPos, bank);
                    Biome47FeatureHelper.setBlockSafe(level, center, rimPos.above(), Blocks.AIR.defaultBlockState());
                    if (random.nextInt(100) < 28) {
                        BlockState bloom = random.nextBoolean()
                                ? Biome47FeatureHelper.amberNectarBlossom()
                                : Biome47FeatureHelper.amberTearOrchid();
                        Biome47FeatureHelper.tryPlaceGladePlant(level, center, rimPos.above(), bloom);
                    }
                }
            }
        }
        return true;
    }
}
