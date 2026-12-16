package ddraig.net.entropica.block.biome26;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.effect.RiftStrideEffect;
import ddraig.net.entropica.item.biome18.CloudStepCramponsItem;
import ddraig.net.entropica.item.biome26.RiftStepBootsItem;
import ddraig.net.entropica.item.biome9.LeviathanRiftBeltItem;
import ddraig.net.entropica.item.biome9.NullWeaveMantleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Gravity-Shear Rift Trap ({@code entropica:void_gravity_trap}) — sunken concentric ring-grate
 * Void Stone floor block hiding a pressurized spatial pinhole vent:
 * <ul>
 *   <li>Stepping on it or powering it with Redstone unleashes a {@code 3.2D}-radius upward
 *       spatial gravity shear ({@code Levitation IV} for {@code 28}t + {@code 2.5F} magic damage).</li>
 *   <li>Exempts sneaking entities, Creative/Spectator players, wearers/carriers of Rift-Step Boots,
 *       Leviathan Rift-Belt, Null-Weave Mantle, Cloud-Step Crampons, entities with Rift-Stride,
 *       and native Void/Aegis fauna.</li>
 * </ul>
 */
public class VoidGravityTrapBlock extends Block {
    public static final MapCodec<VoidGravityTrapBlock> CODEC = simpleCodec(VoidGravityTrapBlock::new);
    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    public static final int COOLDOWN_TICKS = 20;
    public static final double SHEAR_RADIUS = 3.2D;

    private static final Set<String> EXEMPT_FAUNA_IDS = Set.of(
            "enderman",
            "void_rift_shade",
            "red_void_shade",
            "void_shadow_gargoyle",
            "void_arachne",
            "obsidian_golem",
            "void_root_maw_lizard",
            "aegis_tortoise",
            "ovis",
            "eclipse_ibex"
    );

    public VoidGravityTrapBlock(Properties properties) {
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
        if (isExemptFromGravityShear(living)) {
            return;
        }
        triggerGravityShear(serverLevel, pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            boolean powered = serverLevel.hasNeighborSignal(pos);
            if (powered && !state.getValue(TRIGGERED)) {
                triggerGravityShear(serverLevel, pos, state);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        if (level.hasNeighborSignal(pos)) {
            fireGravityShear(level, pos);
            level.scheduleTick(pos, this, COOLDOWN_TICKS);
        } else if (state.getValue(TRIGGERED)) {
            level.setBlock(pos, state.setValue(TRIGGERED, false), 3);
        }
    }

    public void triggerGravityShear(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getValue(TRIGGERED)) {
            level.setBlock(pos, state.setValue(TRIGGERED, true), 3);
            fireGravityShear(level, pos);
            level.scheduleTick(pos, this, COOLDOWN_TICKS);
        }
    }

    public static void fireGravityShear(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.05D;
        double cz = pos.getZ() + 0.5D;

        level.sendParticles(ParticleTypes.PORTAL, cx, cy + 0.65D, cz, 32, 0.95D, 0.75D, 0.95D, 0.30D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, cx, cy + 0.55D, cz, 24, 0.85D, 0.70D, 0.85D, 0.08D);
        level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.90F, 0.75F);

        AABB shearBox = new AABB(
                cx - SHEAR_RADIUS, pos.getY() + 0.75D, cz - SHEAR_RADIUS,
                cx + SHEAR_RADIUS, pos.getY() + 1.0D + SHEAR_RADIUS + 0.8D, cz + SHEAR_RADIUS
        );
        double maxDistSq = SHEAR_RADIUS * SHEAR_RADIUS;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, shearBox)) {
            if (!target.isAlive() || isExemptFromGravityShear(target)) {
                continue;
            }
            double dx = target.getX() - cx;
            double dz = target.getZ() - cz;
            if (dx * dx + dz * dz > maxDistSq) {
                continue;
            }
            target.hurtServer(level, level.damageSources().magic(), 2.5F);
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 28, 3, false, true, true));
            Vec3 dm = target.getDeltaMovement();
            target.setDeltaMovement(dm.x, Math.max(dm.y, 0.38D), dm.z);
            target.hurtMarked = true;
        }
    }

    public static boolean isVoidOrAegisFauna(LivingEntity living) {
        if (living == null) {
            return false;
        }
        if (living instanceof EnderMan) {
            return true;
        }
        String typePath = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).getPath();
        return EXEMPT_FAUNA_IDS.contains(typePath);
    }

    public static boolean hasLeviathanRiftBelt(LivingEntity living) {
        if (living == null) {
            return false;
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack st = living.getItemBySlot(slot);
            if (!st.isEmpty() && isRiftBeltStack(st)) {
                return true;
            }
        }
        if (living instanceof Player player) {
            var inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack st = inv.getItem(i);
                if (!st.isEmpty() && isRiftBeltStack(st)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isRiftBeltStack(ItemStack stack) {
        if (stack.getItem() instanceof LeviathanRiftBeltItem) {
            return true;
        }
        return "leviathan_rift_belt".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
    }

    public static boolean isExemptFromGravityShear(LivingEntity living) {
        if (living == null) {
            return true;
        }
        if (living.isShiftKeyDown() || living.isSteppingCarefully()) {
            return true;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        if (isVoidOrAegisFauna(living)) {
            return true;
        }
        if (RiftStepBootsItem.hasRiftBoots(living)
                || NullWeaveMantleItem.hasNullWeaveMantle(living)
                || CloudStepCramponsItem.hasCloudStepCrampons(living)
                || hasLeviathanRiftBelt(living)
                || RiftStrideEffect.hasRiftStride(living)) {
            return true;
        }
        return false;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(TRIGGERED) || random.nextInt(10) == 0) {
            double x = pos.getX() + 0.42D + random.nextDouble() * 0.16D;
            double y = pos.getY() + 1.02D;
            double z = pos.getZ() + 0.42D + random.nextDouble() * 0.16D;
            level.addParticle(ParticleTypes.REVERSE_PORTAL, x, y, z, 0.0D, 0.025D, 0.0D);
        }
    }
}
