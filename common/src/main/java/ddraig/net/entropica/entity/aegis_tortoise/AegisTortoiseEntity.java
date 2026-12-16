package ddraig.net.entropica.entity.aegis_tortoise;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * Biome #20 (3.20 Cragged Scree) Fauna #3 — Aegis Tortoise (entropica:aegis_tortoise).
 * Ancient Citadel Bastion neutral mountain grazer attuned to Arid, Aegis, and Dust Materia currents:
 * - Scales steep 45-degree scree slopes without triggering Loose Scree Slab slides or taking Shielding Bramble damage.
 * - Retracts into an impenetrable +30-toughness stone bunker when struck, deflecting arrows and unleashing a Seismic Stomp shockwave.
 * - Peacefully yields 1-2x Runic Aegis Shell Shards (and grants Bastion Poise) when scraped with a Brush/Mattock/Pickaxe/Chisel or fed Quartz/Saxifrage.
 */
public class AegisTortoiseEntity extends Animal {

    public static final int SHELL_SHARD_COOLDOWN_TICKS = 1600; // 80s
    public static final int SHELL_RETRACT_DURATION_TICKS = 100; // 5.0s defensive bunker hold
    public static final int SHELL_SCRAPE_POSE_TICKS = 48; // 2.40s peaceful scrape pose
    public static final int SEISMIC_STOMP_DURATION_TICKS = 27; // 1.35s
    public static final int HURT_BRACE_DURATION_TICKS = 19; // 0.95s
    public static final int DEATH_ANIM_DURATION_TICKS = 24; // 1.20s

    // Safe custom entity event IDs (>= 71, never 61..68, distinct from Biome 19's 71..74)
    public static final byte EVENT_SHELL_RETRACT = 75;
    public static final byte EVENT_SEISMIC_STOMP = 76;
    public static final byte EVENT_HURT_BRACE = 77;
    public static final byte EVENT_DEATH_SETTLE = 78;

    private static final ResourceLocation SHELL_FORTRESS_TOUGHNESS_MOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_tortoise_fortress_toughness");
    private static final ResourceLocation SHELL_FORTRESS_KBR_MOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_tortoise_fortress_kbr");

    private static final AttributeModifier FORTRESS_TOUGHNESS_MODIFIER = new AttributeModifier(
            SHELL_FORTRESS_TOUGHNESS_MOD_ID, 24.0D, AttributeModifier.Operation.ADD_VALUE
    );
    private static final AttributeModifier FORTRESS_KBR_MODIFIER = new AttributeModifier(
            SHELL_FORTRESS_KBR_MOD_ID, 0.15D, AttributeModifier.Operation.ADD_VALUE
    );

