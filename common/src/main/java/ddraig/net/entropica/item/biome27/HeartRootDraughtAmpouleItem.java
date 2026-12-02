package ddraig.net.entropica.item.biome27;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Heart-Root Draught Ampoule ({@code entropica:heart_root_draught_ampoule}) — potent golden Vitae
 * &amp; Aegis mountain restorative sealed in a Medium Ampoule.
 * Drinking (32 ticks) restores {@code 12.0F} HP (6 Hearts / Instant Health III equivalent),
 * grants {@code Absorption II} ({@code 1200} ticks = 60s), purges {@code Wither}, {@code Poison},
 * and {@code ticksFrozen}, and returns an empty {@code Medium Ampoule}.
 */
public class HeartRootDraughtAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 12.0F;
    public static final int ABSORPTION_DURATION_TICKS = 1200;
    public static final int ABSORPTION_AMPLIFIER = 1; // Absorption II

    public HeartRootDraughtAmpouleItem(Properties properties) {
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
            if (entity.hasEffect(MobEffects.WITHER)) {
                entity.removeEffect(MobEffects.WITHER);
            }
            if (entity.hasEffect(MobEffects.POISON)) {
                entity.removeEffect(MobEffects.POISON);
            }
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }
            entity.addEffect(new MobEffectInstance(
                    MobEffects.ABSORPTION, ABSORPTION_DURATION_TICKS, ABSORPTION_AMPLIFIER));
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.90F, 1.22F);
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
        tooltipComponents.accept(Component.literal("Drink: Restores 6 Hearts, purges Wither, Poison & Freeze, and grants Absorption II (60s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Luminous Crags Vitae restorative; returns Medium Ampoule.")
                .withStyle(ChatFormatting.AQUA));
    }
}
