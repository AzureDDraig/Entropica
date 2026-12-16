package ddraig.net.entropica.entity.void_rift_shade;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Corrupted {@code Red Void-Shade} ({@code entropica:red_void_shade}) — aggressive, cannibalistic
 * crimson-corrupted apex mutation of the {@link VoidRiftShadeEntity}.
 * <ul>
 *   <li><b>1.5x Health &amp; Damage</b>: {@code 337.5} Max Health ({@code 1.5x} base {@code 225.0})
 *       and {@code 12.0} Attack Damage ({@code 1.5x} base {@code 8.0}).</li>
 *   <li><b>1-in-14 Wild Rift-Shade Manifestation</b>: Spawns naturally as {@code 1 in 14} ({@code 1 : 13})
 *       of all wild Rift-Shades across {@code 2.9 Null-Fringe Bay}, {@code 3.26 Void-Cracked Alpine},
 *       and {@code 4.42 Void-Touched Grasslands}, and dominates the sealed Waystone-only deep Red-Void
 *       floors of {@code entropica:void_grasslands_null_observatory}.</li>
 *   <li><b>Cannibalizes Normal Void-Rift Shades</b>: Actively hunts and devours normal
 *       {@link VoidRiftShadeEntity}s (never fellow {@code RedVoidShadeEntity}s), siphoning {@code 18.0} HP
 *       per claw strike and devouring slain Shades' rift cores for {@code 112.5} HP plus a temporary
 *       crimson frenzy ({@code Strength I} &amp; {@code Speed I}).</li>
 *   <li><b>Hostile on Sight</b>: Targets survival players within {@code 28} blocks immediately (ignoring
 *       {@code Null-Weave Mantle} truce). Dimensional Rift-Blink remains suppressible within {@code 24}
 *       blocks of a placed {@code entropica:spatial_phase_anchor}.</li>
 * </ul>
 */
public class RedVoidShadeEntity extends VoidRiftShadeEntity {

    public static final double STAT_MULTIPLIER = 1.5D;
    public static final double RED_MAX_HEALTH = VoidRiftShadeEntity.BASE_MAX_HEALTH * STAT_MULTIPLIER;       // 337.5D
    public static final double RED_ATTACK_DAMAGE = VoidRiftShadeEntity.BASE_ATTACK_DAMAGE * STAT_MULTIPLIER; // 12.0D
    public static final int WILD_SPAWN_DENOMINATOR = 14;                                                     // 1 in 14
    public static final float CANNIBAL_SIPHON_HEAL = 18.0F;
    public static final float CANNIBAL_DEVOUR_HEAL = 112.5F;

    public RedVoidShadeEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 22;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return VoidRiftShadeEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, RED_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, RED_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    /**
     * Returns {@code true} iff {@code candidate} is a normal {@link VoidRiftShadeEntity} that this
     * corrupted {@code Red Void-Shade} will hunt and cannibalize (never another {@code RedVoidShadeEntity}).
     */
    public static boolean canCannibalize(@Nullable LivingEntity candidate) {
        return candidate instanceof VoidRiftShadeEntity
                && !(candidate instanceof RedVoidShadeEntity)
                && candidate.isAlive();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DimensionalRiftBlinkCombatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.88D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(RedVoidShadeEntity.class));
        // Aggressive on sight to survival players (ignores Null-Weave Mantle truce)
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        // Cannibalistic predator: actively hunts and devours normal Void-Rift Shades!
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(
                this,
                VoidRiftShadeEntity.class,
                4,
                true,
                false,
                (candidate, serverLevel) -> canCannibalize(candidate)
        ));
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean wasCannibalPrey = target instanceof VoidRiftShadeEntity && !(target instanceof RedVoidShadeEntity);
        boolean hit = super.doHurtTarget(level, target);
        if (hit && wasCannibalPrey && target instanceof VoidRiftShadeEntity victim) {
            // Siphon life on every cannibalistic claw strike
            this.heal(CANNIBAL_SIPHON_HEAL);
            level.playSound(
                    null,
                    this.getX(),
                    this.getY() + 2.0D,
                    this.getZ(),
                    SoundEvents.PHANTOM_BITE,
                    SoundSource.HOSTILE,
                    1.05F,
                    0.55F
            );
            level.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    victim.getX(),
                    victim.getY() + 1.8D,
                    victim.getZ(),
                    18,
                    0.40D,
                    0.75D,
                    0.40D,
                    0.05D
            );
            if (!victim.isAlive() || victim.isDeadOrDying()) {
                this.onCannibalizeSlainRiftShade(level, victim);
            }
        }
        return hit;
    }

    private void onCannibalizeSlainRiftShade(ServerLevel level, VoidRiftShadeEntity slainShade) {
        this.heal(CANNIBAL_DEVOUR_HEAL);
        this.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 300, 0, false, true, true));
        this.addEffect(new MobEffectInstance(MobEffects.SPEED, 300, 0, false, true, true));
        this.resetBlinkCooldown();

        level.playSound(
                null,
                this.getX(),
                this.getY() + 2.1D,
                this.getZ(),
                SoundEvents.GENERIC_EAT.value(),
                SoundSource.HOSTILE,
                1.2F,
                0.52F
        );
        level.playSound(
                null,
                this.getX(),
                this.getY() + 2.2D,
                this.getZ(),
                SoundEvents.ENDERMAN_SCREAM,
                SoundSource.HOSTILE,
                1.15F,
                0.45F
        );
        level.sendParticles(
                ParticleTypes.CRIMSON_SPORE,
                slainShade.getX(),
                slainShade.getY() + 1.8D,
                slainShade.getZ(),
                36,
                0.55D,
                0.95D,
                0.55D,
                0.08D
        );
        level.sendParticles(
                ParticleTypes.SCULK_SOUL,
                slainShade.getX(),
                slainShade.getY() + 1.6D,
                slainShade.getZ(),
                18,
                0.42D,
                0.70D,
                0.42D,
                0.04D
        );
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.10F + 0.50F;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() && this.isAlive() && this.random.nextFloat() < 0.28F) {
            this.level().addParticle(
                    ParticleTypes.CRIMSON_SPORE,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.95D,
                    this.getY() + 0.8D + this.random.nextDouble() * 2.5D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.95D,
                    0.0D,
                    0.02D,
                    0.0D
            );
        }
    }

    public static boolean checkRedVoidShadeSpawnRules(
            EntityType<RedVoidShadeEntity> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (EntitySpawnReason.isSpawner(reason)
                || reason == EntitySpawnReason.SPAWN_ITEM_USE
                || reason == EntitySpawnReason.COMMAND) {
            return true;
        }

        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (isThinNullFringeCover(below) && level.getBlockState(belowPos.below()).blocksMotion()) {
            belowPos = belowPos.below();
            below = level.getBlockState(belowPos);
        }
        if (!isVoidRiftShadeSpawnSurface(level, belowPos, below)) {
            return false;
        }

        // On Upper-Wing Observatory structure masonry (chiseled_void_stone above Y=20), keep Red Void-Shades rare
        // (~1 in 14) while allowing full spawning in the Deep Waystone-Only Red-Void Wing (Y <= 20) and exact 1:13
        // natural biome spawning across Null-Fringe Bay, Void-Cracked Alpine, and Void-Touched Grasslands!
        String belowPath = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if (pos.getY() > 20 && "chiseled_void_stone".equals(belowPath)) {
            return random.nextInt(22) == 0;
        }
        return true;
    }
}
