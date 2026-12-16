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
 * Tree #8 Beyond Pines (Option B — Twin-Oasis Spring Palms, 1x1 Secondary Growth & Oasis Feature, strictly 1x1x1 full cubes):
 * Grows two slender ringed 1x1 palm trunks leaning apart from a shared full-cube oasis root cluster
 * (one taller 13–15 block palm and one shorter 9–11 block companion palm), each topped with an 8-star frond crown.
 */
public class TwinSpringOasisPalmFeature extends Feature<NoneFeatureConfiguration> {

    public TwinSpringOasisPalmFeature(Codec<NoneFeatureConfiguration> codec) {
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
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 1, true)) {
            return false;
        }

        int tallH = 13 + random.nextInt(3); // 13..15
        int shortH = 9 + random.nextInt(3); // 9..11
        if (groundY + tallH + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= tallH; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!ClassicCurvedOasisPalmFeature.isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction dirA = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction dirB = dirA.getClockWise();

        BlockState logY = ModBlocks.OASIS_PALM_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.OASIS_PALM_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.OASIS_PALM_LEAVES.get().defaultBlockState();

        // Shared full-cube oasis root mound
        ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, tx, groundY + 1, tz, wood);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, tx + d.getStepX(), groundY + 1, tz + d.getStepZ(), wood);
            ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, tx + d.getStepX(), groundY, tz + d.getStepZ(), wood);
        }

        // Tall palm curving along dirA
        int ax = tx + dirA.getStepX();
        int az = tz + dirA.getStepZ();
        for (int dy = 1; dy <= tallH; dy++) {
            if (dy == 4 || dy == 7 || dy == 10 || dy == tallH - 1) {
                ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, ax, groundY + dy, az, wood);
                ax += dirA.getStepX();
                az += dirA.getStepZ();
            }
            ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, ax, groundY + dy, az, (dy >= tallH - 1) ? wood : logY);
        }
        ClassicCurvedOasisPalmFeature.place8WayStarCrown(level, center, cursor, ax, groundY + tallH, az, 5, 4, leaves);

        // Shorter companion palm curving along dirB
        int bx = tx + dirB.getStepX();
        int bz = tz + dirB.getStepZ();
        for (int dy = 1; dy <= shortH; dy++) {
            if (dy == 3 || dy == 6 || dy == shortH - 1) {
                ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, bx, groundY + dy, bz, wood);
                bx += dirB.getStepX();
                bz += dirB.getStepZ();
            }
            ClassicCurvedOasisPalmFeature.setBlockSafe(level, center, cursor, bx, groundY + dy, bz, (dy >= shortH - 1) ? wood : logY);
        }
        ClassicCurvedOasisPalmFeature.place8WayStarCrown(level, center, cursor, bx, groundY + shortH, bz, 4, 3, leaves);

        return true;
    }
}
