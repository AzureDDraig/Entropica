package ddraig.net.entropica.entity.sylvan_bramble_fox;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * M1 — Sylvan Bramble-Fox ({@code entropica:sylvan_bramble_fox}, Canonical Fauna 29).
 * Fast, neutral birch-and-moss woodland runner native to {@code 4.47 Amber Glade}:
 * <ul>
 *   <li><b>Stats</b>: {@code 28.0} Health ({@code 14} hearts), {@code 0.33} Movement Speed, {@code 4.0} Attack Damage.</li>
 *   <li><b>30% Melee Dodge ({@code dodge})</b>: {@code 30%} chance to dodge incoming physical melee attacks by
 *       leaping backward ({@code 1.08s} {@code dodge} animation).</li>
 *   <li><b>Tail-Thorn Whip ({@code attack})</b>: Neutral unless provoked; whips its leafy tail to shoot small
 *       wooden thorns dealing {@code 4.0} physical damage ({@code 1.25s} {@code attack} animation).</li>
 *   <li><b>Drops &amp; Peaceful Shearing</b>: Yields {@code entropica:sylvan_thorn_fur} (+ {@code 2-3} Average
 *       Overgrowth Essence on death per {@code Sylvan Bramble-Fox.md}).</li>
 * </ul>
 */
public class SylvanBrambleFoxEntity extends PathfinderMob implements Shearable {

    public static final int COAT_LEAFY = 0;
    public static final int COAT_BIRCH = 1;
    public static final float MELEE_DODGE_CHANCE = 0.30F;
    public static final float THORN_DAMAGE = 4.0F;
    public static final int SHEAR_REGROW_TICKS = 3600; // 3 minutes

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_DODGE = 77;

