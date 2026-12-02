package ddraig.net.entropica.worldgen.feature.biome27;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #27 Natural Feature #7: Aegis Megalith Erratic ({@code luminous_crags_aegis_megalith_erratic}).
 * Weathered natural {@code Aegis-Plated Stone} and {@code Diorite} mountain boulders embedded deeply
 * into crag shoulders with {@code Aureate Calcite} seams and {@code Shielding Bramble} tufts (0 bricks!).
 */
public class AegisMegalithErraticFeature extends Feature<NoneFeatureConfiguration> {

    public AegisMegalithErraticFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (gy == Integer.MIN_VALUE || gy < 92) {
            return false;
        }

        double rx = 1.8D + random.nextDouble() * 1.1D;
        double ry = 1.7D + random.nextDouble() * 1.2D;
        double rz = 1.8D + random.nextDouble() * 1.1D;

        BlockState aegisStone = Biome27FeatureHelper.aegisPlatedStone();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();

        int maxR = Mth.ceil(Math.max(rx, rz));
        int maxH = Mth.ceil(ry);

        for (int dx = -maxR; dx <= maxR; dx++) {
            for (int dz = -maxR; dz <= maxR; dz++) {
                double horizNorm = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz);
                if (horizNorm > 1.02D) {
                    continue;
                }
                // Ground the erratic into any uneven slope beneath
                Biome27FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, cx + dx, gy, cz + dz,
                        diorite, random.nextBoolean() ? aegisStone : diorite, 5);

                for (int dy = 0; dy <= maxH; dy++) {
                    double norm = horizNorm + ((dy - 0.35D) * (dy - 0.35D)) / (ry * ry);
                    if (norm > 1.0D) {
                        continue;
                    }
                    float roll = random.nextFloat();
                    BlockState st = roll < 0.54F ? aegisStone
                            : (roll < 0.86F ? diorite : (roll < 0.95F ? calcite : aureate));
                    Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy + dy, cz + dz, st);
                }
            }
        }

        // Cling Golden Lichen or Shielding Bramble around the boulder's base
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bx = cx + dir.getStepX() * (maxR + 1);
            int bz = cz + dir.getStepZ() * (maxR + 1);
            int bgy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 2, 3);
            if (bgy != Integer.MIN_VALUE && random.nextFloat() < 0.45F) {
                Biome27FeatureHelper.tryPlaceSingleCragFlora(
                        level, centerChunk, cursor, bx, bgy + 1, bz, Biome27FeatureHelper.shieldingBramble(), false);
            }
            if (random.nextFloat() < 0.50F) {
                Biome27FeatureHelper.tryAttachLichen(
                        level, centerChunk, cursor,
                        cx + dir.getStepX() * maxR, gy + 1, cz + dir.getStepZ() * maxR,
                        dir.getOpposite(), true);
            }
        }

        return true;
    }
}
