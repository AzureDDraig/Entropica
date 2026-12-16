package ddraig.net.entropica.worldgen.feature.biome41;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #41 Feature #6: {@code Weathered Standing Menhir} ({@code entropica:barrow_heath_standing_menhir}).
 * Solitary moorland megalith of {@code Deepslate} &amp; {@code Tuff} cushioned at its foot by
 * {@code Barrow Moss} and {@code Cairn Bell-Heather} (zero bricks, zero checkerboards).
 */
public class BarrowStandingMenhirFeature extends Feature<NoneFeatureConfiguration> {

    public BarrowStandingMenhirFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState deepslateY = Blocks.DEEPSLATE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState moss = Biome41FeatureHelper.barrowMoss();
        BlockState heather = Biome41FeatureHelper.cairnBellHeather();

        int height = 4 + random.nextInt(3); // 4..6 blocks tall
        for (int dy = 0; dy <= height; dy++) {
            BlockState st = (dy <= 1) ? deepslateY : (dy == height ? mossyCobble : tuff);
            Biome41FeatureHelper.safeSetBlock(level, center, new BlockPos(cx, baseY + dy, cz), st);
        }

        // Tapered monolith base shoulder (1 cardinal direction + moss collar)
        Direction buttressDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos shoulder = new BlockPos(cx + buttressDir.getStepX(), baseY + 1, cz + buttressDir.getStepZ());
        Biome41FeatureHelper.safeSetBlock(level, center, shoulder.below(), deepslateY);
        Biome41FeatureHelper.safeSetBlock(level, center, shoulder, deepslateY);
        Biome41FeatureHelper.safeSetBlock(level, center, shoulder.above(), tuff);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx + dx, baseY, cz + dz, 2, 3);
                if (gY != Integer.MIN_VALUE && Math.abs(gY - baseY) <= 2) {
                    if (dx == 0 || dz == 0) {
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
