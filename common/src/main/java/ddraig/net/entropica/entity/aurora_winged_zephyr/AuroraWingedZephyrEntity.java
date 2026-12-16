package ddraig.net.entropica.entity.aurora_winged_zephyr;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome11.ZephyrUpdraftGrateBlock;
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
import net.minecraft.util.Mth;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Optional;

/**
 * M2 — Aurora-Winged Zephyr ({@code entropica:aurora_winged_zephyr}, Fauna 11).
 * Gentle high-altitude aurora moth-glider native to {@code 4.44 Storm-Swept Plains}:
 * <ul>
 *   <li><b>Stats</b>: {@code 32.0} Health ({@code 16} Hearts), {@code 4.0} Attack, {@code 0.46} Flying Speed;
 *       completely immune to fall damage.</li>
 *   <li><b>Storm &amp; Updraft Glider</b>: Rides storm air currents and {@link ZephyrUpdraftGrateBlock}
 *       wind columns effortlessly, spreading its four multi-panel aurora wing-plates in smooth glides.</li>
 *   <li><b>Wing-Blast Gust Retaliation</b>: If attacked, claps its four aurora wings to deal {@code 4.0F}
 *       damage + strong {@code 1.35D} wind knockback with {@code GUST} &amp; {@code CLOUD} bursts.</li>
 *   <li><b>Peaceful Shears Harvest</b>: Right-clicking with {@link Items#SHEARS} gently harvests
 *       {@code 1x entropica:zephyr_feather} with happy aurora sparkles ({@code 3600}-tick = {@code 3m} cooldown).</li>
 * </ul>
 */
public class AuroraWingedZephyrEntity extends PathfinderMob implements FlyingAnimal {

    public static final int SHEAR_COOLDOWN_TICKS = 3600; // 3 minutes
    public static final double WING_BLAST_KNOCKBACK = 1.35D;

