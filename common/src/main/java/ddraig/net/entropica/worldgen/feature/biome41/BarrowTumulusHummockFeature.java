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
 * Biome #41 Feature #5: {@code Round Barrow Tumulus Hummock} ({@code entropica:barrow_heath_tumulus_hummock}).
 * Pure-cube earthen burial mound of {@code Barrow Heath Turf} &amp; {@code Barrow Moss} ringed by
 * a continuous weathered {@code Tuff} &amp; {@code Mossy Cobblestone} kerb-stone circle (zero bricks, zero checkerboards).
 */
public class BarrowTumulusHummockFeature extends Feature<NoneFeatureConfiguration> {

    public BarrowTumulusHummockFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState turf = Biome41FeatureHelper.barrowHeathTurf();
        BlockState moss = Biome41FeatureHelper.barrowMoss();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState heather = Biome41FeatureHelper.cairnBellHeather();

        int radius = 3 + random.nextInt(2); // 3..4
        int rSq = radius * radius;
        int placed = 0;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int dSq = dx * dx + dz * dz;
                if (dSq > rSq + 2) {
                    continue;
                }
                int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx + dx, baseY, cz + dz, 3, 4);
                if (gY == Integer.MIN_VALUE || Math.abs(gY - baseY) > 3) {
                    continue;
                }

                if (dSq >= rSq - 1) {
                    // Outer megalithic kerb ring (solid Tuff with occasional weathered Mossy Cobblestone boulders)
                    int h = (dx * 31 + dz * 57) & 3;
                    BlockState kerb = (h == 0) ? mossyCobble : tuff;
                    if (Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx + dx, gY + 1, cz + dz), kerb)) {
                        placed++;
                    }
                } else {
                    int moundHeight = (dSq <= 2) ? 2 : 1;
                    for (int dy = 1; dy < moundHeight; dy++) {
                        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx + dx, gY + dy, cz + dz), dirt);
                    }
                    BlockState cap = (dx == 0 && dz == 0) ? moss : turf;
                    if (Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx + dx, gY + moundHeight, cz + dz), cap)) {
                        placed++;
                    }
                    if (dSq == 0) {
                        Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, gY + moundHeight + 1, cz), tuff);
                    } else if (random.nextInt(3) == 0) {
                        Biome41FeatureHelper.tryPlaceDryFlora(level, center, cursor, cx + dx, gY + moundHeight, cz + dz, heather);
                    }
                }
            }
        }
        return placed >= 6;
    }
}
