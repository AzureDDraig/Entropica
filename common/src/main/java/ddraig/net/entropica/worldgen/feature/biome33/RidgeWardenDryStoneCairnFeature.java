package ddraig.net.entropica.worldgen.feature.biome33;

import com.mojang.serialization.Codec;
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
 * Biome #33 Feature #11: Ridge Warden Dry-Stone Cairn ({@code blood_stone_ridges_dry_stone_cairn}).
 * Unmortared stack of full-cube Sanguine Stone, Calcite, Aegis-Plated Stone, and a glowing Aegis Quartz capstone
 * (0 bricks, 0 fences, 0 walls, 0 lanterns!).
 */
public class RidgeWardenDryStoneCairnFeature extends Feature<NoneFeatureConfiguration> {

    public RidgeWardenDryStoneCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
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
        int baseGy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState aegis = BloodStoneFeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aegisQuartz = BloodStoneFeatureHelper.aegisQuartzBlock();
        BlockState moss = BloodStoneFeatureHelper.crimsonRidgeMoss();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) continue;
                int x = ox + dx;
                int z = oz + dz;
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 2, 3);
                if (gy == Integer.MIN_VALUE) continue;
                BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, sStone, moss, 3);
                BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, baseGy + 1, z,
                        (dx == 0 && dz == 0) ? aegis : (random.nextBoolean() ? sStone : calcite));
            }
        }

        int h = 4 + random.nextInt(2);
        BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + 2, oz, calcite);
        BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + 3, oz, sStone);
        if (h >= 5) {
            BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + 4, oz, aegis);
        }
        BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + h, oz, aegisQuartz);
        BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + h + 1, oz,
                BloodStoneFeatureHelper.aegisQuartzCluster(Direction.UP));
        return true;
    }
}
