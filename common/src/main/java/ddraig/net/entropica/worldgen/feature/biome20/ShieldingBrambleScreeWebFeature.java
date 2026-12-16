package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #20 Feature #3 (Official {@code 3.20} Flora Feature):
 * {@code Shielding Bramble Reinforced Talus Web}.
 *
 * <p>Implements <i>"Metallic silver vines crawling over steep gravel slides, reinforcing the rubble"</i>:
 * weaves a sinuous rib of {@code entropica:shielding_bramble} across steep scree slopes bordered by
 * bramble-stabilized {@code entropica:loose_scree_slab}s that never collapse underfoot!</p>
 */
public class ShieldingBrambleScreeWebFeature extends Feature<NoneFeatureConfiguration> {

    public ShieldingBrambleScreeWebFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        double yaw = random.nextDouble() * Math.PI;
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        int halfSpan = 3 + random.nextInt(3);

        BlockState bramble = Biome20FeatureHelper.shieldingBramble();
        BlockState screeSlab = Biome20FeatureHelper.reinforcedLooseScreeSlab(SlabType.BOTTOM);
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();

        int placed = 0;
        for (int t = -halfSpan; t <= halfSpan; t++) {
            double curve = Math.sin(t * 0.65D) * 1.4D;
            for (int w = -2; w <= 2; w++) {
                double distRib = Math.abs(w - curve);
                if (distRib > 1.85D) {
                    continue;
                }
                int wx = cx + (int) Math.round(t * cos - w * sin);
                int wz = cz + (int) Math.round(t * sin + w * cos);
                int gy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 5, 5);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                if (((t + w) & 1) == 0) {
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy, wz, coarseGravel);
                }

                cursor.set(wx, gy + 1, wz);
                if (!Biome20FeatureHelper.canWrite(level, centerChunk, wx, gy + 1, wz)
                        || !level.getBlockState(cursor).isAir()) {
                    continue;
                }

                if (distRib <= 0.78D && ((t == 0 && w == 0) || random.nextFloat() < 0.24F)) {
                    if (bramble.canSurvive(level, cursor)) {
                        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, bramble);
                        placed++;
                    }
                } else if (random.nextFloat() < 0.78F) {
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy + 1, wz, screeSlab);
                    placed++;
                } else if (random.nextFloat() < 0.35F) {
                    Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, wx, gy + 1, wz, saxifrage);
                }
            }
        }

        return placed > 0;
    }
}
