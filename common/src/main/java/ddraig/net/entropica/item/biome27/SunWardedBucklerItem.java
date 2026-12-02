package ddraig.net.entropica.item.biome27;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * Sun-Warded Buckler ({@code entropica:sun_warded_buckler}) — gilded Aegis-and-Kintsugi-Sapphire
 * mountain buckler of 3.27 Luminous Crags ({@code 680} durability, repaired with Kintsugi Sapphire).
 * Uses {@link DataComponents#BLOCKS_ATTACKS} for full vanilla right-click shield blocking, arrow
 * deflection, shield sounds, and axe disable. While actively raised (every 30 ticks) or right after
 * absorbing a blow, purges {@code ticksFrozen} and grants warm golden {@code Absorption I} (8s)
 * if the bearer does not already have Absorption.
 */
public class SunWardedBucklerItem extends ShieldItem {

    public static final int BUCKLER_DURABILITY = 680;
    public static final int WARM_ABSORPTION_TICKS = 160;

    private static final Map<ItemStack, Integer> LAST_SEEN_DAMAGE =
            Collections.synchronizedMap(new WeakHashMap<>());

    public SunWardedBucklerItem(Properties properties) {
        super(applyBucklerProperties(properties));
    }

    public static Properties applyBucklerProperties(Properties properties) {
        return properties
                .durability(BUCKLER_DURABILITY)
                .enchantable(18)
                .repairable(KintsugiSapphireToolItem.REPAIRS_KINTSUGI_SAPPHIRE)
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .component(DataComponents.BLOCKS_ATTACKS, new BlocksAttacks(
                        0.25F,
                        1.0F,
                        List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                        new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                        Optional.of(DamageTypeTags.BYPASSES_SHIELD),
                        Optional.of(SoundEvents.SHIELD_BLOCK),
                        Optional.of(SoundEvents.SHIELD_BREAK)
                ))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        super.onUseTick(level, entity, stack, remainingUseDuration);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }
            int elapsed = this.getUseDuration(stack, entity) - remainingUseDuration;
            if (elapsed >= 5 && elapsed % 30 == 0) {
                grantSolarWardPulse(serverLevel, entity, false);
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof LivingEntity living)) {
            return;
        }

        int currentDamage = stack.getDamageValue();
        Integer previousDamage = LAST_SEEN_DAMAGE.put(stack, currentDamage);

        // Detect durability loss right after blocking an attack!
        if (previousDamage != null && currentDamage > previousDamage) {
            grantSolarWardPulse(level, living, true);
            return;
        }

        // Also pulse while actively holding the buckler raised
        if (living.isUsingItem() && living.getUseItem() == stack && level.getGameTime() % 30L == 0L) {
            grantSolarWardPulse(level, living, false);
        }
    }

    private static void grantSolarWardPulse(ServerLevel level, LivingEntity bearer, boolean blockedImpact) {
        if (bearer.getTicksFrozen() > 0) {
            bearer.setTicksFrozen(0);
        }
        if (!bearer.hasEffect(MobEffects.ABSORPTION)) {
            bearer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, WARM_ABSORPTION_TICKS, 0, true, false, true));
            if (blockedImpact) {
                level.playSound(null, bearer.blockPosition(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.80F, 1.25F);
                level.sendParticles(new DustParticleOptions(0xF6C85C, 0.85F),
                        bearer.getX(), bearer.getY() + bearer.getBbHeight() * 0.55D, bearer.getZ(),
                        8, 0.30D, 0.25D, 0.30D, 0.02D);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Solar Ward: Raising or blocking thaws Freeze and grants warm Absorption I (8s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Gilded Aegis & Kintsugi Sapphire buckler (680 durability).")
                .withStyle(ChatFormatting.AQUA));
    }
}
