package ddraig.net.entropica.entity.cloud_plume_jackalope;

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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Biome #18 (2.18 Aura-Glazed Peak) Fauna — Cloud-Plume Jackalope (entropica:cloud_plume_jackalope).
 * Nimble, wind-blessed alpine jackalope with branched pearlescent antlers and downy cloud-plumes:
 * - Sure-footed on sheer Blue Ice, Mirage Ice, Zephyr Ice, and Cloud-Bank shelves with full fall & freeze immunity.
 * - Performs buoyant Cloud Leaps across mountain gaps and steep glacier ledges.
 * - Peacefully sheds an Aura-Glazed Pinion and blesses the feeder with Aura Crest when fed Aura-Drift Sedge or a Golden Carrot.
 */
public class CloudPlumeJackalopeEntity extends Animal {

    public static final int PINION_SHED_COOLDOWN_TICKS = 1200; // 60s
    public static final int CLOUD_LEAP_DURATION_TICKS = 24;    // 1.2s
    public static final int ALERT_SNIFF_DURATION_TICKS = 36;   // 1.8s
    public static final int SHED_PINION_DURATION_TICKS = 24;   // 1.2s
    public static final int DEATH_ANIM_DURATION_TICKS = 16;    // 0.8s

    public static final byte EVENT_CLOUD_LEAP = 71;
    public static final byte EVENT_ALERT_SNIFF = 72;
    public static final byte EVENT_SHED_PINION = 73;

