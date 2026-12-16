package ddraig.net.entropica.entity.sylvan_bark_boar;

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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Shearable;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * M3 — Sylvan Bark-Boar ({@code entropica:sylvan_bark_boar}, Canonical Fauna 27).
 * Sturdy neutral white-birch-bark woodland boar crowned with three living birch saplings on its mossy back,
 * native to {@code 4.46 Shimmering Glade}:
 * <ul>
 *   <li><b>Stats</b>: {@code 40.0} Health, {@code 0.25} Speed, {@code 7.0} Attack Damage, {@code 4.0} Armor,
 *       {@code 0.45} Knockback Resistance, {@code 1.0} Step Height.</li>
 *   <li><b>Forest Turf Grazing ({@code GRAZE})</b>: Periodically roots and grazes on grass or moss turf
 *       ({@code 2.8s} {@code GRAZE} animation), healing {@code 4.0F} HP and regrowing its three dorsal saplings
 *       ({@code sapling_1..3} bone groups).</li>
 *   <li><b>Peaceful Shearing</b>: Right-clicking with {@link Items#SHEARS} harmlessly harvests
 *       {@code 1-2} {@link Items#BIRCH_SAPLING} + {@code 1} {@code entropica:sylvan_boar_hide}.</li>
 *   <li><b>Defensive Tusk Charge ({@code CHARGE} / {@code ATTACK})</b>: Peaceful unless provoked; charges swiftly
 *       ({@code CHARGE} animation) and rams attackers with {@code ATTACK} ({@code 7.0} damage + heavy knockback).</li>
 * </ul>
 */
public class SylvanBarkBoarEntity extends PathfinderMob implements Shearable {

    public static final int DEFAULT_SAPLING_REGROW_TICKS = 2400; // 2 minutes fallback
    public static final int GRAZE_DURATION_TICKS = 56;           // 2.80s
    public static final int ATTACK_DURATION_TICKS = 26;          // 1.30s

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_GRAZE = 76;

    private static final EntityDataAccessor<Boolean> HAS_SAPLINGS =
            SynchedEntityData.defineId(SylvanBarkBoarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHARGING =
            SynchedEntityData.defineId(SylvanBarkBoarEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation SYLVAN_BOAR_HIDE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sylvan_boar_hide");
    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");
    private static final ResourceLocation OVERGROWN_AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_aureate_calcite");

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState chargeAnimationState = new AnimationState();
    public final AnimationState grazeAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();

    private int saplingRegrowCooldown = 0;
    private int grazeTimer = 220;
    private int grazeTicksRemaining = 0;

    public SylvanBarkBoarEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 7;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 22.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_SAPLINGS, true);
        builder.define(CHARGING, false);
    }

    public boolean hasSaplings() {
        return this.entityData.get(HAS_SAPLINGS);
    }

    public void setHasSaplings(boolean hasSaplings) {
        this.entityData.set(HAS_SAPLINGS, hasSaplings);
    }

    public boolean isCharging() {
        return this.entityData.get(CHARGING);
    }

    public void setCharging(boolean charging) {
        this.entityData.set(CHARGING, charging);
    }

    public static boolean isBoarFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.CARROT)
                || stack.is(Items.POTATO)
                || stack.is(Items.BEETROOT)
                || stack.is(Items.APPLE)
                || stack.is(Items.BIRCH_SAPLING));
    }

    public static boolean isBoarGrazeTurf(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.PODZOL)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return VITAE_MOSS_ID.equals(key)
                || OVERGROWN_STONE_ID.equals(key)
                || OVERGROWN_AUREATE_CALCITE_ID.equals(key);
    }

    public static boolean isBoarSpawnGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return isBoarGrazeTurf(state)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON);
    }

    public static boolean checkSylvanBarkBoarSpawnRules(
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
        return isBoarSpawnGround(below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            below = level.getBlockState(belowPos.below());
        }
        if (isBoarSpawnGround(below)) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        if (isBoarGrazeTurf(below)) {
            return 10.0F;
        }
        if (isBoarSpawnGround(below)) {
            return 4.0F;
        }
        return 0.0F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BoarChargeMeleeGoal(this, 1.32D));
        this.goalSelector.addGoal(2, new SylvanBoarGrazeGoal(this));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.10D, SylvanBarkBoarEntity::isBoarFavoriteFood, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.92D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.5F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby() && this.hasSaplings();
    }

    @Override
    public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears) {
        level.playSound(null, this, SoundEvents.MOOSHROOM_SHEAR, soundSource, 1.0F, 1.0F);
        this.setHasSaplings(false);
        this.saplingRegrowCooldown = DEFAULT_SAPLING_REGROW_TICKS;
        this.grazeTimer = Math.min(this.grazeTimer, 140);

        int saplings = 1 + this.random.nextInt(2); // 1-2 Birch Saplings
        for (int i = 0; i < saplings; i++) {
            this.spawnShearedItem(level, new ItemStack(Items.BIRCH_SAPLING, 1));
        }

        Item hideItem = BuiltInRegistries.ITEM.getOptional(SYLVAN_BOAR_HIDE_ID).orElse(Items.LEATHER);
        this.spawnShearedItem(level, new ItemStack(hideItem, 1));

        level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BIRCH_LEAVES.defaultBlockState()),
                this.getX(), this.getY() + 1.05D, this.getZ(),
                14, 0.40D, 0.25D, 0.40D, 0.05D);
    }

    private void spawnShearedItem(ServerLevel level, ItemStack stack) {
        ItemEntity drop = this.spawnAtLocation(level, stack, 0.85F);
        if (drop != null) {
            drop.setDeltaMovement(drop.getDeltaMovement().add(
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.08D,
                    this.random.nextFloat() * 0.05D,
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.08D
            ));
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);

        if (held.is(Items.SHEARS)) {
            if (this.level() instanceof ServerLevel serverLevel && this.readyForShearing()) {
                this.shear(serverLevel, SoundSource.PLAYERS, held);
                this.gameEvent(GameEvent.SHEAR, player);
                held.hurtAndBreak(1, player, hand.asEquipmentSlot());
                return InteractionResult.SUCCESS_SERVER;
            }
            if (this.level().isClientSide() && this.readyForShearing()) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }

        if (isBoarFavoriteFood(held) && (this.getHealth() < this.getMaxHealth() || !this.hasSaplings())) {
            if (this.level() instanceof ServerLevel serverLevel) {
                held.consume(1, player);
                this.heal(5.0F);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.65D, this.getZ(),
                        SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.95F, 0.95F);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.95D, this.getZ(),
                        8, 0.45D, 0.25D, 0.45D, 0.02D);
                this.startGrazeAction(serverLevel);
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    public void startGrazeAction(ServerLevel serverLevel) {
        this.grazeTicksRemaining = GRAZE_DURATION_TICKS;
        this.grazeTimer = 240 + this.random.nextInt(200);
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_GRAZE);
        serverLevel.playSound(null, this.getX(), this.getY() + 0.45D, this.getZ(),
                SoundEvents.GRASS_STEP, SoundSource.NEUTRAL, 0.85F, 0.90F);
    }

    public void regrowSaplings(ServerLevel serverLevel) {
        if (!this.hasSaplings()) {
            this.setHasSaplings(true);
            this.saplingRegrowCooldown = 0;
            serverLevel.playSound(null, this.getX(), this.getY() + 0.85D, this.getZ(),
                    SoundEvents.BONE_MEAL_USE, SoundSource.NEUTRAL, 0.85F, 1.05F);
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    this.getX(), this.getY() + 1.10D, this.getZ(),
                    12, 0.45D, 0.25D, 0.45D, 0.02D);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_ATTACK);

        Vec3 dir = target.position().subtract(this.position());
        double horizLen = Math.hypot(dir.x, dir.z);
        if (horizLen > 1.0E-4D) {
            this.setDeltaMovement(this.getDeltaMovement().add(
                    (dir.x / horizLen) * 0.26D,
                    0.08D,
                    (dir.z / horizLen) * 0.26D
            ));
            this.hasImpulse = true;
        }

        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), damage);
        if (hit && target instanceof LivingEntity living) {
            double dx = this.getX() - living.getX();
            double dz = this.getZ() - living.getZ();
            living.knockback(1.05D, dx, dz);
            Vec3 vel = living.getDeltaMovement();
            living.setDeltaMovement(vel.x, Math.max(vel.y, 0.20D), vel.z);

            level.playSound(null, this.getX(), this.getY() + 0.70D, this.getZ(),
                    SoundEvents.HOGLIN_ATTACK, SoundSource.NEUTRAL, 0.85F, 1.05F);
            level.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BIRCH_LOG.defaultBlockState()),
                    living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ(),
                    12, 0.35D, 0.30D, 0.35D, 0.06D);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.grazeAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_GRAZE) {
            this.attackAnimationState.stop();
            this.grazeAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            boolean hasAggro = this.getTarget() != null && this.getTarget().isAlive();
            this.setCharging(hasAggro);

            if (this.grazeTicksRemaining > 0) {
                if (hasAggro) {
                    this.grazeTicksRemaining = 0;
                } else {
                    this.grazeTicksRemaining--;
                    this.getNavigation().stop();

                    if (this.grazeTicksRemaining == 34 || this.grazeTicksRemaining == 18) {
                        BlockState below = serverLevel.getBlockState(this.blockPosition().below());
                        BlockState particleBlock = below.isAir() ? Blocks.GRASS_BLOCK.defaultBlockState() : below;
                        serverLevel.sendParticles(
                                new BlockParticleOption(ParticleTypes.BLOCK, particleBlock),
                                this.getX(), this.getY() + 0.20D, this.getZ(),
                                8, 0.40D, 0.15D, 0.40D, 0.05D);
                    }
                    if (this.grazeTicksRemaining == 12) {
                        this.heal(4.0F);
                        BlockPos belowPos = this.blockPosition().below();
                        BlockState below = serverLevel.getBlockState(belowPos);
                        if (below.is(Blocks.GRASS_BLOCK)
                                && serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                                && this.random.nextFloat() < 0.20F) {
                            serverLevel.setBlockAndUpdate(belowPos, Blocks.DIRT.defaultBlockState());
                        }
                        this.regrowSaplings(serverLevel);
                    }
                }
            } else {
                if (!this.hasSaplings()) {
                    if (this.saplingRegrowCooldown > 0) {
                        this.saplingRegrowCooldown--;
                    }
                    if (this.saplingRegrowCooldown <= 0) {
                        this.regrowSaplings(serverLevel);
                    }
                }
                if (!hasAggro && this.grazeTimer > 0) {
                    this.grazeTimer--;
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientAnimations();
        }
    }

    private void updateClientAnimations() {
        if (!this.isAlive()) {
            return;
        }
        if (this.attackAnimationState.isStarted()
                && this.attackAnimationState.getTimeInMillis(this.tickCount) >= 1300L) {
            this.attackAnimationState.stop();
        }
        if (this.grazeAnimationState.isStarted()
                && this.grazeAnimationState.getTimeInMillis(this.tickCount) >= 2800L) {
            this.grazeAnimationState.stop();
        }

        boolean moving = this.walkAnimation.isMoving() && this.walkAnimation.speed() > 0.02F;
        if (moving) {
            this.idleAnimationState.stop();
            if (this.isCharging()) {
                this.walkAnimationState.stop();
                this.chargeAnimationState.startIfStopped(this.tickCount);
            } else {
                this.chargeAnimationState.stop();
                this.walkAnimationState.startIfStopped(this.tickCount);
            }
        } else {
            this.walkAnimationState.stop();
            this.chargeAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }

        if (this.hasSaplings() && this.random.nextInt(30) == 0) {
            this.level().addParticle(
                    ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getRandomX(0.55D),
                    this.getY() + 1.05D + this.random.nextDouble() * 0.30D,
                    this.getRandomZ(0.55D),
                    0.0D, -0.01D, 0.0D
            );
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("HasSaplings", Codec.BOOL, this.hasSaplings());
        output.store("SaplingRegrowCooldown", Codec.INT, this.saplingRegrowCooldown);
        output.store("GrazeTimer", Codec.INT, this.grazeTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setHasSaplings(input.read("HasSaplings", Codec.BOOL).orElse(true));
        this.saplingRegrowCooldown = input.read("SaplingRegrowCooldown", Codec.INT).orElse(0);
        this.grazeTimer = input.read("GrazeTimer", Codec.INT).orElse(220);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.HOGLIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.65F;
    }

    @Override
    public float getVoicePitch() {
        return 0.92F + (this.random.nextFloat() - 0.5F) * 0.16F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOOD_STEP, 0.35F, 0.88F);
    }

    static final class BoarChargeMeleeGoal extends MeleeAttackGoal {
        private final SylvanBarkBoarEntity boar;

        BoarChargeMeleeGoal(SylvanBarkBoarEntity boar, double speedModifier) {
            super(boar, speedModifier, true);
            this.boar = boar;
        }

        @Override
        public void start() {
            super.start();
            this.boar.setCharging(true);
        }

        @Override
        public void stop() {
            super.stop();
            this.boar.setCharging(false);
        }
    }

    static final class SylvanBoarGrazeGoal extends Goal {
        private final SylvanBarkBoarEntity boar;

        SylvanBoarGrazeGoal(SylvanBarkBoarEntity boar) {
            this.boar = boar;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.boar.getTarget() != null
                    || this.boar.grazeTimer > 0
                    || this.boar.grazeTicksRemaining > 0
                    || !this.boar.onGround()) {
                return false;
            }
            if (this.boar.hasSaplings() && this.boar.getRandom().nextInt(16) != 0) {
                return false;
            }
            BlockState below = this.boar.level().getBlockState(this.boar.blockPosition().below());
            return isBoarGrazeTurf(below);
        }

        @Override
        public boolean canContinueToUse() {
            return this.boar.getTarget() == null && this.boar.grazeTicksRemaining > 0;
        }

        @Override
        public void start() {
            if (this.boar.level() instanceof ServerLevel serverLevel) {
                this.boar.startGrazeAction(serverLevel);
            }
        }
    }
}
