package ddraig.net.entropica.worldgen.feature.biome33;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #33 Feature #6: Sanguine Meltwater Tarn &amp; Lily Pool ({@code blood_stone_ridges_meltwater_tarn}).
 * Sealed mountain rock basin of wine-red water rimmed by full-cube Sanguine Stone, Calcite &amp; Red Clay Sand,
 * floating remade Sanguine Lilies + stalked Tall Sanguine Lilies (0 sedge!).
 */
public class SanguineMeltwaterTarnFeature extends Feature<NoneFeatureConfiguration> {

    public SanguineMeltwaterTarnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int rad = 4;
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - rad - 1, oz - rad - 1)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + rad + 1, oz + rad + 1)) {
            return false;
        }

        int minGy = Integer.MAX_VALUE;
        int maxGy = Integer.MIN_VALUE;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (dx * dx + dz * dz > (rad + 1) * (rad + 1)) continue;
                int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, ox + dx, origin.getY(), oz + dz, 4, 5);
                if (gy == Integer.MIN_VALUE) return false;
                minGy = Math.min(minGy, gy);
                maxGy = Math.max(maxGy, gy);
            }
        }
        if (maxGy - minGy > 3 || minGy <= level.getMinY() + 5) {
            return false;
        }

        int waterY = minGy;
        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState clay = BloodStoneFeatureHelper.redClaySand();
        BlockState moss = BloodStoneFeatureHelper.crimsonRidgeMoss();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState lily = BloodStoneFeatureHelper.resolveBlock("sanguine_lily", Blocks.LILY_PAD).defaultBlockState();

        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > rad + 0.35D) continue;
                int x = ox + dx;
                int z = oz + dz;
                if (dist <= rad - 1.35D) {
                    // Sealed water interior
                    BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, waterY - 1, z, sStone, clay, 4);
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, waterY, z, water);
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, waterY + 1, z, Blocks.AIR.defaultBlockState());
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, waterY + 2, z, Blocks.AIR.defaultBlockState());
                } else {
                    // Watertight full-cube stone/moss rim at waterY (or waterY+1)
                    BlockState rim = (random.nextFloat() < 0.45F) ? sStone
                            : (random.nextBoolean() ? moss : calcite);
                    BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, waterY, z, sStone, rim, 5);
                    BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, waterY + 1, z, Blocks.AIR.defaultBlockState());
                    if (random.nextFloat() < 0.35F) {
                        BloodStoneFeatureHelper.tryPlaceFlora(level, center, cursor, x, waterY + 1, z,
                                random.nextBoolean() ? "red_algae" : "sanguine_chalice_bloom");
                    }
                }
            }
        }

        // Place 2 Sanguine Lilies + 1 mature 2-block Tall Sanguine Lily stalk rising from the tarn!
        BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ox - 1, waterY + 1, oz, lily);
        BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, ox + 1, waterY + 1, oz + 1, lily);
        BloodStoneFeatureHelper.tryPlaceTallFlora(level, center, cursor, ox, waterY + 1, oz - 1, "tall_sanguine_lily");
        return true;
    }
}
