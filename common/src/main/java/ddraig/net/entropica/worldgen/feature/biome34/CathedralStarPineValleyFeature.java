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
 * Biome #34 Feature #1: Cathedral Trio Astral Star-Pine ({@code astral_valleys_cathedral_star_pine}).
 * Pure-cube 2x2 towering star-dusted Astral Star-Pine with draped Star-Dew Beard-Moss strands.
 */
public class CathedralStarPineValleyFeature extends Feature<NoneFeatureConfiguration> {

    public CathedralStarPineValleyFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 6, 8);
        if (gy == Integer.MIN_VALUE || gy + 20 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState logY = AstralValleysFeatureHelper.astralPineLog(Direction.Axis.Y);
        BlockState woodY = AstralValleysFeatureHelper.astralPineWood(Direction.Axis.Y);
        BlockState leaves = AstralValleysFeatureHelper.astralPineLeaves();
        BlockState grass = AstralValleysFeatureHelper.starSparkleGrass();
        BlockState loam = AstralValleysFeatureHelper.starlitTaigaLoam();
        BlockState moss = AstralValleysFeatureHelper.auroralFeatherMoss();

        // 2x2 root collar & mossy skirt
        for (int dx = -2; dx <= 3; dx++) {
            for (int dz = -2; dz <= 3; dz++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dz));
                if (dist <= 3) {
                    int sy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX() + dx, gy, origin.getZ() + dz, 3, 4);
                    if (sy != Integer.MIN_VALUE) {
                        BlockState cap = (random.nextInt(3) == 0) ? moss : grass;
                        AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, origin.getX() + dx, sy, origin.getZ() + dz, loam, cap, 3);
                    }
                }
            }
        }

        int height = 14 + random.nextInt(4);
        for (int tx = 0; tx <= 1; tx++) {
            for (int tz = 0; tz <= 1; tz++) {
                AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, origin.getX() + tx, gy, origin.getZ() + tz, woodY, woodY, 4);
                for (int y = 1; y <= height; y++) {
                    AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, origin.getX() + tx, gy + y, origin.getZ() + tz, logY);
                }
            }
        }

        // Tiered cathedral crown + side spires (raised to gy + 7 for walkable headroom)
        for (int y = 7; y <= height + 3; y++) {
            int r = (y > height + 1) ? 1 : (y > height - 2 ? 2 : (y % 3 == 1 ? 4 : 3));
            for (int dx = -r; dx <= r + 1; dx++) {
                for (int dz = -r; dz <= r + 1; dz++) {
                    double cx = dx - 0.5D;
                    double cz = dz - 0.5D;
                    if (cx * cx + cz * cz <= (r + 0.35D) * (r + 0.35D)) {
                        AstralValleysFeatureHelper.safeSetLeaf(level, center, cursor, origin.getX() + dx, gy + y, origin.getZ() + dz, leaves);
                    }
                }
            }
        }
        AstralValleysFeatureHelper.safeSetLeaf(level, center, cursor, origin.getX(), gy + height + 4, origin.getZ(), leaves);

        // Hang 2-4 high Star-Dew Beard-Moss strands under lower boughs (leaving >= 4 blocks clear ground headroom)
        int[][] hangOffsets = {{-3, 0}, {3, 1}, {0, -3}, {1, 3}};
        for (int[] off : hangOffsets) {
            if (random.nextFloat() < 0.70F) {
                int hx = origin.getX() + off[0];
                int hz = origin.getZ() + off[1];
                AstralValleysFeatureHelper.tryHangBeardMossStrand(level, center, cursor, random, hx, gy + 6, hz, 1 + random.nextInt(2));
            }
        }

        // Understory wildflowers
        for (int i = 0; i < 6; i++) {
            int fx = origin.getX() + random.nextInt(7) - 3;
            int fz = origin.getZ() + random.nextInt(7) - 3;
            int fy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, fx, gy, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                AstralValleysFeatureHelper.tryPlaceFlora(level, center, cursor, fx, fy + 1, fz,
                        i % 2 == 0 ? "astral_lupine" : "silver_star_fern");
            }
        }
        return true;
    }
}
