package ddraig.net.entropica.entity.silica_scarab;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * M2 — Silica Scarab ({@code entropica:silica_scarab}, Canonical Fauna 38).
 * Passive 6-legged silt &amp; dune beetle native to {@code 4.48 Dust-Silt Heath} ({@code Entropica - Fauna.md} lines 1350-1379):
 * <ul>
 *   <li><b>Stats</b>: {@code 20.0} Health ({@code 10} hearts), {@code 0.23} Speed, {@code 3.0} defensive carapace headbutt.</li>
 *   <li><b>Two Official 64x64 Coats</b>: {@code 0 = Golden Dune-Silt} ({@code silica_scarab.png}) and
 *       {@code 1 = Solar Amber & Dark Slate} ({@code silica_scarab_slate.png}).</li>
 *   <li><b>Solar Reflector Basking ({@code bask})</b>: Periodically pauses on sand, {@code Grey Sand}, or
 *       {@code Wind-Scoured Loess} under daytime sky to hinge open and angle its fused-silica wing-cases like
 *       solar reflector mirrors, casting shimmering light particles onto nearby blocks.</li>
 *   <li><b>Drops</b>: {@code entropica:fused_silica_plate} + Mirage &amp; Dust Materia Essences.</li>
 * </ul>
 */
public class SilicaScarabEntity extends PathfinderMob {

    public static final int COAT_DUNE_SAND = 0;
    public static final int COAT_SOLAR_SLATE = 1;
    public static final int BASK_DURATION_TICKS = 45; // 2.25s matching 2.2s bask animation

    private static final byte EVENT_ATTACK = 4;
    private static final byte EVENT_BASK = 62;

