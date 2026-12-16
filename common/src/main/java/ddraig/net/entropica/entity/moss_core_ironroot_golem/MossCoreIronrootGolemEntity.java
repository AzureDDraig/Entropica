package ddraig.net.entropica.entity.moss_core_ironroot_golem;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.entity.SanguineSapPressBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * M2 — Moss-Core Ironroot Golem ({@code entropica:moss_core_ironroot_golem}, Canonical Fauna 24).
 * Towering neutral orchard sentinel built from interlocking {@code Blood-Root Iron-Oak} roots and
 * mossy stone around a pulsing heart-core:
 * <ul>
 *   <li><b>Stats</b>: {@code 150.0} Health ({@code 75} hearts), {@code 0.21} Speed, {@code 12.0} Attack Damage,
 *       {@code 8.0} Armor, {@code 0.85} Knockback Resistance.</li>
 *   <li><b>Two Official 128x128 Coats</b>: {@code 0 = Crimson-Sap Iron-Oak Coat}
 *       ({@code moss_core_ironroot_golem_crimson.png}, default in {@code 4.49 Crimson Orchard} &amp; all
 *       Blood Materia biomes) and {@code 1 = Emerald Moss-Core Coat} ({@code moss_core_ironroot_golem.png}).</li>
 *   <li><b>Orchard Turf Regeneration ({@code core_pulse})</b>: Passively heals {@code 2.0 HP/s} while standing
 *       on {@code Sinew-Blade Turf}, {@code Crimson Ridge Moss}, {@code Vitae Moss}, {@code Overgrown} stone,
 *       or grass.</li>
 *   <li><b>Heavy Root-Stomp ({@code stomp_slam})</b>: Periodically slams the ground in combat, slowing hostile
 *       targets within {@code 3.5} blocks ({@code Slowness II} for {@code 3s}).</li>
 *   <li><b>Drops</b>: {@code entropica:ironwood_heart_core} + Strong {@code Overgrowth} &amp; {@code Blood}
 *       Materia Essences.</li>
 * </ul>
 */
public class MossCoreIronrootGolemEntity extends PathfinderMob {

    public static final int COAT_CRIMSON_SAP = 0;
    public static final int COAT_EMERALD_MOSS = 1;

    public static final int STOMP_DURATION_TICKS = 42;
    public static final int STOMP_COOLDOWN_TICKS = 140;
    public static final double STOMP_RADIUS = 3.5D;

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_CORE_PULSE = 64;
    private static final byte EVENT_STOMP_SLAM = 65;

    private static final EntityDataAccessor<Integer> COAT_VARIANT =
            SynchedEntityData.defineId(MossCoreIronrootGolemEntity.class, EntityDataSerializers.INT);

    private static final ResourceLocation BLOOD_ROOT_IRON_OAK_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blood_root_iron_oak_log");

