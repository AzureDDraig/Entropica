package ddraig.net.entropica.item.biome22;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Geyser-Draft Bellows — 3-tier Vapor & Aura Materia pleated wolf-pelt steam bellows:
 * 1. Arcanite Geyser-Draft Bellows (384 durability, 1.00x tier multiplier)
 * 2. Resonite Geyser-Draft Bellows (576 durability, 1.15x tier multiplier)
 * 3. Viscanite Geyser-Draft Bellows (832 durability, 1.30x tier multiplier)
 *
 * Shared Mechanics:
 * - Aim Down (pitch >= 48 deg) + Right-Click: portable warm geyser jump (vy = 1.05 * mult,
 *   80t Slow Falling, steam burst, 35t cooldown, 1 durability).
 * - Aim Forward + Right-Click: 6.5 * mult block warm steam cone pushing back Enemy mobs (+ Blindness),
 *   extinguishing burning allies & clearing freeze, and cooling Lava blocks in front into Smooth Basalt
 *   (25t cooldown, 1 durability).
 * - Fast Shears-like intact harvesting of ferns, lichens, vines, and flowers!
 */
public class GeyserDraftBellowsItem extends Item {

    public enum BellowsTier {
        ARCANITE(384, 1.00F, "Arcanite & Forged Iron"),
        RESONITE(576, 1.15F, "Resonite Harmonic Brass"),
        VISCANITE(832, 1.30F, "Viscanite & Burnished Copper");

        private final int durability;
        private final float multiplier;
        private final String label;

        BellowsTier(int durability, float multiplier, String label) {
            this.durability = durability;
            this.multiplier = multiplier;
            this.label = label;
        }

        public int durability() {
            return durability;
        }

        public float multiplier() {
            return multiplier;
        }

        public String label() {
            return label;
        }
    }

    public static final float AIM_DOWN_PITCH_DEGREES = 48.0F;
    public static final double BASE_GEYSER_JUMP_VY = 1.05D;
    public static final int GEYSER_JUMP_SLOW_FALLING_TICKS = 80;
    public static final int GEYSER_JUMP_COOLDOWN_TICKS = 35;
    public static final double BASE_STEAM_CONE_RANGE = 6.5D;
    public static final int STEAM_CONE_COOLDOWN_TICKS = 25;

    private static final AtomicBoolean HARVEST_HOOK_REGISTERED = new AtomicBoolean(false);

    private final BellowsTier tier;

    public GeyserDraftBellowsItem(Properties properties, BellowsTier tier) {
        super(properties
                .stacksTo(1)
                .durability(tier.durability())
                .enchantable(14)
                .component(DataComponents.TOOL, ShearsItem.createToolProperties()));
        this.tier = tier;
        registerHarvestHookOnce();
    }

    public BellowsTier getTier() {
        return this.tier;
    }

    public float getTierMultiplier() {
        return this.tier.multiplier();
    }

    public int getMaxDurabilityValue() {
        return this.tier.durability();
    }

