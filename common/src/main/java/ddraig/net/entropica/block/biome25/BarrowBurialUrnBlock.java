package ddraig.net.entropica.block.biome25;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Ancient Barrow Burial Urn ({@code entropica:barrow_burial_urn}) — millennia-old cord-impressed
 * clay &amp; ash funerary vessel sealed with a rough slate lid:
 * <ul>
 *   <li><b>Gentle Unsealing (Right-Click)</b>: Lifts the stone lid ({@code SEALED -> false}) and yields
 *       ancient tomb grave-goods without releasing tomb-ash. Once unsealed, the urn can be mined cleanly
 *       and placed as a decorative vessel ({@code SEALED = false} when player-placed).</li>
 *   <li><b>Reckless Shattering</b>: Sprinting directly into a {@code SEALED} urn or smashing it open
 *       releases a choking cloud of ancient tomb-ash ({@code Wither I} for {@code 4s} within {@code 2.5} blocks).</li>
 * </ul>
 */
public class BarrowBurialUrnBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<BarrowBurialUrnBlock> CODEC = simpleCodec(BarrowBurialUrnBlock::new);
    public static final BooleanProperty SEALED = BooleanProperty.create("sealed");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape URN_SHAPE = Shapes.or(
            Block.box(5.0D, 0.0D, 5.0D, 11.0D, 2.0D, 11.0D),
            Block.box(4.0D, 2.0D, 4.0D, 12.0D, 11.0D, 12.0D),
            Block.box(5.0D, 11.0D, 5.0D, 11.0D, 14.0D, 11.0D),
            Block.box(4.0D, 14.0D, 4.0D, 12.0D, 16.0D, 12.0D)
    );

    private static final ResourceLocation BLEACHED_BONE_MEAL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bleached_bone_meal");
    private static final ResourceLocation RIME_CAP_SPORES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rime_cap_spores");
    private static final ResourceLocation BARROW_RUNE_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_rune_stone");
    private static final ResourceLocation VISCANITE_NUGGET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "viscanite_nugget");
    private static final ResourceLocation EIDOLITE_INGOT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eidolite_ingot");

    public BarrowBurialUrnBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(SEALED, true)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SEALED, WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return URN_SHAPE;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        // Player-placed urns start unsealed so builders don't farm infinite grave-goods by re-placing
        return this.defaultBlockState()
                .setValue(SEALED, false)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!state.getValue(SEALED)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            serverLevel.setBlock(pos, state.setValue(SEALED, false), 3);
            serverLevel.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.9F, 0.75F);
            serverLevel.sendParticles(ParticleTypes.ASH,
                    pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D,
                    10, 0.16D, 0.12D, 0.16D, 0.02D);
            ItemStack offering = rollFuneraryOffering(serverLevel.random);
            if (!offering.isEmpty()) {
                popResource(serverLevel, pos.above(), offering);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel
                && state.getValue(SEALED) && entity instanceof Player player
                && player.isSprinting() && !player.isCreative() && !player.isSpectator()) {
            shatterWithTombAsh(serverLevel, pos);
            serverLevel.destroyBlock(pos, false, player);
            popResource(serverLevel, pos, new ItemStack(Items.BONE, 1 + serverLevel.random.nextInt(2)));
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel
                && state.getValue(SEALED) && !player.isCreative() && !player.isShiftKeyDown()) {
            shatterWithTombAsh(serverLevel, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    public static void shatterWithTombAsh(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.6D;
        double cz = pos.getZ() + 0.5D;
        level.sendParticles(ParticleTypes.ASH, cx, cy, cz, 32, 0.45D, 0.40D, 0.45D, 0.05D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, cx, cy, cz, 10, 0.30D, 0.25D, 0.30D, 0.02D);
        level.playSound(null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1.0F, 0.80F);

        AABB ashCloud = new AABB(pos).inflate(2.5D);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, ashCloud)) {
            if (!living.isAlive()) {
                continue;
            }
            if (living instanceof Player p && (p.isCreative() || p.isSpectator())) {
                continue;
            }
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0, false, true, true));
        }
    }

    public static ItemStack rollFuneraryOffering(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 28) {
            Item bleached = BuiltInRegistries.ITEM.getOptional(BLEACHED_BONE_MEAL_ID).orElse(Items.BONE_MEAL);
            return new ItemStack(bleached, 2 + random.nextInt(3));
        } else if (roll < 52) {
            return new ItemStack(Items.BONE, 1 + random.nextInt(3));
        } else if (roll < 68) {
            Item spores = BuiltInRegistries.ITEM.getOptional(RIME_CAP_SPORES_ID).orElse(Items.GOLD_NUGGET);
            return new ItemStack(spores, 1 + random.nextInt(3));
        } else if (roll < 82) {
            Item visc = BuiltInRegistries.ITEM.getOptional(VISCANITE_NUGGET_ID).orElse(Items.IRON_NUGGET);
            return new ItemStack(visc, 2 + random.nextInt(4));
        } else if (roll < 92) {
            return new ItemStack(Items.GOLD_NUGGET, 3 + random.nextInt(5));
        } else if (roll < 97) {
            Item runeStone = BuiltInRegistries.ITEM.getOptional(BARROW_RUNE_STONE_ID).orElse(Items.EMERALD);
            return new ItemStack(runeStone, 1);
        } else {
            Item eidolite = BuiltInRegistries.ITEM.getOptional(EIDOLITE_INGOT_ID).orElse(Items.EMERALD);
            return new ItemStack(eidolite, 1);
        }
    }
}