    private static final EntityDataAccessor<Integer> COAT_VARIANT =
            SynchedEntityData.defineId(SylvanBrambleFoxEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RUNNING =
            SynchedEntityData.defineId(SylvanBrambleFoxEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SHEARED =
            SynchedEntityData.defineId(SylvanBrambleFoxEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation SYLVAN_THORN_FUR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sylvan_thorn_fur");
    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");
    private static final ResourceLocation OVERGROWN_AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_aureate_calcite");

    private static final DustParticleOptions THORN_BROWN_DUST = new DustParticleOptions(0x854D0E, 0.72F);
    private static final DustParticleOptions LEAF_GREEN_DUST = new DustParticleOptions(0x16A34A, 0.65F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState runAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState dodgeAnimationState = new AnimationState();

    private int dodgeCooldownTicks = 0;
    private int shearRegrowTicks = 0;

    public SylvanBrambleFoxEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 28.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TailThornWhipGoal(this));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.15D, SylvanBrambleFoxEntity::isFoxFavoriteFood, false));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.95D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COAT_VARIANT, COAT_LEAFY);
        builder.define(RUNNING, false);
        builder.define(SHEARED, false);
    }

    public int getCoatVariant() {
        return Mth.clamp(this.entityData.get(COAT_VARIANT), 0, 1);
    }

    public void setCoatVariant(int variant) {
        this.entityData.set(COAT_VARIANT, Mth.clamp(variant, 0, 1));
    }

    public boolean isRunning() {
        return this.entityData.get(RUNNING);
    }

    public void setRunning(boolean running) {
        this.entityData.set(RUNNING, running);
    }

    public boolean isSheared() {
        return this.entityData.get(SHEARED);
    }

    public void setSheared(boolean sheared) {
        this.entityData.set(SHEARED, sheared);
    }

    public static boolean isFoxFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES));
    }

    public static boolean isFoxSpawnGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return VITAE_MOSS_ID.equals(key)
                || OVERGROWN_STONE_ID.equals(key)
                || OVERGROWN_AUREATE_CALCITE_ID.equals(key);
    }

    public static boolean checkSylvanBrambleFoxSpawnRules(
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
        return isFoxSpawnGround(below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            below = level.getBlockState(belowPos.below());
        }
        return isFoxSpawnGround(below) || super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return isFoxSpawnGround(level.getBlockState(pos.below())) ? 10.0F : 0.0F;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        // Default Leafy-Brush & Moss coat (70%) in Amber Glade, 30% Birch-Bark & Thorn coat
        this.setCoatVariant(level.getRandom().nextFloat() < 0.70F ? COAT_LEAFY : COAT_BIRCH);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // 30% chance to dodge physical melee attacks by leaping backward (Sylvan Bramble-Fox.md)
        if (this.isAlive()
                && this.dodgeCooldownTicks <= 0
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !source.is(DamageTypeTags.IS_PROJECTILE)
                && !source.is(DamageTypeTags.IS_EXPLOSION)
                && !source.is(DamageTypeTags.IS_FIRE)
                && source.getDirectEntity() instanceof LivingEntity attacker
                && source.getDirectEntity() == source.getEntity()
                && this.random.nextFloat() < MELEE_DODGE_CHANCE) {
            performBackwardDodgeLeap(level, attacker);
            this.setTarget(attacker);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    public void performBackwardDodgeLeap(ServerLevel level, LivingEntity attacker) {
        this.dodgeCooldownTicks = 18;
        level.broadcastEntityEvent(this, EVENT_DODGE);
        Vec3 away = this.position().subtract(attacker.position());
        double len = Math.hypot(away.x, away.z);
        double dx = len > 1.0E-4D ? away.x / len : -Math.sin(this.getYRot() * Mth.DEG_TO_RAD);
        double dz = len > 1.0E-4D ? away.z / len : Math.cos(this.getYRot() * Mth.DEG_TO_RAD);
        this.setDeltaMovement(dx * 0.72D, 0.32D, dz * 0.72D);
        this.hasImpulse = true;
        this.fallDistance = 0.0F;
        level.playSound(null, this.getX(), this.getY() + 0.45D, this.getZ(),
                SoundEvents.FOX_TELEPORT, SoundSource.NEUTRAL, 0.75F, 1.32F);
        level.sendParticles(LEAF_GREEN_DUST,
                this.getX(), this.getY() + 0.45D, this.getZ(),
                10, 0.30D, 0.20D, 0.30D, 0.03D);
        level.sendParticles( new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()),
                this.getX(), this.getY() + 0.35D, this.getZ(),
                8, 0.25D, 0.15D, 0.25D, 0.04D);
    }

    public boolean fireTailThornVolley(ServerLevel level, LivingEntity target) {
        level.broadcastEntityEvent(this, EVENT_ATTACK);
        Vec3 start = this.position().add(0.0D, 0.55D, 0.0D);
        Vec3 end = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        for (int i = 1; i <= 7; i++) {
            double t = i / 7.0D;
            Vec3 p = start.lerp(end, t);
            level.sendParticles(THORN_BROWN_DUST, p.x, p.y, p.z, 2, 0.06D, 0.06D, 0.06D, 0.01D);
            if (i % 2 == 0) {
                level.sendParticles(LEAF_GREEN_DUST, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
            }
        }
        level.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.NEUTRAL, 0.95F, 0.85F);
        level.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.NEUTRAL, 0.65F, 1.38F);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), THORN_DAMAGE);
        if (hit) {
            double dx = this.getX() - target.getX();
            double dz = this.getZ() - target.getZ();
            target.knockback(0.32D, dx, dz);
        }
        return hit;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (target instanceof LivingEntity living) {
            return fireTailThornVolley(level, living);
        }
        level.broadcastEntityEvent(this, EVENT_ATTACK);
        return target.hurtServer(level, this.damageSources().mobAttack(this), THORN_DAMAGE);
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby() && !this.isSheared();
    }

    @Override
    public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears) {
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, soundSource, 1.0F, 1.15F);
        this.setSheared(true);
        this.shearRegrowTicks = SHEAR_REGROW_TICKS;
        Item fur = BuiltInRegistries.ITEM.getOptional(SYLVAN_THORN_FUR_ID)
                .filter(i -> i != Items.AIR)
                .orElse(Items.STRING);
        ItemEntity drop = this.spawnAtLocation(level, new ItemStack(fur, 1), 0.65F);
        if (drop != null) {
            drop.setDeltaMovement(drop.getDeltaMovement().add(
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.08D,
                    0.05D,
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.08D
            ));
        }
        level.sendParticles(LEAF_GREEN_DUST, this.getX(), this.getY() + 0.55D, this.getZ(),
                10, 0.30D, 0.20D, 0.30D, 0.03D);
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
        if (isFoxFavoriteFood(held) && (this.getHealth() < this.getMaxHealth() || this.isSheared())) {
            if (this.level() instanceof ServerLevel serverLevel) {
                held.consume(1, player);
                this.heal(4.0F);
                this.setSheared(false);
                this.shearRegrowTicks = 0;
                serverLevel.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                        SoundEvents.FOX_EAT, SoundSource.NEUTRAL, 0.95F, 1.05F);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.75D, this.getZ(),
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
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_DODGE) {
            this.dodgeAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            if (this.dodgeCooldownTicks > 0) {
                this.dodgeCooldownTicks--;
            }
            if (this.isSheared()) {
                if (this.shearRegrowTicks > 0) {
                    this.shearRegrowTicks--;
                }
                if (this.shearRegrowTicks <= 0) {
                    this.setSheared(false);
                }
            }
            this.setRunning(this.getTarget() != null && this.getTarget().isAlive());
        } else {
            if (this.attackAnimationState.isStarted()
                    && this.attackAnimationState.getTimeInMillis(this.tickCount) >= 1250L) {
                this.attackAnimationState.stop();
            }
            if (this.dodgeAnimationState.isStarted()
                    && this.dodgeAnimationState.getTimeInMillis(this.tickCount) >= 1080L) {
                this.dodgeAnimationState.stop();
            }
            boolean moving = this.walkAnimation.isMoving() && this.walkAnimation.speed() > 0.02F;
            if (moving) {
                this.idleAnimationState.stop();
                if (this.isRunning() || this.walkAnimation.speed() > 0.55F) {
                    this.walkAnimationState.stop();
                    this.runAnimationState.startIfStopped(this.tickCount);
                } else {
                    this.runAnimationState.stop();
                    this.walkAnimationState.startIfStopped(this.tickCount);
                }
            } else {
                this.walkAnimationState.stop();
                this.runAnimationState.stop();
                this.idleAnimationState.startIfStopped(this.tickCount);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("CoatVariant", Codec.INT, this.getCoatVariant());
        output.store("Sheared", Codec.BOOL, this.isSheared());
        output.store("ShearRegrowTicks", Codec.INT, this.shearRegrowTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setCoatVariant(input.read("CoatVariant", Codec.INT).orElse(COAT_LEAFY));
        this.setSheared(input.read("Sheared", Codec.BOOL).orElse(false));
        this.shearRegrowTicks = input.read("ShearRegrowTicks", Codec.INT).orElse(0);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.FOX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    static final class TailThornWhipGoal extends Goal {
        private final SylvanBrambleFoxEntity fox;
        private int attackCooldown = 0;

        TailThornWhipGoal(SylvanBrambleFoxEntity fox) {
            this.fox = fox;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.fox.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.fox.getTarget();
            return target != null && target.isAlive() && this.fox.distanceToSqr(target) <= 576.0D;
        }

        @Override
        public void stop() {
            this.fox.getNavigation().stop();
            this.fox.setRunning(false);
        }

        @Override
        public void tick() {
            LivingEntity target = this.fox.getTarget();
            if (target == null) {
                return;
            }
            this.fox.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSq = this.fox.distanceToSqr(target);
            boolean canSee = this.fox.getSensing().hasLineOfSight(target);

            if (distSq > 49.0D || !canSee) {
                this.fox.getNavigation().moveTo(target, 1.25D);
            } else if (distSq < 9.0D) {
                this.fox.getNavigation().stop();
            } else {
                this.fox.getNavigation().moveTo(target, 1.05D);
            }

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }
            if (this.attackCooldown <= 0 && distSq <= 56.25D && canSee && this.fox.level() instanceof ServerLevel serverLevel) {
                this.attackCooldown = 26;
                this.fox.fireTailThornVolley(serverLevel, target);
            }
        }
    }
}
