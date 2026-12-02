package ddraig.net.entropica.block.biome22;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.client.worldgen.GeyserVolumetricPlumeRenderer;
import ddraig.net.entropica.config.EntropicaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Geyser Spout (entropica:geyser_spout) — scalloped cream-sinter & turquoise-throat
 * erupting geothermal geyser vent of 3.22 Vaporous Alpine (Light 3, waterloggable).
 * - Periodically erupts every 120 ticks (6s), staying ERUPTING = true for 40 ticks (2s),
 *   or erupts continuously while Redstone-powered.
 * - Launches friendly entities & players skyward (vy >= 1.18, 100t Slow Falling, 0 burn damage,
 *   extinguishes fire & clears freeze) while blasting Enemy monsters with 2.0 hot-steam damage,
 *   upward/outward knockback, and 60 ticks of Blindness.
 */
public class GeyserSpoutBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<GeyserSpoutBlock> CODEC = simpleCodec(GeyserSpoutBlock::new);
    public static final BooleanProperty ERUPTING = BooleanProperty.create("erupting");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final int ERUPTION_CYCLE_TICKS = 120;
    public static final int ERUPTION_DURATION_TICKS = 40;
    public static final int DORMANT_DURATION_TICKS = ERUPTION_CYCLE_TICKS - ERUPTION_DURATION_TICKS; // 80 ticks
    public static final int ACTIVE_STEP_INTERVAL_TICKS = 5;
    public static final int COLUMN_HEIGHT_BLOCKS = 8;

    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> ERUPTION_END_TICK = new ConcurrentHashMap<>();

    public GeyserSpoutBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ERUPTING, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ERUPTING, WATERLOGGED);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        boolean powered = context.getLevel().hasNeighborSignal(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER)
                .setValue(ERUPTING, powered);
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
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && !oldState.is(this)) {
            if (serverLevel.hasNeighborSignal(pos)) {
                startEruption(serverLevel, pos, state, true);
            } else {
                int initialDelay = 20 + Math.floorMod(pos.hashCode(), DORMANT_DURATION_TICKS);
                serverLevel.scheduleTick(pos, this, initialDelay);
            }
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        if (!level.getBlockState(pos).is(this)) {
            Map<BlockPos, Long> map = ERUPTION_END_TICK.get(level.dimension());
            if (map != null) {
                map.remove(pos);
            }
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (serverLevel.hasNeighborSignal(pos) && !state.getValue(ERUPTING)) {
                startEruption(serverLevel, pos, state, true);
            }
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            if (state.getValue(ERUPTING) || level.hasNeighborSignal(pos)) {
                startEruption(level, pos, state, !state.getValue(ERUPTING));
            } else {
                level.scheduleTick(pos, this, 1 + random.nextInt(40));
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        boolean redstonePowered = level.hasNeighborSignal(pos);
        long now = level.getGameTime();
        Map<BlockPos, Long> dimMap = ERUPTION_END_TICK.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>());

        if (redstonePowered) {
            boolean burst = !state.getValue(ERUPTING);
            if (burst) {
                state = state.setValue(ERUPTING, true);
                level.setBlock(pos, state, 3);
            }
            dimMap.put(pos.immutable(), now + ERUPTION_DURATION_TICKS);
            applyEruptionColumn(level, pos, burst);
            level.scheduleTick(pos, this, ACTIVE_STEP_INTERVAL_TICKS);
            return;
        }

        if (!state.getValue(ERUPTING)) {
            // Dormant phase finished -> begin 40-tick (2s) eruption!
            startEruption(level, pos, state, true);
        } else {
            long endAt = dimMap.getOrDefault(pos, 0L);
            if (endAt == 0L) {
                endAt = now + ERUPTION_DURATION_TICKS;
                dimMap.put(pos.immutable(), endAt);
            }
            if (now >= endAt) {
                // End 40-tick eruption -> simmer for 80 ticks (40 + 80 = 120-tick cycle!)
                dimMap.remove(pos);
                level.setBlock(pos, state.setValue(ERUPTING, false), 3);
                level.scheduleTick(pos, this, DORMANT_DURATION_TICKS);
            } else {
                applyEruptionColumn(level, pos, false);
                int nextStep = (int) Math.min(ACTIVE_STEP_INTERVAL_TICKS, Math.max(1L, endAt - now));
                level.scheduleTick(pos, this, nextStep);
            }
        }
    }

    private void startEruption(ServerLevel level, BlockPos pos, BlockState state, boolean initialBurst) {
        Map<BlockPos, Long> dimMap = ERUPTION_END_TICK.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>());
        dimMap.put(pos.immutable(), level.getGameTime() + ERUPTION_DURATION_TICKS);
        if (!state.getValue(ERUPTING)) {
            state = state.setValue(ERUPTING, true);
            level.setBlock(pos, state, 3);
        }
        applyEruptionColumn(level, pos, initialBurst);
        level.scheduleTick(pos, this, ACTIVE_STEP_INTERVAL_TICKS);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        if (entity.isOnFire() || entity.getRemainingFireTicks() > 0) {
            entity.clearFire();
        }
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (state.getValue(ERUPTING)) {
                launchEntityFromGeyser(serverLevel, pos, entity);
            } else if (!serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
                serverLevel.scheduleTick(pos, this, 20);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    public static void applyEruptionColumn(ServerLevel level, BlockPos pos, boolean initialBurst) {
        int clearHeight = 0;
        for (int dy = 1; dy <= COLUMN_HEIGHT_BLOCKS; dy++) {
            BlockState above = level.getBlockState(pos.above(dy));
            if (above.blocksMotion()) {
                break;
            }
            clearHeight = dy;
        }
        if (clearHeight <= 0) {
            return;
        }

        if (initialBurst) {
            level.playSound(null, pos, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.BLOCKS, 0.85F, 0.78F);
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.75F, 0.92F);
            level.sendParticles(ParticleTypes.CLOUD,
                    pos.getX() + 0.5D, pos.getY() + 1.25D, pos.getZ() + 0.5D,
                    18, 0.28D, 0.9D, 0.28D, 0.14D);
            level.sendParticles(ParticleTypes.SPLASH,
                    pos.getX() + 0.5D, pos.getY() + 1.15D, pos.getZ() + 0.5D,
                    16, 0.30D, 0.5D, 0.30D, 0.18D);
        }

        AABB columnBox = new AABB(
                pos.getX() - 0.20D, pos.getY() + 0.95D, pos.getZ() - 0.20D,
                pos.getX() + 1.20D, pos.getY() + 1.0D + clearHeight, pos.getZ() + 1.20D
        );
        List<Entity> entities = level.getEntitiesOfClass(Entity.class, columnBox,
                e -> e.isAlive() && !e.isSpectator());
        for (Entity entity : entities) {
            launchEntityFromGeyser(level, pos, entity);
        }
    }

    private static void launchEntityFromGeyser(ServerLevel level, BlockPos pos, Entity entity) {
        if (entity instanceof Enemy && entity instanceof LivingEntity hostile) {
            hostile.hurtServer(level, level.damageSources().hotFloor(), 2.0F);
            Vec3 away = hostile.position().subtract(pos.getX() + 0.5D, hostile.getY(), pos.getZ() + 0.5D);
            Vec3 horiz = new Vec3(away.x, 0.0D, away.z);
            if (horiz.lengthSqr() < 1.0E-4D) {
                double angle = level.random.nextDouble() * (Math.PI * 2.0D);
                horiz = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
            } else {
                horiz = horiz.normalize();
            }
            Vec3 dm = hostile.getDeltaMovement();
            hostile.setDeltaMovement(
                    dm.x * 0.35D + horiz.x * 0.58D,
                    Math.max(dm.y, 0.78D),
                    dm.z * 0.35D + horiz.z * 0.58D
            );
            hostile.hurtMarked = true;
            hostile.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
            return;
        }

        // Benign warm geyser lift for players, pets, & native wildlife (0 burn damage!)
        if (entity.isOnFire() || entity.getRemainingFireTicks() > 0) {
            entity.clearFire();
        }
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        Vec3 dm = entity.getDeltaMovement();
        entity.setDeltaMovement(dm.x, Math.max(dm.y, 1.18D), dm.z);
        entity.hurtMarked = true;
        entity.resetFallDistance();
        if (entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false, true));
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(ERUPTING) ? 15 : 4;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        GeyserVolumetricPlumeRenderer.notifyActiveVent(level, pos, true);

        if (level.getBlockState(pos.above()).blocksMotion()) {
            return;
        }

        int sliderLevel = EntropicaConfig.safeGetGeyserVolumetricRenderLevel();
        float basicWeight = GeyserVolumetricPlumeRenderer.computeBasicParticleWeight(sliderLevel);
        boolean erupting = state.getValue(ERUPTING);

        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.02D;
        double cz = pos.getZ() + 0.5D;

        if (erupting) {
            int cloudCount = Math.max(1, Math.round(9.0F * basicWeight));
            int splashCount = Math.max(1, Math.round(7.0F * basicWeight));
            int bubbleCount = Math.max(1, Math.round(4.0F * basicWeight));

            for (int i = 0; i < cloudCount; i++) {
                double ox = (random.nextDouble() - 0.5D) * 0.36D;
                double oz = (random.nextDouble() - 0.5D) * 0.36D;
                double vy = 0.24D + random.nextDouble() * 0.36D;
                level.addParticle(ParticleTypes.CLOUD,
                        cx + ox, cy + random.nextDouble() * 0.45D, cz + oz,
                        ox * 0.08D, vy, oz * 0.08D);
            }
            for (int i = 0; i < splashCount; i++) {
                double ox = (random.nextDouble() - 0.5D) * 0.42D;
                double oz = (random.nextDouble() - 0.5D) * 0.42D;
                level.addParticle(ParticleTypes.SPLASH,
                        cx + ox, cy + 0.15D + random.nextDouble() * 0.8D, cz + oz,
                        ox * 0.20D, 0.28D + random.nextDouble() * 0.30D, oz * 0.20D);
            }
            for (int i = 0; i < bubbleCount; i++) {
                double ox = (random.nextDouble() - 0.5D) * 0.34D;
                double oz = (random.nextDouble() - 0.5D) * 0.34D;
                level.addParticle(ParticleTypes.BUBBLE_POP,
                        cx + ox, cy + random.nextDouble() * 0.35D, cz + oz,
                        0.0D, 0.08D + random.nextDouble() * 0.10D, 0.0D);
            }
            if (random.nextInt(4) == 0) {
                level.playLocalSound(cx, cy, cz, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS,
                        0.18F + random.nextFloat() * 0.10F, 1.35F + random.nextFloat() * 0.25F, false);
            }
        } else {
            // Simmering phase between eruptions
            float simmerChance = Mth.clamp(basicWeight, 0.22F, 1.0F);
            if (random.nextFloat() < simmerChance) {
                double ox = (random.nextDouble() - 0.5D) * 0.24D;
                double oz = (random.nextDouble() - 0.5D) * 0.24D;
                level.addParticle(ParticleTypes.CLOUD,
                        cx + ox, cy, cz + oz,
                        0.0D, 0.045D + random.nextDouble() * 0.035D, 0.0D);
            }
            if (random.nextFloat() < simmerChance * 0.75F) {
                double ox = (random.nextDouble() - 0.5D) * 0.28D;
                double oz = (random.nextDouble() - 0.5D) * 0.28D;
                level.addParticle(ParticleTypes.BUBBLE_POP,
                        cx + ox, cy, cz + oz,
                        0.0D, 0.03D, 0.0D);
            }
        }
    }
}
