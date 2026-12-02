package ddraig.net.entropica.entity.eclipse_ibex;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Biome #21 (3.21 Shaded Ridge) Signature Fauna — Eclipse Crag-Ibex (entropica:eclipse_ibex).
 * Sure-footed alpine sentinel attuned to Eclipse, Aegis, and Umbral Materia currents:
 * - Zero fall damage on mountain stone, basalt, deepslate, moss, and Void/Aegis Quartz crags (1.5-block step height).
 * - Periodically vaults 2–4 block sheer basalt ledges and narrow mountain chasms cleanly (Event 90).
 * - Neutral toward players unless provoked, while proactively ramming hostile Monsters lurking in shadow (Event 91),
 *   knocking them back with a violet-cyan Aegis corona burst and brief Slowness.
 * - Peacefully sheds 1x Eclipse Ibex Horn and grants 30s of Umbral Aegis when brushed or fed Penumbra Bellwort,
 *   Aegis-Spire Petal, or Blue Frozen Moss (1200-tick cooldown; breeds with Penumbra Bellwort, Event 92).
 */
public class EclipseIbexEntity extends Animal {

    public static final int HORN_SHED_COOLDOWN_TICKS = 1200; // 60s
    public static final int CLIFF_LEAP_DURATION_TICKS = 23; // 1.15s
    public static final int HORN_BUTT_RAM_DURATION_TICKS = 21; // 1.05s
    public static final int CORONA_WARD_BLEAT_DURATION_TICKS = 32; // 1.60s
    public static final int HURT_ANIM_DURATION_TICKS = 13; // 0.65s
    public static final int DEATH_ANIM_DURATION_TICKS = 23; // 1.15s

    // Verified 100% unallocated custom entity event IDs in MC 1.21.10 and Entropica
    public static final byte EVENT_CLIFF_LEAP = 90;
    public static final byte EVENT_HORN_BUTT_RAM = 91;
    public static final byte EVENT_CORONA_WARD_BLEAT = 92;
    public static final byte EVENT_DEATH = 93;

