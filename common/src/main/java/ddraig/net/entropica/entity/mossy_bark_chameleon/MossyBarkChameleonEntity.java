package ddraig.net.entropica.entity.mossy_bark_chameleon;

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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Bee;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * M2 — Mossy Bark-Chameleon ({@code entropica:mossy_bark_chameleon}, Canonical Fauna 10).
 * Translucent, adaptive-tinted mossy-bark lizard native to {@code 4.46 Shimmering Glade} with
 * <b>Earth + Mirage Materia</b> affinity:
 * <ul>
 *   <li><b>Stats</b>: {@code 28.0} Health, {@code 0.24} Speed, {@code 2.0} Armor, {@code 0.9} Step Height;
 *       passive and immune to {@link MobEffects#POISON} and {@code entropica:double_vision}.</li>
 *   <li><b>Translucent Mirage Camouflage &amp; Substrate Tinting</b>: Smoothly fades its 3D body down to
 *       {@code 0.22F} glassy translucency while perched still (or {@code 0.15F} for {@code 7s} during a startle
 *       Mirage Cloak) and returns to {@code 1.00F} while walking briskly, subtly shifting its tint to match
 *       Moss/Grass (emerald-sage), Birch/Aureate Pear (warm cream-gold), Glass Sand/Sand (pearlescent sand-cyan),
 *       or Stone/Calcite (cool lichen-quartz).</li>
 *   <li><b>Independent {@code 43 deg} Swiveling Turret Eyes</b>: Scans two independent directions while perched.</li>
 *   <li><b>Pollen &amp; Nectar Tongue-Snatch</b>: Periodically uncoils its coral-red blocky spiral tongue
 *       ({@code 16} ticks, {@code 3.5}-block reach) toward {@code Shimmering Mirage Blossoms},
 *       {@code Amber Nectar Blossoms}, {@code Sun-Dew Prism-Lilies}, {@link Bee}s, or drifting glade motes,
 *       healing {@code 4.0F} HP and accelerating scale regrowth.</li>
 *   <li><b>Mirage Tongue-Push &amp; Phase-Cloak Reflex</b>: When hurt/startled, whips its spiral tongue to push
 *       the attacker back ({@code 1.1D} knockback + {@code 6s} {@code entropica:double_vision}, fallback
 *       {@code Slowness I}), bursts a decoy shimmer puff, drops into {@code 0.15F} Translucent Mirage Cloak for
 *       {@code 7s}, and skitters toward cover.</li>
 *   <li><b>Feeding &amp; Peaceful Shearing</b>: Feeding {@code entropica:mirage_pollen},
 *       {@code entropica:amber_nectar_bottle}, or {@link Items#SPIDER_EYE} emits a rainbow shimmer ripple and
 *       gifts {@code 1} {@code entropica:bark_chameleon_scale}; shearing harmlessly harvests {@code 1-2} scales.</li>
 * </ul>
 */
public class MossyBarkChameleonEntity extends PathfinderMob implements Shearable {

    public static final float OPAQUE_WALK_ALPHA = 1.00F;
    public static final float PERCHED_CAMO_ALPHA = 0.22F;
    public static final float STARTLE_CLOAK_ALPHA = 0.15F;

    public static final int TONGUE_FLICK_DURATION_TICKS = 16;
    public static final int STARTLE_CLOAK_DURATION_TICKS = 140; // 7 seconds
    public static final int DEFAULT_SCALE_REGROW_TICKS = 1800;  // 90 seconds

    public static final int SUBSTRATE_MOSS_GRASS = 0;
    public static final int SUBSTRATE_BIRCH_PEAR = 1;
    public static final int SUBSTRATE_GLASS_SAND = 2;
    public static final int SUBSTRATE_STONE_CALCITE = 3;
    public static final int SUBSTRATE_MIRAGE_CLOAK = 4;
    public static final int SUBSTRATE_CRIMSON_SANGUINE = 5;

    private static final EntityDataAccessor<Float> TARGET_ALPHA =
            SynchedEntityData.defineId(MossyBarkChameleonEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SUBSTRATE_MODE =
            SynchedEntityData.defineId(MossyBarkChameleonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TONGUE_TICKS =
            SynchedEntityData.defineId(MossyBarkChameleonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STARTLE_CLOAK_TICKS =
            SynchedEntityData.defineId(MossyBarkChameleonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> HAS_SCALES =
            SynchedEntityData.defineId(MossyBarkChameleonEntity.class, EntityDataSerializers.BOOLEAN);

    private static final ResourceLocation BARK_CHAMELEON_SCALE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bark_chameleon_scale");
    private static final ResourceLocation MIRAGE_POLLEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_pollen");
    private static final ResourceLocation AMBER_NECTAR_BOTTLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_nectar_bottle");
    private static final ResourceLocation DOUBLE_VISION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "double_vision");

    private static final ResourceLocation SHIMMERING_MIRAGE_BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shimmering_mirage_blossom");
    private static final ResourceLocation AMBER_NECTAR_BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_nectar_blossom");
    private static final ResourceLocation SUN_DEW_PRISM_LILY_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_dew_prism_lily");
    private static final ResourceLocation SHIMMERPETAL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shimmerpetal");

    private static final DustParticleOptions MIRAGE_CYAN_DUST = new DustParticleOptions(0x67E8F9, 0.62F);
    private static final DustParticleOptions GLADE_GOLD_DUST = new DustParticleOptions(0xFDE68A, 0.62F);
    private static final DustParticleOptions MOSS_EMERALD_DUST = new DustParticleOptions(0x6EE7B7, 0.58F);

    private int stillPerchTicks = 0;
    private int scaleRegrowCooldown = 0;
    private int feedGiftCooldown = 0;
    private int pollenSnatchCooldown = 140;

    // Client-side smooth interpolation fields
    private float prevCloakAlpha = 1.0F;
    private float clientCloakAlpha = 1.0F;
    private float prevTintR = 1.0F, prevTintG = 1.0F, prevTintB = 1.0F;
    private float clientTintR = 1.0F, clientTintG = 1.0F, clientTintB = 1.0F;
    private int prevClientTongueTicks = 0;

    // Independent swiveling turret-eye scan state (client-side)
    private float prevLeftEyeYaw = 0.0F, leftEyeYaw = 0.0F, leftEyeTargetYaw = 0.0F;
    private float prevLeftEyePitch = 0.0F, leftEyePitch = 0.0F, leftEyeTargetPitch = 0.0F;
    private float prevRightEyeYaw = 0.0F, rightEyeYaw = 0.0F, rightEyeTargetYaw = 0.0F;
    private float prevRightEyePitch = 0.0F, rightEyePitch = 0.0F, rightEyeTargetPitch = 0.0F;
    private int leftEyeTimer = 12;
    private int rightEyeTimer = 24;

    public MossyBarkChameleonEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 28.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 0.9D)
                .add(Attributes.FOLLOW_RANGE, 18.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TARGET_ALPHA, OPAQUE_WALK_ALPHA);
        builder.define(SUBSTRATE_MODE, SUBSTRATE_MOSS_GRASS);
        builder.define(TONGUE_TICKS, 0);
        builder.define(STARTLE_CLOAK_TICKS, 0);
        builder.define(HAS_SCALES, true);
    }

    public float getTargetAlpha() {
        return this.entityData.get(TARGET_ALPHA);
    }

    public void setTargetAlpha(float alpha) {
        this.entityData.set(TARGET_ALPHA, Mth.clamp(alpha, STARTLE_CLOAK_ALPHA, OPAQUE_WALK_ALPHA));
    }

    public int getSubstrateMode() {
        return this.entityData.get(SUBSTRATE_MODE);
    }

    public void setSubstrateMode(int mode) {
        this.entityData.set(SUBSTRATE_MODE, Mth.clamp(mode, SUBSTRATE_MOSS_GRASS, SUBSTRATE_CRIMSON_SANGUINE));
    }

    public int getTongueTicks() {
        return this.entityData.get(TONGUE_TICKS);
    }

    public void setTongueTicks(int ticks) {
        this.entityData.set(TONGUE_TICKS, Math.max(0, ticks));
    }

    public int getStartleCloakTicks() {
        return this.entityData.get(STARTLE_CLOAK_TICKS);
    }

    public void setStartleCloakTicks(int ticks) {
        this.entityData.set(STARTLE_CLOAK_TICKS, Math.max(0, ticks));
    }

    public boolean hasScales() {
        return this.entityData.get(HAS_SCALES);
    }

    public void setHasScales(boolean hasScales) {
        this.entityData.set(HAS_SCALES, hasScales);
    }

    public float getSmoothedCloakAlpha(float partialTick) {
        return Mth.clamp(Mth.lerp(partialTick, this.prevCloakAlpha, this.clientCloakAlpha), STARTLE_CLOAK_ALPHA, OPAQUE_WALK_ALPHA);
    }

    public float getSmoothedTintR(float partialTick) {
        return Mth.lerp(partialTick, this.prevTintR, this.clientTintR);
    }

    public float getSmoothedTintG(float partialTick) {
        return Mth.lerp(partialTick, this.prevTintG, this.clientTintG);
    }

    public float getSmoothedTintB(float partialTick) {
        return Mth.lerp(partialTick, this.prevTintB, this.clientTintB);
    }

    public float getLeftEyeYaw(float partialTick) {
        return Mth.lerp(partialTick, this.prevLeftEyeYaw, this.leftEyeYaw);
    }

    public float getLeftEyePitch(float partialTick) {
        return Mth.lerp(partialTick, this.prevLeftEyePitch, this.leftEyePitch);
    }

    public float getRightEyeYaw(float partialTick) {
        return Mth.lerp(partialTick, this.prevRightEyeYaw, this.rightEyeYaw);
    }

    public float getRightEyePitch(float partialTick) {
        return Mth.lerp(partialTick, this.prevRightEyePitch, this.rightEyePitch);
    }

    public float getTongueExtendProgress(float partialTick) {
        float interp = Mth.lerp(partialTick, (float) this.prevClientTongueTicks, (float) this.getTongueTicks());
        if (interp <= 0.001F) {
            return 0.0F;
        }
        return Mth.clamp(1.0F - (interp / (float) TONGUE_FLICK_DURATION_TICKS), 0.0F, 1.0F);
    }

    public static boolean isChameleonFavoriteFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.SPIDER_EYE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return MIRAGE_POLLEN_ID.equals(key) || AMBER_NECTAR_BOTTLE_ID.equals(key);
    }

    public static boolean isNectarOrMirageBloom(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return SHIMMERING_MIRAGE_BLOSSOM_ID.equals(key)
                || AMBER_NECTAR_BLOSSOM_ID.equals(key)
                || SUN_DEW_PRISM_LILY_ID.equals(key)
                || SHIMMERPETAL_ID.equals(key)
                || state.is(BlockTags.FLOWERS);
    }

    public static boolean isChameleonSpawnGround(BlockGetter level, BlockPos belowPos, BlockState belowState) {
        if (belowState == null || belowState.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(belowState.getBlock()).getPath();
        if (belowState.is(Blocks.GRASS_BLOCK)
                || belowState.is(Blocks.DIRT)
                || belowState.is(Blocks.COARSE_DIRT)
                || belowState.is(Blocks.PODZOL)
                || belowState.is(Blocks.MOSS_BLOCK)
                || belowState.is(Blocks.SAND)
                || belowState.is(Blocks.CALCITE)
                || belowState.is(BlockTags.LOGS)
                || belowState.is(BlockTags.LEAVES)
                || belowState.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || path.contains("moss")
                || path.contains("overgrown")
                || path.contains("glass_sand")
                || path.contains("calcite")
                || path.contains("vitreous")) {
            return true;
        }
        return belowState.getFluidState().isEmpty() && belowState.isFaceSturdy(level, belowPos, Direction.UP);
    }

    public static boolean checkMossyBarkChameleonSpawnRules(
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
        return isChameleonSpawnGround(level, belowPos, below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            belowPos = belowPos.below();
            below = level.getBlockState(belowPos);
        }
        if (isChameleonSpawnGround(level, belowPos, below)) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        String path = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if (below.is(BlockTags.LOGS) || below.is(Blocks.MOSS_BLOCK) || path.contains("moss") || path.contains("glass_sand")) {
            return 11.0F;
        }
        if (isChameleonSpawnGround(level, pos.below(), below)) {
            return 4.0F;
        }
        return 0.0F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.45D));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.05D, MossyBarkChameleonEntity::isChameleonFavoriteFood, false));
        this.goalSelector.addGoal(3, new ChameleonPollenSnatchGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D, 0.008F));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.5F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        if (effectInstance.is(MobEffects.POISON)) {
            return false;
        }
        Optional<Holder.Reference<MobEffect>> dvHolder = BuiltInRegistries.MOB_EFFECT.get(DOUBLE_VISION_ID);
        if (dvHolder.isPresent() && effectInstance.is(dvHolder.get())) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(serverLevel, source, amount);
        if (hurt && this.isAlive()) {
            this.triggerStartleTonguePushAndCloak(serverLevel, source.getEntity());
        }
        return hurt;
    }

    private void triggerStartleTonguePushAndCloak(ServerLevel serverLevel, @Nullable Entity rawAttacker) {
        this.setTongueTicks(TONGUE_FLICK_DURATION_TICKS);
        this.setStartleCloakTicks(STARTLE_CLOAK_DURATION_TICKS);
        this.setSubstrateMode(SUBSTRATE_MIRAGE_CLOAK);
        this.setTargetAlpha(STARTLE_CLOAK_ALPHA);
        this.stillPerchTicks = 40;

        if (rawAttacker instanceof LivingEntity attacker && attacker.isAlive() && this.distanceToSqr(attacker) <= 36.0D) {
            this.getLookControl().setLookAt(attacker, 60.0F, 40.0F);
            double dx = this.getX() - attacker.getX();
            double dz = this.getZ() - attacker.getZ();
            if (Math.abs(dx) < 1.0E-4D && Math.abs(dz) < 1.0E-4D) {
                dx = (this.random.nextDouble() - 0.5D);
                dz = (this.random.nextDouble() - 0.5D);
            }
            attacker.knockback(1.10D, dx, dz);
            Vec3 vel = attacker.getDeltaMovement();
            attacker.setDeltaMovement(vel.x, Math.max(vel.y, 0.20D), vel.z);

            Holder<MobEffect> disorient = BuiltInRegistries.MOB_EFFECT.get(DOUBLE_VISION_ID)
                    .<Holder<MobEffect>>map(h -> h)
                    .orElse(MobEffects.SLOWNESS);
            attacker.addEffect(new MobEffectInstance(disorient, 120, 0), this);

            serverLevel.playSound(null, this.getX(), this.getY() + 0.35D, this.getZ(),
                    SoundEvents.FROG_TONGUE, SoundSource.NEUTRAL, 0.95F, 1.25F);
        }

        // Decoy shimmer puff & monster aggro break!
        serverLevel.playSound(null, this.getX(), this.getY() + 0.45D, this.getZ(),
                SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.NEUTRAL, 0.80F, 1.40F);
        serverLevel.sendParticles(MIRAGE_CYAN_DUST,
                this.getX(), this.getY() + 0.45D, this.getZ(),
                20, 0.55D, 0.30D, 0.55D, 0.03D);
        serverLevel.sendParticles(GLADE_GOLD_DUST,
                this.getX(), this.getY() + 0.45D, this.getZ(),
                14, 0.45D, 0.25D, 0.45D, 0.02D);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                this.getX(), this.getY() + 0.50D, this.getZ(),
                10, 0.45D, 0.25D, 0.45D, 0.04D);

        List<Mob> nearbyMobs = serverLevel.getEntitiesOfClass(
                Mob.class,
                this.getBoundingBox().inflate(12.0D),
                m -> m.isAlive() && m.getTarget() == this
        );
        for (Mob mob : nearbyMobs) {
            if (mob instanceof Monster) {
                mob.setTarget(null);
            }
        }
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby() && this.hasScales();
    }

    @Override
    public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears) {
        level.playSound(null, this, SoundEvents.ARMADILLO_BRUSH, soundSource, 1.0F, 1.10F);
        this.setHasScales(false);
        this.scaleRegrowCooldown = DEFAULT_SCALE_REGROW_TICKS;

        Item scaleItem = BuiltInRegistries.ITEM.getOptional(BARK_CHAMELEON_SCALE_ID).orElse(Items.TURTLE_SCUTE);
        int count = 1 + this.random.nextInt(2); // 1-2 Bark-Chameleon Scales
        for (int i = 0; i < count; i++) {
            this.spawnScaleDrop(level, new ItemStack(scaleItem, 1));
        }

        level.sendParticles(MIRAGE_CYAN_DUST,
                this.getX(), this.getY() + 0.45D, this.getZ(),
                10, 0.35D, 0.20D, 0.35D, 0.02D);
    }

    private void spawnScaleDrop(ServerLevel level, ItemStack stack) {
        ItemEntity drop = this.spawnAtLocation(level, stack, 0.40F);
        if (drop != null) {
            drop.setDeltaMovement(drop.getDeltaMovement().add(
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.07D,
                    this.random.nextFloat() * 0.05D,
                    (this.random.nextFloat() - this.random.nextFloat()) * 0.07D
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

        if (isChameleonFavoriteFood(held)) {
            if (this.level() instanceof ServerLevel serverLevel) {
                boolean isBottle = AMBER_NECTAR_BOTTLE_ID.equals(BuiltInRegistries.ITEM.getKey(held.getItem()));
                held.consume(1, player);
                if (isBottle && !player.hasInfiniteMaterials()) {
                    ItemStack emptyBottle = new ItemStack(Items.GLASS_BOTTLE);
                    if (!player.getInventory().add(emptyBottle)) {
                        player.drop(emptyBottle, false);
                    }
                }

                this.heal(6.0F);
                this.setTongueTicks(TONGUE_FLICK_DURATION_TICKS);
                this.setHasScales(true);
                this.scaleRegrowCooldown = 0;

                serverLevel.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                        SoundEvents.FROG_EAT, SoundSource.NEUTRAL, 0.90F, 1.20F);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.45D, this.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.85F, 1.35F);

                // Happy rainbow-shimmer ripple
                serverLevel.sendParticles(MIRAGE_CYAN_DUST,
                        this.getX(), this.getY() + 0.50D, this.getZ(),
                        10, 0.45D, 0.25D, 0.45D, 0.02D);
                serverLevel.sendParticles(GLADE_GOLD_DUST,
                        this.getX(), this.getY() + 0.50D, this.getZ(),
                        10, 0.45D, 0.25D, 0.45D, 0.02D);
                serverLevel.sendParticles(MOSS_EMERALD_DUST,
                        this.getX(), this.getY() + 0.50D, this.getZ(),
                        10, 0.45D, 0.25D, 0.45D, 0.02D);

                if (this.feedGiftCooldown <= 0) {
                    this.feedGiftCooldown = 400;
                    Item scaleItem = BuiltInRegistries.ITEM.getOptional(BARK_CHAMELEON_SCALE_ID).orElse(Items.TURTLE_SCUTE);
                    this.spawnScaleDrop(serverLevel, new ItemStack(scaleItem, 1));
                }
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    public void performPollenTongueSnatch(ServerLevel serverLevel, Vec3 targetPos) {
        this.getLookControl().setLookAt(targetPos.x, targetPos.y, targetPos.z, 55.0F, 40.0F);
        this.getNavigation().stop();
        this.setTongueTicks(TONGUE_FLICK_DURATION_TICKS);
        this.pollenSnatchCooldown = 160 + this.random.nextInt(140);
        this.heal(4.0F);

        if (!this.hasScales()) {
            this.scaleRegrowCooldown = Math.max(0, this.scaleRegrowCooldown - 800);
            if (this.scaleRegrowCooldown == 0) {
                this.setHasScales(true);
            }
        }

        serverLevel.playSound(null, this.getX(), this.getY() + 0.35D, this.getZ(),
                SoundEvents.FROG_TONGUE, SoundSource.NEUTRAL, 0.75F, 1.35F);
        serverLevel.sendParticles(GLADE_GOLD_DUST,
                targetPos.x, targetPos.y, targetPos.z,
                8, 0.18D, 0.18D, 0.18D, 0.02D);
        serverLevel.sendParticles(MIRAGE_CYAN_DUST,
                this.getX(), this.getY() + 0.45D, this.getZ(),
                8, 0.30D, 0.20D, 0.30D, 0.02D);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                targetPos.x, targetPos.y, targetPos.z,
                4, 0.12D, 0.12D, 0.12D, 0.01D);
    }

    private int classifyUnderfootSubstrate() {
        BlockPos pos = this.blockPosition();
        BlockState feet = this.level().getBlockState(pos);
        BlockState below = this.level().getBlockState(pos.below());
        BlockState sample = (!feet.isAir() && !feet.getFluidState().is(FluidTags.WATER) && feet.blocksMotion()) ? feet : below;
        String path = BuiltInRegistries.BLOCK.getKey(sample.getBlock()).getPath();

        String feetPath = BuiltInRegistries.BLOCK.getKey(feet.getBlock()).getPath();
        if (path.contains("sinew_blade")
                || path.contains("sanguine")
                || path.contains("red_clay_sand")
                || path.contains("red_algae")
                || path.contains("crimson_ridge_moss")
                || path.contains("blood_root_iron_oak")
                || sample.is(Blocks.CRIMSON_NYLIUM)
                || sample.is(Blocks.NETHERRACK)
                || feetPath.contains("red_algae")
                || feetPath.contains("sanguine")) {
            return SUBSTRATE_CRIMSON_SANGUINE;
        }
        if (feet.getFluidState().is(FluidTags.WATER)
                || sample.is(Blocks.SAND)
                || sample.is(Blocks.RED_SAND)
                || sample.is(Blocks.SANDSTONE)
                || path.contains("glass_sand")) {
            return SUBSTRATE_GLASS_SAND;
        }
        if (sample.is(Blocks.BIRCH_LOG)
                || sample.is(Blocks.STRIPPED_BIRCH_LOG)
                || sample.is(Blocks.BIRCH_PLANKS)
                || sample.is(Blocks.BIRCH_LEAVES)
                || sample.is(BlockTags.LOGS)
                || sample.is(BlockTags.PLANKS)
                || path.contains("aureate_pear")
                || path.contains("birch")) {
            return SUBSTRATE_BIRCH_PEAR;
        }
        if (sample.is(Blocks.CALCITE)
                || sample.is(Blocks.STONE)
                || sample.is(Blocks.DIORITE)
                || path.contains("calcite")
                || path.contains("vitreous")
                || (sample.is(BlockTags.BASE_STONE_OVERWORLD) && !path.contains("overgrown"))) {
            return SUBSTRATE_STONE_CALCITE;
        }
        return SUBSTRATE_MOSS_GRASS;
    }

    public static float[] targetRgbForSubstrate(int mode) {
        return switch (mode) {
            case SUBSTRATE_BIRCH_PEAR -> new float[]{1.00F, 0.96F, 0.84F};      // Warm birch & aureate pear cream-gold
            case SUBSTRATE_GLASS_SAND -> new float[]{0.86F, 0.99F, 1.00F};      // Pearlescent glass-sand cyan
            case SUBSTRATE_STONE_CALCITE -> new float[]{0.92F, 0.95F, 0.99F};   // Cool lichen-quartz stone
            case SUBSTRATE_MIRAGE_CLOAK -> new float[]{0.82F, 0.98F, 1.00F};    // Deep startle Mirage refraction
            case SUBSTRATE_CRIMSON_SANGUINE -> new float[]{1.00F, 0.66F, 0.72F}; // Crimson Orchard Red-Algae & Sanguine bark
            default -> new float[]{0.92F, 1.00F, 0.90F};                        // Emerald-sage moss & grass
        };
    }

    @Override
    public void tick() {
        if (this.level().isClientSide()) {
            this.prevCloakAlpha = this.clientCloakAlpha;
            this.prevTintR = this.clientTintR;
            this.prevTintG = this.clientTintG;
            this.prevTintB = this.clientTintB;
            this.prevClientTongueTicks = this.getTongueTicks();

            this.prevLeftEyeYaw = this.leftEyeYaw;
            this.prevLeftEyePitch = this.leftEyePitch;
            this.prevRightEyeYaw = this.rightEyeYaw;
            this.prevRightEyePitch = this.rightEyePitch;
        }

        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            int tt = this.getTongueTicks();
            if (tt > 0) {
                this.setTongueTicks(tt - 1);
            }
            if (this.feedGiftCooldown > 0) {
                this.feedGiftCooldown--;
            }
            if (this.pollenSnatchCooldown > 0) {
                this.pollenSnatchCooldown--;
            }
            if (!this.hasScales()) {
                if (this.scaleRegrowCooldown > 0) {
                    this.scaleRegrowCooldown--;
                }
                if (this.scaleRegrowCooldown <= 0) {
                    this.setHasScales(true);
                }
            }

            int cloak = this.getStartleCloakTicks();
            if (cloak > 0) {
                this.setStartleCloakTicks(cloak - 1);
                this.setSubstrateMode(SUBSTRATE_MIRAGE_CLOAK);
                this.setTargetAlpha(STARTLE_CLOAK_ALPHA);
            } else {
                if (this.tickCount % 10 == 0) {
                    this.setSubstrateMode(this.classifyUnderfootSubstrate());
                }
                double horizSpdSqr = this.getDeltaMovement().horizontalDistanceSqr();
                if (this.onGround() && horizSpdSqr < 4.0E-4D) {
                    this.stillPerchTicks = Math.min(200, this.stillPerchTicks + 1);
                } else {
                    this.stillPerchTicks = 0;
                }

                if (this.stillPerchTicks >= 25) {
                    this.setTargetAlpha(PERCHED_CAMO_ALPHA);
                } else if (horizSpdSqr < 0.0035D) {
                    this.setTargetAlpha(0.76F);
                } else {
                    this.setTargetAlpha(OPAQUE_WALK_ALPHA);
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientCamouflageAndTurretEyes();
        }
    }

    private void updateClientCamouflageAndTurretEyes() {
        float desiredAlpha = this.getTargetAlpha();
        this.clientCloakAlpha = Mth.lerp(0.12F, this.clientCloakAlpha, desiredAlpha);

        float[] rgb = targetRgbForSubstrate(this.getSubstrateMode());
        this.clientTintR = Mth.lerp(0.10F, this.clientTintR, rgb[0]);
        this.clientTintG = Mth.lerp(0.10F, this.clientTintG, rgb[1]);
        this.clientTintB = Mth.lerp(0.10F, this.clientTintB, rgb[2]);

        if (!this.isAlive()) {
            return;
        }

        // Independent left & right turret-eye scanning!
        if (--this.leftEyeTimer <= 0) {
            this.leftEyeTimer = 16 + this.random.nextInt(22);
            this.leftEyeTargetYaw = (this.random.nextFloat() - 0.5F) * 52.0F;
            this.leftEyeTargetPitch = (this.random.nextFloat() - 0.5F) * 32.0F;
        }
        if (--this.rightEyeTimer <= 0) {
            this.rightEyeTimer = 20 + this.random.nextInt(24);
            this.rightEyeTargetYaw = (this.random.nextFloat() - 0.5F) * 52.0F;
            this.rightEyeTargetPitch = (this.random.nextFloat() - 0.5F) * 32.0F;
        }
        this.leftEyeYaw = Mth.lerp(0.22F, this.leftEyeYaw, this.leftEyeTargetYaw);
        this.leftEyePitch = Mth.lerp(0.22F, this.leftEyePitch, this.leftEyeTargetPitch);
        this.rightEyeYaw = Mth.lerp(0.22F, this.rightEyeYaw, this.rightEyeTargetYaw);
        this.rightEyePitch = Mth.lerp(0.22F, this.rightEyePitch, this.rightEyeTargetPitch);

        // Faint prismatic shimmer motes while cloaked/translucent
        if (this.clientCloakAlpha < 0.45F && this.random.nextInt(18) == 0) {
            DustParticleOptions mote = this.random.nextBoolean() ? MIRAGE_CYAN_DUST : GLADE_GOLD_DUST;
            this.level().addParticle(
                    mote,
                    this.getRandomX(0.55D),
                    this.getY() + 0.25D + this.random.nextDouble() * 0.35D,
                    this.getRandomZ(0.55D),
                    0.0D, 0.01D, 0.0D
            );
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("HasScales", Codec.BOOL, this.hasScales());
        output.store("ScaleRegrowCooldown", Codec.INT, this.scaleRegrowCooldown);
        output.store("SubstrateMode", Codec.INT, this.getSubstrateMode());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setHasScales(input.read("HasScales", Codec.BOOL).orElse(true));
        this.scaleRegrowCooldown = input.read("ScaleRegrowCooldown", Codec.INT).orElse(0);
        this.setSubstrateMode(input.read("SubstrateMode", Codec.INT).orElse(SUBSTRATE_MOSS_GRASS));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.AXOLOTL_IDLE_AIR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.FROG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.45F;
    }

    @Override
    public float getVoicePitch() {
        return 1.25F + (this.random.nextFloat() - 0.5F) * 0.18F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.MOSS_STEP, 0.20F, 1.15F);
    }

    /**
     * Periodically uncoils the chameleon's coral-red blocky spiral tongue toward nearby Mirage/Nectar blooms,
     * pollinating Bees, or shimmering glade air motes within 3.5 blocks!
     */
    static final class ChameleonPollenSnatchGoal extends Goal {
        private final MossyBarkChameleonEntity chameleon;
        private @Nullable Vec3 snatchTarget;

        ChameleonPollenSnatchGoal(MossyBarkChameleonEntity chameleon) {
            this.chameleon = chameleon;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.chameleon.pollenSnatchCooldown > 0
                    || this.chameleon.getStartleCloakTicks() > 0
                    || this.chameleon.getTongueTicks() > 0
                    || !this.chameleon.onGround()) {
                return false;
            }
            if (this.chameleon.getRandom().nextInt(16) != 0) {
                return false;
            }
            this.snatchTarget = this.findNearbyBloomOrPollenMote();
            return this.snatchTarget != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.chameleon.getTongueTicks() > 0;
        }

        @Override
        public void start() {
            if (this.snatchTarget != null && this.chameleon.level() instanceof ServerLevel serverLevel) {
                this.chameleon.performPollenTongueSnatch(serverLevel, this.snatchTarget);
            }
        }

        @Override
        public void stop() {
            this.snatchTarget = null;
        }

        private @Nullable Vec3 findNearbyBloomOrPollenMote() {
            Level level = this.chameleon.level();
            BlockPos origin = this.chameleon.blockPosition();

            // 1. Check for nearby pollinating Bee (harmless pollen-mote snatch near bee!)
            List<Bee> bees = level.getEntitiesOfClass(
                    Bee.class,
                    this.chameleon.getBoundingBox().inflate(3.5D),
                    Entity::isAlive
            );
            if (!bees.isEmpty()) {
                Bee bee = bees.get(0);
                return new Vec3(bee.getX(), bee.getY() + 0.25D, bee.getZ());
            }

            // 2. Check for Shimmering Mirage Blossom, Amber Nectar Blossom, Sun-Dew Prism-Lily, or flowers within 3.5 blocks
            BlockPos bestBloom = null;
            double bestDist = Double.MAX_VALUE;
            for (BlockPos check : BlockPos.betweenClosed(origin.offset(-3, -1, -3), origin.offset(3, 2, 3))) {
                double d = check.distToCenterSqr(this.chameleon.position());
                if (d < 1.0D || d > 12.25D) {
                    continue;
                }
                if (isNectarOrMirageBloom(level.getBlockState(check)) && d < bestDist) {
                    bestDist = d;
                    bestBloom = check.immutable();
                }
            }
            if (bestBloom != null) {
                return new Vec3(bestBloom.getX() + 0.5D, bestBloom.getY() + 0.45D, bestBloom.getZ() + 0.5D);
            }

            // 3. Occasional airborne glade pollen mote snatch directly ahead
            if (this.chameleon.getRandom().nextFloat() < 0.40F) {
                float yawRad = this.chameleon.getYRot() * Mth.DEG_TO_RAD;
                double mx = this.chameleon.getX() - Mth.sin(yawRad) * 2.2D;
                double my = this.chameleon.getY() + 0.45D + this.chameleon.getRandom().nextDouble() * 0.45D;
                double mz = this.chameleon.getZ() + Mth.cos(yawRad) * 2.2D;
                if (level.getBlockState(BlockPos.containing(mx, my, mz)).isAir()) {
                    return new Vec3(mx, my, mz);
                }
            }
            return null;
        }
    }
}
