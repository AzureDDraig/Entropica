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
 * Tree #10 Beyond Pines (Option B — Volcanic Caldera Ancient Char-Ash, 2x2 Mega Growth, strictly 1x1x1 full cubes):
 * Grows a buttressed 2x2 obsidian-cinder trunk flaring into 4 sweeping full-cube caldera boughs
 * beneath a jagged multi-peak cobalt soul-pyre canopy with hanging ember leaf wisps.
 */
public class VolcanicCalderaSoulfireAshFeature extends Feature<NoneFeatureConfiguration> {

    public VolcanicCalderaSoulfireAshFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.SOULFIRE_ASH_LOG.isBound()
                || !ModBlocks.SOULFIRE_ASH_WOOD.isBound()
                || !ModBlocks.SOULFIRE_ASH_LEAVES.isBound()) {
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
        int groundY;
        if (isSaplingGrowth) {
            groundY = origin.getY() - 1;
        } else {
            groundY = CandelabraSoulfireAshFeature.findVolcanicOrSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
            if (groundY == Integer.MIN_VALUE) {
                return false;
            }
        }

        int trunkH = 11 + random.nextInt(4); // 11..14 (+5 plume = 16..19 total)
        if (groundY + trunkH + 6 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= trunkH; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!CandelabraSoulfireAshFeature.isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.SOULFIRE_ASH_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.SOULFIRE_ASH_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.SOULFIRE_ASH_LEAVES.get().defaultBlockState();

        // 1. 2x2 Buttressed Obsidian-Cinder Trunk + Basal Basalt Claws
        for (int dy = -2; dy <= trunkH; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    CandelabraSoulfireAshFeature.setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, (dy >= trunkH - 1) ? wood : logY);
                }
            }
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = tx + (dir.getStepX() > 0 ? 1 : 0);
            int sz = tz + (dir.getStepZ() > 0 ? 1 : 0);
            for (int y = -1; y <= 3; y++) {
                CandelabraSoulfireAshFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX(), groundY + y, sz + dir.getStepZ(), wood);
            }
            CandelabraSoulfireAshFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX() * 2, groundY + 1, sz + dir.getStepZ() * 2, wood);
            CandelabraSoulfireAshFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX() * 2, groundY, sz + dir.getStepZ() * 2, wood);
        }

        // 2. Four Sweeping Caldera Boughs + Jagged Soul-Pyre Crown + Hanging Ember Wisps
        int boughStartY = groundY + trunkH - 2;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bx = tx + (dir.getStepX() > 0 ? 1 : 0);
            int by = boughStartY;
            int bz = tz + (dir.getStepZ() > 0 ? 1 : 0);

            for (int s = 1; s <= 3; s++) {
                bx += dir.getStepX();
                bz += dir.getStepZ();
                CandelabraSoulfireAshFeature.setBlockSafe(level, center, cursor, bx, by, bz, wood);
                by++;
                CandelabraSoulfireAshFeature.setBlockSafe(level, center, cursor, bx, by, bz, wood);
            }

            CandelabraSoulfireAshFeature.placeFlamePlume(level, center, cursor, bx, by, bz, 2.5D, 4, leaves);

            // Hanging cobalt soul-ember leaf wisp
            int wx = bx + dir.getStepX();
            int wz = bz + dir.getStepZ();
            CandelabraSoulfireAshFeature.setLeafSafe(level, center, cursor, wx, by - 2, wz, leaves);
            CandelabraSoulfireAshFeature.setLeafSafe(level, center, cursor, wx, by - 3, wz, leaves);
        }

        CandelabraSoulfireAshFeature.placeFlamePlume(level, center, cursor, tx, groundY + trunkH + 1, tz, 3.1D, 5, leaves);
        return true;
    }
}
