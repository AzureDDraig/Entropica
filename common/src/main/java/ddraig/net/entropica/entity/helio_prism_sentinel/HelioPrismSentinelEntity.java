package ddraig.net.entropica.entity.helio_prism_sentinel;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * H1 — Helio-Prism Sentinel ({@code entropica:helio_prism_sentinel}):
 * Hovering chiseled-quartz, bronze-gold astrolabe, and beveled {@code Vitae Glass} mirror sentinel
 * guarding the dry vaults of {@code Resonant Vitae Font & Sun-Cistern} in {@code 4.43 Radiant Fields}.
 * <ul>
 *   <li><b>Matched 6-Clip Animation Suite</b>: Reuses the {@code 31}-cube / {@code 15}-bone
 *       {@code MirageFataSpriteModel} &amp; {@code MirageFataSpriteAnimations} ({@code IDLE}, {@code WALK},
 *       {@code ATTACK} parabolic solar dish, {@code MIRAGE_ILLUSION} arrow-deflecting spin, {@code HURT}, {@code DEATH}).</li>
 *   <li><b>Guardian-Style {@code 3.0s} ({@code 60}-Tick) Solar Lock-On Beam</b>: Pitches all {@code 4}
 *       mirror shields upright into a forward parabolic solar dish while focusing a color-shifting beam
 *       ({@code Amber -> Gold -> White-Hot}) onto its target. Breaking line-of-sight behind a cistern
 *       pillar cancels the charge immediately; unbroken sight at {@code 60} ticks deals {@code 7.0F}
 *       magic damage + {@code 5s} {@code Glowing}!</li>
 *   <li><b>Parabolic Mirror Arrow Deflection</b>: Deflects {@code 65%} of incoming projectile damage
 *       with a spinning mirror flash while focusing its dish!</li>
 * </ul>
 */
public class HelioPrismSentinelEntity extends Monster implements FlyingAnimal {

    public static final int BEAM_CHARGE_DURATION_TICKS = 60; // 3.00s Guardian-style charge!
    public static final double BEAM_ACQUIRE_RANGE = 16.0D;
    public static final double BEAM_MAX_HOLD_RANGE = 19.0D;
    public static final float BEAM_DISCHARGE_DAMAGE = 7.0F;

