package ddraig.net.entropica.block.biome38;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.effect.WhisperingHushEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Echoing Hush-Chime ({@code entropica:echoing_hush_chime}) — Hanging 3D Abyssal Spore-Cypress
 * &amp; Whisper-Reed wind-chime block ({@code Light 6}, {@code noCollision}).
 * <ul>
 *   <li>Renders as a multi-cuboid 3D hanging block model (top cord, Spore-Cypress wooden ring,
 *       4 staggered hollow cyan-jade reed chime tubes, glowing Hush-Pearl striker, and wind-sail).</li>
 *   <li>Plays gentle pentatonic wind-chime melodies from time to time via {@code randomTick} &amp;
 *       {@code animateTick} (ringing more frequently during rain or storms).</li>
 *   <li>Rings a crisp musical chime chord + cyan hush sparkles whenever walked through ({@code entityInside})
 *       or right-clicked, calming nearby neutral wildlife and granting brief {@code Whispering Hush}.</li>
 * </ul>
 */
public class EchoingHushChimeBlock extends Block implements SimpleWaterloggedBlock {

    public static final MapCodec<EchoingHushChimeBlock> CODEC = simpleCodec(EchoingHushChimeBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final VoxelShape SHAPE = Block.box(4.0D, 1.0D, 4.0D, 12.0D, 16.0D, 12.0D);

    private static final float[] PENTATONIC_PITCHES = {1.05F, 1.18F, 1.33F, 1.50F, 1.78F};
    private static final long WALK_THROUGH_COOLDOWN_TICKS = 35L;
    private static final Map<Integer, Long> ENTITY_CHIME_COOLDOWNS = new ConcurrentHashMap<>();

    private static final DustParticleOptions CHIME_CYAN_MOTE =
            new DustParticleOptions(0x98FAF6, 0.56F);

    public EchoingHushChimeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        BlockState placed = this.defaultBlockState().setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
        return placed.canSurvive(context.getLevel(), context.getClickedPos()) ? placed : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState above = level.getBlockState(abovePos);
        if (above == null || above.isAir()) {
            return false;
        }
        if (above.isFaceSturdy(level, abovePos, Direction.DOWN)
                || above.getBlock() instanceof LeavesBlock
                || above.getBlock() instanceof FenceBlock
                || above.getBlock() instanceof SlabBlock
                || above.getBlock() instanceof StairBlock) {
            return true;
        }
        try {
            if (above.is(BlockTags.LEAVES) || above.is(BlockTags.LOGS) || above.is(BlockTags.FENCES)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return !above.getCollisionShape(level, abovePos).isEmpty();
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
        if (direction == Direction.UP && !this.canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public static void playWindChimeHarmony(Level level, BlockPos pos, RandomSource random, float volumeScale, boolean fullChord) {
        float p1 = PENTATONIC_PITCHES[random.nextInt(PENTATONIC_PITCHES.length)];
        float p2 = PENTATONIC_PITCHES[(random.nextInt(PENTATONIC_PITCHES.length - 1) + 1) % PENTATONIC_PITCHES.length];
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.70F * volumeScale, p1);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.48F * volumeScale, p2);
        if (fullChord) {
            level.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_STEP, SoundSource.BLOCKS, 0.40F * volumeScale, 1.55F);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int chance = level.isThundering() ? 2 : (level.isRaining() ? 3 : 5);
        if (random.nextInt(chance) == 0) {
            playWindChimeHarmony(level, pos, random, 0.65F, false);
            level.sendParticles(CHIME_CYAN_MOTE,
                    pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                    3, 0.18D, 0.16D, 0.18D, 0.01D);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        int soundChance = level.isRaining() ? 22 : 48;
        if (random.nextInt(soundChance) == 0) {
            float p1 = PENTATONIC_PITCHES[random.nextInt(PENTATONIC_PITCHES.length)];
            float p2 = PENTATONIC_PITCHES[random.nextInt(PENTATONIC_PITCHES.length)];
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.52F, p1, false);
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.34F, p2, false);
        }
        if (random.nextInt(10) == 0) {
            level.addParticle(
                    CHIME_CYAN_MOTE,
                    pos.getX() + 0.30D + random.nextDouble() * 0.40D,
                    pos.getY() + 0.18D + random.nextDouble() * 0.55D,
                    pos.getZ() + 0.30D + random.nextDouble() * 0.40D,
                    (random.nextDouble() - 0.5D) * 0.01D,
                    -0.006D,
                    (random.nextDouble() - 0.5D) * 0.01D
            );
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        if (entity == null || entity.isSpectator()) {
            return;
        }
        // Only ring when the entity is actually moving or brushing through the chime tubes
        if (entity.getDeltaMovement().lengthSqr() < 1.0E-4D) {
            return;
        }
        long now = level.getGameTime();
        Long last = ENTITY_CHIME_COOLDOWNS.get(entity.getId());
        if (last != null && Math.abs(now - last) < WALK_THROUGH_COOLDOWN_TICKS) {
            return;
        }
        ENTITY_CHIME_COOLDOWNS.put(entity.getId(), now);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            playWindChimeHarmony(serverLevel, pos, serverLevel.getRandom(), 0.95F, true);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + 0.48D, pos.getZ() + 0.5D,
                    5, 0.22D, 0.22D, 0.22D, 0.02D);

            if (entity instanceof LivingEntity living) {
                Holder<MobEffect> hush = WhisperingHushEffect.resolveHolder();
                if (hush != null) {
                    living.addEffect(new MobEffectInstance(hush, 160, 0, false, true, true));
                }
            }
            // Gently calm nearby aggroed neutral wildlife within 8 blocks
            AABB calmBox = new AABB(pos).inflate(8.0D);
            for (LivingEntity nearby : serverLevel.getEntitiesOfClass(LivingEntity.class, calmBox, LivingEntity::isAlive)) {
                if (nearby instanceof NeutralMob neutral && neutral.isAngry()) {
                    neutral.stopBeingAngry();
                }
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            playWindChimeHarmony(serverLevel, pos, serverLevel.getRandom(), 1.0F, true);
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    6, 0.22D, 0.22D, 0.22D, 0.02D);
        }
        return InteractionResult.SUCCESS;
    }
}
