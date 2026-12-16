package ddraig.net.entropica.item.biome42;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Rift-Shepherd's Crook ({@code entropica:rift_shepherds_crook}) — carved {@code Eclipse Ebony} &amp;
 * {@code Void Crystal} herding staff of {@code 4.42 Void-Touched Grasslands}:
 * <ul>
 *   <li><b>Right-Click (Aim at Friendly Animal or Dropped Item {@code <= 18m})</b>: Safely phase-blinks
 *       that animal or item stack right to your side across sinkholes &amp; floating spires ({@code 1.5s} herding cooldown).</li>
 *   <li><b>Sneak + Right-Click (Self-Blink)</b>: Phase-blinks you up to {@code 12} blocks forward with
 *       {@code 3s} {@code Slow Falling} ({@code 90-second} / {@code 1800}-tick self-blink cooldown!).</li>
 * </ul>
 */
public class RiftShepherdsCrookItem extends Item {

    public static final double HERD_RANGE = 18.0D;
    public static final double SELF_BLINK_RANGE = 12.0D;
    public static final int HERD_COOLDOWN_TICKS = 30;          // 1.5s snappy livestock herding
    public static final int SELF_BLINK_COOLDOWN_TICKS = 1800;  // 90 seconds per user specification!

    public RiftShepherdsCrookItem(Properties properties) {
        super(properties.stacksTo(1).durability(384));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity interactionTarget, InteractionHand usedHand) {
        if (player.getCooldowns().isOnCooldown(stack) || !isFriendlyHerdTarget(interactionTarget)) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide() && player.level() instanceof ServerLevel serverLevel) {
            blinkTargetToShepherd(serverLevel, player, interactionTarget, stack, usedHand);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                performSelfBlink(serverLevel, player, stack, hand);
            }
            return InteractionResult.SUCCESS;
        }

        Entity aimed = findAimedFriendlyOrItem(level, player, HERD_RANGE);
        if (aimed != null) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                blinkTargetToShepherd(serverLevel, player, aimed, stack, hand);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    private static void blinkTargetToShepherd(ServerLevel level, Player player, Entity target, ItemStack stack, InteractionHand hand) {
        level.sendParticles(ParticleTypes.PORTAL,
                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                18, 0.3D, 0.35D, 0.3D, 0.14D);
        level.playSound(null, target.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.75F, 1.25F);

        Vec3 look = player.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0D, look.z);
        if (horiz.lengthSqr() > 1.0E-4D) {
            horiz = horiz.normalize();
        } else {
            horiz = new Vec3(0.0D, 0.0D, 1.0D);
        }
        double destX = player.getX() + horiz.x * 1.35D;
        double destY = player.getY() + 0.15D;
        double destZ = player.getZ() + horiz.z * 1.35D;
        BlockPos check = BlockPos.containing(destX, destY, destZ);
        if (level.getBlockState(check).blocksMotion()) {
            destX = player.getX();
            destZ = player.getZ();
        }

        target.teleportTo(destX, destY, destZ);
        target.setDeltaMovement(0.0D, 0.0D, 0.0D);
        target.resetFallDistance();
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false, false));
        }

        level.sendParticles(ParticleTypes.END_ROD,
                destX, destY + 0.5D, destZ,
                12, 0.25D, 0.25D, 0.25D, 0.04D);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.3F);

        player.getCooldowns().addCooldown(stack, HERD_COOLDOWN_TICKS);
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(1, player, slot);
    }

    private static void performSelfBlink(ServerLevel level, Player player, ItemStack stack, InteractionHand hand) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(SELF_BLINK_RANGE));

        BlockHitResult hit = level.clip(new ClipContext(
                eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 targetVec = hit.getType() == HitResult.Type.MISS
                ? end
                : hit.getLocation().subtract(look.scale(0.85D));

        BlockPos destPos = BlockPos.containing(targetVec);
        // Step up 1-2 blocks if feet clip into a ledge lip
        for (int i = 0; i < 2; i++) {
            if (level.getBlockState(destPos).blocksMotion() || level.getBlockState(destPos.above()).blocksMotion()) {
                destPos = destPos.above();
            } else {
                break;
            }
        }

        level.sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 0.9D, player.getZ(),
                26, 0.35D, 0.55D, 0.35D, 0.18D);
        level.playSound(null, player.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.05F);

        double dx = destPos.getX() + 0.5D;
        double dy = destPos.getY() + 0.05D;
        double dz = destPos.getZ() + 0.5D;
        player.teleportTo(dx, dy, dz);
        player.resetFallDistance();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false, true));

        level.sendParticles(ParticleTypes.END_ROD,
                dx, dy + 0.9D, dz,
                18, 0.3D, 0.45D, 0.3D, 0.05D);
        level.playSound(null, destPos, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.95F, 1.2F);

        player.getCooldowns().addCooldown(stack, SELF_BLINK_COOLDOWN_TICKS);
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(2, player, slot);
    }

    private static Entity findAimedFriendlyOrItem(Level level, Player player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        AABB search = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.0D);

        List<Entity> candidates = level.getEntities(player, search, e ->
                e.isAlive() && e != player && (e instanceof ItemEntity || isFriendlyHerdTarget(e)));

        return candidates.stream()
                .filter(e -> {
                    Vec3 toEnt = e.getBoundingBox().getCenter().subtract(eye);
                    double dist = toEnt.length();
                    if (dist > range || dist < 0.2D) {
                        return false;
                    }
                    double dot = toEnt.normalize().dot(look);
                    return dot >= 0.92D; // ~23-degree herding cone
                })
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(player)))
                .orElse(null);
    }

    private static boolean isFriendlyHerdTarget(Entity entity) {
        if (entity instanceof Player || entity instanceof Enemy) {
            return false;
        }
        return entity instanceof Animal || entity instanceof TamableAnimal;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Right-Click (<= 18m): Safely phase-blinks a friendly animal or dropped item to your side.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltipComponents.accept(Component.literal("Sneak + Right-Click: Self-blinks 12m forward with 3s Slow Falling (90s Cooldown).")
                .withStyle(ChatFormatting.GREEN));
    }
}
