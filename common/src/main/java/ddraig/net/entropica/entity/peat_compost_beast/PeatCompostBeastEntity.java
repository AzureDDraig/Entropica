package ddraig.net.entropica.entity.peat_compost_beast;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * M2 — Peat Compost-Beast ({@code entropica:peat_compost_beast}, Canonical Fauna 36).
 * Stocky, moss-draped neutral orchard ape crowned with golden dorsal shelf-mushrooms, native to {@code 4.45 Spore Orchard}.
 * <ul>
 *   <li><b>Stats</b>: {@code 60.0} Health, {@code 0.23} Speed, {@code 9.0} Attack, {@code 6.0} Armor,
 *       {@code 0.60} Knockback Resistance, {@code 1.1} Step Height; immune to {@link MobEffects#POISON}.</li>
 *   <li><b>Orchard Soil Enrichment ({@code FERTILIZE})</b>: Periodically pats fertile compost into nearby
 *       {@code Coarse Dirt} &rarr; {@code Dirt} and {@code Dirt} &rarr; {@code Mud} or {@code entropica:mycelial_taiga_loam}
 *       (respecting {@code mobGriefing}), while pulsing {@link BonemealableBlock} growth and green sparkles to adjacent flora.</li>
 *   <li><b>Display Postures ({@code BEAT_CHEST} / {@code TAUNT})</b>: Thumps its peat-plated chest or bellows when players
 *       approach closely or when provoked.</li>
 *   <li><b>Mushroom Feeding</b>: Right-clicking with {@code Brown Mushroom}, {@code Red Mushroom}, or {@code entropica:spore_puff}
 *       heals {@code 6.0F} HP and triggers an immediate happy {@code FERTILIZE} soil-enrichment stomp.</li>
 * </ul>
 */
public class PeatCompostBeastEntity extends PathfinderMob {

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_FERTILIZE = 75;
    private static final byte EVENT_TAUNT = 76;
    private static final byte EVENT_BEAT_CHEST = 77;

    private static final int ATTACK_DURATION_TICKS = 25;      // 1.25s
    private static final int FERTILIZE_DURATION_TICKS = 36;   // 1.80s
    private static final int TAUNT_DURATION_TICKS = 33;       // 1.65s
    private static final int BEAT_CHEST_DURATION_TICKS = 38;  // 1.90s

    private static final ResourceLocation MYCELIAL_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_taiga_loam");
    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");
    private static final ResourceLocation SPORE_PUFF_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_puff");

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState fertilizeAnimationState = new AnimationState();
    public final AnimationState tauntAnimationState = new AnimationState();
    public final AnimationState beatChestAnimationState = new AnimationState();

    private int fertilizeCooldown = 200;
    private int fertilizeTicksRemaining = 0;
    private boolean fertilizeBoostedByFeeding = false;
    private int displayCooldown = 160;
    private int actionLockTicks = 0;
    private boolean hadAggroTarget = false;

    public PeatCompostBeastEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.60D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    public static boolean isFavoriteMushroomFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.BROWN_MUSHROOM) || stack.is(Items.RED_MUSHROOM)) {
            return true;
        }
        return SPORE_PUFF_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean isOrchardSpawnGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MUD)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MYCELIUM)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return MYCELIAL_TAIGA_LOAM_ID.equals(key)
                || VITAE_MOSS_ID.equals(key)
                || OVERGROWN_STONE_ID.equals(key);
    }

    public static boolean checkPeatCompostBeastSpawnRules(
            EntityType<PeatCompostBeastEntity> type,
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
        return isOrchardSpawnGround(below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            below = level.getBlockState(belowPos.below());
        }
        if (isOrchardSpawnGround(below)) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (MYCELIAL_TAIGA_LOAM_ID.equals(key)
                || VITAE_MOSS_ID.equals(key)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.MUD)) {
            return 10.0F;
        }
        if (isOrchardSpawnGround(below)) {
            return 4.0F;
        }
        return 0.0F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.22D, true));
        this.goalSelector.addGoal(2, new OrchardFertilizeGoal(this));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.05D, PeatCompostBeastEntity::isFavoriteMushroomFood, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.90D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        if (effectInstance.is(MobEffects.POISON)) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (isFavoriteMushroomFood(held)) {
            if (this.level() instanceof ServerLevel serverLevel) {
                held.consume(1, player);
                this.heal(6.0F);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.9D, this.getZ(),
                        SoundEvents.PANDA_EAT, SoundSource.NEUTRAL, 0.95F, 0.85F);
                serverLevel.sendParticles(ParticleTypes.HEART,
                        this.getX(), this.getY() + 1.35D, this.getZ(),
                        4, 0.35D, 0.25D, 0.35D, 0.02D);
                this.startFertilizeAction(serverLevel, true);
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    public void startFertilizeAction(ServerLevel serverLevel, boolean boosted) {
        this.fertilizeTicksRemaining = FERTILIZE_DURATION_TICKS;
        this.fertilizeBoostedByFeeding = boosted;
        this.actionLockTicks = FERTILIZE_DURATION_TICKS;
        this.fertilizeCooldown = 260 + this.random.nextInt(200);
        this.getNavigation().stop();
        serverLevel.broadcastEntityEvent(this, EVENT_FERTILIZE);
        serverLevel.playSound(null, this.getX(), this.getY() + 0.6D, this.getZ(),
                SoundEvents.COMPOSTER_FILL_SUCCESS, SoundSource.NEUTRAL, 0.95F, 0.85F);
    }

    public void triggerDisplayPosture(ServerLevel serverLevel, boolean preferBeatChest) {
        boolean beat = preferBeatChest ? (this.random.nextFloat() < 0.70F) : this.random.nextBoolean();
        if (beat) {
            this.actionLockTicks = BEAT_CHEST_DURATION_TICKS;
            serverLevel.broadcastEntityEvent(this, EVENT_BEAT_CHEST);
            serverLevel.playSound(null, this.getX(), this.getY() + 1.0D, this.getZ(),
                    SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 0.55F, 0.75F);
        } else {
            this.actionLockTicks = TAUNT_DURATION_TICKS;
            serverLevel.broadcastEntityEvent(this, EVENT_TAUNT);
            serverLevel.playSound(null, this.getX(), this.getY() + 1.0D, this.getZ(),
                    SoundEvents.PANDA_AGGRESSIVE_AMBIENT, SoundSource.NEUTRAL, 1.0F, 0.68F);
        }
        this.displayCooldown = 240 + this.random.nextInt(180);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_ATTACK);
        this.actionLockTicks = Math.max(this.actionLockTicks, ATTACK_DURATION_TICKS);
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), damage);
        if (hit) {
            if (target instanceof LivingEntity living) {
                double dx = this.getX() - living.getX();
                double dz = this.getZ() - living.getZ();
                living.knockback(1.15D, dx, dz);
                Vec3 vel = living.getDeltaMovement();
                living.setDeltaMovement(vel.x, Math.max(vel.y, 0.22D), vel.z);
            }
            level.playSound(null, this.getX(), this.getY() + 0.9D, this.getZ(),
                    SoundEvents.IRON_GOLEM_ATTACK, SoundSource.NEUTRAL, 0.85F, 0.78F);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()),
                    target.getX(), target.getY() + 0.6D, target.getZ(),
                    14, 0.35D, 0.30D, 0.35D, 0.08D);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.fertilizeAnimationState.stop();
            this.tauntAnimationState.stop();
            this.beatChestAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_FERTILIZE) {
            this.tauntAnimationState.stop();
            this.beatChestAnimationState.stop();
            this.fertilizeAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_TAUNT) {
            this.fertilizeAnimationState.stop();
            this.beatChestAnimationState.stop();
            this.tauntAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_BEAT_CHEST) {
            this.fertilizeAnimationState.stop();
            this.tauntAnimationState.stop();
            this.beatChestAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.fertilizeCooldown > 0) {
                this.fertilizeCooldown--;
            }
            if (this.displayCooldown > 0) {
                this.displayCooldown--;
            }
            if (this.actionLockTicks > 0) {
                this.actionLockTicks--;
            }

            if (this.fertilizeTicksRemaining > 0) {
                this.fertilizeTicksRemaining--;
                this.getNavigation().stop();
                if (this.fertilizeTicksRemaining == 18 || this.fertilizeTicksRemaining == 6) {
                    serverLevel.sendParticles(
                            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()),
                            this.getX(), this.getY() + 0.15D, this.getZ(),
                            10, 0.55D, 0.12D, 0.55D, 0.05D);
                }
                if (this.fertilizeTicksRemaining == 14) {
                    this.enrichNearbyOrchardSoil(serverLevel, this.fertilizeBoostedByFeeding);
                    this.fertilizeBoostedByFeeding = false;
                }
            }

            boolean hasTargetNow = this.getTarget() != null && this.getTarget().isAlive();
            if (hasTargetNow && !this.hadAggroTarget && this.displayCooldown <= 0 && this.actionLockTicks <= 0) {
                this.triggerDisplayPosture(serverLevel, true);
            }
            this.hadAggroTarget = hasTargetNow;

            // Occasional peaceful BEAT_CHEST or TAUNT display when a player approaches closely
            if (!hasTargetNow && this.displayCooldown <= 0 && this.actionLockTicks <= 0 && this.tickCount % 20 == 0) {
                Player nearbyPlayer = serverLevel.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 5.5D, true);
                if (nearbyPlayer != null && this.random.nextFloat() < 0.35F) {
                    this.getLookControl().setLookAt(nearbyPlayer, 30.0F, 30.0F);
                    this.getNavigation().stop();
                    this.triggerDisplayPosture(serverLevel, false);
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
        boolean moving = this.walkAnimation.isMoving() && this.walkAnimation.speed() > 0.02F;
        if (moving) {
            this.walkAnimationState.startIfStopped(this.tickCount);
        } else {
            this.walkAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }

        if (this.attackAnimationState.isStarted()
                && this.attackAnimationState.getTimeInMillis(this.tickCount) >= 1250L) {
            this.attackAnimationState.stop();
        }
        if (this.fertilizeAnimationState.isStarted()
                && this.fertilizeAnimationState.getTimeInMillis(this.tickCount) >= 1800L) {
            this.fertilizeAnimationState.stop();
        }
        if (this.tauntAnimationState.isStarted()
                && this.tauntAnimationState.getTimeInMillis(this.tickCount) >= 1650L) {
            this.tauntAnimationState.stop();
        }
        if (this.beatChestAnimationState.isStarted()
                && this.beatChestAnimationState.getTimeInMillis(this.tickCount) >= 1900L) {
            this.beatChestAnimationState.stop();
        }

        if (this.random.nextInt(22) == 0) {
            this.level().addParticle(
                    ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getRandomX(0.65D),
                    this.getY() + 1.05D + this.random.nextDouble() * 0.45D,
                    this.getRandomZ(0.65D),
                    0.0D, -0.01D, 0.0D
            );
        }
    }

    public boolean hasEnrichableSoilOrFloraNearby(ServerLevel level) {
        BlockPos center = this.blockPosition();
        for (BlockPos check : BlockPos.betweenClosed(center.offset(-3, -1, -3), center.offset(3, 1, 3))) {
            BlockState st = level.getBlockState(check);
            if (st.is(Blocks.COARSE_DIRT) || st.is(Blocks.DIRT) || st.getBlock() instanceof BonemealableBlock) {
                return true;
            }
        }
        return false;
    }

    public void enrichNearbyOrchardSoil(ServerLevel level, boolean boosted) {
        boolean canGrief = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        BlockPos origin = this.blockPosition();

        if (canGrief) {
            List<BlockPos> soilCandidates = new ArrayList<>();
            for (BlockPos check : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(2, 0, 2))) {
                BlockState st = level.getBlockState(check);
                if (st.is(Blocks.COARSE_DIRT) || st.is(Blocks.DIRT)) {
                    soilCandidates.add(check.immutable());
                }
            }
            int maxConversions = boosted ? 3 : 2;
            int converted = 0;
            Optional<Block> loamOpt = BuiltInRegistries.BLOCK.getOptional(MYCELIAL_TAIGA_LOAM_ID);
            while (!soilCandidates.isEmpty() && converted < maxConversions) {
                BlockPos targetSoil = soilCandidates.remove(this.random.nextInt(soilCandidates.size()));
                BlockState current = level.getBlockState(targetSoil);
                if (current.is(Blocks.COARSE_DIRT)) {
                    level.setBlockAndUpdate(targetSoil, Blocks.DIRT.defaultBlockState());
                    converted++;
                } else if (current.is(Blocks.DIRT) && (boosted || this.random.nextFloat() < 0.45F)) {
                    BlockState enriched = (loamOpt.isPresent() && this.random.nextBoolean())
                            ? loamOpt.get().defaultBlockState()
                            : Blocks.MUD.defaultBlockState();
                    level.setBlockAndUpdate(targetSoil, enriched);
                    converted++;
                }
            }
        }

        // Pulse BonemealableBlock growth & green happy-villager sparkles to adjacent plants/mushrooms within 3 blocks
        int pulsedFlora = 0;
        int maxPulses = boosted ? 4 : 2;
        for (BlockPos check : BlockPos.betweenClosed(origin.offset(-3, -1, -3), origin.offset(3, 2, 3))) {
            BlockState state = level.getBlockState(check);
            if (state.getBlock() instanceof BonemealableBlock bonemealable) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        check.getX() + 0.5D, check.getY() + 0.5D, check.getZ() + 0.5D,
                        5, 0.28D, 0.25D, 0.28D, 0.02D);
                if (pulsedFlora < maxPulses
                        && bonemealable.isValidBonemealTarget(level, check, state)
                        && (boosted || this.random.nextFloat() < 0.45F)
                        && bonemealable.isBonemealSuccess(level, this.random, check, state)) {
                    bonemealable.performBonemeal(level, this.random, check, state);
                    pulsedFlora++;
                }
            } else if (state.is(BlockTags.FLOWERS) || state.is(Blocks.BROWN_MUSHROOM) || state.is(Blocks.RED_MUSHROOM)) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        check.getX() + 0.5D, check.getY() + 0.4D, check.getZ() + 0.5D,
                        4, 0.25D, 0.20D, 0.25D, 0.02D);
            }
        }

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                this.getX(), this.getY() + 0.65D, this.getZ(),
                12, 0.85D, 0.35D, 0.85D, 0.03D);
        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                this.getX(), this.getY() + 1.0D, this.getZ(),
                16, 0.75D, 0.40D, 0.75D, 0.03D);
        level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                SoundEvents.BONE_MEAL_USE, SoundSource.NEUTRAL, 0.90F, 0.95F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("FertilizeCooldown", Codec.INT, this.fertilizeCooldown);
        output.store("DisplayCooldown", Codec.INT, this.displayCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fertilizeCooldown = input.read("FertilizeCooldown", Codec.INT).orElse(200);
        this.displayCooldown = input.read("DisplayCooldown", Codec.INT).orElse(160);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PANDA_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PANDA_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PANDA_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.68F + (this.random.nextFloat() - 0.5F) * 0.14F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.MUD_STEP, 0.45F, 0.75F);
    }

    /**
     * Periodically pats fertile compost into orchard Coarse Dirt / Dirt and pulses nearby mushrooms & flora.
     */
    static final class OrchardFertilizeGoal extends Goal {
        private final PeatCompostBeastEntity beast;

        OrchardFertilizeGoal(PeatCompostBeastEntity beast) {
            this.beast = beast;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.beast.getTarget() != null
                    || this.beast.fertilizeCooldown > 0
                    || this.beast.actionLockTicks > 0
                    || !this.beast.onGround()
                    || !(this.beast.level() instanceof ServerLevel serverLevel)) {
                return false;
            }
            if (this.beast.getRandom().nextInt(25) != 0) {
                return false;
            }
            return this.beast.hasEnrichableSoilOrFloraNearby(serverLevel);
        }

        @Override
        public boolean canContinueToUse() {
            return this.beast.getTarget() == null && this.beast.fertilizeTicksRemaining > 0;
        }

        @Override
        public void start() {
            if (this.beast.level() instanceof ServerLevel serverLevel) {
                this.beast.startFertilizeAction(serverLevel, false);
            }
        }
    }
}
