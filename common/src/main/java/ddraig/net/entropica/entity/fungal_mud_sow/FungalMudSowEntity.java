package ddraig.net.entropica.entity.fungal_mud_sow;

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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
 * M1 — Fungal Mud-Sow ({@code entropica:fungal_mud_sow}, Canonical Fauna 16).
 * Stocky, peat-caked neutral wild sow draped in a mossy leaf-cape with three stemmed red-and-white
 * dorsal mushrooms, native to {@code 4.45 Spore Orchard}.
 * <ul>
 *   <li><b>Stats</b>: {@code 40.0} Health, {@code 0.25} Speed, {@code 6.0} Attack, {@code 3.0} Armor,
 *       {@code 0.35} Knockback Resistance, {@code 1.0} Step Height; immune to {@link MobEffects#POISON}.</li>
 *   <li><b>Shearable Dorsal Mushrooms</b>: Using {@link Items#SHEARS} harmlessly harvests {@code 2-3}
 *       {@link Items#RED_MUSHROOM} + {@code 1} {@code entropica:fungal_mud_peat} ({@code 2}-minute regrow cooldown,
 *       or immediate regrowth upon mud/moss wallowing). Feeding mushrooms heals {@code 4.0F} HP and speeds regrowth.</li>
 *   <li><b>Mud / Loam / Moss Wallowing</b>: Every {@code 200..400} ticks when on or beside mud, loam, moss, podzol,
 *       or shallow water, playfully wallows for {@code 40} ticks, rolling its body and regrowing dorsal mushrooms.</li>
 *   <li><b>Defensive Poison Headbutt</b>: Peaceful unless provoked; melee headbutt lunges deal {@code 6.0} damage
 *       and inflict {@code 6s} {@code Poison I}.</li>
 * </ul>
 */
public class FungalMudSowEntity extends PathfinderMob implements Shearable {

    public static final int DEFAULT_REGROW_COOLDOWN_TICKS = 2400; // 2 minutes
    public static final int WALLOW_DURATION_TICKS = 40;
    public static final int HEADBUTT_ANIM_DURATION_TICKS = 12;

    private static final byte EVENT_HEADBUTT = 4;

    private static final EntityDataAccessor<Boolean> HAS_MUSHROOMS =
            SynchedEntityData.defineId(FungalMudSowEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> WALLOW_TICKS =
            SynchedEntityData.defineId(FungalMudSowEntity.class, EntityDataSerializers.INT);

    private static final ResourceLocation FUNGAL_MUD_PEAT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fungal_mud_peat");
    private static final ResourceLocation MYCELIAL_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_taiga_loam");
    private static final ResourceLocation VITAE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_moss");
    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");

    private int regrowCooldown = 0;
    private int nextWallowTimer = 240;
    private int clientHeadbuttTicks = 0;
    private int prevClientHeadbuttTicks = 0;
    private int prevClientWallowTicks = 0;

    public FungalMudSowEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.TEMPT_RANGE, 10.0D);
    }

    public static boolean isMushroomFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.BROWN_MUSHROOM) || stack.is(Items.RED_MUSHROOM));
    }

    public static boolean isMudSowSpawnSurface(BlockState state) {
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

    public static boolean checkFungalMudSowSpawnRules(
            EntityType<FungalMudSowEntity> type,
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
        return isMudSowSpawnSurface(below);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos belowPos = this.blockPosition().below();
        BlockState below = level.getBlockState(belowPos);
        if (!below.blocksMotion() && below.getFluidState().isEmpty() && !below.isAir()) {
            below = level.getBlockState(belowPos.below());
        }
        if (isMudSowSpawnSurface(below)) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        if (isWallowSubstrateAt(level, pos.below()) || isShallowWaterAt(level, pos)) {
            return 12.0F;
        }
        if (isMudSowSpawnSurface(level.getBlockState(pos.below()))) {
            return 4.0F;
        }
        return 0.0F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_MUSHROOMS, true);
        builder.define(WALLOW_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(2, new MudWallowGoal(this));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.10D, FungalMudSowEntity::isMushroomFood, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.95D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    public boolean hasMushrooms() {
        return this.entityData.get(HAS_MUSHROOMS);
    }

    public void setHasMushrooms(boolean hasMushrooms) {
        this.entityData.set(HAS_MUSHROOMS, hasMushrooms);
    }

    public int getWallowTicks() {
        return this.entityData.get(WALLOW_TICKS);
    }

    public void setWallowTicks(int ticks) {
        this.entityData.set(WALLOW_TICKS, Math.max(0, ticks));
    }

    public float getWallowProgress(float partialTick) {
        float interpTicks = Mth.lerp(partialTick, (float) this.prevClientWallowTicks, (float) this.getWallowTicks());
        if (interpTicks <= 0.001F) {
            return 0.0F;
        }
        return Mth.clamp(1.0F - (interpTicks / (float) WALLOW_DURATION_TICKS), 0.0F, 1.0F);
    }

    public float getHeadbuttAnim(float partialTick) {
        float interpTicks = Mth.lerp(partialTick, (float) this.prevClientHeadbuttTicks, (float) this.clientHeadbuttTicks);
        if (interpTicks <= 0.001F) {
            return 0.0F;
        }
        return Mth.clamp(1.0F - (interpTicks / (float) HEADBUTT_ANIM_DURATION_TICKS), 0.0F, 1.0F);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        if (effectInstance.is(MobEffects.POISON)) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby() && this.hasMushrooms();
    }

    @Override
    public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears) {
        level.playSound(null, this, SoundEvents.MOOSHROOM_SHEAR, soundSource, 1.0F, 1.0F);
        this.setHasMushrooms(false);
        this.regrowCooldown = DEFAULT_REGROW_COOLDOWN_TICKS;

        int redShroomCount = 2 + this.random.nextInt(2); // 2-3 Red Mushrooms
        for (int i = 0; i < redShroomCount; i++) {
            this.spawnShearedItem(level, new ItemStack(Items.RED_MUSHROOM, 1));
        }

        Item peatItem = BuiltInRegistries.ITEM.getOptional(FUNGAL_MUD_PEAT_ID).orElse(Items.BROWN_MUSHROOM);
        this.spawnShearedItem(level, new ItemStack(peatItem, 1));

        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                this.getX(), this.getY() + 0.95D, this.getZ(),
                12, 0.35D, 0.25D, 0.35D, 0.03D);
    }

    private void spawnShearedItem(ServerLevel level, ItemStack stack) {
        ItemEntity drop = this.spawnAtLocation(level, stack, 0.80F);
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

        // Harmless back-mushroom shearing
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

        // Mushroom feeding: heals 4.0F HP and speeds up dorsal mushroom regrowth!
        if (isMushroomFood(held) && (this.getHealth() < this.getMaxHealth() || !this.hasMushrooms())) {
            if (this.level() instanceof ServerLevel serverLevel) {
                held.consume(1, player);
                this.heal(4.0F);
                serverLevel.playSound(null, this.getX(), this.getY() + 0.6D, this.getZ(),
                        SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.90F, 1.05F);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.85D, this.getZ(),
                        8, 0.40D, 0.25D, 0.40D, 0.02D);

                if (!this.hasMushrooms()) {
                    this.regrowCooldown = Math.max(0, this.regrowCooldown - 800);
                    if (this.regrowCooldown == 0) {
                        this.regrowMushrooms(serverLevel);
                    }
                }
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    public void regrowMushrooms(ServerLevel serverLevel) {
        if (!this.hasMushrooms()) {
            this.setHasMushrooms(true);
            this.regrowCooldown = 0;
            serverLevel.playSound(null, this.getX(), this.getY() + 0.7D, this.getZ(),
                    SoundEvents.SPORE_BLOSSOM_PLACE, SoundSource.NEUTRAL, 0.90F, 1.10F);
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    this.getX(), this.getY() + 0.95D, this.getZ(),
                    10, 0.45D, 0.25D, 0.45D, 0.02D);
            serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getX(), this.getY() + 0.95D, this.getZ(),
                    14, 0.45D, 0.30D, 0.45D, 0.03D);
        }
    }

    public static boolean isWallowSubstrateAt(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.MUD)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.PODZOL)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return MYCELIAL_TAIGA_LOAM_ID.equals(key) || VITAE_MOSS_ID.equals(key);
    }

    public static boolean isShallowWaterAt(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER) && !state.getFluidState().is(FluidTags.WATER)) {
            return false;
        }
        BlockState above = level.getBlockState(pos.above());
        BlockState below = level.getBlockState(pos.below());
        return above.getFluidState().isEmpty() && below.blocksMotion();
    }

    public boolean isTouchingOrAdjacentToWallowSpot() {
        BlockPos center = this.blockPosition();
        Level lvl = this.level();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos checkFeet = center.offset(dx, 0, dz);
                BlockPos checkBelow = center.offset(dx, -1, dz);
                if (isWallowSubstrateAt(lvl, checkBelow)
                        || isWallowSubstrateAt(lvl, checkFeet)
                        || isShallowWaterAt(lvl, checkFeet)
                        || isShallowWaterAt(lvl, checkBelow)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void startWallowing(ServerLevel serverLevel) {
        this.setWallowTicks(WALLOW_DURATION_TICKS);
        this.nextWallowTimer = 200 + this.random.nextInt(201); // 200..400 ticks
        this.getNavigation().stop();
        serverLevel.playSound(null, this.getX(), this.getY() + 0.4D, this.getZ(),
                SoundEvents.MUD_STEP, SoundSource.NEUTRAL, 0.95F, 0.85F);
        serverLevel.playSound(null, this.getX(), this.getY() + 0.5D, this.getZ(),
                SoundEvents.PIG_AMBIENT, SoundSource.NEUTRAL, 0.85F, 0.90F);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        level.broadcastEntityEvent(this, EVENT_HEADBUTT);

        // Headbutt forward lunge toward target
        Vec3 dir = target.position().subtract(this.position());
        double horizLen = Math.hypot(dir.x, dir.z);
        if (horizLen > 1.0E-4D) {
            this.setDeltaMovement(this.getDeltaMovement().add(
                    (dir.x / horizLen) * 0.24D,
                    0.08D,
                    (dir.z / horizLen) * 0.24D
            ));
            this.hasImpulse = true;
        }

        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        boolean hit = target.hurtServer(level, this.damageSources().mobAttack(this), damage);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0), this); // 6s Poison I
            double dx = this.getX() - living.getX();
            double dz = this.getZ() - living.getZ();
            living.knockback(0.65D, dx, dz);

            level.playSound(null, this.getX(), this.getY() + 0.6D, this.getZ(),
                    SoundEvents.HOGLIN_ATTACK, SoundSource.NEUTRAL, 0.75F, 1.15F);
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ(),
                    14, 0.30D, 0.30D, 0.30D, 0.04D);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_HEADBUTT) {
            this.clientHeadbuttTicks = HEADBUTT_ANIM_DURATION_TICKS;
            this.prevClientHeadbuttTicks = HEADBUTT_ANIM_DURATION_TICKS;
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        if (this.level().isClientSide()) {
            this.prevClientWallowTicks = this.getWallowTicks();
            this.prevClientHeadbuttTicks = this.clientHeadbuttTicks;
            if (this.clientHeadbuttTicks > 0) {
                this.clientHeadbuttTicks--;
            }
        }

        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            int wallow = this.getWallowTicks();
            if (wallow > 0) {
                if (this.getTarget() != null) {
                    this.setWallowTicks(0);
                } else {
                    int next = wallow - 1;
                    this.setWallowTicks(next);
                    this.getNavigation().stop();

                    if (next % 5 == 0) {
                        serverLevel.sendParticles(
                                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()),
                                this.getX(), this.getY() + 0.35D, this.getZ(),
                                8, 0.45D, 0.20D, 0.45D, 0.06D);
                        serverLevel.sendParticles(
                                ParticleTypes.SPORE_BLOSSOM_AIR,
                                this.getX(), this.getY() + 0.75D, this.getZ(),
                                4, 0.40D, 0.25D, 0.40D, 0.02D);
                    }
                    if (next == 20) {
                        serverLevel.sendParticles(
                                ParticleTypes.HAPPY_VILLAGER,
                                this.getX(), this.getY() + 0.80D, this.getZ(),
                                7, 0.45D, 0.25D, 0.45D, 0.02D);
                        serverLevel.playSound(null, this.getX(), this.getY() + 0.3D, this.getZ(),
                                SoundEvents.MUD_STEP, SoundSource.NEUTRAL, 0.85F, 0.95F);
                        this.regrowMushrooms(serverLevel);
                    }
                    if (next == 0) {
                        this.regrowMushrooms(serverLevel);
                    }
                }
            } else {
                if (!this.hasMushrooms()) {
                    if (this.regrowCooldown > 0) {
                        this.regrowCooldown--;
                    }
                    if (this.regrowCooldown <= 0) {
                        this.regrowMushrooms(serverLevel);
                    }
                }

                if (this.getTarget() == null) {
                    if (this.nextWallowTimer > 0) {
                        this.nextWallowTimer--;
                    }
                    if (this.nextWallowTimer <= 0 && this.onGround() && this.isTouchingOrAdjacentToWallowSpot()) {
                        this.startWallowing(serverLevel);
                    }
                }
            }
        } else if (this.level().isClientSide()) {
            if (this.hasMushrooms() && this.random.nextInt(24) == 0) {
                this.level().addParticle(
                        ParticleTypes.SPORE_BLOSSOM_AIR,
                        this.getRandomX(0.50D),
                        this.getY() + 0.90D + this.random.nextDouble() * 0.25D,
                        this.getRandomZ(0.50D),
                        0.0D, -0.01D, 0.0D
                );
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("HasMushrooms", Codec.BOOL, this.hasMushrooms());
        output.store("WallowTicks", Codec.INT, this.getWallowTicks());
        output.store("RegrowCooldown", Codec.INT, this.regrowCooldown);
        output.store("NextWallowTimer", Codec.INT, this.nextWallowTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setHasMushrooms(input.read("HasMushrooms", Codec.BOOL).orElse(true));
        this.setWallowTicks(input.read("WallowTicks", Codec.INT).orElse(0));
        this.regrowCooldown = input.read("RegrowCooldown", Codec.INT).orElse(0);
        this.nextWallowTimer = input.read("NextWallowTimer", Codec.INT).orElse(240);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIG_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.82F + (this.random.nextFloat() - 0.5F) * 0.16F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.PIG_STEP, 0.25F, 0.88F);
    }

    /**
     * Seeks nearby mud, loam, moss, podzol, or shallow water every 200..400 ticks and wallows playfully for 40 ticks.
     */
    static final class MudWallowGoal extends Goal {
        private final FungalMudSowEntity sow;
        private @Nullable BlockPos targetWallowSpot;

        MudWallowGoal(FungalMudSowEntity sow) {
            this.sow = sow;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.sow.getTarget() != null) {
                return false;
            }
            if (this.sow.getWallowTicks() > 0) {
                return true;
            }
            if (this.sow.nextWallowTimer > 0) {
                return false;
            }
            if (this.sow.isTouchingOrAdjacentToWallowSpot()) {
                return true;
            }
            if (this.sow.getRandom().nextInt(12) != 0) {
                return false;
            }
            this.targetWallowSpot = this.findNearbyWallowSpot(6);
            return this.targetWallowSpot != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.sow.getTarget() != null) {
                return false;
            }
            if (this.sow.getWallowTicks() > 0) {
                return true;
            }
            return this.targetWallowSpot != null && !this.sow.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (this.sow.level() instanceof ServerLevel serverLevel) {
                if (this.sow.getWallowTicks() <= 0 && this.sow.isTouchingOrAdjacentToWallowSpot()) {
                    this.sow.startWallowing(serverLevel);
                    this.targetWallowSpot = null;
                } else if (this.targetWallowSpot != null) {
                    this.sow.getNavigation().moveTo(
                            this.targetWallowSpot.getX() + 0.5D,
                            this.targetWallowSpot.getY() + 1.0D,
                            this.targetWallowSpot.getZ() + 0.5D,
                            1.0D
                    );
                }
            }
        }

        @Override
        public void stop() {
            this.targetWallowSpot = null;
        }

        @Override
        public void tick() {
            if (!(this.sow.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            if (this.sow.getWallowTicks() > 0) {
                this.sow.getNavigation().stop();
                return;
            }
            if (this.sow.isTouchingOrAdjacentToWallowSpot()) {
                this.sow.startWallowing(serverLevel);
                this.targetWallowSpot = null;
            }
        }

        private @Nullable BlockPos findNearbyWallowSpot(int radius) {
            BlockPos origin = this.sow.blockPosition();
            Level level = this.sow.level();
            BlockPos best = null;
            double bestDist = Double.MAX_VALUE;
            for (BlockPos check : BlockPos.betweenClosed(
                    origin.offset(-radius, -2, -radius),
                    origin.offset(radius, 2, radius))) {
                boolean valid = (isWallowSubstrateAt(level, check) && level.getBlockState(check.above()).isAir())
                        || isShallowWaterAt(level, check.above());
                if (valid) {
                    double d = origin.distSqr(check);
                    if (d < bestDist) {
                        bestDist = d;
                        best = check.immutable();
                    }
                }
            }
            return best;
        }
    }
}
