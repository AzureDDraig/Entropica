package ddraig.net.entropica.block.biome19;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Silver-Pine Warden Lantern — standing/hanging boreal ranger lantern framed in Silver Pine,
 * Cyan Arcanite, and Taiga Glass (using parent model crimson_tide_lantern).
 * Emits Light 15, clears Freezing & Slowness within 16 blocks, gently encourages nearby sapling
 * and wintergreen growth, and outlines prowling hostile monsters within 12 blocks with faint Glowing.
 */
public class SilverPineLanternBlock extends LanternBlock {
    public static final MapCodec<SilverPineLanternBlock> CODEC = simpleCodec(SilverPineLanternBlock::new);
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final double SHELTER_RADIUS = 16.0D;
    public static final double WARD_MONSTER_RADIUS = 12.0D;

    protected static final VoxelShape STANDING_SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 15.0D, 13.0D);
    protected static final VoxelShape HANGING_SHAPE = Block.box(3.0D, 1.0D, 3.0D, 13.0D, 16.0D, 13.0D);

    public SilverPineLanternBlock(Properties properties) {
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
            pulseBorealWardenAura(serverLevel, pos, serverLevel.random);
            serverLevel.scheduleTick(pos, this, 40);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        pulseBorealWardenAura(level, pos, random);
        level.scheduleTick(pos, this, 40);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        pulseBorealWardenAura(level, pos, random);
        level.scheduleTick(pos, this, 40);
    }

    public static void pulseBorealWardenAura(ServerLevel level, BlockPos pos, RandomSource random) {
        AABB shelterBox = new AABB(pos).inflate(SHELTER_RADIUS);
        List<Player> players = level.getEntitiesOfClass(Player.class, shelterBox,
                p -> p.isAlive() && !p.isSpectator());
        for (Player player : players) {
            if (player.getTicksFrozen() > 0) {
                player.setTicksFrozen(0);
            }
            if (player.hasEffect(MobEffects.SLOWNESS)) {
                player.removeEffect(MobEffects.SLOWNESS);
            }
        }

        // Outline prowling hostile monsters within 12 blocks under dark pine canopies
        AABB wardBox = new AABB(pos).inflate(WARD_MONSTER_RADIUS);
        List<LivingEntity> hostiles = level.getEntitiesOfClass(LivingEntity.class, wardBox,
                e -> e instanceof Enemy && e.isAlive() && !e.isSpectator());
        for (LivingEntity monster : hostiles) {
            monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false, true));
        }

        // Gently nudge nearby sapling / wintergreen / moss growth within 5 blocks
        if (random.nextInt(4) == 0) {
            BlockPos samplePos = pos.offset(
                    random.nextInt(11) - 5,
                    random.nextInt(5) - 2,
                    random.nextInt(11) - 5
            );
            BlockState target = level.getBlockState(samplePos);
            if (target.getBlock() instanceof SaplingBlock
                    || target.getBlock() instanceof SilverWintergreenBlock
                    || target.getBlock() instanceof BonemealableBlock) {
                target.randomTick(level, samplePos, random);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            pulseBorealWardenAura(serverLevel, pos, serverLevel.random);
            if (!serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
                serverLevel.scheduleTick(pos, this, 40);
            }
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.3F);
            serverLevel.playSound(null, pos, SoundEvents.LANTERN_HIT, SoundSource.BLOCKS, 0.65F, 1.15F);
            serverLevel.sendParticles(new DustParticleOptions(0x76E0CA, 0.9F),
                    pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                    8, 0.25D, 0.25D, 0.25D, 0.02D);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(7) == 0) {
            double yBase = state.getValue(HANGING) ? 0.52D : 0.48D;
            double x = pos.getX() + 0.32D + random.nextDouble() * 0.36D;
            double y = pos.getY() + yBase + (random.nextDouble() - 0.5D) * 0.24D;
            double z = pos.getZ() + 0.32D + random.nextDouble() * 0.36D;
            if (random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.01D, 0.0D);
            } else {
                level.addParticle(new DustParticleOptions(0x76E0CA, 0.72F), x, y, z, 0.0D, 0.012D, 0.0D);
            }
        }
    }
}
