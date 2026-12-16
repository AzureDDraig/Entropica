package ddraig.net.entropica.entity.lichen_back_badger;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * M3 — Lichen-Back Badger ({@code entropica:lichen_back_badger}, Canonical Fauna 28).
 * Squat neutral stone-and-lichen forest digger native to {@code 4.47 Amber Glade} ({@code Entropica - Fauna.md}):
 * <ul>
 *   <li><b>Stats</b>: {@code 36.0} Health ({@code 18} hearts), {@code 0.26} Speed, {@code 6.0} Claw Swipe Damage, {@code 4.0} Stone Armor.</li>
 *   <li><b>Claw Swipe &amp; Moss/Dirt Kick-Up</b>: Neutral unless provoked; swipes with front claws for {@code 6.0}
 *       damage and kicks up moss &amp; dirt particles when attacked or striking, slowing the attacker ({@code Slowness I}).</li>
 *   <li><b>Turf Foraging Dig Cycle ({@code dig_in -> dig_hold -> dig_out})</b>: Periodically roots through leafy/mossy
 *       glade turf to forage insects using its 3-stage Blockbench digging animations.</li>
 *   <li><b>Drops</b>: {@code 1–2} {@code entropica:lichen_coated_claw} + {@code 2–3} Average Overgrowth Essence.</li>
 * </ul>
 */
public class LichenBackBadgerEntity extends PathfinderMob {

    public static final int DIG_PHASE_NONE = 0;
    public static final int DIG_PHASE_IN = 1;
    public static final int DIG_PHASE_HOLD = 2;
    public static final int DIG_PHASE_OUT = 3;

    public static final int DIG_IN_TICKS = 27;
    public static final int DIG_HOLD_TICKS = 48;
    public static final int DIG_OUT_TICKS = 26;

    private static final byte EVENT_ATTACK = 4;

    private static final EntityDataAccessor<Integer> DIG_PHASE =
            SynchedEntityData.defineId(LichenBackBadgerEntity.class, EntityDataSerializers.INT);

    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");
    private static final ResourceLocation OVERGROWN_AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_aureate_calcite");

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState digInAnimationState = new AnimationState();
    public final AnimationState digHoldAnimationState = new AnimationState();
    public final AnimationState digOutAnimationState = new AnimationState();

    private int digCooldown = 200;
    private int digPhaseTicks = 0;
    private int clientLastDigPhase = DIG_PHASE_NONE;