    public static void registerHarvestHookOnce() {
        if (!HARVEST_HOOK_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (level.isClientSide()
                    || !(level instanceof ServerLevel serverLevel)
                    || player == null
                    || player.isCreative()) {
                return EventResult.pass();
            }
            ItemStack held = player.getMainHandItem();
            if (!(held.getItem() instanceof GeyserDraftBellowsItem)) {
                return EventResult.pass();
            }
            if (isIntactBotanicalTarget(state)) {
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
    }

    public static boolean isIntactBotanicalTarget(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block blk = state.getBlock();
        if (blk instanceof MultifaceBlock
                || blk instanceof VineBlock
                || blk instanceof VegetationBlock
                || blk instanceof BushBlock) {
            return true;
        }
        try {
            return state.is(BlockTags.FLOWERS)
                    || state.is(BlockTags.LEAVES)
                    || state.is(BlockTags.REPLACEABLE_BY_TREES)
                    || state.is(Blocks.SHORT_GRASS)
                    || state.is(Blocks.TALL_GRASS)
                    || state.is(Blocks.FERN)
                    || state.is(Blocks.LARGE_FERN)
                    || state.is(Blocks.VINE)
                    || state.is(Blocks.GLOW_LICHEN);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isIntactBotanicalTarget(state)) {
            return 15.0F;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        float mult = this.tier.multiplier();

        if (player.getXRot() >= AIM_DOWN_PITCH_DEGREES) {
            // 1. Aim Down + Right-Click: Portable Warm Geyser Updraft Jump
            Vec3 dm = player.getDeltaMovement();
            double jumpVy = BASE_GEYSER_JUMP_VY * mult;
            player.setDeltaMovement(dm.x * 1.08D, Math.max(dm.y, jumpVy), dm.z * 1.08D);
            player.hurtMarked = true;
            player.resetFallDistance();

            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                if (player.isOnFire() || player.getRemainingFireTicks() > 0) {
                    player.clearFire();
                }
                if (player.getTicksFrozen() > 0) {
                    player.setTicksFrozen(0);
                }
                player.addEffect(new MobEffectInstance(
                        MobEffects.SLOW_FALLING, GEYSER_JUMP_SLOW_FALLING_TICKS, 0, true, false, true));

                serverLevel.playSound(null, player.blockPosition(),
                        SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.90F, 0.92F);
                serverLevel.playSound(null, player.blockPosition(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.55F, 1.35F);
                serverLevel.sendParticles(ParticleTypes.CLOUD,
                        player.getX(), player.getY() + 0.15D, player.getZ(),
                        22, 0.35D, 0.20D, 0.35D, 0.12D);
                serverLevel.sendParticles(ParticleTypes.SPLASH,
                        player.getX(), player.getY() + 0.20D, player.getZ(),
                        14, 0.30D, 0.15D, 0.30D, 0.14D);

                player.getCooldowns().addCooldown(stack, GEYSER_JUMP_COOLDOWN_TICKS);
                stack.hurtAndBreak(1, player, slot);
            }
            return InteractionResult.SUCCESS;
        }

        // 2. Aim Forward + Right-Click: Warm Steam Gust Cone + Lava -> Smooth Basalt Cooling
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            double coneRange = BASE_STEAM_CONE_RANGE * mult;
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();

            // Emit billowing steam cone particles & cool Lava blocks along the blast cone into Smooth Basalt
            boolean cooledLava = false;
            int steps = Math.max(6, (int) Math.ceil(coneRange * 2.0D));
            for (int i = 1; i <= steps; i++) {
                double dist = (coneRange * i) / steps;
                Vec3 sample = eye.add(look.scale(dist));
                if (i % 2 == 0) {
                    double spread = 0.12D + 0.08D * dist;
                    serverLevel.sendParticles(ParticleTypes.CLOUD,
                            sample.x, sample.y - 0.15D, sample.z,
                            3, spread, spread * 0.7D, spread, 0.03D);
                }

                BlockPos centerPos = BlockPos.containing(sample);
                for (BlockPos check : BlockPos.betweenClosed(centerPos.offset(-1, -1, -1), centerPos.offset(1, 0, 1))) {
                    if (serverLevel.getBlockState(check).is(Blocks.LAVA)) {
                        serverLevel.setBlock(check, Blocks.SMOOTH_BASALT.defaultBlockState(), 3);
                        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                                check.getX() + 0.5D, check.getY() + 1.05D, check.getZ() + 0.5D,
                                6, 0.25D, 0.15D, 0.25D, 0.02D);
                        cooledLava = true;
                    }
                }
            }

            if (cooledLava) {
                serverLevel.playSound(null, player.blockPosition(),
                        SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 0.85F, 1.05F);
            }
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.75F, 1.18F);

            // Push back Enemy monsters & extinguish/thaw allies in cone
            AABB searchBox = player.getBoundingBox().expandTowards(look.scale(coneRange)).inflate(2.25D);
            double maxDistSq = (coneRange + 0.75D) * (coneRange + 0.75D);
            List<Entity> targets = serverLevel.getEntities(player, searchBox,
                    e -> e.isAlive() && !e.isSpectator() && e.distanceToSqr(player) <= maxDistSq);

            for (Entity target : targets) {
                Vec3 toTarget = target.getBoundingBox().getCenter().subtract(eye);
                double lenSq = toTarget.lengthSqr();
                if (lenSq > 1.0E-4D && toTarget.normalize().dot(look) < 0.42D) {
                    continue;
                }

                if (target instanceof Enemy && target instanceof LivingEntity hostile) {
                    Vec3 pushDir = new Vec3(look.x, 0.0D, look.z);
                    if (pushDir.lengthSqr() < 1.0E-4D) {
                        pushDir = new Vec3(toTarget.x, 0.0D, toTarget.z);
                    }
                    pushDir = pushDir.lengthSqr() > 1.0E-4D ? pushDir.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
                    Vec3 dm = hostile.getDeltaMovement();
                    double kb = 1.05D * mult;
                    hostile.setDeltaMovement(
                            dm.x * 0.25D + pushDir.x * kb,
                            Math.max(dm.y, 0.36D * mult),
                            dm.z * 0.25D + pushDir.z * kb
                    );
                    hostile.hurtMarked = true;
                    hostile.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                } else {
                    if (target.isOnFire() || target.getRemainingFireTicks() > 0) {
                        target.clearFire();
                    }
                    if (target.getTicksFrozen() > 0) {
                        target.setTicksFrozen(0);
                    }
                }
            }

            // Also thaw & extinguish the wielder
            if (player.isOnFire() || player.getRemainingFireTicks() > 0) {
                player.clearFire();
            }
            if (player.getTicksFrozen() > 0) {
                player.setTicksFrozen(0);
            }

            player.getCooldowns().addCooldown(stack, STEAM_CONE_COOLDOWN_TICKS);
            stack.hurtAndBreak(1, player, slot);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal(String.format(
                "%s Tier (%.2fx Steam Pressure • %d Durability)",
                this.tier.label(), this.tier.multiplier(), this.tier.durability()))
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.accept(Component.literal("Aim Down + Right-Click: Warm geyser updraft jump + Slow Falling.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Aim Forward + Right-Click: Steam gust pushes monsters, thaws allies & cools Lava to Smooth Basalt; harvests flora intact.")
                .withStyle(ChatFormatting.GRAY));
    }
}
