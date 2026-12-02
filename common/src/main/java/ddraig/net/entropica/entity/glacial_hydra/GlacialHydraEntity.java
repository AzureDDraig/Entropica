package ddraig.net.entropica.entity.glacial_hydra;

import ddraig.net.entropica.event.ModEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class GlacialHydraEntity extends PathfinderMob implements Enemy {

    public static final byte EVENT_MELEE_ATTACK = 71;
    public static final byte EVENT_RANGED_BREATH = 72;

    private static final EntityDataAccessor<Boolean> ATTACKING =
            SynchedEntityData.defineId(GlacialHydraEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState swimAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState rangedAttackAnimationState = new AnimationState();

    private int breathCooldown = 0;
    private int clientMeleeTicks = 0;
    private int clientRangedTicks = 0;

    public GlacialHydraEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 480.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    public static boolean checkGlacialHydraSpawnRules(
            EntityType<GlacialHydraEntity> type,
            ServerLevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        if (EntitySpawnReason.isSpawner(reason)
                || reason == EntitySpawnReason.SPAWN_ITEM_USE
                || reason == EntitySpawnReason.COMMAND) {
            return true;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        // Solitary apex rarity: skip initial chunk pre-population, require a 1-in-40 roll under open sky,
        // and allow at most 1 wild Glacial Hydra within a 128-block territory.
        if (reason == EntitySpawnReason.CHUNK_GENERATION) {
            return false;
        }
        if (random.nextInt(40) != 0 || !level.canSeeSky(pos)) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (!belowState.blocksMotion() && level.getBlockState(belowPos.below()).blocksMotion()) {
            belowPos = belowPos.below();
            belowState = level.getBlockState(belowPos);
        }
        if (!ModEntityEvents.isColdOrSkerriesSpawnSurface(level, belowPos, belowState)) {
            return false;
        }
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            if (!serverLevel.getEntitiesOfClass(
                    GlacialHydraEntity.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(128.0D)
            ).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACKING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new GlacialBreathGoal(this));
        this.goalSelector.addGoal(3, new GlacialMeleeAttackGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_MELEE_ATTACK) {
            this.rangedAttackAnimationState.stop();
            this.clientRangedTicks = 0;
            this.attackAnimationState.start(this.tickCount);
            this.clientMeleeTicks = 20;
            return;
        }
        if (id == EVENT_RANGED_BREATH) {
            this.attackAnimationState.stop();
            this.clientMeleeTicks = 0;
            this.rangedAttackAnimationState.start(this.tickCount);
            this.clientRangedTicks = 28;
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            if (this.clientMeleeTicks > 0) {
                this.clientMeleeTicks--;
                if (this.clientMeleeTicks == 0) {
                    this.attackAnimationState.stop();
                }
            }
            if (this.clientRangedTicks > 0) {
                this.clientRangedTicks--;
                if (this.clientRangedTicks == 0) {
                    this.rangedAttackAnimationState.stop();
                }
            }

            if (this.isInWater()) {
                this.idleAnimationState.stop();
                this.walkAnimationState.stop();
                this.swimAnimationState.startIfStopped(this.tickCount);
            } else if (this.getDeltaMovement().horizontalDistanceSqr() > 0.0001D) {
                this.idleAnimationState.stop();
                this.swimAnimationState.stop();
                this.walkAnimationState.startIfStopped(this.tickCount);
            } else {
                this.walkAnimationState.stop();
                this.swimAnimationState.stop();
                this.idleAnimationState.startIfStopped(this.tickCount);
            }

            // Ambient frost motes along the three-headed serpentine body
            if (this.random.nextFloat() < 0.22F) {
                this.level().addParticle(ParticleTypes.SNOWFLAKE,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 2.2D,
                        this.getY() + 0.3D + this.random.nextDouble() * 1.4D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 2.2D,
                        0.0D, -0.04D, 0.0D);
            }
        } else {
            if (this.breathCooldown > 0) {
                this.breathCooldown--;
            }

            // Glacial regeneration on vanilla & Entropica ice / snow surfaces
            if (this.tickCount % 40 == 0) {
                BlockPos pos = this.blockPosition().below();
                BlockState state = this.level().getBlockState(pos);
                String blockPath = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                if (state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)
                        || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW)
                        || "zephyr_ice".equals(blockPath) || "fulgurite_ice".equals(blockPath)
                        || "mirage_ice".equals(blockPath) || "glacial_rime_crust".equals(blockPath)) {
                    this.heal(3.0F);
                }
            }
        }
    }

    public boolean isAttacking() {
        return this.entityData.get(ATTACKING);
    }

    public void setAttacking(boolean attacking) {
        this.entityData.set(ATTACKING, attacking);
    }

    // --- GOALS ---

    static class GlacialMeleeAttackGoal extends Goal {
        private final GlacialHydraEntity hydra;
        private int attackTick = 0;

        public GlacialMeleeAttackGoal(GlacialHydraEntity hydra) {
            this.hydra = hydra;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.hydra.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = this.hydra.getTarget();
            if (target == null) {
                return;
            }

            this.hydra.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.hydra.getNavigation().moveTo(target, 1.15D);

            double distSq = this.hydra.distanceToSqr(target);
            if (distSq < 12.25D) {
                if (this.attackTick == 0) {
                    this.hydra.setAttacking(true);
                    this.hydra.level().broadcastEntityEvent(this.hydra, EVENT_MELEE_ATTACK);
                    this.attackTick = 20;
                } else if (this.attackTick == 11) {
                    // Matches t = 0.45s ground-flush triple-head bite strike
                    if (this.hydra.distanceToSqr(target) < 14.0D && this.hydra.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        this.hydra.doHurtTarget(serverLevel, target);
                        target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 80, target.getTicksFrozen() + 80));
                        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this.hydra);
                        this.hydra.level().playSound(null, this.hydra.getX(), this.hydra.getY(), this.hydra.getZ(),
                                SoundEvents.POLAR_BEAR_WARNING, SoundSource.HOSTILE, 1.2F, 0.7F);
                    }
                }
            }

            if (this.attackTick > 0) {
                this.attackTick--;
                if (this.attackTick == 0) {
                    this.hydra.setAttacking(false);
                }
            }
        }

        @Override
        public void stop() {
            this.attackTick = 0;
            this.hydra.setAttacking(false);
        }
    }

    static class GlacialBreathGoal extends Goal {
        private final GlacialHydraEntity hydra;
        private int breathTimer = 0;

        public GlacialBreathGoal(GlacialHydraEntity hydra) {
            this.hydra = hydra;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.hydra.getTarget();
            return target != null && target.isAlive()
                    && this.hydra.breathCooldown <= 0
                    && this.hydra.distanceToSqr(target) >= 9.0D
                    && this.hydra.distanceToSqr(target) <= 64.0D;
        }

        @Override
        public void start() {
            this.breathTimer = 28; // Matches 1.4s ATTACK_RANGED animation
            this.hydra.breathCooldown = 120;
            this.hydra.setAttacking(true);
            this.hydra.getNavigation().stop();
            this.hydra.level().broadcastEntityEvent(this.hydra, EVENT_RANGED_BREATH);
            this.hydra.level().playSound(null, this.hydra.getX(), this.hydra.getY(), this.hydra.getZ(),
                    SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
        }

        @Override
        public void tick() {
            this.breathTimer--;
            LivingEntity target = this.hydra.getTarget();
            if (target != null) {
                this.hydra.getLookControl().setLookAt(target, 30.0F, 30.0F);

                // Emit triple-head frost cones once wind-up opens the three jaws (0.4s..1.2s)
                if (this.breathTimer <= 20 && this.breathTimer >= 4 && this.hydra.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    float bodyYawRad = this.hydra.yBodyRot * Mth.DEG_TO_RAD;
                    Vec3 forward = new Vec3(-Mth.sin(bodyYawRad), 0.0D, Mth.cos(bodyYawRad));
                    Vec3 right = new Vec3(forward.z, 0.0D, -forward.x);
                    double[] lateralOffsets = new double[]{-0.55D, 0.0D, 0.55D};

                    for (double lat : lateralOffsets) {
                        Vec3 mouth = this.hydra.position()
                                .add(forward.scale(2.8D))
                                .add(right.scale(lat))
                                .add(0.0D, 0.75D, 0.0D);
                        Vec3 dir = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D)
                                .subtract(mouth).normalize();
                        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                                mouth.x, mouth.y, mouth.z,
                                2, 0.12D, 0.12D, 0.12D, 0.18D);
                        Vec3 mid = mouth.add(dir.scale(1.6D));
                        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                                mid.x, mid.y, mid.z,
                                2, 0.22D, 0.18D, 0.22D, 0.08D);
                    }
                }

                if (this.breathTimer <= 20 && this.breathTimer >= 6 && this.breathTimer % 6 == 0) {
                    if (this.hydra.distanceToSqr(target) <= 64.0D && this.hydra.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                        target.hurtServer(serverLevel, this.hydra.damageSources().freeze(), 4.0F);
                        target.setTicksFrozen(target.getTicksFrozen() + 60);
                        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2), this.hydra);
                    }
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.breathTimer > 0;
        }

        @Override
        public void stop() {
            this.breathTimer = 0;
            this.hydra.setAttacking(false);
        }
    }
}
