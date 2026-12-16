package ddraig.net.entropica.worldgen.feature.biome42;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #7: Watertight sunken {@code Void Stone} &amp; {@code Moss} prairie spring tarn
 * cradling clear spring water with a central {@code Null-U} essence core and {@code Phase-Snap Bellflowers}.
 */
public class SunkenNullDewPrairieTarnFeature extends Feature<NoneFeatureConfiguration> {

    public SunkenNullDewPrairieTarnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Biome42FeatureHelper.findDryGround(level, context.origin(), 5);
        if (base == null || base.getY() <= level.getMinY() + 4) {
            return false;
        }
        BlockPos surfaceY = base.below();

        // Ensure 3x3 rim stays solid so water never spills out on steep slopes!
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (!Biome42FeatureHelper.isPrairieGround(level.getBlockState(surfaceY.offset(dx, 0, dz)))) {
                    return false;
                }
            }
        }

        BlockState voidStone = Biome42FeatureHelper.resolve("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoid = Biome42FeatureHelper.resolve("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState cloverTurf = Biome42FeatureHelper.resolve("null_clover_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState bellflower = Biome42FeatureHelper.resolve("phase_snap_bellflower", Blocks.CORNFLOWER).defaultBlockState();
        Block essenceFluid = Biome42FeatureHelper.resolve("diluted_essence_fluid_block", Blocks.WATER);

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > 10) {
                    continue;
                }
                if (d2 <= 4) {
                    level.setBlock(surfaceY.offset(dx, -1, dz), d2 == 0 ? fissuredVoid : voidStone, 2);
                    BlockPos wp = surfaceY.offset(dx, 0, dz);
                    if (dx == 0 && dz == 0) {
                        level.setBlock(wp, essenceFluid.defaultBlockState(), 2);
                        if (level.getBlockEntity(wp) instanceof DilutedEssenceFluidBlockEntity be) {
                            be.setEssenceType(EssenceType.NULL_U);
                            be.addCharge(32);
                        }
                    } else {
                        level.setBlock(wp, water, 2);
                    }
                    level.setBlock(surfaceY.offset(dx, 1, dz), Blocks.AIR.defaultBlockState(), 2);
                } else {
                    level.setBlock(surfaceY.offset(dx, -1, dz), voidStone, 2);
                    level.setBlock(surfaceY.offset(dx, 0, dz), ((dx + dz + random.nextInt(2)) & 1) == 0 ? moss : cloverTurf, 2);
                }
            }
        }
        Biome42FeatureHelper.setFloraIfValid(level, surfaceY.offset(2, 1, 1), bellflower);
        Biome42FeatureHelper.setFloraIfValid(level, surfaceY.offset(-2, 1, -1), bellflower);
        return true;
    }
}
