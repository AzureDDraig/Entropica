package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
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
 * Pine #1 (Option A — 1x1 Sapling &amp; Worldgen Feature):
 * Tall Tapered Ponderosa Spire ({@code 14-20} blocks tall) with exposed lower
 * {@code amber_pine_log} trunk and tiered conical whorls of {@code amber_pine_leaves}.
 */
public class PonderosaSpireAmberPineFeature extends Feature<NoneFeatureConfiguration> {

    public PonderosaSpireAmberPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    static boolean canWrite(WorldGenLevel level, ChunkPos center, int x, int y, int z) {
        if (y < level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        if (level instanceof ServerLevel) {
            return true;
        }
        return Math.abs((x >> 4) - center.x) <= 1 && Math.abs((z >> 4) - center.z) <= 1;
    }

    static boolean isReplaceableForTree(BlockState state) {
        if (state.isAir() || state.canBeReplaced() || state.is(Blocks.SNOW)) {
            return true;
        }
        try {
            if (state.is(BlockTags.LEAVES) || state.is(BlockTags.SAPLINGS) || state.is(BlockTags.REPLACEABLE_BY_TREES)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return ModBlocks.AMBER_PINE_SAPLING.isBound() && state.is(ModBlocks.AMBER_PINE_SAPLING.get());
    }

    static boolean isSoilOrRockBase(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD) || state.is(Blocks.MYCELIUM)) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return state.isSolid();
    }

    static int findGroundY(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int refY, int z) {
        for (int dy = 3; dy >= -4; dy--) {
            int y = refY + dy;
            if (!canWrite(level, center, x, y + 1, z)) {
                continue;
            }
            cursor.set(x, y, z);
            BlockState ground = level.getBlockState(cursor);
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isSoilOrRockBase(ground) && isReplaceableForTree(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.AMBER_PINE_LOG.isBound() || !ModBlocks.AMBER_PINE_LEAVES.isBound()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = isSaplingGrowth ? origin.getY() - 1 : findGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int height = 14 + random.nextInt(7); // 14..20 blocks tall
        if (groundY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceableForTree(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = ModBlocks.AMBER_PINE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.AMBER_PINE_LEAVES.get().defaultBlockState();

        // 1. Exposed lower ponderosa trunk anchored 1 block into soil
        for (int dy = 0; dy <= height - 1; dy++) {
            if (canWrite(level, center, tx, groundY + dy, tz)) {
                cursor.set(tx, groundY + dy, tz);
                level.setBlock(cursor, logY, 2);
            }
        }

        // 2. Tiered conical ponderosa whorls starting above the exposed lower trunk (~30% up)
        int crownStart = Math.max(4, (int) Math.round(height * 0.30D));
        for (int dy = crownStart; dy <= height; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, height - crownStart);
            double whorlMod = ((dy - crownStart) % 3 == 2) ? 0.62D : (((dy - crownStart) % 3 == 1) ? 0.85D : 1.0D);
            double maxRad = (3.15D * (1.0D - Math.pow(prog, 0.88D)) + 0.55D) * whorlMod;
            int bound = (int) Math.ceil(maxRad);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= height - 1) {
                        continue;
                    }
                    double dist = Math.hypot(dx, dz);
                    if (dist <= maxRad) {
                        int lx = tx + dx;
                        int ly = groundY + dy;
                        int lz = tz + dz;
                        if (canWrite(level, center, lx, ly, lz)) {
                            cursor.set(lx, ly, lz);
                            if (isReplaceableForTree(level.getBlockState(cursor))) {
                                level.setBlock(cursor, leaves, 2);
                            }
                        }
                    }
                }
            }
        }

        // 3. Narrow tapered leader spire tip (2 blocks above trunk top)
        for (int sy = height; sy <= height + 2; sy++) {
            if (canWrite(level, center, tx, groundY + sy, tz)) {
                cursor.set(tx, groundY + sy, tz);
                if (isReplaceableForTree(level.getBlockState(cursor))) {
                    level.setBlock(cursor, leaves, 2);
                }
            }
        }

        return true;
    }
}
