package ddraig.net.entropica.entity.blighted_groundskeeper;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.biome12.SporeFilterMaskItem;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;

/**
 * Blighted Groundskeeper ({@code entropica:blighted_groundskeeper}) — hunched undead orchard
 * caretaker of {@code 4.40 Blighted Orchard}, clad in a mossy bark cloak, straw-bark sunhat
 * sprouting a glowing {@code Blight Fungal Shelf-Cap}, back harvest basket of mulch and fungi,
 * and a rusted iron Pruning Billhook.
 *
 * <p>Peacefully tends {@code Blight-Thorn} boughs unless attacked or provoked by unmasked,
 * non-sneaking players chopping {@code blight_thorn_*} wood/leaves or plucking {@code materia_echo_fruit}
 * within 10 blocks.
 */
public class BlightedGroundskeeperEntity extends PathfinderMob {

    private static final EntityDataAccessor<Boolean> PRUNING =
            SynchedEntityData.defineId(BlightedGroundskeeperEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ANGRY =
            SynchedEntityData.defineId(BlightedGroundskeeperEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_TICKS =
            SynchedEntityData.defineId(BlightedGroundskeeperEntity.class, EntityDataSerializers.INT);

    private int pruneTimer = 0;
    private int pruneCooldown = 80;
    private int angerTimer = 0;

    public BlightedGroundskeeperEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 44.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PRUNING, false);
        builder.define(ANGRY, false);
        builder.define(ATTACK_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.22D, true));
        this.goalSelector.addGoal(2, new TendOrchardBoughGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.92D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                (living, srv) -> !(living instanceof BlightedGroundskeeperEntity)));
    }

    public boolean isPruning() {
        return this.entityData.get(PRUNING);
    }

    public void setPruning(boolean pruning) {
        this.entityData.set(PRUNING, pruning);
    }

    public boolean isAngry() {
        return this.entityData.get(ANGRY);
    }

    public void setAngry(boolean angry) {
        this.entityData.set(ANGRY, angry);
    }

    public int getAttackTicks() {
        return this.entityData.get(ATTACK_TICKS);
    }

    public void setAttackTicks(int ticks) {
        this.entityData.set(ATTACK_TICKS, Math.max(0, ticks));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("AngerTimer", Codec.INT, this.angerTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.angerTimer = input.read("AngerTimer", Codec.INT).orElse(0);
        this.setAngry(this.angerTimer > 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            int atk = this.getAttackTicks();
            if (atk > 0) {
                this.setAttackTicks(atk - 1);
            }
            if (this.pruneCooldown > 0) {
                this.pruneCooldown--;
            }
            if (this.angerTimer > 0) {
                this.angerTimer--;
                if (this.angerTimer <= 0 && (this.getTarget() == null || !this.getTarget().isAlive())) {
                    this.setAngry(false);
                }
            } else {
                this.setAngry(this.getTarget() != null && this.getTarget().isAlive());
            }
        } else {
            if (this.random.nextFloat() < (this.isPruning() ? 0.35F : 0.12F)) {
                double ox = this.getX() + (this.random.nextDouble() - 0.5D) * 0.7D;
                double oy = this.getY() + 1.15D + this.random.nextDouble() * 0.65D;
                double oz = this.getZ() + (this.random.nextDouble() - 0.5D) * 0.7D;
                this.level().addParticle(new DustParticleOptions(0x52B85E, 0.72F), ox, oy, oz, 0.0D, -0.015D, 0.0D);
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.setAttackTicks(12);
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0), this);
            level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.9F, 0.85F);
        }
        return hit;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isMulchOffering = stack.is(Items.BONE_MEAL)
                || (ModItems.BLIGHTED_BARK_FLAKES.isBound() && stack.is(ModItems.BLIGHTED_BARK_FLAKES.get()));
        if (isMulchOffering && (!this.isAngry() || this.getTarget() == player)) {
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.angerTimer = 0;
                this.setAngry(false);
                if (this.getTarget() == player) {
                    this.setTarget(null);
                }
                this.heal(6.0F);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 1.4D, this.getZ(),
                        8, 0.35D, 0.35D, 0.35D, 0.02D);
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.BONE_MEAL_USE, SoundSource.NEUTRAL, 0.9F, 1.0F);
                if (this.random.nextFloat() < 0.35F && ModItems.BLIGHT_FUNGAL_CAP.isBound()) {
                    this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLIGHT_FUNGAL_CAP.get(), 1));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public void provokeAgainst(Player player) {
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }
        this.setPruning(false);
        this.angerTimer = 400;
        this.setAngry(true);
        this.setTarget(player);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.HUSK_AMBIENT, SoundSource.HOSTILE, 1.0F, 0.72F);
    }

    /**
     * Alerts nearby Blighted Groundskeepers within 10 blocks when an unmasked, non-sneaking player
     * breaks orchard Blight-Thorn timber/foliage or plucks hanging Materia-Echo Fruit.
     */
    public static void notifyOrchardDisturbance(ServerLevel level, BlockPos pos, Player player) {
        if (level == null || player == null || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (player.isCrouching() || SporeFilterMaskItem.hasSporeFilterMask(player)) {
            return;
        }
        List<BlightedGroundskeeperEntity> keepers = level.getEntitiesOfClass(
                BlightedGroundskeeperEntity.class,
                new AABB(pos).inflate(10.0D),
                LivingEntity::isAlive);
        for (BlightedGroundskeeperEntity keeper : keepers) {
            keeper.provokeAgainst(player);
        }
    }

    public static boolean isOrchardProtectedBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.startsWith("blight_thorn_")
                || path.startsWith("stripped_blight_thorn_")
                || "materia_echo_fruit".equals(path)
                || "blight_fungal_cap_block".equals(path);
    }

    public static boolean checkGroundskeeperSpawnRules(
            EntityType<BlightedGroundskeeperEntity> type,
            ServerLevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random
    ) {
        if (EntitySpawnReason.isSpawner(spawnReason)
                || spawnReason == EntitySpawnReason.SPAWN_ITEM_USE
                || spawnReason == EntitySpawnReason.COMMAND
                || spawnReason == EntitySpawnReason.STRUCTURE) {
            return true;
        }
        BlockState below = level.getBlockState(pos.below());
        String path = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        return below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.MUD)
                || below.is(Blocks.PACKED_MUD)
                || below.is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || "blighted_bark_mulch".equals(path)
                || "rotten_peat".equals(path);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        BlockState below = level.getBlockState(pos.below());
        String path = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if ("blighted_bark_mulch".equals(path)) {
            return 12.0F;
        }
        if (below.is(Blocks.GRASS_BLOCK) || "rotten_peat".equals(path)) {
            return 8.0F;
        }
        return super.getWalkTargetValue(pos, level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.HUSK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.78F + this.random.nextFloat() * 0.12F;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(serverLevel, damageSource, recentlyHit);
        if (ModItems.BLIGHTED_BARK_FLAKES.isBound()) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLIGHTED_BARK_FLAKES.get(), 1 + this.random.nextInt(3)));
        }
        if (ModItems.BLIGHT_FUNGAL_CAP.isBound()) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLIGHT_FUNGAL_CAP.get(), 1 + this.random.nextInt(2)));
        }
        if (this.random.nextFloat() < 0.25F && ModBlocks.BLIGHT_BLOSSOM_BELL.isBound()) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModBlocks.BLIGHT_BLOSSOM_BELL.get(), 1));
        }

        ItemStack blightEssence = new ItemStack(ModItems.AVERAGE_ESSENCE.get(), 1 + this.random.nextInt(2));
        EssenceItem.setEssenceType(blightEssence, EssenceType.BLIGHT);
        this.spawnAtLocation(serverLevel, blightEssence);

        ItemStack overgrowthEssence = new ItemStack(ModItems.AVERAGE_ESSENCE.get(), 1 + this.random.nextInt(2));
        EssenceItem.setEssenceType(overgrowthEssence, EssenceType.OVERGROWTH);
        this.spawnAtLocation(serverLevel, overgrowthEssence);
    }

    static class TendOrchardBoughGoal extends Goal {
        private final BlightedGroundskeeperEntity keeper;
        private BlockPos targetTreePos;

        TendOrchardBoughGoal(BlightedGroundskeeperEntity keeper) {
            this.keeper = keeper;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.keeper.getTarget() != null || this.keeper.pruneCooldown > 0) {
                return false;
            }
            if (this.keeper.getRandom().nextInt(30) != 0) {
                return false;
            }
            this.targetTreePos = findNearbyOrchardTree();
            return this.targetTreePos != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.keeper.getTarget() == null && this.keeper.pruneTimer > 0 && this.targetTreePos != null;
        }

        @Override
        public void start() {
            this.keeper.pruneTimer = 70;
            this.keeper.getNavigation().moveTo(
                    this.targetTreePos.getX() + 0.5D,
                    this.targetTreePos.getY(),
                    this.targetTreePos.getZ() + 0.5D,
                    0.95D);
        }

        @Override
        public void stop() {
            this.keeper.setPruning(false);
            this.keeper.pruneTimer = 0;
            this.keeper.pruneCooldown = 140 + this.keeper.getRandom().nextInt(120);
            this.targetTreePos = null;
        }

        @Override
        public void tick() {
            if (this.targetTreePos == null) {
                return;
            }
            this.keeper.pruneTimer--;
            this.keeper.getLookControl().setLookAt(
                    this.targetTreePos.getX() + 0.5D,
                    this.targetTreePos.getY() + 1.2D,
                    this.targetTreePos.getZ() + 0.5D);
            if (this.keeper.blockPosition().distSqr(this.targetTreePos) <= 6.25D) {
                this.keeper.getNavigation().stop();
                this.keeper.setPruning(true);
                if (this.keeper.pruneTimer % 20 == 0) {
                    this.keeper.level().playSound(null, this.keeper.getX(), this.keeper.getY() + 1.2D, this.keeper.getZ(),
                            SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 0.55F, 0.9F + this.keeper.getRandom().nextFloat() * 0.2F);
                }
            }
        }

        private BlockPos findNearbyOrchardTree() {
            BlockPos origin = this.keeper.blockPosition();
            Level level = this.keeper.level();
            RandomSource rand = this.keeper.getRandom();
            for (int i = 0; i < 14; i++) {
                BlockPos check = origin.offset(rand.nextInt(13) - 6, rand.nextInt(5) - 1, rand.nextInt(13) - 6);
                BlockState state = level.getBlockState(check);
                String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                if (path.contains("blight_thorn_log") || path.contains("blight_thorn_wood") || path.contains("blight_thorn_leaves")) {
                    return check;
                }
            }
            return null;
        }
    }
}