    private static final ResourceLocation ECLIPSE_IBEX_HORN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ibex_horn");
    private static final ResourceLocation PENUMBRA_BELLWORT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "penumbra_bellwort");
    private static final ResourceLocation AEGIS_SPIRE_PETAL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_spire_petal");
    private static final ResourceLocation AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_spire_orchid");
    private static final ResourceLocation BLUE_FROZEN_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss");
    private static final ResourceLocation BLUE_FROZEN_MOSS_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss_carpet");
    private static final ResourceLocation SHADOWED_ECLIPSE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shadowed_eclipse_moss");
    private static final ResourceLocation UMBRAL_AEGIS_EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "umbral_aegis");

    private static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");
    private static final ResourceLocation CHISELED_ECLIPSE_BASALT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chiseled_eclipse_basalt");
    private static final ResourceLocation RUNED_BASALT_PILLAR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "runed_basalt_pillar");
    private static final ResourceLocation VOID_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_quartz_block");
    private static final ResourceLocation BUDDING_VOID_QUARTZ_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "budding_void_quartz");
    private static final ResourceLocation AEGIS_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_block");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    private static final ResourceLocation LOOSE_SCREE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "loose_scree_slab");
    private static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_rubble");
    private static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");

    private static final EntityDataAccessor<Integer> DATA_HORN_SHED_COOLDOWN =
            SynchedEntityData.defineId(EclipseIbexEntity.class, EntityDataSerializers.INT);

    // All 7 keyframed AnimationStates matching EclipseIbexModel & EclipseIbexAnimation
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState walkAnimationState = new AnimationState();
    public final AnimationState cliffLeapAnimationState = new AnimationState();
    public final AnimationState hornButtRamAnimationState = new AnimationState();
    public final AnimationState coronaWardBleatAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private int cliffLeapCooldown = 50;
    private int ramLungeCooldown = 0;
    private int shadowSentinelCooldown = 0;
    private int ambientBleatCooldown = 220;
    private int serverActionLockTicks = 0;
    private int clientPrevHurtTime = 0;

    public EclipseIbexEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 44.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.40D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.STEP_HEIGHT, 1.50D)
                .add(Attributes.JUMP_STRENGTH, 0.60D)
                .add(Attributes.SAFE_FALL_DISTANCE, 32.0D)
                .add(Attributes.FOLLOW_RANGE, 22.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HORN_SHED_COOLDOWN, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new IbexCoronaRamMeleeGoal(this, 1.32D, true));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.05D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.18D, this::isIbexTemptItem, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.12D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.00D, 0.002F));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 9.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this,
                Monster.class,
                20,
                true,
                false,
                (target, serverLevel) -> !this.isBaby()
                        && this.shadowSentinelCooldown <= 0
                        && !(target instanceof Creeper)
                        && this.distanceToSqr(target) <= 225.0D
                        && isMonsterLurkingInShadow(serverLevel, target)
        ));
    }

    private static boolean isMonsterLurkingInShadow(ServerLevel level, LivingEntity target) {
        BlockPos pos = target.blockPosition();
        int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
        if (blockLight <= 7) {
            return true;
        }
        return level.getMaxLocalRawBrightness(pos) <= 9;
    }

    public int getHornShedCooldown() {
        return this.entityData.get(DATA_HORN_SHED_COOLDOWN);
    }

    public void setHornShedCooldown(int ticks) {
        this.entityData.set(DATA_HORN_SHED_COOLDOWN, Math.max(0, ticks));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("HornShedCooldown", Codec.INT, this.getHornShedCooldown());
        output.store("CliffLeapCooldown", Codec.INT, this.cliffLeapCooldown);
        output.store("RamLungeCooldown", Codec.INT, this.ramLungeCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setHornShedCooldown(input.read("HornShedCooldown", Codec.INT).orElse(0));
        this.cliffLeapCooldown = Math.max(0, input.read("CliffLeapCooldown", Codec.INT).orElse(50));
        this.ramLungeCooldown = Math.max(0, input.read("RamLungeCooldown", Codec.INT).orElse(0));
    }

    // --- Tempting, Breeding & Peaceful Horn Shed + Umbral Aegis Ward (Event 92) ---

    public static boolean matchesItem(ItemStack stack, ResourceLocation id) {
        if (stack.isEmpty()) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(id).map(stack::is).orElse(false);
    }

    public boolean isShedFloraOffer(ItemStack stack) {
        return !stack.isEmpty() && (matchesItem(stack, PENUMBRA_BELLWORT_ID)
                || matchesItem(stack, AEGIS_SPIRE_PETAL_ID)
                || matchesItem(stack, AEGIS_SPIRE_ORCHID_ID)
                || matchesItem(stack, BLUE_FROZEN_MOSS_ID)
                || matchesItem(stack, BLUE_FROZEN_MOSS_CARPET_ID)
                || matchesItem(stack, SHADOWED_ECLIPSE_MOSS_ID));
    }

    public boolean isIbexTemptItem(ItemStack stack) {
        return this.isShedFloraOffer(stack);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return matchesItem(stack, PENUMBRA_BELLWORT_ID);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isBrush = stack.is(Items.BRUSH);
        boolean isFloraGift = this.isShedFloraOffer(stack);

        if (this.isAlive()
                && !this.isBaby()
                && this.getTarget() == null
                && (isBrush || isFloraGift)
                && this.getHornShedCooldown() <= 0) {
            boolean willEnterLoveViaSuper = !isBrush && this.isFood(stack) && this.getAge() == 0 && this.canFallInLove();
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.setHornShedCooldown(HORN_SHED_COOLDOWN_TICKS);
                this.serverActionLockTicks = CORONA_WARD_BLEAT_DURATION_TICKS;
                this.getNavigation().stop();
                serverLevel.broadcastEntityEvent(this, EVENT_CORONA_WARD_BLEAT);
                this.heal(6.0F);

                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.75D,
                        this.getZ(),
                        isBrush ? SoundEvents.BRUSH_GENERIC : SoundEvents.AMETHYST_BLOCK_RESONATE,
                        SoundSource.NEUTRAL,
                        0.95F,
                        1.05F
                );
                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.85D,
                        this.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.NEUTRAL,
                        0.90F,
                        1.18F
                );
                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY() + 0.80D,
                        this.getZ(),
                        SoundEvents.GOAT_AMBIENT,
                        SoundSource.NEUTRAL,
                        0.85F,
                        0.84F
                );

                serverLevel.sendParticles(
                        ParticleTypes.END_ROD,
                        this.getX(),
                        this.getY() + 1.15D,
                        this.getZ(),
                        10,
                        0.38D,
                        0.28D,
                        0.38D,
                        0.03D
                );
                serverLevel.sendParticles(
                        ParticleTypes.REVERSE_PORTAL,
                        this.getX(),
                        this.getY() + 1.05D,
                        this.getZ(),
                        14,
                        0.42D,
                        0.30D,
                        0.42D,
                        0.04D
                );
                serverLevel.sendParticles(
                        ParticleTypes.HEART,
                        this.getX(),
                        this.getY() + 1.00D,
                        this.getZ(),
                        4,
                        0.30D,
                        0.22D,
                        0.30D,
                        0.02D
                );

                Optional<Item> hornOpt = BuiltInRegistries.ITEM.getOptional(ECLIPSE_IBEX_HORN_ID);
                hornOpt.ifPresent(horn ->
                        this.spawnAtLocation(serverLevel, new ItemStack(horn, 1), 0.75F));

                this.grantUmbralAegisWard(serverLevel, player, 600);

                if (isBrush) {
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                    return InteractionResult.SUCCESS_SERVER;
                }

                if (willEnterLoveViaSuper) {
                    return super.mobInteract(player, hand);
                }

                stack.consume(1, player);
                this.playEatingSound();
                return InteractionResult.SUCCESS_SERVER;
            }
            if (!isBrush && willEnterLoveViaSuper) {
                return super.mobInteract(player, hand);
            }
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    private void grantUmbralAegisWard(ServerLevel serverLevel, Player interactingPlayer, int durationTicks) {
        BuiltInRegistries.MOB_EFFECT.getOptional(UMBRAL_AEGIS_EFFECT_ID)
                .map(BuiltInRegistries.MOB_EFFECT::wrapAsHolder)
                .ifPresent((Holder<MobEffect> holder) -> {
                    interactingPlayer.addEffect(new MobEffectInstance(holder, durationTicks, 0), this);
                    for (Player nearby : serverLevel.getEntitiesOfClass(
                            Player.class,
                            this.getBoundingBox().inflate(6.0D),
                            Player::isAlive
                    )) {
                        nearby.addEffect(new MobEffectInstance(holder, durationTicks, 0), this);
                    }
                });
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return new EclipseIbexEntity((EntityType<? extends Animal>) this.getType(), level);
    }

    // --- Neutral Sentinel & Aegis Corona Ram (Event 91) ---

    public void performCoronaRamLunge(ServerLevel serverLevel, LivingEntity target) {
        Vec3 diff = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        double horizDist = diff.length();
        if (horizDist < 1.0E-4D) {
            return;
        }
        Vec3 dir = diff.normalize();
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(
                cur.x * 0.2D + dir.x * 0.84D,
                0.28D,
                cur.z * 0.2D + dir.z * 0.84D
        );
        this.hasImpulse = true;
        this.ramLungeCooldown = 55 + this.random.nextInt(25);
        this.serverActionLockTicks = HORN_BUTT_RAM_DURATION_TICKS;
        serverLevel.broadcastEntityEvent(this, EVENT_HORN_BUTT_RAM);

        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.65D,
                this.getZ(),
                SoundEvents.GOAT_PREPARE_RAM,
                SoundSource.NEUTRAL,
                0.90F,
                0.92F
        );
        serverLevel.sendParticles(
                ParticleTypes.REVERSE_PORTAL,
                this.getX(),
                this.getY() + 0.85D,
                this.getZ(),
                10,
                0.32D,
                0.20D,
                0.32D,
                0.04D
        );
        serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                this.getX(),
                this.getY() + 0.95D,
                this.getZ(),
                6,
                0.25D,
                0.18D,
                0.25D,
                0.03D
        );
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            if (this.serverActionLockTicks <= 0) {
                this.serverActionLockTicks = HORN_BUTT_RAM_DURATION_TICKS;
                level.broadcastEntityEvent(this, EVENT_HORN_BUTT_RAM);
            }
            this.ramLungeCooldown = Math.max(this.ramLungeCooldown, 45);

            level.playSound(
                    null,
                    this.getX(),
                    this.getY() + 0.70D,
                    this.getZ(),
                    SoundEvents.GOAT_RAM_IMPACT,
                    SoundSource.NEUTRAL,
                    0.95F,
                    0.90F
            );
            level.playSound(
                    null,
                    this.getX(),
                    this.getY() + 0.80D,
                    this.getZ(),
                    SoundEvents.AMETHYST_CLUSTER_HIT,
                    SoundSource.NEUTRAL,
                    0.85F,
                    1.15F
            );

            // Violet-cyan Aegis & Void Quartz corona burst on impact
            double hitX = (this.getX() + target.getX()) * 0.5D;
            double hitY = target.getY() + target.getBbHeight() * 0.55D;
            double hitZ = (this.getZ() + target.getZ()) * 0.5D;
            level.sendParticles(ParticleTypes.END_ROD, hitX, hitY, hitZ, 12, 0.32D, 0.28D, 0.32D, 0.08D);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, hitX, hitY, hitZ, 18, 0.38D, 0.32D, 0.38D, 0.09D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hitX, hitY, hitZ, 10, 0.30D, 0.25D, 0.30D, 0.12D);

            if (target instanceof LivingEntity living) {
                living.knockback(1.35D, this.getX() - living.getX(), this.getZ() - living.getZ());
                Vec3 v = living.getDeltaMovement();
                living.setDeltaMovement(v.x, Math.max(v.y, 0.28D), v.z);
                living.hurtMarked = true;
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 1), this);
                if (living instanceof Monster) {
                    living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), this);
                    if (!living.isAlive()) {
                        this.shadowSentinelCooldown = 160;
                    }
                }
            }
        }
        return hit;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean damaged = super.hurtServer(level, source, amount);
        if (damaged && (!this.isAlive() || this.getHealth() <= 0.0F)) {
            level.broadcastEntityEvent(this, EVENT_DEATH);
        }
        return damaged;
    }

    // --- Mountain Crag Fall Immunity & Cliff Vaulting (Event 90) ---

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isSteppingCarefully() {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FREEZING)
                || source.is(DamageTypes.FREEZE)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)) {
            return true;
        }
        if (source.is(DamageTypeTags.IS_FALL)) {
            BlockPos belowPos = this.getBlockPosBelowThatAffectsMyMovement();
            BlockState below = level.getBlockState(belowPos);
            if (isCragCushionedSurface(below) || isCragCushionedSurface(level.getBlockState(this.blockPosition().below()))) {
                return true;
            }
        }
        return super.isInvulnerableTo(level, source);
    }

    public static boolean isCragCushionedSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.STONE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.POLISHED_BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.QUARTZ_BLOCK)
                || state.is(Blocks.SMOOTH_QUARTZ)
                || state.is(Blocks.AMETHYST_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(BlockTags.ICE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return BASALT_COLUMN_ID.equals(key)
                || CHISELED_ECLIPSE_BASALT_ID.equals(key)
                || RUNED_BASALT_PILLAR_ID.equals(key)
                || VOID_QUARTZ_BLOCK_ID.equals(key)
                || BUDDING_VOID_QUARTZ_ID.equals(key)
                || AEGIS_QUARTZ_BLOCK_ID.equals(key)
                || AEGIS_PLATED_STONE_ID.equals(key)
                || BLUE_FROZEN_MOSS_ID.equals(key)
                || BLUE_FROZEN_MOSS_CARPET_ID.equals(key)
                || SHADOWED_ECLIPSE_MOSS_ID.equals(key)
                || COARSE_GRAVEL_ID.equals(key)
                || LOOSE_SCREE_SLAB_ID.equals(key)
                || QUARTZ_RUBBLE_ID.equals(key)
                || "void_stone".equals(key.getPath())
                || "fissured_void_rock".equals(key.getPath())
                || "aegis_plated_stone".equals(key.getPath())
                || state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        BlockState below = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement());
        BlockState directBelow = this.level().getBlockState(this.blockPosition().below());
        if (isCragCushionedSurface(below) || isCragCushionedSurface(directBelow)) {
            if (fallDistance > 3.0D && this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.END_ROD,
                        this.getX(),
                        this.getY() + 0.08D,
                        this.getZ(),
                        5,
                        0.26D,
                        0.06D,
                        0.26D,
                        0.02D
                );
                serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.GOAT_STEP,
                        SoundSource.NEUTRAL,
                        0.65F,
                        0.95F
                );
            }
            this.resetFallDistance();
            return false;
        }
        double reducedDist = Math.max(0.0D, fallDistance - 16.0D);
        if (reducedDist <= 0.0D) {
            this.resetFallDistance();
            return false;
        }
        return super.causeFallDamage(reducedDist, damageMultiplier * 0.25F, damageSource);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.SNOW)
                || state.getBlock() instanceof SnowLayerBlock
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || SHIELDING_BRAMBLE_ID.equals(key)
                || PENUMBRA_BELLWORT_ID.equals(key)
                || SHADOWED_ECLIPSE_MOSS_ID.equals(key)) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    protected float getBlockSpeedFactor() {
        return Math.max(1.0F, super.getBlockSpeedFactor());
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        if (!this.level().isClientSide()
                && this.level() instanceof ServerLevel serverLevel
                && this.cliffLeapCooldown <= 0
                && this.isAlive()) {
            this.triggerCliffVaultImpulse(serverLevel, 0.58D, 0.30D);
        }
    }

    private void triggerCliffVaultImpulse(ServerLevel serverLevel, double targetVy, double forwardBoost) {
        this.cliffLeapCooldown = 65 + this.random.nextInt(45);
        this.serverActionLockTicks = CLIFF_LEAP_DURATION_TICKS;

        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        double fwdX = -Mth.sin(yawRad) * forwardBoost;
        double fwdZ = Mth.cos(yawRad) * forwardBoost;
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(cur.x + fwdX, Math.max(cur.y, targetVy), cur.z + fwdZ);
        this.hasImpulse = true;

        serverLevel.broadcastEntityEvent(this, EVENT_CLIFF_LEAP);

        serverLevel.playSound(
                null,
                this.getX(),
                this.getY() + 0.35D,
                this.getZ(),
                SoundEvents.GOAT_LONG_JUMP,
                SoundSource.NEUTRAL,
                0.80F,
                1.08F
        );
        serverLevel.sendParticles(
                ParticleTypes.REVERSE_PORTAL,
                this.getX(),
                this.getY() + 0.12D,
                this.getZ(),
                8,
                0.28D,
                0.08D,
                0.28D,
                0.03D
        );
        serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                this.getX(),
                this.getY() + 0.16D,
                this.getZ(),
                4,
                0.22D,
                0.08D,
                0.22D,
                0.02D
        );
    }

    private void tryPerformCliffOrGapVault(ServerLevel serverLevel) {
        if (!this.onGround()
                || this.cliffLeapCooldown > 0
                || this.serverActionLockTicks > 0
                || this.isInWater()
                || (this.getNavigation().isDone() && this.getTarget() == null)) {
            return;
        }

        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        double dirX = -Mth.sin(yawRad);
        double dirZ = Mth.cos(yawRad);
        BlockPos base = this.blockPosition();
        BlockPos ahead = BlockPos.containing(this.getX() + dirX * 1.35D, this.getY(), this.getZ() + dirZ * 1.35D);

        // Case 1: Sheer 2–4 block mountain rock ledge directly ahead
        if (this.horizontalCollision
                || (serverLevel.getBlockState(ahead).blocksMotion()
                && serverLevel.getBlockState(ahead.above(1)).blocksMotion())) {
            for (int ledgeH = 2; ledgeH <= 4; ledgeH++) {
                if (!serverLevel.getBlockState(ahead.above(ledgeH)).blocksMotion()
                        && !serverLevel.getBlockState(ahead.above(ledgeH + 1)).blocksMotion()) {
                    boolean headroomClear = true;
                    for (int up = 2; up <= ledgeH + 1; up++) {
                        if (serverLevel.getBlockState(base.above(up)).blocksMotion()) {
                            headroomClear = false;
                            break;
                        }
                    }
                    if (headroomClear) {
                        double vy = switch (ledgeH) {
                            case 2 -> 0.66D;
                            case 3 -> 0.80D;
                            default -> 0.94D;
                        };
                        this.triggerCliffVaultImpulse(serverLevel, vy, 0.44D);
                        return;
                    }
                }
            }
        }

        // Case 2: Narrow 2–4 block mountain chasm / ridge gap with solid landing opposite
        if (!serverLevel.getBlockState(ahead).blocksMotion()
                && !serverLevel.getBlockState(ahead.below()).blocksMotion()
                && !serverLevel.getBlockState(ahead.below(2)).blocksMotion()) {
            for (double dist = 2.4D; dist <= 4.2D; dist += 0.6D) {
                BlockPos landing = BlockPos.containing(this.getX() + dirX * dist, this.getY(), this.getZ() + dirZ * dist);
                if (!serverLevel.getBlockState(landing).blocksMotion()
                        && !serverLevel.getBlockState(landing.above()).blocksMotion()
                        && (serverLevel.getBlockState(landing.below()).blocksMotion()
                        || serverLevel.getBlockState(landing.below(2)).blocksMotion())) {
                    this.triggerCliffVaultImpulse(serverLevel, 0.62D, 0.54D);
                    return;
                }
            }
        }
    }

    // --- Spawn Rules & Shaded Ridge Peak Preferences ---

    private static boolean isThinRidgeCover(BlockState state) {
        if (state.is(Blocks.SNOW)
                || state.is(Blocks.MOSS_CARPET)
                || state.getBlock() instanceof SnowLayerBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "penumbra_bellwort".equals(path)
                || "aegis_spire_orchid".equals(path)
                || "blue_frozen_moss_carpet".equals(path)
                || "shadowed_eclipse_moss".equals(path)
                || "small_void_quartz_bud".equals(path)
                || "quartz_saxifrage".equals(path);
    }

    public static boolean isValidEclipseIbexSpawnSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return isCragCushionedSurface(state) || state.is(BlockTags.ANIMALS_SPAWNABLE_ON);
    }

    public static boolean checkEclipseIbexSpawnRules(
            EntityType<? extends EclipseIbexEntity> type,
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
        if (!level.canSeeSky(pos) && level.getRawBrightness(pos, 0) < 4) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (isValidEclipseIbexSpawnSurface(below)) {
            return true;
        }
        if (isThinRidgeCover(below)) {
            return isValidEclipseIbexSpawnSurface(level.getBlockState(belowPos.below()));
        }
        return false;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason spawnReason) {
        BlockPos pos = this.blockPosition();
        if (!level.canSeeSky(pos) && level.getRawBrightness(pos, 0) < 4) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (isValidEclipseIbexSpawnSurface(below)
                || (isThinRidgeCover(below) && isValidEclipseIbexSpawnSurface(level.getBlockState(belowPos.below())))) {
            return true;
        }
        return super.checkSpawnRules(level, spawnReason);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(below.getBlock());
        // Crag-Ibexes naturally gravitate toward high peaks, basalt columns, and Void Quartz outcrops
        float altitudeBonus = pos.getY() > 110 ? 3.0F : 0.0F;
        if (VOID_QUARTZ_BLOCK_ID.equals(key)
                || BASALT_COLUMN_ID.equals(key)
                || BLUE_FROZEN_MOSS_ID.equals(key)
                || SHADOWED_ECLIPSE_MOSS_ID.equals(key)
                || below.is(Blocks.BASALT)
                || below.is(Blocks.DEEPSLATE)) {
            return 10.0F + altitudeBonus;
        }
        if (isValidEclipseIbexSpawnSurface(below)) {
            return 6.0F + altitudeBonus;
        }
        return super.getWalkTargetValue(pos, level);
    }

    // --- Safe Custom Entity Events (90–93) & Tick Loop ---

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_CLIFF_LEAP) {
            this.coronaWardBleatAnimationState.stop();
            this.hurtAnimationState.stop();
            this.cliffLeapAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_HORN_BUTT_RAM) {
            this.cliffLeapAnimationState.stop();
            this.coronaWardBleatAnimationState.stop();
            this.hurtAnimationState.stop();
            this.hornButtRamAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_CORONA_WARD_BLEAT) {
            this.cliffLeapAnimationState.stop();
            this.hornButtRamAnimationState.stop();
            this.hurtAnimationState.stop();
            this.coronaWardBleatAnimationState.start(this.tickCount);
            return;
        }
        if (id == EVENT_DEATH) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.cliffLeapAnimationState.stop();
            this.hornButtRamAnimationState.stop();
            this.coronaWardBleatAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        if (this.getTicksFrozen() > 0) {
            this.setTicksFrozen(0);
        }
        this.isInPowderSnow = false;

        super.tick();

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            int shedCd = this.getHornShedCooldown();
            if (shedCd > 0) {
                this.setHornShedCooldown(shedCd - 1);
            }
            if (this.cliffLeapCooldown > 0) {
                this.cliffLeapCooldown--;
            }
            if (this.ramLungeCooldown > 0) {
                this.ramLungeCooldown--;
            }
            if (this.shadowSentinelCooldown > 0) {
                this.shadowSentinelCooldown--;
            }
            if (this.serverActionLockTicks > 0) {
                this.serverActionLockTicks--;
            }

            if (this.isAlive()) {
                this.tryPerformCliffOrGapVault(serverLevel);

                if (this.ambientBleatCooldown > 0) {
                    this.ambientBleatCooldown--;
                } else {
                    double horizSqr = this.getDeltaMovement().horizontalDistanceSqr();
                    boolean calmOnCrag = this.onGround()
                            && !this.isInWater()
                            && this.getTarget() == null
                            && this.getLastHurtByMob() == null
                            && this.serverActionLockTicks <= 0
                            && horizSqr < 1.0E-4D
                            && this.getNavigation().isDone();
                    if (calmOnCrag) {
                        this.ambientBleatCooldown = 240 + this.random.nextInt(180);
                        this.serverActionLockTicks = CORONA_WARD_BLEAT_DURATION_TICKS;
                        serverLevel.broadcastEntityEvent(this, EVENT_CORONA_WARD_BLEAT);
                        serverLevel.sendParticles(
                                ParticleTypes.END_ROD,
                                this.getX(),
                                this.getY() + 1.25D,
                                this.getZ(),
                                3,
                                0.22D,
                                0.16D,
                                0.22D,
                                0.01D
                        );
                    } else {
                        this.ambientBleatCooldown = 80 + this.random.nextInt(60);
                    }
                }
            }
        } else if (this.level().isClientSide()) {
            this.updateClientAnimationsAndParticles();
        }
    }

    private void updateClientAnimationsAndParticles() {
        if (this.isDeadOrDying()) {
            this.idleAnimationState.stop();
            this.walkAnimationState.stop();
            this.cliffLeapAnimationState.stop();
            this.hornButtRamAnimationState.stop();
            this.coronaWardBleatAnimationState.stop();
            this.hurtAnimationState.stop();
            this.deathAnimationState.startIfStopped(this.tickCount);
            this.clientPrevHurtTime = 0;
            return;
        }

        // Trigger the 0.65s HURT animation cleanly from synced LivingEntity.hurtTime without an extra event ID
        if (this.hurtTime > this.clientPrevHurtTime
                && !this.hornButtRamAnimationState.isStarted()
                && !this.cliffLeapAnimationState.isStarted()
                && !this.coronaWardBleatAnimationState.isStarted()) {
            this.hurtAnimationState.start(this.tickCount);
        }
        this.clientPrevHurtTime = this.hurtTime;

        if (this.cliffLeapAnimationState.isStarted()
                && this.cliffLeapAnimationState.getTimeInMillis(this.tickCount) >= CLIFF_LEAP_DURATION_TICKS * 50L) {
            this.cliffLeapAnimationState.stop();
        }
        if (this.hornButtRamAnimationState.isStarted()
                && this.hornButtRamAnimationState.getTimeInMillis(this.tickCount) >= HORN_BUTT_RAM_DURATION_TICKS * 50L) {
            this.hornButtRamAnimationState.stop();
        }
        if (this.coronaWardBleatAnimationState.isStarted()) {
            long elapsed = this.coronaWardBleatAnimationState.getTimeInMillis(this.tickCount);
            if (elapsed >= 400L && elapsed <= 1000L && this.tickCount % 4 == 0) {
                this.level().addParticle(
                        ParticleTypes.END_ROD,
                        this.getRandomX(0.45D),
                        this.getY() + 1.15D + this.random.nextDouble() * 0.35D,
                        this.getRandomZ(0.45D),
                        0.0D,
                        0.02D,
                        0.0D
                );
            }
            if (elapsed >= CORONA_WARD_BLEAT_DURATION_TICKS * 50L) {
                this.coronaWardBleatAnimationState.stop();
            }
        }
        if (this.hurtAnimationState.isStarted()
                && this.hurtAnimationState.getTimeInMillis(this.tickCount) >= HURT_ANIM_DURATION_TICKS * 50L) {
            this.hurtAnimationState.stop();
        }

        double horizSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
        boolean moving = horizSpeedSqr > 1.5E-4D || this.walkAnimation.speed() > 0.04F;

        if (moving) {
            this.idleAnimationState.stop();
            this.walkAnimationState.startIfStopped(this.tickCount);
        } else {
            this.walkAnimationState.stop();
            this.idleAnimationState.startIfStopped(this.tickCount);
        }
    }

    // --- Sounds ---

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.GOAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.GOAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GOAT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return this.isBaby() ? 1.28F : 0.82F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.GOAT_STEP, 0.30F, 0.96F);
    }

    // --- Custom Corona Horn-Butt Ram Melee Goal ---

    static class IbexCoronaRamMeleeGoal extends MeleeAttackGoal {
        private final EclipseIbexEntity ibex;

        IbexCoronaRamMeleeGoal(EclipseIbexEntity ibex, double speedModifier, boolean followingTargetEvenIfNotSeen) {
            super(ibex, speedModifier, followingTargetEvenIfNotSeen);
            this.ibex = ibex;
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.ibex.getTarget();
            if (target != null
                    && target.isAlive()
                    && this.ibex.onGround()
                    && this.ibex.ramLungeCooldown <= 0
                    && this.ibex.level() instanceof ServerLevel serverLevel) {
                double distSqr = this.ibex.distanceToSqr(target);
                if (distSqr >= 4.84D && distSqr <= 30.25D && this.ibex.getSensing().hasLineOfSight(target)) {
                    this.ibex.performCoronaRamLunge(serverLevel, target);
                }
            }
        }
    }
}
