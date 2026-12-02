package ddraig.net.entropica.entity.boreal_mire_badger;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome23.RottenPeatBlock;
import ddraig.net.entropica.block.biome3.NecroticSlimePatchBlock;
import ddraig.net.entropica.client.renderer.boreal_mire_badger.BorealMireBadgerLegIK;
import ddraig.net.entropica.effect.MireWardMobEffect;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModEntityTypes;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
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
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Biome #23 (3.23 Boreal Heath) Signature Fauna — Boreal Mire-Badger (entropica:boreal_mire_badger).
 * Stocky neutral peat-burrowing mustelid attuned to Blight & Overgrowth Materia bogs:
 * - 38 HP (19 Hearts), 6 Armor, 2 Armor Toughness, immune to Poison, Wither, bog slowness,
 *   freeze, sweet berry thorns, & fall damage.
 * - When brushed with a Brush or fed Boreal Blight-Heather, mushrooms, or Sweet Berries (1200t / 60s CD),
 *   plays peat_dig_forage (82) or spore_coat_shake (84), purifies nearby Mud or Necrotic Slime Patches
 *   into Rotten Peat, pops 1-2x Rotten Peat (or 1x Soot-Veil Blight-Cap), and grants nearby players
 *   300 ticks (15s) of Mire-Ward!
 * - If provoked, unleashes a heavy foreclaw swipe & snort (Event 83).
 */
public class BorealMireBadgerEntity extends Animal implements NeutralMob {

    public static final int FORAGE_COOLDOWN_TICKS = 1200; // 60s

    // Full-body IK-baked animation durations matching BorealMireBadgerAnimations
    public static final int PEAT_DIG_FORAGE_DURATION_TICKS = 24;   // 1.20s
    public static final int CLAW_SWIPE_SNORT_DURATION_TICKS = 20;  // 1.00s
    public static final int SPORE_COAT_SHAKE_DURATION_TICKS = 24;  // 1.20s
    public static final int HURT_ANIM_DURATION_TICKS = 11;         // 0.55s
    public static final int DEATH_ANIM_DURATION_TICKS = 27;        // 1.35s

    public static final int LEG_FL = 0;
    public static final int LEG_FR = 1;
    public static final int LEG_BL = 2;
    public static final int LEG_BR = 3;

    // Verified Safe Entity Event IDs (82–86)
    public static final byte EVENT_PEAT_DIG_FORAGE = 82;
    public static final byte EVENT_CLAW_SWIPE_SNORT = 83;
    public static final byte EVENT_SPORE_COAT_SHAKE = 84;
    public static final byte EVENT_HURT = 85;
    public static final byte EVENT_DEATH = 86;

    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(14, 26);

