package ddraig.net.entropica.item.biome19;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModEffects;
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
 * Boreal Draught Ampoule — Overgrowth, Glacial, and Taiga Materia woodland tonic sealed in a Medium Ampoule.
 * Drinking (32 ticks) restores 2.5 Hearts (5.0 HP), clears Freeze buildup, Slowness, Mining Fatigue, and Poison,
 * grants Boreal Vigor (60s), and returns an empty Medium Ampoule.
 */
public class BorealDraughtAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 5.0F;
    public static final int BOREAL_VIGOR_DURATION_TICKS = 1200;

    public BorealDraughtAmpouleItem(Properties properties) {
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
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }
            if (entity.hasEffect(MobEffects.SLOWNESS)) {
                entity.removeEffect(MobEffects.SLOWNESS);
            }
            if (entity.hasEffect(MobEffects.MINING_FATIGUE)) {
                entity.removeEffect(MobEffects.MINING_FATIGUE);
            }
            if (entity.hasEffect(MobEffects.POISON)) {
                entity.removeEffect(MobEffects.POISON);
            }
            Holder<MobEffect> vigorHolder = resolveBorealVigorHolder();
            if (vigorHolder != null) {
                entity.addEffect(new MobEffectInstance(vigorHolder, BOREAL_VIGOR_DURATION_TICKS, 0));
            }
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.28F);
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

    public static Holder<MobEffect> resolveBorealVigorHolder() {
        if (ModEffects.BOREAL_VIGOR.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.BOREAL_VIGOR.get());
        }
        MobEffect fallback = BuiltInRegistries.MOB_EFFECT
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_vigor"))
                .orElse(null);
        return fallback != null ? BuiltInRegistries.MOB_EFFECT.wrapAsHolder(fallback) : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Drink: Restores 2.5 Hearts, clears Freeze, Slowness, Fatigue & Poison, and grants Boreal Vigor (60s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Boreal Vigor: +15% speed, +20% chop/mine haste, Powder-Snow footing & woodland regen; returns Medium Ampoule.")
                .withStyle(ChatFormatting.AQUA));
    }
}
