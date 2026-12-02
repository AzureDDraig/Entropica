package ddraig.net.entropica.worldgen.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * Deterministic worldgen helper that computes and applies {@link CrossCollisionBlock#NORTH},
 * {@link CrossCollisionBlock#EAST}, {@link CrossCollisionBlock#SOUTH}, and
 * {@link CrossCollisionBlock#WEST} connection states on all {@link FenceBlock}s placed inside a
 * feature or structure volume so adjacent fences, fence gates, and solid posts/walls always
 * connect cleanly instead of standing as isolated posts.
 */
public final class FenceConnectionHelper {

    private FenceConnectionHelper() {}

    public static void connectFencesInBox(WorldGenLevel level, BoundingBox box) {
        if (level == null || box == null) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = box.minY(); y <= box.maxY(); y++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                for (int x = box.minX(); x <= box.maxX(); x++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.getBlock() instanceof FenceBlock fence) {
                        BlockState connected = computeConnectedFenceState(level, cursor, state, fence);
                        if (connected != state) {
                            level.setBlock(cursor.immutable(), connected, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    public static void connectFencesAround(WorldGenLevel level, BlockPos center, int rx, int ry, int rz) {
        if (level == null || center == null) {
            return;
        }
        connectFencesInBox(level, new BoundingBox(
                center.getX() - rx, center.getY() - ry, center.getZ() - rz,
                center.getX() + rx, center.getY() + ry, center.getZ() + rz
        ));
    }

    public static BlockState computeConnectedFenceState(
            WorldGenLevel level, BlockPos pos, BlockState fenceState, FenceBlock fenceBlock) {
        boolean north = canFenceConnectTo(level, pos, fenceState, Direction.NORTH);
        boolean east  = canFenceConnectTo(level, pos, fenceState, Direction.EAST);
        boolean south = canFenceConnectTo(level, pos, fenceState, Direction.SOUTH);
        boolean west  = canFenceConnectTo(level, pos, fenceState, Direction.WEST);
        return fenceState
                .setValue(CrossCollisionBlock.NORTH, north)
                .setValue(CrossCollisionBlock.EAST, east)
                .setValue(CrossCollisionBlock.SOUTH, south)
                .setValue(CrossCollisionBlock.WEST, west);
    }

    public static boolean canFenceConnectTo(
            WorldGenLevel level, BlockPos fencePos, BlockState fenceState, Direction dir) {
        BlockPos neighborPos = fencePos.relative(dir);
        BlockState neighbor = level.getBlockState(neighborPos);
        if (neighbor.isAir()) {
            return false;
        }
        Block nb = neighbor.getBlock();
        if (nb instanceof FenceBlock) {
            boolean selfNether = BuiltInNameContainsNether(fenceState);
            boolean otherNether = BuiltInNameContainsNether(neighbor);
            return selfNether == otherNether;
        }
        if (nb instanceof FenceGateBlock) {
            return FenceGateBlock.connectsToDirection(neighbor, dir)
                    || (neighbor.hasProperty(HorizontalDirectionalBlock.FACING)
                    && neighbor.getValue(HorizontalDirectionalBlock.FACING).getClockWise().getAxis() == dir.getAxis());
        }
        if (nb instanceof CrossCollisionBlock
                || nb instanceof WallBlock
                || nb instanceof SlabBlock
                || nb instanceof StairBlock
                || nb instanceof LanternBlock
                || nb instanceof TorchBlock
                || nb instanceof BushBlock
                || nb instanceof TrapDoorBlock
                || nb instanceof DoorBlock) {
            return false;
        }
        try {
            if (neighbor.isFaceSturdy(level, neighborPos, dir.getOpposite())) {
                return true;
            }
        } catch (Throwable ignored) {
            // Headless proxy WorldGenLevels may not back full BlockGetter shape queries
        }
        return neighbor.blocksMotion() || !neighbor.getCollisionShape(level, neighborPos).isEmpty();
    }

    private static boolean BuiltInNameContainsNether(BlockState state) {
        var key = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key != null && key.getPath().contains("nether_brick");
    }
}
