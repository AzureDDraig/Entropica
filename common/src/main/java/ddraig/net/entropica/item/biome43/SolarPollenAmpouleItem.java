package ddraig.net.entropica.item.biome43;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.SunGraceMobEffect;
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
 * Solar Pollen-Draught Ampoule ({@code entropica:solar_pollen_ampoule}) — {@code 32x32}
 * {@code Medium Ampoule} solar draught brewed from {@code Sun-Chalice Lily} and
 * {@code Golden Pollen} in {@code 4.43 Radiant Fields} ({@code Vitae + Overgrowth} Materia).
 * <ul>
 *   <li>Restores {@code 3 Hearts} ({@code 6.0F} HP) and purges {@code Poison}, {@code Wither},
 *       {@code Nausea}, and {@code Weakness}.</li>
 *   <li>Grants {@code 60s} ({@code 1200} ticks) of {@code Sun-Grace} (sunlit regeneration,
 *       continuous toxin warding, and daylight gear mending) and returns an empty {@code Medium Ampoule}.</li>
 * </ul>
 */
public class SolarPollenAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 6.0F;
    public static final int DURATION_TICKS = 1200;

    public SolarPollenAmpouleItem(Properties properties) {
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
            SunGraceMobEffect.purgeToxins(entity);
            Holder<MobEffect> graceHolder = SunGraceMobEffect.resolveHolder();
            if (graceHolder != null) {
                entity.addEffect(new MobEffectInstance(graceHolder, DURATION_TICKS, 0));
            }
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.6F, 1.24F);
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
        tooltipComponents.accept(Component.literal("Drink: Restores 3 Hearts, purges Poison, Wither, Nausea & Weakness, and grants Sun-Grace (60s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Sun-Grace: Sunlit Vitae regeneration, toxin ward & gentle daylight gear mending; returns Medium Ampoule.")
                .withStyle(ChatFormatting.YELLOW));
    }
}
