package ddraig.net.entropica.block.biome44;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.entity.StormCapacitorBlockEntity;
import ddraig.net.entropica.item.biome44.StormCapacitorBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Storm Capacitor ({@code entropica:storm_capacitor}) — Galvanic copper, patina, and storm-andesite
 * Materia accumulator native to {@code 4.44 Storm-Swept Plains}.
 * <ul>
 *   <li>Stores {@code 0–200 Storm Materia} across {@code 5} visual gauge states ({@code charge_level = 0..4})
 *       and preserves its exact charge when mined, cloned, carried, or placed!</li>
 *   <li>Charges passively over time in Storm-Swept biomes, faster under rain &amp; thunderstorms,
 *       and surges {@code +100 Storm Materia} from direct or lightning-rod strikes.</li>
 *   <li>Emits Redstone &amp; comparator power ({@code 0–15}) proportional to stored Storm Materia and
 *       both accepts and supplies {@code Storm Materia} over vapor and liquid Materia pipe networks.</li>
 * </ul>
 */
public class StormCapacitorBlock extends BaseEntityBlock {

    public static final MapCodec<StormCapacitorBlock> CODEC = simpleCodec(StormCapacitorBlock::new);
    public static final IntegerProperty CHARGE_LEVEL = IntegerProperty.create("charge_level", 0, 4);

    private static final DustParticleOptions STORM_CYAN_DUST = new DustParticleOptions(0x4CE4FF, 0.65F);

    public StormCapacitorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE_LEVEL, 0));
    }

    public static int computeLightEmission(BlockState state) {
        if (!state.hasProperty(CHARGE_LEVEL)) {
            return 2;
        }
        return switch (state.getValue(CHARGE_LEVEL)) {
            case 0 -> 2;
            case 1 -> 5;
            case 2 -> 8;
            case 3 -> 11;
            default -> 14;
        };
    }

    public static int computeChargeLevel(int storedMateria) {
        if (storedMateria <= 0) {
            return 0;
        }
        if (storedMateria < 50) {
            return 1;
        }
        if (storedMateria < 100) {
            return 2;
        }
        if (storedMateria < 160) {
            return 3;
        }
        return 4;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE_LEVEL);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int stored = StormCapacitorBlockItem.getStoredMateria(context.getItemInHand());
        return this.defaultBlockState().setValue(CHARGE_LEVEL, computeChargeLevel(stored));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        int stored = StormCapacitorBlockItem.getStoredMateria(stack);
        if (stored > 0 && level.getBlockEntity(pos) instanceof StormCapacitorBlockEntity capacitor) {
            capacitor.setStoredMateria(stored);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof StormCapacitorBlockEntity capacitor && capacitor.getStoredMateria() > 0) {
            for (ItemStack drop : drops) {
                if (drop.is(this.asItem()) || drop.getItem() instanceof StormCapacitorBlockItem) {
                    StormCapacitorBlockItem.setStoredMateria(drop, capacitor.getStoredMateria());
                }
            }
        }
        return drops;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (level.getBlockEntity(pos) instanceof StormCapacitorBlockEntity capacitor && capacitor.getStoredMateria() > 0) {
            StormCapacitorBlockItem.setStoredMateria(stack, capacitor.getStoredMateria());
        }
        return stack;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StormCapacitorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        BlockEntityType<StormCapacitorBlockEntity> expected =
                (BlockEntityType<StormCapacitorBlockEntity>) BuiltInRegistries.BLOCK_ENTITY_TYPE
                        .getOptional(StormCapacitorBlockEntity.TYPE_ID)
                        .orElse(null);
        return expected != null ? createTickerHelper(type, expected, StormCapacitorBlockEntity::tick) : null;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof StormCapacitorBlockEntity capacitor) {
            return capacitor.getRedstoneOutput();
        }
        return switch (state.getValue(CHARGE_LEVEL)) {
            case 0 -> 0;
            case 1 -> 3;
            case 2 -> 7;
            case 3 -> 11;
            default -> 15;
        };
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof StormCapacitorBlockEntity capacitor) {
            return capacitor.getRedstoneOutput();
        }
        return 0;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        if (!isMoving) {
            level.updateNeighborsAt(pos, this);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof StormCapacitorBlockEntity capacitor) {
            if (capacitor.tryInteractWithItem(level, pos, player, hand, stack)) {
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof StormCapacitorBlockEntity capacitor) {
            capacitor.displayStatusToPlayer(player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        int chargeLevel = state.getValue(CHARGE_LEVEL);
        if (chargeLevel <= 0) {
            return;
        }
        int chance = Math.max(2, 7 - chargeLevel);
        if (random.nextInt(chance) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 1.02D + random.nextDouble() * 0.12D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            if (chargeLevel >= 2 && random.nextBoolean()) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                        x, y, z,
                        (random.nextDouble() - 0.5D) * 0.04D,
                        0.02D + random.nextDouble() * 0.03D,
                        (random.nextDouble() - 0.5D) * 0.04D);
            } else {
                level.addParticle(STORM_CYAN_DUST, x, y, z, 0.0D, 0.012D, 0.0D);
            }
        }
    }
}