    private static final EntityDataAccessor<Integer> BEAM_TARGET_ID =
            SynchedEntityData.defineId(HelioPrismSentinelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEAM_CHARGE_TICKS =
            SynchedEntityData.defineId(HelioPrismSentinelEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> MIRROR_SPINNING =
            SynchedEntityData.defineId(HelioPrismSentinelEntity.class, EntityDataSerializers.BOOLEAN);

    private static final byte EVENT_DISH_FOCUS = 4;
    private static final byte EVENT_MIRROR_SPIN = 71;
    private static final byte EVENT_HURT_SHEAR = 72;
    private static final byte EVENT_DEATH_SHATTER = 73;

    private static final DustParticleOptions SOLAR_AMBER_DUST = new DustParticleOptions(0xF6B73C, 0.65F);
    private static final DustParticleOptions SOLAR_WHITE_HOT_DUST = new DustParticleOptions(0xFFFBE0, 0.80F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState mirageIllusionAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private int beamCooldownTicks = 25;
    private int mirrorSpinTicks = 0;

    public HelioPrismSentinelEntity(EntityType<? extends HelioPrismSentinelEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 14;
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, -1.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 55.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.FLYING_SPEED, 0.42D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public static boolean checkHelioPrismSpawnRules(
            EntityType<? extends Monster> type,
            ServerLevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random
    ) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (EntitySpawnReason.isSpawner(spawnReason)
                || spawnReason == EntitySpawnReason.SPAWN_ITEM_USE
                || spawnReason == EntitySpawnReason.COMMAND) {
            return true;
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnReason, pos, random);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEAM_TARGET_ID, 0);
        builder.define(BEAM_CHARGE_TICKS, 0);
        builder.define(MIRROR_SPINNING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new GuardianSolarBeamGoal(this));
        this.goalSelector.addGoal(2, new HoverOrbitStrafeGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 0.9D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getBeamTargetId() {
        return this.entityData.get(BEAM_TARGET_ID);
    }

    public void setBeamTargetId(int entityId) {
        this.entityData.set(BEAM_TARGET_ID, Math.max(0, entityId));
    }

    public int getBeamChargeTicks() {
        return this.entityData.get(BEAM_CHARGE_TICKS);
    }

    public void setBeamChargeTicks(int ticks) {
        this.entityData.set(BEAM_CHARGE_TICKS, Mth.clamp(ticks, 0, BEAM_CHARGE_DURATION_TICKS));
    }

    public boolean isChargingBeam() {
        return this.getBeamTargetId() > 0 && this.getBeamChargeTicks() > 0;
    }

    public float getBeamChargeProgress(float partialTick) {
        if (!this.isChargingBeam()) {
            return 0.0F;
        }
        return Mth.clamp((this.getBeamChargeTicks() + partialTick) / (float) BEAM_CHARGE_DURATION_TICKS, 0.0F, 1.0F);
    }

    public @Nullable LivingEntity getActiveBeamTarget() {
        int id = this.getBeamTargetId();
        if (id <= 0) {
            return null;
        }
        Entity ent = this.level().getEntity(id);
        return (ent instanceof LivingEntity living && living.isAlive()) ? living : null;
    }

    public boolean isMirrorSpinning() {
        return this.entityData.get(MIRROR_SPINNING);
    }

    private void setMirrorSpinning(boolean spinning) {
        this.entityData.set(MIRROR_SPINNING, spinning);
    }

    @Override
    public boolean isFlying() {
        return !this.onGround();
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableTo(level, source)) {
            return false;
        }
        float finalAmount = amount;
        // Parabolic mirror shields deflect 65% of incoming arrow/projectile impact while focusing beam!
        if (this.isChargingBeam() && source.is(DamageTypeTags.IS_PROJECTILE)) {
            finalAmount = amount * 0.35F;
            this.mirrorSpinTicks = 28;
            this.setMirrorSpinning(true);
            level.broadcastEntityEvent(this, EVENT_MIRROR_SPIN);
            level.playSound(null, this.getX(), this.getY() + 0.9D, this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.0F, 1.55F);
            level.sendParticles(ParticleTypes.END_ROD,
                    this.getX(), this.getY() + 0.95D, this.getZ(),
                    10, 0.35D, 0.35D, 0.35D, 0.06D);
        }

        boolean hurt = super.hurtServer(level, source, finalAmount);
        if (hurt && this.isAlive() && !this.isChargingBeam()) {
            level.broadcastEntityEvent(this, EVENT_HURT_SHEAR);
        }
        return hurt;
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            this.setBeamTargetId(0);
            this.setBeamChargeTicks(0);
            serverLevel.broadcastEntityEvent(this, EVENT_DEATH_SHATTER);
            serverLevel.sendParticles(SOLAR_WHITE_HOT_DUST,
                    this.getX(), this.getY() + 0.9D, this.getZ(),
                    20, 0.45D, 0.45D, 0.45D, 0.05D);
        }
        super.die(damageSource);
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 40 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_DISH_FOCUS) {
            this.hurtAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_MIRROR_SPIN) {
            this.mirageIllusionAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_HURT_SHEAR) {
            this.hurtAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_DEATH_SHATTER) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.attackAnimationState.stop();
            this.mirageIllusionAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            if (this.beamCooldownTicks > 0) {
                this.beamCooldownTicks--;
            }
            if (this.mirrorSpinTicks > 0) {
                this.mirrorSpinTicks--;
                if (this.mirrorSpinTicks == 0) {
                    this.setMirrorSpinning(false);
                }
            }
        } else {
            this.updateClientAnimationsAndParticles();
        }
    }

