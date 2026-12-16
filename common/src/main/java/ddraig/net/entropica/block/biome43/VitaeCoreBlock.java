package ddraig.net.entropica.block.biome43;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.entity.VitaeCoreBlockEntity;
import ddraig.net.entropica.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Vitae Core ({@code entropica:vitae_core}) — Multi-cuboid 3D {@code Aureate Calcite} &amp;
 * bronze-gold sanctuary core of {@code 4.43 Radiant Fields}.
 * <ul>
 *   <li><b>Strictly Materia-Powered</b>: Stores {@code 0–200} {@code Vitae} or {@code Overgrowth}
 *       Materia via pneumatic vapor pipes ({@code IVaporHandler}), hydraulic liquid Materia pipes
 *       ({@code ILiquidMateriaHandler}), or direct hand-fueling with {@code Vitae}/{@code Overgrowth}
 *       Ampoules &amp; Essences!</li>
 *   <li><b>Active ({@code lit = true}, {@code Light 12})</b>: Consumes {@code 5 Materia} per {@code 10s}
 *       while projecting a {@code 6m} healing &amp; toxin-cleansing sanctuary aura (plus sunlit gear mending).</li>
 *   <li><b>Dormant ({@code lit = false}, {@code Light 2})</b>: Suspends aura when {@code 0 Materia} remain.</li>
 * </ul>
 */
public class VitaeCoreBlock extends BaseEntityBlock {

    public static final MapCodec<VitaeCoreBlock> CODEC = simpleCodec(VitaeCoreBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2.5D, 0.0D, 2.5D, 13.5D, 2.2D, 13.5D),
            Block.box(3.8D, 2.2D, 3.8D, 12.2D, 3.6D, 12.2D),
            Block.box(3.2D, 2.2D, 3.2D, 5.0D, 12.5D, 5.0D),
            Block.box(11.0D, 2.2D, 3.2D, 12.8D, 12.5D, 5.0D),
            Block.box(3.2D, 2.2D, 11.0D, 5.0D, 12.5D, 12.8D),
            Block.box(11.0D, 2.2D, 11.0D, 12.8D, 12.5D, 12.8D),
            Block.box(3.2D, 12.5D, 3.2D, 12.8D, 14.2D, 12.8D),
            Block.box(5.8D, 5.0D, 5.8D, 10.2D, 11.8D, 10.2D)
    );

    public VitaeCoreBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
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
        return new VitaeCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (ModBlockEntities.VITAE_CORE_BE.isBound()) {
            return createTickerHelper(type, ModBlockEntities.VITAE_CORE_BE.get(), VitaeCoreBlockEntity::tick);
        }
        return null;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof VitaeCoreBlockEntity core) {
            if (core.tryInteractWithItem(level, pos, player, hand, stack)) {
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof VitaeCoreBlockEntity core) {
            core.displayStatusToPlayer(player);
        }
        return InteractionResult.SUCCESS;
    }
}
