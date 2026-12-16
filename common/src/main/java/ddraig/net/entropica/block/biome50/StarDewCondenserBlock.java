package ddraig.net.entropica.block.biome50;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.entity.StarDewCondenserBlockEntity;
import ddraig.net.entropica.item.biome50.StarDewCondenserBlockItem;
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
 * I2 — Star-Dew Condenser ({@code entropica:star_dew_condenser}) — Carved {@code Astral Marble},
 * {@code Astral Wood} ({@code L1}), and sunken {@code Auroral Feather-Moss} dew-catcher alembic
 * for Biome #50 ({@code 4.50 Astral Grove}).
 * <ul>
 *   <li><b>Astral-Biome Locked</b>: Passively condenses celestial dew <b>ONLY</b> in biomes that have
 *       {@code Astral} Materia in their biome list ({@code #entropica:is_astral} / {@code GrotSpawnRegistry}).</li>
 *   <li>Stores {@code 0–200 Astral Materia} across {@code 5} 1:1 pixel-locked sight-glass levels
 *       ({@code charge_level = 0..4}, {@code Light 0 -> 14}), connects bidirectionally to Vapor/Fumus &amp;
 *       Liquid Materia pipes via {@code 4} lower-manifold side flanges + {@code 1} top prism port,
 *       outputs {@code 0–15} Redstone &amp; comparator signal, and radiates a {@code 12}-block
 *       Starlight Night-Sight Sanctuary Aura while active.</li>
 * </ul>
 */
public class StarDewCondenserBlock extends BaseEntityBlock {

    public static final MapCodec<StarDewCondenserBlock> CODEC = simpleCodec(StarDewCondenserBlock::new);
    public static final IntegerProperty CHARGE_LEVEL = IntegerProperty.create("charge_level", 0, 4);

    // Exact 1:1 multi-element silhouette matching models/block/star_dew_condenser_0..4.json
    public static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 2.0D, 15.0D),
            Block.box(2.0D, 2.0D, 2.0D, 14.0D, 3.0D, 14.0D),
            Block.box(1.5D, 3.0D, 1.5D, 14.5D, 12.0D, 14.5D),
            Block.box(1.0D, 12.0D, 1.0D, 15.0D, 14.5D, 15.0D),
            Block.box(5.0D, 13.0D, 5.0D, 11.0D, 15.0D, 11.0D),
            Block.box(6.5D, 15.0D, 6.5D, 9.5D, 16.0D, 9.5D)
    );

    private static final DustParticleOptions STAR_DEW_CYAN = new DustParticleOptions(0x67E8F9, 0.60F);
    private static final DustParticleOptions AURORAL_MOSS_DUST = new DustParticleOptions(0x5EEAD4, 0.54F);

    public StarDewCondenserBlock(Properties properties) {
        super(properties
                .lightLevel(StarDewCondenserBlock::computeLightEmission)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGE_LEVEL, 0));
    }

    public static int computeLightEmission(BlockState state) {
        if (!state.hasProperty(CHARGE_LEVEL)) {
            return 0;
        }
        return switch (state.getValue(CHARGE_LEVEL)) {
            case 0 -> 0;
            case 1 -> 4;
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int stored = StarDewCondenserBlockItem.getStoredMateria(context.getItemInHand());
        return this.defaultBlockState().setValue(CHARGE_LEVEL, computeChargeLevel(stored));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        int stored = StarDewCondenserBlockItem.getStoredMateria(stack);
        if (stored > 0 && level.getBlockEntity(pos) instanceof StarDewCondenserBlockEntity condenser) {
            condenser.setStoredMateria(stored);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof StarDewCondenserBlockEntity condenser && condenser.getStoredMateria() > 0) {
            for (ItemStack drop : drops) {
                if (drop.is(this.asItem()) || drop.getItem() instanceof StarDewCondenserBlockItem) {
                    StarDewCondenserBlockItem.setStoredMateria(drop, condenser.getStoredMateria());
                }
            }
        }
        return drops;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (level.getBlockEntity(pos) instanceof StarDewCondenserBlockEntity condenser && condenser.getStoredMateria() > 0) {
            StarDewCondenserBlockItem.setStoredMateria(stack, condenser.getStoredMateria());
        }
        return stack;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StarDewCondenserBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        BlockEntityType<StarDewCondenserBlockEntity> expected =
                (BlockEntityType<StarDewCondenserBlockEntity>) BuiltInRegistries.BLOCK_ENTITY_TYPE
                        .getOptional(StarDewCondenserBlockEntity.TYPE_ID)
                        .orElse(null);
        return expected != null ? createTickerHelper(type, expected, StarDewCondenserBlockEntity::serverTick) : null;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof StarDewCondenserBlockEntity condenser) {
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
        if (level.getBlockEntity(pos) instanceof StarDewCondenserBlockEntity condenser) {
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
        if (level.getBlockEntity(pos) instanceof StarDewCondenserBlockEntity condenser) {
            if (condenser.tryInteractWithItem(level, pos, player, hand, stack)) {
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof StarDewCondenserBlockEntity condenser) {
            condenser.displayStatusToPlayer(level, pos, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        int chargeLevel = state.getValue(CHARGE_LEVEL);
        boolean activeBiome = StarDewCondenserBlockEntity.isAstralMateriaBiome(level, pos);
        if (!activeBiome) {
            return;
        }
        if (chargeLevel <= 0) {
            if (random.nextInt(12) == 0) {
                level.addParticle(AURORAL_MOSS_DUST,
                        pos.getX() + 0.30D + random.nextDouble() * 0.40D,
                        pos.getY() + 0.92D,
                        pos.getZ() + 0.30D + random.nextDouble() * 0.40D,
                        0.0D, 0.008D, 0.0D);
            }
            return;
        }
        int chance = Math.max(2, 7 - chargeLevel);
        if (random.nextInt(chance) == 0) {
            double x = pos.getX() + 0.28D + random.nextDouble() * 0.44D;
            double y = pos.getY() + 0.44D + random.nextDouble() * 0.56D;
            double z = pos.getZ() + 0.28D + random.nextDouble() * 0.44D;
            if (chargeLevel >= 3 && random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.END_ROD,
                        pos.getX() + 0.5D, pos.getY() + 1.02D, pos.getZ() + 0.5D,
                        0.0D, 0.012D, 0.0D);
            } else {
                level.addParticle(random.nextBoolean() ? STAR_DEW_CYAN : AURORAL_MOSS_DUST,
                        x, y, z, 0.0D, 0.009D, 0.0D);
            }
        }
    }
}
