package ddraig.net.entropica.item.biome21;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.UmbralAegisEffect;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Eclipse Climber's Crag-Pick — Crescent Corona Hammer-Piolet forged from an Eclipse Ibex Horn,
 * ghostly-silver Eidolite, dark-gunmetal Viscanite, and Tough Fiber Rope (520 durability).
 * - Diamond-tier pickaxe that surges +25% faster in dim shadow (light <= 7).
 * - Harvests Void/Aegis Quartz buds & clusters and Shadowed Eclipse Moss intact!
 * - Passive Cliff-Wall Belay: hold in mainhand or offhand while sneaking against a sheer wall
 *   to zero fall distance, anchor steady for cliff mining, climb upward, or rappel down!
 * - Right-Click (5s CD): 10-block rock-ledge grapple pull + 4s Umbral Aegis!
 */
public class EclipseClimbersPickItem extends Item {

    public static final int GRAPPLE_COOLDOWN_TICKS = 100;
    public static final double GRAPPLE_RANGE = 10.5D;
    public static final int GRAPPLE_AEGIS_TICKS = 80;
    public static final int DIM_LIGHT_THRESHOLD = 7;

    public static final ResourceLocation DIM_MINING_HASTE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_climbers_pick_dim_haste");
    private static final AttributeModifier DIM_MINING_HASTE_MODIFIER =
            new AttributeModifier(DIM_MINING_HASTE_ID, 0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private static final AtomicBoolean HOOKS_REGISTERED = new AtomicBoolean(false);

    public EclipseClimbersPickItem(Properties properties) {
        super(properties
                .stacksTo(1)
                .durability(520)
                .enchantable(15)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(createAttributes()));
        registerClimberHooksOnce();
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5.5D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.5D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    public static void registerClimberHooksOnce() {
        if (!HOOKS_REGISTERED.compareAndSet(false, true)) {
            return;
        }

        // 1. Intact harvest on Void/Aegis Quartz buds/clusters & Shadowed Eclipse Moss
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (level.isClientSide()
                    || !(level instanceof ServerLevel serverLevel)
                    || player == null
                    || player.isCreative()) {
                return EventResult.pass();
            }
            ItemStack held = player.getMainHandItem();
            if (!isClimbersPickStack(held)) {
                return EventResult.pass();
            }

            if (isIntactHarvestTarget(state)) {
                Block broken = state.getBlock();
                if (broken.asItem() != Items.AIR) {
                    Block.popResource(serverLevel, pos, new ItemStack(broken));
                }
                serverLevel.removeBlock(pos, false);
                held.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                player.awardStat(Stats.BLOCK_MINED.get(broken));
                return EventResult.interruptFalse();
            }

            return EventResult.pass();
        });

        // 2. Client + Server Player Tick: +25% dim-light mining haste & passive cliff-wall belay
        TickEvent.PLAYER_POST.register(EclipseClimbersPickItem::tickPlayerBelayAndDimHaste);
    }

    private static void tickPlayerBelayAndDimHaste(Player player) {
        if (player == null || player.level() == null || !player.isAlive() || player.isSpectator()) {
            return;
        }

        // A. +25% mining speed in dim light (<= 7) when held in mainhand
        AttributeInstance breakSpeed = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
        if (breakSpeed != null) {
            boolean holdingMain = isClimbersPickStack(player.getMainHandItem());
            boolean dimLight = holdingMain
                    && player.level().getMaxLocalRawBrightness(player.blockPosition()) <= DIM_LIGHT_THRESHOLD;
            if (dimLight) {
                if (!breakSpeed.hasModifier(DIM_MINING_HASTE_ID)) {
                    breakSpeed.addTransientModifier(DIM_MINING_HASTE_MODIFIER);
                }
            } else if (breakSpeed.hasModifier(DIM_MINING_HASTE_ID)) {
                breakSpeed.removeModifier(DIM_MINING_HASTE_ID);
            }
        }

        // B. Passive Cliff-Wall Belay when held (mainhand or offhand) while sneaking against a horizontal wall
        if (!isHoldingClimbersPick(player)
                || !player.isShiftKeyDown()
                || player.getAbilities().flying
                || player.isFallFlying()
                || player.isInWater()
                || player.isInLava()
                || player.isPassenger()) {
            return;
        }

        if (player.horizontalCollision || isAdjacentToSolidWall(player)) {
            player.resetFallDistance();
            Vec3 dm = player.getDeltaMovement();

            boolean pushingClimb;
            if (player instanceof ServerPlayer sp) {
                var inp = sp.getLastClientInput();
                pushingClimb = inp.jump() || inp.forward();
            } else {
                pushingClimb = player.isJumping() || player.zza > 0.01F;
            }

            float pitch = player.getXRot();
            double targetY;
            if ((pushingClimb && pitch <= 20.0F) || pitch < -22.0F) {
                // Controlled upward crag climb
                targetY = Math.max(dm.y, 0.16D);
            } else if (pitch > 28.0F) {
                // Controlled rappel slide down sheer face
                targetY = Math.max(dm.y, -0.09D);
            } else {
                // Stationary cliff-wall belay anchor for steady mining
                targetY = 0.0D;
            }

            player.setDeltaMovement(dm.x * 0.65D, targetY, dm.z * 0.65D);
        }
    }

