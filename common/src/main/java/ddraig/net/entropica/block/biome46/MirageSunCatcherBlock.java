package ddraig.net.entropica.block.biome46;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.entity.MirageSunCatcherBlockEntity;
import ddraig.net.entropica.item.biome46.MirageSunCatcherBlockItem;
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
 * Mirage Sun-Catcher ({@code entropica:mirage_sun_catcher}) — Sculpted open mossy-gold and quartz
 * optical condenser native to {@code 4.46 Shimmering Glade}.
 * <ul>
 *   <li>Stores {@code 0–200 Mirage Materia} across {@code 5} visual prism stages ({@code charge_level = 0..4})
 *       with smooth light emission scaling from {@code Light 2} empty to {@code Light 12} full, preserving
 *       its exact charge when mined, cloned, carried, or placed.</li>
 *   <li>Condenses Mirage Materia passively under open daytime sky (accelerated in Shimmering Glade / Mirage
 *       biomes and by nearby Shimmering Mirage Blossoms &amp; Sun-Dew Prism-Lilies).</li>
 *   <li>Outputs {@code 0–15} Redstone &amp; comparator signal proportional to stored Mirage Materia,
 *       connects bidirectionally to Vapor/Fumus &amp; Liquid Materia pipes, and passively purges
 *       {@code entropica:double_vision} on players within {@code 12} blocks while charged ({@code >= 20}).</li>
 * </ul>
 */
public class MirageSunCatcherBlock extends BaseEntityBlock {

    public static final MapCodec<MirageSunCatcherBlock> CODEC = simpleCodec(MirageSunCatcherBlock::new);
    public static final IntegerProperty CHARGE_LEVEL = IntegerProperty.create("charge_level", 0, 4);

    public static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 2.0D, 15.0D),
            Block.box(3.0D, 2.0D, 3.0D, 13.0D, 3.0D, 13.0D),
            Block.box(1.5D, 2.0D, 1.5D, 4.0D, 14.0D, 4.0D),
            Block.box(12.0D, 2.0D, 1.5D, 14.5D, 14.0D, 4.0D),
            Block.box(1.5D, 2.0D, 12.0D, 4.0D, 14.0D, 14.5D),
            Block.box(12.0D, 2.0D, 12.0D, 14.5D, 14.0D, 14.5D),
            Block.box(1.0D, 14.0D, 1.0D, 15.0D, 16.0D, 4.0D),
            Block.box(1.0D, 14.0D, 12.0D, 15.0D, 16.0D, 15.0D),
            Block.box(1.0D, 14.0D, 4.0D, 4.0D, 16.0D, 12.0D),
            Block.box(12.0D, 14.0D, 4.0D, 15.0D, 16.0D, 12.0D),
            Block.box(5.0D, 3.5D, 5.0D, 11.0D, 12.5D, 11.0D)
    );

    private static final DustParticleOptions MIRAGE_CYAN_DUST = new DustParticleOptions(0x67E8F9, 0.60F);
    private static final DustParticleOptions SUN_GOLD_DUST = new DustParticleOptions(0xFDE68A, 0.60F);

    public MirageSunCatcherBlock(Properties properties) {
        super(properties
                .lightLevel(MirageSunCatcherBlock::computeLightEmission)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE_LEVEL, 0));
    }

    public static int computeLightEmission(BlockState state) {
        if (!state.hasProperty(CHARGE_LEVEL)) {
            return 2;
        }
        return switch (state.getValue(CHARGE_LEVEL)) {
            case 0 -> 2;
            case 1 -> 4;
            case 2 -> 7;
            case 3 -> 10;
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
        int stored = MirageSunCatcherBlockItem.getStoredMateria(context.getItemInHand());
        return this.defaultBlockState().setValue(CHARGE_LEVEL, computeChargeLevel(stored));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        int stored = MirageSunCatcherBlockItem.getStoredMateria(stack);
        if (stored > 0 && level.getBlockEntity(pos) instanceof MirageSunCatcherBlockEntity catcher) {
            catcher.setStoredMateria(stored);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof MirageSunCatcherBlockEntity catcher && catcher.getStoredMateria() > 0) {
            for (ItemStack drop : drops) {
                if (drop.is(this.asItem()) || drop.getItem() instanceof MirageSunCatcherBlockItem) {
                    MirageSunCatcherBlockItem.setStoredMateria(drop, catcher.getStoredMateria());
                }
            }
        }
        return drops;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (level.getBlockEntity(pos) instanceof MirageSunCatcherBlockEntity catcher && catcher.getStoredMateria() > 0) {
            MirageSunCatcherBlockItem.setStoredMateria(stack, catcher.getStoredMateria());
        }
        return stack;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MirageSunCatcherBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        BlockEntityType<MirageSunCatcherBlockEntity> expected =
                (BlockEntityType<MirageSunCatcherBlockEntity>) BuiltInRegistries.BLOCK_ENTITY_TYPE
                        .getOptional(MirageSunCatcherBlockEntity.TYPE_ID)
                        .orElse(null);
        return expected != null ? createTickerHelper(type, expected, MirageSunCatcherBlockEntity::serverTick) : null;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof MirageSunCatcherBlockEntity catcher) {
            return catcher.getRedstoneOutput();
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
        if (level.getBlockEntity(pos) instanceof MirageSunCatcherBlockEntity catcher) {
            return catcher.getRedstoneOutput();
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
        if (level.getBlockEntity(pos) instanceof MirageSunCatcherBlockEntity catcher) {
            if (catcher.tryInteractWithItem(level, pos, player, hand, stack)) {
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MirageSunCatcherBlockEntity catcher) {
            catcher.displayStatusToPlayer(player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        int chargeLevel = state.getValue(CHARGE_LEVEL);
        if (chargeLevel <= 0) {
            if (level.isBrightOutside() && level.canSeeSky(pos.above()) && random.nextInt(14) == 0) {
                level.addParticle(SUN_GOLD_DUST,
                        pos.getX() + 0.38D + random.nextDouble() * 0.24D,
                        pos.getY() + 0.45D + random.nextDouble() * 0.30D,
                        pos.getZ() + 0.38D + random.nextDouble() * 0.24D,
                        0.0D, 0.008D, 0.0D);
            }
            return;
        }
        int chance = Math.max(2, 7 - chargeLevel);
        if (random.nextInt(chance) == 0) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.34D + random.nextDouble() * 0.42D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            if (chargeLevel >= 3 && random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y, z,
                        (random.nextDouble() - 0.5D) * 0.01D,
                        0.010D,
                        (random.nextDouble() - 0.5D) * 0.01D);
            } else if (random.nextBoolean()) {
                level.addParticle(MIRAGE_CYAN_DUST, x, y, z, 0.0D, 0.010D, 0.0D);
            } else {
                level.addParticle(SUN_GOLD_DUST, x, y, z, 0.0D, 0.010D, 0.0D);
            }
        }
    }
}
