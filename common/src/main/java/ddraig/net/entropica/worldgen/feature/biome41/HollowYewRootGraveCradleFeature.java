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
 * Biome #41 Feature #11: {@code Hollow Yew Root & Grave-Moss Cradle} ({@code entropica:barrow_heath_yew_root_cradle}).
 * Ancient split {@code Sepulcher-Yew} root bowl cradling {@code Barrow Moss}, {@code Grave-Moss},
 * and {@code Cairn Bell-Heather} (zero bricks, zero checkerboards).
 */
public class HollowYewRootGraveCradleFeature extends Feature<NoneFeatureConfiguration> {

    public HollowYewRootGraveCradleFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState yewWood = Biome41FeatureHelper.sepulcherYewWood(Direction.Axis.Y);
        BlockState yewLog = Biome41FeatureHelper.sepulcherYewLog(Direction.Axis.Y);
        BlockState moss = Biome41FeatureHelper.barrowMoss();
        BlockState graveMoss = Biome41FeatureHelper.graveMoss();
        BlockState peat = Biome41FeatureHelper.rottenPeat();
        BlockState heather = Biome41FeatureHelper.cairnBellHeather();

        // Central sunken moss & grave-moss hollow
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY, cz), moss);
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY + 1, cz), graveMoss);

        // Crescent of gnarled Sepulcher-Yew roots (leave south open as natural hollow)
        int[][] rootOffsets = {{-1, -1, 2}, {0, -1, 3}, {1, -1, 2}, {-1, 0, 2}, {1, 0, 1}, {-1, 1, 1}};
        for (int[] ro : rootOffsets) {
            int rx = cx + ro[0];
            int rz = cz + ro[1];
            int rh = ro[2];
            int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, rx, baseY, rz, 2, 3);
            if (gY == Integer.MIN_VALUE || Math.abs(gY - baseY) > 2) continue;
            Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(rx, gY, rz), peat);
            for (int dy = 1; dy <= rh; dy++) {
                Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(rx, gY + dy, rz), dy == rh ? yewWood : yewLog);
            }
        }

        // Cairn Bell-Heather in the open cradle mouth
        int mouthGY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx, baseY, cz + 1, 2, 2);
        if (mouthGY != Integer.MIN_VALUE) {
            Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, mouthGY, cz + 1), moss);
            Biome41FeatureHelper.tryPlaceDryFlora(level, center, cursor, cx, mouthGY, cz + 1, heather);
        }
        if (random.nextBoolean()) {
            int sideGY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx + 1, baseY, cz + 1, 2, 2);
            if (sideGY != Integer.MIN_VALUE) {
                Biome41FeatureHelper.tryPlaceDryFlora(level, center, cursor, cx + 1, sideGY, cz + 1, heather);
            }
        }
        return true;
    }
}