    private static final DustParticleOptions CRIMSON_CORE_DUST = new DustParticleOptions(0xF43F5E, 0.82F);
    private static final DustParticleOptions EMERALD_CORE_DUST = new DustParticleOptions(0x34D399, 0.82F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState corePulseAnimationState = new AnimationState();
    public final AnimationState stompSlamAnimationState = new AnimationState();

    private int stompCooldown = 60;
    private int stompActiveTicks = 0;
    private int corePulseCooldown = 100;
    private boolean hasShedBark = false;

    public MossCoreIronrootGolemEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 18;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 150.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.21D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COAT_VARIANT, COAT_CRIMSON_SAP);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.82D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this,
                Monster.class,
                10,
                true,
                false,
                (target, serverLevel) -> !(target instanceof Creeper)
        ));
    }

    public int getCoatVariant() {
        return this.entityData.get(COAT_VARIANT);
    }

    public void setCoatVariant(int variant) {
        this.entityData.set(COAT_VARIANT, variant == COAT_EMERALD_MOSS ? COAT_EMERALD_MOSS : COAT_CRIMSON_SAP);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        boolean bloodBiome = SanguineSapPressBlockEntity.isBloodMateriaBiome(level.getBiome(this.blockPosition()));
        setCoatVariant(bloodBiome ? COAT_CRIMSON_SAP : COAT_EMERALD_MOSS);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    public static boolean checkIronrootGolemSpawnRules(
            EntityType<MossCoreIronrootGolemEntity> type,
            LevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random
    ) {
        BlockState below = level.getBlockState(pos.below());
        return isOrchardSentinelGround(below) && level.getRawBrightness(pos, 0) > 5;
    }

    public static boolean isOrchardSentinelGround(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.endsWith("_turf")
                || path.endsWith("_turf_slab")
                || path.endsWith("_moss")
                || path.startsWith("overgrown_")
                || "sanguine_stone".equals(path)
                || "red_clay_sand".equals(path);
    }

    public static boolean isRegenerativeTurf(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MOSS_BLOCK)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.endsWith("_turf")
                || path.endsWith("_turf_slab")
                || path.endsWith("_moss")
                || path.startsWith("overgrown_");
    }

    @Override
    protected int calculateFallDamage(double fallDistance, float damageMultiplier) {
        return 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D;
            if (moving) {
                this.walkAnimationState.startIfStopped(this.tickCount);
            } else {
                this.walkAnimationState.stop();
                this.idleAnimationState.startIfStopped(this.tickCount);
            }
            return;
        }

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (this.stompCooldown > 0) {
            this.stompCooldown--;
        }
        if (this.stompActiveTicks > 0) {
            this.stompActiveTicks--;
            if (this.stompActiveTicks == STOMP_DURATION_TICKS - 14) {
                executeStompShockwave(serverLevel);
            }
        }
        if (this.corePulseCooldown > 0) {
            this.corePulseCooldown--;
        }

        // Orchard Turf Regeneration (2.0 HP/s on Sinew-Blade Turf, Moss, Grass, or Overgrown Stone)
        if (this.tickCount % 20 == 0 && this.isAlive()) {
            BlockState underfoot = serverLevel.getBlockState(this.getOnPos());
            if (isRegenerativeTurf(underfoot)) {
                if (this.getHealth() < this.getMaxHealth()) {
                    this.heal(2.0F);
                }
                if (this.corePulseCooldown <= 0 && (this.getHealth() < this.getMaxHealth() || this.random.nextInt(5) == 0)) {
                    this.corePulseCooldown = 120 + this.random.nextInt(80);
                    serverLevel.broadcastEntityEvent(this, EVENT_CORE_PULSE);
                    DustParticleOptions coreDust = getCoatVariant() == COAT_CRIMSON_SAP ? CRIMSON_CORE_DUST : EMERALD_CORE_DUST;
                    serverLevel.sendParticles(coreDust,
                            this.getX(), this.getY() + 1.05D, this.getZ(),
                            10, 0.38D, 0.28D, 0.38D, 0.02D);
                }
            }
        }

        // Trigger heavy AoE stomp_slam when engaging a nearby target
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.onGround()
                && this.stompCooldown <= 0 && this.stompActiveTicks <= 0
                && this.distanceToSqr(target) <= (STOMP_RADIUS * STOMP_RADIUS)) {
            this.stompCooldown = STOMP_COOLDOWN_TICKS;
            this.stompActiveTicks = STOMP_DURATION_TICKS;
            this.getNavigation().stop();
            serverLevel.broadcastEntityEvent(this, EVENT_STOMP_SLAM);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.NEUTRAL, 1.0F, 0.72F);
        }
    }

    private void executeStompShockwave(ServerLevel serverLevel) {
        double cx = this.getX();
        double cy = this.getY();
        double cz = this.getZ();
        double maxSq = STOMP_RADIUS * STOMP_RADIUS;
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(STOMP_RADIUS, 1.8D, STOMP_RADIUS),
                e -> e != this && e.isAlive() && !(e instanceof MossCoreIronrootGolemEntity)
                        && (e == this.getTarget() || e instanceof Monster)
                        && e.distanceToSqr(cx, cy, cz) <= maxSq
        );
        for (LivingEntity victim : victims) {
            victim.hurtServer(serverLevel, this.damageSources().mobAttack(this), 6.0F);
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1, false, true, true), this);
            double dx = victim.getX() - cx;
            double dz = victim.getZ() - cz;
            double len = Math.max(0.01D, Math.hypot(dx, dz));
            victim.push((dx / len) * 0.45D, 0.24D, (dz / len) * 0.45D);
        }
        DustParticleOptions coreDust = getCoatVariant() == COAT_CRIMSON_SAP ? CRIMSON_CORE_DUST : EMERALD_CORE_DUST;
        for (int i = 0; i < 20; i++) {
            double ang = (i / 20.0D) * (Math.PI * 2.0D);
            serverLevel.sendParticles(coreDust,
                    cx + Math.cos(ang) * 2.2D, cy + 0.15D, cz + Math.sin(ang) * 2.2D,
                    2, 0.14D, 0.08D, 0.14D, 0.01D);
        }
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.45F, 0.58F);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_ATTACK);
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.push(0.0D, 0.32D, 0.0D);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && !this.hasShedBark && this.isAlive() && source.getEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(ItemTags.AXES)) {
                this.hasShedBark = true;
                Item logItem = getCoatVariant() == COAT_CRIMSON_SAP
                        ? BuiltInRegistries.ITEM.getOptional(BLOOD_ROOT_IRON_OAK_LOG_ID).orElse(Items.DARK_OAK_LOG)
                        : Items.DARK_OAK_LOG;
                this.spawnAtLocation(level, new ItemStack(logItem, 1), 0.75F);
                level.playSound(null, this.blockPosition(), SoundEvents.AXE_STRIP, SoundSource.NEUTRAL, 1.0F, 0.85F);
            }
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_CORE_PULSE) {
            this.corePulseAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_STOMP_SLAM) {
            this.stompSlamAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("CoatVariant", getCoatVariant());
        output.putBoolean("HasShedBark", this.hasShedBark);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setCoatVariant(input.getIntOr("CoatVariant", COAT_CRIMSON_SAP));
        this.hasShedBark = input.getBooleanOr("HasShedBark", false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.IRON_GOLEM_STEP;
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
    public float getVoicePitch() {
        return 0.72F + (this.random.nextFloat() - 0.5F) * 0.12F;
    }
}