    private static final EntityDataAccessor<Integer> COAT_VARIANT =
            SynchedEntityData.defineId(SilicaScarabEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BASKING =
            SynchedEntityData.defineId(SilicaScarabEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation GREY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grey_sand");
    private static final ResourceLocation WIND_SCOURED_LOESS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_scoured_loess");
    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    private static final ResourceLocation GLASS_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glass_sand");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");

    private static final DustParticleOptions SOLAR_GLARE_DUST = new DustParticleOptions(0xFEF08A, 0.62F);
    private static final DustParticleOptions SILICA_PRISM_DUST = new DustParticleOptions(0xE2E8F0, 0.58F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState baskAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();

    private int baskTicksRemaining = 0;
    private int baskCooldown = 160;

    public SilicaScarabEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COAT_VARIANT, COAT_DUNE_SAND);
        builder.define(BASKING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, false));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.30D));
        this.goalSelector.addGoal(3, new ScarabSolarBaskGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.95D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public int getCoatVariant() {
        return this.entityData.get(COAT_VARIANT);
    }

    public void setCoatVariant(int variant) {
        this.entityData.set(COAT_VARIANT, variant == COAT_SOLAR_SLATE ? COAT_SOLAR_SLATE : COAT_DUNE_SAND);
    }

    public boolean isBasking() {
        return this.entityData.get(BASKING);
    }

    public void setBasking(boolean basking) {
        this.entityData.set(BASKING, basking);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        // In barren grey-silt heaths, ~45% spawn in the Solar Amber & Dark Slate coat and ~55% in Golden Dune-Silt!
        setCoatVariant(level.getRandom().nextFloat() < 0.45F ? COAT_SOLAR_SLATE : COAT_DUNE_SAND);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    public static boolean checkSilicaScarabSpawnRules(
            EntityType<SilicaScarabEntity> type,
            LevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random
    ) {
        BlockState below = level.getBlockState(pos.below());
        return isScarabGround(below) && level.getRawBrightness(pos, 0) > 6;
    }

    public static boolean isScarabGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.STONE)
                || state.is(BlockTags.SAND)
                || state.is(BlockTags.ANIMALS_SPAWNABLE_ON)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return GREY_SAND_ID.equals(id)
                || WIND_SCOURED_LOESS_ID.equals(id)
                || COARSE_GRAVEL_ID.equals(id)
                || GLASS_SAND_ID.equals(id)
                || OVERGROWN_STONE_ID.equals(id);
    }

    public static boolean isPreferredBaskSubstrate(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(BlockTags.SAND) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.GRAVEL) || state.is(Blocks.GRASS_BLOCK)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return GREY_SAND_ID.equals(id) || WIND_SCOURED_LOESS_ID.equals(id) || COARSE_GRAVEL_ID.equals(id) || GLASS_SAND_ID.equals(id);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        return isScarabGround(level.getBlockState(this.blockPosition().below())) || super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        if (GREY_SAND_ID.equals(id) || WIND_SCOURED_LOESS_ID.equals(id) || below.is(BlockTags.SAND)) {
            return 12.0F;
        }
        return isScarabGround(below) ? 8.0F : 0.0F;
    }

    public void startSolarBask() {
        this.baskTicksRemaining = BASK_DURATION_TICKS;
        this.baskCooldown = 220 + this.random.nextInt(180);
        this.getNavigation().stop();
        setBasking(true);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EVENT_BASK);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D;
            if (isBasking()) {
                this.walkAnimationState.stop();
                this.baskAnimationState.startIfStopped(this.tickCount);
            } else if (moving) {
                this.walkAnimationState.startIfStopped(this.tickCount);
            } else {
                this.walkAnimationState.stop();
                this.idleAnimationState.startIfStopped(this.tickCount);
            }
        } else if (this.level() instanceof ServerLevel serverLevel) {
            if (this.baskCooldown > 0) {
                this.baskCooldown--;
            }
            if (this.baskTicksRemaining > 0) {
                this.baskTicksRemaining--;
                this.getNavigation().stop();
                if (this.baskTicksRemaining % 6 == 0) {
                    // Reflect sunbeams off hinged fused-silica wing-cases onto nearby blocks!
                    double rx = this.getX() + (this.random.nextDouble() - 0.5D) * 1.8D;
                    double ry = this.getY() + 0.35D + this.random.nextDouble() * 0.45D;
                    double rz = this.getZ() + (this.random.nextDouble() - 0.5D) * 1.8D;
                    serverLevel.sendParticles(SOLAR_GLARE_DUST, rx, ry, rz, 3, 0.25D, 0.12D, 0.25D, 0.02D);
                    serverLevel.sendParticles(SILICA_PRISM_DUST, this.getX(), this.getY() + 0.45D, this.getZ(), 2, 0.18D, 0.08D, 0.18D, 0.01D);
                    serverLevel.sendParticles(ParticleTypes.END_ROD, rx, ry, rz, 1, 0.15D, 0.10D, 0.15D, 0.005D);
                }
                if (this.baskTicksRemaining <= 0 || this.getTarget() != null) {
                    this.baskTicksRemaining = 0;
                    setBasking(false);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        setBasking(false);
        this.baskTicksRemaining = 0;
        level.broadcastEntityEvent(this, EVENT_ATTACK);
        return super.doHurtTarget(level, target);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ATTACK) {
            this.baskAnimationState.stop();
            this.attackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_BASK) {
            this.attackAnimationState.stop();
            this.baskAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("CoatVariant", getCoatVariant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setCoatVariant(input.getIntOr("CoatVariant", COAT_DUNE_SAND));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ARMADILLO_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.35F + (this.random.nextFloat() - 0.5F) * 0.16F;
    }

    static final class ScarabSolarBaskGoal extends Goal {
        private final SilicaScarabEntity scarab;

        ScarabSolarBaskGoal(SilicaScarabEntity scarab) {
            this.scarab = scarab;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.scarab.getTarget() != null
                    || this.scarab.isBasking()
                    || this.scarab.baskCooldown > 0
                    || !this.scarab.onGround()
                    || !this.scarab.level().isBrightOutside()
                    || this.scarab.getRandom().nextInt(16) != 0) {
                return false;
            }
            BlockPos pos = this.scarab.blockPosition();
            return this.scarab.level().canSeeSky(pos)
                    && isPreferredBaskSubstrate(this.scarab.level().getBlockState(pos.below()));
        }

        @Override
        public boolean canContinueToUse() {
            return this.scarab.getTarget() == null && this.scarab.isBasking() && this.scarab.baskTicksRemaining > 0;
        }

        @Override
        public void start() {
            this.scarab.startSolarBask();
        }
    }
}
