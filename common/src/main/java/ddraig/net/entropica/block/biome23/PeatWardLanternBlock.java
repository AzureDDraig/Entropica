package ddraig.net.entropica.block.biome23;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.effect.MireWardMobEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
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
 * Peat-Ward Lantern (entropica:peat_ward_lantern) — standing & hanging bog-warding
 * lantern framed in Rotten Peat and Viscanite gunmetal collars around a chartreuse-emerald
 * Blight & Overgrowth Materia ward core (Light 15, waterloggable, 0 BlockEntity,
 * reuses mirage_prism_lantern & mirage_prism_lantern_hanging parent geometry).
 * Periodically every 40 ticks:
 * - Clears Poison, Wither, and Slowness within 16 blocks.
 * - Grants 120 ticks (6s) of Mire-Ward within 12 blocks.
 * - Outlines Enemy monsters with 80 ticks (4s) of Glowing within 14 blocks.
 */
public class PeatWardLanternBlock extends LanternBlock {
    public static final MapCodec<PeatWardLanternBlock> CODEC = simpleCodec(PeatWardLanternBlock::new);
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final double CLEANSE_RADIUS = 16.0D;
    public static final double MIRE_WARD_RADIUS = 12.0D;
    public static final double MONSTER_GLOW_RADIUS = 14.0D;
    public static final int PULSE_INTERVAL_TICKS = 40;

    protected static final VoxelShape STANDING_SHAPE = Shapes.or(
            Block.box(3.5D, 0.0D, 3.5D, 12.5D, 2.25D, 12.5D),
            Block.box(4.25D, 2.25D, 4.25D, 11.75D, 9.0D, 11.75D),
            Block.box(3.0D, 9.0D, 3.0D, 13.0D, 13.0D, 13.0D)
    );

    protected static final VoxelShape HANGING_SHAPE = Shapes.or(
            Block.box(3.5D, 1.0D, 3.5D, 12.5D, 3.0D, 12.5D),
            Block.box(4.25D, 3.0D, 4.25D, 11.75D, 9.5D, 11.75D),
            Block.box(3.0D, 9.5D, 3.0D, 13.0D, 16.0D, 13.0D)
    );

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_LANTERNS = new ConcurrentHashMap<>();

    public PeatWardLanternBlock(Properties properties) {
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
            pulsePeatWardAura(serverLevel, pos);
            serverLevel.scheduleTick(pos, this, PULSE_INTERVAL_TICKS);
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
            pulsePeatWardAura(serverLevel, pos);
            if (!serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
                serverLevel.scheduleTick(pos, this, PULSE_INTERVAL_TICKS);
            }
            serverLevel.playSound(null, pos, SoundEvents.LANTERN_HIT, SoundSource.BLOCKS, 0.7F, 1.05F);
            serverLevel.sendParticles(new DustParticleOptions(0x84CC16, 0.65F),
                    pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                    8, 0.25D, 0.20D, 0.25D, 0.015D);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        registerLantern(level.dimension(), pos);
        pulsePeatWardAura(level, pos);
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
        pulsePeatWardAura(level, pos);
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

    public static void pulsePeatWardAura(ServerLevel level, BlockPos pos) {
        // 1. 16m cleanse radius: clear Poison, Wither, & Slowness; 12m radius: grant 120t Mire-Ward
        AABB cleanseBox = new AABB(pos).inflate(CLEANSE_RADIUS);
        double cleanseDistSq = (CLEANSE_RADIUS + 0.5D) * (CLEANSE_RADIUS + 0.5D);
        double wardDistSq = (MIRE_WARD_RADIUS + 0.5D) * (MIRE_WARD_RADIUS + 0.5D);
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.5D;
        double cz = pos.getZ() + 0.5D;

        Holder<MobEffect> mireWardHolder = MireWardMobEffect.resolveHolder();
        List<LivingEntity> sheltered = level.getEntitiesOfClass(LivingEntity.class, cleanseBox,
                e -> !(e instanceof Enemy) && e.isAlive() && !e.isSpectator());
        for (LivingEntity ally : sheltered) {
            double dSq = ally.distanceToSqr(cx, cy, cz);
            if (dSq > cleanseDistSq) {
                continue;
            }
            if (ally.hasEffect(MobEffects.POISON)) {
                ally.removeEffect(MobEffects.POISON);
            }
            if (ally.hasEffect(MobEffects.WITHER)) {
                ally.removeEffect(MobEffects.WITHER);
            }
            if (ally.hasEffect(MobEffects.SLOWNESS)) {
                ally.removeEffect(MobEffects.SLOWNESS);
            }
            if (dSq <= wardDistSq && mireWardHolder != null) {
                ally.addEffect(new MobEffectInstance(mireWardHolder, 120, 0, true, false, true));
            }
        }

        // 2. 14m monster outline radius: 80 ticks Glowing on Enemy monsters
        AABB glowBox = new AABB(pos).inflate(MONSTER_GLOW_RADIUS);
        double glowDistSq = (MONSTER_GLOW_RADIUS + 0.5D) * (MONSTER_GLOW_RADIUS + 0.5D);
        List<LivingEntity> hostiles = level.getEntitiesOfClass(LivingEntity.class, glowBox,
                e -> e instanceof Enemy && e.isAlive() && !e.isSpectator() && e.distanceToSqr(cx, cy, cz) <= glowDistSq);
        for (LivingEntity monster : hostiles) {
            monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false, true));
        }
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
                if (level.getBlockState(lanternPos).getBlock() instanceof PeatWardLanternBlock) {
                    return true;
                }
                it.remove();
            }
        }
        return false;
    }

    public static boolean isWithinWardRadius(Level level, BlockPos targetPos, double radius) {
        return isWithinActiveLantern(level, targetPos, radius);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(5) == 0) {
            double x = pos.getX() + 0.35D + random.nextDouble() * 0.30D;
            double y = pos.getY() + 0.32D + random.nextDouble() * 0.38D;
            double z = pos.getZ() + 0.35D + random.nextDouble() * 0.30D;
            int color = random.nextBoolean() ? 0x84CC16 : 0xD9F99D;
            level.addParticle(new DustParticleOptions(color, 0.55F), x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
