package ddraig.net.entropica.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Builds 6-way directional {@link VoxelShape} lookup tables matching Minecraft blockstate
 * rotations around {@code [8, 8, 8]} ({@code facing=up} identity, {@code down} {@code x=180},
 * {@code north} {@code x=90}, {@code south} {@code x=90,y=180}, {@code west} {@code x=90,y=270},
 * {@code east} {@code x=90,y=90}).
 */
public final class DirectionalFloraShapes {

    private DirectionalFloraShapes() {
    }

    public static Map<Direction, VoxelShape> byFacing(double inset, double height) {
        double max = 16.0D - inset;
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        map.put(Direction.UP,    Block.box(inset, 0.0D, inset, max, height, max));
        map.put(Direction.DOWN,  Block.box(inset, 16.0D - height, inset, max, 16.0D, max));
        map.put(Direction.NORTH, Block.box(inset, inset, 16.0D - height, max, max, 16.0D));
        map.put(Direction.SOUTH, Block.box(inset, inset, 0.0D, max, max, height));
        map.put(Direction.WEST,  Block.box(16.0D - height, inset, inset, 16.0D, max, max));
        map.put(Direction.EAST,  Block.box(0.0D, inset, inset, height, max, max));
        return map;
    }
}
