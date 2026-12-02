package ddraig.net.entropica.entity.arctic_lynx;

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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Rabbit;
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
 * Biome #19 (3.19 Silver-Pine Taiga) Fauna #21 — Arctic Lynx (entropica:arctic_lynx).
 * Neutral boreal stalker attuned to Overgrowth, Glacial, and Taiga Materia currents:
 * - Strides silently atop Powder Snow, snow layers, moss, and Silver Needle Carpet without sinking or freezing.
 * - Peacefully sheds Thick Tundra Fur (and grants nearby players Boreal Vigor) when brushed or fed Raw Rabbit, Raw Salmon, or Raw Aurorafowl.
 * - Hunts wild rabbits occasionally and retaliates with an agile 6-block pounce swipe if provoked.
 */
public class ArcticLynxEntity extends Animal {

    public static final int FUR_SHED_COOLDOWN_TICKS = 1200; // 60s
    public static final int GROOM_SHAKE_DURATION_TICKS = 36; // 1.80s
    public static final int POUNCE_SWIPE_DURATION_TICKS = 22; // 1.10s
    public static final int ALERT_HISS_DURATION_TICKS = 28; // 1.40s
    public static final int DEATH_ANIM_DURATION_TICKS = 17; // 0.85s

    // Safe custom entity event IDs (>= 71, never 61..68)
    public static final byte EVENT_GROOM_SHAKE = 71;
    public static final byte EVENT_POUNCE_SWIPE = 72;
    public static final byte EVENT_ALERT_HISS = 73;
    public static final byte EVENT_DEATH_COLLAPSE = 74;