    private static boolean isAdjacentToSolidWall(Player player) {
        AABB box = player.getBoundingBox().deflate(0.0D, 0.08D, 0.0D).inflate(0.14D, 0.0D, 0.14D);
        return !player.level().noCollision(player, box);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (entity instanceof Player player && slot == EquipmentSlot.MAINHAND) {
            AttributeInstance breakSpeed = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
            if (breakSpeed != null) {
                if (level.getMaxLocalRawBrightness(player.blockPosition()) <= DIM_LIGHT_THRESHOLD) {
                    if (!breakSpeed.hasModifier(DIM_MINING_HASTE_ID)) {
                        breakSpeed.addTransientModifier(DIM_MINING_HASTE_MODIFIER);
                    }
                } else if (breakSpeed.hasModifier(DIM_MINING_HASTE_ID)) {
                    breakSpeed.removeModifier(DIM_MINING_HASTE_ID);
                }
            }
        }
    }

    public static boolean isClimbersPickStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof EclipseClimbersPickItem
                || (ModItems.ECLIPSE_CLIMBERS_PICK.isBound() && stack.is(ModItems.ECLIPSE_CLIMBERS_PICK.get()));
    }

    public static boolean isHoldingClimbersPick(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        return isClimbersPickStack(entity.getMainHandItem()) || isClimbersPickStack(entity.getOffhandItem());
    }

    public static boolean isIntactHarvestTarget(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return (ModBlocks.SMALL_VOID_QUARTZ_BUD.isBound() && state.is(ModBlocks.SMALL_VOID_QUARTZ_BUD.get()))
                || (ModBlocks.MEDIUM_VOID_QUARTZ_BUD.isBound() && state.is(ModBlocks.MEDIUM_VOID_QUARTZ_BUD.get()))
                || (ModBlocks.LARGE_VOID_QUARTZ_BUD.isBound() && state.is(ModBlocks.LARGE_VOID_QUARTZ_BUD.get()))
                || (ModBlocks.VOID_QUARTZ_CLUSTER.isBound() && state.is(ModBlocks.VOID_QUARTZ_CLUSTER.get()))
                || (ModBlocks.AEGIS_QUARTZ_CLUSTER.isBound() && state.is(ModBlocks.AEGIS_QUARTZ_CLUSTER.get()))
                || (ModBlocks.AEGIS_CRYSTAL_BUD.isBound() && state.is(ModBlocks.AEGIS_CRYSTAL_BUD.get()))
                || (ModBlocks.AEGIS_CRYSTAL_CLUSTER.isBound() && state.is(ModBlocks.AEGIS_CRYSTAL_CLUSTER.get()))
                || (ModBlocks.VOID_CRYSTAL_BUD.isBound() && state.is(ModBlocks.VOID_CRYSTAL_BUD.get()))
                || (ModBlocks.VOID_CRYSTAL_CLUSTER.isBound() && state.is(ModBlocks.VOID_CRYSTAL_CLUSTER.get()))
                || (ModBlocks.SHADOWED_ECLIPSE_MOSS.isBound() && state.is(ModBlocks.SHADOWED_ECLIPSE_MOSS.get()));
    }

    public static boolean isRidgeFastTarget(BlockState state) {
        if (isIntactHarvestTarget(state)) {
            return true;
        }
        if (state == null || state.isAir()) {
            return false;
        }
        return (ModBlocks.VOID_QUARTZ_BLOCK.isBound() && state.is(ModBlocks.VOID_QUARTZ_BLOCK.get()))
                || (ModBlocks.BUDDING_VOID_QUARTZ.isBound() && state.is(ModBlocks.BUDDING_VOID_QUARTZ.get()))
                || (ModBlocks.AEGIS_QUARTZ_BLOCK.isBound() && state.is(ModBlocks.AEGIS_QUARTZ_BLOCK.get()))
                || (ModBlocks.BASALT_COLUMN.isBound() && state.is(ModBlocks.BASALT_COLUMN.get()))
                || (ModBlocks.CHISELED_ECLIPSE_BASALT.isBound() && state.is(ModBlocks.CHISELED_ECLIPSE_BASALT.get()))
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.POLISHED_BASALT);
    }

    public static boolean isClimbersPickMineable(BlockState state) {
        if (isRidgeFastTarget(state)) {
            return true;
        }
        if (state == null || state.isAir()) {
            return false;
        }
        try {
            if (state.is(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)) {
                return false;
            }
            return state.is(BlockTags.MINEABLE_WITH_PICKAXE);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isRidgeFastTarget(state)) {
            return 11.0F;
        }
        if (isClimbersPickMineable(state)) {
            return 8.0F;
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isClimbersPickMineable(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miningEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(GRAPPLE_RANGE));
        BlockHitResult hit = level.clip(new ClipContext(
                eye,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));

        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }

        BlockPos hitPos = hit.getBlockPos();
        BlockState hitState = level.getBlockState(hitPos);
        if (hitState.isAir() || hitState.getCollisionShape(level, hitPos).isEmpty()) {
            return InteractionResult.PASS;
        }

        // Compute clean rock-ledge grapple pull vector
        Vec3 anchor = hit.getLocation().add(0.0D, 0.55D, 0.0D);
        Vec3 delta = anchor.subtract(player.position());
        double horizDist = Math.hypot(delta.x, delta.z);
        double vx = 0.0D;
        double vz = 0.0D;
        if (horizDist > 0.001D) {
            double horizSpeed = Math.min(1.42D, 0.38D + horizDist * 0.135D);
            vx = (delta.x / horizDist) * horizSpeed;
            vz = (delta.z / horizDist) * horizSpeed;
        }
        double vy = Mth.clamp(delta.y * 0.21D + 0.46D, 0.36D, 1.18D);

        player.setDeltaMovement(vx, vy, vz);
        player.resetFallDistance();

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            player.hurtMarked = true;
            player.getCooldowns().addCooldown(stack, GRAPPLE_COOLDOWN_TICKS);

            Holder<MobEffect> umbralHolder = UmbralAegisEffect.resolveHolder();
            if (umbralHolder != null) {
                player.addEffect(new MobEffectInstance(umbralHolder, GRAPPLE_AEGIS_TICKS, 0, false, true, true));
            }

            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            if (!player.isCreative()) {
                stack.hurtAndBreak(1, player, slot);
            }

            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.95F, 1.18F);
            serverLevel.playSound(null, hitPos,
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 1.28F);

            for (int i = 1; i <= 6; i++) {
                double t = i / 6.0D;
                Vec3 pt = eye.lerp(hit.getLocation(), t);
                serverLevel.sendParticles(
                        i % 2 == 0 ? new DustParticleOptions(0x7C3AED, 0.85F) : new DustParticleOptions(0x67E8F9, 0.80F),
                        pt.x, pt.y, pt.z,
                        2, 0.04D, 0.04D, 0.04D, 0.01D
                );
            }
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    hit.getLocation().x, hit.getLocation().y, hit.getLocation().z,
                    6, 0.12D, 0.12D, 0.12D, 0.02D);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Crag-Pick: Diamond-speed Pickaxe (+25% in dim light <= 7); harvests Void/Aegis Quartz & Eclipse Moss intact.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Sneak on Cliff Wall: Zeroes fall distance to belay, climb up, or rappel down! Right-Click (5s CD): 10m Ledge Grapple + 4s Umbral Aegis.")
                .withStyle(ChatFormatting.AQUA));
    }
}
