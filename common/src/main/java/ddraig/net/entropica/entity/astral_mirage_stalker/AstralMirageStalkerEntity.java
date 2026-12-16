package ddraig.net.entropica.entity.astral_mirage_stalker;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * M1 — Astral Mirage Stalker ({@code entropica:astral_mirage_stalker}, Canonical 4.50 Fauna 6).
 * Sleek twin-tailed stardust panther apex predator of Biome #50 ({@code 4.50 Astral Grove}):
 * <ul>
 *   <li><b>Stats</b>: {@code 96.0} HP ({@code 48} hearts; {@code 115.0} HP &amp; {@code Light 8} on rare {@code Nova Gold}),
 *       {@code 0.35} Speed, {@code 9.5} Attack Damage, {@code 6.0} Armor, and {@code 10}-block fall cushioning.</li>
 *   <li><b>3 Coats</b>: {@code Midnight Indigo} ({@code 75%}), {@code Eclipse Black} ({@code 20%}), {@code Nova Gold} ({@code 5%}).</li>
 *   <li><b>80% Mist &amp; Low-Light Translucency</b>: Fades to {@code 0.20F} opacity ({@code 80%} translucent) in
 *       starlit forest shade, night mist, or rain unless outlined/revealed by {@code Glowing} (from
 *       {@code Liquid Starlight}, {@code Star-Moss Astrolabe Charm}, or Stardust weapons).</li>
 *   <li><b>Silent Star-Pounce &amp; Twin-Tail Spin</b>: Springs up to {@code 8} blocks onto prey and whips its
 *       twin star-lantern tails in a {@code 3.4}-block stagger arc when flanked.</li>
 *   <li><b>Drops</b>: {@code 1–2x Mirage Dust} ({@code +1–2} bonus on {@code Nova Gold}), {@code 8%} {@code Stardust Whiskers},
 *       and {@code Astral} / {@code Mirage} Materia Essences.</li>
 * </ul>
 */
public class AstralMirageStalkerEntity extends Monster {

    public static final int COAT_INDIGO = 0;
    public static final int COAT_ECLIPSE = 1;
    public static final int COAT_NOVA_GOLD = 2;

    public static final float MIST_CLOAK_ALPHA = 0.20F; // 80% translucent in twilight mist & grove shade!
    public static final int POUNCE_COOLDOWN_TICKS = 70;
    public static final int TAIL_SPIN_COOLDOWN_TICKS = 90;

    private static final byte EVENT_POUNCE = 4;
    private static final byte EVENT_TAIL_SPIN = 64;

    private static final EntityDataAccessor<Integer> COAT_VARIANT =
            SynchedEntityData.defineId(AstralMirageStalkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> MIST_CLOAKED =
            SynchedEntityData.defineId(AstralMirageStalkerEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation MIRAGE_DUST_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_dust");
    private static final ResourceLocation STARDUST_WHISKERS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stardust_whiskers");

    private static final DustParticleOptions STARLIGHT_CYAN_DUST = new DustParticleOptions(0x22D3EE, 0.68F);
    private static final DustParticleOptions ASTRAL_VIOLET_DUST = new DustParticleOptions(0xA855F7, 0.68F);
    private static final DustParticleOptions NOVA_GOLD_DUST = new DustParticleOptions(0xFBBF24, 0.72F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState pounceAnimationState = new AnimationState();
    public final AnimationState tailSpinAnimationState = new AnimationState();

    private int pounceCooldown = 0;
    private int tailSpinCooldown = 0;
    private float clientMirageAlpha = 1.0F;
    private float prevClientMirageAlpha = 1.0F;

    public AstralMirageStalkerEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 14;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 96.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 9.5D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.FOLLOW_RANGE, 30.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COAT_VARIANT, COAT_INDIGO);
        builder.define(MIST_CLOAKED, false);
    }

    public int getCoatVariant() {
        return Mth.clamp(this.entityData.get(COAT_VARIANT), COAT_INDIGO, COAT_NOVA_GOLD);
    }

    public void setCoatVariant(int variant) {
        int clamped = Mth.clamp(variant, COAT_INDIGO, COAT_NOVA_GOLD);
        this.entityData.set(COAT_VARIANT, clamped);
        AttributeInstance maxHp = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            double targetMax = (clamped == COAT_NOVA_GOLD) ? 115.0D : 96.0D;
            if (Math.abs(maxHp.getBaseValue() - targetMax) > 0.01D) {
                maxHp.setBaseValue(targetMax);
                if (this.getHealth() > targetMax || this.tickCount <= 1) {
                    this.setHealth((float) targetMax);
                }
            }
        }
    }

