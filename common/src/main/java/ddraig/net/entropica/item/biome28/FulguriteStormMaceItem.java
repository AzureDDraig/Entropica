package ddraig.net.entropica.item.biome28;

import ddraig.net.entropica.effect.TempestWardEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fulgurite Storm-Mace ({@code entropica:fulgurite_storm_mace}) — heavy capacitor mace forged from
 * Charged Fulgurite, Wind-Sheared Fulgurite, and Patina Aegis Plates ({@code 1180} durability,
 * {@code +7.0} Attack Damage, {@code -2.9} Attack Speed).
 * <ul>
 *   <li>{@code hurtEnemy}: chains a {@code 3.5}-block storm-arc shock ({@code 3.0F} lightning damage,
 *       or {@code 5.0F} in rain/thunder or at {@code Y >= 120}) to up to {@code 3} nearby foes.</li>
 *   <li>{@code use}: {@code 90}-tick cooldown grounded shock-slam knocking back hostile mobs within
 *       {@code 4.5} blocks ({@code 3.5F} damage), granting {@code Tempest Ward} ({@code 140} ticks),
 *       costing {@code 2} durability, and releasing a {@code 16}-point spark ring.</li>
 * </ul>
 */
public class FulguriteStormMaceItem extends Item {

    public static final int DURABILITY = 1180;
    public static final double CHAIN_ARC_RADIUS = 3.5D;
    public static final int MAX_CHAIN_TARGETS = 3;
    public static final double HIGH_RIDGE_Y = 120.0D;

    public static final int SLAM_COOLDOWN_TICKS = 90;
    public static final double SLAM_RADIUS = 4.5D;
    public static final float SLAM_DAMAGE = 3.5F;
    public static final int SLAM_TEMPEST_WARD_TICKS = 140;

    public FulguriteStormMaceItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties properties) {
        return properties
                .stacksTo(1)
                .durability(DURABILITY)
                .enchantable(15)
                .rarity(Rarity.UNCOMMON)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(createAttributes());
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 7.0D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        boolean stormAmplified = serverLevel.isRaining()
                || serverLevel.isThundering()
                || attacker.getY() >= HIGH_RIDGE_Y;
        float arcDamage = stormAmplified ? 5.0F : 3.0F;

        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                10, 0.25D, 0.25D, 0.25D, 0.05D);
        serverLevel.playSound(null, target.blockPosition(),
                SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.35F, 1.55F);
        serverLevel.playSound(null, target.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.30F);

        double maxDistSq = (CHAIN_ARC_RADIUS + 0.5D) * (CHAIN_ARC_RADIUS + 0.5D);
        AABB searchBox = target.getBoundingBox().inflate(CHAIN_ARC_RADIUS);
        List<LivingEntity> nearbyFoes = serverLevel.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != attacker && e != target && isChainableFoe(e, attacker) && e.distanceToSqr(target) <= maxDistSq);

        nearbyFoes.sort(Comparator.comparingDouble(e -> e.distanceToSqr(target)));

        Vec3 from = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        int chained = 0;
        for (LivingEntity foe : nearbyFoes) {
            if (chained >= MAX_CHAIN_TARGETS) {
                break;
            }
            foe.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), arcDamage);
            Vec3 to = foe.position().add(0.0D, foe.getBbHeight() * 0.55D, 0.0D);
            for (int step = 1; step <= 5; step++) {
                Vec3 pt = from.lerp(to, step / 5.0D);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        pt.x, pt.y, pt.z, 2, 0.05D, 0.05D, 0.05D, 0.02D);
            }
            chained++;
        }
    }

    private static boolean isChainableFoe(LivingEntity candidate, LivingEntity attacker) {
        if (!candidate.isAlive() || candidate.isSpectator() || candidate.isAlliedTo(attacker)) {
            return false;
        }
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (candidate instanceof net.minecraft.world.entity.TamableAnimal tamable && tamable.isTame()) {
            return false;
        }
        if (candidate instanceof OwnableEntity ownable && ownable.getOwner() != null) {
            return false;
        }
        if (candidate instanceof Enemy) {
            return true;
        }
        if (candidate instanceof Mob mob && mob.getTarget() == attacker) {
            return true;
        }
        return candidate instanceof NeutralMob neutral && neutral.isAngry();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            player.getCooldowns().addCooldown(stack, SLAM_COOLDOWN_TICKS);

            if (player.getTicksFrozen() > 0) {
                player.setTicksFrozen(0);
            }
            Holder<MobEffect> tempestWardHolder = TempestWardEffect.resolveHolder();
            if (tempestWardHolder != null) {
                player.addEffect(new MobEffectInstance(tempestWardHolder, SLAM_TEMPEST_WARD_TICKS, 0, false, true, true));
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, SLAM_TEMPEST_WARD_TICKS, 0, false, true, true));
            }

            // 16-point ELECTRIC_SPARK ring around the wielder
            double cx = player.getX();
            double cy = player.getY() + 0.15D;
            double cz = player.getZ();
            for (int i = 0; i < 16; i++) {
                double angle = (Math.PI * 2.0D * i) / 16.0D;
                double dirX = Math.cos(angle);
                double dirZ = Math.sin(angle);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        cx + dirX * 1.8D, cy, cz + dirZ * 1.8D,
                        3, 0.12D, 0.08D, 0.12D, 0.06D);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        cx + dirX * 3.4D, cy + 0.10D, cz + dirZ * 3.4D,
                        2, 0.14D, 0.08D, 0.14D, 0.04D);
            }

            // Knock back and shock hostile mobs within 4.5 blocks
            AABB box = player.getBoundingBox().inflate(SLAM_RADIUS, 2.5D, SLAM_RADIUS);
            double maxDistSq = (SLAM_RADIUS + 0.5D) * (SLAM_RADIUS + 0.5D);
            List<LivingEntity> foes = serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e != player && isChainableFoe(e, player) && e.distanceToSqr(player) <= maxDistSq);
            for (LivingEntity foe : foes) {
                foe.hurtServer(serverLevel, serverLevel.damageSources().lightningBolt(), SLAM_DAMAGE);
                Vec3 away = foe.position().subtract(player.position());
                double horiz = Math.hypot(away.x, away.z);
                double kx = horiz > 1.0E-4D ? (away.x / horiz) * 0.88D : 0.0D;
                double kz = horiz > 1.0E-4D ? (away.z / horiz) * 0.88D : 0.0D;
                Vec3 dm = foe.getDeltaMovement();
                foe.setDeltaMovement(dm.x * 0.30D + kx, Math.max(dm.y, 0.42D), dm.z * 0.30D + kz);
                foe.hurtMarked = true;
            }

            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.55F, 1.35F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.50F, 1.38F);

            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            if (!player.isCreative()) {
                stack.hurtAndBreak(2, player, slot);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("On Hit: Arcs lightning to up to 3 nearby foes (stronger in storms or high peaks above Y=120).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Right-Click (4.5s CD): Ground shock-slam blasts back nearby monsters and grants Tempest Ward.")
                .withStyle(ChatFormatting.AQUA));
    }
}
