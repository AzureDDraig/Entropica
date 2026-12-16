package ddraig.net.entropica.entity.mossy_log_owl;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * M1 — Mossy-Log Owl ({@code entropica:mossy_log_owl}, Canonical Fauna 26).
 * Passive canopy-roosting woodland owl native to {@code 4.46 Shimmering Glade} and birch/sylvan woods:
 * <ul>
 *   <li><b>Coat Variants</b>: {@code 0 = Birch-Bark & Moss} (default in {@code shimmering_glade} and birch biomes),
 *       {@code 1 = Oak-Bark & Moss} (woodland variant).</li>
 *   <li><b>Stats</b>: {@code 24.0} Health, {@code 0.40} Flying Speed, {@code 0.22} Ground Walk Speed; passive.</li>
 *   <li><b>Canopy Roosting &amp; 7 Keyframed Animations</b>: Glides silently between birch/aureate pear boughs and
 *       fallen nurse logs ({@code IDLE}, {@code WALK}, {@code FLY}, {@code TAKEOFF}, {@code LANDING}, {@code RUFFLE}, {@code ATTACK}).</li>
 *   <li><b>Harmless Defensive Wing-Gust</b>: When hurt or startled, plays {@code ATTACK}/{@code RUFFLE} wing-gust,
 *       pushing nearby attackers back harmlessly with knockback and a burst of mossy feather particles before taking wing.</li>
 *   <li><b>Peaceful Shearing</b>: Right-clicking with {@link Items#SHEARS} yields {@code 1-2}
 *       {@code entropica:soft_moss_feather} without hurting or panicking the owl.</li>
 * </ul>
 */
public class MossyLogOwlEntity extends PathfinderMob implements FlyingAnimal, Shearable {

    public static final int VARIANT_BIRCH = 0;
    public static final int VARIANT_OAK = 1;
    public static final int VARIANT_ASTRAL = 2;
    public static final int DEFAULT_SHEAR_COOLDOWN_TICKS = 1800; // 90 seconds

    private static final byte EVENT_WING_GUST = 4;
    private static final byte EVENT_RUFFLE = 73;
    private static final byte EVENT_TAKEOFF = 74;
    private static final byte EVENT_LANDING = 75;

    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(MossyLogOwlEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CAN_SHEAR =
            SynchedEntityData.defineId(MossyLogOwlEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation SOFT_MOSS_FEATHER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "soft_moss_feather");
    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");
    private static final ResourceLocation OVERGROWN_AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_aureate_calcite");
    private static final ResourceLocation AUREATE_PEAR_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aureate_pear_log");
    private static final ResourceLocation AUREATE_PEAR_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aureate_pear_leaves");

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState flyAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState ruffleAnimationState = new AnimationState();
    public final AnimationState takeoffAnimationState = new AnimationState();
    public final AnimationState landingAnimationState = new AnimationState();

    private int shearCooldown = 0;
    private int perchRestTicks = 0;
    private int ruffleAmbientTimer = 180;
    private boolean prevAirborneState = false;

    public MossyLogOwlEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 3;
        this.moveControl = new FlyingMoveControl(this, 18, false);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, -1.0F);
        this.setPathfindingMalus(PathType.LEAVES, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.FLYING_SPEED, 0.40D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, VARIANT_BIRCH);
        builder.define(CAN_SHEAR, true);
    }

    public int getVariant() {
        return Mth.clamp(this.entityData.get(VARIANT), VARIANT_BIRCH, VARIANT_ASTRAL);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, Mth.clamp(variant, VARIANT_BIRCH, VARIANT_ASTRAL));
    }

    public boolean canShearFeathers() {
        return this.entityData.get(CAN_SHEAR);
    }

    public void setCanShearFeathers(boolean ready) {
        this.entityData.set(CAN_SHEAR, ready);
    }

    public static boolean isOwlTreat(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.GLOW_BERRIES)
                || stack.is(Items.SWEET_BERRIES)
                || stack.is(Items.WHEAT_SEEDS));
    }

    public static boolean isOwlPerchBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.BIRCH_LOG)
                || state.is(Blocks.STRIPPED_BIRCH_LOG)
                || state.is(Blocks.BIRCH_LEAVES)
                || state.is(BlockTags.LOGS)
                || state.is(BlockTags.LEAVES)
                || state.is(Blocks.MOSS_BLOCK)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return AUREATE_PEAR_LOG_ID.equals(key)
                || AUREATE_PEAR_LEAVES_ID.equals(key)
                || OVERGROWN_STONE_ID.equals(key)
                || OVERGROWN_AUREATE_CALCITE_ID.equals(key)
                || VITAE_MOSS_ID.equals(key);
    }

    public static boolean isOwlSpawnSurface(BlockGetter level, BlockPos belowPos, BlockState belowState) {
        if (belowState == null || belowState.isAir()) {
            return false;
        }
        if (isOwlPerchBlock(belowState)
                || belowState.is(Blocks.GRASS_BLOCK)
                || belowState.is(Blocks.DIRT)
                || belowState.is(Blocks.COARSE_DIRT)
                || belowState.is(Blocks.PODZOL)
                || belowState.is(BlockTags.ANIMALS_SPAWNABLE_ON)) {
            return true;
        }
        return belowState.getFluidState().isEmpty() && belowState.isFaceSturdy(level, belowPos, Direction.UP);
    }

    public static boolean checkMossyLogOwlSpawnRules(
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
            belowPos = belowPos.below();
            below = level.getBlockState(belowPos);
        }
        return isOwlSpawnSurface(level, belowPos, below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            belowPos = belowPos.below();
            below = level.getBlockState(belowPos);
        }
        if (isOwlSpawnSurface(level, belowPos, below)) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        Holder<Biome> biomeHolder = level.getBiome(this.blockPosition());
        Optional<ResourceKey<Biome>> keyOpt = biomeHolder.unwrapKey();
        int chosenVariant = VARIANT_BIRCH;
        if (keyOpt.isPresent()) {
            String path = keyOpt.get().location().getPath();
            if (path.contains("astral")) {
                chosenVariant = VARIANT_ASTRAL;
            } else if (path.contains("shimmering_glade") || path.contains("birch") || path.contains("aureate") || path.contains("radiant")) {
                chosenVariant = VARIANT_BIRCH;
            } else if (path.contains("oak") || path.contains("grove") || path.contains("taiga") || path.contains("orchard") || path.contains("meadow")) {
                chosenVariant = VARIANT_OAK;
            }
        }
        this.setVariant(chosenVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        if (isOwlPerchBlock(level.getBlockState(pos.below()))) {
            return 12.0F;
        }
        if (level.getBlockState(pos).isAir()) {
            return 5.0F;
        }
        return 0.0F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.35D));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.10D, MossyLogOwlEntity::isOwlTreat, false));
        this.goalSelector.addGoal(3, new OwlCanopyRoostAndGlideGoal(this, 1.05D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D, 0.01F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 9.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFlying() {
        return !this.onGround();
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        // Silent mossy plumage negates fall damage
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(serverLevel, source, amount);
        if (hurt && this.isAlive()) {
            this.perchRestTicks = 0;
            this.triggerDefensiveWingGust(serverLevel, source.getEntity());
        }
        return hurt;
    }

    private void triggerDefensiveWingGust(ServerLevel serverLevel, @Nullable Entity directAttacker) {
        serverLevel.broadcastEntityEvent(this, EVENT_WING_GUST);
        serverLevel.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                SoundEvents.PHANTOM_FLAP, SoundSource.NEUTRAL, 0.85F, 1.35F);

        List<LivingEntity> pushed = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(3.6D),
                e -> e != this && e.isAlive() && (e == directAttacker || e instanceof Monster)
        );
        for (LivingEntity target : pushed) {
            double dx = this.getX() - target.getX();
            double dz = this.getZ() - target.getZ();
            if (Math.abs(dx) < 1.0E-4D && Math.abs(dz) < 1.0E-4D) {
                dx = (this.random.nextDouble() - 0.5D);
                dz = (this.random.nextDouble() - 0.5D);
            }
            target.knockback(1.10D, dx, dz);
            Vec3 vel = target.getDeltaMovement();
            target.setDeltaMovement(vel.x, Math.max(vel.y, 0.22D), vel.z);
        }

        serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()),
                this.getX(), this.getY() + 0.55D, this.getZ(),
                14, 0.45D, 0.30D, 0.45D, 0.05D);
        serverLevel.sendParticles(
                ParticleTypes.SPORE_BLOSSOM_AIR,
                this.getX(), this.getY() + 0.65D, this.getZ(),
                12, 0.55D, 0.35D, 0.55D, 0.03D);

        if (this.onGround()) {
            serverLevel.broadcastEntityEvent(this, EVENT_TAKEOFF);
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.38D, 0.0D));
            this.hasImpulse = true;
        }
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby() && this.canShearFeathers();
    }

    @Override
    public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears) {
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, soundSource, 0.90F, 1.15F);
        this.setCanShearFeathers(false);
        this.shearCooldown = DEFAULT_SHEAR_COOLDOWN_TICKS;
        level.broadcastEntityEvent(this, EVENT_RUFFLE);

        Item featherItem = BuiltInRegistries.ITEM.getOptional(SOFT_MOSS_FEATHER_ID).orElse(Items.FEATHER);
        int count = 1 + this.random.nextInt(2); // 1-2 Soft Moss-Feathers
        for (int i = 0; i < count; i++) {
            ItemEntity drop = this.spawnAtLocation(level, new ItemStack(featherItem, 1), 0.55F);
            if (drop != null) {
                drop.setDeltaMovement(drop.getDeltaMovement().add(
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.07D,
                        this.random.nextFloat() * 0.05D,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.07D
                ));
            }
        }

        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                this.getX(), this.getY() + 0.60D, this.getZ(),
                10, 0.35D, 0.25D, 0.35D, 0.02D);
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

        if (isOwlTreat(held) && (this.getHealth() < this.getMaxHealth() || !this.canShearFeathers())) {
            if (this.level() instanceof ServerLevel serverLevel) {
                held.consume(1, player);
                this.heal(4.0F);
                serverLevel.broadcastEntityEvent(this, EVENT_RUFFLE);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                        SoundEvents.PARROT_EAT, SoundSource.NEUTRAL, 0.90F, 1.10F);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.70D, this.getZ(),
                        7, 0.35D, 0.25D, 0.35D, 0.02D);
                if (!this.canShearFeathers()) {
                    this.shearCooldown = Math.max(0, this.shearCooldown - 900);
                    if (this.shearCooldown == 0) {
                        this.setCanShearFeathers(true);
                    }
                }
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_WING_GUST) {
            this.ruffleAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_RUFFLE) {
            this.ruffleAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_TAKEOFF) {
            this.landingAnimationState.stop();
            this.takeoffAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_LANDING) {
            this.takeoffAnimationState.stop();
            this.landingAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        Vec3 vel = this.getDeltaMovement();
        if (!this.onGround() && vel.y < 0.0D) {
            this.setDeltaMovement(vel.multiply(1.0D, 0.65D, 1.0D));
        }

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.perchRestTicks > 0) {
                this.perchRestTicks--;
            }
            if (!this.canShearFeathers()) {
                if (this.shearCooldown > 0) {
                    this.shearCooldown--;
                }
                if (this.shearCooldown <= 0) {
                    this.setCanShearFeathers(true);
                }
            }
            boolean airborneNow = this.isFlying();
            if (airborneNow && !this.prevAirborneState) {
                serverLevel.broadcastEntityEvent(this, EVENT_TAKEOFF);
            } else if (!airborneNow && this.prevAirborneState) {
                serverLevel.broadcastEntityEvent(this, EVENT_LANDING);
            }
            this.prevAirborneState = airborneNow;

            if (!airborneNow && --this.ruffleAmbientTimer <= 0) {
                this.ruffleAmbientTimer = 180 + this.random.nextInt(220);
                if (this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D) {
                    serverLevel.broadcastEntityEvent(this, EVENT_RUFFLE);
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
                && this.attackAnimationState.getTimeInMillis(this.tickCount) >= 1160L) {
            this.attackAnimationState.stop();
        }
        if (this.ruffleAnimationState.isStarted()
                && this.ruffleAnimationState.getTimeInMillis(this.tickCount) >= 1800L) {
            this.ruffleAnimationState.stop();
        }
        if (this.takeoffAnimationState.isStarted()
                && this.takeoffAnimationState.getTimeInMillis(this.tickCount) >= 1200L) {
            this.takeoffAnimationState.stop();
        }
        if (this.landingAnimationState.isStarted()
                && this.landingAnimationState.getTimeInMillis(this.tickCount) >= 1200L) {
            this.landingAnimationState.stop();
        }

        if (this.isFlying()) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.flyAnimationState.startIfStopped(this.tickCount);
        } else {
            this.flyAnimationState.stop();
            boolean walking = this.walkAnimation.isMoving() && this.walkAnimation.speed() > 0.02F;
            if (walking) {
                this.idleAnimationState.stop();
                this.walkAnimationState.startIfStopped(this.tickCount);
            } else {
                this.walkAnimationState.stop();
                this.idleAnimationState.startIfStopped(this.tickCount);
            }
        }

        if (this.canShearFeathers() && this.random.nextInt(this.isFlying() ? 14 : 28) == 0) {
            this.level().addParticle(
                    ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getRandomX(0.55D),
                    this.getY() + 0.40D + this.random.nextDouble() * 0.35D,
                    this.getRandomZ(0.55D),
                    0.0D, -0.01D, 0.0D
            );
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Variant", Codec.INT, this.getVariant());
        output.store("CanShear", Codec.BOOL, this.canShearFeathers());
        output.store("ShearCooldown", Codec.INT, this.shearCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.read("Variant", Codec.INT).orElse(VARIANT_BIRCH));
        this.setCanShearFeathers(input.read("CanShear", Codec.BOOL).orElse(true));
        this.shearCooldown = input.read("ShearCooldown", Codec.INT).orElse(0);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.55F;
    }

    @Override
    public float getVoicePitch() {
        return 0.62F + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // Cushioned mossy talons make silent steps
    }

    /**
     * Seeks birch/aureate-pear tree boughs and fallen mossy logs to roost peacefully, or glides softly through the glade.
     */
    static final class OwlCanopyRoostAndGlideGoal extends Goal {
        private final MossyLogOwlEntity owl;
        private final double speedModifier;
        private @Nullable Vec3 destination;
        private boolean destinationIsPerch;
        private int flightTicks;

        OwlCanopyRoostAndGlideGoal(MossyLogOwlEntity owl, double speedModifier) {
            this.owl = owl;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.owl.perchRestTicks > 0 || this.owl.getNavigation().isInProgress()) {
                return false;
            }
            if (this.owl.getRandom().nextInt(26) != 0) {
                return false;
            }
            this.destination = this.findPerchOrGlideTarget();
            return this.destination != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.destination != null
                    && !this.owl.getNavigation().isDone()
                    && this.flightTicks < 160;
        }

        @Override
        public void start() {
            this.flightTicks = 0;
            if (this.destination != null) {
                if (this.owl.onGround()) {
                    this.owl.setDeltaMovement(this.owl.getDeltaMovement().add(0.0D, 0.30D, 0.0D));
                }
                this.owl.getNavigation().moveTo(
                        this.destination.x,
                        this.destination.y,
                        this.destination.z,
                        this.speedModifier
                );
            }
        }

        @Override
        public void tick() {
            this.flightTicks++;
            if (this.destination != null && this.owl.position().distanceToSqr(this.destination) <= 1.75D) {
                this.owl.getNavigation().stop();
                if (this.destinationIsPerch) {
                    this.owl.perchRestTicks = 120 + this.owl.getRandom().nextInt(160);
                }
                this.destination = null;
            }
        }

        @Override
        public void stop() {
            this.destination = null;
        }

        private @Nullable Vec3 findPerchOrGlideTarget() {
            Level level = this.owl.level();
            BlockPos origin = this.owl.blockPosition();
            RandomSource rand = this.owl.getRandom();

            if (rand.nextFloat() < 0.70F) {
                BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
                for (int attempt = 0; attempt < 24; attempt++) {
                    int dx = rand.nextInt(25) - 12;
                    int dy = rand.nextInt(11) - 3;
                    int dz = rand.nextInt(25) - 12;
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (cursor.distSqr(origin) < 9.0D) {
                        continue;
                    }
                    BlockState state = level.getBlockState(cursor);
                    if (isOwlPerchBlock(state)
                            && level.getBlockState(cursor.above()).isAir()
                            && level.getBlockState(cursor.above(2)).isAir()) {
                        this.destinationIsPerch = true;
                        return new Vec3(cursor.getX() + 0.5D, cursor.getY() + 1.05D, cursor.getZ() + 0.5D);
                    }
                }
            }

            double gx = this.owl.getX() + (rand.nextDouble() - 0.5D) * 18.0D;
            double gz = this.owl.getZ() + (rand.nextDouble() - 0.5D) * 18.0D;
            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) gx, (int) gz);
            double gy = Math.min(surfaceY + 2.5D + rand.nextDouble() * 4.5D, level.getMaxY() - 8);
            if (level.getBlockState(BlockPos.containing(gx, gy, gz)).isAir()) {
                this.destinationIsPerch = false;
                return new Vec3(gx, gy, gz);
            }
            return null;
        }
    }
}
