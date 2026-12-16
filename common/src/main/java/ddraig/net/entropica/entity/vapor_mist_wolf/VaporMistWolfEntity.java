package ddraig.net.entropica.entity.vapor_mist_wolf;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.biome22.GeyserSinterBlock;
import ddraig.net.entropica.block.biome22.GeyserSpoutBlock;
import ddraig.net.entropica.config.EntropicaConfig;
import ddraig.net.entropica.effect.VaporVeilMobEffect;
import ddraig.net.entropica.entity.ai.PackChorusMelodies;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModEntityTypes;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Biome #22 (3.22 Vaporous Alpine) Signature Fauna — Vapor-Mist Wolf (entropica:vapor_mist_wolf).
 * Lithe, tameable neutral pack courser attuned to Vapor & Aura Materia hot springs:
 * - 34 HP (17 Hearts), 4 Armor, 0.34 Speed, immune to hot floors, freezing, & fall damage.
 * - Tameable with Bones and Meats, with progressive crouch-trust, sit/follow commands, petting,
 *   item pouch carrying, fetch, gifts, thermal debuff cleansing, pack games, and harmonic mist howling.
 * - Basks beside Steam Vents & Geyser Spouts, bounds across hot pools, and fades to 0.22F
 *   ghostly Mist-Camouflage translucency in rain, water, geyser plumes, Volumetric Fog, or Hide-and-Seek while !isAngry().
 * - Peacefully sheds 1x Vapor-Mist Pelt (1200-tick / 60s cooldown) when brushed with a Brush or fed
 *   Alpine Mist-Bell / meats (Event 95), granting nearby players 10s of Vapor Veil.
 * - If provoked or defending its owner, unleashes a non-destructive Warm Geyser Vapor Puff
 *   (Event 94: 4.0 damage + knockback + Blindness).
 */
public class VaporMistWolfEntity extends TamableAnimal implements NeutralMob {

    public static final int PELT_SHED_COOLDOWN_TICKS = 1200; // 60s
    public static final float MIST_CAMO_ALPHA = 0.22F;

    // Upgraded full-body IK animation durations matching Live Blockbench & VaporMistWolfAnimations
    public static final int MIST_BOUND_DURATION_TICKS = 20;         // 1.00s
    public static final int VAPOR_PUFF_BARK_DURATION_TICKS = 21;    // 1.05s
    public static final int CHIMNEY_VENT_SHAKE_DURATION_TICKS = 25; // 1.25s
    public static final int HURT_ANIM_DURATION_TICKS = 11;          // 0.55s
    public static final int DEATH_ANIM_DURATION_TICKS = 27;         // 1.35s

    public static final int LEG_FL = 0;
    public static final int LEG_FR = 1;
    public static final int LEG_BL = 2;
    public static final int LEG_BR = 3;

    // Verified 100% unallocated Safe Entity Event IDs (94–97)
    public static final byte EVENT_VAPOR_PUFF_BARK = 94;
    public static final byte EVENT_CHIMNEY_VENT_SHAKE = 95;
    public static final byte EVENT_HURT = 96;
    public static final byte EVENT_DEATH = 97;

    // Synced Social Pose IDs for procedural play-bow, barrel rollover, and skyward howling
    public static final int POSE_NONE = 0;
    public static final int POSE_PLAY_BOW = 1;
    public static final int POSE_ROLLOVER = 2;
    public static final int POSE_HOWLING = 3;

    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(16, 30);

