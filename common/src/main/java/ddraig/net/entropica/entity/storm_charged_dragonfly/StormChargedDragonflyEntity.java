package ddraig.net.entropica.entity.storm_charged_dragonfly;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.materia.ILiquidMateriaHandler;
import ddraig.net.entropica.api.materia.IVaporHandler;
import ddraig.net.entropica.api.materia.MateriaFumusStack;
import ddraig.net.entropica.api.materia.MateriaLiquidaStack;
import ddraig.net.entropica.block.biome7.BiomassCapacitorBlock;
import ddraig.net.entropica.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * M1 — Storm-Charged Dragonfly ({@code entropica:storm_charged_dragonfly}, Fauna 12).
 * Neutral metallic copper-and-patina dragonfly with four translucent blue-quartz wings and an upright
 * copper lightning-rod tail spike native to {@code 4.44 Storm-Swept Plains}.
 * <ul>
 *   <li><b>Stats</b>: {@code 32.0} Health ({@code 16} Hearts), {@code 6.0} base Attack ({@code 12.0} = {@code 2x}
 *       when Supercharged), {@code 0.54} Flying Speed; immune to fall and lightning damage.</li>
 *   <li><b>Rapid Darting Hover</b>: Hovers and darts side-to-side above water, {@code Fulgurite Reeds},
 *       {@code Storm Capacitors}, and {@code Lightning Rods}.</li>
 *   <li><b>Lightning Supercharge</b>: Direct {@link #thunderHit} or nearby lightning strikes within {@code 10}
 *       blocks grant {@code 60s} ({@code 1200} ticks) of {@code Supercharged} power, doubling tail-sting damage
 *       to {@code 12.0F} and inflicting {@code 4s Slowness I} + {@code 1s Paralyzed}.</li>
 *   <li><b>Peaceful Capacitor / Rod Discharge</b>: Flying within {@code 3.5} blocks of a {@code Storm Capacitor}
 *       or {@code Lightning Rod} while Supercharged discharges {@code +60} Storm Materia into the capacitor
 *       and sheds {@code 1x entropica:charged_copper_scute} on a {@code 3}-minute cooldown.</li>
 * </ul>
 */
public class StormChargedDragonflyEntity extends PathfinderMob implements FlyingAnimal {

    public static final int SUPERCHARGE_DURATION_TICKS = 1200; // 60 seconds
    public static final int SCUTE_SHED_COOLDOWN_TICKS = 3600;  // 3 minutes
    public static final int CAPACITOR_STORM_MATERIA_CHARGE = 60;

    private static final EntityDataAccessor<Boolean> SUPERCHARGED =
            SynchedEntityData.defineId(StormChargedDragonflyEntity.class, EntityDataSerializers.BOOLEAN);

    private static final byte EVENT_STING_ATTACK = 4;
    private static final byte EVENT_DART_IMPULSE = 71;
    private static final byte EVENT_SUPERCHARGE_SURGE = 72;

    private static final ResourceLocation CHARGED_COPPER_SCUTE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_copper_scute");
    private static final ResourceLocation STORM_CAPACITOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_capacitor");
    private static final ResourceLocation BIOMASS_CAPACITOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "biomass_capacitor");
    private static final ResourceLocation FULGURITE_REED_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_reed");

    private static final DustParticleOptions ELECTRIC_CYAN_DUST = new DustParticleOptions(0x4CEEFF, 0.55F);
    private static final DustParticleOptions COPPER_ARC_DUST = new DustParticleOptions(0xE67E45, 0.60F);

    public final AnimationState hoverAnimationState = new AnimationState();
    public final AnimationState dartAnimationState = new AnimationState();
    public final AnimationState stingAttackAnimationState = new AnimationState();
    public final AnimationState superchargeAnimationState = new AnimationState();

    private int superchargedTicks = 0;
    private int scuteShedCooldown = 0;
    private int stingCooldownTicks = 0;
    private int dischargeHoldGraceTicks = 0;
    private int dartImpulseTimer = 20;
    private float clientBankRoll = 0.0F;
    private float prevClientBankRoll = 0.0F;

    public StormChargedDragonflyEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 7;
        this.moveControl = new FlyingMoveControl(this, 24, true);
        this.setNoGravity(true);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.LAVA, -1.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.FLYING_SPEED, 0.54D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public static boolean isValidDragonflySpawnSurface(BlockGetter level, BlockPos belowPos, BlockState belowState) {
        if (belowState.isAir()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(belowState.getBlock());
        String path = key.getPath();
        return belowState.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || belowState.is(BlockTags.DIRT)
                || belowState.is(BlockTags.LEAVES)
                || belowState.is(BlockTags.BASE_STONE_OVERWORLD)
                || belowState.is(BlockTags.SAND)
                || belowState.getFluidState().is(FluidTags.WATER)
                || key.equals(FULGURITE_REED_ID)
                || key.equals(STORM_CAPACITOR_ID)
                || path.contains("grass")
                || path.contains("turf")
                || path.contains("overgrown")
                || path.contains("fulgurite")
                || path.contains("storm")
                || belowState.isFaceSturdy(level, belowPos, Direction.UP);
    }

    public static boolean checkStormDragonflySpawnRules(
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
        boolean hasSkyOrLight = level.getRawBrightness(pos, 0) >= 4
                || level.canSeeSky(pos)
                || level.getLevel().isRaining()
                || level.getLevel().isThundering();
        if (!hasSkyOrLight) {
            return false;
        }
        for (int dy = 1; dy <= 5; dy++) {
            BlockPos check = pos.below(dy);
            BlockState below = level.getBlockState(check);
            if (!below.isAir()) {
                return isValidDragonflySpawnSurface(level, check, below);
            }
        }
        return false;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        for (int dy = 1; dy <= 5; dy++) {
            BlockPos check = this.blockPosition().below(dy);
            BlockState below = level.getBlockState(check);
            if (!below.isAir()) {
                return isValidDragonflySpawnSurface(level, check, below);
            }
        }
        return super.checkSpawnRules(level, spawnReason);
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
        builder.define(SUPERCHARGED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new DragonflyAerialStingGoal(this));
        this.goalSelector.addGoal(2, new DragonflyCapacitorDischargeGoal(this));
        this.goalSelector.addGoal(3, new DragonflyDartHoverGoal(this));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public boolean isSupercharged() {
        return this.entityData.get(SUPERCHARGED);
    }

    public void setSupercharged(boolean supercharged) {
        this.entityData.set(SUPERCHARGED, supercharged);
    }

    public int getSuperchargedTicks() {
        return this.superchargedTicks;
    }

    public float getLateralBankRoll(float partialTick) {
        return Mth.lerp(partialTick, this.prevClientBankRoll, this.clientBankRoll);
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
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_LIGHTNING)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
        this.clearFire();
        this.heal(6.0F);
        this.activateSupercharge(level, SUPERCHARGE_DURATION_TICKS);
    }

    public void activateSupercharge(ServerLevel level, int durationTicks) {
        boolean newlyCharged = !this.isSupercharged();
        this.superchargedTicks = Math.max(this.superchargedTicks, durationTicks);
        this.dischargeHoldGraceTicks = 60; // Hold charge at least 3s before seeking capacitor discharge
        this.setSupercharged(true);
        this.clearFire();

        if (newlyCharged) {
            level.broadcastEntityEvent(this, EVENT_SUPERCHARGE_SURGE);
            level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                    SoundEvents.TRIDENT_THUNDER.value(), SoundSource.NEUTRAL, 0.55F, 1.65F);
            level.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                    SoundEvents.COPPER_BULB_TURN_ON, SoundSource.NEUTRAL, 1.0F, 1.35F);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                this.getX(), this.getY() + 0.5D, this.getZ(),
                26, 0.45D, 0.35D, 0.45D, 0.14D);
        level.sendParticles(ELECTRIC_CYAN_DUST,
                this.getX(), this.getY() + 0.5D, this.getZ(),
                12, 0.35D, 0.25D, 0.35D, 0.03D);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean supercharged = this.isSupercharged();
        float baseDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float finalDamage = supercharged ? (baseDamage * 2.0F) : baseDamage; // 6.0F -> 12.0F (2x) when Supercharged!

        level.broadcastEntityEvent(this, EVENT_STING_ATTACK);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), finalDamage);
        if (hit && target instanceof LivingEntity living) {
            double dx = this.getX() - living.getX();
            double dz = this.getZ() - living.getZ();
            living.knockback(supercharged ? 0.65D : 0.35D, dx, dz);

            if (supercharged) {
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0), this); // 4s Slowness I
                if (ModEffects.PARALYZED.isPresent()) {
                    living.addEffect(new MobEffectInstance(
                            BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.PARALYZED.get()),
                            20, 0), this); // 1s Paralyzed electric shock!
                }
                level.playSound(null, living.getX(), living.getY() + 0.8D, living.getZ(),
                        SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 0.65F, 1.75F);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        living.getX(), living.getY() + living.getBbHeight() * 0.55D, living.getZ(),
                        22, 0.35D, 0.40D, 0.35D, 0.15D);
            } else {
                level.playSound(null, living.getX(), living.getY() + 0.6D, living.getZ(),
                        SoundEvents.BEE_STING, SoundSource.HOSTILE, 0.85F, 1.35F);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        living.getX(), living.getY() + living.getBbHeight() * 0.55D, living.getZ(),
                        8, 0.25D, 0.25D, 0.25D, 0.08D);
            }
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_STING_ATTACK) {
            this.stingAttackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_DART_IMPULSE) {
            this.dartAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_SUPERCHARGE_SURGE) {
            this.superchargeAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.stingCooldownTicks > 0) {
                this.stingCooldownTicks--;
            }
            if (this.scuteShedCooldown > 0) {
                this.scuteShedCooldown--;
            }
            if (this.dischargeHoldGraceTicks > 0) {
                this.dischargeHoldGraceTicks--;
            }

            // Nearby lightning strikes within 10 blocks automatically supercharge nearby Dragonflies!
            if (this.tickCount % 4 == 0) {
                List<LightningBolt> bolts = serverLevel.getEntitiesOfClass(
                        LightningBolt.class,
                        this.getBoundingBox().inflate(10.0D),
                        Entity::isAlive
                );
                if (!bolts.isEmpty()) {
                    this.activateSupercharge(serverLevel, SUPERCHARGE_DURATION_TICKS);
                }
            }

            if (this.superchargedTicks > 0) {
                this.superchargedTicks--;
                if (!this.isSupercharged()) {
                    this.setSupercharged(true);
                }
                if (this.superchargedTicks == 0) {
                    this.setSupercharged(false);
                }
            } else if (this.isSupercharged()) {
                this.setSupercharged(false);
            }

            // Rapid side-to-side lateral hover darting impulse!
            if (this.isAlive() && !this.onGround() && --this.dartImpulseTimer <= 0) {
                this.dartImpulseTimer = (this.isSupercharged() ? 12 : 18) + this.random.nextInt(14);
                float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
                double sideSign = this.random.nextBoolean() ? 1.0D : -1.0D;
                double lateralSpeed = (this.isSupercharged() ? 0.24D : 0.16D) * sideSign;
                double rx = Mth.cos(yawRad) * lateralSpeed;
                double rz = Mth.sin(yawRad) * lateralSpeed;
                double ry = (this.random.nextDouble() - 0.45D) * 0.08D;
                this.setDeltaMovement(this.getDeltaMovement().add(rx, ry, rz));
                this.hasImpulse = true;
                serverLevel.broadcastEntityEvent(this, EVENT_DART_IMPULSE);
            }

            // Prevent sinking into water
            if (this.isInWater()) {
                Vec3 v = this.getDeltaMovement();
                this.setDeltaMovement(v.x, Math.max(v.y + 0.08D, 0.14D), v.z);
            }

            // Check opportunistic peaceful discharge when flying within 3.5 blocks of a Storm Capacitor or Lightning Rod
            if (this.isSupercharged() && this.dischargeHoldGraceTicks <= 0 && this.tickCount % 10 == 0) {
                BlockPos conductor = this.findNearbyConductorBlock(serverLevel, 3);
                if (conductor != null && this.position().distanceToSqr(Vec3.atCenterOf(conductor)) <= 12.25D) {
                    this.dischargeIntoConductor(serverLevel, conductor);
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientAnimationsAndParticles();
        }
    }

    private void updateClientAnimationsAndParticles() {
        this.prevClientBankRoll = this.clientBankRoll;
        Vec3 vel = this.getDeltaMovement();
        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        float lateralVel = (float) (vel.x * Mth.cos(yawRad) + vel.z * Mth.sin(yawRad));
        float targetRoll = Mth.clamp(lateralVel * 2.4F, -0.52F, 0.52F);
        this.clientBankRoll = Mth.lerp(0.28F, this.clientBankRoll, targetRoll);

        if (!this.isAlive()) {
            return;
        }

        this.hoverAnimationState.startIfStopped(this.tickCount);

        if (this.dartAnimationState.isStarted()
                && this.dartAnimationState.getTimeInMillis(this.tickCount) >= 450L) {
            this.dartAnimationState.stop();
        }
        if (this.stingAttackAnimationState.isStarted()
                && this.stingAttackAnimationState.getTimeInMillis(this.tickCount) >= 650L) {
            this.stingAttackAnimationState.stop();
        }
        if (this.superchargeAnimationState.isStarted()
                && this.superchargeAnimationState.getTimeInMillis(this.tickCount) >= 900L) {
            this.superchargeAnimationState.stop();
        }

        if (this.isSupercharged()) {
            if (this.tickCount % 2 == 0) {
                // Sparks off the upright vertical copper lightning-rod tail spike!
                float bodyYaw = this.yBodyRot * Mth.DEG_TO_RAD;
                double tailX = this.getX() + Mth.sin(bodyYaw) * 0.65D;
                double tailZ = this.getZ() - Mth.cos(bodyYaw) * 0.65D;
                this.level().addParticle(
                        ParticleTypes.ELECTRIC_SPARK,
                        tailX + (this.random.nextDouble() - 0.5D) * 0.35D,
                        this.getY() + 0.55D + this.random.nextDouble() * 0.35D,
                        tailZ + (this.random.nextDouble() - 0.5D) * 0.35D,
                        0.0D, 0.02D, 0.0D
                );
            }
            if (this.tickCount % 5 == 0) {
                this.level().addParticle(
                        ELECTRIC_CYAN_DUST,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.85D,
                        this.getY() + 0.35D + this.random.nextDouble() * 0.35D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.85D,
                        0.0D, 0.01D, 0.0D
                );
            }
        } else if (this.tickCount % 16 == 0) {
            this.level().addParticle(
                    COPPER_ARC_DUST,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.65D,
                    this.getY() + 0.35D + this.random.nextDouble() * 0.25D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.65D,
                    0.0D, 0.005D, 0.0D
            );
        }
    }

    public static boolean isConductorOrCapacitorBlock(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        if (state.is(Blocks.LIGHTNING_ROD)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.equals(STORM_CAPACITOR_ID)
                || key.equals(BIOMASS_CAPACITOR_ID)
                || key.getPath().contains("storm_capacitor")
                || key.getPath().contains("lightning_rod");
    }

    public static boolean isDragonflyFavoritePerchOrHoverFeature(Level level, BlockPos pos, BlockState state) {
        if (isConductorOrCapacitorBlock(state)) {
            return true;
        }
        if (state.getFluidState().is(FluidTags.WATER)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key.equals(FULGURITE_REED_ID) || key.getPath().contains("fulgurite_reed");
    }

    public @Nullable BlockPos findNearbyConductorBlock(ServerLevel level, int radius) {
        BlockPos origin = this.blockPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos check : BlockPos.betweenClosed(
                origin.offset(-radius, -radius, -radius),
                origin.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(check);
            if (isConductorOrCapacitorBlock(state)) {
                double d = this.position().distanceToSqr(Vec3.atCenterOf(check));
                if (d < bestDist) {
                    bestDist = d;
                    best = check.immutable();
                }
            }
        }
        return best;
    }

    public void dischargeIntoConductor(ServerLevel level, BlockPos conductorPos) {
        BlockState state = level.getBlockState(conductorPos);
        BlockEntity be = level.getBlockEntity(conductorPos);
        boolean transferredMateria = false;

        if (be instanceof IVaporHandler vaporHandler) {
            int filled = vaporHandler.fill(new MateriaFumusStack(EssenceType.STORM, CAPACITOR_STORM_MATERIA_CHARGE), false);
            transferredMateria = filled > 0;
        }
        if (!transferredMateria && be instanceof ILiquidMateriaHandler liquidHandler) {
            int filled = liquidHandler.fill(new MateriaLiquidaStack(EssenceType.STORM, CAPACITOR_STORM_MATERIA_CHARGE), false);
            transferredMateria = filled > 0;
        }
        if (!transferredMateria && be != null) {
            transferredMateria = tryReflectiveStormCharge(be, CAPACITOR_STORM_MATERIA_CHARGE);
        }
        if (state.getBlock() instanceof BiomassCapacitorBlock) {
            BiomassCapacitorBlock.chargeFromLightning(level, conductorPos, state);
            transferredMateria = true;
        }

        // Pop 1x entropica:charged_copper_scute when shed cooldown is ready (or if discharging onto a Lightning Rod / full capacitor!)
        if (this.scuteShedCooldown <= 0 || !transferredMateria) {
            if (this.scuteShedCooldown <= 0) {
                this.scuteShedCooldown = SCUTE_SHED_COOLDOWN_TICKS;
                this.dropChargedCopperScute(level);
            }
        }

        this.superchargedTicks = 0;
        this.setSupercharged(false);
        level.broadcastEntityEvent(this, EVENT_SUPERCHARGE_SURGE);

        // Draw spark arc from dragonfly tail spike to the capacitor / rod
        Vec3 from = this.position().add(0.0D, 0.55D, 0.0D);
        Vec3 to = Vec3.atCenterOf(conductorPos).add(0.0D, 0.35D, 0.0D);
        for (int i = 0; i <= 8; i++) {
            double t = i / 8.0D;
            Vec3 p = from.lerp(to, t);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 3, 0.06D, 0.06D, 0.06D, 0.05D);
        }
        level.playSound(null, conductorPos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.NEUTRAL, 0.75F, 1.45F);
        level.playSound(null, conductorPos, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.NEUTRAL, 1.0F, 1.25F);
    }

    private static boolean tryReflectiveStormCharge(BlockEntity be, int amount) {
        String[] candidateMethods = {"addStormMateria", "addMateria", "addCharge", "chargeMateria"};
        for (String methodName : candidateMethods) {
            try {
                Method m = be.getClass().getMethod(methodName, int.class);
                Object res = m.invoke(be, amount);
                be.setChanged();
                if (res instanceof Boolean b) {
                    return b;
                }
                if (res instanceof Number n) {
                    return n.intValue() > 0;
                }
                return true;
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return false;
    }

    private void dropChargedCopperScute(ServerLevel serverLevel) {
        Optional<Item> scuteOpt = BuiltInRegistries.ITEM.getOptional(CHARGED_COPPER_SCUTE_ID);
        scuteOpt.ifPresent(scute ->
                this.spawnAtLocation(serverLevel, new ItemStack(scute, 1), 0.45F));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("SuperchargedTicks", Codec.INT, this.superchargedTicks);
        output.store("ScuteShedCooldown", Codec.INT, this.scuteShedCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.superchargedTicks = input.read("SuperchargedTicks", Codec.INT).orElse(0);
        this.scuteShedCooldown = input.read("ScuteShedCooldown", Codec.INT).orElse(0);
        this.setSupercharged(this.superchargedTicks > 0);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.BEE_LOOP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.BEE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BEE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return (this.isSupercharged() ? 1.45F : 1.25F) + (this.random.nextFloat() - 0.5F) * 0.16F;
    }

    /**
     * Rapid aerial tail-sting pursuit when provoked.
     */
    static final class DragonflyAerialStingGoal extends Goal {
        private final StormChargedDragonflyEntity dragonfly;

        DragonflyAerialStingGoal(StormChargedDragonflyEntity dragonfly) {
            this.dragonfly = dragonfly;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.dragonfly.getTarget();
            return target != null && target.isAlive()
                    && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.dragonfly.getTarget();
            if (target == null || !(this.dragonfly.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            this.dragonfly.getLookControl().setLookAt(target, 35.0F, 35.0F);
            double speed = this.dragonfly.isSupercharged() ? 1.45D : 1.25D;

            if (this.dragonfly.stingCooldownTicks <= 0) {
                this.dragonfly.getMoveControl().setWantedPosition(
                        target.getX(), target.getY() + target.getBbHeight() * 0.65D, target.getZ(), speed);
                double reachSqr = 4.2D;
                if (this.dragonfly.distanceToSqr(target) <= reachSqr) {
                    this.dragonfly.doHurtTarget(serverLevel, target);
                    this.dragonfly.stingCooldownTicks = this.dragonfly.isSupercharged() ? 22 : 30;
                }
            } else {
                // Dart sideways at hover altitude between stings!
                double orbitAngle = (this.dragonfly.getId() * 1.9D) + (this.dragonfly.tickCount * 0.22D);
                double tx = target.getX() + Math.cos(orbitAngle) * 3.8D;
                double ty = target.getY() + 2.2D;
                double tz = target.getZ() + Math.sin(orbitAngle) * 3.8D;
                this.dragonfly.getMoveControl().setWantedPosition(tx, ty, tz, speed);
            }
        }
    }

    /**
     * Guides a peacefully Supercharged Dragonfly toward a nearby Storm Capacitor or Lightning Rod within 9 blocks
     * to safely ground its static charge into +60 Storm Materia (or shed a Charged Copper Scute).
     */
    static final class DragonflyCapacitorDischargeGoal extends Goal {
        private final StormChargedDragonflyEntity dragonfly;
        private @Nullable BlockPos targetConductor;

        DragonflyCapacitorDischargeGoal(StormChargedDragonflyEntity dragonfly) {
            this.dragonfly = dragonfly;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.dragonfly.isSupercharged()
                    || this.dragonfly.dischargeHoldGraceTicks > 0
                    || this.dragonfly.getTarget() != null
                    || !(this.dragonfly.level() instanceof ServerLevel serverLevel)) {
                return false;
            }
            if (this.dragonfly.getRandom().nextInt(8) != 0) {
                return false;
            }
            this.targetConductor = this.dragonfly.findNearbyConductorBlock(serverLevel, 9);
            return this.targetConductor != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.dragonfly.isSupercharged()
                    && this.dragonfly.getTarget() == null
                    && this.targetConductor != null
                    && isConductorOrCapacitorBlock(this.dragonfly.level().getBlockState(this.targetConductor))
                    && this.dragonfly.position().distanceToSqr(Vec3.atCenterOf(this.targetConductor)) <= 121.0D;
        }

        @Override
        public void stop() {
            this.targetConductor = null;
        }

        @Override
        public void tick() {
            if (this.targetConductor == null || !(this.dragonfly.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            Vec3 center = Vec3.atCenterOf(this.targetConductor).add(0.0D, 1.15D, 0.0D);
            this.dragonfly.getLookControl().setLookAt(center.x, center.y, center.z, 30.0F, 30.0F);
            this.dragonfly.getMoveControl().setWantedPosition(center.x, center.y, center.z, 1.18D);

            if (this.dragonfly.position().distanceToSqr(Vec3.atCenterOf(this.targetConductor)) <= 12.25D) {
                this.dragonfly.dischargeIntoConductor(serverLevel, this.targetConductor);
                this.targetConductor = null;
            }
        }
    }

    /**
     * Rapid hovering & darting patrol above water ponds, Fulgurite Reeds, Storm Capacitors, and plains grass.
     */
    static final class DragonflyDartHoverGoal extends Goal {
        private final StormChargedDragonflyEntity dragonfly;
        private @Nullable Vec3 hoverSpot;
        private int hoverTicksRemaining = 0;

        DragonflyDartHoverGoal(StormChargedDragonflyEntity dragonfly) {
            this.dragonfly = dragonfly;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.dragonfly.getTarget() == null
                    && (this.hoverTicksRemaining <= 0 || this.hoverSpot == null)
                    && this.dragonfly.getRandom().nextInt(6) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.dragonfly.getTarget() == null && this.hoverSpot != null && this.hoverTicksRemaining > 0;
        }

        @Override
        public void start() {
            this.hoverSpot = this.pickDartTarget();
            this.hoverTicksRemaining = 36 + this.dragonfly.getRandom().nextInt(36);
        }

        @Override
        public void tick() {
            if (this.hoverSpot == null) {
                return;
            }
            this.hoverTicksRemaining--;
            double distSqr = this.dragonfly.position().distanceToSqr(this.hoverSpot);
            if (distSqr > 1.2D) {
                this.dragonfly.getMoveControl().setWantedPosition(
                        this.hoverSpot.x, this.hoverSpot.y, this.hoverSpot.z,
                        this.dragonfly.isSupercharged() ? 1.30D : 1.12D);
            }
        }

        private Vec3 pickDartTarget() {
            Level level = this.dragonfly.level();
            RandomSource rand = this.dragonfly.getRandom();
            BlockPos origin = this.dragonfly.blockPosition();

            // 55% chance to seek water, Fulgurite Reeds, or Storm Capacitors within 10 blocks!
            if (rand.nextFloat() < 0.55F) {
                for (int attempt = 0; attempt < 14; attempt++) {
                    BlockPos sample = origin.offset(
                            rand.nextInt(21) - 10,
                            rand.nextInt(9) - 4,
                            rand.nextInt(21) - 10
                    );
                    BlockState st = level.getBlockState(sample);
                    if (isDragonflyFavoritePerchOrHoverFeature(level, sample, st)) {
                        double hoverY = sample.getY() + 1.5D + rand.nextDouble() * 1.4D;
                        if (level.isEmptyBlock(BlockPos.containing(sample.getX() + 0.5D, hoverY, sample.getZ() + 0.5D))) {
                            return new Vec3(sample.getX() + 0.5D, hoverY, sample.getZ() + 0.5D);
                        }
                    }
                }
            }

            double tx = this.dragonfly.getX() + (rand.nextDouble() - 0.5D) * 16.0D;
            double tz = this.dragonfly.getZ() + (rand.nextDouble() - 0.5D) * 16.0D;
            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(tx), Mth.floor(tz));
            double ty = Mth.clamp(surfaceY + 1.6D + rand.nextDouble() * 3.0D,
                    level.getMinY() + 2, level.getMaxY() - 6);
            return new Vec3(tx, ty, tz);
        }
    }
}
