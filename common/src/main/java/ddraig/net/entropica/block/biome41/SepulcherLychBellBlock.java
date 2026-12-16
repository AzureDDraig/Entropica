package ddraig.net.entropica.block.biome41;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 3D Sepulcher Lych-Bell ({@code entropica:sepulcher_lych_bell}) — Standing multi-cuboid
 * Sepulcher-Yew &amp; Bronze-Patina burial bell of {@code 4.41 Barrow Heath} ({@code Light 10}).
 * <ul>
 *   <li>Tolled by right-clicking, brushing/stepping into the bell frame, or Redstone pulse.</li>
 *   <li>Outlines all Undead threats ({@code #minecraft:undead}, {@code Barrow Hound},
 *       {@code Barrow Wight Golem}) within a {@code 24}-block radius with {@code Glowing} (10s)
 *       AND provokes them ({@code setTarget(player)}) to hunt the bell-ringer!</li>
 * </ul>
 */
public class SepulcherLychBellBlock extends Block implements SimpleWaterloggedBlock {

    public static final MapCodec<SepulcherLychBellBlock> CODEC = simpleCodec(SepulcherLychBellBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final double UNDEAD_PROVOKE_RADIUS = 24.0D;
    public static final int GLOW_DURATION_TICKS = 200;
    private static final long TOLL_COOLDOWN_TICKS = 30L;

    public static final VoxelShape SHAPE_NS = Block.box(2.0D, 0.0D, 4.0D, 14.0D, 16.0D, 12.0D);
    public static final VoxelShape SHAPE_EW = Block.box(4.0D, 0.0D, 2.0D, 12.0D, 16.0D, 14.0D);

    private static final DustParticleOptions BARROW_SAGE_GLINT =
            new DustParticleOptions(0x76E8A2, 0.75F);

    private static final Map<Long, Long> POS_TOLL_COOLDOWNS = new ConcurrentHashMap<>();

    public SepulcherLychBellBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction dir = state.getValue(FACING);
        return (dir == Direction.EAST || dir == Direction.WEST) ? SHAPE_EW : SHAPE_NS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()))
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess tickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel) {
            tollBell(serverLevel, pos, player, true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && entity instanceof Player player) {
            if (!player.isSpectator() && !player.isSteppingCarefully()) {
                tollBell(serverLevel, pos, player, false);
            }
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && entity instanceof Player player) {
            if (!player.isSpectator() && !player.isSteppingCarefully()) {
                tollBell(serverLevel, pos, player, false);
            }
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean hasSignal = level.hasNeighborSignal(pos);
        boolean wasPowered = state.getValue(POWERED);
        if (hasSignal != wasPowered) {
            level.setBlock(pos, state.setValue(POWERED, hasSignal), 3);
            if (hasSignal) {
                Player nearestTarget = findNearestSurvivalPlayer(serverLevel, pos, UNDEAD_PROVOKE_RADIUS);
                tollBell(serverLevel, pos, nearestTarget, true);
            }
        }
    }

    @Nullable
    private static Player findNearestSurvivalPlayer(ServerLevel level, BlockPos pos, double radius) {
        AABB box = new AABB(pos).inflate(radius);
        List<Player> players = level.getEntitiesOfClass(Player.class, box,
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
        if (players.isEmpty()) {
            players = level.getEntitiesOfClass(Player.class, box, p -> p.isAlive() && !p.isSpectator());
        }
        return players.stream()
                .min(Comparator.comparingDouble(p -> p.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)))
                .orElse(null);
    }

    public static boolean isBarrowOrUndeadThreat(Mob mob) {
        if (mob == null || !mob.isAlive()) {
            return false;
        }
        if (mob.getType().is(EntityTypeTags.UNDEAD)) {
            return true;
        }
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
        return "barrow_hound".equals(path) || "barrow_wight_golem".equals(path);
    }

    public static void tollBell(ServerLevel level, BlockPos pos, @Nullable Player ringer, boolean bypassCooldown) {
        long now = level.getGameTime();
        long key = pos.asLong();
        if (!bypassCooldown) {
            Long prev = POS_TOLL_COOLDOWNS.get(key);
            if (prev != null && now - prev < TOLL_COOLDOWN_TICKS) {
                return;
            }
        }
        if (POS_TOLL_COOLDOWNS.size() > 512) {
            POS_TOLL_COOLDOWNS.clear();
        }
        POS_TOLL_COOLDOWNS.put(key, now);

        // Deep resonant bronze burial-bell chord
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.35F, 0.68F);
        level.playSound(null, pos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 0.85F, 0.74F);

        level.sendParticles(BARROW_SAGE_GLINT,
                pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                18, 0.42D, 0.30D, 0.42D, 0.03D);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D,
                6, 0.22D, 0.16D, 0.22D, 0.01D);

        Player targetPlayer = (ringer != null && !ringer.isSpectator() && !ringer.isCreative())
                ? ringer
                : findNearestSurvivalPlayer(level, pos, UNDEAD_PROVOKE_RADIUS);

        AABB searchBox = new AABB(pos).inflate(UNDEAD_PROVOKE_RADIUS);
        double maxDistSq = UNDEAD_PROVOKE_RADIUS * UNDEAD_PROVOKE_RADIUS;
        List<Mob> undeadNearby = level.getEntitiesOfClass(Mob.class, searchBox, SepulcherLychBellBlock::isBarrowOrUndeadThreat);

        for (Mob mob : undeadNearby) {
            if (mob.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) > maxDistSq) {
                continue;
            }
            // 1. Outline Undead in 24-block radius with spectral Glowing
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_DURATION_TICKS, 0, false, true, true));
            level.sendParticles(BARROW_SAGE_GLINT,
                    mob.getX(), mob.getY() + mob.getBbHeight() * 0.6D, mob.getZ(),
                    8, 0.25D, 0.35D, 0.25D, 0.02D);

            // 2. Provoke all Undead within 24 blocks to actively target the player!
            if (targetPlayer != null && targetPlayer.isAlive()) {
                mob.setTarget(targetPlayer);
                mob.getNavigation().moveTo(targetPlayer, 1.15D);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(14) == 0) {
            level.addParticle(BARROW_SAGE_GLINT,
                    pos.getX() + 0.35D + random.nextDouble() * 0.30D,
                    pos.getY() + 0.22D + random.nextDouble() * 0.24D,
                    pos.getZ() + 0.35D + random.nextDouble() * 0.30D,
                    0.0D, 0.01D, 0.0D);
        }
    }
}
