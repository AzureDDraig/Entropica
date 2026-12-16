package ddraig.net.entropica.worldgen.feature.biome41;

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
 * Biome #41 Feature #9: {@code Mossy Heath Cairn Waymarker} ({@code entropica:barrow_heath_cairn_waymarker}).
 * Stacked fieldstone trail cairn of {@code Mossy Cobblestone}, {@code Cobblestone}, and {@code Tuff}
 * ringed by {@code Barrow Moss} and {@code Cairn Bell-Heather} (strictly 0 mushrooms, 0 bricks, 0 checkerboards).
 */
public class MossyHeathCairnWaymarkerFeature extends Feature<NoneFeatureConfiguration> {

    public MossyHeathCairnWaymarkerFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState moss = Biome41FeatureHelper.barrowMoss();
        BlockState heather = Biome41FeatureHelper.cairnBellHeather();

        // Cross-shaped fieldstone base (dy = +1), solid Tuff core (dy = +2..+3)
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY + 1, cz), tuff);
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx + 1, baseY + 1, cz), mossyCobble);
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx - 1, baseY + 1, cz), cobble);
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY + 1, cz + 1), mossyCobble);
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY + 1, cz - 1), tuff);

        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY + 2, cz), mossyCobble);
        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY + 3, cz), tuff);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int dSq = dx * dx + dz * dz;
                if (dSq < 2 || dSq > 5) continue;
                int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx + dx, baseY, cz + dz, 2, 2);
                if (gY != Integer.MIN_VALUE && Math.abs(gY - baseY) <= 1) {
                    if (dx > 0 && dz > 0) {
                        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx + dx, gY, cz + dz), moss);
                    }
                    if (random.nextBoolean()) {
                        Biome41FeatureHelper.tryPlaceDryFlora(level, center, cursor, cx + dx, gY, cz + dz, heather);
                    }
                }
            }
        }
        return true;
    }
}
