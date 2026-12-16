package ddraig.net.entropica.entity.sun_root_warden;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.entity.barrow_wight_golem.BarrowWightGolemEntity;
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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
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
import java.util.List;

/**
 * H2 — Sun-Scorched Root-Warden ({@code entropica:sun_root_warden}):
 * Towering {@code Aureate Pear} heartwood, {@code Vitae Moss}, and {@code Vitae Spring Stone}
 * cistern guardian housing a blazing golden {@code Vitae} sun-crystal heart in its open ribcage!
 * <ul>
 *   <li><b>Matched 9-Clip Animation Suite</b>: Reuses the {@code 37}-cube / {@code 19}-bone
 *       {@code BarrowWightGolemModel} &amp; {@code BarrowWightGolemAnimations} ({@code DORMANT},
 *       {@code DORMANT_ENTER}, {@code AWAKEN}, {@code IDLE}, {@code WALK}, {@code ATTACK},
 *       {@code SOULFIRE_BURST} as {@code SOLAR_POLLEN_BURST}, {@code HURT}, {@code DEATH}).</li>
 *   <li><b>Mossy Cistern Idol Ambush</b>: Slumbers hunched in {@code STATE_DORMANT} with dimmed eyes
 *       until a player enters {@code 8.5} blocks (or strikes it), then plays {@code AWAKEN}!</li>
 *   <li><b>Pillar-Flushing Forearm Slam &amp; Solar Briar-Pollen Burst</b>: Heavy knockback slams
 *       flush players out from behind {@code Helio-Prism Sentinel} cover pillars!</li>
 *   <li><b>Bottom/Dead-End Water-Pool Root Soak</b>: Standing in regular {@code Water} pools
 *       regenerates {@code +1.5F HP/s} through its roots unless lured onto dry cistern stone!</li>
 * </ul>
 */
public class SunRootWardenEntity extends Monster {

    public static final int STATE_DORMANT = BarrowWightGolemEntity.STATE_DORMANT;
    public static final int STATE_AWAKENING = BarrowWightGolemEntity.STATE_AWAKENING;
    public static final int STATE_ACTIVE = BarrowWightGolemEntity.STATE_ACTIVE;
    public static final int STATE_ENTERING_DORMANT = BarrowWightGolemEntity.STATE_ENTERING_DORMANT;

    public static final double AMBUSH_WAKE_RANGE_SQ = 8.5D * 8.5D;

