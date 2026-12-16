package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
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
 * Tree #2 Beyond Pines (Option B — Ancient Mire-Thorn Blight-Thorn Hawthorn, strictly 1x1x1 full cubes):
 * Supports both {@code 1x1} ({@code 8-11} blocks) and {@code 2x2} Ancient Mire-Thorn ({@code 11-15} blocks)
 * growth: a gnarled peat-umber trunk propped on full-cube arched mire root legs, branching outward into
 * four crooked full-cube limbs crowned by layered flat-topped pads of lichen-dusted {@code blight_thorn_leaves}.
 */
public class AncientMireThornHawthornFeature extends Feature<NoneFeatureConfiguration> {

    private final boolean mega;

    public AncientMireThornHawthornFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var logOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "blight_thorn_log"));
        var woodOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "blight_thorn_wood"));
        var leavesOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "blight_thorn_leaves"));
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
            int pad = this.mega ? 8 : 6;
            if (tx < center.getMinBlockX() - (16 - pad) || tx > center.getMaxBlockX() + (15 - pad)
                    || tz < center.getMinBlockZ() - (16 - pad) || tz > center.getMaxBlockZ() + (15 - pad)) {
                return false;
            }
        }

        int trunkSpan = this.mega ? 2 : 1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY;
        if (isSaplingGrowth) {
            groundY = origin.getY() - 1;
            if (!PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, trunkSpan, true)) {
                return false;
            }
        } else {
            groundY = PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
            if (groundY == Integer.MIN_VALUE
                    || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, trunkSpan, true)) {
                return false;
            }
        }

        int height = this.mega ? (10 + random.nextInt(4)) : (7 + random.nextInt(3));
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!isReplaceable(level.getBlockState(cursor))) {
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

        // 1. Full-Cube Arched Mire Root Legs around the base (exact Option B silhouette!)
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int startX = tx + (dir.getStepX() > 0 ? (trunkSpan - 1) : 0);
            int startZ = tz + (dir.getStepZ() > 0 ? (trunkSpan - 1) : 0);
            int dx = dir.getStepX();
            int dz = dir.getStepZ();

            // Step 1 out at y+2..y+1, Step 2 out at y+1..y-2 (arching mire stilt root!)
            setBlockSafe(level, center, cursor, startX + dx, groundY + 2, startZ + dz, woodY);
            setBlockSafe(level, center, cursor, startX + dx, groundY + 1, startZ + dz, woodY);
            setBlockSafe(level, center, cursor, startX + dx * 2, groundY + 1, startZ + dz * 2, woodY);
            setBlockSafe(level, center, cursor, startX + dx * 2, groundY, startZ + dz * 2, woodY);
            setBlockSafe(level, center, cursor, startX + dx * 2, groundY - 1, startZ + dz * 2, woodY);

            if (this.mega) {
                // Secondary diagonal corner root arch on 2x2 Ancient Mire-Thorn
                Direction side = dir.getClockWise();
                int cx = startX + dx + (side.getStepX() > 0 ? 1 : 0);
                int cz = startZ + dz + (side.getStepZ() > 0 ? 1 : 0);
                setBlockSafe(level, center, cursor, cx, groundY + 1, cz, woodY);
                setBlockSafe(level, center, cursor, cx + dx, groundY, cz + dz, woodY);
                setBlockSafe(level, center, cursor, cx + dx, groundY - 1, cz + dz, woodY);
            }
        }

        // 2. Gnarled Central Trunk rising from groundY + 1 up to fork height
        int forkY = Math.max(4, height - 3);
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                for (int dy = 1; dy <= forkY; dy++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, dy == 1 ? woodY : logY);
                }
            }
        }

        // 3. Four Staggered Crooked Outward Limbs + Central High Pad (exact Option B 4-pad + top-pad layout!)
        Direction[] dirs = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        int rot = random.nextInt(4);
        for (int i = 0; i < 4; i++) {
            Direction d = dirs[(rot + i) % 4];
            Direction twist = (i % 2 == 0) ? d.getClockWise() : d.getCounterClockWise();
            int limbStartY = groundY + forkY - (i % 2 == 0 ? 1 : 0);
            int reach = (this.mega ? 4 : 3) + (i == 0 ? 1 : 0);
            int rise = (i < 2) ? 2 : 3;
            int padRad = this.mega ? (i == 3 ? 3 : 2) : 2;

            int sx = tx + (d.getStepX() > 0 ? (trunkSpan - 1) : 0);
            int sz = tz + (d.getStepZ() > 0 ? (trunkSpan - 1) : 0);
            buildCrookedFullCubeLimb(level, center, cursor, sx, limbStartY, sz, d, twist, reach, rise, padRad, woodY, leaves);
        }

        // Tallest central-offset crown pad rising to `height`
        Direction topLean = dirs[rot];
        int topX = tx + topLean.getStepX();
        int topZ = tz + topLean.getStepZ();
        for (int y = groundY + forkY; y <= groundY + height; y++) {
            setBlockSafe(level, center, cursor, tx, y, tz, woodY);
            if (y >= groundY + forkY + 1) {
                setBlockSafe(level, center, cursor, topX, y, topZ, woodY);
            }
        }
        placeFlatThornPad(level, center, cursor, topX, groundY + height, topZ, this.mega ? 3 : 2, leaves);
        placeFlatThornPad(level, center, cursor, topX, groundY + height + 1, topZ, this.mega ? 2 : 1, leaves);

        // Very rare worldgen Materia-Echo Fruit hanging beneath an open Blight-Thorn canopy pad
        ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper.tryPlaceRareWorldgenEchoFruit(
                level, new BlockPos(topX, groundY + height, topZ), random, this.mega ? 14 : 22);

        return true;
    }

    private static void buildCrookedFullCubeLimb(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                 int sx, int sy, int sz, Direction mainDir, Direction twistDir,
                                                 int reach, int rise, int padRadius,
                                                 BlockState wood, BlockState leaves) {
        int cx = sx;
        int cy = sy;
        int cz = sz;
        for (int step = 1; step <= reach; step++) {
            cx += mainDir.getStepX();
            cz += mainDir.getStepZ();
            setBlockSafe(level, center, cursor, cx, cy, cz, wood);

            if (step == 2) {
                cx += twistDir.getStepX();
                cz += twistDir.getStepZ();
                setBlockSafe(level, center, cursor, cx, cy, cz, wood);
            }
            if (cy < sy + rise && (step >= 2 || reach <= 2)) {
                cy++;
                setBlockSafe(level, center, cursor, cx, cy, cz, wood);
            }
        }

        placeFlatThornPad(level, center, cursor, cx, cy, cz, padRadius, leaves);
        placeFlatThornPad(level, center, cursor, cx, cy + 1, cz, Math.max(1, padRadius - 1), leaves);
    }

    private static void placeFlatThornPad(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                          int cx, int cy, int cz, int radius, BlockState leaves) {
        for (int dx = -radius; dx <= radius + 1; dx++) {
            for (int dz = -radius; dz <= radius + 1; dz++) {
                if ((dx == -radius || dx == radius + 1) && (dz == -radius || dz == radius + 1)) {
                    continue;
                }
                double distSq = Math.pow(dx - 0.3D, 2) + Math.pow(dz - 0.3D, 2);
                if (distSq <= (radius + 0.55D) * (radius + 0.55D)) {
                    setLeafSafe(level, center, cursor, cx + dx, cy, cz + dz, leaves);
                }
            }
        }
    }

    private static boolean isReplaceable(BlockState state) {
        if (PonderosaSpireAmberPineFeature.isReplaceableForTree(state)) {
            return true;
        }
        return "blight_thorn_sapling".equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
    }

    private static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    private static void setLeafSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState leaves) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, leaves, 2);
            }
        }
    }
}
