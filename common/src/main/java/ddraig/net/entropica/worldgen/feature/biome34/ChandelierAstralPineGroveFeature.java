package ddraig.net.entropica.worldgen.feature.biome34;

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
 * Biome #34 Feature #2: Chandelier Astral-Pine Grove ({@code astral_valleys_chandelier_pine_grove}).
 * 2-3 graceful 1x1 Chandelier Astral Star-Pines ringed by Auroral Feather-Moss & Silver-Star Ferns.
 */
public class ChandelierAstralPineGroveFeature extends Feature<NoneFeatureConfiguration> {

    public ChandelierAstralPineGroveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int count = 1 + random.nextInt(2);
        int placed = 0;
        BlockState logY = AstralValleysFeatureHelper.astralPineLog(Direction.Axis.Y);
        BlockState leaves = AstralValleysFeatureHelper.astralPineLeaves();
        BlockState moss = AstralValleysFeatureHelper.auroralFeatherMoss();
        BlockState grass = AstralValleysFeatureHelper.starSparkleGrass();
        BlockState loam = AstralValleysFeatureHelper.starlitTaigaLoam();

        int[][] offsets = {{0, 0}, {4, -3}};
        for (int idx = 0; idx < count; idx++) {
            int tx = origin.getX() + offsets[idx][0];
            int tz = origin.getZ() + offsets[idx][1];
            int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, tx, origin.getY(), tz, 5, 6);
            if (gy == Integer.MIN_VALUE || gy + 16 >= level.getMaxY() - 2) {
                continue;
            }
            int h = 10 + random.nextInt(4);
            AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, tx, gy, tz, loam, logY, 3);
            for (int y = 1; y <= h; y++) {
                AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, tx, gy + y, tz, logY);
            }
            for (int y = 5; y <= h + 2; y++) {
                int r = (y >= h) ? 1 : ((y % 2 == 1) ? 2 : 1);
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) <= r + 1) {
                            AstralValleysFeatureHelper.safeSetLeaf(level, center, cursor, tx + dx, gy + y, tz + dz, leaves);
                        }
                    }
                }
            }
            AstralValleysFeatureHelper.safeSetLeaf(level, center, cursor, tx, gy + h + 3, tz, leaves);

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx * dx + dz * dz <= 5) {
                        int sy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, tx + dx, gy, tz + dz, 2, 3);
                        if (sy != Integer.MIN_VALUE && (dx != 0 || dz != 0)) {
                            AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, tx + dx, sy, tz + dz,
                                    random.nextInt(3) == 0 ? moss : grass);
                            if (random.nextInt(3) == 0) {
                                AstralValleysFeatureHelper.tryPlaceFlora(level, center, cursor, tx + dx, sy + 1, tz + dz,
                                        random.nextBoolean() ? "silver_star_fern" : "astral_lupine");
                            }
                        }
                    }
                }
            }
            placed++;
        }
        return placed > 0;
    }
}
