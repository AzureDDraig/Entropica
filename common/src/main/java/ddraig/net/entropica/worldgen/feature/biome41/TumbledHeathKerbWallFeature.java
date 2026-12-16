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
 * Biome #41 Feature #10: {@code Tumbled Heath Kerb-Stone Wall} ({@code entropica:barrow_heath_kerb_wall}).
 * Low dry-stone moorland boundary dike of pure-cube {@code Tuff} &amp; {@code Mossy Cobblestone}
 * with natural sheep-gaps and {@code Cairn Bell-Heather} drifts (zero bricks, zero walls/slabs, zero checkerboards).
 */
public class TumbledHeathKerbWallFeature extends Feature<NoneFeatureConfiguration> {

    public TumbledHeathKerbWallFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState moss = Biome41FeatureHelper.barrowMoss();
        BlockState heather = Biome41FeatureHelper.cairnBellHeather();

        boolean alongX = random.nextBoolean();
        int placed = 0;

        for (int step = -4; step <= 4; step++) {
            if (step == 1) {
                continue; // weathered moorland trail breach
            }
            int curve = (step >= 2) ? 1 : 0;
            int wx = cx + (alongX ? step : curve);
            int wz = cz + (alongX ? curve : step);
            int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
            if (gY == Integer.MIN_VALUE || Math.abs(gY - baseY) > 2) {
                continue;
            }

            // Grouped courses rather than alternating checkerboard!
            BlockState lower = (step <= -1) ? tuff : mossyCobble;
            if (Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, gY + 1, wz), lower)) {
                placed++;
            }
            if (step == -3 || step == -2 || step == 3) {
                Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, gY + 2, wz), tuff);
            } else if (step == 0) {
                Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, gY + 2, wz), moss);
            }

            int hx = wx + (alongX ? 0 : -1);
            int hz = wz + (alongX ? -1 : 0);
            int hGY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, hx, gY, hz, 2, 2);
            if (hGY != Integer.MIN_VALUE && random.nextInt(3) == 0) {
                Biome41FeatureHelper.tryPlaceDryFlora(level, center, cursor, hx, hGY, hz, heather);
            }
        }
        return placed >= 4;
    }
}
