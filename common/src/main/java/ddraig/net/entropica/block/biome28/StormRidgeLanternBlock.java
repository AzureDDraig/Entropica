package ddraig.net.entropica.block.biome28;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.effect.TempestWardEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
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

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Storm-Ridge Lantern ({@code entropica:storm_ridge_lantern}) — standing &amp; hanging 3D Gyro-Arc
 * storm sanctuary lantern forged from Wind-Sheared Fulgurite, copper-patina trim, and a Charged
 * Fulgurite arc core ({@code Light 15}, waterloggable).
 * <ul>
 *   <li>Pulses every {@code 40} ticks: clears {@code ticksFrozen} and grants {@code Tempest Ward}
 *       ({@code 120} ticks) to non-hostile living entities within {@code 8.0} blocks.</li>
 *   <li>Grounds lightning shocks &amp; calms gale crosswinds within {@code 14.0} blocks via
 *       {@link #isWithinActiveLantern(Level, BlockPos, double)}.</li>
 * </ul>
 */
public class StormRidgeLanternBlock extends LanternBlock {
    public static final MapCodec<StormRidgeLanternBlock> CODEC = simpleCodec(StormRidgeLanternBlock::new);
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final double CALM_RADIUS = 14.0D;
    public static final double WARD_RADIUS = 8.0D;
    public static final int PULSE_INTERVAL_TICKS = 40;

    protected static final VoxelShape STANDING_SHAPE = Shapes.or(
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 2.75D, 13.0D),
            Block.box(4.0D, 2.75D, 4.0D, 12.0D, 10.25D, 12.0D),
            Block.box(2.75D, 10.25D, 2.75D, 13.25D, 15.0D, 13.25D)
    );

    protected static final VoxelShape HANGING_SHAPE = Shapes.or(
            Block.box(3.0D, 1.0D, 3.0D, 13.0D, 3.25D, 13.0D),
            Block.box(4.0D, 3.25D, 4.0D, 12.0D, 10.25D, 12.0D),
            Block.box(2.75D, 10.25D, 2.75D, 13.25D, 16.0D, 13.25D)
    );

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_LANTERNS = new ConcurrentHashMap<>();

    public StormRidgeLanternBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends LanternBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING_SHAPE;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        boolean waterlogged = fluidState.getType() == Fluids.WATER;
        Direction clickedFace = context.getClickedFace();

        if (clickedFace == Direction.DOWN) {
            BlockState hangingState = this.defaultBlockState()
                    .setValue(HANGING, true)
                    .setValue(WATERLOGGED, waterlogged);
            if (hangingState.canSurvive(context.getLevel(), context.getClickedPos())) {
                return hangingState;
            }
        } else if (clickedFace == Direction.UP) {
            BlockState standingState = this.defaultBlockState()
                    .setValue(HANGING, false)
                    .setValue(WATERLOGGED, waterlogged);
            if (standingState.canSurvive(context.getLevel(), context.getClickedPos())) {
                return standingState;
            }
        }
        return super.getStateForPlacement(context);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            registerLantern(serverLevel.dimension(), pos);
            pulseTempestSanctuary(serverLevel, pos);
            if (!serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
                serverLevel.scheduleTick(pos, this, PULSE_INTERVAL_TICKS);
            }
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        if (!level.getBlockState(pos).is(this)) {
            unregisterLantern(level.dimension(), pos);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            registerLantern(serverLevel.dimension(), pos);
            pulseTempestSanctuary(serverLevel, pos);
            if (!serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
                serverLevel.scheduleTick(pos, this, PULSE_INTERVAL_TICKS);
            }
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 1.32F);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                    8, 0.24D, 0.22D, 0.24D, 0.03D);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        registerLantern(level.dimension(), pos);
        pulseTempestSanctuary(level, pos);
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, PULSE_INTERVAL_TICKS);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        registerLantern(level.dimension(), pos);
        pulseTempestSanctuary(level, pos);
        level.scheduleTick(pos, this, PULSE_INTERVAL_TICKS);
    }

    private static void registerLantern(ResourceKey<Level> dimension, BlockPos pos) {
        ACTIVE_LANTERNS.computeIfAbsent(dimension, k -> ConcurrentHashMap.newKeySet()).add(pos.immutable());
    }

    private static void unregisterLantern(ResourceKey<Level> dimension, BlockPos pos) {
        Set<BlockPos> set = ACTIVE_LANTERNS.get(dimension);
        if (set != null) {
            set.remove(pos);
        }
    }

    public static void pulseTempestSanctuary(ServerLevel level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(WARD_RADIUS);
        double maxDistSq = (WARD_RADIUS + 0.5D) * (WARD_RADIUS + 0.5D);
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.5D;
        double cz = pos.getZ() + 0.5D;

        Holder<MobEffect> tempestWardHolder = TempestWardEffect.resolveHolder();
        List<LivingEntity> sheltered = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> !(e instanceof Enemy) && e.isAlive() && !e.isSpectator());
        for (LivingEntity ally : sheltered) {
            if (ally.distanceToSqr(cx, cy, cz) > maxDistSq) {
                continue;
            }
            if (ally.getTicksFrozen() > 0) {
                ally.setTicksFrozen(0);
            }
            if (tempestWardHolder != null) {
                ally.addEffect(new MobEffectInstance(tempestWardHolder, 120, 0, true, false, true));
            } else {
                ally.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 120, 0, true, false, true));
            }
        }
    }

    public static boolean isWithinActiveLantern(Level level, BlockPos targetPos) {
        return isWithinActiveLantern(level, targetPos, CALM_RADIUS);
    }

    public static boolean isWithinActiveLantern(Level level, BlockPos targetPos, double radius) {
        if (level == null || targetPos == null) {
            return false;
        }
        Set<BlockPos> set = ACTIVE_LANTERNS.get(level.dimension());
        if (set == null || set.isEmpty()) {
            return false;
        }
        double maxDistSq = radius * radius;
        Iterator<BlockPos> it = set.iterator();
        while (it.hasNext()) {
            BlockPos lanternPos = it.next();
            if (lanternPos.distSqr(targetPos) <= maxDistSq) {
                if (!level.isLoaded(lanternPos)) {
                    continue;
                }
                if (level.getBlockState(lanternPos).getBlock() instanceof StormRidgeLanternBlock) {
                    return true;
                }
                it.remove();
            }
        }
        return false;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(4) == 0) {
            double x = pos.getX() + 0.34D + random.nextDouble() * 0.32D;
            double y = pos.getY() + (state.getValue(HANGING) ? 0.38D : 0.32D) + random.nextDouble() * 0.36D;
            double z = pos.getZ() + 0.34D + random.nextDouble() * 0.32D;
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0D, 0.015D, 0.0D);
            } else {
                int color = random.nextBoolean() ? 0x4CC6F8 : 0xA5F3FC;
                level.addParticle(new DustParticleOptions(color, 0.55F), x, y, z, 0.0D, 0.012D, 0.0D);
            }
        }
    }
}
