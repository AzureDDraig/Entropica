package ddraig.net.entropica.worldgen.feature.biome41;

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
 * Biome #41 Feature #7: {@code Fallen Sepulcher-Yew Log} ({@code entropica:barrow_heath_fallen_yew_log}).
 * Ancient toppled {@code Sepulcher-Yew} trunk cushioned in {@code Barrow Moss}, {@code Grave-Moss},
 * and {@code Cairn Bell-Heather} (zero mushrooms, zero bricks, zero checkerboards).
 */
public class FallenSepulcherYewLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenSepulcherYewLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int baseY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx, origin.getY(), cz, 6, 12);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        BlockState yewLog = Biome41FeatureHelper.sepulcherYewLog(axis);
        BlockState strippedLog = Biome41FeatureHelper.strippedSepulcherYewLog(axis);
        BlockState rootWood = Biome41FeatureHelper.sepulcherYewWood(Direction.Axis.Y);
        BlockState moss = Biome41FeatureHelper.barrowMoss();
        BlockState graveMoss = Biome41FeatureHelper.graveMoss();
        BlockState heather = Biome41FeatureHelper.cairnBellHeather();

        int len = 5 + random.nextInt(3); // 5..7 blocks
        int placed = 0;

        // Root stump separated by a 1-block weathered snap gap
        int stumpX = cx - (alongX ? 2 : 0);
        int stumpZ = cz - (alongX ? 0 : 2);
        int stumpGY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, stumpX, baseY, stumpZ, 2, 3);
        if (stumpGY != Integer.MIN_VALUE) {
            Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(stumpX, stumpGY + 1, stumpZ), rootWood);
            Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(stumpX, stumpGY + 2, stumpZ), graveMoss);
        }

        for (int i = 0; i < len; i++) {
            if (i == 2) continue; // natural weathered break in hollow log
            int lx = cx + (alongX ? i : 0);
            int lz = cz + (alongX ? 0 : i);
            int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, lx, baseY, lz, 2, 3);
            if (gY == Integer.MIN_VALUE || Math.abs(gY - baseY) > 2) {
                continue;
            }
            BlockState seg = (i == len - 1) ? strippedLog : yewLog;
            if (Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(lx, gY + 1, lz), seg)) {
                placed++;
                if (i == 0 || i == 3) {
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(lx, gY + 2, lz), graveMoss);
                }
            }
            int sideX = lx + (alongX ? 0 : 1);
            int sideZ = lz + (alongX ? 1 : 0);
            int sGY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, sideX, gY, sideZ, 2, 2);
            if (sGY != Integer.MIN_VALUE) {
                if (i < 2) {
                    Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(sideX, sGY, sideZ), moss);
                }
                if (random.nextBoolean()) {
                    Biome41FeatureHelper.tryPlaceDryFlora(level, center, cursor, sideX, sGY, sideZ, heather);
                }
            }
        }
        return placed >= 3;
    }
}