    public LichenBackBadgerEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.22D, true));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.10D, LichenBackBadgerEntity::isBadgerFavoriteFood, false));
        this.goalSelector.addGoal(3, new BadgerTurfDigGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.90D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DIG_PHASE, DIG_PHASE_NONE);
    }

    public int getDigPhase() {
        return this.entityData.get(DIG_PHASE);
    }

    public void setDigPhase(int phase) {
        this.entityData.set(DIG_PHASE, phase);
    }

    public static boolean isBadgerFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.BROWN_MUSHROOM)
                || stack.is(Items.RED_MUSHROOM)
                || stack.is(Items.BEETROOT)
                || stack.is(Items.SWEET_BERRIES));
    }

    public static boolean isBadgerDigTurf(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.COARSE_DIRT)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return VITAE_MOSS_ID.equals(key)
                || OVERGROWN_STONE_ID.equals(key)
                || OVERGROWN_AUREATE_CALCITE_ID.equals(key);
    }

    public static boolean isBadgerSpawnGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return isBadgerDigTurf(state)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.STONE)
                || state.is(Blocks.GRAVEL)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON);
    }

    public static boolean checkLichenBackBadgerSpawnRules(
            EntityType<? extends PathfinderMob> type,
            LevelAccessor level,
            EntitySpawnReason reason,
            BlockPos pos,
            RandomSource random
    ) {
        if (EntitySpawnReason.isSpawner(reason)
                || reason == EntitySpawnReason.SPAWN_ITEM_USE
                || reason == EntitySpawnReason.COMMAND) {
            return true;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            below = level.getBlockState(belowPos.below());
        }
        return isBadgerSpawnGround(below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            below = level.getBlockState(belowPos.below());
        }
        return isBadgerSpawnGround(below) || super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return isBadgerDigTurf(level.getBlockState(pos.below())) ? 10.0F : 2.0F;
    }

    public void kickUpMossAndDirtCloud(ServerLevel level, @Nullable LivingEntity slowTarget) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()),
                this.getX(), this.getY() + 0.35D, this.getZ(),
                14, 0.45D, 0.25D, 0.45D, 0.06D);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()),
                this.getX(), this.getY() + 0.30D, this.getZ(),
                12, 0.45D, 0.20D, 0.45D, 0.06D);
        level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                SoundEvents.ROOTED_DIRT_BREAK, SoundSource.NEUTRAL, 0.85F, 0.92F);
        if (slowTarget != null && slowTarget.isAlive() && this.distanceToSqr(slowTarget) <= 20.25D) {
            slowTarget.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0, false, true, true));
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) {
            this.setDigPhase(DIG_PHASE_NONE);
            this.digPhaseTicks = 0;
            LivingEntity attacker = source.getEntity() instanceof LivingEntity liv ? liv : null;
            kickUpMossAndDirtCloud(level, attacker);
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.setDigPhase(DIG_PHASE_NONE);
        this.digPhaseTicks = 0;
        level.broadcastEntityEvent(this, EVENT_ATTACK);
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), damage);
        if (hit && target instanceof LivingEntity living) {
            double dx = this.getX() - living.getX();
            double dz = this.getZ() - living.getZ();
            living.knockback(0.55D, dx, dz);
            kickUpMossAndDirtCloud(level, living);
        }
        return hit;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (isBadgerFavoriteFood(held) && this.getHealth() < this.getMaxHealth()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                held.consume(1, player);
                this.heal(5.0F);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.45D, this.getZ(),
                        SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.9F, 0.95F);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.70D, this.getZ(),
                        7, 0.35D, 0.25D, 0.35D, 0.02D);
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.digInAnimationState.stop();
            this.digHoldAnimationState.stop();
            this.digOutAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    public void startDigCycle() {
        this.setDigPhase(DIG_PHASE_IN);
        this.digPhaseTicks = DIG_IN_TICKS;
        this.digCooldown = 240 + this.random.nextInt(220);
        this.getNavigation().stop();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.getTarget() != null && this.getTarget().isAlive()) {
                if (this.getDigPhase() != DIG_PHASE_NONE) {
                    this.setDigPhase(DIG_PHASE_NONE);
                    this.digPhaseTicks = 0;
                }
            } else {
                int phase = this.getDigPhase();
                if (phase != DIG_PHASE_NONE) {
                    this.getNavigation().stop();
                    this.digPhaseTicks--;
                    if (phase == DIG_PHASE_HOLD && this.digPhaseTicks % 10 == 0) {
                        BlockState below = serverLevel.getBlockState(this.blockPosition().below());
                        BlockState pBlock = below.isAir() ? Blocks.MOSS_BLOCK.defaultBlockState() : below;
                        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, pBlock),
                                this.getX(), this.getY() + 0.18D, this.getZ(),
                                7, 0.30D, 0.12D, 0.30D, 0.04D);
                        serverLevel.playSound(null, this.getX(), this.getY() + 0.25D, this.getZ(),
                                SoundEvents.ROOTED_DIRT_STEP, SoundSource.NEUTRAL, 0.7F, 0.95F);
                    }
                    if (this.digPhaseTicks <= 0) {
                        if (phase == DIG_PHASE_IN) {
                            this.setDigPhase(DIG_PHASE_HOLD);
                            this.digPhaseTicks = DIG_HOLD_TICKS;
                        } else if (phase == DIG_PHASE_HOLD) {
                            this.heal(3.0F);
                            this.setDigPhase(DIG_PHASE_OUT);
                            this.digPhaseTicks = DIG_OUT_TICKS;
                        } else {
                            this.setDigPhase(DIG_PHASE_NONE);
                        }
                    }
                } else if (this.digCooldown > 0) {
                    this.digCooldown--;
                }
            }
        } else {
            if (this.attackAnimationState.isStarted()
                    && this.attackAnimationState.getTimeInMillis(this.tickCount) >= 1350L) {
                this.attackAnimationState.stop();
            }
            int phase = this.getDigPhase();
            if (phase != this.clientLastDigPhase) {
                this.digInAnimationState.stop();
                this.digHoldAnimationState.stop();
                this.digOutAnimationState.stop();
                if (phase == DIG_PHASE_IN) {
                    this.digInAnimationState.start(this.tickCount);
                } else if (phase == DIG_PHASE_HOLD) {
                    this.digHoldAnimationState.start(this.tickCount);
                } else if (phase == DIG_PHASE_OUT) {
                    this.digOutAnimationState.start(this.tickCount);
                }
                this.clientLastDigPhase = phase;
            }
            if (phase == DIG_PHASE_NONE) {
                boolean moving = this.walkAnimation.isMoving() && this.walkAnimation.speed() > 0.02F;
                if (moving) {
                    this.idleAnimationState.stop();
                    this.walkAnimationState.startIfStopped(this.tickCount);
                } else {
                    this.walkAnimationState.stop();
                    this.idleAnimationState.startIfStopped(this.tickCount);
                }
            } else {
                this.walkAnimationState.stop();
                this.idleAnimationState.stop();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("DigCooldown", Codec.INT, this.digCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.digCooldown = input.read("DigCooldown", Codec.INT).orElse(200);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PANDA_SNEEZE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.25F + (this.random.nextFloat() - 0.5F) * 0.16F;
    }

    static final class BadgerTurfDigGoal extends Goal {
        private final LichenBackBadgerEntity badger;

        BadgerTurfDigGoal(LichenBackBadgerEntity badger) {
            this.badger = badger;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.badger.getTarget() != null
                    || this.badger.getDigPhase() != DIG_PHASE_NONE
                    || this.badger.digCooldown > 0
                    || !this.badger.onGround()
                    || this.badger.getRandom().nextInt(14) != 0) {
                return false;
            }
            return isBadgerDigTurf(this.badger.level().getBlockState(this.badger.blockPosition().below()));
        }

        @Override
        public boolean canContinueToUse() {
            return this.badger.getTarget() == null && this.badger.getDigPhase() != DIG_PHASE_NONE;
        }

        @Override
        public void start() {
            this.badger.startDigCycle();
        }
    }
}
