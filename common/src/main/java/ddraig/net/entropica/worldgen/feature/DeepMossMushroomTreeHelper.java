package ddraig.net.entropica.worldgen.feature;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome37.DeepMossMushroomCapBlock;
import ddraig.net.entropica.block.biome37.DeepMossMushroomGillBlock;
import ddraig.net.entropica.block.biome37.DeepMossType;
import ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared generator for color-matched subterranean Deep-Moss Mushroom Trees across all {@code 11}
 * {@link DeepMossType} strains ({@code Normal} verdant green, {@code 5} matte Deep Moss colors, and
 * {@code 5} vibrant Glowing Deep Moss variants). Used both by rare underground cave worldgen
 * ({@link SubterraneanDeepMossGrottoFeature}) and by Bone Meal growth on {@code entropica:deep_moss_mushroom}.
 */
public final class DeepMossMushroomTreeHelper {

    public static final int UPDATE_WORLDGEN = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    public static final int UPDATE_LIVE = Block.UPDATE_ALL;

    private DeepMossMushroomTreeHelper() {
    }

    public static Block resolveModBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }

    public static BlockState stemState(Direction.Axis axis) {
        BlockState st = resolveModBlock("deep_moss_mushroom_stem", Blocks.MUSHROOM_STEM).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState hyphaeState(Direction.Axis axis) {
        BlockState st = resolveModBlock("deep_moss_mushroom_hyphae", Blocks.MUSHROOM_STEM).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState poreState() {
        return resolveModBlock("deep_moss_mushroom_pore_block", Blocks.MUSHROOM_STEM).defaultBlockState();
    }

    public static BlockState capState(DeepMossType strain) {
        BlockState st = resolveModBlock("deep_moss_mushroom_cap_block", Blocks.RED_MUSHROOM_BLOCK).defaultBlockState();
        return st.hasProperty(DeepMossMushroomCapBlock.MOSS_TYPE)
                ? st.setValue(DeepMossMushroomCapBlock.MOSS_TYPE, strain)
                : st;
    }

    public static BlockState gillState(DeepMossType strain) {
        BlockState st = resolveModBlock("deep_moss_mushroom_gill_block", Blocks.SHROOMLIGHT).defaultBlockState();
        return st.hasProperty(DeepMossMushroomGillBlock.MOSS_TYPE)
                ? st.setValue(DeepMossMushroomGillBlock.MOSS_TYPE, strain)
                : st;
    }

    public static BlockState smallMushroomState(DeepMossType strain) {
        BlockState st = resolveModBlock("deep_moss_mushroom", Blocks.BROWN_MUSHROOM).defaultBlockState();
        return st.hasProperty(DeepMossMushroomCapBlock.MOSS_TYPE)
                ? st.setValue(DeepMossMushroomCapBlock.MOSS_TYPE, strain)
                : st;
    }

    public static boolean isWithinWriteWindow(ChunkPos center, int x, int z) {
        int minX = (center.x - 1) << 4;
        int maxX = ((center.x + 1) << 4) + 15;
        int minZ = (center.z - 1) << 4;
        int maxZ = ((center.z + 1) << 4) + 15;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public static boolean isDryReplaceable(BlockState state) {
        if (state == null) {
            return false;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.isAir() || state.canBeReplaced()) {
            return true;
        }
        Block b = state.getBlock();
        if (b instanceof LeavesBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(b).getPath();
        if ("deep_moss_mushroom".equals(path)
                || path.endsWith("_mushroom")
                || path.endsWith("_sapling")
                || path.endsWith("_leaves")
                || path.contains("clover")
                || path.contains("lily")
                || path.contains("orchid")
                || path.contains("lichen")) {
            return true;
        }
        try {
            return state.is(net.minecraft.tags.BlockTags.LEAVES)
                    || state.is(net.minecraft.tags.BlockTags.SAPLINGS)
                    || state.is(net.minecraft.tags.BlockTags.REPLACEABLE_BY_TREES);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isSolidNaturalRockOrSoil(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isDryReplaceable(state)
                && !PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(state);
    }

    public static int measureDryClearance(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                          int x, int groundY, int z, int maxScan) {
        int clear = 0;
        for (int dy = 1; dy <= maxScan; dy++) {
            int y = groundY + dy;
            if (y >= level.getMaxY() - 2) {
                break;
            }
            cursor.set(x, y, z);
            if (isDryReplaceable(level.getBlockState(cursor))) {
                clear++;
            } else {
                break;
            }
        }
        return clear;
    }

    /**
     * Grows a color-matched Deep-Moss Mushroom Tree when a player uses Bone Meal on
     * {@code entropica:deep_moss_mushroom}.
     */
    public static boolean growFromSapling(ServerLevel level, RandomSource random,
                                          BlockPos saplingPos, BlockState saplingState,
                                          DeepMossType strain) {
        int tx = saplingPos.getX();
        int groundY = saplingPos.getY() - 1;
        int tz = saplingPos.getZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int clearance = measureDryClearance(level, cursor, tx, groundY, tz, 18);
        if (clearance < 6) {
            return false;
        }

        level.setBlock(saplingPos, Blocks.AIR.defaultBlockState(), UPDATE_LIVE);
        boolean placed = placeMushroomTreeInternal(
                level, null, cursor, random, tx, groundY, tz, clearance, strain, true
        );
        if (!placed) {
            level.setBlock(saplingPos, saplingState, UPDATE_LIVE);
            return false;
        }
        return true;
    }

    /**
     * Places a subterranean color-matched Deep-Moss Mushroom Tree during cave generation.
     */
    public static boolean placeCaveMushroomTree(WorldGenLevel level, ChunkPos center,
                                                BlockPos.MutableBlockPos cursor,
                                                RandomSource random,
                                                int tx, int groundY, int tz,
                                                int clearance, DeepMossType strain) {
        if (clearance < 7) {
            return false;
        }
        return placeMushroomTreeInternal(
                level, center, cursor, random, tx, groundY, tz, clearance, strain, false
        );
    }

    private static boolean placeMushroomTreeInternal(WorldGenLevel level,
                                                     ChunkPos center,
                                                     BlockPos.MutableBlockPos cursor,
                                                     RandomSource random,
                                                     int tx, int groundY, int tz,
                                                     int clearance,
                                                     DeepMossType strain,
                                                     boolean liveGrowth) {
        int maxAllowedHeight = Math.min(13, clearance - 2);
        if (maxAllowedHeight < 4) {
            return false;
        }

        // Verify trunk column is dry and clear of other tree trunks
        for (int dy = 1; dy <= maxAllowedHeight; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Choose one of 3 organic cave mushroom silhouettes fitting the headroom
        int styleRoll = random.nextInt(100);
        if (clearance >= 11 && styleRoll < 34) {
            int h = Mth.clamp(8 + random.nextInt(4), 7, maxAllowedHeight);
            return placeTieredShelfCluster(level, center, cursor, random, tx, groundY, tz, h, strain, liveGrowth);
        } else if (clearance >= 9 && styleRoll < 68) {
            int h = Mth.clamp(6 + random.nextInt(4), 6, Math.min(10, maxAllowedHeight - 1));
            return placeSubterraneanBellCap(level, center, cursor, random, tx, groundY, tz, h, strain, liveGrowth);
        } else {
            int h = Mth.clamp(5 + random.nextInt(4), 4, maxAllowedHeight);
            return placeCurvedCaveParasol(level, center, cursor, random, tx, groundY, tz, h, strain, liveGrowth);
        }
    }

    /**
     * Silhouette 1: Slender Curved Cave-Parasol — rises from buttressed hyphae toes, bends gracefully
     * mid-stalk with all-bark hyphae elbows, and opens into a domed color-matched parasol canopy
     * lined underneath with pleated gill blocks.
     */
    private static boolean placeCurvedCaveParasol(WorldGenLevel level, ChunkPos center,
                                                  BlockPos.MutableBlockPos cursor,
                                                  RandomSource random,
                                                  int tx, int groundY, int tz,
                                                  int height, DeepMossType strain,
                                                  boolean liveGrowth) {
        Direction leanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int bendY = Math.max(2, height / 2);
        int cx = tx + leanDir.getStepX();
        int cz = tz + leanDir.getStepZ();

        // Check leaned upper stalk clearance; fall back to straight stalk if cave wall blocks lean
        boolean canLean = height >= 5;
        if (canLean) {
            for (int dy = bendY; dy <= height + 1; dy++) {
                if (center != null && !isWithinWriteWindow(center, cx, cz)) {
                    canLean = false;
                    break;
                }
                cursor.set(cx, groundY + dy, cz);
                if (!isDryReplaceable(level.getBlockState(cursor))) {
                    canLean = false;
                    break;
                }
            }
        }
        if (!canLean) {
            cx = tx;
            cz = tz;
        }

        BlockState stemY = stemState(Direction.Axis.Y);
        BlockState hyphaeY = hyphaeState(Direction.Axis.Y);
        BlockState pore = poreState();
        BlockState cap = capState(strain);
        BlockState gill = gillState(strain);
        int flags = liveGrowth ? UPDATE_LIVE : UPDATE_WORLDGEN;

        // Cushion root base so adjacent exposed Overgrown Deepslate stays unobstructed
        if (!liveGrowth) {
            setHard(level, center, cursor, tx, groundY, tz, strain.resolveMossBlock().defaultBlockState(), flags);
        }

        // Root toes
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (dir == leanDir.getOpposite() || random.nextInt(3) == 0) {
                int rx = tx + dir.getStepX();
                int rz = tz + dir.getStepZ();
                cursor.set(rx, groundY, rz);
                if (isSolidNaturalRockOrSoil(level.getBlockState(cursor))) {
                    setSoft(level, center, cursor, rx, groundY + 1, rz, hyphaeY, flags);
                }
            }
        }

        // Lower & upper stalk with smooth hyphae bend elbow
        if (canLean) {
            for (int dy = 1; dy < bendY; dy++) {
                setHard(level, center, cursor, tx, groundY + dy, tz, stemY, flags);
            }
            setHard(level, center, cursor, tx, groundY + bendY, tz, hyphaeY, flags);
            setHard(level, center, cursor, cx, groundY + bendY, cz, hyphaeY, flags);
            for (int dy = bendY + 1; dy <= height; dy++) {
                setHard(level, center, cursor, cx, groundY + dy, cz, stemY, flags);
            }
        } else {
            for (int dy = 1; dy <= height; dy++) {
                setHard(level, center, cursor, tx, groundY + dy, tz, stemY, flags);
            }
        }

        // Domed Parasol Canopy centered at (cx, groundY + height, cz)
        int capY = groundY + height;
        boolean wideCap = height >= 6;
        int rad = wideCap ? 3 : 2;

        // Under-rim scalloped skirt & glowing/pleated gills at capY - 1
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int dSq = dx * dx + dz * dz;
                if (wideCap) {
                    if (dSq >= 8 && dSq <= 10) {
                        setCanopySoft(level, center, cursor, cx + dx, capY - 1, cz + dz, cap, liveGrowth, flags);
                    } else if (dSq >= 2 && dSq <= 5) {
                        setCanopySoft(level, center, cursor, cx + dx, capY - 1, cz + dz, gill, liveGrowth, flags);
                    }
                } else {
                    if (dSq == 4 || dSq == 5) {
                        setCanopySoft(level, center, cursor, cx + dx, capY - 1, cz + dz, cap, liveGrowth, flags);
                    } else if (dSq <= 2) {
                        setCanopySoft(level, center, cursor, cx + dx, capY - 1, cz + dz, gill, liveGrowth, flags);
                    }
                }
            }
        }

        // Main parasol deck at capY
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int dSq = dx * dx + dz * dz;
                int maxSq = wideCap ? 8 : 4;
                if (dSq <= maxSq) {
                    boolean outerEdge = wideCap ? (dSq >= 4) : (dSq >= 2);
                    setCanopySoft(level, center, cursor, cx + dx, capY, cz + dz, outerEdge ? cap : pore, liveGrowth, flags);
                }
            }
        }

        // Domed crown at capY + 1
        int crownRad = wideCap ? 2 : 1;
        for (int dx = -crownRad; dx <= crownRad; dx++) {
            for (int dz = -crownRad; dz <= crownRad; dz++) {
                int dSq = dx * dx + dz * dz;
                if (dSq <= (wideCap ? 4 : 1)) {
                    setCanopySoft(level, center, cursor, cx + dx, capY + 1, cz + dz, cap, liveGrowth, flags);
                }
            }
        }
        if (wideCap) {
            setCanopySoft(level, center, cursor, cx, capY + 2, cz, cap, liveGrowth, flags);
        }
        return true;
    }

    /**
     * Silhouette 2: Deep Subterranean Bell-Cap — tall cave bell-mushroom with hanging gill pleats
     * peeking beneath a rounded bell skirt and cushioned pore core.
     */
    private static boolean placeSubterraneanBellCap(WorldGenLevel level, ChunkPos center,
                                                    BlockPos.MutableBlockPos cursor,
                                                    RandomSource random,
                                                    int tx, int groundY, int tz,
                                                    int height, DeepMossType strain,
                                                    boolean liveGrowth) {
        BlockState stemY = stemState(Direction.Axis.Y);
        BlockState hyphaeY = hyphaeState(Direction.Axis.Y);
        BlockState pore = poreState();
        BlockState cap = capState(strain);
        BlockState gill = gillState(strain);
        int flags = liveGrowth ? UPDATE_LIVE : UPDATE_WORLDGEN;

        if (!liveGrowth) {
            setHard(level, center, cursor, tx, groundY, tz, strain.resolveMossBlock().defaultBlockState(), flags);
        }

        for (int dy = 1; dy <= height; dy++) {
            setHard(level, center, cursor, tx, groundY + dy, tz, stemY, flags);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + dir.getStepX();
            int rz = tz + dir.getStepZ();
            cursor.set(rx, groundY, rz);
            if (isSolidNaturalRockOrSoil(level.getBlockState(cursor))) {
                setSoft(level, center, cursor, rx, groundY + 1, rz, hyphaeY, flags);
                if (random.nextBoolean()) {
                    setSoft(level, center, cursor, rx, groundY + 2, rz, hyphaeY, flags);
                }
            }
        }

        int bellRimY = groundY + height - 2;

        // Hanging gill pleats below bell rim
        int[][] gillDrops = {
                {-2, 0}, {2, 0}, {0, -2}, {0, 2},
                {-1, -1}, {1, -1}, {-1, 1}, {1, 1},
                {-1, 0}, {1, 0}, {0, -1}, {0, 1}
        };
        for (int[] off : gillDrops) {
            setCanopySoft(level, center, cursor, tx + off[0], bellRimY - 1, tz + off[1], gill, liveGrowth, flags);
        }

        // Rounded 7x7 lower bell skirt wrapping gill vault
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int absX = Math.abs(dx);
                int absZ = Math.abs(dz);
                if (absX == 3 && absZ >= 2 || absZ == 3 && absX >= 2) {
                    continue;
                }
                boolean outerRing = absX == 3 || absZ == 3 || (absX == 2 && absZ == 2);
                setCanopySoft(level, center, cursor, tx + dx, bellRimY, tz + dz, outerRing ? cap : gill, liveGrowth, flags);
            }
        }

        // Mid-bell walls around spongy pore core
        for (int layer = 1; layer <= 2; layer++) {
            int y = bellRimY + layer;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0 && layer == 1) {
                        continue;
                    }
                    int absX = Math.abs(dx);
                    int absZ = Math.abs(dz);
                    if (layer == 2 && absX == 2 && absZ == 2) {
                        continue;
                    }
                    boolean outer = absX == 2 || absZ == 2;
                    setCanopySoft(level, center, cursor, tx + dx, y, tz + dz, outer ? cap : pore, liveGrowth, flags);
                }
            }
        }

        // Upper bell crown
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setCanopySoft(level, center, cursor, tx + dx, bellRimY + 3, tz + dz, cap, liveGrowth, flags);
            }
        }
        setCanopySoft(level, center, cursor, tx, bellRimY + 4, tz, cap, liveGrowth, flags);
        return true;
    }

    /**
     * Silhouette 3: Tiered Shelf-Cluster Canopy — tall primary mushroom canopy paired with a smaller
     * side-branching offshoot mushroom {@code 3-4} blocks lower on an angled hyphae arm.
     */
    private static boolean placeTieredShelfCluster(WorldGenLevel level, ChunkPos center,
                                                   BlockPos.MutableBlockPos cursor,
                                                   RandomSource random,
                                                   int tx, int groundY, int tz,
                                                   int height, DeepMossType strain,
                                                   boolean liveGrowth) {
        if (!placeCurvedCaveParasol(level, center, cursor, random, tx, groundY, tz, height, strain, liveGrowth)) {
            return false;
        }

        BlockState hyphaeY = hyphaeState(Direction.Axis.Y);
        BlockState cap = capState(strain);
        BlockState gill = gillState(strain);
        int flags = liveGrowth ? UPDATE_LIVE : UPDATE_WORLDGEN;

        Direction armDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int armBaseY = groundY + Math.max(3, height - 4);
        int ax1 = tx + armDir.getStepX();
        int az1 = tz + armDir.getStepZ();
        int ax2 = tx + armDir.getStepX() * 2;
        int az2 = tz + armDir.getStepZ() * 2;

        if (center != null && !isWithinWriteWindow(center, ax2, az2)) {
            return true;
        }
        cursor.set(ax2, armBaseY + 1, az2);
        if (!isDryReplaceable(level.getBlockState(cursor))) {
            return true;
        }

        setSoft(level, center, cursor, ax1, armBaseY, az1, hyphaeY, flags);
        setSoft(level, center, cursor, ax2, armBaseY, az2, hyphaeY, flags);
        setSoft(level, center, cursor, ax2, armBaseY + 1, az2, gill, flags);

        // Mini 3x3 offshoot cap at armBaseY + 1 & crown at armBaseY + 2
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                setCanopySoft(level, center, cursor, ax2 + dx, armBaseY + 1, az2 + dz, cap, liveGrowth, flags);
            }
        }
        setCanopySoft(level, center, cursor, ax2, armBaseY + 2, az2, cap, liveGrowth, flags);
        for (Direction card : Direction.Plane.HORIZONTAL) {
            setCanopySoft(level, center, cursor, ax2 + card.getStepX(), armBaseY + 2, az2 + card.getStepZ(), cap, liveGrowth, flags);
        }
        return true;
    }

    private static void setHard(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                int x, int y, int z, BlockState state, int flags) {
        if (y <= level.getMinY() || y >= level.getMaxY() - 1) {
            return;
        }
        if (center != null && !isWithinWriteWindow(center, x, z)) {
            return;
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, state, flags);
    }

    private static void setSoft(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                int x, int y, int z, BlockState state, int flags) {
        if (y <= level.getMinY() || y >= level.getMaxY() - 1) {
            return;
        }
        if (center != null && !isWithinWriteWindow(center, x, z)) {
            return;
        }
        cursor.set(x, y, z);
        if (isDryReplaceable(level.getBlockState(cursor))) {
            level.setBlock(cursor, state, flags);
        }
    }

    private static void setCanopySoft(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                      int x, int y, int z, BlockState state, boolean liveGrowth, int flags) {
        if (y <= level.getMinY() || y >= level.getMaxY() - 1) {
            return;
        }
        if (center != null && !isWithinWriteWindow(center, x, z)) {
            return;
        }
        cursor.set(x, y, z);
        if (!isDryReplaceable(level.getBlockState(cursor))) {
            return;
        }
        if (!liveGrowth) {
            // Avoid embedding mushroom caps flush into solid cave ceiling rock right above
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isSolidNaturalRockOrSoil(above)) {
                cursor.set(x, y - 1, z);
                if (isSolidNaturalRockOrSoil(level.getBlockState(cursor))) {
                    return;
                }
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, state, flags);
    }
}