    private static final ResourceLocation RUNIC_AEGIS_SHELL_SHARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "runic_aegis_shell_shard");
    private static final ResourceLocation RUNIC_SCREE_MATTOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "runic_scree_mattock");
    private static final ResourceLocation AEGIS_QUARTZ_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz");
    private static final ResourceLocation QUARTZ_SAXIFRAGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_saxifrage");
    private static final ResourceLocation AEGIS_SPIRE_PETAL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_spire_petal");
    private static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");
    private static final ResourceLocation LOOSE_SCREE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "loose_scree_slab");
    private static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_rubble");
    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    private static final ResourceLocation AEGIS_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_block");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation BASTION_POISE_EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise");

    private static final EntityDataAccessor<Boolean> DATA_CLIMBING_SCREE =
            SynchedEntityData.defineId(AegisTortoiseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SHELL_RETRACTED =
            SynchedEntityData.defineId(AegisTortoiseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SHELL_SHARD_COOLDOWN =
            SynchedEntityData.defineId(AegisTortoiseEntity.class, EntityDataSerializers.INT);

    // All 7 keyframed AnimationStates matching AegisTortoiseModel & AegisTortoiseAnimation
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState climbMarchAnimationState = new AnimationState();
    public final AnimationState shellRetractAnimationState = new AnimationState();
    public final AnimationState seismicStompAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private int shellRetractTicks = 0;
    private int seismicStompTicks = 0;
    private int stompImpactDelayTicks = -1;
    private int stompCooldown = 0;
    private int hurtBraceCooldown = 0;
    private int ambientWardCooldown = 220;

    public AegisTortoiseEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.MOVEMENT_SPEED, 0.19D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.STEP_HEIGHT, 1.10D)
                .add(Attributes.SAFE_FALL_DISTANCE, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 18.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLIMBING_SCREE, false);
        builder.define(DATA_SHELL_RETRACTED, false);
        builder.define(DATA_SHELL_SHARD_COOLDOWN, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TortoiseFortressDefenseGoal(this));
        this.goalSelector.addGoal(2, new TortoiseStompMeleeGoal(this, 1.15D, true));
        this.goalSelector.addGoal(3, new BreedGoal(this, 0.95D));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.05D, this::isTortoiseTemptItem, false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.05D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.00D, 0.002F));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public boolean isClimbingScree() {
        return this.entityData.get(DATA_CLIMBING_SCREE);
    }

    public void setClimbingScree(boolean climbing) {
        this.entityData.set(DATA_CLIMBING_SCREE, climbing);
    }

    public boolean isShellRetracted() {
        return this.entityData.get(DATA_SHELL_RETRACTED);
    }

    public void setShellRetracted(boolean retracted) {
        this.entityData.set(DATA_SHELL_RETRACTED, retracted);
        if (!this.level().isClientSide()) {
            AttributeInstance tough = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
            if (tough != null) {
                if (retracted && !tough.hasModifier(SHELL_FORTRESS_TOUGHNESS_MOD_ID)) {
                    tough.addTransientModifier(FORTRESS_TOUGHNESS_MODIFIER);
                } else if (!retracted && tough.hasModifier(SHELL_FORTRESS_TOUGHNESS_MOD_ID)) {
                    tough.removeModifier(SHELL_FORTRESS_TOUGHNESS_MOD_ID);
                }
            }
            AttributeInstance kbr = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kbr != null) {
                if (retracted && !kbr.hasModifier(SHELL_FORTRESS_KBR_MOD_ID)) {
                    kbr.addTransientModifier(FORTRESS_KBR_MODIFIER);
                } else if (!retracted && kbr.hasModifier(SHELL_FORTRESS_KBR_MOD_ID)) {
                    kbr.removeModifier(SHELL_FORTRESS_KBR_MOD_ID);
                }
            }
        }
    }

    public int getShellShardCooldown() {
        return this.entityData.get(DATA_SHELL_SHARD_COOLDOWN);
    }

    public void setShellShardCooldown(int ticks) {
        this.entityData.set(DATA_SHELL_SHARD_COOLDOWN, Math.max(0, ticks));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("ShellShardCooldown", Codec.INT, this.getShellShardCooldown());
        output.store("ShellRetractTicks", Codec.INT, this.shellRetractTicks);
        output.store("StompCooldown", Codec.INT, this.stompCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setShellShardCooldown(input.read("ShellShardCooldown", Codec.INT).orElse(0));
        this.shellRetractTicks = Math.max(0, input.read("ShellRetractTicks", Codec.INT).orElse(0));
        this.stompCooldown = Math.max(0, input.read("StompCooldown", Codec.INT).orElse(0));
        this.setShellRetracted(this.shellRetractTicks > 0);
    }

    // --- Tempting, Breeding & Peaceful Runic Aegis Shell Shard Scrape ---

    public static boolean matchesItem(ItemStack stack, ResourceLocation id) {
        if (stack.isEmpty()) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(id).map(stack::is).orElse(false);
    }

    public static boolean isScrapeTool(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.BRUSH) || stack.is(ItemTags.PICKAXES) || matchesItem(stack, RUNIC_SCREE_MATTOCK_ID)
                || ddraig.net.entropica.item.biome37.ScraperItem.isDedicatedScraper(stack)) {
            return true;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.contains("chisel") || path.contains("mattock");
    }

    public boolean isTortoiseTemptItem(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.QUARTZ)
                || matchesItem(stack, AEGIS_QUARTZ_ID)
                || matchesItem(stack, QUARTZ_SAXIFRAGE_ID)
                || matchesItem(stack, AEGIS_SPIRE_PETAL_ID)
                || matchesItem(stack, SHIELDING_BRAMBLE_ID));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && (matchesItem(stack, QUARTZ_SAXIFRAGE_ID)
                || matchesItem(stack, AEGIS_SPIRE_PETAL_ID));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean scrapeTool = isScrapeTool(stack);
        boolean mineralGift = this.isTortoiseTemptItem(stack);

        if (this.isAlive()
                && !this.isBaby()
                && (scrapeTool || mineralGift)
                && this.getShellShardCooldown() <= 0) {
            boolean willEnterLoveViaSuper = mineralGift && this.isFood(stack) && this.getAge() == 0 && this.canFallInLove();
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                boolean wasRetracted = this.isShellRetracted();
                boolean mattockBonus = matchesItem(stack, RUNIC_SCREE_MATTOCK_ID);
                int shardCount = (wasRetracted || mattockBonus) ? 2 : (1 + this.random.nextInt(2));

                this.setShellShardCooldown(SHELL_SHARD_COOLDOWN_TICKS);
                if (this.shellRetractTicks < SHELL_SCRAPE_POSE_TICKS) {
                    this.shellRetractTicks = SHELL_SCRAPE_POSE_TICKS;
                }
                this.setShellRetracted(true);
                this.getNavigation().stop();
                serverLevel.broadcastEntityEvent(this, EVENT_SHELL_RETRACT);
                this.heal(8.0F);

                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.65D,
                        this.getZ(),
                        scrapeTool ? SoundEvents.BRUSH_GENERIC : SoundEvents.AMETHYST_BLOCK_RESONATE,
                        SoundSource.NEUTRAL,
                        0.95F,
                        0.92F
                );
                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.65D,
                        this.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.NEUTRAL,
                        0.90F,
                        1.08F
                );

                serverLevel.sendParticles(
                        ParticleTypes.SCRAPE,
                        this.getX(),
                        this.getY() + 0.78D,
                        this.getZ(),
                        10,
                        0.48D,
                        0.28D,
                        0.48D,
                        0.03D
                );
                serverLevel.sendParticles(
                        ParticleTypes.END_ROD,
                        this.getX(),
                        this.getY() + 1.05D,
                        this.getZ(),
                        6,
                        0.35D,
                        0.25D,
                        0.35D,
                        0.02D
                );

                Optional<Item> shardOpt = BuiltInRegistries.ITEM.getOptional(RUNIC_AEGIS_SHELL_SHARD_ID);
                shardOpt.ifPresent(shard ->
                        this.spawnAtLocation(serverLevel, new ItemStack(shard, shardCount), 0.55F));

                grantNearbyBastionPoise(serverLevel, 600);

                if (scrapeTool) {
                    if (stack.isDamageableItem()) {
                        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                        stack.hurtAndBreak(1, player, slot);
                    }
                    return InteractionResult.SUCCESS_SERVER;
                }

                if (willEnterLoveViaSuper) {
                    return super.mobInteract(player, hand);
                }

                stack.consume(1, player);
                this.playEatingSound();
                return InteractionResult.SUCCESS_SERVER;
            }
            if (!scrapeTool && willEnterLoveViaSuper) {
                return super.mobInteract(player, hand);
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    private void grantNearbyBastionPoise(ServerLevel serverLevel, int durationTicks) {
        BuiltInRegistries.MOB_EFFECT.getOptional(BASTION_POISE_EFFECT_ID)
                .map(BuiltInRegistries.MOB_EFFECT::wrapAsHolder)
                .ifPresent((Holder<MobEffect> holder) -> {
                    for (Player nearby : serverLevel.getEntitiesOfClass(
                            Player.class,
                            this.getBoundingBox().inflate(8.0D),
                            Player::isAlive
                    )) {
                        nearby.addEffect(new MobEffectInstance(holder, durationTicks, 0), this);
                    }
                });
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return new AegisTortoiseEntity((EntityType<? extends Animal>) this.getType(), level);
    }

    // --- Defensive Shell Retraction, Arrow Deflection & Seismic Stomp ---

    public void enterFortressRetract(ServerLevel serverLevel, int durationTicks) {
        this.shellRetractTicks = Math.max(this.shellRetractTicks, durationTicks);
        this.setShellRetracted(true);
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_SHELL_RETRACT);
        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.55D,
                this.getZ(),
                SoundEvents.IRON_GOLEM_HURT,
                SoundSource.NEUTRAL,
                0.85F,
                0.65F
        );
    }

    public void triggerSeismicStomp(ServerLevel serverLevel) {
        this.shellRetractTicks = 0;
        this.setShellRetracted(false);
        this.seismicStompTicks = SEISMIC_STOMP_DURATION_TICKS;
        this.stompImpactDelayTicks = 15; // 0.74s impact frame matching AegisTortoiseAnimation.SEISMIC_STOMP!
        this.stompCooldown = 65;
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_SEISMIC_STOMP);
        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.65D,
                this.getZ(),
                SoundEvents.RAVAGER_ROAR,
                SoundSource.NEUTRAL,
                0.65F,
                0.68F
        );
    }

    private void detonateSeismicStompShockwave(ServerLevel serverLevel) {
        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.15D,
                this.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.NEUTRAL,
                0.55F,
                1.35F
        );
        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.25D,
                this.getZ(),
                SoundEvents.ANVIL_LAND,
                SoundSource.NEUTRAL,
                0.60F,
                0.62F
        );

        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2.0D * i) / 24.0D;
            double rx = this.getX() + Math.cos(angle) * 2.6D;
            double rz = this.getZ() + Math.sin(angle) * 2.6D;
            serverLevel.sendParticles(ParticleTypes.CLOUD, rx, this.getY() + 0.12D, rz, 1, 0.12D, 0.04D, 0.12D, 0.02D);
            if (i % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, rx, this.getY() + 0.18D, rz, 1, 0.08D, 0.05D, 0.08D, 0.01D);
            }
        }

        float stompDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        DamageSource stompSource = this.damageSources().mobAttack(this);
        List<LivingEntity> nearbyTargets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(4.0D, 1.5D, 4.0D),
                e -> e != this && e.isAlive() && !(e instanceof AegisTortoiseEntity)
                        && (e == this.getTarget() || e == this.getLastHurtByMob() || e instanceof net.minecraft.world.entity.monster.Enemy)
        );
        for (LivingEntity victim : nearbyTargets) {
            victim.hurtServer(serverLevel, stompSource, stompDamage);
            victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
            Vec3 push = new Vec3(victim.getX() - this.getX(), 0.0D, victim.getZ() - this.getZ());
            if (push.lengthSqr() > 1.0E-4D) {
                Vec3 dir = push.normalize();
                victim.push(dir.x * 0.72D, 0.32D, dir.z * 0.72D);
                victim.hurtMarked = true;
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (this.stompCooldown <= 0 && this.seismicStompTicks <= 0) {
            this.triggerSeismicStomp(level);
            return true;
        }
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 0), this);
        }
        return hit;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FREEZING)
                || source.is(DamageTypes.FREEZE)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.FALLING_BLOCK)) {
            return true;
        }
        if (this.isShellRetracted() && source.is(DamageTypeTags.IS_PROJECTILE)) {
            level.playSound(
                    null,
                    this.getX(),
                    this.getY() + 0.65D,
                    this.getZ(),
                    SoundEvents.ANVIL_PLACE,
                    SoundSource.NEUTRAL,
                    0.55F,
                    1.75F
            );
            level.sendParticles(
                    ParticleTypes.SCRAPE,
                    this.getX(),
                    this.getY() + 0.75D,
                    this.getZ(),
                    6,
                    0.45D,
                    0.25D,
                    0.45D,
                    0.02D
            );
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        float adjustedAmount = (this.isShellRetracted() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
                ? amount * 0.20F
                : amount;
        boolean damaged = super.hurtServer(level, source, adjustedAmount);
        if (damaged && this.isAlive()) {
            if (!this.isShellRetracted() && this.seismicStompTicks <= 0) {
                if (this.hurtBraceCooldown <= 0) {
                    this.hurtBraceCooldown = 30;
                    level.broadcastEntityEvent(this, EVENT_HURT_BRACE);
                }
                if (source.getEntity() instanceof LivingEntity) {
                    this.enterFortressRetract(level, SHELL_RETRACT_DURATION_TICKS);
                }
            }
            if (this.getHealth() <= 0.0F) {
                this.setShellRetracted(false);
                level.broadcastEntityEvent(this, EVENT_DEATH_SETTLE);
            }
        } else if (damaged && !this.isAlive()) {
            this.setShellRetracted(false);
            level.broadcastEntityEvent(this, EVENT_DEATH_SETTLE);
        }
        return damaged;
    }

    // --- Cragged Scree Sure-Footed & Shielding Bramble Adaptations ---

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isSteppingCarefully() {
        // Sure-footed stone bastion never triggers Loose Scree Slab gravel slides!
        return true;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (SHIELDING_BRAMBLE_ID.equals(key)
                || QUARTZ_SAXIFRAGE_ID.equals(key)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.POWDER_SNOW)) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    protected float getBlockSpeedFactor() {
        return Math.max(1.0F, super.getBlockSpeedFactor());
    }

    // --- Spawn Rules & Cragged Scree Talus Preferences ---

    private static boolean isThinScreeCover(BlockState state) {
        if (state.is(Blocks.SNOW) || state.is(Blocks.MOSS_CARPET)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return QUARTZ_SAXIFRAGE_ID.equals(key) || SHIELDING_BRAMBLE_ID.equals(key);
    }

    public static boolean isValidAegisTortoiseSpawnSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRAVEL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.POLISHED_ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.QUARTZ_BLOCK)
                || state.is(Blocks.SMOOTH_QUARTZ)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return COARSE_GRAVEL_ID.equals(key)
                || QUARTZ_RUBBLE_ID.equals(key)
                || LOOSE_SCREE_SLAB_ID.equals(key)
                || AEGIS_QUARTZ_BLOCK_ID.equals(key)
                || AEGIS_PLATED_STONE_ID.equals(key)
                || SHIELDING_BRAMBLE_ID.equals(key)
                || "void_stone".equals(key.getPath())
                || "fissured_void_rock".equals(key.getPath())
                || "aureate_calcite".equals(key.getPath())
                || "vitae_spring_stone".equals(key.getPath())
                || "gold_veined_aegis_crystal".equals(key.getPath())
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.OBSIDIAN);
    }

    public static boolean checkAegisTortoiseSpawnRules(
            EntityType<? extends AegisTortoiseEntity> type,
            ServerLevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random
    ) {
        if (EntitySpawnReason.isSpawner(spawnReason)
                || spawnReason == EntitySpawnReason.SPAWN_ITEM_USE
                || spawnReason == EntitySpawnReason.COMMAND) {
            return true;
        }
        if (level.getRawBrightness(pos, 0) < 7 && !level.canSeeSky(pos)) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (isValidAegisTortoiseSpawnSurface(below)) {
            return true;
        }
        if (isThinScreeCover(below)) {
            return isValidAegisTortoiseSpawnSurface(level.getBlockState(belowPos.below()));
        }
        return false;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos pos = this.blockPosition();
        if (level.getRawBrightness(pos, 0) < 7 && !level.canSeeSky(pos)) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (isValidAegisTortoiseSpawnSurface(below)
                || (isThinScreeCover(below) && isValidAegisTortoiseSpawnSurface(level.getBlockState(belowPos.below())))) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (QUARTZ_RUBBLE_ID.equals(key)
                || COARSE_GRAVEL_ID.equals(key)
                || LOOSE_SCREE_SLAB_ID.equals(key)
                || AEGIS_QUARTZ_BLOCK_ID.equals(key)
                || below.is(Blocks.QUARTZ_BLOCK)) {
            return 10.0F;
        }
        if (isValidAegisTortoiseSpawnSurface(below)) {
            return 6.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    // --- Safe Custom Entity Events & Tick Loop ---

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_SHELL_RETRACT) {
            this.hurtAnimationState.stop();
            this.seismicStompAnimationState.stop();
            this.shellRetractAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_SEISMIC_STOMP) {
            this.shellRetractAnimationState.stop();
            this.hurtAnimationState.stop();
            this.seismicStompAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_HURT_BRACE) {
            if (!this.shellRetractAnimationState.isStarted() && !this.seismicStompAnimationState.isStarted()) {
                this.hurtAnimationState.start(this.tickCount);
            }
            return;
        }
        if (id == EVENT_DEATH_SETTLE) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.climbMarchAnimationState.stop();
            this.shellRetractAnimationState.stop();
            this.seismicStompAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        if (this.getTicksFrozen() > 0) {
            this.setTicksFrozen(0);
        }

        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            int shardCd = this.getShellShardCooldown();
            if (shardCd > 0) {
                this.setShellShardCooldown(shardCd - 1);
            }
            if (this.stompCooldown > 0) {
                this.stompCooldown--;
            }
            if (this.hurtBraceCooldown > 0) {
                this.hurtBraceCooldown--;
            }
            if (this.seismicStompTicks > 0) {
                this.seismicStompTicks--;
            }
            if (this.stompImpactDelayTicks > 0) {
                this.stompImpactDelayTicks--;
                if (this.stompImpactDelayTicks == 0 && this.isAlive()) {
                    this.detonateSeismicStompShockwave(serverLevel);
                    this.stompImpactDelayTicks = -1;
                }
            }

            if (this.shellRetractTicks > 0) {
                this.shellRetractTicks--;
                this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
                if (this.shellRetractTicks == 0) {
                    this.setShellRetracted(false);
                    LivingEntity tgt = this.getTarget();
                    if (tgt != null && tgt.isAlive() && this.distanceToSqr(tgt) <= 18.0D && this.stompCooldown <= 0) {
                        this.triggerSeismicStomp(serverLevel);
                    }
                }
            }

            if (this.isAlive()) {
                double dyStep = this.getY() - this.yo;
                double horizSqr = this.getDeltaMovement().horizontalDistanceSqr();
                boolean climbing = !this.isShellRetracted()
                        && horizSqr > 1.0E-4D
                        && (dyStep > 0.025D || this.horizontalCollision);
                if (climbing != this.isClimbingScree()) {
                    this.setClimbingScree(climbing);
                }

                if (this.ambientWardCooldown > 0) {
                    this.ambientWardCooldown--;
                } else {
                    this.ambientWardCooldown = 200 + this.random.nextInt(160);
                    serverLevel.sendParticles(
                            ParticleTypes.END_ROD,
                            this.getX(),
                            this.getY() + 1.15D,
                            this.getZ(),
                            2,
                            0.18D,
                            0.12D,
                            0.18D,
                            0.006D
                    );
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientAnimationsAndParticles();
        }
    }

    private void updateClientAnimationsAndParticles() {
        if (this.isDeadOrDying()) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.climbMarchAnimationState.stop();
            this.shellRetractAnimationState.stop();
            this.seismicStompAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }

        if (this.seismicStompAnimationState.isStarted()
                && this.seismicStompAnimationState.getTimeInMillis(this.tickCount) >= SEISMIC_STOMP_DURATION_TICKS * 50L) {
            this.seismicStompAnimationState.stop();
        }
        if (this.hurtAnimationState.isStarted()
                && this.hurtAnimationState.getTimeInMillis(this.tickCount) >= HURT_BRACE_DURATION_TICKS * 50L) {
            this.hurtAnimationState.stop();
        }

        if (this.isShellRetracted()) {
            this.shellRetractAnimationState.startIfStopped(this.tickCount);
            if (this.tickCount % 8 == 0) {
                this.level().addParticle(
                        ParticleTypes.END_ROD,
                        this.getRandomX(0.45D),
                        this.getY() + 0.95D,
                        this.getRandomZ(0.45D),
                        0.0D,
                        0.015D,
                        0.0D
                );
            }
        } else if (this.shellRetractAnimationState.isStarted()
                && this.shellRetractAnimationState.getTimeInMillis(this.tickCount) >= SHELL_SCRAPE_POSE_TICKS * 50L) {
            this.shellRetractAnimationState.stop();
        }

        double horizSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        boolean moving = !this.isShellRetracted() && (horizSpeedSqr > 1.2E-4D || this.walkAnimation.speed() > 0.03F);

        if (moving) {
            this.idleAnimationState.stop();
            if (this.isClimbingScree()) {
                this.walkAnimationState.stop();
                this.climbMarchAnimationState.startIfStopped(this.tickCount);
            } else {
                this.climbMarchAnimationState.stop();
                this.walkAnimationState.startIfStopped(this.tickCount);
            }
        } else {
            this.walkAnimationState.stop();
            this.climbMarchAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }
    }

    // --- Sounds ---

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.TURTLE_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isShellRetracted() ? SoundEvents.ANVIL_PLACE : SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return this.isBaby() ? 1.15F : 0.62F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.35F, 0.72F);
    }

    // --- Custom Fortress Retraction & Seismic Stomp AI Goals ---

    static class TortoiseFortressDefenseGoal extends Goal {
        private final AegisTortoiseEntity tortoise;

        TortoiseFortressDefenseGoal(AegisTortoiseEntity tortoise) {
            this.tortoise = tortoise;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.tortoise.isShellRetracted() || this.tortoise.seismicStompTicks > 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            this.tortoise.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.tortoise.getNavigation().stop();
            LivingEntity target = this.tortoise.getTarget();
            if (target != null && target.isAlive()) {
                this.tortoise.getLookControl().setLookAt(target, 20.0F, 20.0F);
                if (this.tortoise.isShellRetracted()
                        && this.tortoise.shellRetractTicks <= 55
                        && this.tortoise.stompCooldown <= 0
                        && this.tortoise.distanceToSqr(target) <= 16.0D
                        && this.tortoise.level() instanceof ServerLevel serverLevel) {
                    this.tortoise.triggerSeismicStomp(serverLevel);
                }
            }
        }
    }

    static class TortoiseStompMeleeGoal extends MeleeAttackGoal {
        private final AegisTortoiseEntity tortoise;

        TortoiseStompMeleeGoal(AegisTortoiseEntity tortoise, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            super(tortoise, speedModifier, followingTargetEvenIfNotSeen);
            this.tortoise = tortoise;
        }

        @Override
        public boolean canUse() {
            return !this.tortoise.isShellRetracted() && this.tortoise.seismicStompTicks <= 0 && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.tortoise.isShellRetracted() && this.tortoise.seismicStompTicks <= 0 && super.canContinueToUse();
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.tortoise.getTarget();
            if (target != null
                    && target.isAlive()
                    && this.tortoise.onGround()
                    && this.tortoise.stompCooldown <= 0
                    && this.tortoise.distanceToSqr(target) <= 12.25D
                    && this.tortoise.level() instanceof ServerLevel serverLevel) {
                this.tortoise.triggerSeismicStomp(serverLevel);
            }
        }
    }
}
