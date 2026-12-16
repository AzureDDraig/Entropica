package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Tree #3 Beyond Pines (Option A — Ancient Churchyard Weeping-Yew, 2x2 Mega Growth):
 * Grows a 13–17 block ancient churchyard yew on a thick fluted 2x2 sun-bleached bone-bark
 * trunk with full-cube stepped root buttresses, four spreading bough arms, a broad domed
 * canopy, and long perimeter curtains of ruby-berry {@code sepulcher_yew_leaves}.
 */
public class ChurchyardWeepingSepulcherYewFeature extends Feature<NoneFeatureConfiguration> {

    public ChurchyardWeepingSepulcherYewFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var logOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "sepulcher_yew_log"));
        var woodOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "sepulcher_yew_wood"));
        var leavesOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "sepulcher_yew_leaves"));
        if (logOpt.isEmpty() || woodOpt.isEmpty() || leavesOpt.isEmpty()) {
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

        int height = 13 + random.nextInt(5); // 13..17
        if (groundY + height + 5 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!VaultedCloisterSepulcherYewFeature.isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        Block logBlock = logOpt.get();
        Block woodBlock = woodOpt.get();
        BlockState logY = logBlock.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)
                ? logBlock.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                : logBlock.defaultBlockState();
        BlockState woodY = woodBlock.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)
                ? woodBlock.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                : woodBlock.defaultBlockState();
        BlockState leaves = leavesOpt.get().defaultBlockState();

        // 1. Thick Fluted 2x2 Bone-Bark Trunk + Stepped Full-Cube Root Collar
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= height; dy++) {
                    VaultedCloisterSepulcherYewFeature.setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }
        for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) {
                    continue;
                }
                boolean cardinalFlute = (dx >= 0 && dx <= 1) || (dz >= 0 && dz <= 1);
                int fluteTop = cardinalFlute ? 3 : 1;
                for (int dy = -1; dy <= fluteTop; dy++) {
                    VaultedCloisterSepulcherYewFeature.setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, woodY);
                }
            }
        }

        // 2. Four Heavy Full-Cube Upper Bough Arms spreading outward under the dome
        int armBaseY = groundY + height - 3;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = tx + (dir.getStepX() > 0 ? 1 : 0);
            int sz = tz + (dir.getStepZ() > 0 ? 1 : 0);
            for (int s = 1; s <= 3; s++) {
                int by = armBaseY + (s >= 2 ? 1 : 0);
                VaultedCloisterSepulcherYewFeature.setBlockSafe(level, center, cursor,
                        sx + dir.getStepX() * s, by, sz + dir.getStepZ() * s, woodY);
                if (s == 2) {
                    VaultedCloisterSepulcherYewFeature.setBlockSafe(level, center, cursor,
                            sx + dir.getStepX(), armBaseY + 1, sz + dir.getStepZ(), woodY);
                }
            }
        }

        // 3. Broad Domed Canopy + Long Hanging Churchyard Weeping Curtains
        int domeY = groundY + height - 1;
        for (int dx = -5; dx <= 6; dx++) {
            for (int dz = -5; dz <= 6; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 27.5D) {
                    VaultedCloisterSepulcherYewFeature.setLeafSafe(level, center, cursor, tx + dx, domeY, tz + dz, leaves);
                    if (distSq <= 22.0D) {
                        VaultedCloisterSepulcherYewFeature.setLeafSafe(level, center, cursor, tx + dx, domeY + 1, tz + dz, leaves);
                    }
                    if (distSq <= 14.5D) {
                        VaultedCloisterSepulcherYewFeature.setLeafSafe(level, center, cursor, tx + dx, domeY + 2, tz + dz, leaves);
                    }
                    if (distSq <= 7.0D) {
                        VaultedCloisterSepulcherYewFeature.setLeafSafe(level, center, cursor, tx + dx, domeY + 3, tz + dz, leaves);
                    }

                    if (distSq >= 18.0D && (((dx * 3 + dz * 5) & 1) == 0 || distSq >= 23.0D)) {
                        int curtainLen = 3 + random.nextInt(5);
                        for (int drop = 1; drop <= curtainLen; drop++) {
                            VaultedCloisterSepulcherYewFeature.setLeafSafe(level, center, cursor,
                                    tx + dx, domeY - drop, tz + dz, leaves);
                        }
                    }
                }
            }
        }

        EchoFruitingLeavesHelper.tryPlaceRareWorldgenEchoFruit(level, new BlockPos(tx, domeY, tz), random, 32);
        return true;
    }
}