    private static final ResourceLocation BOREAL_HEATHER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_heather");
    private static final ResourceLocation ROTTEN_PEAT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rotten_peat");
    private static final ResourceLocation SOOT_VEIL_BLIGHT_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "soot_veil_blight_cap");
    private static final ResourceLocation RIME_CAP_MUSHROOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rime_cap_mushroom");
    private static final ResourceLocation BARROW_FUNGAL_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_fungal_cap");
    private static final ResourceLocation BLIGHT_FUNGAL_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blight_fungal_cap");

    private static final EntityDataAccessor<Integer> DATA_FORAGE_COOLDOWN =
            SynchedEntityData.defineId(BorealMireBadgerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ANGER_TIME =
            SynchedEntityData.defineId(BorealMireBadgerEntity.class, EntityDataSerializers.INT);

    // All 7 keyframed AnimationStates matching BorealMireBadgerModel & BorealMireBadgerAnimations
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState peatDigForageAnimationState = new AnimationState();
    public final AnimationState clawSwipeSnortAnimationState = new AnimationState();
    public final AnimationState sporeCoatShakeAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    @Nullable
    private UUID persistentAngerTarget;
    private int clawSwipeCooldown = 0;
    private int ambientForageShakeCooldown = 180;
    private int serverActionLockTicks = 0;

    // Frame-rate-independent 20Hz smoothed world-terrain paw height deltas (in blocks relative to entity Y)
    private float prevClientIkBlend = 0.0F;
    private float currentClientIkBlend = 0.0F;
    private final float[] prevClientIkFootDeltas = new float[4];
    private final float[] currentClientIkFootDeltas = new float[4];

    public BorealMireBadgerEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_OTHER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 38.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.30D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 5.5D)
                .add(Attributes.STEP_HEIGHT, 1.15D)
                .add(Attributes.SAFE_FALL_DISTANCE, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 18.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FORAGE_COOLDOWN, 0);
        builder.define(DATA_ANGER_TIME, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.28D, true));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.05D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.15D, this::isBadgerTreatOrFlora, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.12D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.00D, 0.002F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, true));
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

    public int getForageCooldown() {
        return this.entityData.get(DATA_FORAGE_COOLDOWN);
    }

    public void setForageCooldown(int ticks) {
        this.entityData.set(DATA_FORAGE_COOLDOWN, Math.max(0, ticks));
    }

    // --- Persistence ---

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("ForageCooldown", Codec.INT, this.getForageCooldown());
        output.store("ClawSwipeCooldown", Codec.INT, this.clawSwipeCooldown);
        this.addPersistentAngerSaveData(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setForageCooldown(input.read("ForageCooldown", Codec.INT).orElse(0));
        this.clawSwipeCooldown = Math.max(0, input.read("ClawSwipeCooldown", Codec.INT).orElse(0));
        this.readPersistentAngerSaveData(this.level(), input);
    }

    // --- Peaceful Brushing, Feeding, Peat Purification & Breeding (Events 82 & 84) ---

    public static boolean matchesItem(ItemStack stack, ResourceLocation id) {
        if (stack.isEmpty()) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(id).map(stack::is).orElse(false);
    }

    public boolean isMushroomGift(ItemStack stack) {
        return stack.is(Items.BROWN_MUSHROOM)
                || stack.is(Items.RED_MUSHROOM)
                || matchesItem(stack, SOOT_VEIL_BLIGHT_CAP_ID)
                || matchesItem(stack, RIME_CAP_MUSHROOM_ID)
                || matchesItem(stack, BARROW_FUNGAL_CAP_ID)
                || matchesItem(stack, BLIGHT_FUNGAL_CAP_ID);
    }

    public boolean isBadgerTreatOrFlora(ItemStack stack) {
        return !stack.isEmpty()
                && (matchesItem(stack, BOREAL_HEATHER_ID)
                || isMushroomGift(stack)
                || stack.is(Items.SWEET_BERRIES));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return matchesItem(stack, BOREAL_HEATHER_ID)
                || stack.is(Items.BROWN_MUSHROOM)
                || stack.is(Items.SWEET_BERRIES);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isBrush = stack.is(Items.BRUSH);
        boolean isTreat = this.isBadgerTreatOrFlora(stack);

        if (this.isAlive() && !this.isAngry() && (isBrush || isTreat)) {
            boolean canForageGiftNow = !this.isBaby() && this.getForageCooldown() <= 0;
            if (isBrush && !canForageGiftNow) {
                return InteractionResult.PASS;
            }

            boolean willBreedViaSuper = !isBrush && this.isFood(stack) && !this.isBaby() && this.getAge() == 0 && this.canFallInLove();

            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.stopBeingAngry();
                byte eventId = isBrush ? EVENT_SPORE_COAT_SHAKE : EVENT_PEAT_DIG_FORAGE;
                this.serverActionLockTicks = isBrush ? SPORE_COAT_SHAKE_DURATION_TICKS : PEAT_DIG_FORAGE_DURATION_TICKS;
                this.getNavigation().stop();
                serverLevel.broadcastEntityEvent(this, eventId);
                this.heal(4.0F);

                serverLevel.playSound(null, this.getX(), this.getY() + 0.55D, this.getZ(),
                        isBrush ? SoundEvents.BRUSH_GENERIC : SoundEvents.ROOTED_DIRT_BREAK,
                        SoundSource.NEUTRAL, 0.90F, 1.02F);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.60D, this.getZ(),
                        SoundEvents.WOLF_SHAKE, SoundSource.NEUTRAL, 0.65F, 0.92F);

                serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                        this.getX(), this.getY() + 0.85D, this.getZ(),
                        16, 0.36D, 0.24D, 0.36D, 0.03D);
                serverLevel.sendParticles(ParticleTypes.HEART,
                        this.getX(), this.getY() + 0.90D, this.getZ(),
                        3, 0.26D, 0.18D, 0.26D, 0.02D);

                // Purify nearby Mud or Necrotic Slime Patch into rich Rotten Peat
                purifyNearbyMireIntoPeat(serverLevel, 2);

                // Grant nearby friendly players 15s (300 ticks) of Mire-Ward
                grantNearbyMireWard(serverLevel, 300);

                if (canForageGiftNow) {
                    this.setForageCooldown(FORAGE_COOLDOWN_TICKS);
                    dropForagedBogGift(serverLevel);
                }

                if (isBrush) {
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                    return InteractionResult.SUCCESS_SERVER;
                }

                if (!willBreedViaSuper) {
                    stack.consume(1, player);
                    if (this.isBaby()) {
                        this.ageUp(getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                    }
                    return InteractionResult.SUCCESS_SERVER;
                }
            } else if (isBrush || !willBreedViaSuper) {
                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(player, hand);
    }

    private void dropForagedBogGift(ServerLevel level) {
        if (this.random.nextFloat() < 0.25F) {
            Item blightCap = ModItems.SOOT_VEIL_BLIGHT_CAP_ITEM.isBound()
                    ? ModItems.SOOT_VEIL_BLIGHT_CAP_ITEM.get()
                    : BuiltInRegistries.ITEM.getOptional(SOOT_VEIL_BLIGHT_CAP_ID).orElse(null);
            if (blightCap != null) {
                this.spawnAtLocation(level, new ItemStack(blightCap, 1), 0.55F);
                return;
            }
        }
        Item peatItem = ModItems.ROTTEN_PEAT_ITEM.isBound()
                ? ModItems.ROTTEN_PEAT_ITEM.get()
                : BuiltInRegistries.ITEM.getOptional(ROTTEN_PEAT_ID).orElse(null);
        if (peatItem != null) {
            int count = 1 + this.random.nextInt(2); // 1-2x Rotten Peat
            this.spawnAtLocation(level, new ItemStack(peatItem, count), 0.55F);
        }
    }

    /**
     * Converts up to {@code maxConversions} nearby Mud blocks or Necrotic Slime Patches into Rotten Peat.
     */
    public int purifyNearbyMireIntoPeat(ServerLevel level, int maxConversions) {
        Block peatBlock = ModBlocks.ROTTEN_PEAT.isBound()
                ? ModBlocks.ROTTEN_PEAT.get()
                : BuiltInRegistries.BLOCK.getOptional(ROTTEN_PEAT_ID).orElse(null);
        if (peatBlock == null || maxConversions <= 0) {
            return 0;
        }
        BlockState peatState = peatBlock.defaultBlockState();
        BlockPos origin = this.blockPosition();
        int converted = 0;

        // First pass: purify hazardous Necrotic Slime Patches
        for (BlockPos check : BlockPos.betweenClosed(origin.offset(-3, -1, -3), origin.offset(3, 1, 3))) {
            if (converted >= maxConversions) {
                return converted;
            }
            BlockState st = level.getBlockState(check);
            if (st.getBlock() instanceof NecroticSlimePatchBlock
                    || (ModBlocks.NECROTIC_SLIME_PATCH.isBound() && st.is(ModBlocks.NECROTIC_SLIME_PATCH.get()))) {
                BlockPos soilPos = check.below();
                BlockState below = level.getBlockState(soilPos);
                if (below.is(Blocks.MUD)
                        || below.is(Blocks.DIRT)
                        || below.is(Blocks.COARSE_DIRT)
                        || below.is(Blocks.PODZOL)
                        || below.is(Blocks.GRASS_BLOCK)) {
                    level.removeBlock(check, false);
                    level.setBlock(soilPos, peatState, 3);
                } else {
                    level.setBlock(check, peatState, 3);
                }
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        check.getX() + 0.5D, check.getY() + 0.35D, check.getZ() + 0.5D,
                        6, 0.25D, 0.12D, 0.25D, 0.02D);
                converted++;
            }
        }

        // Second pass: aerate & enrich nearby Mud into Rotten Peat
        for (BlockPos check : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(2, 0, 2))) {
            if (converted >= maxConversions) {
                return converted;
            }
            BlockState st = level.getBlockState(check);
            if (st.is(Blocks.MUD)) {
                level.setBlock(check, peatState, 3);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        check.getX() + 0.5D, check.getY() + 1.05D, check.getZ() + 0.5D,
                        5, 0.25D, 0.10D, 0.25D, 0.02D);
                converted++;
            }
        }
        return converted;
    }

    private void grantNearbyMireWard(ServerLevel level, int durationTicks) {
        Holder<MobEffect> wardHolder = MireWardMobEffect.resolveHolder();
        if (wardHolder == null) {
            return;
        }
        AABB box = this.getBoundingBox().inflate(8.0D);
        for (Player nearby : level.getEntitiesOfClass(Player.class, box, p -> p.isAlive() && !p.isSpectator())) {
            nearby.addEffect(new MobEffectInstance(wardHolder, durationTicks, 0, false, true, true));
        }
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        if (ModEntityTypes.BOREAL_MIRE_BADGER.isBound()) {
            return ModEntityTypes.BOREAL_MIRE_BADGER.get().create(level, EntitySpawnReason.BREEDING);
        }
        return null;
    }

    // --- Immunities, Damage, Death & Claw Swipe Snort (Events 83, 85, 86) ---

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        if (effectInstance.is(MobEffects.POISON)
                || effectInstance.is(MobEffects.WITHER)
                || effectInstance.is(MobEffects.SLOWNESS)) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypes.FREEZE)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.FALL)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive()) {
            level.broadcastEntityEvent(this, EVENT_HURT);
        }
        return hurt;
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
                    ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getRandomX(0.32D),
                    this.getY() + 0.28D,
                    this.getRandomZ(0.32D),
                    0.0D, 0.015D, 0.0D
            );
        }
        if (this.deathTime >= DEATH_ANIM_DURATION_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.clawSwipeCooldown = 20;
        this.serverActionLockTicks = CLAW_SWIPE_SNORT_DURATION_TICKS;
        level.broadcastEntityEvent(this, EVENT_CLAW_SWIPE_SNORT);

        level.playSound(null, this.getX(), this.getY() + 0.55D, this.getZ(),
                SoundEvents.FOX_AGGRO, SoundSource.NEUTRAL, 0.95F, 0.72F);
        level.playSound(null, this.getX(), this.getY() + 0.55D, this.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.70F, 0.85F);

        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), damage);
        if (hit && target instanceof LivingEntity living) {
            Vec3 away = living.position().subtract(this.position());
            Vec3 horiz = new Vec3(away.x, 0.0D, away.z);
            Vec3 look = this.getLookAngle();
            horiz = horiz.lengthSqr() > 1.0E-4D ? horiz.normalize() : new Vec3(look.x, 0.0D, look.z);
            living.knockback(0.65D, -horiz.x, -horiz.z);
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 0));
        }
        return hit;
    }

    // --- Safe Custom Entity Events (82–86) & Tick Loop ---

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_PEAT_DIG_FORAGE) {
            this.clawSwipeSnortAnimationState.stop();
            this.sporeCoatShakeAnimationState.stop();
            this.hurtAnimationState.stop();
            this.peatDigForageAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_CLAW_SWIPE_SNORT) {
            this.peatDigForageAnimationState.stop();
            this.sporeCoatShakeAnimationState.stop();
            this.hurtAnimationState.stop();
            this.clawSwipeSnortAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_SPORE_COAT_SHAKE) {
            this.peatDigForageAnimationState.stop();
            this.clawSwipeSnortAnimationState.stop();
            this.hurtAnimationState.stop();
            this.sporeCoatShakeAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_HURT) {
            if (!this.clawSwipeSnortAnimationState.isStarted()
                    && !this.peatDigForageAnimationState.isStarted()
                    && !this.sporeCoatShakeAnimationState.isStarted()) {
                this.hurtAnimationState.start(this.tickCount);
            }
            return;
        }
        if (id == EVENT_DEATH) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.peatDigForageAnimationState.stop();
            this.clawSwipeSnortAnimationState.stop();
            this.sporeCoatShakeAnimationState.stop();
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

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            this.updatePersistentAnger(serverLevel, true);

            int forageCd = this.getForageCooldown();
            if (forageCd > 0) {
                this.setForageCooldown(forageCd - 1);
            }
            if (this.clawSwipeCooldown > 0) {
                this.clawSwipeCooldown--;
            }
            if (this.serverActionLockTicks > 0) {
                this.serverActionLockTicks--;
            }

            if (this.isAlive()) {
                if (this.ambientForageShakeCooldown > 0) {
                    this.ambientForageShakeCooldown--;
                } else {
                    boolean calm = this.onGround()
                            && !this.isAngry()
                            && this.getTarget() == null
                            && this.serverActionLockTicks <= 0
                            && this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D;
                    if (calm) {
                        this.ambientForageShakeCooldown = 260 + this.random.nextInt(220);
                        boolean dig = this.random.nextBoolean();
                        this.serverActionLockTicks = dig ? PEAT_DIG_FORAGE_DURATION_TICKS : SPORE_COAT_SHAKE_DURATION_TICKS;
                        serverLevel.broadcastEntityEvent(this, dig ? EVENT_PEAT_DIG_FORAGE : EVENT_SPORE_COAT_SHAKE);
                        if (dig) {
                            purifyNearbyMireIntoPeat(serverLevel, 1);
                        } else {
                            serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                                    this.getX(), this.getY() + 0.85D, this.getZ(),
                                    6, 0.24D, 0.16D, 0.24D, 0.02D);
                        }
                    } else {
                        this.ambientForageShakeCooldown = 80 + this.random.nextInt(60);
                    }
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientAnimationsAndTerrainIK();
        }
    }

    private void updateClientAnimationsAndTerrainIK() {
        if (this.isDeadOrDying()) {
            this.prevClientIkBlend = this.currentClientIkBlend;
            this.currentClientIkBlend = 0.0F;
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.peatDigForageAnimationState.stop();
            this.clawSwipeSnortAnimationState.stop();
            this.sporeCoatShakeAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }

        this.updateClientTerrainFootProbes();

        // Subtle chartreuse-olive dorsal spore motes
        if (this.tickCount % 12 == 0 && this.random.nextInt(3) == 0) {
            this.level().addParticle(
                    ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getRandomX(0.28D),
                    this.getY() + (this.isBaby() ? 0.45D : 0.85D),
                    this.getRandomZ(0.32D),
                    0.0D, 0.012D, 0.0D
            );
        }

        if (this.peatDigForageAnimationState.isStarted()
                && this.peatDigForageAnimationState.getTimeInMillis(this.tickCount) >= PEAT_DIG_FORAGE_DURATION_TICKS * 50L) {
            this.peatDigForageAnimationState.stop();
        }
        if (this.clawSwipeSnortAnimationState.isStarted()
                && this.clawSwipeSnortAnimationState.getTimeInMillis(this.tickCount) >= CLAW_SWIPE_SNORT_DURATION_TICKS * 50L) {
            this.clawSwipeSnortAnimationState.stop();
        }
        if (this.sporeCoatShakeAnimationState.isStarted()) {
            long elapsed = this.sporeCoatShakeAnimationState.getTimeInMillis(this.tickCount);
            if (elapsed >= 200L && elapsed <= 900L && this.tickCount % 3 == 0) {
                this.level().addParticle(
                        ParticleTypes.SPORE_BLOSSOM_AIR,
                        this.getRandomX(0.38D),
                        this.getY() + 0.72D + this.random.nextDouble() * 0.24D,
                        this.getRandomZ(0.38D),
                        (this.random.nextDouble() - 0.5D) * 0.04D,
                        0.03D,
                        (this.random.nextDouble() - 0.5D) * 0.04D
                );
            }
            if (elapsed >= SPORE_COAT_SHAKE_DURATION_TICKS * 50L) {
                this.sporeCoatShakeAnimationState.stop();
            }
        }
        if (this.hurtAnimationState.isStarted()
                && this.hurtAnimationState.getTimeInMillis(this.tickCount) >= HURT_ANIM_DURATION_TICKS * 50L) {
            this.hurtAnimationState.stop();
        }

        double horizSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        boolean moving = horizSpeedSqr > 1.5E-4D || this.walkAnimation.speed() > 0.04F;
        if (moving) {
            this.idleAnimationState.stop();
            this.walkAnimationState.startIfStopped(this.tickCount);
        } else {
            this.walkAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }
    }

    public float getSmoothedIkBlend(float partialTick) {
        if (this.isDeadOrDying() || this.deathTime > 0) {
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
                && (this.onGround() || Math.abs(this.getDeltaMovement().y) < 0.25D);

        if (lvl == null || !groundedOrStepping) {
            this.currentClientIkBlend = Mth.lerp(0.28F, this.currentClientIkBlend, 0.0F);
            for (int i = 0; i < 4; i++) {
                this.currentClientIkFootDeltas[i] = Mth.lerp(0.28F, this.currentClientIkFootDeltas[i], 0.0F);
            }
            return;
        }

        float scale = this.isBaby() ? 0.55F : 1.05F;
        float yawRad = this.yBodyRot * Mth.DEG_TO_RAD;
        float cosYaw = Mth.cos(yawRad);
        float sinYaw = Mth.sin(yawRad);

        // Exact BorealMireBadgerModel paw horizontal coordinates in blocks: (+leftX, +forwardZ)
        double frontLeft = (3.6D / 16.0D) * scale;
        double frontFwd = (5.3D / 16.0D) * scale;
        double hindLeft = (3.7D / 16.0D) * scale;
        double hindFwd = -(5.6D / 16.0D) * scale;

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
            if (diff <= 0.95D && diff >= -0.95D) {
                BlockPos headSpace = BlockPos.containing(worldX, topY + 0.08D, worldZ);
                VoxelShape aboveShape = level.getBlockState(headSpace).getCollisionShape(level, headSpace);
                if (!aboveShape.isEmpty() && aboveShape.max(Direction.Axis.Y, fracX, fracZ) > 0.70D
                        && headSpace.getY() > checkPos.getY()) {
                    continue;
                }
                return BorealMireBadgerLegIK.clampFootDeltaBlocks((float) diff);
            }
        }
        return null;
    }

    // --- Spawn Rules & Walk Preferences ---

    public static boolean isValidHeathBadgerSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return state.getBlock() instanceof RottenPeatBlock
                || (ModBlocks.ROTTEN_PEAT.isBound() && state.is(ModBlocks.ROTTEN_PEAT.get()))
                || (ModBlocks.NECROTIC_SOIL.isBound() && state.is(ModBlocks.NECROTIC_SOIL.get()))
                || (ModBlocks.BARROW_MOSS.isBound() && state.is(ModBlocks.BARROW_MOSS.get()))
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MUD)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.GRAVEL)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON);
    }

    public static boolean checkBorealMireBadgerSpawnRules(
            EntityType<? extends BorealMireBadgerEntity> type,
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
        if (isValidHeathBadgerSurface(belowState)) {
            return true;
        }
        if ((!belowState.blocksMotion() || belowState.getBlock() instanceof NecroticSlimePatchBlock)
                && isValidHeathBadgerSurface(level.getBlockState(below.below()))) {
            return true;
        }
        return false;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos below = this.blockPosition().below();
        if (isValidHeathBadgerSurface(level.getBlockState(below))) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        if (below.getBlock() instanceof RottenPeatBlock
                || (ModBlocks.ROTTEN_PEAT.isBound() && below.is(ModBlocks.ROTTEN_PEAT.get()))) {
            return 12.0F;
        }
        if (below.is(Blocks.MUD) || below.is(Blocks.PODZOL) || below.is(Blocks.MOSS_BLOCK)) {
            return 8.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    // --- Sounds ---

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isAngry() ? SoundEvents.FOX_AGGRO : SoundEvents.FOX_SNIFF;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return this.isBaby() ? 1.22F : 0.72F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ROOTED_DIRT_STEP, 0.28F, 0.92F);
    }
}
