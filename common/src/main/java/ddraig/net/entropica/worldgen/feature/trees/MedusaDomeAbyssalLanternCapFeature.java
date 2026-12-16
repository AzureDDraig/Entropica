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
 * Mushroom #2 (Option B — Grand Medusa-Dome Abyssal Lantern-Cap, 2x2 Stem):
 * Grows a 14–19 block tall 2x2 fluted obsidian-chitin trunk with buttress fins, flaring
 * into a wide, stepped medusa-bell dome of twilight slate-violet cap blocks with scalloped
 * overhanging lobes and hanging phosphor sea-green lantern-gill droplets underneath.
 */
public class MedusaDomeAbyssalLanternCapFeature extends Feature<NoneFeatureConfiguration> {

    public MedusaDomeAbyssalLanternCapFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.ABYSSAL_LANTERN_CAP_STEM.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_HYPHAE.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_BLOCK.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_PORE_BLOCK.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_GILL_BLOCK.isBound()) {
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

        int height = 14 + random.nextInt(6); // 14..19
        if (groundY + height + 5 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!DeepBellAbyssalLanternCapFeature.isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState stemY = ModBlocks.ABYSSAL_LANTERN_CAP_STEM.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState hyphaeY = ModBlocks.ABYSSAL_LANTERN_CAP_HYPHAE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState cap = ModBlocks.ABYSSAL_LANTERN_CAP_BLOCK.get().defaultBlockState();
        BlockState pore = ModBlocks.ABYSSAL_LANTERN_CAP_PORE_BLOCK.get().defaultBlockState();
        BlockState gill = ModBlocks.ABYSSAL_LANTERN_CAP_GILL_BLOCK.get().defaultBlockState();

        // 1. Thick 2x2 Fluted Trunk + Stepped Root Fins
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= height; dy++) {
                    DeepBellAbyssalLanternCapFeature.setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, stemY);
                }
            }
        }

        int[][] finOffsets = {
                {-1, 0}, {-1, 1},
                {2, 0}, {2, 1},
                {0, -1}, {1, -1},
                {0, 2}, {1, 2}
        };
        for (int i = 0; i < finOffsets.length; i++) {
            int fx = tx + finOffsets[i][0];
            int fz = tz + finOffsets[i][1];
            int finH = (i % 2 == 0) ? 3 : 2;
            for (int dy = -1; dy <= finH; dy++) {
                DeepBellAbyssalLanternCapFeature.setBlockSafe(level, center, cursor, fx, groundY + dy, fz, hyphaeY);
            }
        }

        // 2. Stepped Scalloped Medusa-Bell Dome (exact Option B silhouette!)
        int rimY = groundY + height - 2;

        // Layer rimY - 1: Scalloped Phosphor Lantern-Gill Droplets hanging under the outer medusa lobes + inner gill ceiling
        for (int dx = -4; dx <= 5; dx++) {
            for (int dz = -4; dz <= 5; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) {
                    continue;
                }
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                boolean innerCeiling = distSq <= 9.0D;
                boolean outerLobeDrop = distSq >= 16.0D && distSq <= 21.5D && ((dx + dz) & 1) == 0;
                if (innerCeiling || outerLobeDrop) {
                    DeepBellAbyssalLanternCapFeature.setSoftSafe(level, center, cursor, tx + dx, rimY - 1, tz + dz, gill);
                }
            }
        }

        // Layer rimY: Wide Scalloped Medusa Skirt (r ~ 5.2, outer cap lobes + inner glowing gill ceiling)
        for (int dx = -5; dx <= 6; dx++) {
            for (int dz = -5; dz <= 6; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) {
                    continue;
                }
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 27.5D) {
                    boolean outerSkirt = distSq >= 14.5D;
                    DeepBellAbyssalLanternCapFeature.setSoftSafe(level, center, cursor, tx + dx, rimY, tz + dz, outerSkirt ? cap : gill);
                }
            }
        }

        // Layer rimY + 1: Lower Stepped Dome Tier (r ~ 4.5, cap skin outside + jelly pore core inside)
        for (int dx = -4; dx <= 5; dx++) {
            for (int dz = -4; dz <= 5; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) {
                    continue;
                }
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 21.0D) {
                    boolean outer = distSq >= 10.0D;
                    DeepBellAbyssalLanternCapFeature.setSoftSafe(level, center, cursor, tx + dx, rimY + 1, tz + dz, outer ? cap : pore);
                }
            }
        }

        // Layer rimY + 2: Mid Stepped Dome Tier (r ~ 3.6)
        for (int dx = -3; dx <= 4; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 13.5D) {
                    boolean outer = distSq >= 5.5D;
                    DeepBellAbyssalLanternCapFeature.setSoftSafe(level, center, cursor, tx + dx, rimY + 2, tz + dz, outer ? cap : pore);
                }
            }
        }

        // Layer rimY + 3: Upper Stepped Bell Shoulder (r ~ 2.6)
        for (int dx = -2; dx <= 3; dx++) {
            for (int dz = -2; dz <= 3; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 7.0D) {
                    DeepBellAbyssalLanternCapFeature.setSoftSafe(level, center, cursor, tx + dx, rimY + 3, tz + dz, cap);
                }
            }
        }

        // Layer rimY + 4: Crown Apex (2x2 + 4 side shoulders)
        for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                if ((dx == -1 || dx == 2) && (dz == -1 || dz == 2)) {
                    continue;
                }
                DeepBellAbyssalLanternCapFeature.setSoftSafe(level, center, cursor, tx + dx, rimY + 4, tz + dz, cap);
            }
        }

        return true;
    }
}
