package ddraig.net.entropica.entity.void_root_maw_lizard;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.player.Player;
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

import java.util.UUID;

/**
 * Fauna #30 — Void-Root Maw-Lizard (Spatial Lurker) (entropica:void_root_maw_lizard).
 * Signature neutral fissure reptile of Legendary Biome #26 (3.26 Void-Cracked Alpine):
 * - Gnarled dark-purple bark reptile with 4 radially opening flower-petal jaws and glowing neon-magenta void maw.
 * - Scales sheer alpine fissure walls via WallClimberNavigation (1.25 step height, 16-block safe fall & crag fall immunity).
 * - Peaceful Harvest (1200t CD): brushing or feeding Void-Stalker Orchid, Void-Weaver Vine, or Chorus Fruit makes its
 *   4 petal-jaws flare happily, sheds 1x Void-Root Cord, and grants 25s (500t) of Rift-Stride.
 * - Rift-Jaw Knockback Blink Attack: snaps for 8.0 damage and blinks the struck target 3.0 blocks away onto safe footing.
 * - Defensive Blink-Out / Blink-In: after taking non-void damage (60t CD), blinks 3–5 blocks sideways/behind onto
 *   nearby solid footing or clings mid-wall with PORTAL + REVERSE_PORTAL bursts at departure and arrival.
 */
public class VoidRootMawLizardEntity extends PathfinderMob implements NeutralMob {

    public static final int HARVEST_COOLDOWN_TICKS = 1200; // 60s peaceful shed cooldown
    public static final int RIFT_STRIDE_DURATION_TICKS = 500; // 25s Rift-Stride buff
    public static final int DEFENSIVE_BLINK_COOLDOWN_TICKS = 60; // 3s defensive blink cooldown

    public static final int RIFT_JAW_SNAP_DURATION_TICKS = 24; // 1.20s Blockbench attack animation
    public static final int PETAL_FLARE_SHED_DURATION_TICKS = 28; // 1.40s happy harvest flare
    public static final int BLINK_OUT_DURATION_TICKS = 11; // 0.55s Blockbench blink_out collapse
    public static final int BLINK_IN_DURATION_TICKS = 11; // 0.55s Blockbench blink_in re-emergence
    public static final int CLIMB_LEDGE_DURATION_TICKS = 13; // 0.65s fissure rim ledge pull-up

    // Globally verified unallocated EntityEvent byte IDs across MC 1.21.10 & Entropica (105–108)
    public static final byte EVENT_RIFT_JAW_SNAP = 105;
    public static final byte EVENT_PETAL_FLARE_SHED = 106;
    public static final byte EVENT_BLINK_OUT = 107;
    public static final byte EVENT_BLINK_IN = 108;

    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(14, 24);

    // Dynamic registry IDs so compilation succeeds cleanly before ModItems / ModEffects / ModBlocks wiring
    private static final ResourceLocation VOID_ROOT_CORD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_root_cord");
    private static final ResourceLocation VOID_WEAVER_VINE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_weaver_vine");
    private static final ResourceLocation VOID_STALKER_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_stalker_orchid");
    private static final ResourceLocation TALL_VOID_STALKER_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tall_void_stalker_orchid");
    private static final ResourceLocation RIFT_STRIDE_EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rift_stride");

