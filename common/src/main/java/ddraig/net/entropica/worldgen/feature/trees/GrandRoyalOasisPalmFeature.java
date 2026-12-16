package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Tree #8 Beyond Pines (Option C — Grand Royal Date-Palm, 2x2 Mega Growth, strictly 1x1x1 full cubes):
 * Grows a stately 14–18 block 2x2 ringed sandy-tan palm column with a 100% full-cube cross pedestal base,
 * an upper crownshaft collar, and a symmetrical 12-frond royal fountain crown.
 */
public class GrandRoyalOasisPalmFeature extends Feature<NoneFeatureConfiguration> {

    public GrandRoyalOasisPalmFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.OASIS_PALM_LOG.isBound()
                || !ModBlocks.OASIS_PALM_WOOD.isBound()
                || !ModBlocks.OASIS_PALM_LEAVES.isBound()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();

        if (!isSaplingGrowth) {
            int pad = 8;
            if (tx < center.getMinBlockX() - (16 - pad) || tx > center.getMaxBlockX() + (15 - pad)
                    || tz < center.getMinBlockZ() - (16 - pad) || tz > center.getMaxBlockZ() + (15 - pad)) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY = isSaplingGrowth
                ? origin.getY() - 1
                : PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 2, true)) {
            return false;
        }

        int height = 14 + random.nextInt(5); // 14..18
        if (groundY + height + 5 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!ClassicCurvedOasisPalmFeature.isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.OASIS_PALM_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.OASIS_PALM_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.OASIS_PALM_LEAVES.get().defaultBlockState();

        // 1. 2x2 Ringed Column Trunk + Full-Cube Cross Pedestal Base + Crownshaft Collar
        for (int dy = -2; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, (dy >= height - 1) ? wood : logY);
                }
            }
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = tx + (dir.getStepX() > 0 ? 1 : 0);
            int sz = tz + (dir.getStepZ() > 0 ? 1 : 0);
            Direction side = dir.getClockWise();
            for (int y = -1; y <= 3; y++) {
                ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX(), groundY + y, sz + dir.getStepZ(), wood);
            }
            for (int y = -1; y <= 2; y++) {
                int ox = sx + dir.getStepX() + (dir.getStepX() != 0 ? 0 : (side.getStepX() > 0 ? 1 : 0));
                int oz = sz + dir.getStepZ() + (dir.getStepZ() != 0 ? 0 : (side.getStepZ() > 0 ? 1 : 0));
                ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, ox, groundY + y, oz, wood);
            }
            ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX() * 2, groundY + 1, sz + dir.getStepZ() * 2, wood);
            ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX() * 2, groundY, sz + dir.getStepZ() * 2, wood);
        }

        int collarY = groundY + height - 1;
        for (int[] off : new int[][]{{-1, 0}, {-1, 1}, {2, 0}, {2, 1}, {0, -1}, {1, -1}, {0, 2}, {1, 2}}) {
            ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, tx + off[0], collarY, tz + off[1], wood);
        }

        // 2. Royal 12-Frond Fountain Crown
        int topY = groundY + height;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                ClassicCurvedOasisPalmFeature.setLeafSafe(level, center, cursor, tx + dx, topY + 1, tz + dz, leaves);
                ClassicCurvedOasisPalmFeature.setLeafSafe(level, center, cursor, tx + dx, topY + 2, tz + dz, leaves);
            }
        }

        int[][] cardinals = {
                {1, 0, 1, 0, 2}, {1, 1, 1, 0, 1},
                {0, 0, -1, 0, 2}, {0, 1, -1, 0, 1},
                {0, 1, 0, 1, 2}, {1, 1, 0, 1, 1},
                {0, 0, 0, -1, 2}, {1, 0, 0, -1, 1}
        };
        for (int[] c : cardinals) {
            int dx = c[2], dz = c[3], rise = c[4];
            int[][] steps = {{dx, rise, dz}, {dx, 0, dz}, {dx, 0, dz}, {dx, -1, dz}, {dx, -1, dz}, {0, -1, 0}};
            ClassicCurvedOasisPalmFeature.placeSleekFrond(level, center, cursor, tx + c[0], topY, tz + c[1], steps, leaves);
        }

        int[][] diags = {{1, 1, 1, 1}, {0, 1, -1, 1}, {1, 0, 1, -1}, {0, 0, -1, -1}};
        for (int[] d : diags) {
            int dx = d[2], dz = d[3];
            int[][] steps = {{dx, 1, dz}, {dx, 0, dz}, {dx, -1, 0}, {0, -1, dz}, {0, -1, 0}};
            ClassicCurvedOasisPalmFeature.placeSleekFrond(level, center, cursor, tx + d[0], topY, tz + d[1], steps, leaves);
        }

        return true;
    }
}
