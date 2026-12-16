package ddraig.net.entropica.item.biome41;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.SepulcherWardMobEffect;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Sepulcher Ward-Ampoule ({@code entropica:sepulcher_ward_ampoule}) — Barrow &amp; Overgrowth
 * Materia tomb-warding draught of {@code 4.41 Barrow Heath}, sister ampoule to {@code Mire-Ward}.
 * <ul>
 *   <li>Restores {@code 3 Hearts} ({@code 6.0F} HP) and cleanses {@code Hunger}, {@code Darkness},
 *       {@code Blindness}, and {@code Wither}.</li>
 *   <li>Grants {@code 60s} ({@code 1200} ticks) of {@code Sepulcher-Ward} ({@code +4} Toughness,
 *       {@code +50%} Knockback Resistance, and Shroud-Proof Tomb-Sight inside Long-Barrows)
 *       and returns an empty {@code Medium Ampoule}.</li>
 * </ul>
 */
public class SepulcherWardAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 6.0F;
    public static final int SEPULCHER_WARD_DURATION_TICKS = 1200;

    public SepulcherWardAmpouleItem(Properties properties) {
        super(applyProperties(properties));
    }

    private static Properties applyProperties(Properties properties) {
        Properties configured = properties
                .stacksTo(16)
                .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK);
        if (ModItems.MEDIUM_AMPOULE.isBound()) {
            configured = configured
                    .craftRemainder(ModItems.MEDIUM_AMPOULE.get())
                    .usingConvertsTo(ModItems.MEDIUM_AMPOULE.get());
        }
        return configured;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        boolean hadUseRemainder = stack.has(DataComponents.USE_REMAINDER);
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide()) {
            entity.heal(INSTANT_HEAL_AMOUNT);
            if (entity.hasEffect(MobEffects.HUNGER)) {
                entity.removeEffect(MobEffects.HUNGER);
            }
            if (entity.hasEffect(MobEffects.DARKNESS)) {
                entity.removeEffect(MobEffects.DARKNESS);
            }
            if (entity.hasEffect(MobEffects.BLINDNESS)) {
                entity.removeEffect(MobEffects.BLINDNESS);
            }
            if (entity.hasEffect(MobEffects.WITHER)) {
                entity.removeEffect(MobEffects.WITHER);
            }
            Holder<MobEffect> wardHolder = SepulcherWardMobEffect.resolveHolder();
            if (wardHolder != null) {
                entity.addEffect(new MobEffectInstance(wardHolder, SEPULCHER_WARD_DURATION_TICKS, 0));
            }
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, SEPULCHER_WARD_DURATION_TICKS + 240, 0, true, false, false));
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.55F, 1.12F);
        }

        if (!hadUseRemainder && !(entity instanceof Player pl && pl.getAbilities().instabuild)) {
            Item emptyAmpouleItem = ModItems.MEDIUM_AMPOULE.isBound()
                    ? ModItems.MEDIUM_AMPOULE.get()
                    : BuiltInRegistries.ITEM
                            .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule"))
                            .orElse(null);
            if (emptyAmpouleItem != null) {
                ItemStack emptyAmpoule = new ItemStack(emptyAmpouleItem);
                if (result.isEmpty()) {
                    return emptyAmpoule;
                }
                if (entity instanceof Player player && !player.getInventory().add(emptyAmpoule)) {
                    player.drop(emptyAmpoule, false);
                }
            }
        }

        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Drink: Restores 3 Hearts, cleanses Hunger, Darkness, Blindness & Wither, and grants Sepulcher-Ward (60s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Sepulcher-Ward: +4 Armor Toughness, +50% Knockback Poise & Shroud-Proof Tomb-Sight inside Long-Barrows; returns Medium Ampoule.")
                .withStyle(ChatFormatting.GREEN));
    }
}