    private static final ResourceLocation VOID_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_stone");
    private static final ResourceLocation FISSURED_VOID_ROCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fissured_void_rock");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation VOID_SAND_TURF_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_sand_turf");

    private static final DustParticleOptions VOID_MAGENTA_DUST = new DustParticleOptions(0xD946EF, 0.70F);

    private static final EntityDataAccessor<Boolean> DATA_CLIMBING =
            SynchedEntityData.defineId(VoidRootMawLizardEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_BLINK_PHASING =
            SynchedEntityData.defineId(VoidRootMawLizardEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_HARVEST_COOLDOWN =
            SynchedEntityData.defineId(VoidRootMawLizardEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANGER_TIME =
            SynchedEntityData.defineId(VoidRootMawLizardEntity.class, EntityDataSerializers.INT);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState climbIdleAnimationState = new AnimationState();
    public final AnimationState climbAnimationState = new AnimationState();
    public final AnimationState climbDownAnimationState = new AnimationState();
    public final AnimationState climbLedgeAnimationState = new AnimationState();

    public final AnimationState riftJawSnapAnimationState = new AnimationState();
    public final AnimationState petalFlareAnimationState = new AnimationState();
    public final AnimationState blinkOutAnimationState = new AnimationState();
    public final AnimationState blinkInAnimationState = new AnimationState();

    @Nullable
    private UUID persistentAngerTarget;

    private int blinkCooldown = 0;
    private int blinkOutTicks = 0;
    private int blinkInTicks = 0;
    @Nullable
    private Vec3 pendingBlinkDest = null;
    private boolean pendingBlinkWallCling = false;
    private int leapSnapCooldown = 0;

    // Client-side smooth animation & 3D wall-climbing state trackers
    private int clientJawSnapTicks = 0;
    private int clientPetalFlareTicks = 0;
    private int clientBlinkOutTicks = 0;
    private int clientBlinkInTicks = 0;
    private int clientClimbLedgeTicks = 0;
    private boolean wasClientClimbing = false;
    private float prevClimbMoveSpeed = 0.0F;
    private float currentClimbMoveSpeed = 0.0F;
    private float prevClimbVerticalDir = 0.0F;
    private float currentClimbVerticalDir = 0.0F;

    public VoidRootMawLizardEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 6;
        this.setPathfindingMalus(PathType.POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_OTHER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D)
                .add(Attributes.SAFE_FALL_DISTANCE, 16.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLIMBING, false);
        builder.define(DATA_BLINK_PHASING, false);
        builder.define(DATA_HARVEST_COOLDOWN, 0);
        builder.define(DATA_ANGER_TIME, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RiftJawLeapAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.12D, this::isPeacefulFloraFood, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.95D, 0.002F));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        // Strictly Neutral: retaliates only when provoked, never attacks unprovoked players
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    // --- NeutralMob & Synched State Accessors ---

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

    public boolean isClimbing() {
        return this.entityData.get(DATA_CLIMBING);
    }

    public void setClimbing(boolean climbing) {
        this.entityData.set(DATA_CLIMBING, climbing);
    }

    public boolean isBlinkPhasing() {
        return this.entityData.get(DATA_BLINK_PHASING);
    }

    public void setBlinkPhasing(boolean phasing) {
        this.entityData.set(DATA_BLINK_PHASING, phasing);
    }

    public int getHarvestCooldown() {
        return this.entityData.get(DATA_HARVEST_COOLDOWN);
    }

    public void setHarvestCooldown(int ticks) {
        this.entityData.set(DATA_HARVEST_COOLDOWN, Math.max(0, ticks));
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (state.is(Blocks.POWDER_SNOW) || state.is(Blocks.SNOW) || state.getBlock() instanceof SnowLayerBlock) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    // --- Persistence (MC 1.21.10 ValueOutput / ValueInput) ---

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("HarvestCooldown", Codec.INT, this.getHarvestCooldown());
        output.store("BlinkCooldown", Codec.INT, this.blinkCooldown);
        this.addPersistentAngerSaveData(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setHarvestCooldown(input.read("HarvestCooldown", Codec.INT).orElse(0));
        this.blinkCooldown = Math.max(0, input.read("BlinkCooldown", Codec.INT).orElse(0));
        this.readPersistentAngerSaveData(this.level(), input);
    }

    // --- Fissure Wall Fall Immunity ---

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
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

    // --- Peaceful Harvest (Brush or Void-Stalker Orchid / Void-Weaver Vine / Chorus Fruit) ---

    public static boolean matchesItem(ItemStack stack, ResourceLocation id) {
        if (stack.isEmpty()) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(id).map(stack::is).orElse(false);
    }

    public boolean isPeacefulFloraFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(Items.CHORUS_FRUIT)
                || matchesItem(stack, VOID_STALKER_ORCHID_ID)
                || matchesItem(stack, TALL_VOID_STALKER_ORCHID_ID)
                || matchesItem(stack, VOID_WEAVER_VINE_ID)
                || matchesItem(stack, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "null_field_bramble"));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isBrush = stack.is(Items.BRUSH);
        boolean isFlora = this.isPeacefulFloraFood(stack);

        if (this.isAlive() && !this.isAngry() && this.getTarget() == null && (isBrush || isFlora)) {
            if (this.getHarvestCooldown() > 0) {
                return InteractionResult.PASS;
            }
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.setHarvestCooldown(HARVEST_COOLDOWN_TICKS);
                this.getNavigation().stop();
                serverLevel.broadcastEntityEvent(this, EVENT_PETAL_FLARE_SHED);
                this.heal(4.0F);

                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.45D,
                        this.getZ(),
                        isBrush ? SoundEvents.BRUSH_GENERIC : SoundEvents.CHORUS_FRUIT_TELEPORT,
                        SoundSource.NEUTRAL,
                        0.85F,
                        1.25F
                );
                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.50D,
                        this.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.NEUTRAL,
                        0.90F,
                        1.18F
                );

                serverLevel.sendParticles(
                        ParticleTypes.PORTAL,
                        this.getX(),
                        this.getY() + 0.55D,
                        this.getZ(),
                        16,
                        0.32D,
                        0.25D,
                        0.32D,
                        0.10D
                );
                serverLevel.sendParticles(
                        ParticleTypes.REVERSE_PORTAL,
                        this.getX(),
                        this.getY() + 0.50D,
                        this.getZ(),
                        12,
                        0.28D,
                        0.22D,
                        0.28D,
                        0.04D
                );
                serverLevel.sendParticles(
                        ParticleTypes.HEART,
                        this.getX(),
                        this.getY() + 0.70D,
                        this.getZ(),
                        4,
                        0.25D,
                        0.18D,
                        0.25D,
                        0.02D
                );

                // Shed 1x entropica:void_root_cord
                BuiltInRegistries.ITEM.getOptional(VOID_ROOT_CORD_ID).ifPresent(cord ->
                        this.spawnAtLocation(serverLevel, new ItemStack(cord, 1), 0.50F));

                // Grant player 25s (500t) of entropica:rift_stride
                this.grantRiftStride(player, RIFT_STRIDE_DURATION_TICKS);

                if (isBrush) {
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                } else {
                    stack.consume(1, player);
                }
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    private void grantRiftStride(Player player, int durationTicks) {
        BuiltInRegistries.MOB_EFFECT.getOptional(RIFT_STRIDE_EFFECT_ID)
                .map(BuiltInRegistries.MOB_EFFECT::wrapAsHolder)
                .ifPresent((Holder<MobEffect> holder) ->
                        player.addEffect(new MobEffectInstance(holder, durationTicks, 0), this));
    }

    // --- Rift-Jaw Knockback Blink Attack (8.0 Damage + 3.0-Block Target Blink) ---

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            level.broadcastEntityEvent(this, EVENT_RIFT_JAW_SNAP);
            level.playSound(
                    null,
                    this.getX(),
                    this.getY() + 0.45D,
                    this.getZ(),
                    SoundEvents.FOX_BITE,
                    SoundSource.NEUTRAL,
                    0.95F,
                    0.78F
            );

            Vec3 oldTargetPos = target.position();
            double midY = target.getY() + target.getBbHeight() * 0.5D;
            level.sendParticles(ParticleTypes.PORTAL, oldTargetPos.x, midY, oldTargetPos.z,
                    22, 0.30D, 0.40D, 0.30D, 0.16D);
            level.sendParticles(VOID_MAGENTA_DUST, oldTargetPos.x, midY, oldTargetPos.z,
                    10, 0.25D, 0.30D, 0.25D, 0.02D);

            // Blink struck target 3.0 blocks away onto safe ground or collision-free air
            Vec3 blinkDest = this.findSafeTargetBlinkSpot(level, target, 3.0D);
            if (blinkDest != null) {
                target.teleportTo(blinkDest.x, blinkDest.y, blinkDest.z);
                target.hurtMarked = true;
                double destMidY = blinkDest.y + target.getBbHeight() * 0.5D;
                level.sendParticles(ParticleTypes.PORTAL, blinkDest.x, destMidY, blinkDest.z,
                        24, 0.32D, 0.42D, 0.32D, 0.18D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, blinkDest.x, destMidY, blinkDest.z,
                        12, 0.22D, 0.32D, 0.22D, 0.04D);
            } else if (target instanceof LivingEntity living) {
                living.knockback(1.15D, this.getX() - living.getX(), this.getZ() - living.getZ());
                living.hurtMarked = true;
            }

            level.playSound(
                    null,
                    target.getX(),
                    target.getY() + 0.5D,
                    target.getZ(),
                    SoundEvents.ENDERMAN_TELEPORT,
                    SoundSource.NEUTRAL,
                    0.90F,
                    1.18F
            );
        }
        return hit;
    }

    @Nullable
    private Vec3 findSafeTargetBlinkSpot(ServerLevel level, Entity target, double distance) {
        Vec3 away = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        double horiz = away.horizontalDistance();
        Vec3 baseDir = horiz > 1.0E-4D
                ? away.scale(1.0D / horiz)
                : Vec3.directionFromRotation(0.0F, this.getYRot());
        double baseAngle = Math.atan2(baseDir.z, baseDir.x);

        double[] angleOffsets = {0.0D, 0.35D, -0.35D, 0.70D, -0.70D};
        int baseY = Mth.floor(target.getY());

        // Pass 1: Prefer safe solid non-fluid ground ~3.0 blocks away
        for (double dAngle : angleOffsets) {
            double ang = baseAngle + dAngle;
            double tx = target.getX() + Math.cos(ang) * distance;
            double tz = target.getZ() + Math.sin(ang) * distance;
            int bx = Mth.floor(tx);
            int bz = Mth.floor(tz);

            for (int dy = 2; dy >= -3; dy--) {
                BlockPos standPos = new BlockPos(bx, baseY + dy, bz);
                BlockPos floorPos = standPos.below();
                BlockState floor = level.getBlockState(floorPos);
                if (floor.isAir() || !floor.blocksMotion() || !floor.getFluidState().isEmpty()) {
                    continue;
                }
                if (!level.getBlockState(standPos).getFluidState().isEmpty()) {
                    continue;
                }
                Vec3 candidate = new Vec3(tx, standPos.getY(), tz);
                if (level.noCollision(target, target.getDimensions(target.getPose()).makeBoundingBox(candidate))) {
                    return candidate;
                }
            }
        }

        // Pass 2: Safe collision-free air spot 3.0 blocks away (if perched over a fissure)
        for (double dAngle : angleOffsets) {
            double ang = baseAngle + dAngle;
            double tx = target.getX() + Math.cos(ang) * distance;
            double tz = target.getZ() + Math.sin(ang) * distance;
            for (int dy = 0; dy <= 2; dy++) {
                BlockPos airPos = BlockPos.containing(tx, target.getY() + dy, tz);
                if (!level.getBlockState(airPos).getFluidState().isEmpty()) {
                    continue;
                }
                Vec3 candidate = new Vec3(tx, target.getY() + dy, tz);
                if (level.noCollision(target, target.getDimensions(target.getPose()).makeBoundingBox(candidate))) {
                    return candidate;
                }
            }
        }
        return null;
    }

    // --- Defensive Blink-Out / Blink-In (hurtServer, 60-tick = 3s Cooldown) ---

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isBlinkPhasing()
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return false;
        }

        boolean damaged = super.hurtServer(level, source, amount);
        if (damaged && this.isAlive()
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !source.is(DamageTypes.FELL_OUT_OF_WORLD)
                && this.blinkCooldown <= 0
                && this.blinkOutTicks <= 0) {
            LivingEntity attacker = (source.getEntity() instanceof LivingEntity liv) ? liv : this.getTarget();
            this.tryTriggerDefensiveBlink(level, attacker);
        }
        return damaged;
    }

    private boolean tryTriggerDefensiveBlink(ServerLevel level, @Nullable LivingEntity attacker) {
        BlinkDestination found = this.findDefensiveBlinkDestination(level, attacker);
        if (found == null) {
            return false;
        }

        this.blinkCooldown = DEFENSIVE_BLINK_COOLDOWN_TICKS;
        this.pendingBlinkDest = found.pos;
        this.pendingBlinkWallCling = found.wallCling;
        this.blinkOutTicks = BLINK_OUT_DURATION_TICKS;
        this.setBlinkPhasing(true);
        this.getNavigation().stop();

        level.broadcastEntityEvent(this, EVENT_BLINK_OUT);
        this.spawnBlinkRiftBurst(level, this.position(), 1.25F);
        return true;
    }

    private record BlinkDestination(Vec3 pos, boolean wallCling) {
    }

    @Nullable
    private BlinkDestination findDefensiveBlinkDestination(ServerLevel level, @Nullable LivingEntity attacker) {
        // Compute sideways / behind escape cone away from the attacker (or behind current facing)
        double refAngle;
        if (attacker != null) {
            refAngle = Math.atan2(this.getZ() - attacker.getZ(), this.getX() - attacker.getX());
        } else {
            Vec3 back = Vec3.directionFromRotation(0.0F, this.getYRot()).scale(-1.0D);
            refAngle = Math.atan2(back.z, back.x);
        }

        int baseY = Mth.floor(this.getY());

        // Pass 1: Nearby solid footing 3–5 blocks sideways or behind
        for (int attempt = 0; attempt < 14; attempt++) {
            // Bias angles across sideways & behind arc (-135° to +135° around away-vector)
            double spread = (this.random.nextDouble() - 0.5D) * (Math.PI * 1.5D);
            double angle = refAngle + spread;
            double dist = 3.0D + this.random.nextDouble() * 2.0D; // 3.0–5.0 blocks
            int cx = Mth.floor(this.getX() + Math.cos(angle) * dist);
            int cz = Mth.floor(this.getZ() + Math.sin(angle) * dist);

            for (int dy = 3; dy >= -4; dy--) {
                BlockPos standPos = new BlockPos(cx, baseY + dy, cz);
                BlockPos floorPos = standPos.below();
                BlockState floor = level.getBlockState(floorPos);
                if (floor.isAir() || !floor.blocksMotion() || !floor.getFluidState().isEmpty()) {
                    continue;
                }
                if (!level.getBlockState(standPos).getFluidState().isEmpty()) {
                    continue;
                }
                Vec3 candidate = new Vec3(cx + 0.5D, standPos.getY(), cz + 0.5D);
                if (level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(candidate))) {
                    return new BlinkDestination(candidate, false);
                }
            }
        }

        // Pass 2: Cling mid-wall onto an adjacent sheer fissure face 3–5 blocks sideways/behind
        for (int attempt = 0; attempt < 12; attempt++) {
            double spread = (this.random.nextDouble() - 0.5D) * (Math.PI * 1.6D);
            double angle = refAngle + spread;
            double dist = 3.0D + this.random.nextDouble() * 2.0D;
            int cx = Mth.floor(this.getX() + Math.cos(angle) * dist);
            int cz = Mth.floor(this.getZ() + Math.sin(angle) * dist);

            for (int dy = 3; dy >= -3; dy--) {
                BlockPos clingPos = new BlockPos(cx, baseY + dy, cz);
                if (!level.getBlockState(clingPos).getFluidState().isEmpty()) {
                    continue;
                }
                if (!hasAdjacentClimbableWallAt(level, clingPos)) {
                    continue;
                }
                Vec3 candidate = new Vec3(cx + 0.5D, clingPos.getY(), cz + 0.5D);
                if (level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(candidate))) {
                    return new BlinkDestination(candidate, true);
                }
            }
        }

        return null;
    }

    private static boolean hasAdjacentClimbableWallAt(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos adj = pos.relative(dir);
            BlockState st = level.getBlockState(adj);
            if (!st.isAir() && (st.blocksMotion() || st.isFaceSturdy(level, adj, dir.getOpposite()))) {
                return true;
            }
        }
        return false;
    }

    private boolean canClimbAdjacentWall() {
        BlockPos base = this.blockPosition();
        return hasAdjacentClimbableWallAt(this.level(), base)
                || hasAdjacentClimbableWallAt(this.level(), base.above());
    }

    @Nullable
    private Direction findClimbedWallDirection() {
        BlockPos base = this.blockPosition();
        LevelReader level = this.level();
        Direction bestDir = null;
        float bestAngleDiff = Float.MAX_VALUE;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos adjLow = base.relative(dir);
            BlockPos adjHigh = base.above().relative(dir);
            BlockState stLow = level.getBlockState(adjLow);
            BlockState stHigh = level.getBlockState(adjHigh);
            boolean sturdyLow = !stLow.isAir() && (stLow.blocksMotion() || stLow.isFaceSturdy(level, adjLow, dir.getOpposite()));
            boolean sturdyHigh = !stHigh.isAir() && (stHigh.blocksMotion() || stHigh.isFaceSturdy(level, adjHigh, dir.getOpposite()));
            if (sturdyLow || sturdyHigh) {
                float diff = Math.abs(Mth.wrapDegrees(dir.toYRot() - this.getYRot()));
                if (diff < bestAngleDiff) {
                    bestAngleDiff = diff;
                    bestDir = dir;
                }
            }
        }
        return bestDir;
    }

    private void spawnBlinkRiftBurst(ServerLevel level, Vec3 pos, float pitch) {
        level.playSound(
                null,
                pos.x,
                pos.y + 0.45D,
                pos.z,
                SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.NEUTRAL,
                0.85F,
                pitch
        );
        level.sendParticles(
                ParticleTypes.PORTAL,
                pos.x,
                pos.y + 0.45D,
                pos.z,
                26,
                0.32D,
                0.38D,
                0.32D,
                0.18D
        );
        level.sendParticles(
                ParticleTypes.REVERSE_PORTAL,
                pos.x,
                pos.y + 0.45D,
                pos.z,
                16,
                0.22D,
                0.30D,
                0.22D,
                0.05D
        );
    }

    // --- Entity Events & Tick Loop ---

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_RIFT_JAW_SNAP) {
            this.clientJawSnapTicks = RIFT_JAW_SNAP_DURATION_TICKS;
            this.riftJawSnapAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_PETAL_FLARE_SHED) {
            this.clientPetalFlareTicks = PETAL_FLARE_SHED_DURATION_TICKS;
            this.petalFlareAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_BLINK_OUT) {
            this.clientBlinkOutTicks = BLINK_OUT_DURATION_TICKS;
            this.clientBlinkInTicks = 0;
            this.blinkInAnimationState.stop();
            this.blinkOutAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_BLINK_IN) {
            this.clientBlinkInTicks = BLINK_IN_DURATION_TICKS;
            this.clientBlinkOutTicks = 0;
            this.blinkOutAnimationState.stop();
            this.blinkInAnimationState.start(this.tickCount);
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

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            this.updatePersistentAnger(serverLevel, true);

            int harvestCd = this.getHarvestCooldown();
            if (harvestCd > 0) {
                this.setHarvestCooldown(harvestCd - 1);
            }
            if (this.blinkCooldown > 0) {
                this.blinkCooldown--;
            }
            if (this.leapSnapCooldown > 0) {
                this.leapSnapCooldown--;
            }

            if (this.isAlive()) {
                boolean wallTouching = this.horizontalCollision && this.canClimbAdjacentWall();
                if (this.pendingBlinkWallCling && this.canClimbAdjacentWall()) {
                    this.setClimbing(true);
                    Vec3 v = this.getDeltaMovement();
                    if (v.y < -0.04D) {
                        this.setDeltaMovement(v.x * 0.5D, -0.02D, v.z * 0.5D);
                    }
                    if (this.onGround()) {
                        this.pendingBlinkWallCling = false;
                    }
                } else {
                    this.pendingBlinkWallCling = false;
                    this.setClimbing(wallTouching);
                }

                // Defensive Blink-Out -> Spatial Teleport -> Blink-In sequence
                if (this.blinkOutTicks > 0) {
                    this.blinkOutTicks--;
                    this.setDeltaMovement(Vec3.ZERO);
                    if (this.blinkOutTicks == 0) {
                        Vec3 departurePos = this.position();
                        if (this.pendingBlinkDest != null) {
                            this.teleportTo(this.pendingBlinkDest.x, this.pendingBlinkDest.y, this.pendingBlinkDest.z);
                            if (this.pendingBlinkWallCling) {
                                this.setClimbing(true);
                                this.setDeltaMovement(0.0D, 0.02D, 0.0D);
                            }
                            this.pendingBlinkDest = null;
                        }
                        // Departure & arrival PORTAL + REVERSE_PORTAL bursts
                        this.spawnBlinkRiftBurst(serverLevel, departurePos, 1.30F);
                        this.spawnBlinkRiftBurst(serverLevel, this.position(), 1.05F);
                        this.blinkInTicks = BLINK_IN_DURATION_TICKS;
                        serverLevel.broadcastEntityEvent(this, EVENT_BLINK_IN);
                    }
                } else if (this.blinkInTicks > 0) {
                    this.blinkInTicks--;
                    if (this.blinkInTicks == 0) {
                        this.setBlinkPhasing(false);
                    }
                }
            }
        }

        if (this.isAlive() && this.isClimbing()) {
            Direction wallDir = this.findClimbedWallDirection();
            if (wallDir != null) {
                this.yBodyRot = Mth.rotLerp(0.40F, this.yBodyRot, wallDir.toYRot());
            }
        }

        if (this.level().isClientSide()) {
            this.tickClientVisuals();
        }
    }

    private void tickClientVisuals() {
        this.prevClimbMoveSpeed = this.currentClimbMoveSpeed;
        this.prevClimbVerticalDir = this.currentClimbVerticalDir;

        if (this.clientJawSnapTicks > 0) {
            this.clientJawSnapTicks--;
            if (this.clientJawSnapTicks == 0) {
                this.riftJawSnapAnimationState.stop();
            }
        }
        if (this.clientPetalFlareTicks > 0) {
            this.clientPetalFlareTicks--;
            if (this.clientPetalFlareTicks == 0) {
                this.petalFlareAnimationState.stop();
            }
        }
        if (this.clientBlinkOutTicks > 0) {
            this.clientBlinkOutTicks--;
            if (this.clientBlinkOutTicks == 0) {
                this.blinkOutAnimationState.stop();
            }
        }
        if (this.clientBlinkInTicks > 0) {
            this.clientBlinkInTicks--;
            if (this.clientBlinkInTicks == 0) {
                this.blinkInAnimationState.stop();
            }
        }
        if (this.clientClimbLedgeTicks > 0) {
            this.clientClimbLedgeTicks--;
            if (this.clientClimbLedgeTicks == 0) {
                this.climbLedgeAnimationState.stop();
            }
        }

        boolean climbingNow = this.isClimbing();
        double dx = this.getX() - this.xo;
        double dy = this.getY() - this.yo;
        double dz = this.getZ() - this.zo;

        if (climbingNow) {
            float raw3dSpeed = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            this.currentClimbMoveSpeed = Mth.lerp(0.45F, this.currentClimbMoveSpeed, raw3dSpeed);
            this.currentClimbVerticalDir = Mth.lerp(0.40F, this.currentClimbVerticalDir, (float) dy);

            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.climbLedgeAnimationState.stop();
            this.clientClimbLedgeTicks = 0;

            if (this.currentClimbMoveSpeed > 0.02F) {
                this.climbIdleAnimationState.stop();
                if (this.currentClimbVerticalDir < -0.025F) {
                    this.climbAnimationState.stop();
                    this.climbDownAnimationState.startIfStopped(this.tickCount);
                } else {
                    this.climbDownAnimationState.stop();
                    this.climbAnimationState.startIfStopped(this.tickCount);
                }
            } else {
                this.climbAnimationState.stop();
                this.climbDownAnimationState.stop();
                this.climbIdleAnimationState.startIfStopped(this.tickCount);
            }
        } else {
            this.currentClimbMoveSpeed = Mth.lerp(0.40F, this.currentClimbMoveSpeed, 0.0F);
            this.currentClimbVerticalDir = Mth.lerp(0.40F, this.currentClimbVerticalDir, 0.0F);
            this.climbIdleAnimationState.stop();
            this.climbAnimationState.stop();
            this.climbDownAnimationState.stop();

            // Trigger smooth rim pull-up when cresting from a sheer fissure wall onto level ground
            if (this.wasClientClimbing && this.onGround() && !this.isBlinkPhasing() && dy >= -0.08D) {
                this.clientClimbLedgeTicks = CLIMB_LEDGE_DURATION_TICKS;
                this.climbLedgeAnimationState.start(this.tickCount);
            }

            double horizSpeedSqr = dx * dx + dz * dz;
            if (horizSpeedSqr > 1.0E-4D || this.walkAnimation.speed() > 0.02F) {
                this.idleAnimationState.stop();
                this.walkAnimationState.startIfStopped(this.tickCount);
            } else {
                this.walkAnimationState.stop();
                this.idleAnimationState.startIfStopped(this.tickCount);
            }
        }
        this.wasClientClimbing = climbingNow;

        // Subtle ambient void motes drifting from dorsal bark inside dark alpine fissures
        if (this.isAlive() && this.tickCount % 14 == 0 && this.random.nextInt(3) == 0) {
            this.level().addParticle(
                    ParticleTypes.PORTAL,
                    this.getRandomX(0.35D),
                    this.getY() + 0.45D,
                    this.getRandomZ(0.35D),
                    (this.random.nextDouble() - 0.5D) * 0.05D,
                    0.02D,
                    (this.random.nextDouble() - 0.5D) * 0.05D
            );
        }
    }

    public float getClimbMoveSpeed(float partialTick) {
        return Math.max(0.0F, Mth.lerp(partialTick, this.prevClimbMoveSpeed, this.currentClimbMoveSpeed));
    }

    public float getClimbVerticalDir(float partialTick) {
        return Mth.lerp(partialTick, this.prevClimbVerticalDir, this.currentClimbVerticalDir);
    }

    // --- Spawn Rules (3.26 Void-Cracked Alpine — Any Light Level) ---

    private static boolean isThinCoverBlock(BlockState state) {
        if (state.is(Blocks.SNOW) || state.getBlock() instanceof SnowLayerBlock) {
            return true;
        }
        return !state.blocksMotion() && state.getFluidState().isEmpty() && !state.isAir();
    }

    public static boolean isMawLizardSpawnSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(BlockTags.DIRT)
                || state.is(Blocks.STONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return VOID_STONE_ID.equals(key)
                || FISSURED_VOID_ROCK_ID.equals(key)
                || AEGIS_PLATED_STONE_ID.equals(key)
                || VOID_SAND_TURF_ID.equals(key);
    }

    public static boolean checkMawLizardSpawnRules(
            EntityType<? extends PathfinderMob> type,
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
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (isThinCoverBlock(below) && level.getBlockState(belowPos.below()).blocksMotion()) {
            below = level.getBlockState(belowPos.below());
        }
        return isMawLizardSpawnSurface(below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (isThinCoverBlock(below) && level.getBlockState(belowPos.below()).blocksMotion()) {
            below = level.getBlockState(belowPos.below());
        }
        return isMawLizardSpawnSurface(below);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (VOID_STONE_ID.equals(key) || FISSURED_VOID_ROCK_ID.equals(key) || VOID_SAND_TURF_ID.equals(key)) {
            return 10.0F;
        }
        if (isMawLizardSpawnSurface(below)) {
            return 4.0F;
        }
        return 0.0F;
    }

    // --- Sounds ---

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.SNIFFER_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.CHERRY_WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CHERRY_WOOD_BREAK;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.CHERRY_WOOD_STEP, 0.25F, 1.15F);
    }

    // --- Custom Rift-Jaw Leap + Melee Attack Goal ---

    private static class RiftJawLeapAttackGoal extends MeleeAttackGoal {
        private final VoidRootMawLizardEntity lizard;

        RiftJawLeapAttackGoal(VoidRootMawLizardEntity lizard, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            super(lizard, speedModifier, followingTargetEvenIfNotSeen);
            this.lizard = lizard;
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.lizard.getTarget();
            if (target != null
                    && target.isAlive()
                    && !this.lizard.isBlinkPhasing()
                    && this.lizard.leapSnapCooldown <= 0
                    && this.lizard.onGround()) {
                double distSqr = this.lizard.distanceToSqr(target);
                if (distSqr >= 4.5D && distSqr <= 16.0D && this.lizard.hasLineOfSight(target)) {
                    Vec3 diff = new Vec3(target.getX() - this.lizard.getX(), 0.0D, target.getZ() - this.lizard.getZ());
                    double horiz = diff.horizontalDistance();
                    if (horiz > 1.0E-4D) {
                        Vec3 cur = this.lizard.getDeltaMovement();
                        this.lizard.setDeltaMovement(
                                cur.x * 0.2D + (diff.x / horiz) * 0.48D,
                                0.24D,
                                cur.z * 0.2D + (diff.z / horiz) * 0.48D
                        );
                        this.lizard.hasImpulse = true;
                        this.lizard.leapSnapCooldown = 45;
                        if (this.lizard.level() instanceof ServerLevel serverLevel) {
                            serverLevel.broadcastEntityEvent(this.lizard, EVENT_RIFT_JAW_SNAP);
                        }
                    }
                }
            }
        }
    }
}
