package ddraig.net.entropica.block.biome22;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Geyser Sinter (entropica:geyser_sinter) — smooth cream-pearl & rose-mineral terraced
 * travertine deposited around hot springs in 3.22 Vaporous Alpine (Light 1, 0 bricks).
 * Immediately thaws frost underfoot (setTicksFrozen(0)) and conducts geothermal heat/steam
 * horizontally up to 3 blocks from a Steam Vent or Geyser Spout to power adjacent Vapor Condensers.
 */
public class GeyserSinterBlock extends Block {
    public static final MapCodec<GeyserSinterBlock> CODEC = simpleCodec(GeyserSinterBlock::new);
    public static final int MAX_STEAM_CONDUCTION_DISTANCE = 3;

    public GeyserSinterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        super.stepOn(level, pos, state, entity);
    }

    public static boolean isSinterBlock(BlockState state) {
        return state != null && ((ModBlocks.GEYSER_SINTER.isBound() && state.is(ModBlocks.GEYSER_SINTER.get()))
                || state.getBlock() instanceof GeyserSinterBlock);
    }

    public static boolean isPrimaryGeothermalVent(BlockState state) {
        if (state == null) {
            return false;
        }
        return (ModBlocks.STEAM_VENT.isBound() && state.is(ModBlocks.STEAM_VENT.get()))
                || (ModBlocks.GEYSER_SPOUT.isBound() && state.is(ModBlocks.GEYSER_SPOUT.get()))
                || state.getBlock() instanceof GeyserSpoutBlock;
    }

    /**
     * Checks whether {@code targetPos} (e.g. a {@code VaporCondenserBlock}) receives geothermal
     * steam conducted laterally up to {@code maxSinterBlocks} (default 3) contiguous
     * {@link GeyserSinterBlock} blocks from an adjacent {@code SteamVent} or {@code GeyserSpout}.
     */
    public static boolean conductsSteamTo(Level level, BlockPos targetPos, int maxSinterBlocks) {
        if (level == null || targetPos == null || maxSinterBlocks <= 0) {
            return false;
        }
        Queue<ConductionStep> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos adjPos = targetPos.relative(dir);
            if (isSinterBlock(level.getBlockState(adjPos))) {
                BlockPos imm = adjPos.immutable();
                visited.add(imm);
                queue.add(new ConductionStep(imm, 1));
            }
        }
        // Also allow sinter directly beneath the condenser conducting horizontally from a vent
        BlockPos belowTarget = targetPos.below();
        if (isSinterBlock(level.getBlockState(belowTarget)) && visited.add(belowTarget.immutable())) {
            queue.add(new ConductionStep(belowTarget.immutable(), 1));
        }

        while (!queue.isEmpty()) {
            ConductionStep cur = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos checkPos = cur.pos().relative(dir);
                if (isPrimaryGeothermalVent(level.getBlockState(checkPos))) {
                    return true;
                }
            }
            if (cur.distance() < maxSinterBlocks) {
                for (Direction horiz : Direction.Plane.HORIZONTAL) {
                    BlockPos nextPos = cur.pos().relative(horiz);
                    if (!visited.contains(nextPos) && isSinterBlock(level.getBlockState(nextPos))) {
                        BlockPos imm = nextPos.immutable();
                        visited.add(imm);
                        queue.add(new ConductionStep(imm, cur.distance() + 1));
                    }
                }
            }
        }
        return false;
    }

    private record ConductionStep(BlockPos pos, int distance) {
    }
}
