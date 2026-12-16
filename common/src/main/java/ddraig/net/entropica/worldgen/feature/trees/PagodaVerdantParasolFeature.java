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
 * Mushroom #1 (Option A — 3-Tier Pagoda Verdant Canopy-Parasol, 1x1 Growth):
 * Grows a 13–17 block tall pale sage-chitin stalk with a buttressed hyphae base supporting
 * three stacked horizontal viridian parasol tiers (broad lower canopy, medium mid-canopy,
 * and petite crown cap), each lined underneath with glowing seafoam-mint gill blocks.
 */
public class PagodaVerdantParasolFeature extends Feature<NoneFeatureConfiguration> {

    public PagodaVerdantParasolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.VERDANT_PARASOL_STEM.isBound()
                || !ModBlocks.VERDANT_PARASOL_HYPHAE.isBound()
                || !ModBlocks.VERDANT_PARASOL_CAP_BLOCK.isBound()
                || !ModBlocks.VERDANT_PARASOL_PORE_BLOCK.isBound()
                || !ModBlocks.VERDANT_PARASOL_GILL_BLOCK.isBound()) {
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
            int pad = 6;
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

        int height = 13 + random.nextInt(5); // 13..17
        if (groundY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState stemY = ModBlocks.VERDANT_PARASOL_STEM.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState hyphaeY = ModBlocks.VERDANT_PARASOL_HYPHAE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState cap = ModBlocks.VERDANT_PARASOL_CAP_BLOCK.get().defaultBlockState();
        BlockState pore = ModBlocks.VERDANT_PARASOL_PORE_BLOCK.get().defaultBlockState();
        BlockState gill = ModBlocks.VERDANT_PARASOL_GILL_BLOCK.get().defaultBlockState();

        // 1. Stepped Hyphae Root Collar & Central Stalk
        for (int dy = -1; dy <= height; dy++) {
            setBlockSafe(level, center, cursor, tx, groundY + dy, tz, stemY);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + dir.getStepX();
            int rz = tz + dir.getStepZ();
            setBlockSafe(level, center, cursor, rx, groundY, rz, hyphaeY);
            setBlockSafe(level, center, cursor, rx, groundY + 1, rz, hyphaeY);
            if (random.nextBoolean()) {
                setBlockSafe(level, center, cursor, rx, groundY + 2, rz, hyphaeY);
            }
            // Stepped outer toe on ground
            if (random.nextInt(3) != 0) {
                setSoftSafe(level, center, cursor, rx + dir.getStepX(), groundY + 1, rz + dir.getStepZ(), hyphaeY);
            }
        }

        // 2. Three Stacked Pagoda Umbrella Tiers (exact Option A silhouette!)
        int tier1Y = Math.max(5, (int) Math.round(height * 0.44D));
        int tier2Y = Math.max(tier1Y + 4, (int) Math.round(height * 0.74D));
        int tier3Y = height;

        placePagodaTier(level, center, cursor, tx, groundY + tier1Y, tz, 4, false, cap, pore, gill);
        placePagodaTier(level, center, cursor, tx, groundY + tier2Y, tz, 3, false, cap, pore, gill);
        placePagodaTier(level, center, cursor, tx, groundY + tier3Y, tz, 2, true, cap, pore, gill);

        return true;
    }

    private static void placePagodaTier(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                        int cx, int y, int cz, int radius, boolean isTopTier,
                                        BlockState cap, BlockState pore, BlockState gill) {
        // Underside glowing seafoam-mint gill ring (y - 1)
        int gillRad = Math.max(1, radius - 1);
        for (int dx = -gillRad; dx <= gillRad; dx++) {
            for (int dz = -gillRad; dz <= gillRad; dz++) {
                if (dx == 0 && dz == 0) {
                    continue; // preserve central stem!
                }
                if (Math.abs(dx) == gillRad && Math.abs(dz) == gillRad && gillRad >= 2) {
                    continue;
                }
                setSoftSafe(level, center, cursor, cx + dx, y - 1, cz + dz, gill);
            }
        }

        // Lower overhanging cap rim + inner spongy pore core (y)
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz == 0 && !isTopTier) {
                    continue; // stem passes cleanly up through lower & middle tiers!
                }
                if (Math.abs(dx) == radius && Math.abs(dz) == radius) {
                    continue;
                }
                boolean isOuterRim = Math.abs(dx) >= radius - 1 || Math.abs(dz) >= radius - 1;
                setSoftSafe(level, center, cursor, cx + dx, y, cz + dz, isOuterRim ? cap : pore);
            }
        }

        // Stepped upper cap deck (y + 1)
        int upperRad = Math.max(1, radius - 1);
        for (int dx = -upperRad; dx <= upperRad; dx++) {
            for (int dz = -upperRad; dz <= upperRad; dz++) {
                if (dx == 0 && dz == 0 && !isTopTier) {
                    continue;
                }
                if (Math.abs(dx) == upperRad && Math.abs(dz) == upperRad && upperRad >= 2) {
                    continue;
                }
                setSoftSafe(level, center, cursor, cx + dx, y + 1, cz + dz, cap);
            }
        }

        // Crown peak cap on large lower/mid tiers or top apex
        if (isTopTier) {
            setSoftSafe(level, center, cursor, cx, y + 1, cz, cap);
            setSoftSafe(level, center, cursor, cx, y + 2, cz, cap);
        } else if (radius >= 4) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if ((dx == 0 && dz == 0) || (Math.abs(dx) == 2 && Math.abs(dz) == 2)) {
                        continue;
                    }
                    setSoftSafe(level, center, cursor, cx + dx, y + 2, cz + dz, cap);
                }
            }
        }
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.VERDANT_PARASOL_MUSHROOM.isBound() && state.is(ModBlocks.VERDANT_PARASOL_MUSHROOM.get()));
    }

    static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                             int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    static void setSoftSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                            int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, state, 2);
            }
        }
    }
}