    private static final ResourceLocation ALPINE_MIST_BELL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "alpine_mist_bell");
    private static final ResourceLocation VAPOR_MIST_PELT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_mist_pelt");
    private static final ResourceKey<Biome> VAPOROUS_ALPINE_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vaporous_alpine"));
    private static final ResourceKey<Biome> STEAMING_SKERRIES_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steaming_skerries"));

    private static final EntityDataAccessor<Integer> DATA_PELT_SHED_COOLDOWN =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANGER_TIME =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_MIST_CAMOUFLAGED =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.BOOLEAN);

    // Social & Companion Synched Data (modeled after VeilFoxEntity)
    private static final EntityDataAccessor<Boolean> DATA_IS_SLEEPING =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_TAMING_PHASE =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_DETECTING_TARGET_ID =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FRIENDLINESS =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_WILD_FRIENDLINESS =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_INTELLIGENCE =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PLAYFULNESS =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HEARD_MUSIC =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SOCIAL_POSE =
            SynchedEntityData.defineId(VaporMistWolfEntity.class, EntityDataSerializers.INT);

    // All 7 keyframed AnimationStates matching VaporMistWolfModel & VaporMistWolfAnimations
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState mistBoundAnimationState = new AnimationState();
    public final AnimationState vaporPuffBarkAnimationState = new AnimationState();
    public final AnimationState chimneyVentShakeAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    @Nullable
    private UUID persistentAngerTarget;
    private int vaporPuffCooldown = 0;
    private int mistBoundCooldown = 40;
    private int ambientShakeHowlCooldown = 200;
    private int serverActionLockTicks = 0;
    private int petCooldown = 0;
    private int socialPoseTimer = 0;

    // Pack & Companion Social Game State
    public LivingEntity tagTarget = null;
    public int tagTimer = 0;
    public int tagCooldown = 0;
    public boolean isSeeker = false;
    public boolean isHider = false;
    public boolean isPlayStalking = false;
    public int hideSeekTimer = 0;
    @Nullable
    public VaporMistWolfEntity seekTarget = null;
    public boolean isPlayingTagWithOwner = false;
    public boolean isPlayingPackGame = false;
    public String forcedPackGame = "";
    public int forcedMelody = -1;

    public ItemStack mistPouch = ItemStack.EMPTY;
    public ItemStack fetchedItem = ItemStack.EMPTY;

    private float prevMistCamoAlpha = 1.0F;
    private float currentMistCamoAlpha = 1.0F;
    private boolean clientWasAirborne = false;
    private int prevClientPoseTicks = 0;
    private int clientPoseTicks = 0;
    private static final int ROLLOVER_DURATION_TICKS = 24;

    // Frame-rate-independent 20Hz smoothed world-terrain paw height deltas (in blocks relative to entity Y)
    private float prevClientIkBlend = 0.0F;
    private float currentClientIkBlend = 0.0F;
    private final float[] prevClientIkFootDeltas = new float[4];
    private final float[] currentClientIkFootDeltas = new float[4];

    public VaporMistWolfEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_OTHER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 34.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.20D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.SAFE_FALL_DISTANCE, 16.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PELT_SHED_COOLDOWN, 0);
        builder.define(DATA_ANGER_TIME, 0);
        builder.define(DATA_MIST_CAMOUFLAGED, false);
        builder.define(DATA_IS_SLEEPING, false);
        builder.define(DATA_TAMING_PHASE, 0);
        builder.define(DATA_DETECTING_TARGET_ID, -1);
        builder.define(DATA_FRIENDLINESS, 40);
        builder.define(DATA_WILD_FRIENDLINESS, 50);
        builder.define(DATA_INTELLIGENCE, 8);
        builder.define(DATA_PLAYFULNESS, 12);
        builder.define(DATA_HEARD_MUSIC, false);
        builder.define(DATA_SOCIAL_POSE, POSE_NONE);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        this.setFriendliness(35 + this.random.nextInt(26));
        this.setWildFriendliness(45 + this.random.nextInt(96));
        this.setIntelligence(6 + this.random.nextInt(10));
        this.setPlayfulness(6 + this.random.nextInt(22));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new WolfVaporPuffMeleeGoal(this, 1.32D, true));
        this.goalSelector.addGoal(3, new ThermalCleansingGoal());
        this.goalSelector.addGoal(4, new DefensiveDistractionGoal());
        this.goalSelector.addGoal(5, new MistFetchGoal());
        this.goalSelector.addGoal(6, new WolfSleepGoal());
        this.goalSelector.addGoal(7, new CombatFetchGoal());
        this.goalSelector.addGoal(8, new GuidingMistGoal());
        this.goalSelector.addGoal(9, new BringGiftGoal());
        this.goalSelector.addGoal(10, new EmpathicResonanceGoal());
        this.goalSelector.addGoal(11, new ProgressiveTameGoal());
        this.goalSelector.addGoal(12, new CuriousItemInspectorGoal());
        this.goalSelector.addGoal(13, new BreedGoal(this, 1.08D));
        this.goalSelector.addGoal(14, new TemptGoal(this, 1.18D, this::isWolfTreatOrFlora, false));
        this.goalSelector.addGoal(15, new FollowOwnerMistGoal(this, 1.22D, 6.0F, 2.2F));
        this.goalSelector.addGoal(16, new FollowParentGoal(this, 1.14D));

        // Fox-style Pack & Social Games adapted to Alpine Mist Wolves
        this.goalSelector.addGoal(17, new MirrorMatchGoal());
        this.goalSelector.addGoal(18, new BoneTossGameGoal());
        this.goalSelector.addGoal(19, new MistTagGoal());
        this.goalSelector.addGoal(20, new HideAndSeekGoal());
        this.goalSelector.addGoal(21, new HideAndSeekHiderGoal());
        this.goalSelector.addGoal(22, new CragKingOfTheHillGoal());
        this.goalSelector.addGoal(23, new MistLeapfrogGoal());
        this.goalSelector.addGoal(24, new AmbushPracticeGoal());
        this.goalSelector.addGoal(25, new MistHarmonicHowlingGoal());
        this.goalSelector.addGoal(26, new PackSharingGoal());
        this.goalSelector.addGoal(27, new NightGatheringGoal());
        this.goalSelector.addGoal(28, new DetectHiddenTargetGoal());

        this.goalSelector.addGoal(29, new WaterAvoidingRandomStrollGoal(this, 1.00D, 0.002F) {
            @Override
            public boolean canUse() {
                return !VaporMistWolfEntity.this.isInSittingPose()
                        && !VaporMistWolfEntity.this.isSleeping()
                        && !VaporMistWolfEntity.this.isPlayingPackGame
                        && super.canUse();
            }
        });
        this.goalSelector.addGoal(30, new LookAtPlayerGoal(this, Player.class, 9.0F));
        this.goalSelector.addGoal(31, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    // --- Social & Personality Accessors ---

    @Override
    public boolean isSleeping() {
        return this.entityData.get(DATA_IS_SLEEPING);
    }

    public void setSleeping(boolean sleeping) {
        this.entityData.set(DATA_IS_SLEEPING, sleeping);
    }

    public int getTamingPhase() {
        return this.entityData.get(DATA_TAMING_PHASE);
    }

    public void setTamingPhase(int phase) {
        this.entityData.set(DATA_TAMING_PHASE, Mth.clamp(phase, 0, 5));
    }

    public int getDetectingTargetId() {
        return this.entityData.get(DATA_DETECTING_TARGET_ID);
    }

    public void setDetectingTargetId(int id) {
        this.entityData.set(DATA_DETECTING_TARGET_ID, id);
    }

    public int getFriendliness() {
        return this.entityData.get(DATA_FRIENDLINESS);
    }

    public void setFriendliness(int value) {
        this.entityData.set(DATA_FRIENDLINESS, Mth.clamp(value, 0, 255));
    }

    public int getWildFriendliness() {
        return this.entityData.get(DATA_WILD_FRIENDLINESS);
    }

    public void setWildFriendliness(int value) {
        this.entityData.set(DATA_WILD_FRIENDLINESS, Mth.clamp(value, 0, 255));
    }

    public int getIntelligence() {
        return this.entityData.get(DATA_INTELLIGENCE);
    }

    public void setIntelligence(int value) {
        this.entityData.set(DATA_INTELLIGENCE, Mth.clamp(value, 1, 20));
    }

    public int getPlayfulness() {
        return this.entityData.get(DATA_PLAYFULNESS);
    }

    public void setPlayfulness(int value) {
        this.entityData.set(DATA_PLAYFULNESS, Mth.clamp(value, 0, 31));
    }

    public boolean hasHeardMusic() {
        return this.entityData.get(DATA_HEARD_MUSIC);
    }

    public void setHeardMusic(boolean heard) {
        this.entityData.set(DATA_HEARD_MUSIC, heard);
    }

    public int getSocialPose() {
        return this.entityData.get(DATA_SOCIAL_POSE);
    }

    public void startSocialPose(int pose, int durationTicks) {
        this.entityData.set(DATA_SOCIAL_POSE, pose);
        this.socialPoseTimer = Math.max(0, durationTicks);
    }

    public void clearSocialPose() {
        this.entityData.set(DATA_SOCIAL_POSE, POSE_NONE);
        this.socialPoseTimer = 0;
    }

    public float getSocialPoseProgress(float partialTick) {
        if (this.getSocialPose() != POSE_ROLLOVER) {
            return 0.0F;
        }
        float interp = Mth.lerp(partialTick, (float) this.prevClientPoseTicks, (float) this.clientPoseTicks);
        return Mth.clamp(interp / (float) ROLLOVER_DURATION_TICKS, 0.0F, 1.0F);
    }

    // --- NeutralMob Implementation ---

    @Override
    public int getRemainingPersistentAngerTime() {
        return this.entityData.get(DATA_ANGER_TIME);
    }

    @Override
    public void setRemainingPersistentAngerTime(int time) {
        this.entityData.set(DATA_ANGER_TIME, Math.max(0, time));
    }

    @Override
    public @Nullable UUID getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable UUID target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Override
    public boolean isAngry() {
        return this.getRemainingPersistentAngerTime() > 0;
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof Creeper || target instanceof Ghast) {
            return false;
        }
        if (target instanceof VaporMistWolfEntity wolf) {
            return !wolf.isTame() || wolf.getOwner() != owner;
        }
        if (target instanceof Player targetPlayer && owner instanceof Player ownerPlayer
                && !ownerPlayer.canHarmPlayer(targetPlayer)) {
            return false;
        }
        if (target instanceof AbstractHorse horse && horse.isTamed()) {
            return false;
        }
        return !(target instanceof TamableAnimal tamable) || !tamable.isTame();
    }

    public int getPeltShedCooldown() {
        return this.entityData.get(DATA_PELT_SHED_COOLDOWN);
    }

    public void setPeltShedCooldown(int ticks) {
        this.entityData.set(DATA_PELT_SHED_COOLDOWN, Math.max(0, ticks));
    }

    public boolean isMistCamouflaged() {
        if (this.isAngry() || !this.isAlive()) {
            return false;
        }
        if (this.level().isClientSide()) {
            return this.entityData.get(DATA_MIST_CAMOUFLAGED) || evaluateMistCamouflageEnvironment();
        }
        return this.entityData.get(DATA_MIST_CAMOUFLAGED);
    }

    public float getMistCamoAlpha(float partialTick) {
        if (this.isAngry()) {
            return 1.0F;
        }
        return Mth.clamp(Mth.lerp(partialTick, this.prevMistCamoAlpha, this.currentMistCamoAlpha), MIST_CAMO_ALPHA, 1.0F);
    }

    public boolean evaluateMistCamouflageEnvironment() {
        if (this.isAngry() || !this.isAlive() || this.level() == null) {
            return false;
        }
        if (this.isHider || this.isPlayStalking) {
            return true;
        }
        if (this.isInWaterOrRain()) {
            return true;
        }
        BlockPos origin = this.blockPosition();
        for (BlockPos check : BlockPos.betweenClosed(origin.offset(-3, -2, -3), origin.offset(3, 2, 3))) {
            BlockState st = this.level().getBlockState(check);
            if ((ModBlocks.STEAM_VENT.isBound() && st.is(ModBlocks.STEAM_VENT.get()))
                    || (ModBlocks.GEYSER_SPOUT.isBound() && st.is(ModBlocks.GEYSER_SPOUT.get()))
                    || st.getBlock() instanceof GeyserSpoutBlock
                    || GeyserSinterBlock.isSinterBlock(st)
                    || (ModBlocks.STEAMING_SPRING_STONE.isBound() && st.is(ModBlocks.STEAMING_SPRING_STONE.get()))) {
                return true;
            }
        }
        // Volumetric Fog banks in Vaporous Alpine or Steaming Skerries
        Holder<Biome> biome = this.level().getBiome(origin);
        if ((biome.is(VAPOROUS_ALPINE_KEY) || biome.is(STEAMING_SKERRIES_KEY))
                && EntropicaConfig.getEnableBiomeEnvironmentalEffects()) {
            return true;
        }
        return false;
    }

    public boolean isJukeboxPlayingNearby() {
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        for (int x = -10; x <= 10; x++) {
            for (int y = -5; y <= 5; y++) {
                for (int z = -10; z <= 10; z++) {
                    mPos.set(this.getBlockX() + x, this.getBlockY() + y, this.getBlockZ() + z);
                    BlockState st = this.level().getBlockState(mPos);
                    if (st.is(Blocks.JUKEBOX) && st.getValue(JukeboxBlock.HAS_RECORD)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // --- Persistence ---

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("PeltShedCooldown", Codec.INT, this.getPeltShedCooldown());
        output.store("VaporPuffCooldown", Codec.INT, this.vaporPuffCooldown);
        output.store("IsSleeping", Codec.BOOL, this.isSleeping());
        output.store("TamingPhase", Codec.INT, this.getTamingPhase());
        output.store("Friendliness", Codec.INT, this.getFriendliness());
        output.store("WildFriendliness", Codec.INT, this.getWildFriendliness());
        output.store("Intelligence", Codec.INT, this.getIntelligence());
        output.store("Playfulness", Codec.INT, this.getPlayfulness());
        output.store("HeardMusic", Codec.BOOL, this.hasHeardMusic());
        if (!this.mistPouch.isEmpty()) {
            output.store("MistPouch", ItemStack.OPTIONAL_CODEC, this.mistPouch);
        }
        this.addPersistentAngerSaveData(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setPeltShedCooldown(input.read("PeltShedCooldown", Codec.INT).orElse(0));
        this.vaporPuffCooldown = Math.max(0, input.read("VaporPuffCooldown", Codec.INT).orElse(0));
        this.setSleeping(input.read("IsSleeping", Codec.BOOL).orElse(false));
        this.setTamingPhase(input.read("TamingPhase", Codec.INT).orElse(0));
        this.setFriendliness(input.read("Friendliness", Codec.INT).orElse(40));
        this.setWildFriendliness(input.read("WildFriendliness", Codec.INT).orElse(50));
        this.setIntelligence(input.read("Intelligence", Codec.INT).orElse(8));
        this.setPlayfulness(input.read("Playfulness", Codec.INT).orElse(12));
        this.setHeardMusic(input.read("HeardMusic", Codec.BOOL).orElse(false));
        this.mistPouch = input.read("MistPouch", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        this.readPersistentAngerSaveData(this.level(), input);
    }

    // --- Meat & Bone Taming, Brushing, Petting & Breeding ---

    public static boolean matchesItem(ItemStack stack, ResourceLocation id) {
        if (stack.isEmpty()) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(id).map(stack::is).orElse(false);
    }

    public boolean isBoneItem(ItemStack stack) {
        return !stack.isEmpty() && stack.is(Items.BONE);
    }

    public boolean isMeatGift(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.BEEF)
                || stack.is(Items.COOKED_BEEF)
                || stack.is(Items.PORKCHOP)
                || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.MUTTON)
                || stack.is(Items.COOKED_MUTTON)
                || stack.is(Items.CHICKEN)
                || stack.is(Items.COOKED_CHICKEN)
                || stack.is(Items.RABBIT)
                || stack.is(Items.COOKED_RABBIT)
                || stack.is(Items.COD)
                || stack.is(Items.COOKED_COD)
                || stack.is(Items.SALMON)
                || stack.is(Items.COOKED_SALMON)
                || stack.is(Items.ROTTEN_FLESH)
                || stack.is(ItemTags.MEAT)
                || stack.is(ItemTags.WOLF_FOOD)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (key != null && Entropica.MODID.equals(key.getNamespace())) {
            String path = key.getPath().toLowerCase(Locale.ROOT);
            return path.contains("meat") || path.contains("venison") || path.contains("mutton")
                    || path.contains("fillet") || path.contains("drumstick") || path.contains("haunch");
        }
        return false;
    }

    public boolean isCookedMeat(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.COOKED_BEEF)
                || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.COOKED_MUTTON)
                || stack.is(Items.COOKED_CHICKEN)
                || stack.is(Items.COOKED_RABBIT)
                || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key != null && (key.getPath().startsWith("cooked_") || key.getPath().startsWith("roasted_"));
    }

    public boolean isWolfTreatOrFlora(ItemStack stack) {
        return !stack.isEmpty() && (matchesItem(stack, ALPINE_MIST_BELL_ID) || isMeatGift(stack) || isBoneItem(stack));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return matchesItem(stack, ALPINE_MIST_BELL_ID) || isMeatGift(stack);
    }

    private void tryShedVaporMistPelt(ServerLevel serverLevel) {
        if (!this.isBaby() && this.getPeltShedCooldown() <= 0) {
            this.setPeltShedCooldown(PELT_SHED_COOLDOWN_TICKS);
            Item peltItem = ModItems.VAPOR_MIST_PELT.isBound()
                    ? ModItems.VAPOR_MIST_PELT.get()
                    : BuiltInRegistries.ITEM.getOptional(VAPOR_MIST_PELT_ID).orElse(null);
            if (peltItem != null) {
                this.spawnAtLocation(serverLevel, new ItemStack(peltItem, 1), 0.70F);
            }
        }
    }

    private void triggerHappyMistShake(ServerLevel serverLevel, boolean brushSound) {
        this.stopBeingAngry();
        this.setSleeping(false);
        this.serverActionLockTicks = CHIMNEY_VENT_SHAKE_DURATION_TICKS;
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_CHIMNEY_VENT_SHAKE);

        serverLevel.playSound(null, this.getX(), this.getY() + 0.7D, this.getZ(),
                brushSound ? SoundEvents.BRUSH_GENERIC : SoundEvents.WOLF_SHAKE,
                SoundSource.NEUTRAL, 0.90F, 1.08F);
        serverLevel.playSound(null, this.getX(), this.getY() + 0.75D, this.getZ(),
                SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.45F, 1.45F);

        serverLevel.sendParticles(ParticleTypes.CLOUD,
                this.getX(), this.getY() + 1.05D, this.getZ(),
                14, 0.35D, 0.25D, 0.35D, 0.05D);
        serverLevel.sendParticles(ParticleTypes.HEART,
                this.getX(), this.getY() + 1.05D, this.getZ(),
                3, 0.28D, 0.20D, 0.28D, 0.02D);

        grantNearbyVaporVeil(serverLevel, 200);
    }

    private void completeMistWolfTaming(ServerLevel serverLevel, Player player, int minFriendliness) {
        this.tame(player);
        this.setFriendliness(Math.max(minFriendliness, this.getFriendliness() + 60));
        this.setWildFriendliness(this.getWildFriendliness() + 25);
        this.setHealth(this.getMaxHealth());
        this.stopBeingAngry();
        this.setTarget(null);
        this.setSleeping(false);
        this.isPlayingPackGame = false;
        this.isPlayingTagWithOwner = false;
        this.setOrderedToSit(true);
        this.navigation.stop();
        serverLevel.broadcastEntityEvent(this, (byte) 7);
        serverLevel.sendParticles(ParticleTypes.CLOUD,
                this.getX(), this.getY() + 1.1D, this.getZ(),
                18, 0.40D, 0.30D, 0.40D, 0.06D);
        grantNearbyVaporVeil(serverLevel, 240);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isAlive()) {
            return super.mobInteract(player, hand);
        }

        boolean isBrush = stack.is(Items.BRUSH);
        boolean isBone = this.isBoneItem(stack);
        boolean isMeat = this.isMeatGift(stack);
        boolean isMistBell = matchesItem(stack, ALPINE_MIST_BELL_ID);

        if (this.level().isClientSide()) {
            if (!this.isAngry() && (isBrush || isBone || isMeat || isMistBell || (this.isTame() && this.isOwnedBy(player)))) {
                if (isBrush && (this.isBaby() || this.getPeltShedCooldown() > 0)) {
                    return InteractionResult.PASS;
                }
                return InteractionResult.CONSUME;
            }
            return super.mobInteract(player, hand);
        }

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return super.mobInteract(player, hand);
        }

        // --- Tamed Vapor-Mist Wolf Care, Treats & Companion Commands ---
        if (this.isTame()) {
            if (!this.isAngry()) {
                if (isBrush) {
                    if (this.isBaby() || this.getPeltShedCooldown() > 0) {
                        return InteractionResult.PASS;
                    }
                    this.heal(4.0F);
                    this.setFriendliness(this.getFriendliness() + 15);
                    triggerHappyMistShake(serverLevel, true);
                    tryShedVaporMistPelt(serverLevel);
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                    return InteractionResult.SUCCESS_SERVER;
                }

                if (isBone) {
                    stack.consume(1, player);
                    this.heal(3.0F);
                    this.setFriendliness(this.getFriendliness() + 12);
                    if (this.random.nextFloat() < 0.25F) {
                        this.setIntelligence(this.getIntelligence() + 1);
                    }
                    this.setSleeping(false);
                    this.startSocialPose(POSE_ROLLOVER, ROLLOVER_DURATION_TICKS);
                    serverLevel.playSound(null, this.getX(), this.getY() + 0.7D, this.getZ(),
                            getWolfSoundVariant().pantSound().value(), SoundSource.NEUTRAL, 0.85F, 1.15F);
                    serverLevel.sendParticles(ParticleTypes.HEART,
                            this.getX(), this.getY() + 1.0D, this.getZ(),
                            4, 0.25D, 0.20D, 0.25D, 0.02D);
                    grantNearbyVaporVeil(serverLevel, 200);
                    return InteractionResult.SUCCESS_SERVER;
                }

                if (isMeat || isMistBell) {
                    float healAmt = isCookedMeat(stack) ? 8.0F : 5.0F;
                    this.setFriendliness(this.getFriendliness() + 12);
                    tryShedVaporMistPelt(serverLevel);
                    grantNearbyVaporVeil(serverLevel, 200);

                    if (this.getHealth() < this.getMaxHealth()) {
                        stack.consume(1, player);
                        this.heal(healAmt);
                        triggerHappyMistShake(serverLevel, false);
                        return InteractionResult.SUCCESS_SERVER;
                    }

                    if (!this.isBaby() && this.getAge() == 0 && this.canFallInLove()) {
                        triggerHappyMistShake(serverLevel, false);
                        return super.mobInteract(player, hand);
                    }

                    stack.consume(1, player);
                    if (this.isBaby()) {
                        this.ageUp(getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                    } else {
                        this.startSocialPose(POSE_PLAY_BOW, 28);
                    }
                    triggerHappyMistShake(serverLevel, false);
                    return InteractionResult.SUCCESS_SERVER;
                }
            }

            if (this.isOwnedBy(player) && hand == InteractionHand.MAIN_HAND) {
                if (player.isCrouching()) {
                    if (stack.isEmpty() && !this.mistPouch.isEmpty()) {
                        this.spawnAtLocation(serverLevel, this.mistPouch.copy(), 0.55F);
                        this.mistPouch = ItemStack.EMPTY;
                        serverLevel.playSound(null, this.getX(), this.getY() + 0.7D, this.getZ(),
                                SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.NEUTRAL, 0.9F, 1.15F);
                        return InteractionResult.SUCCESS_SERVER;
                    }
                    if (!stack.isEmpty() && this.mistPouch.isEmpty() && this.getFriendliness() >= 180) {
                        this.mistPouch = stack.copy();
                        stack.shrink(stack.getCount());
                        serverLevel.playSound(null, this.getX(), this.getY() + 0.7D, this.getZ(),
                                SoundEvents.BUNDLE_INSERT, SoundSource.NEUTRAL, 0.9F, 1.15F);
                        return InteractionResult.SUCCESS_SERVER;
                    }
                    // Affectionate crouch-petting
                    this.setSleeping(false);
                    this.startSocialPose(POSE_PLAY_BOW, 32);
                    if (this.petCooldown <= 0) {
                        this.petCooldown = 80;
                        this.setFriendliness(this.getFriendliness() + 6);
                        grantNearbyVaporVeil(serverLevel, 200);
                    }
                    serverLevel.playSound(null, this.getX(), this.getY() + 0.75D, this.getZ(),
                            getWolfSoundVariant().whineSound().value(), SoundSource.NEUTRAL, 0.75F, 1.25F);
                    serverLevel.sendParticles(ParticleTypes.HEART,
                            this.getX(), this.getY() + 1.05D, this.getZ(),
                            3, 0.25D, 0.20D, 0.25D, 0.02D);
                    serverLevel.sendParticles(ParticleTypes.CLOUD,
                            this.getX(), this.getY() + 1.0D, this.getZ(),
                            6, 0.25D, 0.18D, 0.25D, 0.03D);
                    return InteractionResult.SUCCESS_SERVER;
                }

                this.setSleeping(false);
                this.isPlayingPackGame = false;
                this.isPlayingTagWithOwner = false;
                this.clearSocialPose();
                this.setOrderedToSit(!this.isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                this.setTarget(null);
                return InteractionResult.SUCCESS_SERVER;
            }

            return super.mobInteract(player, hand);
        }

        // --- Wild Vapor-Mist Wolf Brushing, Bone & Meat Taming, and Alpine Mist-Bell Care ---
        if (!this.isAngry()) {
            if (isBrush) {
                if (this.isBaby() || this.getPeltShedCooldown() > 0) {
                    return InteractionResult.PASS;
                }
                this.heal(4.0F);
                this.setWildFriendliness(this.getWildFriendliness() + 12);
                this.setFriendliness(this.getFriendliness() + 8);
                triggerHappyMistShake(serverLevel, true);
                tryShedVaporMistPelt(serverLevel);
                EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                stack.hurtAndBreak(1, player, slot);
                return InteractionResult.SUCCESS_SERVER;
            }

            if (isBone) {
                stack.consume(1, player);
                this.heal(3.0F);
                this.setFriendliness(this.getFriendliness() + 20);
                this.setWildFriendliness(this.getWildFriendliness() + 12);
                triggerHappyMistShake(serverLevel, false);

                float tameChance = 0.35F
                        + (this.getFriendliness() / 360.0F)
                        + (this.getTamingPhase() * 0.14F);
                if (this.getTamingPhase() >= 4 || this.getFriendliness() >= 120 || this.random.nextFloat() < tameChance) {
                    completeMistWolfTaming(serverLevel, player, 150);
                } else {
                    serverLevel.broadcastEntityEvent(this, (byte) 6);
                }
                return InteractionResult.SUCCESS_SERVER;
            }

            if (isMeat) {
                boolean cooked = isCookedMeat(stack);
                stack.consume(1, player);
                this.heal(cooked ? 6.0F : 4.0F);
                this.setFriendliness(this.getFriendliness() + (cooked ? 28 : 22));
                this.setWildFriendliness(this.getWildFriendliness() + 15);
                triggerHappyMistShake(serverLevel, false);
                tryShedVaporMistPelt(serverLevel);
                if (this.isBaby()) {
                    this.ageUp(getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                }

                float tameChance = (cooked ? 0.50F : 0.40F)
                        + (this.getFriendliness() / 340.0F)
                        + (this.getTamingPhase() * 0.14F);
                if (this.getTamingPhase() >= 4 || this.getFriendliness() >= 115 || this.random.nextFloat() < tameChance) {
                    completeMistWolfTaming(serverLevel, player, 165);
                } else {
                    serverLevel.broadcastEntityEvent(this, (byte) 6);
                }
                return InteractionResult.SUCCESS_SERVER;
            }

            if (isMistBell) {
                boolean willBreedViaSuper = !this.isBaby() && this.getAge() == 0 && this.canFallInLove();
                this.heal(4.0F);
                this.setWildFriendliness(this.getWildFriendliness() + 20);
                this.setFriendliness(this.getFriendliness() + 10);
                triggerHappyMistShake(serverLevel, false);
                tryShedVaporMistPelt(serverLevel);

                if (!willBreedViaSuper) {
                    stack.consume(1, player);
                    if (this.isBaby()) {
                        this.ageUp(getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                    }
                    return InteractionResult.SUCCESS_SERVER;
                }
            }
        }

        return super.mobInteract(player, hand);
    }

    private void grantNearbyVaporVeil(ServerLevel level, int durationTicks) {
        Holder<MobEffect> veilHolder = VaporVeilMobEffect.resolveHolder();
        if (veilHolder == null) {
            return;
        }
        AABB box = this.getBoundingBox().inflate(8.0D);
        for (Player nearby : level.getEntitiesOfClass(Player.class, box, p -> p.isAlive() && !p.isSpectator())) {
            nearby.addEffect(new MobEffectInstance(veilHolder, durationTicks, 0, false, true, true));
        }
    }

    public void performMistLeapToward(Vec3 target, double horizScale, double liftY) {
        Vec3 diff = target.subtract(this.position());
        Vec3 horiz = new Vec3(diff.x, 0.0D, diff.z);
        if (horiz.lengthSqr() > 1.0E-4D) {
            horiz = horiz.normalize().scale(horizScale);
        }
        this.setDeltaMovement(horiz.x, liftY, horiz.z);
        this.hurtMarked = true;
        this.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 35, 0, true, false, false));
        this.mistBoundCooldown = 45;
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5D, this.getZ(),
                    10, 0.30D, 0.15D, 0.30D, 0.05D);
        }
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        if (!ModEntityTypes.VAPOR_MIST_WOLF.isBound()) {
            return null;
        }
        VaporMistWolfEntity pup = ModEntityTypes.VAPOR_MIST_WOLF.get().create(level, EntitySpawnReason.BREEDING);
        if (pup != null && otherParent instanceof VaporMistWolfEntity mate) {
            pup.setIntelligence(Mth.clamp((this.getIntelligence() + mate.getIntelligence()) / 2 + this.random.nextInt(3), 1, 20));
            pup.setPlayfulness(Mth.clamp((this.getPlayfulness() + mate.getPlayfulness()) / 2 + this.random.nextInt(5) - 2, 0, 31));
            pup.setWildFriendliness(Math.max(80, (this.getWildFriendliness() + mate.getWildFriendliness()) / 2));
            if (this.isTame()) {
                EntityReferenceOwnerHelper.copyOwner(this, pup);
                pup.setFriendliness(Math.max(150, (this.getFriendliness() + mate.getFriendliness()) / 2));
            } else if (mate.isTame()) {
                EntityReferenceOwnerHelper.copyOwner(mate, pup);
                pup.setFriendliness(Math.max(150, (this.getFriendliness() + mate.getFriendliness()) / 2));
            }
        }
        return pup;
    }

    private static final class EntityReferenceOwnerHelper {
        static void copyOwner(TamableAnimal parent, VaporMistWolfEntity pup) {
            if (parent.getOwner() instanceof Player ownerPlayer) {
                pup.tame(ownerPlayer);
            } else if (parent.getOwnerReference() != null) {
                pup.setTame(true, true);
                pup.setOwnerReference(parent.getOwnerReference());
            }
        }
    }

    // --- Immunities, Damage, Friendly Owner Tag, Death & Vapor Puff Bark (Events 94, 96, 97) ---

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.FREEZE)
                || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.FALL)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        this.setSleeping(false);
        this.isPlayingPackGame = false;
        this.clearSocialPose();

        // Friendly empty-hand tap from a trusted owner starts playful Mist-Tag instead of hurting the wolf!
        if (this.isTame() && this.getFriendliness() >= 130 && source.getEntity() == this.getOwner()
                && source.getEntity() instanceof Player ownerPlayer) {
            if (ownerPlayer.getMainHandItem().isEmpty() && !this.isPlayingTagWithOwner) {
                this.setOrderedToSit(false);
                this.isPlayingTagWithOwner = true;
                this.setTarget(ownerPlayer);
                this.startSocialPose(POSE_PLAY_BOW, 18);
                this.playSound(getWolfSoundVariant().pantSound().value(), 1.0F, 1.35F);
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.8D, this.getZ(),
                        8, 0.25D, 0.20D, 0.25D, 0.04D);
                return false;
            }
        }

        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive()) {
            this.setOrderedToSit(false);
            level.broadcastEntityEvent(this, EVENT_HURT);
        }
        return hurt;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!this.mistPouch.isEmpty()) {
            this.spawnAtLocation(level, this.mistPouch.copy());
            this.mistPouch = ItemStack.EMPTY;
        }
        if (!this.fetchedItem.isEmpty()) {
            this.spawnAtLocation(level, this.fetchedItem.copy());
            this.fetchedItem = ItemStack.EMPTY;
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.broadcastEntityEvent(this, EVENT_DEATH);
        }
        super.die(damageSource);
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.level().isClientSide() && this.deathTime <= DEATH_ANIM_DURATION_TICKS && this.deathTime % 5 == 0) {
            this.level().addParticle(
                    ParticleTypes.CLOUD,
                    this.getRandomX(0.32D),
                    this.getY() + 0.32D,
                    this.getRandomZ(0.32D),
                    0.0D, 0.018D, 0.0D
            );
        }
        if (this.deathTime >= DEATH_ANIM_DURATION_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (this.isPlayingTagWithOwner && target == this.getOwner() && target instanceof LivingEntity ownerLiving) {
            playfulTagBoopOwner(level, ownerLiving);
            return true;
        }
        return performWarmVaporPuffAttack(level, target);
    }

    public void playfulTagBoopOwner(ServerLevel level, LivingEntity ownerLiving) {
        this.isPlayingTagWithOwner = false;
        this.setTarget(null);
        this.setFriendliness(this.getFriendliness() + 6);
        ownerLiving.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0, false, true, true));
        grantNearbyVaporVeil(level, 200);
        level.playSound(null, this.getX(), this.getY() + 0.8D, this.getZ(),
                getWolfSoundVariant().ambientSound().value(), SoundSource.NEUTRAL, 0.90F, 1.35F);
        level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.05D, this.getZ(),
                4, 0.28D, 0.22D, 0.28D, 0.02D);
        Vec3 away = this.position().subtract(ownerLiving.position());
        Vec3 dashTarget = this.position().add(away.lengthSqr() > 1.0E-4D ? away.normalize().scale(4.5D) : new Vec3(3.0D, 0.0D, 0.0D));
        this.performMistLeapToward(dashTarget, 0.52D, 0.45D);
    }

    public boolean performWarmVaporPuffAttack(ServerLevel level, Entity target) {
        this.vaporPuffCooldown = 28;
        this.serverActionLockTicks = VAPOR_PUFF_BARK_DURATION_TICKS;
        level.broadcastEntityEvent(this, EVENT_VAPOR_PUFF_BARK);

        level.playSound(null, this.getX(), this.getY() + 0.8D, this.getZ(),
                getWolfSoundVariant().growlSound().value(), SoundSource.NEUTRAL, 0.95F, 0.92F);
        level.playSound(null, this.getX(), this.getY() + 0.8D, this.getZ(),
                SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.NEUTRAL, 0.70F, 1.25F);

        Vec3 look = this.getLookAngle();
        level.sendParticles(ParticleTypes.CLOUD,
                this.getX() + look.x * 0.9D, this.getY() + 0.85D, this.getZ() + look.z * 0.9D,
                16, 0.35D, 0.25D, 0.35D, 0.09D);

        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), damage);
        if (hit && target instanceof LivingEntity living) {
            Vec3 away = living.position().subtract(this.position());
            Vec3 horiz = new Vec3(away.x, 0.0D, away.z);
            horiz = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(look.x, 0.0D, look.z);
            living.knockback(0.75D, -horiz.x, -horiz.z);
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
        }
        return hit;
    }

    // --- Safe Custom Entity Events (94–97) & Tick Loop ---

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_VAPOR_PUFF_BARK) {
            this.chimneyVentShakeAnimationState.stop();
            this.hurtAnimationState.stop();
            this.vaporPuffBarkAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_CHIMNEY_VENT_SHAKE) {
            this.vaporPuffBarkAnimationState.stop();
            this.hurtAnimationState.stop();
            this.chimneyVentShakeAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_HURT) {
            if (!this.vaporPuffBarkAnimationState.isStarted() && !this.chimneyVentShakeAnimationState.isStarted()) {
                this.hurtAnimationState.start(this.tickCount);
            }
            return;
        }
        if (id == EVENT_DEATH) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.mistBoundAnimationState.stop();
            this.vaporPuffBarkAnimationState.stop();
            this.chimneyVentShakeAnimationState.stop();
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
        this.isInPowderSnow = false;

        super.tick();

        if (this.getTarget() != null && !this.isPlayingTagWithOwner) {
            this.isPlayingPackGame = false;
        }

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            this.updatePersistentAnger(serverLevel, true);

            int shedCd = this.getPeltShedCooldown();
            if (shedCd > 0) {
                this.setPeltShedCooldown(shedCd - 1);
            }
            if (this.vaporPuffCooldown > 0) {
                this.vaporPuffCooldown--;
            }
            if (this.mistBoundCooldown > 0) {
                this.mistBoundCooldown--;
            }
            if (this.serverActionLockTicks > 0) {
                this.serverActionLockTicks--;
            }
            if (this.petCooldown > 0) {
                this.petCooldown--;
            }
            if (this.tagCooldown > 0) {
                this.tagCooldown--;
            }
            if (this.socialPoseTimer > 0) {
                this.socialPoseTimer--;
                if (this.socialPoseTimer == 0 && this.getSocialPose() != POSE_HOWLING) {
                    this.entityData.set(DATA_SOCIAL_POSE, POSE_NONE);
                }
            }

            if (this.tickCount % 40 == 0 && !this.hasHeardMusic() && this.isJukeboxPlayingNearby()) {
                this.setHeardMusic(true);
            }

            // Natural pack-bonding & owner threat-alert friendliness growth
            if (this.tickCount % 100 == 0) {
                List<VaporMistWolfEntity> pack = serverLevel.getEntitiesOfClass(
                        VaporMistWolfEntity.class, this.getBoundingBox().inflate(16.0D), w -> w != this && w.isAlive());
                if (!pack.isEmpty()) {
                    int boost = 1 + (this.getFriendliness() / 60);
                    this.setWildFriendliness(this.getWildFriendliness() + boost);
                }

                if (this.getOwner() instanceof Player ownerPlayer && this.getDetectingTargetId() != -1) {
                    Entity detected = serverLevel.getEntity(this.getDetectingTargetId());
                    if (detected == null || !detected.isAlive()) {
                        if (ownerPlayer.getLastHurtMob() != null && !ownerPlayer.getLastHurtMob().isAlive()) {
                            this.setFriendliness(this.getFriendliness() + 10);
                        }
                        this.setDetectingTargetId(-1);
                    }
                }
            }

            if ((this.tickCount + this.getId()) % 10 == 0) {
                boolean camo = this.evaluateMistCamouflageEnvironment();
                if (this.entityData.get(DATA_MIST_CAMOUFLAGED) != camo) {
                    this.entityData.set(DATA_MIST_CAMOUFLAGED, camo);
                }
            }

            if (this.isAlive()) {
                // Buoyant leap across warm hot-spring pools
                if (this.mistBoundCooldown <= 0
                        && this.onGround()
                        && !this.isInSittingPose()
                        && !this.isSleeping()
                        && this.getNavigation().isInProgress()
                        && this.level().getFluidState(this.blockPosition().relative(this.getDirection())).isSource()) {
                    Vec3 look = this.getLookAngle();
                    Vec3 dm = this.getDeltaMovement();
                    this.setDeltaMovement(dm.x + look.x * 0.42D, 0.52D, dm.z + look.z * 0.42D);
                    this.hurtMarked = true;
                    this.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 35, 0, true, false, false));
                    this.mistBoundCooldown = 90 + this.random.nextInt(50);
                }

                // Peaceful morning / thermal mist shake & soft howl
                if (this.ambientShakeHowlCooldown > 0) {
                    this.ambientShakeHowlCooldown--;
                } else {
                    boolean calm = this.onGround()
                            && !this.isAngry()
                            && !this.isSleeping()
                            && !this.isPlayingPackGame
                            && this.getTarget() == null
                            && this.serverActionLockTicks <= 0
                            && this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D;
                    if (calm) {
                        this.ambientShakeHowlCooldown = 280 + this.random.nextInt(200);
                        this.serverActionLockTicks = CHIMNEY_VENT_SHAKE_DURATION_TICKS;
                        serverLevel.broadcastEntityEvent(this, EVENT_CHIMNEY_VENT_SHAKE);
                        serverLevel.sendParticles(ParticleTypes.CLOUD,
                                this.getX(), this.getY() + 1.15D, this.getZ(),
                                5, 0.22D, 0.15D, 0.22D, 0.02D);
                        long dayTime = serverLevel.getDayTime() % 24000L;
                        if (dayTime < 3500L || dayTime > 22500L) {
                            grantNearbyVaporVeil(serverLevel, 200);
                        }
                    } else {
                        this.ambientShakeHowlCooldown = 90 + this.random.nextInt(60);
                    }
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientAnimationsAndMistCamo();
        }
    }

    private void updateClientAnimationsAndMistCamo() {
        this.prevMistCamoAlpha = this.currentMistCamoAlpha;
        float targetAlpha = this.isMistCamouflaged() ? MIST_CAMO_ALPHA : 1.0F;
        if (this.isAngry()) {
            this.currentMistCamoAlpha = 1.0F;
        } else {
            this.currentMistCamoAlpha = Mth.lerp(0.16F, this.currentMistCamoAlpha, targetAlpha);
        }

        this.prevClientPoseTicks = this.clientPoseTicks;
        if (this.getSocialPose() == POSE_ROLLOVER) {
            this.clientPoseTicks = Math.min(ROLLOVER_DURATION_TICKS, this.clientPoseTicks + 1);
        } else {
            this.clientPoseTicks = 0;
            this.prevClientPoseTicks = 0;
        }

        if (this.isDeadOrDying()) {
            this.prevClientIkBlend = this.currentClientIkBlend;
            this.currentClientIkBlend = 0.0F;
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.mistBoundAnimationState.stop();
            this.vaporPuffBarkAnimationState.stop();
            this.chimneyVentShakeAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }

        this.updateClientTerrainFootProbes();

        // Gentle dorsal basalt-sinter chimney steam wisps (plus playful sparkles during Owner Tag)
        if (this.tickCount % 7 == 0 && this.random.nextInt(2) == 0) {
            this.level().addParticle(
                    ParticleTypes.CLOUD,
                    this.getRandomX(0.24D),
                    this.getY() + (this.isBaby() ? 0.55D : (this.isSleeping() ? 0.62D : 1.18D)),
                    this.getRandomZ(0.32D),
                    0.0D, 0.022D, 0.0D
            );
        }

        boolean airborneBound = !this.onGround() && !this.isInWater() && this.getDeltaMovement().y > 0.16D;
        if (airborneBound && !this.clientWasAirborne && !this.mistBoundAnimationState.isStarted()) {
            this.mistBoundAnimationState.start(this.tickCount);
        }
        this.clientWasAirborne = !this.onGround();

        if (this.mistBoundAnimationState.isStarted()
                && this.mistBoundAnimationState.getTimeInMillis(this.tickCount) >= MIST_BOUND_DURATION_TICKS * 50L) {
            this.mistBoundAnimationState.stop();
        }
        if (this.vaporPuffBarkAnimationState.isStarted()
                && this.vaporPuffBarkAnimationState.getTimeInMillis(this.tickCount) >= VAPOR_PUFF_BARK_DURATION_TICKS * 50L) {
            this.vaporPuffBarkAnimationState.stop();
        }
        if (this.chimneyVentShakeAnimationState.isStarted()) {
            long elapsed = this.chimneyVentShakeAnimationState.getTimeInMillis(this.tickCount);
            if (elapsed >= 250L && elapsed <= 850L && this.tickCount % 3 == 0) {
                this.level().addParticle(
                        ParticleTypes.CLOUD,
                        this.getRandomX(0.35D),
                        this.getY() + 1.10D + this.random.nextDouble() * 0.25D,
                        this.getRandomZ(0.35D),
                        (this.random.nextDouble() - 0.5D) * 0.04D,
                        0.045D,
                        (this.random.nextDouble() - 0.5D) * 0.04D
                );
            }
            if (elapsed >= CHIMNEY_VENT_SHAKE_DURATION_TICKS * 50L) {
                this.chimneyVentShakeAnimationState.stop();
            }
        }
        if (this.hurtAnimationState.isStarted()
                && this.hurtAnimationState.getTimeInMillis(this.tickCount) >= HURT_ANIM_DURATION_TICKS * 50L) {
            this.hurtAnimationState.stop();
        }

        double horizSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        boolean moving = !this.isInSittingPose() && !this.isSleeping()
                && (horizSpeedSqr > 1.5E-4D || this.walkAnimation.speed() > 0.04F);
        if (moving) {
            this.idleAnimationState.stop();
            this.walkAnimationState.startIfStopped(this.tickCount);
        } else {
            this.walkAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }
    }

    public float getSmoothedIkBlend(float partialTick) {
        if (this.isDeadOrDying() || this.deathTime > 0 || this.isInSittingPose() || this.isSleeping()) {
            return 0.0F;
        }
        return Mth.clamp(Mth.lerp(partialTick, this.prevClientIkBlend, this.currentClientIkBlend), 0.0F, 1.0F);
    }

    public float getSmoothedIkFootDelta(int legIndex, float partialTick) {
        if (legIndex < 0 || legIndex >= 4) {
            return 0.0F;
        }
        return Mth.lerp(partialTick, this.prevClientIkFootDeltas[legIndex], this.currentClientIkFootDeltas[legIndex]);
    }

    private void updateClientTerrainFootProbes() {
        this.prevClientIkBlend = this.currentClientIkBlend;
        for (int i = 0; i < 4; i++) {
            this.prevClientIkFootDeltas[i] = this.currentClientIkFootDeltas[i];
        }

        Level lvl = this.level();
        boolean groundedOrStepping = !this.isInWater()
                && !this.isPassenger()
                && !this.isInSittingPose()
                && !this.isSleeping()
                && this.getSocialPose() != POSE_ROLLOVER
                && !this.mistBoundAnimationState.isStarted()
                && (this.onGround() || Math.abs(this.getDeltaMovement().y) < 0.28D);

        if (lvl == null || !groundedOrStepping) {
            this.currentClientIkBlend = Mth.lerp(0.28F, this.currentClientIkBlend, 0.0F);
            for (int i = 0; i < 4; i++) {
                this.currentClientIkFootDeltas[i] = Mth.lerp(0.28F, this.currentClientIkFootDeltas[i], 0.0F);
            }
            return;
        }

        float scale = this.isBaby() ? 0.55F : 1.02F;
        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        float cosYaw = Mth.cos(yawRad);
        float sinYaw = Mth.sin(yawRad);

        // Local paw offsets in blocks: (+leftX, +forwardZ) from entity center
        double frontLeft = (2.9D / 16.0D) * scale;
        double frontFwd = (6.2D / 16.0D) * scale;
        double hindLeft = (2.8D / 16.0D) * scale;
        double hindFwd = -(6.9D / 16.0D) * scale;

        double ex = this.getX();
        double ey = this.getY();
        double ez = this.getZ();

        Float fl = probeFootGroundDelta(lvl, ex + frontLeft * cosYaw - frontFwd * sinYaw, ey, ez + frontLeft * sinYaw + frontFwd * cosYaw);
        Float fr = probeFootGroundDelta(lvl, ex - frontLeft * cosYaw - frontFwd * sinYaw, ey, ez - frontLeft * sinYaw + frontFwd * cosYaw);
        Float bl = probeFootGroundDelta(lvl, ex + hindLeft * cosYaw - hindFwd * sinYaw, ey, ez + hindLeft * sinYaw + hindFwd * cosYaw);
        Float br = probeFootGroundDelta(lvl, ex - hindLeft * cosYaw - hindFwd * sinYaw, ey, ez - hindLeft * sinYaw + hindFwd * cosYaw);

        boolean anyHit = fl != null || fr != null || bl != null || br != null;
        float targetBlend = anyHit ? 1.0F : 0.0F;
        this.currentClientIkBlend = Mth.lerp(0.32F, this.currentClientIkBlend, targetBlend);

        this.currentClientIkFootDeltas[LEG_FL] = Mth.lerp(0.34F, this.currentClientIkFootDeltas[LEG_FL], fl != null ? fl : 0.0F);
        this.currentClientIkFootDeltas[LEG_FR] = Mth.lerp(0.34F, this.currentClientIkFootDeltas[LEG_FR], fr != null ? fr : 0.0F);
        this.currentClientIkFootDeltas[LEG_BL] = Mth.lerp(0.34F, this.currentClientIkFootDeltas[LEG_BL], bl != null ? bl : 0.0F);
        this.currentClientIkFootDeltas[LEG_BR] = Mth.lerp(0.34F, this.currentClientIkFootDeltas[LEG_BR], br != null ? br : 0.0F);
    }

    @Nullable
    private static Float probeFootGroundDelta(Level level, double worldX, double entityY, double worldZ) {
        int bx = Mth.floor(worldX);
        int bz = Mth.floor(worldZ);
        double fracX = Mth.clamp(worldX - bx, 0.02D, 0.98D);
        double fracZ = Mth.clamp(worldZ - bz, 0.02D, 0.98D);
        int baseY = Mth.floor(entityY);

        for (int dy = 1; dy >= -2; dy--) {
            BlockPos checkPos = new BlockPos(bx, baseY + dy, bz);
            BlockState state = level.getBlockState(checkPos);
            if (state.isAir()) {
                continue;
            }
            VoxelShape shape = state.getCollisionShape(level, checkPos);
            if (shape.isEmpty()) {
                continue;
            }
            double subTop = shape.max(Direction.Axis.Y, fracX, fracZ);
            if (!Double.isFinite(subTop) || subTop <= 0.0D) {
                continue;
            }
            double topY = checkPos.getY() + subTop;
            double diff = topY - entityY;
            if (diff <= 1.10D && diff >= -1.10D) {
                BlockPos headSpace = BlockPos.containing(worldX, topY + 0.08D, worldZ);
                VoxelShape aboveShape = level.getBlockState(headSpace).getCollisionShape(level, headSpace);
                if (!aboveShape.isEmpty() && aboveShape.max(Direction.Axis.Y, fracX, fracZ) > 0.75D
                        && headSpace.getY() > checkPos.getY()) {
                    continue;
                }
                return Mth.clamp((float) diff, -0.65F, 0.65F);
            }
        }
        return null;
    }

    // --- Spawn Rules & Walk Preferences ---

    public static boolean isValidAlpineWolfSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return GeyserSinterBlock.isSinterBlock(state)
                || (ModBlocks.STEAMING_SPRING_STONE.isBound() && state.is(ModBlocks.STEAMING_SPRING_STONE.get()))
                || (ModBlocks.BLUE_FROZEN_MOSS.isBound() && state.is(ModBlocks.BLUE_FROZEN_MOSS.get()))
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.GRAVEL)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON);
    }

    public static boolean checkVaporMistWolfSpawnRules(
            EntityType<? extends VaporMistWolfEntity> type,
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
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (isValidAlpineWolfSurface(belowState)) {
            return true;
        }
        if (!belowState.blocksMotion() && isValidAlpineWolfSurface(level.getBlockState(below.below()))) {
            return true;
        }
        return false;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos below = this.blockPosition().below();
        if (isValidAlpineWolfSurface(level.getBlockState(below))) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        if (GeyserSinterBlock.isSinterBlock(below)
                || (ModBlocks.STEAMING_SPRING_STONE.isBound() && below.is(ModBlocks.STEAMING_SPRING_STONE.get()))) {
            return 12.0F;
        }
        if (below.is(Blocks.MOSS_BLOCK) || below.is(Blocks.CALCITE)) {
            return 8.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    // --- Sounds ---

    private static WolfSoundVariant getWolfSoundVariant() {
        WolfSoundVariant classic = SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC);
        return classic != null ? classic : SoundEvents.WOLF_SOUNDS.values().iterator().next();
    }

    private static SoundEvent getWolfWhineOrAmbient() {
        WolfSoundVariant sad = SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.SAD);
        if (sad != null) {
            return sad.whineSound().value();
        }
        return getWolfSoundVariant().whineSound().value();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (this.isSleeping()) {
            return null;
        }
        if (this.isAngry()) {
            return getWolfSoundVariant().growlSound().value();
        }
        if (this.isTame() && this.getHealth() < this.getMaxHealth() * 0.5F) {
            return getWolfSoundVariant().whineSound().value();
        }
        if (this.isTame() && this.random.nextInt(3) == 0) {
            return getWolfSoundVariant().pantSound().value();
        }
        return getWolfSoundVariant().ambientSound().value();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return getWolfSoundVariant().hurtSound().value();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return getWolfSoundVariant().deathSound().value();
    }

    @Override
    public float getVoicePitch() {
        return this.isBaby() ? 1.32F : 0.90F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOLF_STEP, 0.24F, 0.98F);
    }

    // =========================================================================
    // COMBAT, COMPANION & SOCIAL PACK GOALS (Modeled after VeilFoxEntity)
    // =========================================================================

    static class WolfVaporPuffMeleeGoal extends MeleeAttackGoal {
        private final VaporMistWolfEntity wolf;

        WolfVaporPuffMeleeGoal(VaporMistWolfEntity wolf, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            super(wolf, speedModifier, followingTargetEvenIfNotSeen);
            this.wolf = wolf;
        }

        @Override
        public boolean canUse() {
            return !this.wolf.isSleeping() && !this.wolf.isInSittingPose() && super.canUse();
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.wolf.getTarget();
            if (target != null && target.isAlive() && this.wolf.level() instanceof ServerLevel serverLevel) {
                double dSq = this.wolf.distanceToSqr(target);
                if (this.wolf.isPlayingTagWithOwner && target == this.wolf.getOwner()) {
                    if (dSq <= 5.0D) {
                        this.wolf.playfulTagBoopOwner(serverLevel, target);
                    }
                    return;
                }
                if (this.wolf.vaporPuffCooldown <= 0 && dSq <= 9.0D && this.wolf.getSensing().hasLineOfSight(target)) {
                    this.wolf.performWarmVaporPuffAttack(serverLevel, target);
                }
            }
        }
    }

    static class FollowOwnerMistGoal extends Goal {
        private final VaporMistWolfEntity wolf;
        private @Nullable LivingEntity owner;
        private final double speedModifier;
        private final float startDistance;
        private final float stopDistance;
        private int recalcTicks = 0;

        FollowOwnerMistGoal(VaporMistWolfEntity wolf, double speedModifier, float startDistance, float stopDistance) {
            this.wolf = wolf;
            this.speedModifier = speedModifier;
            this.startDistance = startDistance;
            this.stopDistance = stopDistance;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity lv = this.wolf.getOwner();
            if (lv == null || lv.isSpectator() || this.wolf.isOrderedToSit() || this.wolf.isSleeping()
                    || this.wolf.isPlayingTagWithOwner || this.wolf.isPlayingPackGame
                    || this.wolf.distanceToSqr(lv) < (double) (this.startDistance * this.startDistance)) {
                return false;
            }
            this.owner = lv;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null && this.owner.isAlive() && !this.wolf.isOrderedToSit()
                    && !this.wolf.isSleeping() && !this.wolf.isPlayingTagWithOwner
                    && this.wolf.distanceToSqr(this.owner) > (double) (this.stopDistance * this.stopDistance);
        }

        @Override
        public void start() {
            this.recalcTicks = 0;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.wolf.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (this.owner == null) return;
            this.wolf.getLookControl().setLookAt(this.owner, 10.0F, (float) this.wolf.getMaxHeadXRot());
            if (--this.recalcTicks <= 0) {
                this.recalcTicks = 10;
                double distSq = this.wolf.distanceToSqr(this.owner);
                if (distSq >= 256.0D && !this.wolf.isLeashed() && !this.wolf.isPassenger()) {
                    for (int i = 0; i < 10; i++) {
                        BlockPos targetPos = this.owner.blockPosition().offset(
                                this.wolf.random.nextInt(5) - 2,
                                this.wolf.random.nextInt(3) - 1,
                                this.wolf.random.nextInt(5) - 2);
                        if (this.wolf.level().getBlockState(targetPos).isAir()
                                && this.wolf.level().getBlockState(targetPos.above()).isAir()
                                && this.wolf.level().getBlockState(targetPos.below()).blocksMotion()) {
                            this.wolf.snapTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D,
                                    this.wolf.getYRot(), this.wolf.getXRot());
                            this.wolf.getNavigation().stop();
                            if (this.wolf.level() instanceof ServerLevel sl) {
                                sl.sendParticles(ParticleTypes.CLOUD, this.wolf.getX(), this.wolf.getY() + 0.6D, this.wolf.getZ(),
                                        12, 0.35D, 0.25D, 0.35D, 0.04D);
                            }
                            return;
                        }
                    }
                } else {
                    this.wolf.getNavigation().moveTo(this.owner, this.speedModifier);
                }
            }
        }
    }

    /**
     * Synchronized Pack Howling, 9 Standard Melodies & 6 Secret Easter-Egg Songs.
     */
    class MistHarmonicHowlingGoal extends Goal {
        private int howlTimer = 0;
        private int currentMelodyId = -1;
        private int noteIndex = 0;
        private float noteDelay = 5.0F;
        private float nextNoteTick = 0.0F;
        private int songTick = 0;
        private int cooldown = 0;
        private List<VaporMistWolfEntity> participants;

        MistHarmonicHowlingGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
            }
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("howling");
            boolean namedEasterEgg = PackChorusMelodies.resolveNameTagSecretMelody(VaporMistWolfEntity.this.getCustomName()) != -1;
            if (!forced) {
                if (cooldown > 0 || VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isPlayingPackGame || VaporMistWolfEntity.this.isPlayingTagWithOwner
                        || VaporMistWolfEntity.this.getTarget() != null) {
                    return false;
                }
                boolean jukeboxActive = VaporMistWolfEntity.this.tickCount % 20 == 0
                        && VaporMistWolfEntity.this.isJukeboxPlayingNearby();
                if (jukeboxActive) {
                    VaporMistWolfEntity.this.setHeardMusic(true);
                }
                boolean knowsMusic = VaporMistWolfEntity.this.hasHeardMusic() || namedEasterEgg;
                boolean isNight = !VaporMistWolfEntity.this.level().dimensionType().hasFixedTime()
                        && (VaporMistWolfEntity.this.level().getDayTime() % 24000L >= 13000L);
                if (VaporMistWolfEntity.this.isTame()) {
                    if (VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.getFriendliness() < 80) {
                        return false;
                    }
                    if (!jukeboxActive && (!isNight || VaporMistWolfEntity.this.random.nextInt(300) != 0)) {
                        return false;
                    }
                    if (jukeboxActive && VaporMistWolfEntity.this.random.nextInt(12) != 0) {
                        return false;
                    }
                } else {
                    if (!jukeboxActive) {
                        if (!isNight || VaporMistWolfEntity.this.getWildFriendliness() < 75) {
                            return false;
                        }
                        int chance = knowsMusic ? 220 : 360;
                        if (VaporMistWolfEntity.this.random.nextInt(chance) != 0) {
                            return false;
                        }
                    } else if (VaporMistWolfEntity.this.random.nextInt(12) != 0) {
                        return false;
                    }
                }
            }

            participants = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class,
                    VaporMistWolfEntity.this.getBoundingBox().inflate(18.0D),
                    w -> w != VaporMistWolfEntity.this && w.isAlive() && !w.isAngry()
                            && !w.isSleeping() && !w.isPlayingPackGame && w.getTarget() == null
            );
            return !participants.isEmpty() || forced || VaporMistWolfEntity.this.hasHeardMusic() || namedEasterEgg;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.getNavigation().stop();
            VaporMistWolfEntity.this.isPlayingPackGame = true;
            if (participants != null) {
                for (VaporMistWolfEntity w : participants) {
                    w.isPlayingPackGame = true;
                    w.getNavigation().stop();
                    if ("howling".equals(w.forcedPackGame)) {
                        w.forcedPackGame = "";
                        w.forcedMelody = -1;
                    }
                }
            }

            noteIndex = 0;
            songTick = 0;
            nextNoteTick = 0.0F;

            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("howling");
            currentMelodyId = PackChorusMelodies.selectMelody(
                    VaporMistWolfEntity.this.random,
                    forced,
                    VaporMistWolfEntity.this.forcedMelody,
                    VaporMistWolfEntity.this.hasHeardMusic(),
                    VaporMistWolfEntity.this.getIntelligence(),
                    VaporMistWolfEntity.this.getPlayfulness(),
                    VaporMistWolfEntity.this,
                    participants
            );
            if (forced) {
                VaporMistWolfEntity.this.forcedPackGame = "";
                VaporMistWolfEntity.this.forcedMelody = -1;
            }

            PackChorusMelodies.MelodyDef def = PackChorusMelodies.getMelody(currentMelodyId);
            if (def != null) {
                noteDelay = def.stepTicks();
                howlTimer = def.totalDurationTicks();
            } else {
                noteDelay = 16.0F;
                howlTimer = 100;
            }

            VaporMistWolfEntity.this.startSocialPose(POSE_HOWLING, howlTimer + 10);
            if (participants != null) {
                for (VaporMistWolfEntity w : participants) {
                    w.startSocialPose(POSE_HOWLING, howlTimer + 10);
                }
            }

            if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                VaporMistWolfEntity.this.grantNearbyVaporVeil(sl, 240);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return howlTimer > 0 && VaporMistWolfEntity.this.forcedPackGame.isEmpty()
                    && !VaporMistWolfEntity.this.isAngry()
                    && VaporMistWolfEntity.this.getTarget() == null && !VaporMistWolfEntity.this.isSleeping();
        }

        @Override
        public void tick() {
            howlTimer--;

            while (songTick >= nextNoteTick && howlTimer > 0) {
                nextNoteTick += Math.max(1.0F, noteDelay);
                float pitch = 0.85F;
                boolean play = false;

                PackChorusMelodies.MelodyDef def = PackChorusMelodies.getMelody(currentMelodyId);
                if (def == null) {
                    pitch = 0.52F + (VaporMistWolfEntity.this.random.nextFloat() * 0.65F);
                    play = true;
                    if (songTick > 85) howlTimer = 0;
                } else if (noteIndex < def.notes().length) {
                    int semitone = def.notes()[noteIndex];
                    if (semitone != PackChorusMelodies.REST) {
                        pitch = PackChorusMelodies.computeNotePitch(def, semitone, -2.5F);
                        play = true;
                    }
                    noteIndex++;
                } else {
                    howlTimer = 0;
                    break;
                }

                if (play) {
                    pitch = Mth.clamp(pitch, 0.5F, 2.0F);
                    emitWolfChorusNote(VaporMistWolfEntity.this, pitch, 0.95F, currentMelodyId == -1);
                    if (participants != null) {
                        for (VaporMistWolfEntity w : participants) {
                            if (w.isAlive()) {
                                float chorusPitch = Mth.clamp(pitch + (w.random.nextFloat() * 0.05F - 0.025F), 0.5F, 2.0F);
                                emitWolfChorusNote(w, chorusPitch, 0.78F, currentMelodyId == -1);
                            }
                        }
                    }
                }
            }
            songTick++;
        }

        private void emitWolfChorusNote(VaporMistWolfEntity wolf, float pitch, float volume, boolean wildHowl) {
            if (ModSounds.VEIL_FOX_CHORUS.isBound()) {
                wolf.playSound(ModSounds.VEIL_FOX_CHORUS.get(), volume, pitch);
            }
            if (wildHowl) {
                wolf.playSound(getWolfWhineOrAmbient(), volume * 0.55F, Mth.clamp(pitch * 0.85F, 0.5F, 1.4F));
            }
            if (wolf.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.NOTE, wolf.getX(), wolf.getY() + 1.35D, wolf.getZ(),
                        1, 0.18D, 0.15D, 0.18D, (pitch - 0.5F) / 1.5F);
                sl.sendParticles(ParticleTypes.CLOUD, wolf.getX(), wolf.getY() + 1.15D, wolf.getZ(),
                        3, 0.18D, 0.12D, 0.18D, 0.025D);
                PackChorusMelodies.spawnSecretAccentParticle(sl, currentMelodyId, wolf.getX(), wolf.getY() + 1.3D, wolf.getZ(), noteIndex);
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            VaporMistWolfEntity.this.clearSocialPose();
            cooldown = VaporMistWolfEntity.this.forcedPackGame.isEmpty() ? 220 : 0;
            if (participants != null) {
                for (VaporMistWolfEntity w : participants) {
                    w.isPlayingPackGame = false;
                    w.clearSocialPose();
                }
            }
        }
    }

    class WolfSleepGoal extends Goal {
        private @Nullable VaporMistWolfEntity packLeader;

        WolfSleepGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.getTarget() != null
                    || VaporMistWolfEntity.this.isInWater() || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            if (VaporMistWolfEntity.this.isTame()) {
                LivingEntity owner = VaporMistWolfEntity.this.getOwner();
                return owner != null && owner.isSleeping();
            }
            boolean isDay = !VaporMistWolfEntity.this.level().dimensionType().hasFixedTime()
                    && (VaporMistWolfEntity.this.level().getDayTime() % 24000L < 12000L);
            int light = VaporMistWolfEntity.this.level().getMaxLocalRawBrightness(VaporMistWolfEntity.this.blockPosition());
            if (isDay && light < 12 && VaporMistWolfEntity.this.random.nextInt(140) == 0) {
                List<VaporMistWolfEntity> sleepingPack = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                        VaporMistWolfEntity.class,
                        VaporMistWolfEntity.this.getBoundingBox().inflate(16.0D),
                        w -> w != VaporMistWolfEntity.this && w.isSleeping());
                if (!sleepingPack.isEmpty()) {
                    packLeader = sleepingPack.get(0);
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.getTarget() != null
                    || VaporMistWolfEntity.this.isInWater() || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            if (VaporMistWolfEntity.this.isTame()) {
                LivingEntity owner = VaporMistWolfEntity.this.getOwner();
                return owner != null && owner.isSleeping();
            }
            boolean isDay = !VaporMistWolfEntity.this.level().dimensionType().hasFixedTime()
                    && (VaporMistWolfEntity.this.level().getDayTime() % 24000L < 12000L);
            return isDay && VaporMistWolfEntity.this.level().getNearestPlayer(VaporMistWolfEntity.this, 5.0D) == null;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.getNavigation().stop();
            if (!VaporMistWolfEntity.this.isTame() && packLeader == null) {
                VaporMistWolfEntity.this.setSleeping(true);
            }
        }

        @Override
        public void tick() {
            if (VaporMistWolfEntity.this.isTame() && VaporMistWolfEntity.this.getOwner() != null) {
                LivingEntity owner = VaporMistWolfEntity.this.getOwner();
                if (VaporMistWolfEntity.this.distanceToSqr(owner) > 6.25D) {
                    VaporMistWolfEntity.this.setSleeping(false);
                    VaporMistWolfEntity.this.getNavigation().moveTo(owner, 0.95D);
                } else {
                    VaporMistWolfEntity.this.getNavigation().stop();
                    VaporMistWolfEntity.this.setSleeping(true);
                }
            } else if (packLeader != null && packLeader.isAlive()) {
                if (VaporMistWolfEntity.this.distanceToSqr(packLeader) > 5.0D) {
                    VaporMistWolfEntity.this.setSleeping(false);
                    VaporMistWolfEntity.this.getNavigation().moveTo(packLeader, 0.85D);
                } else {
                    VaporMistWolfEntity.this.getNavigation().stop();
                    VaporMistWolfEntity.this.setSleeping(true);
                }
            } else {
                VaporMistWolfEntity.this.setSleeping(true);
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.setSleeping(false);
            packLeader = null;
        }
    }

    class ProgressiveTameGoal extends Goal {
        private @Nullable Player tamingTarget;
        private int patienceTimer = 0;
        private final int[] phaseDistances = {14, 10, 7, 5, 3};

        ProgressiveTameGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (VaporMistWolfEntity.this.isTame() || VaporMistWolfEntity.this.isAngry()
                    || VaporMistWolfEntity.this.isSleeping() || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            Player nearest = VaporMistWolfEntity.this.level().getNearestPlayer(VaporMistWolfEntity.this, 14.0D);
            if (nearest != null && nearest.isCrouching() && !nearest.isSpectator()) {
                this.tamingTarget = nearest;
                return true;
            }
            return false;
        }

        @Override
        public void tick() {
            if (tamingTarget == null || !tamingTarget.isAlive() || !tamingTarget.isCrouching()) {
                patienceTimer = 0;
                return;
            }
            double speedSqr = tamingTarget.getDeltaMovement().horizontalDistanceSqr();
            if (speedSqr > 0.004D) {
                patienceTimer = Math.max(0, patienceTimer - 2);
                return;
            }
            int phase = VaporMistWolfEntity.this.getTamingPhase();
            VaporMistWolfEntity.this.getLookControl().setLookAt(tamingTarget, 12.0F, VaporMistWolfEntity.this.getMaxHeadXRot());
            if (phase >= 5) {
                if (VaporMistWolfEntity.this.distanceToSqr(tamingTarget) > 6.25D) {
                    VaporMistWolfEntity.this.getNavigation().moveTo(tamingTarget, 0.65D);
                }
                return;
            }
            if (VaporMistWolfEntity.this.distanceTo(tamingTarget) <= phaseDistances[phase]) {
                patienceTimer++;
                if (patienceTimer >= 160) {
                    patienceTimer = 0;
                    VaporMistWolfEntity.this.setTamingPhase(phase + 1);
                    VaporMistWolfEntity.this.setFriendliness(VaporMistWolfEntity.this.getFriendliness() + 12);
                    VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 22);
                    VaporMistWolfEntity.this.playSound(getWolfSoundVariant().pantSound().value(), 0.65F, 1.2F);
                    if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.HEART, VaporMistWolfEntity.this.getX(),
                                VaporMistWolfEntity.this.getY() + 1.0D, VaporMistWolfEntity.this.getZ(),
                                2, 0.25D, 0.2D, 0.25D, 0.02D);
                    }
                }
            }
        }
    }

    class EmpathicResonanceGoal extends Goal {
        private int crouchTimer = 0;

        EmpathicResonanceGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!VaporMistWolfEntity.this.isTame() || !VaporMistWolfEntity.this.isOrderedToSit()
                    || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            return owner != null && owner.isCrouching() && VaporMistWolfEntity.this.distanceToSqr(owner) <= 9.0D;
        }

        @Override
        public void tick() {
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner == null) return;
            VaporMistWolfEntity.this.getLookControl().setLookAt(owner, 12.0F, 12.0F);
            crouchTimer++;
            if (crouchTimer >= 60) {
                crouchTimer = 0;
                VaporMistWolfEntity.this.setFriendliness(VaporMistWolfEntity.this.getFriendliness() + 3);
                owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, false, false, true));
                VaporMistWolfEntity.this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, false, false, true));
                if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                    VaporMistWolfEntity.this.grantNearbyVaporVeil(sl, 240);
                    sl.sendParticles(ParticleTypes.HEART, VaporMistWolfEntity.this.getX(),
                            VaporMistWolfEntity.this.getY() + 1.05D, VaporMistWolfEntity.this.getZ(),
                            2, 0.3D, 0.3D, 0.3D, 0.02D);
                    sl.sendParticles(ParticleTypes.CLOUD, VaporMistWolfEntity.this.getX(),
                            VaporMistWolfEntity.this.getY() + 0.9D, VaporMistWolfEntity.this.getZ(),
                            6, 0.35D, 0.2D, 0.35D, 0.02D);
                }
            }
        }

        @Override
        public void stop() {
            crouchTimer = 0;
        }
    }

    class MistFetchGoal extends Goal {
        private @Nullable ItemEntity targetToy;

        MistFetchGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("mist_fetch")
                    || VaporMistWolfEntity.this.forcedPackGame.equals("void_fetch");
            if (!forced) {
                if (!VaporMistWolfEntity.this.isTame() || VaporMistWolfEntity.this.getFriendliness() < 75
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isSleeping()
                        || !VaporMistWolfEntity.this.fetchedItem.isEmpty()
                        || VaporMistWolfEntity.this.isPlayingPackGame) {
                    return false;
                }
            }

            List<ItemEntity> items = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    ItemEntity.class,
                    VaporMistWolfEntity.this.getBoundingBox().inflate(16.0D),
                    i -> i.isAlive() && (i.getItem().is(Items.STICK) || i.getItem().is(Items.BONE)
                            || i.getItem().is(Items.SNOWBALL) || i.getItem().is(Items.SLIME_BALL)));
            if (!items.isEmpty()) {
                targetToy = items.get(0);
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return (targetToy != null && targetToy.isAlive()) || !VaporMistWolfEntity.this.fetchedItem.isEmpty();
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            if (targetToy != null) {
                VaporMistWolfEntity.this.getNavigation().moveTo(targetToy, 1.32D);
            }
        }

        @Override
        public void tick() {
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner == null) {
                owner = VaporMistWolfEntity.this.level().getNearestPlayer(VaporMistWolfEntity.this, 20.0D);
            }
            if (VaporMistWolfEntity.this.fetchedItem.isEmpty()) {
                if (targetToy != null && targetToy.isAlive()) {
                    VaporMistWolfEntity.this.getLookControl().setLookAt(targetToy, 20.0F, 20.0F);
                    VaporMistWolfEntity.this.getNavigation().moveTo(targetToy, 1.32D);
                    if (VaporMistWolfEntity.this.distanceToSqr(targetToy) < 2.6D) {
                        VaporMistWolfEntity.this.fetchedItem = targetToy.getItem().copy();
                        targetToy.discard();
                        VaporMistWolfEntity.this.playSound(SoundEvents.FOX_BITE, 0.85F, 1.1F);
                    }
                }
            } else if (owner != null) {
                VaporMistWolfEntity.this.getLookControl().setLookAt(owner, 20.0F, 20.0F);
                VaporMistWolfEntity.this.getNavigation().moveTo(owner, 1.28D);
                if (VaporMistWolfEntity.this.distanceToSqr(owner) < 4.5D) {
                    if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                        VaporMistWolfEntity.this.spawnAtLocation(sl, VaporMistWolfEntity.this.fetchedItem.copy(), 0.45F);
                        sl.sendParticles(ParticleTypes.HEART, VaporMistWolfEntity.this.getX(),
                                VaporMistWolfEntity.this.getY() + 1.0D, VaporMistWolfEntity.this.getZ(),
                                2, 0.2D, 0.2D, 0.2D, 0.02D);
                    }
                    VaporMistWolfEntity.this.fetchedItem = ItemStack.EMPTY;
                    VaporMistWolfEntity.this.setFriendliness(VaporMistWolfEntity.this.getFriendliness() + 5);
                    if (VaporMistWolfEntity.this.random.nextFloat() < 0.25F) {
                        VaporMistWolfEntity.this.setIntelligence(VaporMistWolfEntity.this.getIntelligence() + 1);
                    }
                    VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 22);
                    VaporMistWolfEntity.this.playSound(getWolfSoundVariant().pantSound().value(), 0.9F, 1.25F);
                    targetToy = null;
                }
            } else {
                if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                    VaporMistWolfEntity.this.spawnAtLocation(sl, VaporMistWolfEntity.this.fetchedItem.copy(), 0.45F);
                }
                VaporMistWolfEntity.this.fetchedItem = ItemStack.EMPTY;
                targetToy = null;
            }
        }
    }

    class CombatFetchGoal extends Goal {
        private @Nullable ItemEntity targetLoot;

        CombatFetchGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!VaporMistWolfEntity.this.isTame() || VaporMistWolfEntity.this.getIntelligence() < 12
                    || VaporMistWolfEntity.this.getFriendliness() < 150 || VaporMistWolfEntity.this.isOrderedToSit()
                    || VaporMistWolfEntity.this.isSleeping() || !VaporMistWolfEntity.this.fetchedItem.isEmpty()
                    || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner == null || owner.getLastHurtMob() == null || owner.getLastHurtMob().isAlive()) {
                return false;
            }
            List<ItemEntity> items = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    ItemEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(14.0D), ItemEntity::isAlive);
            if (!items.isEmpty()) {
                targetLoot = items.get(0);
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return (targetLoot != null && targetLoot.isAlive()) || !VaporMistWolfEntity.this.fetchedItem.isEmpty();
        }

        @Override
        public void tick() {
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner == null) return;
            if (VaporMistWolfEntity.this.fetchedItem.isEmpty()) {
                if (targetLoot != null && targetLoot.isAlive()) {
                    VaporMistWolfEntity.this.getNavigation().moveTo(targetLoot, 1.28D);
                    if (VaporMistWolfEntity.this.distanceToSqr(targetLoot) < 2.6D) {
                        VaporMistWolfEntity.this.fetchedItem = targetLoot.getItem().copy();
                        targetLoot.discard();
                    }
                }
            } else {
                VaporMistWolfEntity.this.getNavigation().moveTo(owner, 1.25D);
                if (VaporMistWolfEntity.this.distanceToSqr(owner) < 4.5D) {
                    if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                        VaporMistWolfEntity.this.spawnAtLocation(sl, VaporMistWolfEntity.this.fetchedItem.copy(), 0.45F);
                    }
                    VaporMistWolfEntity.this.fetchedItem = ItemStack.EMPTY;
                    targetLoot = null;
                }
            }
        }
    }

    class BringGiftGoal extends Goal {
        private int timer = 0;
        private int cooldown = 1200;

        BringGiftGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            if (!VaporMistWolfEntity.this.isTame() || VaporMistWolfEntity.this.getFriendliness() < 170
                    || VaporMistWolfEntity.this.getIntelligence() < 11
                    || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isSleeping()
                    || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            return VaporMistWolfEntity.this.getOwner() != null && VaporMistWolfEntity.this.random.nextInt(300) == 0;
        }

        @Override
        public void start() {
            timer = 80;
            Vec3 roam = VaporMistWolfEntity.this.position().add(
                    (VaporMistWolfEntity.this.random.nextDouble() - 0.5D) * 10.0D,
                    0.0D,
                    (VaporMistWolfEntity.this.random.nextDouble() - 0.5D) * 10.0D);
            VaporMistWolfEntity.this.getNavigation().moveTo(roam.x, roam.y, roam.z, 1.15D);
        }

        @Override
        public boolean canContinueToUse() {
            return timer > 0 && VaporMistWolfEntity.this.getOwner() != null;
        }

        @Override
        public void tick() {
            timer--;
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner == null) return;
            if (timer == 35) {
                VaporMistWolfEntity.this.playSound(SoundEvents.GRAVEL_HIT, 0.65F, 1.15F);
            }
            if (timer <= 30) {
                VaporMistWolfEntity.this.getNavigation().moveTo(owner, 1.25D);
                if (VaporMistWolfEntity.this.distanceToSqr(owner) < 5.0D || timer == 1) {
                    if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                        ItemStack gift = rollAlpineGift();
                        VaporMistWolfEntity.this.spawnAtLocation(sl, gift, 0.50F);
                        sl.sendParticles(ParticleTypes.HEART, VaporMistWolfEntity.this.getX(),
                                VaporMistWolfEntity.this.getY() + 1.0D, VaporMistWolfEntity.this.getZ(),
                                3, 0.25D, 0.2D, 0.25D, 0.02D);
                    }
                    VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 24);
                    VaporMistWolfEntity.this.playSound(getWolfSoundVariant().ambientSound().value(), 0.9F, 1.25F);
                    cooldown = 3600;
                    timer = 0;
                }
            }
        }

        private ItemStack rollAlpineGift() {
            int roll = VaporMistWolfEntity.this.random.nextInt(6);
            return switch (roll) {
                case 0 -> new ItemStack(Items.BONE);
                case 1 -> new ItemStack(Items.RABBIT_HIDE);
                case 2 -> new ItemStack(Items.FEATHER, 1 + VaporMistWolfEntity.this.random.nextInt(2));
                case 3 -> new ItemStack(Items.MUTTON);
                case 4 -> BuiltInRegistries.ITEM.getOptional(ALPINE_MIST_BELL_ID)
                        .map(ItemStack::new)
                        .orElseGet(() -> new ItemStack(Items.STRING));
                default -> {
                    if (ModItems.WEAK_ESSENCE.isBound()) {
                        ItemStack ess = new ItemStack(ModItems.WEAK_ESSENCE.get());
                        EssenceItem.setEssenceType(ess, EssenceType.VAPOR);
                        yield ess;
                    }
                    yield new ItemStack(Items.BONE);
                }
            };
        }
    }

    class GuidingMistGoal extends Goal {
        GuidingMistGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!VaporMistWolfEntity.this.isTame() || VaporMistWolfEntity.this.getFriendliness() < 120
                    || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isSleeping()
                    || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner == null) return false;
            boolean lowHp = owner.getHealth() < owner.getMaxHealth() * 0.5F;
            boolean dark = VaporMistWolfEntity.this.level().getMaxLocalRawBrightness(owner.blockPosition()) < 5;
            return (lowHp || dark) && VaporMistWolfEntity.this.distanceToSqr(owner) < 144.0D;
        }

        @Override
        public void tick() {
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner == null) return;
            Vec3 ahead = owner.position().add(owner.getLookAngle().scale(3.2D));
            VaporMistWolfEntity.this.getNavigation().moveTo(ahead.x, ahead.y, ahead.z, 1.15D);
            if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl && VaporMistWolfEntity.this.tickCount % 12 == 0) {
                sl.sendParticles(ParticleTypes.END_ROD, VaporMistWolfEntity.this.getX(),
                        VaporMistWolfEntity.this.getY() + 1.0D, VaporMistWolfEntity.this.getZ(),
                        2, 0.2D, 0.2D, 0.2D, 0.01D);
                VaporMistWolfEntity.this.grantNearbyVaporVeil(sl, 160);
            }
        }
    }

    class DefensiveDistractionGoal extends Goal {
        private @Nullable LivingEntity threat;
        private int distractTimer = 0;
        private int cooldown = 0;

        DefensiveDistractionGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            if (VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isSleeping()
                    || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            LivingEntity owner = VaporMistWolfEntity.this.getOwner();
            if (owner != null && owner.getLastHurtByMob() != null && owner.getLastHurtByMob().isAlive()
                    && owner.tickCount - owner.getLastHurtByMobTimestamp() < 80
                    && VaporMistWolfEntity.this.getFriendliness() >= 100) {
                threat = owner.getLastHurtByMob();
                return threat != owner;
            }
            if (!VaporMistWolfEntity.this.isTame() && VaporMistWolfEntity.this.getWildFriendliness() > 110) {
                List<VaporMistWolfEntity> hurtPack = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                        VaporMistWolfEntity.class,
                        VaporMistWolfEntity.this.getBoundingBox().inflate(16.0D),
                        w -> w != VaporMistWolfEntity.this && w.getLastHurtByMob() != null && w.getLastHurtByMob().isAlive());
                if (!hurtPack.isEmpty()) {
                    threat = hurtPack.get(0).getLastHurtByMob();
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() {
            distractTimer = 28;
            if (threat != null) {
                VaporMistWolfEntity.this.performMistLeapToward(threat.position(), 0.55D, 0.45D);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return distractTimer > 0 && threat != null && threat.isAlive();
        }

        @Override
        public void tick() {
            distractTimer--;
            if (threat != null) {
                VaporMistWolfEntity.this.getLookControl().setLookAt(threat, 30.0F, 30.0F);
                if (distractTimer == 14 && VaporMistWolfEntity.this.distanceToSqr(threat) <= 16.0D
                        && VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                    sl.broadcastEntityEvent(VaporMistWolfEntity.this, EVENT_VAPOR_PUFF_BARK);
                    sl.sendParticles(ParticleTypes.CLOUD, threat.getX(), threat.getY() + 1.0D, threat.getZ(),
                            22, 0.5D, 0.4D, 0.5D, 0.06D);
                    threat.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                    threat.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 0));
                }
            }
        }

        @Override
        public void stop() {
            threat = null;
            cooldown = 120;
        }
    }

    class ThermalCleansingGoal extends Goal {
        private @Nullable LivingEntity targetAlly;
        private int cooldown = 0;

        ThermalCleansingGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            if (VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isSleeping()
                    || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            if (VaporMistWolfEntity.this.isTame() && VaporMistWolfEntity.this.getOwner() != null) {
                LivingEntity owner = VaporMistWolfEntity.this.getOwner();
                if (needsThermalCleanse(owner) && VaporMistWolfEntity.this.distanceToSqr(owner) <= 196.0D) {
                    targetAlly = owner;
                    return true;
                }
            }
            if (VaporMistWolfEntity.this.getWildFriendliness() >= 100 || VaporMistWolfEntity.this.isTame()) {
                List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                        VaporMistWolfEntity.class,
                        VaporMistWolfEntity.this.getBoundingBox().inflate(16.0D),
                        w -> w != VaporMistWolfEntity.this && needsThermalCleanse(w));
                if (!friends.isEmpty()) {
                    targetAlly = friends.get(0);
                    return true;
                }
            }
            return false;
        }

        private boolean needsThermalCleanse(LivingEntity entity) {
            return entity.getTicksFrozen() > 0
                    || entity.hasEffect(MobEffects.POISON)
                    || entity.hasEffect(MobEffects.WITHER)
                    || entity.hasEffect(MobEffects.SLOWNESS)
                    || entity.hasEffect(MobEffects.WEAKNESS);
        }

        @Override
        public boolean canContinueToUse() {
            return targetAlly != null && targetAlly.isAlive() && needsThermalCleanse(targetAlly);
        }

        @Override
        public void tick() {
            if (targetAlly == null) return;
            VaporMistWolfEntity.this.getNavigation().moveTo(targetAlly, 1.25D);
            if (VaporMistWolfEntity.this.distanceToSqr(targetAlly) <= 6.25D) {
                targetAlly.setTicksFrozen(0);
                targetAlly.removeEffect(MobEffects.POISON);
                targetAlly.removeEffect(MobEffects.WITHER);
                targetAlly.removeEffect(MobEffects.SLOWNESS);
                targetAlly.removeEffect(MobEffects.WEAKNESS);
                if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                    VaporMistWolfEntity.this.triggerHappyMistShake(sl, false);
                }
                targetAlly = null;
                cooldown = 120;
            }
        }
    }

    class CuriousItemInspectorGoal extends Goal {
        private @Nullable ItemEntity targetItem;
        private int inspectTimer = 0;

        CuriousItemInspectorGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isSleeping()
                    || VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isPlayingPackGame
                    || VaporMistWolfEntity.this.random.nextInt(90) != 0) {
                return false;
            }
            List<ItemEntity> items = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    ItemEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(10.0D), ItemEntity::isAlive);
            if (!items.isEmpty()) {
                targetItem = items.get(0);
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            inspectTimer = 50;
            if (targetItem != null) {
                VaporMistWolfEntity.this.getNavigation().moveTo(targetItem, 0.95D);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return inspectTimer > 0 && targetItem != null && targetItem.isAlive();
        }

        @Override
        public void tick() {
            inspectTimer--;
            if (targetItem != null && VaporMistWolfEntity.this.distanceToSqr(targetItem) < 4.0D) {
                VaporMistWolfEntity.this.getNavigation().stop();
                VaporMistWolfEntity.this.getLookControl().setLookAt(targetItem, 30.0F, 30.0F);
                if (inspectTimer % 20 == 0) {
                    VaporMistWolfEntity.this.playSound(SoundEvents.FOX_SNIFF, 0.7F, 0.95F);
                }
            }
        }
    }

    class DetectHiddenTargetGoal extends Goal {
        private @Nullable LivingEntity detectedTarget;

        DetectHiddenTargetGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!VaporMistWolfEntity.this.isTame() || VaporMistWolfEntity.this.isSleeping()
                    || VaporMistWolfEntity.this.tickCount % 10 != 0 || VaporMistWolfEntity.this.isPlayingPackGame) {
                return false;
            }
            if (!(VaporMistWolfEntity.this.getOwner() instanceof Player owner)) {
                return false;
            }
            for (Monster m : VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    Monster.class, VaporMistWolfEntity.this.getBoundingBox().inflate(16.0D))) {
                if (!(owner.hasLineOfSight(m) && !m.isInvisible())) {
                    detectedTarget = m;
                    VaporMistWolfEntity.this.setDetectingTargetId(m.getId());
                    return true;
                }
            }
            VaporMistWolfEntity.this.setDetectingTargetId(-1);
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return detectedTarget != null && detectedTarget.isAlive()
                    && VaporMistWolfEntity.this.distanceToSqr(detectedTarget) < 400.0D;
        }

        @Override
        public void tick() {
            if (detectedTarget != null) {
                VaporMistWolfEntity.this.getLookControl().setLookAt(detectedTarget, 30.0F, 30.0F);
            }
        }

        @Override
        public void stop() {
            detectedTarget = null;
            VaporMistWolfEntity.this.setDetectingTargetId(-1);
        }
    }

    // --- Pack Play Games ---

    class MirrorMatchGoal extends Goal {
        private @Nullable VaporMistWolfEntity partner;
        private int timer = 0;

        MirrorMatchGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("mirror_match");
            if (!forced) {
                if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isPlayingPackGame
                        || VaporMistWolfEntity.this.getWildFriendliness() < 75
                        || VaporMistWolfEntity.this.random.nextInt(180) != 0) {
                    return false;
                }
            }
            List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class,
                    VaporMistWolfEntity.this.getBoundingBox().inflate(12.0D),
                    w -> w != VaporMistWolfEntity.this && w.isAlive() && !w.isAngry() && !w.isSleeping() && !w.isPlayingPackGame);
            if (!friends.isEmpty()) {
                partner = friends.get(0);
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            timer = 120;
            VaporMistWolfEntity.this.isPlayingPackGame = true;
            if (partner != null) {
                partner.isPlayingPackGame = true;
                partner.forcedPackGame = "";
            }
        }

        @Override
        public boolean canContinueToUse() {
            return timer > 0 && partner != null && partner.isAlive() && !VaporMistWolfEntity.this.isAngry();
        }

        @Override
        public void tick() {
            timer--;
            if (partner == null) return;
            VaporMistWolfEntity.this.getLookControl().setLookAt(partner, 30.0F, 30.0F);
            partner.getLookControl().setLookAt(VaporMistWolfEntity.this, 30.0F, 30.0F);

            if (VaporMistWolfEntity.this.distanceToSqr(partner) > 9.0D) {
                VaporMistWolfEntity.this.getNavigation().moveTo(partner, 1.0D);
            } else {
                VaporMistWolfEntity.this.getNavigation().stop();
                partner.getNavigation().stop();
                if (timer == 95 || timer == 45) {
                    VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 22);
                    partner.startSocialPose(POSE_PLAY_BOW, 22);
                    VaporMistWolfEntity.this.playSound(getWolfSoundVariant().pantSound().value(), 0.75F, 1.25F);
                } else if (timer == 68) {
                    VaporMistWolfEntity.this.startSocialPose(POSE_ROLLOVER, ROLLOVER_DURATION_TICKS);
                    partner.startSocialPose(POSE_ROLLOVER, ROLLOVER_DURATION_TICKS);
                }
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            VaporMistWolfEntity.this.clearSocialPose();
            if (partner != null) {
                partner.isPlayingPackGame = false;
                partner.clearSocialPose();
            }
            partner = null;
        }
    }

    class BoneTossGameGoal extends Goal {
        private @Nullable ItemEntity gameBone;
        private int timer = 0;

        BoneTossGameGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("hot_potato");
            if (!forced) {
                if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isPlayingPackGame
                        || VaporMistWolfEntity.this.getPlayfulness() < 12
                        || VaporMistWolfEntity.this.random.nextInt(240) != 0) {
                    return false;
                }
            }
            List<ItemEntity> items = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    ItemEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(10.0D),
                    i -> i.getItem().is(Items.BONE) || i.getItem().is(Items.STICK));
            if (!items.isEmpty()) {
                gameBone = items.get(0);
                return true;
            }
            if (forced && VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                gameBone = new ItemEntity(sl, VaporMistWolfEntity.this.getX(), VaporMistWolfEntity.this.getY() + 0.5D,
                        VaporMistWolfEntity.this.getZ(), new ItemStack(Items.BONE));
                sl.addFreshEntity(gameBone);
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            timer = 140;
            VaporMistWolfEntity.this.isPlayingPackGame = true;
        }

        @Override
        public boolean canContinueToUse() {
            return timer > 0 && gameBone != null && gameBone.isAlive();
        }

        @Override
        public void tick() {
            timer--;
            if (gameBone == null) return;
            VaporMistWolfEntity.this.getNavigation().moveTo(gameBone, 1.25D);
            if (VaporMistWolfEntity.this.distanceToSqr(gameBone) < 2.5D && gameBone.onGround()) {
                List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                        VaporMistWolfEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(12.0D),
                        w -> w != VaporMistWolfEntity.this && w.isAlive());
                Vec3 dir = friends.isEmpty()
                        ? new Vec3((VaporMistWolfEntity.this.random.nextDouble() - 0.5D) * 0.4D, 0.45D,
                                (VaporMistWolfEntity.this.random.nextDouble() - 0.5D) * 0.4D)
                        : friends.get(0).position().subtract(VaporMistWolfEntity.this.position()).normalize().scale(0.38D).add(0.0D, 0.44D, 0.0D);
                gameBone.setDeltaMovement(dir);
                gameBone.hurtMarked = true;
                VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 16);
                VaporMistWolfEntity.this.playSound(getWolfSoundVariant().ambientSound().value(), 0.75F, 1.35F);
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            gameBone = null;
        }
    }

    class MistTagGoal extends Goal {
        MistTagGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("mist_tag")
                    || VaporMistWolfEntity.this.forcedPackGame.equals("blink_tag");
            if (!forced) {
                if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.tagCooldown > 0
                        || VaporMistWolfEntity.this.isPlayingPackGame) {
                    return false;
                }
                if (VaporMistWolfEntity.this.tagTarget != null && VaporMistWolfEntity.this.tagTarget.isAlive()) {
                    return true;
                }
                if (VaporMistWolfEntity.this.getWildFriendliness() < 70 || VaporMistWolfEntity.this.random.nextInt(180) != 0) {
                    return false;
                }
            }
            List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(16.0D),
                    w -> w != VaporMistWolfEntity.this && w.isAlive() && !w.isAngry() && !w.isSleeping() && !w.isOrderedToSit());
            if (!friends.isEmpty()) {
                VaporMistWolfEntity.this.tagTarget = friends.get(VaporMistWolfEntity.this.random.nextInt(friends.size()));
                VaporMistWolfEntity.this.tagTimer = 180;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return VaporMistWolfEntity.this.tagTarget != null && VaporMistWolfEntity.this.tagTarget.isAlive()
                    && VaporMistWolfEntity.this.tagTimer > 0 && !VaporMistWolfEntity.this.isAngry();
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            VaporMistWolfEntity.this.isPlayingPackGame = true;
            VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 16);
        }

        @Override
        public void tick() {
            VaporMistWolfEntity.this.tagTimer--;
            LivingEntity target = VaporMistWolfEntity.this.tagTarget;
            if (target == null) return;
            VaporMistWolfEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            VaporMistWolfEntity.this.getNavigation().moveTo(target, 1.32D);

            if (VaporMistWolfEntity.this.mistBoundCooldown <= 0 && VaporMistWolfEntity.this.onGround()
                    && VaporMistWolfEntity.this.distanceToSqr(target) > 16.0D) {
                VaporMistWolfEntity.this.performMistLeapToward(target.position(), 0.48D, 0.42D);
            }

            if (VaporMistWolfEntity.this.distanceToSqr(target) < 3.6D) {
                VaporMistWolfEntity.this.playSound(getWolfSoundVariant().pantSound().value(), 0.85F, 1.35F);
                if (target instanceof VaporMistWolfEntity friend) {
                    friend.tagTarget = VaporMistWolfEntity.this;
                    friend.tagTimer = 180;
                    friend.tagCooldown = 30;
                    VaporMistWolfEntity.this.performMistLeapToward(
                            VaporMistWolfEntity.this.position().subtract(friend.position().subtract(VaporMistWolfEntity.this.position())),
                            0.48D, 0.42D);
                }
                VaporMistWolfEntity.this.tagTarget = null;
                VaporMistWolfEntity.this.tagCooldown = 80;
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            VaporMistWolfEntity.this.tagTarget = null;
        }
    }

    class HideAndSeekGoal extends Goal {
        HideAndSeekGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("hide_and_seek");
            if (!forced) {
                if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isHider
                        || VaporMistWolfEntity.this.isPlayingPackGame) {
                    return false;
                }
                if (VaporMistWolfEntity.this.isSeeker) return true;
                if (VaporMistWolfEntity.this.getWildFriendliness() < 90
                        || VaporMistWolfEntity.this.getIntelligence() < 9
                        || VaporMistWolfEntity.this.random.nextInt(260) != 0) {
                    return false;
                }
            }
            List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(18.0D),
                    w -> w != VaporMistWolfEntity.this && w.isAlive() && !w.isAngry() && !w.isSleeping()
                            && !w.isSeeker && !w.isHider && !w.isPlayingPackGame);
            if (!friends.isEmpty()) {
                VaporMistWolfEntity.this.isSeeker = true;
                VaporMistWolfEntity.this.hideSeekTimer = 260;
                VaporMistWolfEntity.this.seekTarget = friends.get(0);
                for (VaporMistWolfEntity w : friends) {
                    w.isHider = true;
                    w.hideSeekTimer = 260;
                    w.forcedPackGame = "";
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return VaporMistWolfEntity.this.isSeeker && VaporMistWolfEntity.this.hideSeekTimer > 0
                    && VaporMistWolfEntity.this.seekTarget != null && VaporMistWolfEntity.this.seekTarget.isAlive();
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            VaporMistWolfEntity.this.isPlayingPackGame = true;
        }

        @Override
        public void tick() {
            VaporMistWolfEntity.this.hideSeekTimer--;
            VaporMistWolfEntity target = VaporMistWolfEntity.this.seekTarget;
            if (target == null) return;
            if (VaporMistWolfEntity.this.hideSeekTimer > 190) {
                VaporMistWolfEntity.this.getNavigation().stop();
                VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 10);
            } else {
                VaporMistWolfEntity.this.getNavigation().moveTo(target, 1.15D);
                if (VaporMistWolfEntity.this.distanceToSqr(target) < 5.0D) {
                    VaporMistWolfEntity.this.playSound(getWolfSoundVariant().ambientSound().value(), 1.0F, 1.3F);
                    target.isHider = false;
                    VaporMistWolfEntity.this.isSeeker = false;
                    VaporMistWolfEntity.this.setIntelligence(VaporMistWolfEntity.this.getIntelligence() + 1);
                }
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isSeeker = false;
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            VaporMistWolfEntity.this.seekTarget = null;
        }
    }

    class HideAndSeekHiderGoal extends Goal {
        private @Nullable Vec3 hidingSpot;

        HideAndSeekHiderGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return VaporMistWolfEntity.this.isHider && VaporMistWolfEntity.this.hideSeekTimer > 0;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.isPlayingPackGame = true;
            VaporMistWolfEntity.this.entityData.set(DATA_MIST_CAMOUFLAGED, true);
            for (int i = 0; i < 12; i++) {
                Vec3 cand = VaporMistWolfEntity.this.position().add(
                        (VaporMistWolfEntity.this.random.nextDouble() - 0.5D) * 18.0D,
                        0.0D,
                        (VaporMistWolfEntity.this.random.nextDouble() - 0.5D) * 18.0D);
                HitResult hit = VaporMistWolfEntity.this.level().clip(new ClipContext(
                        VaporMistWolfEntity.this.getEyePosition(), cand.add(0.0D, 0.8D, 0.0D),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, VaporMistWolfEntity.this));
                if (hit.getType() != HitResult.Type.MISS) {
                    hidingSpot = cand;
                    break;
                }
            }
            if (hidingSpot != null) {
                VaporMistWolfEntity.this.getNavigation().moveTo(hidingSpot.x, hidingSpot.y, hidingSpot.z, 1.28D);
            }
        }

        @Override
        public void tick() {
            VaporMistWolfEntity.this.hideSeekTimer--;
            if (VaporMistWolfEntity.this.hideSeekTimer <= 0) {
                VaporMistWolfEntity.this.isHider = false;
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isHider = false;
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            hidingSpot = null;
        }
    }

    class CragKingOfTheHillGoal extends Goal {
        private @Nullable BlockPos peakPos;
        private int timer = 0;

        CragKingOfTheHillGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("king_of_the_hill");
            if (!forced) {
                if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isPlayingPackGame
                        || VaporMistWolfEntity.this.getWildFriendliness() < 80
                        || VaporMistWolfEntity.this.random.nextInt(260) != 0) {
                    return false;
                }
            }
            BlockPos best = null;
            int maxY = VaporMistWolfEntity.this.getBlockY();
            for (BlockPos pos : BlockPos.betweenClosed(
                    VaporMistWolfEntity.this.blockPosition().offset(-8, 0, -8),
                    VaporMistWolfEntity.this.blockPosition().offset(8, 5, 8))) {
                if (pos.getY() > maxY
                        && VaporMistWolfEntity.this.level().getBlockState(pos).blocksMotion()
                        && VaporMistWolfEntity.this.level().getBlockState(pos.above()).isAir()) {
                    maxY = pos.getY();
                    best = pos.above().immutable();
                }
            }
            if (best != null) {
                peakPos = best;
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            timer = 150;
            VaporMistWolfEntity.this.isPlayingPackGame = true;
        }

        @Override
        public boolean canContinueToUse() {
            return timer > 0 && peakPos != null && !VaporMistWolfEntity.this.isAngry();
        }

        @Override
        public void tick() {
            timer--;
            if (peakPos == null) return;
            if (VaporMistWolfEntity.this.distanceToSqr(Vec3.atBottomCenterOf(peakPos)) > 2.5D) {
                VaporMistWolfEntity.this.getNavigation().moveTo(peakPos.getX() + 0.5D, peakPos.getY(), peakPos.getZ() + 0.5D, 1.25D);
            } else {
                for (VaporMistWolfEntity rival : VaporMistWolfEntity.this.level().getEntitiesOfClass(
                        VaporMistWolfEntity.class, new AABB(peakPos).inflate(1.6D), w -> w != VaporMistWolfEntity.this)) {
                    Vec3 push = rival.position().subtract(VaporMistWolfEntity.this.position()).normalize().scale(0.45D);
                    rival.push(push.x, 0.25D, push.z);
                    VaporMistWolfEntity.this.playSound(getWolfSoundVariant().pantSound().value(), 0.7F, 1.3F);
                }
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            peakPos = null;
        }
    }

    class MistLeapfrogGoal extends Goal {
        private @Nullable VaporMistWolfEntity partner;

        MistLeapfrogGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("leapfrog");
            if (!forced) {
                if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isPlayingPackGame
                        || VaporMistWolfEntity.this.mistBoundCooldown > 0
                        || VaporMistWolfEntity.this.getPlayfulness() < 12
                        || VaporMistWolfEntity.this.random.nextInt(220) != 0) {
                    return false;
                }
            }
            List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(12.0D),
                    w -> w != VaporMistWolfEntity.this && w.isAlive() && (forced || w.isSleeping() || w.isInSittingPose()));
            if (!friends.isEmpty()) {
                partner = friends.get(0);
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            if (partner != null) {
                Vec3 dir = partner.position().subtract(VaporMistWolfEntity.this.position());
                Vec3 beyond = partner.position().add(dir.lengthSqr() > 1.0E-4D ? dir.normalize().scale(2.2D) : new Vec3(2.0D, 0.0D, 0.0D));
                VaporMistWolfEntity.this.performMistLeapToward(beyond, 0.58D, 0.56D);
                VaporMistWolfEntity.this.playSound(getWolfSoundVariant().pantSound().value(), 0.8F, 1.4F);
            }
        }
    }

    class AmbushPracticeGoal extends Goal {
        private @Nullable VaporMistWolfEntity targetFriend;
        private int timer = 0;

        AmbushPracticeGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("ambush");
            if (!forced) {
                if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                        || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isPlayingPackGame
                        || VaporMistWolfEntity.this.getPlayfulness() < 14
                        || VaporMistWolfEntity.this.random.nextInt(240) != 0) {
                    return false;
                }
            }
            List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(14.0D),
                    w -> w != VaporMistWolfEntity.this && w.isAlive() && !w.isPlayingPackGame
                            && (forced || w.isSleeping() || w.isInSittingPose()));
            if (!friends.isEmpty()) {
                targetFriend = friends.get(0);
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            VaporMistWolfEntity.this.isPlayingPackGame = true;
            VaporMistWolfEntity.this.isPlayStalking = true;
            VaporMistWolfEntity.this.entityData.set(DATA_MIST_CAMOUFLAGED, true);
            timer = 80;
        }

        @Override
        public boolean canContinueToUse() {
            return timer > 0 && targetFriend != null && targetFriend.isAlive();
        }

        @Override
        public void tick() {
            timer--;
            if (targetFriend == null) return;
            VaporMistWolfEntity.this.getLookControl().setLookAt(targetFriend, 30.0F, 30.0F);
            if (VaporMistWolfEntity.this.distanceToSqr(targetFriend) > 9.0D) {
                VaporMistWolfEntity.this.getNavigation().moveTo(targetFriend, 0.85D);
            } else {
                VaporMistWolfEntity.this.startSocialPose(POSE_PLAY_BOW, 16);
                VaporMistWolfEntity.this.performMistLeapToward(targetFriend.position(), 0.45D, 0.40D);
                VaporMistWolfEntity.this.playSound(getWolfSoundVariant().ambientSound().value(), 0.9F, 1.35F);
                targetFriend.setSleeping(false);
                targetFriend.performMistLeapToward(
                        targetFriend.position().add((targetFriend.random.nextDouble() - 0.5D) * 4.0D, 0.0D,
                                (targetFriend.random.nextDouble() - 0.5D) * 4.0D),
                        0.38D, 0.36D);
                timer = 0;
            }
        }

        @Override
        public void stop() {
            VaporMistWolfEntity.this.isPlayingPackGame = false;
            VaporMistWolfEntity.this.isPlayStalking = false;
            targetFriend = null;
        }
    }

    class PackSharingGoal extends Goal {
        private @Nullable VaporMistWolfEntity hurtFriend;
        private int cooldown = 0;

        PackSharingGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.isSleeping()
                    || VaporMistWolfEntity.this.isOrderedToSit() || VaporMistWolfEntity.this.isPlayingPackGame
                    || VaporMistWolfEntity.this.getHealth() < VaporMistWolfEntity.this.getMaxHealth() * 0.8F) {
                return false;
            }
            List<VaporMistWolfEntity> hurtPack = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(16.0D),
                    w -> w != VaporMistWolfEntity.this && w.isAlive() && w.getHealth() < w.getMaxHealth() * 0.7F);
            if (!hurtPack.isEmpty()) {
                hurtFriend = hurtPack.get(0);
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return hurtFriend != null && hurtFriend.isAlive() && hurtFriend.getHealth() < hurtFriend.getMaxHealth() * 0.8F;
        }

        @Override
        public void tick() {
            if (hurtFriend == null) return;
            VaporMistWolfEntity.this.getNavigation().moveTo(hurtFriend, 1.1D);
            if (VaporMistWolfEntity.this.distanceToSqr(hurtFriend) <= 4.5D) {
                hurtFriend.heal(5.0F);
                hurtFriend.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
                if (VaporMistWolfEntity.this.level() instanceof ServerLevel sl) {
                    VaporMistWolfEntity.this.triggerHappyMistShake(sl, false);
                }
                hurtFriend = null;
                cooldown = 300;
            }
        }
    }

    class NightGatheringGoal extends Goal {
        private @Nullable BlockPos gatheringCenter;

        NightGatheringGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            boolean forced = VaporMistWolfEntity.this.forcedPackGame.equals("night_gathering");
            if (!forced) {
                if (VaporMistWolfEntity.this.isTame() || VaporMistWolfEntity.this.isAngry()
                        || VaporMistWolfEntity.this.isSleeping() || VaporMistWolfEntity.this.isPlayingPackGame) {
                    return false;
                }
                boolean isNight = !VaporMistWolfEntity.this.level().dimensionType().hasFixedTime()
                        && (VaporMistWolfEntity.this.level().getDayTime() % 24000L >= 13000L);
                if (!isNight || VaporMistWolfEntity.this.random.nextInt(140) != 0) {
                    return false;
                }
            }

            List<VaporMistWolfEntity> friends = VaporMistWolfEntity.this.level().getEntitiesOfClass(
                    VaporMistWolfEntity.class, VaporMistWolfEntity.this.getBoundingBox().inflate(28.0D),
                    w -> !w.isTame() && w.isAlive() && !w.isAngry());
            if (friends.size() <= 1 && !forced) {
                return false;
            }
            int avgX = VaporMistWolfEntity.this.getBlockX();
            int avgY = VaporMistWolfEntity.this.getBlockY();
            int avgZ = VaporMistWolfEntity.this.getBlockZ();
            for (VaporMistWolfEntity w : friends) {
                if (w != VaporMistWolfEntity.this) {
                    avgX += w.getBlockX();
                    avgY += w.getBlockY();
                    avgZ += w.getBlockZ();
                }
            }
            int count = Math.max(1, friends.size());
            gatheringCenter = new BlockPos(avgX / count, avgY / count, avgZ / count);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (VaporMistWolfEntity.this.isAngry() || VaporMistWolfEntity.this.getTarget() != null) {
                return false;
            }
            long time = VaporMistWolfEntity.this.level().getDayTime() % 24000L;
            return !VaporMistWolfEntity.this.isTame() && !VaporMistWolfEntity.this.isSleeping()
                    && time >= 13000L && time <= 22800L;
        }

        @Override
        public void start() {
            VaporMistWolfEntity.this.forcedPackGame = "";
            VaporMistWolfEntity.this.setInSittingPose(false);
        }

        @Override
        public void tick() {
            if (gatheringCenter == null) return;
            if (VaporMistWolfEntity.this.distanceToSqr(Vec3.atBottomCenterOf(gatheringCenter)) > 36.0D) {
                VaporMistWolfEntity.this.setInSittingPose(false);
                VaporMistWolfEntity.this.getNavigation().moveTo(
                        gatheringCenter.getX() + 0.5D, gatheringCenter.getY(), gatheringCenter.getZ() + 0.5D, 0.85D);
            } else {
                VaporMistWolfEntity.this.getNavigation().stop();
                VaporMistWolfEntity.this.setInSittingPose(true);
            }
        }

        @Override
        public void stop() {
            if (!VaporMistWolfEntity.this.isOrderedToSit()) {
                VaporMistWolfEntity.this.setInSittingPose(false);
            }
            gatheringCenter = null;
        }
    }
}
