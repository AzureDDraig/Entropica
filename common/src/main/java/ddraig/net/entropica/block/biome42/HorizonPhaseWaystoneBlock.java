package ddraig.net.entropica.block.biome42;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.entity.HorizonPhaseWaystoneBlockEntity;
import ddraig.net.entropica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Horizon Phase-Waystone ({@code entropica:horizon_phase_waystone}) — Model B
 * {@code Open-Crown Sanctuary Pedestal} of {@code 4.42 Void-Touched Grasslands} ({@code Light 11}).
 * <ul>
 *   <li>Up to {@code 4} activated Waystones within {@code 144} blocks automatically link into a local
 *       multi-node Phase Network (ordered highest-to-lowest across multi-floor Void dungeons &amp; bases).</li>
 *   <li><b>Gated Deeper Dungeon Nodes</b>: Deeper dungeon Waystones start dormant ({@code Activated = 0})
 *       and cannot be targeted until physically reached &amp; right-clicked to activate!</li>
 *   <li><b>Pick Up &amp; Craftable</b>: Can be crafted or mined &amp; picked up cleanly without Silk Touch;
 *       player-placed Waystones start activated immediately.</li>
 *   <li><b>Right-Click</b>: Activates a dormant Waystone, or blinks you (+ leashed friendly mobs within
 *       {@code 10} blocks) to the selected active partner Waystone!</li>
 *   <li><b>Sneak + Right-Click</b>: Cycles which active partner Waystone ({@code 1..3}) is targeted next.</li>
 * </ul>
 */
public class HorizonPhaseWaystoneBlock extends BaseEntityBlock {

    public static final MapCodec<HorizonPhaseWaystoneBlock> CODEC = simpleCodec(HorizonPhaseWaystoneBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 3.5D, 15.0D),
            Block.box(4.0D, 3.5D, 4.0D, 12.0D, 8.5D, 12.0D),
            Block.box(2.0D, 8.5D, 2.0D, 14.0D, 11.0D, 14.0D),
            Block.box(2.0D, 11.0D, 2.0D, 4.5D, 16.0D, 4.5D),
            Block.box(11.5D, 11.0D, 2.0D, 14.0D, 16.0D, 4.5D),
            Block.box(2.0D, 11.0D, 11.5D, 4.5D, 16.0D, 14.0D),
            Block.box(11.5D, 11.0D, 11.5D, 14.0D, 16.0D, 14.0D)
    );

    public HorizonPhaseWaystoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HorizonPhaseWaystoneBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (ModBlockEntities.HORIZON_PHASE_WAYSTONE_BE.isBound()) {
            return createTickerHelper(type, ModBlockEntities.HORIZON_PHASE_WAYSTONE_BE.get(), HorizonPhaseWaystoneBlockEntity::tick);
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (level.getBlockEntity(pos) instanceof HorizonPhaseWaystoneBlockEntity waystone) {
                waystone.onPlayerPlaced(serverLevel);
            }
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (level.getBlockEntity(pos) instanceof HorizonPhaseWaystoneBlockEntity waystone && waystone.isUnlocksDeepAbyss()) {
                // Prevent soft-locking the sealed deep abyss if a player mines Waystone #2 before right-clicking it!
                waystone.awakenDeepAbyssPartners(serverLevel);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof HorizonPhaseWaystoneBlockEntity waystone) {
            waystone.handlePlayerUse(level, pos, player);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
