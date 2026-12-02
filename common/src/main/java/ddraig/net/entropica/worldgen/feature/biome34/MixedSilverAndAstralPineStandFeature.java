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
 * Biome #34 Feature #10: Mixed Silver-Pine & Astral-Pine Stand ({@code astral_valleys_mixed_pine_stand}).
 * Side-by-side boreal Silver-Pine and Astral Star-Pine celebrating the Astral + Taiga blend!
 */
public class MixedSilverAndAstralPineStandFeature extends Feature<NoneFeatureConfiguration> {

    public MixedSilverAndAstralPineStandFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int y1 = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX() - 3, origin.getY(), origin.getZ() - 1, 4, 6);
        int y2 = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX() + 3, origin.getY(), origin.getZ() + 2, 4, 6);
        if (y1 == Integer.MIN_VALUE || y2 == Integer.MIN_VALUE) {
            return false;
        }

        BlockState loam = AstralValleysFeatureHelper.starlitTaigaLoam();
        placeConifer(level, center, cursor, origin.getX() - 3, y1, origin.getZ() - 1, 9 + random.nextInt(3),
                AstralValleysFeatureHelper.silverPineLog(Direction.Axis.Y),
                AstralValleysFeatureHelper.silverPineLeaves(), loam);
        placeConifer(level, center, cursor, origin.getX() + 3, y2, origin.getZ() + 2, 10 + random.nextInt(3),
                AstralValleysFeatureHelper.astralPineLog(Direction.Axis.Y),
                AstralValleysFeatureHelper.astralPineLeaves(), loam);

        for (int i = 0; i < 5; i++) {
            int fx = origin.getX() + random.nextInt(7) - 3;
            int fz = origin.getZ() + random.nextInt(7) - 3;
            int fy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, fx, y1, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                AstralValleysFeatureHelper.tryPlaceFlora(level, center, cursor, fx, fy + 1, fz,
                        i % 2 == 0 ? "rime_star_tussock" : "silver_star_fern");
            }
        }
        return true;
    }

    private static void placeConifer(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int tx, int gy, int tz, int h, BlockState logY, BlockState leaves, BlockState loam) {
        if (gy + h + 3 >= level.getMaxY() - 2) {
            return;
        }
        AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, tx, gy, tz, loam, logY, 3);
        for (int y = 1; y <= h; y++) {
            AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, tx, gy + y, tz, logY);
        }
        for (int y = 5; y <= h + 1; y++) {
            int r = (y >= h) ? 1 : ((y % 2 == 1) ? 2 : 1);
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= r + 1) {
                        AstralValleysFeatureHelper.safeSetLeaf(level, center, cursor, tx + dx, gy + y, tz + dz, leaves);
                    }
                }
            }
        }
        AstralValleysFeatureHelper.safeSetLeaf(level, center, cursor, tx, gy + h + 2, tz, leaves);
    }
}
