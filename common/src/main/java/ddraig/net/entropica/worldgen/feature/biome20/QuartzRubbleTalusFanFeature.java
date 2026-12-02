package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #20 Feature #7 (Official {@code 3.20} Unique Material Feature):
 * {@code Quartz-Rubble Prospecting Talus Fan}.
 *
 * <p>Deposits a fan-shaped mineral outwash rich in {@code entropica:quartz_rubble},
 * {@code Coarse Gravel}, {@code Grey Sand}, and {@code Calcite} clasts crowned at its apex
 * with an exposed {@code Aegis Quartz} crystal node for {@code Copper Silt Sieve} and
 * {@code Runic Scree Mattock} prospecting.</p>
 */
public class QuartzRubbleTalusFanFeature extends Feature<NoneFeatureConfiguration> {

    public QuartzRubbleTalusFanFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        double baseYaw = random.nextDouble() * Math.PI * 2.0D;
        int apexX = cx - (int) Math.round(Math.cos(baseYaw) * 3.0D);
        int apexZ = cz - (int) Math.round(Math.sin(baseYaw) * 3.0D);

        BlockState quartzRubble = Biome20FeatureHelper.quartzRubble();
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState greySand = Biome20FeatureHelper.greySand();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aegisQuartz = Biome20FeatureHelper.aegisQuartzBlock();
        BlockState aegisCluster = Biome20FeatureHelper.aegisQuartzCluster(Direction.UP);
        BlockState screeSlab = Biome20FeatureHelper.looseScreeSlab(SlabType.BOTTOM);

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                double relX = wx - apexX;
                double relZ = wz - apexZ;
                double rSrc = Math.hypot(relX, relZ);
                if (rSrc > 7.4D) {
                    continue;
                }

                double ang = Math.atan2(relZ, relX) - baseYaw;
                while (ang > Math.PI) ang -= Math.PI * 2.0D;
                while (ang < -Math.PI) ang += Math.PI * 2.0D;
                if (Math.abs(ang) > 1.05D && rSrc > 1.8D) {
                    continue;
                }

                int gy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 5, 6);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                int fanRise = (rSrc < 2.2D) ? 2 : (rSrc < 4.3D ? 1 : 0);
                for (int dy = 0; dy <= fanRise; dy++) {
                    BlockState chosen;
                    if (Math.floorMod(wx + wz + dy, 3) == 0 || random.nextFloat() < 0.42F) {
                        chosen = quartzRubble;
                    } else if (Math.floorMod(wx * 2 + wz, 4) == 0) {
                        chosen = (fanRise >= 1) ? calcite : greySand;
                    } else {
                        chosen = coarseGravel;
                    }
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy + dy, wz, chosen);
                }

                if (fanRise == 0 && ((wx + wz) & 1) == 0 && rSrc < 6.4D) {
                    cursor.set(wx, gy + 1, wz);
                    if (Biome20FeatureHelper.canWrite(level, centerChunk, wx, gy + 1, wz)
                            && level.getBlockState(cursor).isAir()) {
                        Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy + 1, wz, screeSlab);
                    }
                }
            }
        }

        int apexGy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, apexX, centerY + 2, apexZ, 5, 5);
        if (apexGy != Integer.MIN_VALUE) {
            Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, apexX, apexGy + 1, apexZ, aegisQuartz);
            cursor.set(apexX, apexGy + 2, apexZ);
            if (Biome20FeatureHelper.canWrite(level, centerChunk, apexX, apexGy + 2, apexZ)
                    && level.getBlockState(cursor).isAir()) {
                Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, apexX, apexGy + 2, apexZ, aegisCluster);
            }
        }

        return true;
    }
}