    private static final EntityDataAccessor<Integer> SENTINEL_STATE =
            SynchedEntityData.defineId(SunRootWardenEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BURSTING_POLLEN =
            SynchedEntityData.defineId(SunRootWardenEntity.class, EntityDataSerializers.BOOLEAN);

    private static final byte EVENT_ROOT_SLAM = 4;
    private static final byte EVENT_POLLEN_BURST = 71;
    private static final byte EVENT_AWAKEN = 72;
    private static final byte EVENT_DORMANT_ENTER = 73;
    private static final byte EVENT_HURT_FLINCH = 74;

    private static final int SLAM_DURATION_TICKS = 36;
    private static final int POLLEN_BURST_DURATION_TICKS = 40;
    private static final int DORMANT_ENTER_DURATION_TICKS = 24;
    private static final int AWAKEN_DURATION_TICKS = 28;
    private static final int CALM_RETURN_TO_DORMANT_TICKS = 260;

    private static final DustParticleOptions SOLAR_HEART_GOLD_DUST = new DustParticleOptions(0xFFD64A, 0.78F);
    private static final DustParticleOptions MOSS_ROOT_GREEN_DUST = new DustParticleOptions(0x74C852, 0.65F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState soulfireBurstAnimationState = new AnimationState();
    public final AnimationState dormantEnterAnimationState = new AnimationState();
    public final AnimationState dormantAnimationState = new AnimationState();
    public final AnimationState awakenAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private int transitionTicks = 0;
    private int slamTicks = 0;
    private int pollenBurstTicks = 0;
    private int combatCooldown = 0;
    private int burstCooldown = 60;
    private int calmIdleTicks = 0;

    public SunRootWardenEntity(EntityType<? extends SunRootWardenEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 18;
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 75.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    public static boolean checkSunRootWardenSpawnRules(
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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SENTINEL_STATE, STATE_DORMANT);
        builder.define(BURSTING_POLLEN, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RootWardenCombatGoal(this));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.85D) {
            @Override
            public boolean canUse() {
                return SunRootWardenEntity.this.getSentinelState() == STATE_ACTIVE
                        && !SunRootWardenEntity.this.isPerformingAttack()
                        && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return SunRootWardenEntity.this.getSentinelState() == STATE_ACTIVE
                        && !SunRootWardenEntity.this.isPerformingAttack()
                        && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F) {
            @Override
            public boolean canUse() {
                return SunRootWardenEntity.this.getSentinelState() == STATE_ACTIVE && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return SunRootWardenEntity.this.getSentinelState() == STATE_ACTIVE && super.canUse();
            }
        });

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                10,
                true,
                false,
                (entity, serverLevel) -> {
                    if (!(entity instanceof Player player)) {
                        return false;
                    }
                    if (this.getSentinelState() == STATE_DORMANT || this.getSentinelState() == STATE_ENTERING_DORMANT) {
                        return this.distanceToSqr(player) <= AMBUSH_WAKE_RANGE_SQ;
                    }
                    return true;
                }
        ));
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        this.setSentinelState(STATE_DORMANT);
        return data;
    }

    public int getSentinelState() {
        return this.entityData.get(SENTINEL_STATE);
    }

    public void setSentinelState(int state) {
        this.entityData.set(SENTINEL_STATE, state);
    }

    public boolean isBurstingPollen() {
        return this.entityData.get(BURSTING_POLLEN);
    }

    private void setBurstingPollen(boolean value) {
        this.entityData.set(BURSTING_POLLEN, value);
    }

    public boolean isPerformingAttack() {
        return this.slamTicks > 0 || this.pollenBurstTicks > 0;
    }

    @Override
    protected int decreaseAirSupply(int air) {
        return air;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        if (effectInstance.is(MobEffects.POISON)) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.DROWN)
                || source.is(DamageTypes.CACTUS)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean isPushable() {
        return this.getSentinelState() == STATE_ACTIVE && super.isPushable();
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (this.getSentinelState() == STATE_DORMANT || this.getSentinelState() == STATE_ENTERING_DORMANT) {
            return;
        }
        super.knockback(strength, x, z);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableTo(level, source)) {
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive()) {
            if (this.getSentinelState() == STATE_DORMANT || this.getSentinelState() == STATE_ENTERING_DORMANT) {
                if (source.getEntity() instanceof LivingEntity attacker) {
                    this.setTarget(attacker);
                }
                this.triggerAwaken(level);
            } else if (!this.isPerformingAttack()) {
                level.broadcastEntityEvent(this, EVENT_HURT_FLINCH);
            }
        }
        return hurt;
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 36 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ROOT_SLAM) {
            this.hurtAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_POLLEN_BURST) {
            this.hurtAnimationState.stop();
            this.soulfireBurstAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_AWAKEN) {
            this.dormantAnimationState.stop();
            this.dormantEnterAnimationState.stop();
            this.awakenAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_DORMANT_ENTER) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.dormantEnterAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_HURT_FLINCH) {
            this.hurtAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.updateClientAnimations();
            this.spawnClientParticles();
            return;
        }

        if (!this.isAlive()) {
            return;
        }

        ServerLevel serverLevel = (ServerLevel) this.level();

        if (this.combatCooldown > 0) {
            this.combatCooldown--;
        }
        if (this.burstCooldown > 0) {
            this.burstCooldown--;
        }

        // Bottom / Dead-End Water-Pool Root Soak Synergy: standing in regular Water heals +1.5F HP/s!
        if (this.isInWater() && this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.5F);
            serverLevel.sendParticles(MOSS_ROOT_GREEN_DUST,
                    this.getX(), this.getY() + 0.5D, this.getZ(),
                    6, 0.35D, 0.25D, 0.35D, 0.02D);
        }

        int state = this.getSentinelState();

        if (state == STATE_DORMANT) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            Player intruder = this.findNearbyIntruder(serverLevel);
            if (intruder != null) {
                this.setTarget(intruder);
                this.triggerAwaken(serverLevel);
            } else if (this.getTarget() != null && this.getTarget().isAlive()) {
                this.triggerAwaken(serverLevel);
            }
            return;
        }

        if (state == STATE_AWAKENING) {
            this.getNavigation().stop();
            if (--this.transitionTicks <= 0) {
                this.setSentinelState(STATE_ACTIVE);
                this.calmIdleTicks = 0;
            }
            return;
        }

        if (state == STATE_ENTERING_DORMANT) {
            this.getNavigation().stop();
            if (this.findNearbyIntruder(serverLevel) != null || (this.getTarget() != null && this.getTarget().isAlive())) {
                this.triggerAwaken(serverLevel);
                return;
            }
            if (--this.transitionTicks <= 0) {
                this.setSentinelState(STATE_DORMANT);
            }
            return;
        }

        this.tickForearmSlam(serverLevel);
        this.tickSolarPollenBurst(serverLevel);
        this.setBurstingPollen(this.pollenBurstTicks > 0);

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            List<Player> nearbyPlayers = serverLevel.getEntitiesOfClass(
                    Player.class,
                    this.getBoundingBox().inflate(10.0D, 5.0D, 10.0D),
                    p -> p.isAlive() && !p.isSpectator()
            );
            if (nearbyPlayers.isEmpty() && !this.isPerformingAttack()) {
                this.calmIdleTicks++;
                if (this.calmIdleTicks >= CALM_RETURN_TO_DORMANT_TICKS) {
                    this.triggerEnterDormant(serverLevel);
                }
            } else {
                this.calmIdleTicks = 0;
            }
        } else {
            this.calmIdleTicks = 0;
        }
    }

    private @Nullable Player findNearbyIntruder(ServerLevel serverLevel) {
        List<Player> nearby = serverLevel.getEntitiesOfClass(
                Player.class,
                this.getBoundingBox().inflate(8.5D, 4.5D, 8.5D),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && this.distanceToSqr(p) <= AMBUSH_WAKE_RANGE_SQ
        );
        return nearby.isEmpty() ? null : nearby.get(0);
    }

    public void triggerAwaken(ServerLevel serverLevel) {
        if (this.getSentinelState() == STATE_AWAKENING || this.getSentinelState() == STATE_ACTIVE) {
            return;
        }
        this.setSentinelState(STATE_AWAKENING);
        this.transitionTicks = AWAKEN_DURATION_TICKS;
        this.calmIdleTicks = 0;
        serverLevel.broadcastEntityEvent(this, EVENT_AWAKEN);
        serverLevel.playSound(null, this.getX(), this.getY() + 1.1D, this.getZ(),
                SoundEvents.IRON_GOLEM_REPAIR, SoundSource.HOSTILE, 0.95F, 0.72F);
        serverLevel.playSound(null, this.getX(), this.getY() + 1.2D, this.getZ(),
                SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 0.95F, 1.15F);
        serverLevel.sendParticles(SOLAR_HEART_GOLD_DUST,
                this.getX(), this.getY() + 1.2D, this.getZ(),
                22, 0.5D, 0.5D, 0.5D, 0.03D);
    }

    public void triggerEnterDormant(ServerLevel serverLevel) {
        if (this.getSentinelState() != STATE_ACTIVE) {
            return;
        }
        this.setSentinelState(STATE_ENTERING_DORMANT);
        this.transitionTicks = DORMANT_ENTER_DURATION_TICKS;
        this.calmIdleTicks = 0;
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_DORMANT_ENTER);
        serverLevel.playSound(null, this.getX(), this.getY() + 0.8D, this.getZ(),
                SoundEvents.WOOD_PLACE, SoundSource.HOSTILE, 1.0F, 0.65F);
    }

    public void startForearmSlam(ServerLevel serverLevel) {
        if (this.isPerformingAttack() || this.getSentinelState() != STATE_ACTIVE) {
            return;
        }
        this.slamTicks = SLAM_DURATION_TICKS;
        this.combatCooldown = 40;
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_ROOT_SLAM);
        serverLevel.playSound(null, this.getX(), this.getY() + 1.2D, this.getZ(),
                SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.0F, 0.76F);
    }

    private void tickForearmSlam(ServerLevel serverLevel) {
        if (this.slamTicks <= 0) {
            return;
        }
        this.slamTicks--;
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.slamTicks > 18) {
            this.getLookControl().setLookAt(target, 28.0F, 28.0F);
        }
        if (this.slamTicks == 18) {
            float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
            Vec3 forward = new Vec3(-Mth.sin(yawRad), 0.0D, Mth.cos(yawRad));
            Vec3 impact = this.position().add(forward.scale(1.45D));

            serverLevel.playSound(null, impact.x, impact.y, impact.z,
                    SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 0.9F, 0.85F);
            serverLevel.sendParticles(SOLAR_HEART_GOLD_DUST,
                    impact.x, impact.y + 0.3D, impact.z,
                    18, 0.7D, 0.25D, 0.7D, 0.04D);

            List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    this.getBoundingBox().inflate(2.7D, 1.8D, 2.7D),
                    e -> e != this && e.isAlive() && !(e instanceof SunRootWardenEntity) && e.position().distanceToSqr(impact) <= 7.2D
            );
            float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
            for (LivingEntity victim : victims) {
                victim.hurtServer(serverLevel, this.damageSources().mobAttack(this), dmg);
                double dx = this.getX() - victim.getX();
                double dz = this.getZ() - victim.getZ();
                victim.knockback(1.05D, dx, dz);
                Vec3 cur = victim.getDeltaMovement();
                victim.setDeltaMovement(cur.x, Math.max(cur.y, 0.28D), cur.z);
                victim.hurtMarked = true;
            }
        }
    }

    public void startSolarPollenBurst(ServerLevel serverLevel) {
        if (this.isPerformingAttack() || this.getSentinelState() != STATE_ACTIVE) {
            return;
        }
        this.pollenBurstTicks = POLLEN_BURST_DURATION_TICKS;
        this.combatCooldown = 50;
        this.burstCooldown = 140;
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_POLLEN_BURST);
        serverLevel.playSound(null, this.getX(), this.getY() + 1.2D, this.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.9F, 1.25F);
    }

    private void tickSolarPollenBurst(ServerLevel serverLevel) {
        if (this.pollenBurstTicks <= 0) {
            return;
        }
        this.pollenBurstTicks--;
        if (this.pollenBurstTicks == 18) {
            double radius = 4.8D;
            double maxSq = radius * radius;
            serverLevel.playSound(null, this.getX(), this.getY() + 1.2D, this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.2F, 0.95F);
            serverLevel.sendParticles(SOLAR_HEART_GOLD_DUST,
                    this.getX(), this.getY() + 1.2D, this.getZ(),
                    36, 1.9D, 0.65D, 1.9D, 0.05D);
            serverLevel.sendParticles(ParticleTypes.WAX_ON,
                    this.getX(), this.getY() + 1.2D, this.getZ(),
                    16, 1.7D, 0.55D, 1.7D, 0.04D);

            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    this.getBoundingBox().inflate(radius),
                    e -> e != this
                            && e.isAlive()
                            && !(e instanceof SunRootWardenEntity)
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
                            && this.distanceToSqr(e) <= maxSq
            );
            for (LivingEntity t : targets) {
                if (t instanceof Player || t == this.getTarget()) {
                    t.hurtServer(serverLevel, this.damageSources().mobAttack(this), 6.0F);
                    t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0), this);
                    double dx = this.getX() - t.getX();
                    double dz = this.getZ() - t.getZ();
                    t.knockback(0.65D, dx, dz);
                }
            }
        }
    }

    private void updateClientAnimations() {
        if (this.isDeadOrDying()) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.attackAnimationState.stop();
            this.soulfireBurstAnimationState.stop();
            this.dormantEnterAnimationState.stop();
            this.dormantAnimationState.stop();
            this.awakenAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }

        int state = this.getSentinelState();
        if (state == STATE_DORMANT) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.awakenAnimationState.stop();
            this.dormantEnterAnimationState.stop();
            this.dormantAnimationState.startIfStopped(this.tickCount);
            return;
        }

        if (state == STATE_AWAKENING || state == STATE_ENTERING_DORMANT) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.dormantAnimationState.stop();
            return;
        }

        this.dormantAnimationState.stop();
        this.dormantEnterAnimationState.stop();

        double hSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        if (hSpeedSqr > 3.5E-4D || this.walkAnimation.speed() > 0.06F) {
            this.walkAnimationState.startIfStopped(this.tickCount);
            this.idleAnimationState.stop();
        } else {
            this.idleAnimationState.startIfStopped(this.tickCount);
            this.walkAnimationState.stop();
        }
    }

    private void spawnClientParticles() {
        if (this.isDeadOrDying() || this.getSentinelState() == STATE_DORMANT) {
            return;
        }
        if (this.random.nextInt(5) == 0) {
            this.level().addParticle(
                    this.random.nextInt(3) == 0 ? MOSS_ROOT_GREEN_DUST : SOLAR_HEART_GOLD_DUST,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.55D,
                    this.getY() + 1.25D + (this.random.nextDouble() - 0.5D) * 0.3D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.55D,
                    0.0D, 0.012D, 0.0D
            );
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("SentinelState", Codec.INT, this.getSentinelState());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        int saved = input.read("SentinelState", Codec.INT).orElse(STATE_DORMANT);
        this.setSentinelState(saved == STATE_ACTIVE ? STATE_ACTIVE : STATE_DORMANT);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getSentinelState() == STATE_DORMANT ? null : SoundEvents.WOODEN_TRAPDOOR_OPEN;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (this.getSentinelState() == STATE_ACTIVE) {
            this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.7F, 0.85F);
        }
    }

    static class RootWardenCombatGoal extends Goal {
        private final SunRootWardenEntity warden;

        RootWardenCombatGoal(SunRootWardenEntity warden) {
            this.warden = warden;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.warden.getTarget();
            return target != null && target.isAlive() && this.warden.getSentinelState() == STATE_ACTIVE;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.warden.getTarget();
            return target != null && target.isAlive() && this.warden.getSentinelState() == STATE_ACTIVE;
        }

        @Override
        public void tick() {
            LivingEntity target = this.warden.getTarget();
            if (target == null || !(this.warden.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            this.warden.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.warden.isPerformingAttack()) {
                this.warden.getNavigation().stop();
                return;
            }

            double distSq = this.warden.distanceToSqr(target);
            if (distSq <= 6.25D && this.warden.combatCooldown <= 0) {
                this.warden.startForearmSlam(serverLevel);
            } else if (distSq <= 20.25D && this.warden.burstCooldown <= 0 && this.warden.combatCooldown <= 0) {
                this.warden.startSolarPollenBurst(serverLevel);
            } else {
                this.warden.getNavigation().moveTo(target, 1.05D);
            }
        }
    }
}
