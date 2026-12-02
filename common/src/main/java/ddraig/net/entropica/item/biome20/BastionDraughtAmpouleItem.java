package ddraig.net.entropica.item.biome20;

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
 * Bastion Draught Ampoule — Arid, Aegis, and Dust Materia mountain tonic sealed in a Medium Ampoule.
 * Drinking (32 ticks) restores 3.0 Hearts (6.0 HP), clears Slowness, Mining Fatigue, Weakness, and Levitation,
 * grants Bastion Poise (60s), and returns an empty Medium Ampoule.
 */
public class BastionDraughtAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 6.0F;
    public static final int BASTION_POISE_DURATION_TICKS = 1200;

    public BastionDraughtAmpouleItem(Properties properties) {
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
            if (entity.hasEffect(MobEffects.SLOWNESS)) {
                entity.removeEffect(MobEffects.SLOWNESS);
            }
            if (entity.hasEffect(MobEffects.MINING_FATIGUE)) {
                entity.removeEffect(MobEffects.MINING_FATIGUE);
            }
            if (entity.hasEffect(MobEffects.WEAKNESS)) {
                entity.removeEffect(MobEffects.WEAKNESS);
            }
            if (entity.hasEffect(MobEffects.LEVITATION)) {
                entity.removeEffect(MobEffects.LEVITATION);
            }
            Holder<MobEffect> poiseHolder = resolveBastionPoiseHolder();
            if (poiseHolder != null) {
                entity.addEffect(new MobEffectInstance(poiseHolder, BASTION_POISE_DURATION_TICKS, 0));
            }
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.88F, 1.18F);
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

    public static Holder<MobEffect> resolveBastionPoiseHolder() {
        if (ModEffects.BASTION_POISE.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.BASTION_POISE.get());
        }
        MobEffect fallback = BuiltInRegistries.MOB_EFFECT
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise"))
                .orElse(null);
        return fallback != null ? BuiltInRegistries.MOB_EFFECT.wrapAsHolder(fallback) : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Drink: Restores 3 Hearts, clears Slowness, Fatigue, Weakness & Levitation, and grants Bastion Poise (60s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Bastion Poise: +4 Armor, +50% KB Res, -25% Proj/Blast, +0.5 Step & Safe Scree; returns Medium Ampoule.")
                .withStyle(ChatFormatting.AQUA));
    }
}
