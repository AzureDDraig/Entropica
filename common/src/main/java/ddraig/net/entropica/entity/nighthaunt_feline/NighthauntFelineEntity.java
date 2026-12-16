package ddraig.net.entropica.entity.nighthaunt_feline;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.item.biome49.SanguineHeartRootTalismanItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * M1 — Nighthaunt Feline ({@code entropica:nighthaunt_feline}, Canonical Fauna 35 for {@code 4.49 Crimson Orchard}).
 * Hostile shadow-indigo gorge panther dappled with bioluminescent neon-purple spots and magenta eyes:
 * <ul>
 *   <li><b>Stats</b>: {@code 48.0} Health ({@code 24} hearts), {@code 0.33} Speed, {@code 8.0} Attack Damage,
 *       {@code 4.0} Armor, and agile feline fall-damage resistance.</li>
 *   <li><b>Shadow-Pounce Blindness</b>: Melee pounce hits inflict {@code 2s} ({@code 40t}) {@link MobEffects#BLINDNESS}
 *       (countered by activating {@link SanguineHeartRootTalismanItem}'s Vitality Pulse).</li>
 *   <li><b>Shadow Blink-Behind Reflex</b>: When struck ({@code 70t} cooldown), vanishes in shadow smoke and
 *       neon-purple portal sparks to reappear behind or flanking its attacker.</li>
 *   <li><b>Drops</b>: {@code entropica:nighthaunt_fur} + Average {@code Blood} &amp; {@code Abyss} Materia Essences.</li>
 * </ul>
 */
public class NighthauntFelineEntity extends Monster {

    public static final int BLINK_COOLDOWN_TICKS = 70;
    public static final int POUNCE_BLINDNESS_TICKS = 40;

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_BLINK_IN = 63;

    private static final DustParticleOptions NEON_SPOT_DUST = new DustParticleOptions(0xC04AF8, 0.72F);
    private static final DustParticleOptions SHADOW_INDIGO_DUST = new DustParticleOptions(0x261A44, 0.85F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState blinkInAnimationState = new AnimationState();

    private int blinkCooldown = 0;

    public NighthauntFelineEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.2D)
                .add(Attributes.FOLLOW_RANGE, 26.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.42F));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.28D, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.90D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static boolean checkNighthauntFelineSpawnRules(
            EntityType<NighthauntFelineEntity> type,
            ServerLevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random
    ) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (EntitySpawnReason.ignoresLightRequirements(spawnReason)) {
            return checkMobSpawnRules(type, level, spawnReason, pos, random);
        }
        BlockState below = level.getBlockState(pos.below());
        if (below.isAir() || !below.getFluidState().isEmpty()) {
            return false;
        }
        int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
        if (blockLight > 0) {
            return false;
        }
        // Spawns at night OR beneath dense dark-red Blood-Root Iron-Oak gorge shade (sky light <= 11 on crimson ground)
        String belowPath = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        boolean crimsonSubstrate = "sinew_blade_turf".equals(belowPath)
                || "sanguine_stone".equals(belowPath)
                || "crimson_ridge_moss".equals(belowPath)
                || "red_clay_sand".equals(belowPath);
        if (crimsonSubstrate && level.getBrightness(LightLayer.SKY, pos) <= 11) {
            return checkMobSpawnRules(type, level, spawnReason, pos, random);
        }
        return Monster.isDarkEnoughToSpawn(level, pos, random) && checkMobSpawnRules(type, level, spawnReason, pos, random);
    }

    @Override
    protected int calculateFallDamage(double fallDistance, float damageMultiplier) {
        return super.calculateFallDamage(Math.max(0.0D, fallDistance - 8.0D), damageMultiplier * 0.65F);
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
            if (this.random.nextInt(14) == 0) {
                this.level().addParticle(
                        NEON_SPOT_DUST,
                        this.getRandomX(0.55D),
                        this.getY() + 0.25D + this.random.nextDouble() * 0.65D,
                        this.getRandomZ(0.55D),
                        0.0D, 0.01D, 0.0D
                );
            }
        } else if (this.blinkCooldown > 0) {
            this.blinkCooldown--;
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_ATTACK);
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living && living.isAlive()) {
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, POUNCE_BLINDNESS_TICKS, 0, false, true, true), this);
            level.sendParticles(NEON_SPOT_DUST,
                    living.getX(), living.getY() + living.getBbHeight() * 0.65D, living.getZ(),
                    8, 0.24D, 0.20D, 0.24D, 0.02D);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && this.blinkCooldown <= 0 && source.getEntity() instanceof LivingEntity attacker) {
            if (this.distanceToSqr(attacker) <= 144.0D) {
                tryShadowBlinkBehind(level, attacker);
            }
        }
        return hurt;
    }

    public boolean tryShadowBlinkBehind(ServerLevel level, LivingEntity attacker) {
        Vec3 look = attacker.getLookAngle();
        double backX = -look.x;
        double backZ = -look.z;
        double len = Math.hypot(backX, backZ);
        if (len < 1.0E-3D) {
            float yawRad = attacker.getYRot() * Mth.DEG_TO_RAD;
            backX = Math.sin(yawRad);
            backZ = -Math.cos(yawRad);
        } else {
            backX /= len;
            backZ /= len;
        }
        double baseAng = Math.atan2(backZ, backX);
        double[] angleOffsets = {0.0D, 0.55D, -0.55D, 1.15D, -1.15D, Math.PI};

        double oldX = this.getX();
        double oldY = this.getY();
        double oldZ = this.getZ();

        for (double off : angleOffsets) {
            double dist = 2.4D + this.random.nextDouble() * 1.1D;
            double tx = attacker.getX() + Math.cos(baseAng + off) * dist;
            double tz = attacker.getZ() + Math.sin(baseAng + off) * dist;
            int baseBy = Mth.floor(attacker.getY());

            for (int dy = 1; dy >= -2; dy--) {
                BlockPos feetPos = BlockPos.containing(tx, baseBy + dy, tz);
                BlockState below = level.getBlockState(feetPos.below());
                if (!below.blocksMotion() || !level.getFluidState(feetPos).isEmpty()) {
                    continue;
                }
                double ty = feetPos.getY();
                AABB targetBox = this.getDimensions(this.getPose()).makeBoundingBox(tx, ty, tz);
                if (level.noCollision(this, targetBox)) {
                    emitShadowBlinkBurst(level, oldX, oldY, oldZ);
                    this.teleportTo(tx, ty, tz);
                    this.getNavigation().stop();
                    this.getLookControl().setLookAt(attacker, 90.0F, 45.0F);
                    this.blinkCooldown = BLINK_COOLDOWN_TICKS;
                    emitShadowBlinkBurst(level, tx, ty, tz);
                    level.broadcastEntityEvent(this, EVENT_BLINK_IN);
                    level.playSound(null, tx, ty, tz, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.85F, 1.28F);
                    level.playSound(null, tx, ty, tz, SoundEvents.CAT_HISS, SoundSource.HOSTILE, 0.75F, 0.72F);
                    return true;
                }
            }
        }
        return false;
    }

    private static void emitShadowBlinkBurst(ServerLevel level, double x, double y, double z) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.55D, z, 10, 0.32D, 0.30D, 0.32D, 0.02D);
        level.sendParticles(ParticleTypes.PORTAL, x, y + 0.60D, z, 14, 0.35D, 0.35D, 0.35D, 0.12D);
        level.sendParticles(SHADOW_INDIGO_DUST, x, y + 0.50D, z, 10, 0.30D, 0.25D, 0.30D, 0.02D);
        level.sendParticles(NEON_SPOT_DUST, x, y + 0.65D, z, 8, 0.28D, 0.25D, 0.28D, 0.02D);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_BLINK_IN) {
            this.blinkInAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CAT_PURREOW;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.CAT_HISS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.62F + (this.random.nextFloat() - 0.5F) * 0.14F;
    }
}