    public boolean isMistCloaked() {
        return this.entityData.get(MIST_CLOAKED);
    }

    public void setMistCloaked(boolean cloaked) {
        this.entityData.set(MIST_CLOAKED, cloaked);
    }

    public float getSmoothedMirageAlpha(float partialTick) {
        return Mth.lerp(partialTick, this.prevClientMirageAlpha, this.clientMirageAlpha);
    }

    public static int rollCoatVariant(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 5) {
            return COAT_NOVA_GOLD; // 5% Rare Nova Gold
        }
        if (roll < 25) {
            return COAT_ECLIPSE;   // 20% Uncommon Eclipse Black
        }
        return COAT_INDIGO;        // 75% Common Midnight Indigo
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                  EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        this.setCoatVariant(rollCoatVariant(level.getRandom()));
        this.setHealth(this.getMaxHealth());
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.48F));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.30D, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.92D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static boolean checkAstralMirageStalkerSpawnRules(
            EntityType<AstralMirageStalkerEntity> type,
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
        if (level.getBrightness(LightLayer.BLOCK, pos) > 6) {
            return false;
        }
        String belowPath = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        boolean groveSubstrate = "star_sparkle_grass_block".equals(belowPath)
                || "starlit_taiga_loam".equals(belowPath)
                || "auroral_feather_moss".equals(belowPath)
                || "vitae_moss".equals(belowPath)
                || "overgrown_stone".equals(belowPath)
                || "astral_marble".equals(belowPath);
        if (groveSubstrate && level.getBrightness(LightLayer.SKY, pos) <= 13) {
            return checkMobSpawnRules(type, level, spawnReason, pos, random);
        }
        return Monster.isDarkEnoughToSpawn(level, pos, random) && checkMobSpawnRules(type, level, spawnReason, pos, random);
    }

    @Override
    protected int calculateFallDamage(double fallDistance, float damageMultiplier) {
        return super.calculateFallDamage(Math.max(0.0D, fallDistance - 10.0D), damageMultiplier * 0.55F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.prevClientMirageAlpha = this.clientMirageAlpha;
            float targetAlpha = (this.isMistCloaked() && !this.isCurrentlyGlowing()) ? MIST_CLOAK_ALPHA : 1.0F;
            this.clientMirageAlpha = Mth.lerp(0.18F, this.clientMirageAlpha, targetAlpha);

            boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D;
            if (moving) {
                this.walkAnimationState.startIfStopped(this.tickCount);
            } else {
                this.walkAnimationState.stop();
                this.idleAnimationState.startIfStopped(this.tickCount);
            }

            if (this.random.nextInt(12) == 0) {
                DustParticleOptions dust = this.getCoatVariant() == COAT_NOVA_GOLD
                        ? NOVA_GOLD_DUST
                        : (this.random.nextBoolean() ? STARLIGHT_CYAN_DUST : ASTRAL_VIOLET_DUST);
                this.level().addParticle(
                        dust,
                        this.getRandomX(0.60D),
                        this.getY() + 0.30D + this.random.nextDouble() * 0.65D,
                        this.getRandomZ(0.60D),
                        0.0D, 0.012D, 0.0D
                );
            }
            return;
        }

        if (this.pounceCooldown > 0) {
            this.pounceCooldown--;
        }
        if (this.tailSpinCooldown > 0) {
            this.tailSpinCooldown--;
        }

        // Update 80% mist/low-light mirage cloak state every 10 ticks
        if (this.tickCount % 10 == 0 && this.level() instanceof ServerLevel serverLevel) {
            boolean revealed = this.hasEffect(MobEffects.GLOWING) || this.isOnFire();
            int localLight = serverLevel.getMaxLocalRawBrightness(this.blockPosition());
            boolean dimOrMisty = !serverLevel.isBrightOutside() || serverLevel.isRaining() || localLight <= 11;
            this.setMistCloaked(!revealed && dimOrMisty);
        }

        // Long-range silent 8-block star-pounce burst onto target!
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && this.onGround() && this.pounceCooldown <= 0
                && this.level() instanceof ServerLevel serverLevel) {
            double distSq = this.distanceToSqr(target);
            if (distSq >= 9.0D && distSq <= 64.0D && this.hasLineOfSight(target)) {
                performStarPounce(serverLevel, target);
            }
        }
    }

    public void performStarPounce(ServerLevel level, LivingEntity target) {
        Vec3 delta = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        double len = delta.horizontalDistance();
        if (len < 1.0E-3D) {
            return;
        }
        Vec3 dir = delta.scale(1.0D / len);
        double speed = Math.min(1.22D, 0.72D + len * 0.06D);
        this.setDeltaMovement(dir.x * speed, 0.44D, dir.z * speed);
        this.hasImpulse = true;
        this.pounceCooldown = POUNCE_COOLDOWN_TICKS;
        level.broadcastEntityEvent(this, EVENT_POUNCE);
        level.sendParticles(ParticleTypes.END_ROD,
                this.getX(), this.getY() + 0.55D, this.getZ(),
                10, 0.30D, 0.22D, 0.30D, 0.04D);
        level.playSound(null, this.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 0.65F, 1.45F);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_POUNCE);
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living && living.isAlive()) {
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, true, true), this);
            DustParticleOptions burst = this.getCoatVariant() == COAT_NOVA_GOLD ? NOVA_GOLD_DUST : STARLIGHT_CYAN_DUST;
            level.sendParticles(burst,
                    living.getX(), living.getY() + living.getBbHeight() * 0.65D, living.getZ(),
                    10, 0.26D, 0.22D, 0.26D, 0.03D);

            // Twin-Tail Spin cleave if multiple opponents crowd within 3.4 blocks
            if (this.tailSpinCooldown <= 0) {
                AABB spinBox = this.getBoundingBox().inflate(3.4D, 1.5D, 3.4D);
                List<Player> nearby = level.getEntitiesOfClass(Player.class, spinBox, p -> p.isAlive() && !p.isSpectator());
                if (nearby.size() >= 1 && this.random.nextInt(3) == 0) {
                    performTwinTailSpin(level);
                }
            }
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && this.tailSpinCooldown <= 0 && source.getEntity() instanceof LivingEntity attacker) {
            if (this.distanceToSqr(attacker) <= 11.5D) {
                performTwinTailSpin(level);
            }
        }
        return hurt;
    }

    public void performTwinTailSpin(ServerLevel level) {
        this.tailSpinCooldown = TAIL_SPIN_COOLDOWN_TICKS;
        level.broadcastEntityEvent(this, EVENT_TAIL_SPIN);
        level.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.HOSTILE, 0.9F, 1.22F);
        level.sendParticles(STARLIGHT_CYAN_DUST,
                this.getX(), this.getY() + 0.65D, this.getZ(),
                14, 1.2D, 0.25D, 1.2D, 0.04D);

        AABB spinBox = this.getBoundingBox().inflate(3.2D, 1.2D, 3.2D);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                spinBox,
                e -> e != this && e.isAlive() && !(e instanceof AstralMirageStalkerEntity) && e instanceof Player
        );
        for (LivingEntity victim : targets) {
            double dx = victim.getX() - this.getX();
            double dz = victim.getZ() - this.getZ();
            double len = Math.max(0.05D, Math.hypot(dx, dz));
            victim.knockback(0.65D, -dx / len, -dz / len);
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 0, false, true, true), this);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        // Rare Nova Gold coat yields a guaranteed 2x Mirage Dust bonus + higher Stardust Whiskers chance!
        if (this.getCoatVariant() == COAT_NOVA_GOLD) {
            Item mirageDust = BuiltInRegistries.ITEM.getOptional(MIRAGE_DUST_ID).orElse(Items.AIR);
            if (mirageDust != Items.AIR) {
                this.spawnAtLocation(level, new ItemStack(mirageDust, 2));
            }
            if (this.random.nextFloat() < 0.18F) {
                Item whiskers = BuiltInRegistries.ITEM.getOptional(STARDUST_WHISKERS_ID).orElse(Items.AIR);
                if (whiskers != Items.AIR) {
                    this.spawnAtLocation(level, new ItemStack(whiskers, 1));
                }
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_POUNCE) {
            this.pounceAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_TAIL_SPIN) {
            this.tailSpinAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("CoatVariant", Codec.INT, this.getCoatVariant());
        output.store("MistCloaked", Codec.BOOL, this.isMistCloaked());
        output.store("PounceCooldown", Codec.INT, this.pounceCooldown);
        output.store("TailSpinCooldown", Codec.INT, this.tailSpinCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setCoatVariant(input.read("CoatVariant", Codec.INT).orElse(COAT_INDIGO));
        this.setMistCloaked(input.read("MistCloaked", Codec.BOOL).orElse(false));
        this.pounceCooldown = Math.max(0, input.read("PounceCooldown", Codec.INT).orElse(0));
        this.tailSpinCooldown = Math.max(0, input.read("TailSpinCooldown", Codec.INT).orElse(0));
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
        return 0.56F + (this.random.nextFloat() - 0.5F) * 0.12F;
    }
}