    private static final EntityDataAccessor<Boolean> GLIDING_THERMAL =
            SynchedEntityData.defineId(AuroraWingedZephyrEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PERCHED =
            SynchedEntityData.defineId(AuroraWingedZephyrEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SHEARED_COOLDOWN =
            SynchedEntityData.defineId(AuroraWingedZephyrEntity.class, EntityDataSerializers.BOOLEAN);

    private static final byte EVENT_WING_GUST = 4;
    private static final byte EVENT_SHEAR_FLUTTER = 71;

    private static final ResourceLocation ZEPHYR_FEATHER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_feather");
    private static final ResourceLocation ZEPHYR_UPDRAFT_GRATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_updraft_grate");

    private static final DustParticleOptions AURORA_EMERALD_DUST = new DustParticleOptions(0x3CE8B5, 0.65F);
    private static final DustParticleOptions AURORA_SKY_CYAN_DUST = new DustParticleOptions(0x4CD8FF, 0.60F);
    private static final DustParticleOptions AURORA_VIOLET_DUST = new DustParticleOptions(0xC85EFF, 0.65F);

    public final AnimationState soarAnimationState = new AnimationState();
    public final AnimationState glideAnimationState = new AnimationState();
    public final AnimationState perchAnimationState = new AnimationState();
    public final AnimationState wingGustAttackAnimationState = new AnimationState();
    public final AnimationState shearFlutterAnimationState = new AnimationState();

    private int shearCooldown = 0;
    private int gustAttackCooldown = 0;
    private int perchRestTimer = 0;
    private int soarPhaseTimer = 180;
    private float clientBankRoll = 0.0F;
    private float prevClientBankRoll = 0.0F;

    public AuroraWingedZephyrEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 6;
        this.moveControl = new FlyingMoveControl(this, 16, true);
        this.setNoGravity(true);
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, -1.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.FLYING_SPEED, 0.46D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public static boolean isAuroraZephyrSpawnSurface(BlockGetter level, BlockPos belowPos, BlockState belowState) {
        if (belowState.isAir()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(belowState.getBlock());
        String path = key.getPath();
        return belowState.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || belowState.is(BlockTags.DIRT)
                || belowState.is(BlockTags.LEAVES)
                || belowState.is(BlockTags.BASE_STONE_OVERWORLD)
                || key.equals(ZEPHYR_UPDRAFT_GRATE_ID)
                || path.contains("grass")
                || path.contains("turf")
                || path.contains("overgrown")
                || path.contains("stone")
                || (belowState.getFluidState().isEmpty() && belowState.isFaceSturdy(level, belowPos, Direction.UP));
    }

    public static boolean checkAuroraZephyrSpawnRules(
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
        boolean validLight = level.getRawBrightness(pos, 0) >= 4
                || level.canSeeSky(pos)
                || level.getLevel().isRaining()
                || level.getLevel().isThundering();
        if (!validLight) {
            return false;
        }
        for (int dy = 1; dy <= 5; dy++) {
            BlockPos check = pos.below(dy);
            BlockState below = level.getBlockState(check);
            if (!below.isAir()) {
                return isAuroraZephyrSpawnSurface(level, check, below);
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
                return isAuroraZephyrSpawnSurface(level, check, below);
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
        builder.define(GLIDING_THERMAL, false);
        builder.define(PERCHED, false);
        builder.define(SHEARED_COOLDOWN, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ZephyrWingBlastGoal(this));
        this.goalSelector.addGoal(2, new ZephyrRideUpdraftAndSoarGoal(this));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    public boolean isGlidingThermal() {
        return this.entityData.get(GLIDING_THERMAL);
    }

    public void setGlidingThermal(boolean gliding) {
        this.entityData.set(GLIDING_THERMAL, gliding);
    }

    public boolean isPerched() {
        return this.entityData.get(PERCHED);
    }

    public void setPerched(boolean perched) {
        this.entityData.set(PERCHED, perched);
        this.setNoGravity(!perched);
    }

    public boolean isShearedCooldown() {
        return this.entityData.get(SHEARED_COOLDOWN);
    }

    private void setShearedCooldown(boolean onCooldown) {
        this.entityData.set(SHEARED_COOLDOWN, onCooldown);
    }

    public int getShearCooldown() {
        return this.shearCooldown;
    }

    public float getBankRoll(float partialTick) {
        return Mth.lerp(partialTick, this.prevClientBankRoll, this.clientBankRoll);
    }

    @Override
    public boolean isFlying() {
        return !this.isPerched() || !this.onGround();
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
        if (source.is(DamageTypeTags.IS_FALL)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    /**
     * Wing-Blast Gust retaliation: deals 4.0F damage + strong 1.35D wind knockback + GUST & CLOUD particles!
     */
    public boolean unleashWingBlastGust(ServerLevel level, LivingEntity target) {
        if (this.isPerched()) {
            this.setPerched(false);
        }
        level.broadcastEntityEvent(this, EVENT_WING_GUST);

        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hurt = target.hurtServer(level, this.damageSources().mobAttack(this), damage);
        if (hurt) {
            double dx = this.getX() - target.getX();
            double dz = this.getZ() - target.getZ();
            if (Math.abs(dx) < 1.0E-4D && Math.abs(dz) < 1.0E-4D) {
                float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
                dx = Mth.sin(yawRad);
                dz = -Mth.cos(yawRad);
            }
            target.knockback(WING_BLAST_KNOCKBACK, dx, dz);
            Vec3 v = target.getDeltaMovement();
            target.setDeltaMovement(v.x, Math.max(v.y, 0.32D), v.z);
            target.hasImpulse = true;
            target.hurtMarked = true;
        }

        Vec3 mid = this.position().add(0.0D, 0.45D, 0.0D).lerp(target.position().add(0.0D, 0.65D, 0.0D), 0.55D);
        level.sendParticles(ParticleTypes.GUST, mid.x, mid.y, mid.z, 2, 0.28D, 0.18D, 0.28D, 0.02D);
        level.sendParticles(ParticleTypes.CLOUD,
                this.getX(), this.getY() + 0.45D, this.getZ(),
                18, 0.75D, 0.30D, 0.75D, 0.12D);
        level.sendParticles(AURORA_EMERALD_DUST,
                this.getX(), this.getY() + 0.55D, this.getZ(),
                10, 0.65D, 0.25D, 0.65D, 0.04D);
        level.sendParticles(AURORA_VIOLET_DUST,
                this.getX(), this.getY() + 0.55D, this.getZ(),
                10, 0.65D, 0.25D, 0.65D, 0.04D);

        level.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.NEUTRAL, 0.90F, 1.20F);
        level.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                SoundEvents.PHANTOM_FLAP, SoundSource.NEUTRAL, 0.95F, 1.30F);
        return hurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (target instanceof LivingEntity living) {
            return this.unleashWingBlastGust(level, living);
        }
        return super.doHurtTarget(level, target);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && this.isPerched()) {
            this.perchRestTimer = 0;
            this.setPerched(false);
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, Math.max(v.y, 0.26D), v.z);
        }
        return hurt;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SHEARS) && this.isAlive() && this.shearCooldown <= 0) {
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.shearCooldown = SHEAR_COOLDOWN_TICKS;
                this.setShearedCooldown(true);
                this.dropZephyrFeather(serverLevel);
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());

                serverLevel.broadcastEntityEvent(this, EVENT_SHEAR_FLUTTER);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.45D, this.getZ(),
                        SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.90F, 1.25F);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.45D, this.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.85F, 1.45F);

                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.55D, this.getZ(),
                        8, 0.45D, 0.30D, 0.45D, 0.04D);
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        this.getX(), this.getY() + 0.55D, this.getZ(),
                        10, 0.45D, 0.30D, 0.45D, 0.05D);
                serverLevel.sendParticles(AURORA_EMERALD_DUST,
                        this.getX(), this.getY() + 0.55D, this.getZ(),
                        8, 0.50D, 0.25D, 0.50D, 0.02D);
                serverLevel.sendParticles(AURORA_VIOLET_DUST,
                        this.getX(), this.getY() + 0.55D, this.getZ(),
                        8, 0.50D, 0.25D, 0.50D, 0.02D);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void dropZephyrFeather(ServerLevel serverLevel) {
        Optional<Item> featherOpt = BuiltInRegistries.ITEM.getOptional(ZEPHYR_FEATHER_ID);
        featherOpt.ifPresent(feather ->
                this.spawnAtLocation(serverLevel, new ItemStack(feather, 1), 0.55F));
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_WING_GUST) {
            this.wingGustAttackAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_SHEAR_FLUTTER) {
            this.shearFlutterAnimationState.start(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    public boolean isOverUpdraftColumn(Level level) {
        BlockPos base = this.blockPosition();
        for (int dy = 0; dy <= 18; dy++) {
            BlockPos check = base.below(dy);
            BlockState st = level.getBlockState(check);
            if (st.getBlock() instanceof ZephyrUpdraftGrateBlock
                    || BuiltInRegistries.BLOCK.getKey(st.getBlock()).equals(ZEPHYR_UPDRAFT_GRATE_ID)) {
                return true;
            }
            if (dy > 0 && !st.getCollisionShape(level, check).isEmpty()) {
                break;
            }
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.gustAttackCooldown > 0) {
                this.gustAttackCooldown--;
            }
            if (this.shearCooldown > 0) {
                this.shearCooldown--;
                if (this.shearCooldown == 0) {
                    this.setShearedCooldown(false);
                }
            }

            boolean overUpdraft = this.isOverUpdraftColumn(serverLevel);
            boolean stormy = serverLevel.isRaining() || serverLevel.isThundering();

            if (overUpdraft) {
                if (this.isPerched()) {
                    this.setPerched(false);
                }
                Vec3 cur = this.getDeltaMovement();
                this.setDeltaMovement(cur.x * 1.02D, Math.min(0.42D, Math.max(cur.y + 0.06D, 0.18D)), cur.z * 1.02D);
                this.setGlidingThermal(true);
            } else if (!this.isPerched()) {
                // Smooth storm air-current glide boost when coasting horizontally
                Vec3 cur = this.getDeltaMovement();
                boolean gliding = stormy || (cur.horizontalDistanceSqr() > 0.012D && cur.y <= 0.04D);
                if (gliding != this.isGlidingThermal()) {
                    this.setGlidingThermal(gliding);
                }
                if (stormy && this.getTarget() == null && this.tickCount % 6 == 0) {
                    int groundY = serverLevel.getHeight(
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            this.blockPosition().getX(), this.blockPosition().getZ());
                    if (this.getY() < groundY + 4.5D) {
                        this.setDeltaMovement(cur.x, Math.max(cur.y + 0.04D, 0.10D), cur.z);
                    }
                }
            } else {
                if (this.isGlidingThermal()) {
                    this.setGlidingThermal(false);
                }
            }

            // Gentle perch/soar cycle in calm clear weather
            if (this.getTarget() == null && !overUpdraft) {
                if (this.isPerched()) {
                    if (stormy || --this.perchRestTimer <= 0 || (!this.onGround() && this.fallDistance > 1.5F)) {
                        this.setPerched(false);
                        this.soarPhaseTimer = 240 + this.random.nextInt(240);
                        Vec3 v = this.getDeltaMovement();
                        this.setDeltaMovement(v.x, 0.24D, v.z);
                    }
                } else if (!stormy && --this.soarPhaseTimer <= 0) {
                    int groundY = serverLevel.getHeight(
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            this.blockPosition().getX(), this.blockPosition().getZ());
                    if (this.onGround() || (this.getY() - groundY <= 1.6D
                            && serverLevel.getBlockState(this.blockPosition().below()).isFaceSturdy(
                                    serverLevel, this.blockPosition().below(), Direction.UP))) {
                        this.setPerched(true);
                        this.perchRestTimer = 100 + this.random.nextInt(120);
                        this.getNavigation().stop();
                    } else {
                        this.getMoveControl().setWantedPosition(this.getX(), groundY + 1.0D, this.getZ(), 0.90D);
                        this.soarPhaseTimer = 45;
                    }
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientAnimationsAndParticles();
        }
    }

    private void updateClientAnimationsAndParticles() {
        this.prevClientBankRoll = this.clientBankRoll;
        float yawDelta = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
        float targetBank = this.isPerched() ? 0.0F : Mth.clamp(-yawDelta * 0.045F, -0.42F, 0.42F);
        this.clientBankRoll = Mth.lerp(0.18F, this.clientBankRoll, targetBank);

        if (!this.isAlive()) {
            return;
        }

        if (this.wingGustAttackAnimationState.isStarted()
                && this.wingGustAttackAnimationState.getTimeInMillis(this.tickCount) >= 750L) {
            this.wingGustAttackAnimationState.stop();
        }
        if (this.shearFlutterAnimationState.isStarted()
                && this.shearFlutterAnimationState.getTimeInMillis(this.tickCount) >= 900L) {
            this.shearFlutterAnimationState.stop();
        }

        if (this.isPerched() && this.onGround()) {
            this.soarAnimationState.stop();
            this.glideAnimationState.stop();
            this.perchAnimationState.startIfStopped(this.tickCount);
        } else if (this.isGlidingThermal()) {
            this.perchAnimationState.stop();
            this.soarAnimationState.stop();
            this.glideAnimationState.startIfStopped(this.tickCount);
        } else {
            this.perchAnimationState.stop();
            this.glideAnimationState.stop();
            this.soarAnimationState.startIfStopped(this.tickCount);
        }

        int particleInterval = this.isGlidingThermal() ? 4 : 10;
        if (!this.isPerched() && this.tickCount % particleInterval == 0) {
            int band = (this.tickCount / particleInterval) % 3;
            DustParticleOptions auroraDust = switch (band) {
                case 0 -> AURORA_EMERALD_DUST;
                case 1 -> AURORA_SKY_CYAN_DUST;
                default -> AURORA_VIOLET_DUST;
            };
            this.level().addParticle(
                    auroraDust,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 1.35D,
                    this.getY() + 0.35D + this.random.nextDouble() * 0.35D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 1.35D,
                    0.0D, -0.008D, 0.0D
            );
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("ShearCooldown", Codec.INT, this.shearCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.shearCooldown = input.read("ShearCooldown", Codec.INT).orElse(0);
        this.setShearedCooldown(this.shearCooldown > 0);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ALLAY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ALLAY_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.85F + (this.random.nextFloat() - 0.5F) * 0.16F;
    }

    /**
     * Retaliatory Wing-Blast Gust attack goal when provoked.
     */
    static final class ZephyrWingBlastGoal extends Goal {
        private final AuroraWingedZephyrEntity zephyr;

        ZephyrWingBlastGoal(AuroraWingedZephyrEntity zephyr) {
            this.zephyr = zephyr;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.zephyr.getTarget();
            return target != null && target.isAlive()
                    && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            if (this.zephyr.isPerched()) {
                this.zephyr.setPerched(false);
            }
        }

        @Override
        public void tick() {
            LivingEntity target = this.zephyr.getTarget();
            if (target == null || !(this.zephyr.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            this.zephyr.getLookControl().setLookAt(target, 32.0F, 32.0F);
            if (this.zephyr.gustAttackCooldown <= 0) {
                this.zephyr.getMoveControl().setWantedPosition(
                        target.getX(), target.getY() + target.getBbHeight() * 0.65D, target.getZ(), 1.25D);
                if (this.zephyr.distanceToSqr(target) <= 6.25D) {
                    this.zephyr.unleashWingBlastGust(serverLevel, target);
                    this.zephyr.gustAttackCooldown = 34;
                }
            } else {
                // Glide upward and bank around target after hurling them back with wind!
                double angle = (this.zephyr.getId() * 1.4D) + (this.zephyr.tickCount * 0.12D);
                double tx = target.getX() + Math.cos(angle) * 5.2D;
                double ty = target.getY() + 3.4D;
                double tz = target.getZ() + Math.sin(angle) * 5.2D;
                this.zephyr.getMoveControl().setWantedPosition(tx, ty, tz, 1.10D);
            }
        }
    }

    /**
     * Seeks nearby {@link ZephyrUpdraftGrateBlock} wind columns or glides smoothly across Storm-Swept Plains air currents.
     */
    static final class ZephyrRideUpdraftAndSoarGoal extends Goal {
        private final AuroraWingedZephyrEntity zephyr;
        private @Nullable Vec3 waypoint;
        private int flightTimer = 0;

        ZephyrRideUpdraftAndSoarGoal(AuroraWingedZephyrEntity zephyr) {
            this.zephyr = zephyr;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !this.zephyr.isPerched()
                    && this.zephyr.getTarget() == null
                    && (this.flightTimer <= 0 || this.waypoint == null)
                    && this.zephyr.getRandom().nextInt(8) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.zephyr.isPerched()
                    && this.zephyr.getTarget() == null
                    && this.waypoint != null
                    && this.flightTimer > 0
                    && this.zephyr.position().distanceToSqr(this.waypoint) > 2.25D;
        }

        @Override
        public void start() {
            this.waypoint = this.pickGlideWaypoint();
            this.flightTimer = 70 + this.zephyr.getRandom().nextInt(60);
        }

        @Override
        public void tick() {
            if (this.waypoint == null) {
                return;
            }
            this.flightTimer--;
            this.zephyr.getMoveControl().setWantedPosition(
                    this.waypoint.x, this.waypoint.y, this.waypoint.z,
                    this.zephyr.isGlidingThermal() ? 1.18D : 1.02D);
        }

        private Vec3 pickGlideWaypoint() {
            Level level = this.zephyr.level();
            RandomSource rand = this.zephyr.getRandom();
            BlockPos origin = this.zephyr.blockPosition();

            // Seek nearby Zephyr Updraft Grates to ride their wind columns!
            if (rand.nextFloat() < 0.50F) {
                for (int attempt = 0; attempt < 12; attempt++) {
                    BlockPos sample = origin.offset(
                            rand.nextInt(25) - 12,
                            rand.nextInt(11) - 6,
                            rand.nextInt(25) - 12
                    );
                    BlockState st = level.getBlockState(sample);
                    if (st.getBlock() instanceof ZephyrUpdraftGrateBlock
                            || BuiltInRegistries.BLOCK.getKey(st.getBlock()).equals(ZEPHYR_UPDRAFT_GRATE_ID)) {
                        double ty = sample.getY() + 4.5D + rand.nextDouble() * 6.0D;
                        return new Vec3(sample.getX() + 0.5D, ty, sample.getZ() + 0.5D);
                    }
                }
            }

            double tx = this.zephyr.getX() + (rand.nextDouble() - 0.5D) * 24.0D;
            double tz = this.zephyr.getZ() + (rand.nextDouble() - 0.5D) * 24.0D;
            int groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(tx), Mth.floor(tz));
            double altitude = (level.isRaining() || level.isThundering())
                    ? (5.5D + rand.nextDouble() * 6.5D)
                    : (3.5D + rand.nextDouble() * 5.0D);
            double ty = Mth.clamp(groundY + altitude, level.getMinY() + 3, level.getMaxY() - 8);
            return new Vec3(tx, ty, tz);
        }
    }
}