    private void updateClientAnimationsAndParticles() {
        if (this.isDeadOrDying()) {
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }

        if (this.hurtAnimationState.isStarted() && this.hurtAnimationState.getTimeInMillis(this.tickCount) >= 650L) {
            this.hurtAnimationState.stop();
        }
        if (this.mirageIllusionAnimationState.isStarted() && this.mirageIllusionAnimationState.getTimeInMillis(this.tickCount) >= 1600L) {
            this.mirageIllusionAnimationState.stop();
        }

        if (this.isChargingBeam()) {
            // Keep parabolic solar dish deployed throughout the 3.0s Guardian lock-on charge!
            if (!this.attackAnimationState.isStarted() || this.attackAnimationState.getTimeInMillis(this.tickCount) >= 1750L) {
                this.attackAnimationState.start(this.tickCount);
            }
        } else if (this.attackAnimationState.isStarted() && this.attackAnimationState.getTimeInMillis(this.tickCount) >= 1800L) {
            this.attackAnimationState.stop();
        }

        double hSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        if (hSpeedSqr > 1.0E-3D) {
            this.idleAnimationState.stop();
            this.walkAnimationState.startIfStopped(this.tickCount);
        } else {
            this.walkAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }

        if (this.tickCount % (this.isChargingBeam() ? 3 : 10) == 0) {
            this.level().addParticle(
                    this.isChargingBeam() ? SOLAR_WHITE_HOT_DUST : SOLAR_AMBER_DUST,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.85D,
                    this.getY() + 0.65D + this.random.nextDouble() * 0.65D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.85D,
                    0.0D, 0.01D, 0.0D
            );
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("BeamCooldown", Codec.INT, this.beamCooldownTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.beamCooldownTicks = input.read("BeamCooldown", Codec.INT).orElse(20);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.AMETHYST_CLUSTER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_CLUSTER_BREAK;
    }

    /**
     * Guardian-Style 3.0s (60-Tick) Parabolic Solar Lock-On Beam Goal:
     * Locks onto visible target within 16m, tracks them while rising in pitch & brightness,
     * cancels cleanly if line-of-sight is broken behind a pillar, and discharges at 60 ticks!
     */
    static class GuardianSolarBeamGoal extends Goal {
        private final HelioPrismSentinelEntity sentinel;

        GuardianSolarBeamGoal(HelioPrismSentinelEntity sentinel) {
            this.sentinel = sentinel;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.sentinel.beamCooldownTicks > 0) {
                return false;
            }
            LivingEntity target = this.sentinel.getTarget();
            return target != null
                    && target.isAlive()
                    && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))
                    && this.sentinel.distanceToSqr(target) <= BEAM_ACQUIRE_RANGE * BEAM_ACQUIRE_RANGE
                    && this.sentinel.hasLineOfSight(target);
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.sentinel.getTarget();
            return target != null
                    && target.isAlive()
                    && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))
                    && this.sentinel.getBeamTargetId() == target.getId()
                    && this.sentinel.distanceToSqr(target) <= BEAM_MAX_HOLD_RANGE * BEAM_MAX_HOLD_RANGE
                    && this.sentinel.hasLineOfSight(target);
        }

        @Override
        public void start() {
            LivingEntity target = this.sentinel.getTarget();
            if (target == null) {
                return;
            }
            this.sentinel.getNavigation().stop();
            this.sentinel.setBeamTargetId(target.getId());
            this.sentinel.setBeamChargeTicks(1);
            if (this.sentinel.level() instanceof ServerLevel serverLevel) {
                serverLevel.broadcastEntityEvent(this.sentinel, EVENT_DISH_FOCUS);
                serverLevel.playSound(null, this.sentinel.getX(), this.sentinel.getY() + 0.95D, this.sentinel.getZ(),
                        SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 0.85F, 1.35F);
            }
        }

        @Override
        public void stop() {
            boolean cancelledMidCharge = this.sentinel.getBeamChargeTicks() > 0
                    && this.sentinel.getBeamChargeTicks() < BEAM_CHARGE_DURATION_TICKS;
            this.sentinel.setBeamTargetId(0);
            this.sentinel.setBeamChargeTicks(0);
            if (cancelledMidCharge && this.sentinel.level() instanceof ServerLevel serverLevel) {
                // Pillar cover broke line-of-sight! Play cool-down fizzle chime
                this.sentinel.beamCooldownTicks = 35;
                serverLevel.playSound(null, this.sentinel.getX(), this.sentinel.getY() + 0.95D, this.sentinel.getZ(),
                        SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.65F, 1.5F);
            }
        }

        @Override
        public void tick() {
            LivingEntity target = this.sentinel.getTarget();
            if (target == null || !(this.sentinel.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            this.sentinel.getNavigation().stop();
            this.sentinel.setDeltaMovement(this.sentinel.getDeltaMovement().scale(0.82D));
            this.sentinel.getLookControl().setLookAt(target, 35.0F, 35.0F);

            int nextTick = this.sentinel.getBeamChargeTicks() + 1;
            if (nextTick % 10 == 0 && nextTick < BEAM_CHARGE_DURATION_TICKS) {
                float progress = nextTick / (float) BEAM_CHARGE_DURATION_TICKS;
                serverLevel.playSound(null, this.sentinel.getX(), this.sentinel.getY() + 0.95D, this.sentinel.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.95F, 0.90F + 0.85F * progress);
            }

            if (nextTick >= BEAM_CHARGE_DURATION_TICKS) {
                // Unbroken 3.0s line-of-sight! Fire solar prism discharge!
                target.hurtServer(serverLevel, this.sentinel.damageSources().indirectMagic(this.sentinel, this.sentinel), BEAM_DISCHARGE_DAMAGE);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), this.sentinel);

                serverLevel.playSound(null, target.getX(), target.getY() + 1.0D, target.getZ(),
                        SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 1.1F, 1.45F);
                serverLevel.playSound(null, this.sentinel.getX(), this.sentinel.getY() + 0.95D, this.sentinel.getZ(),
                        SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.0F, 1.35F);
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(),
                        18, 0.35D, 0.35D, 0.35D, 0.08D);
                serverLevel.sendParticles(SOLAR_WHITE_HOT_DUST,
                        target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(),
                        14, 0.3D, 0.3D, 0.3D, 0.03D);

                this.sentinel.beamCooldownTicks = 55;
                this.sentinel.setBeamChargeTicks(0);
                this.sentinel.setBeamTargetId(0);
            } else {
                this.sentinel.setBeamChargeTicks(nextTick);
            }
        }
    }

    /**
     * Repositions around pillars between beam charges to regain line-of-sight at hovering height!
     */
    static class HoverOrbitStrafeGoal extends Goal {
        private final HelioPrismSentinelEntity sentinel;
        private int orbitTick = 0;

        HoverOrbitStrafeGoal(HelioPrismSentinelEntity sentinel) {
            this.sentinel = sentinel;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.sentinel.getTarget();
            return target != null && target.isAlive() && !this.sentinel.isChargingBeam();
        }

        @Override
        public void tick() {
            LivingEntity target = this.sentinel.getTarget();
            if (target == null) {
                return;
            }
            this.orbitTick++;
            this.sentinel.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.orbitTick % 14 == 0) {
                double angle = (this.sentinel.getId() * 1.7D) + (this.sentinel.tickCount * 0.09D);
                double desiredRadius = 7.5D;
                double tx = target.getX() + Math.cos(angle) * desiredRadius;
                double ty = target.getY() + 1.8D + Math.sin(angle * 0.7D) * 0.6D;
                double tz = target.getZ() + Math.sin(angle) * desiredRadius;
                this.sentinel.getMoveControl().setWantedPosition(tx, ty, tz, 1.15D);
            }
        }
    }
}
