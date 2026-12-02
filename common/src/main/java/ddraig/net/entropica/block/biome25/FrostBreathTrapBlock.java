package ddraig.net.entropica.block.biome25;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.entity.barrow_hound.BarrowHoundEntity;
import ddraig.net.entropica.entity.barrow_wight_golem.BarrowWightGolemEntity;
import ddraig.net.entropica.entity.cryo_stalker.CryoStalkerEntity;
import ddraig.net.entropica.item.biome3.CryoInsulatedArmorItem;
import ddraig.net.entropica.item.biome8.BarrowSlateGreavesItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Frost-Draft Trap Stone ({@code entropica:frost_breath_trap}) — ancient chiseled cross-slit
 * Barrow flagstone hiding a hollow permafrost draught shaft:
 * <ul>
 *   <li>Stepping on it (unless sneaking, wearing {@link BarrowSlateGreavesItem}, undead, or native frost-tomb fauna)
 *       or powering it with Redstone blasts a {@code 3.5}-block column of freezing crypt air upward.</li>
 *   <li>Deals {@code 3.0F} freeze damage, adds {@code +60} freeze ticks, and inflicts {@code Slowness III} ({@code 70}t).</li>
 *   <li>Mineable with a pickaxe for player base defense and Redstone contraptions.</li>
 * </ul>
 */
public class FrostBreathTrapBlock extends Block {
    public static final MapCodec<FrostBreathTrapBlock> CODEC = simpleCodec(FrostBreathTrapBlock::new);
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    public static final int COOLDOWN_TICKS = 24;
    public static final double DRAUGHT_HEIGHT = 3.5D;

    public FrostBreathTrapBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TRIGGERED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIGGERED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(TRIGGERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (living.isShiftKeyDown() || isExemptFromStepTrigger(living)) {
            return;
        }
        triggerDraught(serverLevel, pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            boolean powered = serverLevel.hasNeighborSignal(pos);
            if (powered && !state.getValue(TRIGGERED)) {
                triggerDraught(serverLevel, pos, state);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        if (level.hasNeighborSignal(pos)) {
            fireFrostDraughtBlast(level, pos);
            level.scheduleTick(pos, this, COOLDOWN_TICKS);
        } else if (state.getValue(TRIGGERED)) {
            level.setBlock(pos, state.setValue(TRIGGERED, false), 3);
        }
    }

    public static boolean isExemptFromStepTrigger(LivingEntity living) {
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        if (living.getType().is(EntityTypeTags.UNDEAD)
                || living instanceof BarrowHoundEntity
                || living instanceof BarrowWightGolemEntity
                || living instanceof CryoStalkerEntity) {
            return true;
        }
        return BarrowSlateGreavesItem.hasBarrowSlateGreaves(living);
    }

    public void triggerDraught(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getValue(TRIGGERED)) {
            level.setBlock(pos, state.setValue(TRIGGERED, true), 3);
            fireFrostDraughtBlast(level, pos);
            level.scheduleTick(pos, this, COOLDOWN_TICKS);
        }
    }

    public static void fireFrostDraughtBlast(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.02D;
        double cz = pos.getZ() + 0.5D;

        level.sendParticles(ParticleTypes.SNOWFLAKE, cx, cy + 0.9D, cz, 26, 0.24D, 0.95D, 0.24D, 0.06D);
        level.sendParticles(ParticleTypes.WHITE_ASH, cx, cy + 0.7D, cz, 18, 0.28D, 0.75D, 0.28D, 0.04D);
        level.playSound(null, pos, SoundEvents.BREEZE_IDLE_AIR, SoundSource.BLOCKS, 0.85F, 0.65F);
        level.playSound(null, pos, SoundEvents.PLAYER_HURT_FREEZE, SoundSource.BLOCKS, 0.65F, 0.90F);

        AABB blastBox = new AABB(
                pos.getX() + 0.08D, pos.getY() + 0.95D, pos.getZ() + 0.08D,
                pos.getX() + 0.92D, pos.getY() + 1.0D + DRAUGHT_HEIGHT, pos.getZ() + 0.92D
        );
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, blastBox)) {
            if (!target.isAlive() || isExemptFromStepTrigger(target)) {
                continue;
            }
            boolean cryoInsulated = CryoInsulatedArmorItem.hasAnyCryoInsulation(target);
            float dmg = cryoInsulated ? 1.0F : 3.0F;
            target.hurtServer(level, level.damageSources().freeze(), dmg);
            if (!cryoInsulated) {
                target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 40, target.getTicksFrozen() + 60));
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 2, false, true, true));
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(TRIGGERED) || random.nextInt(9) == 0) {
            double x = pos.getX() + 0.35D + random.nextDouble() * 0.30D;
            double y = pos.getY() + 1.02D;
            double z = pos.getZ() + 0.35D + random.nextDouble() * 0.30D;
            level.addParticle(ParticleTypes.WHITE_ASH, x, y, z, 0.0D, 0.025D, 0.0D);
        }
    }
}