    private static final ResourceLocation THICK_TUNDRA_FUR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "thick_tundra_fur");
    private static final ResourceLocation SILVER_NEEDLES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_needles");
    private static final ResourceLocation RAW_AURORAFOWL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "raw_aurorafowl");
    private static final ResourceLocation BOREAL_VIGOR_EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_vigor");
    private static final ResourceLocation SILVER_NEEDLE_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_needle_carpet");
    private static final ResourceLocation SILVER_WINTERGREEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_wintergreen");
    private static final ResourceLocation BLUE_FROZEN_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss");
    private static final ResourceLocation VITAE_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_spring_stone");

    private static final EntityDataAccessor<Boolean> DATA_SPRINTING_BOUND =
            SynchedEntityData.defineId(ArcticLynxEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_FUR_SHED_COOLDOWN =
            SynchedEntityData.defineId(ArcticLynxEntity.class, EntityDataSerializers.INT);

    // All 7 keyframed AnimationStates matching ArcticLynxModel & ArcticLynxAnimation
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState sprintAnimationState = new AnimationState();
    public final AnimationState groomShakeAnimationState = new AnimationState();
    public final AnimationState pounceSwipeAnimationState = new AnimationState();
    public final AnimationState alertHissAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private int pounceCooldown = 40;
    private int ambientGroomCooldown = 180;
    private int alertHissCooldown = 0;
    private int rabbitHuntCooldown = 400;
    private int serverActionLockTicks = 0;

    public ArcticLynxEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.JUMP_STRENGTH, 0.56D)
                .add(Attributes.STEP_HEIGHT, 1.10D)
                .add(Attributes.SAFE_FALL_DISTANCE, 16.0D)
                .add(Attributes.FOLLOW_RANGE, 22.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPRINTING_BOUND, false);
        builder.define(DATA_FUR_SHED_COOLDOWN, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LynxPounceMeleeGoal(this, 1.38D, true));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.08D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.20D, this::isLynxTemptItem, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.15D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.00D, 0.002F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 9.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this,
                Rabbit.class,
                40,
                true,
                false,
                (target, serverLevel) -> !this.isBaby() && this.rabbitHuntCooldown <= 0
        ));
    }

    public boolean isSprintingBound() {
        return this.entityData.get(DATA_SPRINTING_BOUND);
    }

    public void setSprintingBound(boolean sprinting) {
        this.entityData.set(DATA_SPRINTING_BOUND, sprinting);
    }

    public int getFurShedCooldown() {
        return this.entityData.get(DATA_FUR_SHED_COOLDOWN);
    }

    public void setFurShedCooldown(int ticks) {
        this.entityData.set(DATA_FUR_SHED_COOLDOWN, Math.max(0, ticks));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("FurShedCooldown", Codec.INT, this.getFurShedCooldown());
        output.store("PounceCooldown", Codec.INT, this.pounceCooldown);
        output.store("RabbitHuntCooldown", Codec.INT, this.rabbitHuntCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setFurShedCooldown(input.read("FurShedCooldown", Codec.INT).orElse(0));
        this.pounceCooldown = Math.max(0, input.read("PounceCooldown", Codec.INT).orElse(40));
        this.rabbitHuntCooldown = Math.max(0, input.read("RabbitHuntCooldown", Codec.INT).orElse(400));
    }

    // --- Tempting, Breeding & Peaceful Thick Tundra Fur Harvest ---

    public static boolean isRawAurorafowl(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(RAW_AURORAFOWL_ID)
                .map(stack::is)
                .orElse(false);
    }

    public boolean isLynxTemptItem(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.RABBIT)
                || stack.is(Items.SALMON)
                || isRawAurorafowl(stack));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.RABBIT) || isRawAurorafowl(stack));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isBrush = stack.is(Items.BRUSH);
        boolean isGiftMeat = this.isLynxTemptItem(stack);

        if (this.isAlive()
                && !this.isBaby()
                && this.getTarget() == null
                && (isBrush || isGiftMeat)
                && this.getFurShedCooldown() <= 0) {
            boolean willEnterLoveViaSuper = isGiftMeat && this.isFood(stack) && this.getAge() == 0 && this.canFallInLove();
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.setFurShedCooldown(FUR_SHED_COOLDOWN_TICKS);
                this.serverActionLockTicks = GROOM_SHAKE_DURATION_TICKS;
                this.getNavigation().stop();
                serverLevel.broadcastEntityEvent(this, EVENT_GROOM_SHAKE);
                this.heal(4.0F);

                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.50D,
                        this.getZ(),
                        isBrush ? SoundEvents.BRUSH_GENERIC : SoundEvents.CAT_PURR,
                        SoundSource.NEUTRAL,
                        0.95F,
                        1.05F
                );
                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.50D,
                        this.getZ(),
                        SoundEvents.CAT_AMBIENT,
                        SoundSource.NEUTRAL,
                        0.80F,
                        0.88F
                );

                serverLevel.sendParticles(
                        ParticleTypes.HEART,
                        this.getX(),
                        this.getY() + 0.85D,
                        this.getZ(),
                        4,
                        0.32D,
                        0.22D,
                        0.32D,
                        0.02D
                );
                serverLevel.sendParticles(
                        ParticleTypes.SNOWFLAKE,
                        this.getX(),
                        this.getY() + 0.55D,
                        this.getZ(),
                        8,
                        0.36D,
                        0.22D,
                        0.36D,
                        0.02D
                );

                Optional<Item> furOpt = BuiltInRegistries.ITEM.getOptional(THICK_TUNDRA_FUR_ID);
                furOpt.ifPresent(fur ->
                        this.spawnAtLocation(serverLevel, new ItemStack(fur, 1), 0.45F));

                if (this.random.nextInt(4) == 0) {
                    BuiltInRegistries.ITEM.getOptional(SILVER_NEEDLES_ID)
                            .ifPresent(needles ->
                                    this.spawnAtLocation(serverLevel, new ItemStack(needles, 1), 0.45F));
                }

                BuiltInRegistries.MOB_EFFECT.getOptional(BOREAL_VIGOR_EFFECT_ID)
                        .map(BuiltInRegistries.MOB_EFFECT::wrapAsHolder)
                        .ifPresent((Holder<MobEffect> holder) -> {
                            for (Player nearby : serverLevel.getEntitiesOfClass(
                                    Player.class,
                                    this.getBoundingBox().inflate(6.0D),
                                    Player::isAlive
                            )) {
                                nearby.addEffect(new MobEffectInstance(holder, 600, 0), this);
                            }
                        });

                if (isBrush) {
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                    return InteractionResult.SUCCESS_SERVER;
                }

                if (willEnterLoveViaSuper) {
                    return super.mobInteract(player, hand);
                }

                stack.consume(1, player);
                this.playEatingSound();
                return InteractionResult.SUCCESS_SERVER;
            }
            if (!isBrush && willEnterLoveViaSuper) {
                return super.mobInteract(player, hand);
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return new ArcticLynxEntity((EntityType<? extends Animal>) this.getType(), level);
    }

    // --- Combat, Pounce Swipe & Hurt Alert Recoil ---

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            if (this.serverActionLockTicks <= 0) {
                this.serverActionLockTicks = POUNCE_SWIPE_DURATION_TICKS;
                level.broadcastEntityEvent(this, EVENT_POUNCE_SWIPE);
            }
            level.playSound(
                    null,
                    this.getX(),
                    this.getY() + 0.50D,
                    this.getZ(),
                    SoundEvents.FOX_BITE,
                    SoundSource.NEUTRAL,
                    0.85F,
                    0.82F
            );
            if (target instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0), this);
            }
            if (target instanceof Rabbit && !target.isAlive()) {
                this.rabbitHuntCooldown = 2400;
            }
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean damaged = super.hurtServer(level, source, amount);
        if (damaged && this.isAlive()) {
            if (this.alertHissCooldown <= 0 && !this.pounceSwipeAnimationState.isStarted()) {
                this.alertHissCooldown = 50;
                this.serverActionLockTicks = ALERT_HISS_DURATION_TICKS;
                level.broadcastEntityEvent(this, EVENT_ALERT_HISS);
                level.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.50D,
                        this.getZ(),
                        SoundEvents.CAT_HISS,
                        SoundSource.NEUTRAL,
                        0.90F,
                        0.85F
                );
            }
            if (this.getHealth() <= 0.0F) {
                level.broadcastEntityEvent(this, EVENT_DEATH_COLLAPSE);
            }
        } else if (damaged && !this.isAlive()) {
            level.broadcastEntityEvent(this, EVENT_DEATH_COLLAPSE);
        }
        return damaged;
    }

    public void performPounceLeap(ServerLevel serverLevel, LivingEntity target) {
        Vec3 diff = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        double horizDist = diff.length();
        if (horizDist < 1.0E-4D) {
            return;
        }
        Vec3 dir = diff.normalize();
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(
                cur.x * 0.2D + dir.x * 0.78D,
                0.46D,
                cur.z * 0.2D + dir.z * 0.78D
        );
        this.hasImpulse = true;
        this.pounceCooldown = 60 + this.random.nextInt(30);
        this.serverActionLockTicks = POUNCE_SWIPE_DURATION_TICKS;
        serverLevel.broadcastEntityEvent(this, EVENT_POUNCE_SWIPE);

        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.45D,
                this.getZ(),
                SoundEvents.FOX_AGGRO,
                SoundSource.NEUTRAL,
                0.90F,
                0.92F
        );
        serverLevel.sendParticles(
                ParticleTypes.SNOWFLAKE,
                this.getX(),
                this.getY() + 0.12D,
                this.getZ(),
                8,
                0.30D,
                0.08D,
                0.30D,
                0.03D
        );
    }

    // --- Boreal Snow Adaptation & Powder Snow Solid Footing ---

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FREEZING) || source.is(DamageTypes.FREEZE)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.SNOW)
                || state.getBlock() instanceof SnowLayerBlock
                || SILVER_NEEDLE_CARPET_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))
                || SILVER_WINTERGREEN_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    protected float getBlockSpeedFactor() {
        return Math.max(1.0F, super.getBlockSpeedFactor());
    }

    // --- Spawn Rules & Woodland Floor Preferences ---

    private static boolean isThinBorealCover(BlockState state) {
        if (state.is(Blocks.SNOW)
                || state.is(Blocks.MOSS_CARPET)
                || state.getBlock() instanceof SnowLayerBlock) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return SILVER_NEEDLE_CARPET_ID.equals(key) || SILVER_WINTERGREEN_ID.equals(key);
    }

    public static boolean isValidArcticLynxSpawnSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.STONE)
                || state.is(Blocks.GRAVEL)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return BLUE_FROZEN_MOSS_ID.equals(key)
                || SILVER_NEEDLE_CARPET_ID.equals(key)
                || VITAE_SPRING_STONE_ID.equals(key);
    }

    public static boolean checkArcticLynxSpawnRules(
            EntityType<? extends ArcticLynxEntity> type,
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
        if (isValidArcticLynxSpawnSurface(below)) {
            return true;
        }
        if (isThinBorealCover(below)) {
            return isValidArcticLynxSpawnSurface(level.getBlockState(belowPos.below()));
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
        if (isValidArcticLynxSpawnSurface(below)
                || (isThinBorealCover(below) && isValidArcticLynxSpawnSurface(level.getBlockState(belowPos.below())))) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (SILVER_NEEDLE_CARPET_ID.equals(key)
                || BLUE_FROZEN_MOSS_ID.equals(key)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.PODZOL)) {
            return 10.0F;
        }
        if (isValidArcticLynxSpawnSurface(below)) {
            return 6.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    // --- Safe Custom Entity Events & Tick Loop ---

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_GROOM_SHAKE) {
            this.alertHissAnimationState.stop();
            this.pounceSwipeAnimationState.stop();
            this.groomShakeAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_POUNCE_SWIPE) {
            this.groomShakeAnimationState.stop();
            this.alertHissAnimationState.stop();
            this.pounceSwipeAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_ALERT_HISS) {
            if (!this.pounceSwipeAnimationState.isStarted()) {
                this.groomShakeAnimationState.stop();
                this.alertHissAnimationState.start(this.tickCount);
            }
            return;
        }
        if (id == EVENT_DEATH_COLLAPSE) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.sprintAnimationState.stop();
            this.groomShakeAnimationState.stop();
            this.pounceSwipeAnimationState.stop();
            this.alertHissAnimationState.stop();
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

        // Wide furry boreal paws distribute weight atop Powder Snow without sinking
        BlockPos feetPos = this.blockPosition();
        if (this.level().getBlockState(feetPos).is(Blocks.POWDER_SNOW) && !this.isShiftKeyDown()) {
            double snowSurfaceY = feetPos.getY() + 1.0D;
            if (this.getY() < snowSurfaceY && this.getY() >= feetPos.getY() + 0.35D) {
                Vec3 v = this.getDeltaMovement();
                this.setPos(this.getX(), snowSurfaceY, this.getZ());
                if (v.y < 0.0D) {
                    this.setDeltaMovement(v.x, 0.0D, v.z);
                }
                this.setOnGround(true);
                this.resetFallDistance();
            }
        }

        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            int furCd = this.getFurShedCooldown();
            if (furCd > 0) {
                this.setFurShedCooldown(furCd - 1);
            }
            if (this.pounceCooldown > 0) {
                this.pounceCooldown--;
            }
            if (this.alertHissCooldown > 0) {
                this.alertHissCooldown--;
            }
            if (this.rabbitHuntCooldown > 0) {
                this.rabbitHuntCooldown--;
            }
            if (this.serverActionLockTicks > 0) {
                this.serverActionLockTicks--;
            }

            if (this.isAlive()) {
                double horizSqr = this.getDeltaMovement().horizontalDistanceSqr();
                boolean brisk = this.getTarget() != null
                        || this.isSprinting()
                        || horizSqr > 0.024D;
                if (brisk != this.isSprintingBound()) {
                    this.setSprintingBound(brisk);
                }

                // Biome-unique ambient paw-groom & silver-needle coat shake when calm & stationary
                if (this.ambientGroomCooldown > 0) {
                    this.ambientGroomCooldown--;
                } else {
                    boolean calmOnForestFloor = this.onGround()
                            && !this.isInWater()
                            && this.getTarget() == null
                            && this.getLastHurtByMob() == null
                            && this.serverActionLockTicks <= 0
                            && horizSqr < 1.0E-4D
                            && this.getNavigation().isDone();
                    if (calmOnForestFloor) {
                        this.ambientGroomCooldown = 180 + this.random.nextInt(160);
                        this.serverActionLockTicks = GROOM_SHAKE_DURATION_TICKS;
                        serverLevel.broadcastEntityEvent(this, EVENT_GROOM_SHAKE);
                    } else {
                        this.ambientGroomCooldown = 50 + this.random.nextInt(50);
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
            this.sprintAnimationState.stop();
            this.groomShakeAnimationState.stop();
            this.pounceSwipeAnimationState.stop();
            this.alertHissAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }

        if (this.groomShakeAnimationState.isStarted()) {
            long elapsed = this.groomShakeAnimationState.getTimeInMillis(this.tickCount);
            if (elapsed >= 1050L && elapsed <= 1450L && this.tickCount % 3 == 0) {
                this.level().addParticle(
                        ParticleTypes.SNOWFLAKE,
                        this.getRandomX(0.55D),
                        this.getY() + 0.55D + this.random.nextDouble() * 0.35D,
                        this.getRandomZ(0.55D),
                        (this.random.nextDouble() - 0.5D) * 0.08D,
                        0.02D,
                        (this.random.nextDouble() - 0.5D) * 0.08D
                );
            }
            if (elapsed >= GROOM_SHAKE_DURATION_TICKS * 50L) {
                this.groomShakeAnimationState.stop();
            }
        }
        if (this.pounceSwipeAnimationState.isStarted()
                && this.pounceSwipeAnimationState.getTimeInMillis(this.tickCount) >= POUNCE_SWIPE_DURATION_TICKS * 50L) {
            this.pounceSwipeAnimationState.stop();
        }
        if (this.alertHissAnimationState.isStarted()
                && this.alertHissAnimationState.getTimeInMillis(this.tickCount) >= ALERT_HISS_DURATION_TICKS * 50L) {
            this.alertHissAnimationState.stop();
        }

        double horizSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        boolean moving = horizSpeedSqr > 1.5E-4D || this.walkAnimation.speed() > 0.04F;

        if (moving || !this.onGround()) {
            this.groomShakeAnimationState.stop();
        }

        if (moving) {
            this.idleAnimationState.stop();
            if (this.isSprintingBound() || horizSpeedSqr > 0.024D) {
                this.walkAnimationState.stop();
                this.sprintAnimationState.startIfStopped(this.tickCount);
            } else {
                this.sprintAnimationState.stop();
                this.walkAnimationState.startIfStopped(this.tickCount);
            }
        } else {
            this.walkAnimationState.stop();
            this.sprintAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }
    }

    // --- Sounds ---

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getTarget() != null ? SoundEvents.CAT_STRAY_AMBIENT : SoundEvents.CAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.CAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return this.isBaby() ? 1.25F : 0.78F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.POWDER_SNOW_STEP, 0.22F, 1.10F);
    }

    // --- Custom Boreal Pounce Melee Goal ---

    static class LynxPounceMeleeGoal extends MeleeAttackGoal {
        private final ArcticLynxEntity lynx;

        LynxPounceMeleeGoal(ArcticLynxEntity lynx, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            super(lynx, speedModifier, followingTargetEvenIfNotSeen);
            this.lynx = lynx;
        }

        @Override
        public void start() {
            super.start();
            this.lynx.setSprintingBound(true);
        }

        @Override
        public void stop() {
            super.stop();
            this.lynx.setSprintingBound(false);
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.lynx.getTarget();
            if (target != null
                    && target.isAlive()
                    && this.lynx.onGround()
                    && this.lynx.pounceCooldown <= 0
                    && this.lynx.level() instanceof ServerLevel serverLevel) {
                double distSqr = this.lynx.distanceToSqr(target);
                if (distSqr >= 6.25D && distSqr <= 36.0D && this.lynx.getSensing().hasLineOfSight(target)) {
                    this.lynx.performPounceLeap(serverLevel, target);
                }
            }
        }
    }
}
