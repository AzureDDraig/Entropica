package ddraig.net.entropica.block.biome47;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.entity.AmberSapCondenserBlockEntity;
import ddraig.net.entropica.item.biome47.AmberSapCondenserBlockItem;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * I2-A — Amber Sap-Condenser ({@code entropica:amber_sap_condenser}) — Tiered dark-slate, copper,
 * {@code Amber-Wood}, and living {@code Vitae Moss} bio-filter condenser drum (sister machine to
 * {@code Biomass Capacitor} and {@code Vapor Condenser}).
 * <ul>
 *   <li><b>Overgrowth-Biome Locked</b>: Its living {@code Vitae Moss} intake pads ONLY condense sap in
 *       biomes that have {@code Overgrowth} Materia in their biome list ({@code #entropica:is_overgrowth}
 *       / {@code GrotSpawnRegistry} Overgrowth pool). Outside Overgrowth biomes, passive condensation is
 *       dormant ({@code Stage 0 = Light 0} when empty).</li>
 *   <li>Stores {@code 0–200 Oasis Materia} across {@code 5} sight-glass levels ({@code charge_level = 0..4},
 *       {@code Light 0 -> 12}), connects bidirectionally to Vapor/Fumus &amp; Liquid Materia pipes via
 *       {@code 4} side + {@code 1} top copper port collars, outputs {@code 0–15} Redstone &amp; comparator
 *       signal, and projects a {@code 12}-block warm spring sanctuary aura while active in Overgrowth biomes.</li>
 * </ul>
 */
public class AmberSapCondenserBlock extends BaseEntityBlock {

    public static final MapCodec<AmberSapCondenserBlock> CODEC = simpleCodec(AmberSapCondenserBlock::new);
    public static final IntegerProperty CHARGE_LEVEL = IntegerProperty.create("charge_level", 0, 4);

    // Exact tiered Entropica machine drum silhouette matching Model I2-A (biomass_capacitor / vapor_condenser family)
    public static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 3.0D, 15.0D),
            Block.box(1.75D, 3.0D, 1.75D, 14.25D, 12.0D, 14.25D),
            Block.box(2.0D, 12.0D, 2.0D, 14.0D, 15.0D, 14.0D),
            Block.box(5.0D, 15.0D, 5.0D, 11.0D, 16.0D, 11.0D)
    );

    private static final DustParticleOptions AMBER_SAP_DUST = new DustParticleOptions(0xF59E0B, 0.60F);
    private static final DustParticleOptions MOSS_FILTER_DUST = new DustParticleOptions(0x8AC44B, 0.55F);

    public AmberSapCondenserBlock(Properties properties) {
        super(properties
                .lightLevel(AmberSapCondenserBlock::computeLightEmission)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE_LEVEL, 0));
    }

    public static int computeLightEmission(BlockState state) {
        if (!state.hasProperty(CHARGE_LEVEL)) {
            return 0;
        }
        return switch (state.getValue(CHARGE_LEVEL)) {
            case 0 -> 0;
            case 1 -> 3;
            case 2 -> 6;
            case 3 -> 9;
            default -> 12;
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int stored = AmberSapCondenserBlockItem.getStoredMateria(context.getItemInHand());
        return this.defaultBlockState().setValue(CHARGE_LEVEL, computeChargeLevel(stored));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        int stored = AmberSapCondenserBlockItem.getStoredMateria(stack);
        if (stored > 0 && level.getBlockEntity(pos) instanceof AmberSapCondenserBlockEntity condenser) {
            condenser.setStoredMateria(stored);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof AmberSapCondenserBlockEntity condenser && condenser.getStoredMateria() > 0) {
            for (ItemStack drop : drops) {
                if (drop.is(this.asItem()) || drop.getItem() instanceof AmberSapCondenserBlockItem) {
                    AmberSapCondenserBlockItem.setStoredMateria(drop, condenser.getStoredMateria());
                }
            }
        }
        return drops;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (level.getBlockEntity(pos) instanceof AmberSapCondenserBlockEntity condenser && condenser.getStoredMateria() > 0) {
            AmberSapCondenserBlockItem.setStoredMateria(stack, condenser.getStoredMateria());
        }
        return stack;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AmberSapCondenserBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        BlockEntityType<AmberSapCondenserBlockEntity> expected =
                (BlockEntityType<AmberSapCondenserBlockEntity>) BuiltInRegistries.BLOCK_ENTITY_TYPE
                        .getOptional(AmberSapCondenserBlockEntity.TYPE_ID)
                        .orElse(null);
        return expected != null ? createTickerHelper(type, expected, AmberSapCondenserBlockEntity::serverTick) : null;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof AmberSapCondenserBlockEntity condenser) {
            return condenser.getRedstoneOutput();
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
        if (level.getBlockEntity(pos) instanceof AmberSapCondenserBlockEntity condenser) {
            return condenser.getRedstoneOutput();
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
        if (level.getBlockEntity(pos) instanceof AmberSapCondenserBlockEntity condenser) {
            if (condenser.tryInteractWithItem(level, pos, player, hand, stack)) {
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AmberSapCondenserBlockEntity condenser) {
            condenser.displayStatusToPlayer(level, pos, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        int chargeLevel = state.getValue(CHARGE_LEVEL);
        boolean activeBiome = AmberSapCondenserBlockEntity.isOvergrowthMateriaBiome(level, pos);
        if (!activeBiome) {
            return;
        }
        if (chargeLevel <= 0) {
            if (random.nextInt(12) == 0) {
                level.addParticle(MOSS_FILTER_DUST,
                        pos.getX() + 0.30D + random.nextDouble() * 0.40D,
                        pos.getY() + 0.94D,
                        pos.getZ() + 0.30D + random.nextDouble() * 0.40D,
                        0.0D, 0.008D, 0.0D);
            }
            return;
        }
        int chance = Math.max(2, 7 - chargeLevel);
        if (random.nextInt(chance) == 0) {
            double x = pos.getX() + 0.28D + random.nextDouble() * 0.44D;
            double y = pos.getY() + 0.42D + random.nextDouble() * 0.56D;
            double z = pos.getZ() + 0.28D + random.nextDouble() * 0.44D;
            if (chargeLevel >= 3 && random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.DRIPPING_HONEY,
                        pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D,
                        0.0D, 0.0D, 0.0D);
            } else {
                level.addParticle(random.nextBoolean() ? AMBER_SAP_DUST : MOSS_FILTER_DUST,
                        x, y, z, 0.0D, 0.009D, 0.0D);
            }
        }
    }
}