    private static final ResourceLocation AURA_DRIFT_SEDGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aura_drift_sedge");
    private static final ResourceLocation AURA_GLAZED_PINION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aura_glazed_pinion");
    private static final ResourceLocation AURA_CREST_EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aura_crest");
    private static final ResourceLocation MIRAGE_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_ice");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    private static final ResourceLocation CLOUD_BANK_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_bank_block");
    private static final ResourceLocation ZEPHYR_GLASS_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_glass_grass");

    private static final EntityDataAccessor<Boolean> DATA_SPRINT_BOUNDING =
            SynchedEntityData.defineId(CloudPlumeJackalopeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_PINION_SHED_COOLDOWN =
            SynchedEntityData.defineId(CloudPlumeJackalopeEntity.class, EntityDataSerializers.INT);

    // All 7 Blockbench AnimationStates
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState sprintBoundAnimationState = new AnimationState();
    public final AnimationState cloudLeapAnimationState = new AnimationState();
    public final AnimationState alertSniffAnimationState = new AnimationState();
    public final AnimationState shedPinionAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private int cloudLeapCooldown = 40;
    private int alertSniffCooldown = 160;
    private int serverActionLockTicks = 0;

    public CloudPlumeJackalopeEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.JUMP_STRENGTH, 0.62D)
                .add(Attributes.SAFE_FALL_DISTANCE, 32.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPRINT_BOUNDING, false);
        builder.define(DATA_PINION_SHED_COOLDOWN, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new JackalopePanicBoundGoal(this, 1.45D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.10D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25D, this::isFood, false));
        this.goalSelector.addGoal(4, new JackalopeAvoidMonsterGoal(this, Monster.class, 9.0F, 1.15D, 1.45D));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.15D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.05D, 0.002F));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public boolean isSprintBounding() {
        return this.entityData.get(DATA_SPRINT_BOUNDING);
    }

    public void setSprintBounding(boolean bounding) {
        this.entityData.set(DATA_SPRINT_BOUNDING, bounding);
    }

    public int getPinionShedCooldown() {
        return this.entityData.get(DATA_PINION_SHED_COOLDOWN);
    }

    public void setPinionShedCooldown(int ticks) {
        this.entityData.set(DATA_PINION_SHED_COOLDOWN, Math.max(0, ticks));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("PinionShedCooldown", Codec.INT, this.getPinionShedCooldown());
        output.store("CloudLeapCooldown", Codec.INT, this.cloudLeapCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setPinionShedCooldown(input.read("PinionShedCooldown", Codec.INT).orElse(0));
        this.cloudLeapCooldown = Math.max(0, input.read("CloudLeapCooldown", Codec.INT).orElse(40));
    }

    // --- Tempting, Breeding & Peaceful Pinion Shedding ---

    public static boolean isAuraDriftSedge(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(AURA_DRIFT_SEDGE_ID)
                .map(stack::is)
                .orElse(false);
    }

    public static boolean isPinionGiftFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.GOLDEN_CARROT) || isAuraDriftSedge(stack));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(Items.GOLDEN_CARROT)
                || stack.is(Items.CARROT)
                || stack.is(Items.DANDELION)
                || isAuraDriftSedge(stack);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isAlive() && !this.isBaby() && isPinionGiftFood(stack) && this.getPinionShedCooldown() <= 0) {
            boolean willEnterLoveViaSuper = this.getAge() == 0 && this.canFallInLove();
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.setPinionShedCooldown(PINION_SHED_COOLDOWN_TICKS);
                this.serverActionLockTicks = SHED_PINION_DURATION_TICKS;
                serverLevel.broadcastEntityEvent(this, EVENT_SHED_PINION);
                this.heal(4.0F);

                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.45D,
                        this.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.NEUTRAL,
                        0.95F,
                        1.25F
                );
                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.45D,
                        this.getZ(),
                        SoundEvents.RABBIT_AMBIENT,
                        SoundSource.NEUTRAL,
                        0.90F,
                        1.15F
                );

                serverLevel.sendParticles(
                        ParticleTypes.HEART,
                        this.getX(),
                        this.getY() + 0.75D,
                        this.getZ(),
                        5,
                        0.35D,
                        0.25D,
                        0.35D,
                        0.02D
                );
                serverLevel.sendParticles(
                        ParticleTypes.CLOUD,
                        this.getX(),
                        this.getY() + 0.55D,
                        this.getZ(),
                        10,
                        0.38D,
                        0.22D,
                        0.38D,
                        0.03D
                );

                Optional<Item> pinionOpt = BuiltInRegistries.ITEM.getOptional(AURA_GLAZED_PINION_ID);
                pinionOpt.ifPresent(pinion ->
                        this.spawnAtLocation(serverLevel, new ItemStack(pinion, 1), 0.45F));

                BuiltInRegistries.MOB_EFFECT.getOptional(AURA_CREST_EFFECT_ID)
                        .map(BuiltInRegistries.MOB_EFFECT::wrapAsHolder)
                        .ifPresent((Holder<MobEffect> holder) ->
                                player.addEffect(new MobEffectInstance(holder, 600, 0), this));

                if (willEnterLoveViaSuper) {
                    return super.mobInteract(player, hand);
                }

                stack.consume(1, player);
                this.playEatingSound();
                return InteractionResult.SUCCESS_SERVER;
            }
            if (willEnterLoveViaSuper) {
                return super.mobInteract(player, hand);
            }
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return new CloudPlumeJackalopeEntity((EntityType<? extends Animal>) this.getType(), level);
    }

    // --- Immunities & Alpine Mountain Physics ---

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_FREEZING)
                || source.is(DamageTypes.FREEZE)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        if (fallDistance > 2.5D) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.CLOUD,
                        this.getX(),
                        this.getY() + 0.10D,
                        this.getZ(),
                        8,
                        0.32D,
                        0.08D,
                        0.32D,
                        0.025D
                );
            } else if (this.level().isClientSide()) {
                for (int i = 0; i < 6; i++) {
                    this.level().addParticle(
                            ParticleTypes.CLOUD,
                            this.getX() + (this.random.nextDouble() - 0.5D) * 0.55D,
                            this.getY() + 0.10D,
                            this.getZ() + (this.random.nextDouble() - 0.5D) * 0.55D,
                            0.0D,
                            0.015D,
                            0.0D
                    );
                }
            }
        }
        this.resetFallDistance();
        return false;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.SNOW)
                || state.getBlock() instanceof SnowLayerBlock
                || CLOUD_BANK_BLOCK_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    protected float getBlockSpeedFactor() {
        return Math.max(1.0F, super.getBlockSpeedFactor());
    }

    private boolean isStandingOnSlipperyIce() {
        if (!this.onGround()) {
            return false;
        }
        BlockPos belowPos = this.getBlockPosBelowThatAffectsMyMovement();
        BlockState below = this.level().getBlockState(belowPos);
        return below.is(BlockTags.ICE) || below.getBlock().getFriction() > 0.80F;
    }

    @Override
    public void travel(Vec3 travelVector) {
        boolean onIce = this.isEffectiveAi() && this.isStandingOnSlipperyIce();
        super.travel(travelVector);

        // Sure-footed mountain paws: prevent uncontrollable ice sliding on sheer glacier crags
        if (onIce && this.onGround()) {
            Vec3 vel = this.getDeltaMovement();
            boolean activelyMoving = Math.abs(travelVector.z) > 0.001D || Math.abs(travelVector.x) > 0.001D;
            if (!activelyMoving) {
                this.setDeltaMovement(vel.x * 0.54D, vel.y, vel.z * 0.54D);
            } else {
                float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
                double fwdX = -Mth.sin(yawRad);
                double fwdZ = Mth.cos(yawRad);
                double forwardProj = vel.x * fwdX + vel.z * fwdZ;
                double latX = vel.x - forwardProj * fwdX;
                double latZ = vel.z - forwardProj * fwdZ;
                double maxSpeed = this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (this.isSprintBounding() ? 1.45D : 1.15D);
                double clampedFwd = Mth.clamp(forwardProj, -maxSpeed, maxSpeed);
                this.setDeltaMovement(
                        clampedFwd * fwdX + latX * 0.35D,
                        vel.y,
                        clampedFwd * fwdZ + latZ * 0.35D
                );
            }
        }
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        if (!this.level().isClientSide()
                && this.level() instanceof ServerLevel serverLevel
                && this.cloudLeapCooldown <= 0
                && this.isAlive()) {
            this.triggerCloudLeapEffects(serverLevel, 0.14D, 0.28D);
        }
    }

    private void triggerCloudLeapEffects(ServerLevel serverLevel, double extraUpward, double forwardBoost) {
        this.cloudLeapCooldown = 70 + this.random.nextInt(50);
        this.serverActionLockTicks = CLOUD_LEAP_DURATION_TICKS;

        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        double fwdX = -Mth.sin(yawRad) * forwardBoost;
        double fwdZ = Mth.cos(yawRad) * forwardBoost;
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(cur.x + fwdX, Math.max(cur.y + extraUpward, 0.56D), cur.z + fwdZ);
        this.hasImpulse = true;

        serverLevel.broadcastEntityEvent(this, EVENT_CLOUD_LEAP);

        serverLevel.sendParticles(
                ParticleTypes.CLOUD,
                this.getX(),
                this.getY() + 0.08D,
                this.getZ(),
                6,
                0.28D,
                0.08D,
                0.28D,
                0.03D
        );
        serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                this.getX(),
                this.getY() + 0.12D,
                this.getZ(),
                2,
                0.22D,
                0.10D,
                0.22D,
                0.02D
        );

        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.25D,
                this.getZ(),
                SoundEvents.BREEZE_JUMP,
                SoundSource.NEUTRAL,
                0.55F,
                1.35F
        );
        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.25D,
                this.getZ(),
                SoundEvents.RABBIT_JUMP,
                SoundSource.NEUTRAL,
                0.75F,
                1.15F
        );
    }

    private void tryPerformGapOrLedgeCloudLeap(ServerLevel serverLevel) {
        if (!this.onGround() || this.cloudLeapCooldown > 0 || this.isInWater() || this.getNavigation().isDone()) {
            return;
        }
        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        double dirX = -Mth.sin(yawRad);
        double dirZ = Mth.cos(yawRad);
        BlockPos base = this.blockPosition();
        BlockPos ahead1 = BlockPos.containing(this.getX() + dirX * 1.25D, this.getY(), this.getZ() + dirZ * 1.25D);

        // Case 1: Steep 1.5-2.0 block mountain ledge directly ahead with clear headroom above it
        if (this.horizontalCollision
                || (serverLevel.getBlockState(ahead1).blocksMotion()
                && serverLevel.getBlockState(ahead1.above()).blocksMotion()
                && !serverLevel.getBlockState(ahead1.above(2)).blocksMotion()
                && !serverLevel.getBlockState(base.above(2)).blocksMotion())) {
            this.jumpFromGround();
            if (this.cloudLeapCooldown <= 0) {
                this.triggerCloudLeapEffects(serverLevel, 0.18D, 0.30D);
            }
            return;
        }

        // Case 2: Narrow mountain gap (1-2 blocks wide) with solid footing 2.5-3.5 blocks ahead
        if (!serverLevel.getBlockState(ahead1).blocksMotion()
                && !serverLevel.getBlockState(ahead1.below()).blocksMotion()
                && !serverLevel.getBlockState(ahead1.below(2)).blocksMotion()) {
            for (double dist = 2.4D; dist <= 3.6D; dist += 0.6D) {
                BlockPos landingCheck = BlockPos.containing(this.getX() + dirX * dist, this.getY(), this.getZ() + dirZ * dist);
                if (!serverLevel.getBlockState(landingCheck).blocksMotion()
                        && (serverLevel.getBlockState(landingCheck.below()).blocksMotion()
                        || serverLevel.getBlockState(landingCheck.below(2)).blocksMotion())) {
                    this.triggerCloudLeapEffects(serverLevel, 0.58D, 0.42D);
                    return;
                }
            }
        }
    }

    // --- Spawn Rules & Summit Walk Preferences ---

    private static boolean isThinSummitCover(BlockState state) {
        if (state.is(Blocks.SNOW) || state.getBlock() instanceof SnowLayerBlock) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return AURA_DRIFT_SEDGE_ID.equals(key) || ZEPHYR_GLASS_GRASS_ID.equals(key);
    }

    public static boolean isValidJackalopeSpawnSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.STONE)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(BlockTags.ICE)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return MIRAGE_ICE_ID.equals(key)
                || ZEPHYR_ICE_ID.equals(key)
                || CLOUD_BANK_BLOCK_ID.equals(key);
    }

    public static boolean checkJackalopeSpawnRules(
            EntityType<? extends CloudPlumeJackalopeEntity> type,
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
        if (isValidJackalopeSpawnSurface(below)) {
            return true;
        }
        if (isThinSummitCover(below)) {
            return isValidJackalopeSpawnSurface(level.getBlockState(belowPos.below()));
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
        if (isValidJackalopeSpawnSurface(below)
                || (isThinSummitCover(below) && isValidJackalopeSpawnSurface(level.getBlockState(belowPos.below())))) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (MIRAGE_ICE_ID.equals(key)
                || ZEPHYR_ICE_ID.equals(key)
                || CLOUD_BANK_BLOCK_ID.equals(key)
                || below.is(Blocks.SNOW_BLOCK)) {
            return 10.0F;
        }
        if (isValidJackalopeSpawnSurface(below)) {
            return 6.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    // --- Entity Events & Tick Loop ---

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_CLOUD_LEAP) {
            this.alertSniffAnimationState.stop();
            this.shedPinionAnimationState.stop();
            this.cloudLeapAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_ALERT_SNIFF) {
            if (!this.cloudLeapAnimationState.isStarted() && !this.shedPinionAnimationState.isStarted()) {
                this.alertSniffAnimationState.start(this.tickCount);
            }
            return;
        }
        if (id == EVENT_SHED_PINION) {
            this.alertSniffAnimationState.stop();
            this.cloudLeapAnimationState.stop();
            this.shedPinionAnimationState.start(this.tickCount);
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
            int shedCd = this.getPinionShedCooldown();
            if (shedCd > 0) {
                this.setPinionShedCooldown(shedCd - 1);
            }
            if (this.cloudLeapCooldown > 0) {
                this.cloudLeapCooldown--;
            }
            if (this.serverActionLockTicks > 0) {
                this.serverActionLockTicks--;
            }

            if (this.isAlive()) {
                double horizSqr = this.getDeltaMovement().horizontalDistanceSqr();
                boolean briskMove = this.isPanicking()
                        || this.isSprinting()
                        || horizSqr > 0.025D;
                if (briskMove != this.isSprintBounding()) {
                    this.setSprintBounding(briskMove);
                }

                this.tryPerformGapOrLedgeCloudLeap(serverLevel);

                // Periodic lookout alert sniff every 140-260 ticks when idle & calm on solid ground
                if (this.alertSniffCooldown > 0) {
                    this.alertSniffCooldown--;
                } else {
                    boolean calmAndIdle = this.onGround()
                            && !this.isInWater()
                            && !this.isPanicking()
                            && this.getLastHurtByMob() == null
                            && this.serverActionLockTicks <= 0
                            && horizSqr < 1.0E-4D
                            && this.getNavigation().isDone();
                    if (calmAndIdle) {
                        this.alertSniffCooldown = 140 + this.random.nextInt(121);
                        this.serverActionLockTicks = ALERT_SNIFF_DURATION_TICKS;
                        serverLevel.broadcastEntityEvent(this, EVENT_ALERT_SNIFF);
                    } else {
                        this.alertSniffCooldown = 40 + this.random.nextInt(40);
                    }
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
            this.sprintBoundAnimationState.stop();
            this.cloudLeapAnimationState.stop();
            this.alertSniffAnimationState.stop();
            this.shedPinionAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }

        if (this.cloudLeapAnimationState.isStarted()
                && this.cloudLeapAnimationState.getTimeInMillis(this.tickCount) >= CLOUD_LEAP_DURATION_TICKS * 50L) {
            this.cloudLeapAnimationState.stop();
        }
        if (this.alertSniffAnimationState.isStarted()
                && this.alertSniffAnimationState.getTimeInMillis(this.tickCount) >= ALERT_SNIFF_DURATION_TICKS * 50L) {
            this.alertSniffAnimationState.stop();
        }
        if (this.shedPinionAnimationState.isStarted()
                && this.shedPinionAnimationState.getTimeInMillis(this.tickCount) >= SHED_PINION_DURATION_TICKS * 50L) {
            this.shedPinionAnimationState.stop();
        }

        double horizSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        boolean moving = horizSpeedSqr > 1.5E-4D || this.walkAnimation.speed() > 0.04F;

        if (moving || !this.onGround()) {
            this.alertSniffAnimationState.stop();
        }

        if (moving) {
            this.idleAnimationState.stop();
            if (this.isSprintBounding() || horizSpeedSqr > 0.025D) {
                this.walkAnimationState.stop();
                this.sprintBoundAnimationState.startIfStopped(this.tickCount);
            } else {
                this.sprintBoundAnimationState.stop();
                this.walkAnimationState.startIfStopped(this.tickCount);
            }
        } else {
            this.walkAnimationState.stop();
            this.sprintBoundAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }

        // Subtle high-altitude cloud-mote shimmer around its plumes
        if (this.tickCount % 22 == 0 && this.random.nextInt(2) == 0) {
            this.level().addParticle(
                    this.random.nextInt(4) == 0 ? ParticleTypes.END_ROD : ParticleTypes.CLOUD,
                    this.getRandomX(0.45D),
                    this.getY() + 0.35D + this.random.nextDouble() * 0.45D,
                    this.getRandomZ(0.45D),
                    0.0D,
                    0.008D,
                    0.0D
            );
        }
    }

    // --- Sounds ---

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.RABBIT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.RABBIT_JUMP, 0.18F, 1.25F);
    }

    // --- Custom Brisk Hop/Bound Goals ---

    static class JackalopePanicBoundGoal extends PanicGoal {
        private final CloudPlumeJackalopeEntity jackalope;

        JackalopePanicBoundGoal(CloudPlumeJackalopeEntity jackalope, double speedModifier) {
            super(jackalope, speedModifier);
            this.jackalope = jackalope;
        }

        @Override
        public void start() {
            super.start();
            this.jackalope.setSprintBounding(true);
        }

        @Override
        public void stop() {
            super.stop();
            this.jackalope.setSprintBounding(false);
        }
    }

    static class JackalopeAvoidMonsterGoal<T extends Monster> extends AvoidEntityGoal<T> {
        private final CloudPlumeJackalopeEntity jackalope;

        JackalopeAvoidMonsterGoal(
                CloudPlumeJackalopeEntity jackalope,
                Class<T> avoidClass,
                float maxDist,
                double walkSpeedModifier,
                double sprintSpeedModifier
        ) {
            super(jackalope, avoidClass, maxDist, walkSpeedModifier, sprintSpeedModifier);
            this.jackalope = jackalope;
        }

        @Override
        public void start() {
            super.start();
            this.jackalope.setSprintBounding(true);
        }

        @Override
        public void stop() {
            super.stop();
            this.jackalope.setSprintBounding(false);
        }
    }
}
