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
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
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
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.endsWith("_sapling") || path.endsWith("_leaves");
    }

    public static boolean isLeavesOrCapBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block b = state.getBlock();
        if (b instanceof LeavesBlock || b instanceof HugeMushroomBlock) {
            return true;
        }
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath();
        if (path.endsWith("_leaves") || path.endsWith("_cap") || path.endsWith("_cap_block")
                || path.contains("mushroom_block") || path.contains("fungal_cap") || path.contains("wart_block")) {
            return true;
        }
        try {
            return state.is(BlockTags.LEAVES);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isTreeTrunkBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.endsWith("_log") || path.endsWith("_wood") || path.endsWith("_stem")
                || path.endsWith("_hyphae") || path.endsWith("_bark") || path.endsWith("_mangrove_root")) {
            return true;
        }
        try {
            return state.is(BlockTags.LOGS);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isTreeOrStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (isLeavesOrCapBlock(state) || isTreeTrunkBlock(state)) {
            return true;
        }
        Block b = state.getBlock();
        if (b instanceof BaseEntityBlock || b instanceof SlabBlock || b instanceof StairBlock
                || b instanceof WallBlock || b instanceof FenceBlock || b instanceof FenceGateBlock
                || b instanceof IceBlock || b instanceof SnowLayerBlock) {
            return true;
        }
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath();
        return path.contains("planks")
                || path.contains("glass")
                || path.contains("cobblestone")
                || path.startsWith("polished_")
                || path.startsWith("chiseled_")
                || path.startsWith("cut_")
                || path.endsWith("_pillar")
                || path.contains("lantern")
                || path.contains("shroomlight");
    }

    public static boolean isNaturalSoilOnly(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty() || isTreeOrStructureBlock(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD) || state.is(Blocks.MYCELIUM) || state.is(Blocks.CLAY)
                || state.is(Blocks.FARMLAND) || state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.SNOW_BLOCK)) {
            return true;
        }
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.endsWith("_turf")
                || path.endsWith("_moss")
                || path.endsWith("_loam")
                || path.endsWith("_mulch")
                || path.endsWith("_peat")
                || path.endsWith("_soil")
                || path.endsWith("_silt")
                || path.endsWith("_sand")
                || path.startsWith("overgrown_")
                || path.endsWith("_overgrown_stone")) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.NYLIUM)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean isSoilOrRockBase(BlockState state) {
        if (isNaturalSoilOnly(state)) {
            return true;
        }
        if (state == null || state.isAir() || !state.getFluidState().isEmpty() || isTreeOrStructureBlock(state)) {
            return false;
        }
        if (state.is(Blocks.STONE) || state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE) || state.is(Blocks.TUFF) || state.is(Blocks.CALCITE)
                || state.is(Blocks.DEEPSLATE) || state.is(Blocks.BASALT) || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.BLACKSTONE) || state.is(Blocks.TERRACOTTA) || state.is(Blocks.SANDSTONE)
                || state.is(Blocks.RED_SANDSTONE)) {
            return true;
        }
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("blood_stone".equals(path)
                || "void_stone".equals(path)
                || "barrow_stone".equals(path)
                || "aureate_calcite".equals(path)
                || "vitae_spring_stone".equals(path)
                || "deep_sea_slate".equals(path)
                || "fulgurite_block".equals(path)
                || path.endsWith("_terracotta")) {
            return true;
        }
        try {
            if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.TERRACOTTA)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean isStrictSurfaceAboveGround(BlockState above, boolean isSaplingGrowth) {
        if (above.isAir() || above.is(Blocks.SNOW)) {
            return true;
        }
        if (!above.getFluidState().isEmpty()) {
            return false;
        }
        if (!isSaplingGrowth && isTreeOrStructureBlock(above)) {
            return false;
        }
        return isReplaceableForTree(above);
    }

    public static boolean hasWorldgenTreeConflictOverhead(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int groundY, int z
    ) {
        if (level instanceof ServerLevel) {
            return false;
        }
        int maxCheckY = Math.min(level.getMaxY() - 2, groundY + 26);
        for (int cy = groundY + 1; cy <= maxCheckY; cy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int px = x + dx;
                    int pz = z + dz;
                    if (!canWrite(level, center, px, cy, pz)) {
                        continue;
                    }
                    cursor.set(px, cy, pz);
                    BlockState st = level.getBlockState(cursor);
                    if (st.isAir()) {
                        continue;
                    }
                    // Reject any existing trunk/branch/mushroom-cap/structure within 2 blocks horizontally!
                    boolean craftedOrStructure = !isSoilOrRockBase(st) && !isReplaceableForTree(st);
                    if (isTreeTrunkBlock(st) || (st.getBlock() instanceof HugeMushroomBlock) || craftedOrStructure || (!isLeavesOrCapBlock(st) && isTreeOrStructureBlock(st))) {
                        return true;
                    }
                    // Reject any existing leaf/mushroom canopy directly overhead or within 1 block of the trunk!
                    if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && isLeavesOrCapBlock(st)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    static int findGroundY(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int refY, int z) {
        return findGroundYInternal(level, center, cursor, x, refY, z, false);
    }

    static int findSoilGroundY(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int refY, int z) {
        return findGroundYInternal(level, center, cursor, x, refY, z, true);
    }

    private static int findGroundYInternal(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int refY, int z, boolean soilOnly
    ) {
        boolean isSapling = level instanceof ServerLevel;
        if (!isSapling) {
            if (canWrite(level, center, x, refY, z)) {
                cursor.set(x, refY, z);
                BlockState atRef = level.getBlockState(cursor);
                if (isTreeOrStructureBlock(atRef) && !isLeavesOrCapBlock(atRef)) {
                    return Integer.MIN_VALUE;
                }
            }
            if (canWrite(level, center, x, refY - 1, z)) {
                cursor.set(x, refY - 1, z);
                BlockState belowRef = level.getBlockState(cursor);
                if (isTreeOrStructureBlock(belowRef)) {
                    return Integer.MIN_VALUE;
                }
            }
        }
        for (int dy = 3; dy >= -4; dy--) {
            int y = refY + dy;
            if (!canWrite(level, center, x, y + 1, z)) {
                continue;
            }
            cursor.set(x, y, z);
            BlockState ground = level.getBlockState(cursor);
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            boolean validGround = soilOnly ? isNaturalSoilOnly(ground) : isSoilOrRockBase(ground);
            if (validGround && isStrictSurfaceAboveGround(above, isSapling)) {
                if (!hasWorldgenTreeConflictOverhead(level, center, cursor, x, y, z)) {
                    return y;
                }
                return Integer.MIN_VALUE;
            }
        }
        return Integer.MIN_VALUE;
    }

    static boolean verifyAndAnchorFootprintGround(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int tx, int groundY, int tz, int trunkSpan, boolean soilOnly
    ) {
        if (level instanceof ServerLevel) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    cursor.set(tx + dx, groundY, tz + dz);
                    BlockState g = level.getBlockState(cursor);
                    if (!(soilOnly ? isNaturalSoilOnly(g) : isSoilOrRockBase(g))) {
                        return false;
                    }
                }
            }
            return true;
        }
        cursor.set(tx, groundY, tz);
        BlockState fillBase = level.getBlockState(cursor);
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                int px = tx + dx;
                int pz = tz + dz;
                if (!canWrite(level, center, px, groundY, pz)) {
                    return false;
                }
                cursor.set(px, groundY, pz);
                BlockState g = level.getBlockState(cursor);
                boolean okAtY = soilOnly ? isNaturalSoilOnly(g) : isSoilOrRockBase(g);
                if (!okAtY) {
                    // Allow 1-block gentle natural hillside step if groundY is air/grass and groundY-1 is valid natural ground
                    if (!isStrictSurfaceAboveGround(g, false) || !canWrite(level, center, px, groundY - 1, pz)) {
                        return false;
                    }
                    cursor.set(px, groundY - 1, pz);
                    BlockState below = level.getBlockState(cursor);
                    if (!(soilOnly ? isNaturalSoilOnly(below) : isSoilOrRockBase(below))) {
                        return false;
                    }
                }
                if (hasWorldgenTreeConflictOverhead(level, center, cursor, px, groundY, pz)) {
                    return false;
                }
            }
        }
        // Fill 1-block slope gaps under 2x2 trunks so no corner floats over air!
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                cursor.set(tx + dx, groundY, tz + dz);
                if (isStrictSurfaceAboveGround(level.getBlockState(cursor), false)) {
                    level.setBlock(cursor, fillBase, 2);
                }
            }
        }
        return true;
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
