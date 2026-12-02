package ddraig.net.entropica.item.biome22;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.VaporVeilMobEffect;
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
 * Vapor Draught Ampoule (entropica:vapor_draught_ampoule) — soothing Vapor & Aura Materia
 * hot-spring tonic sealed in a corked 32x32 Medium Ampoule.
 * Drinking restores 3 Hearts (6.0F HP), clears fire, freeze, Blindness, and Slowness,
 * grants 60s (1200 ticks) of Vapor Veil, and returns an empty Medium Ampoule.
 */
public class VaporDraughtAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 6.0F;
    public static final int VAPOR_VEIL_DURATION_TICKS = 1200;

    public VaporDraughtAmpouleItem(Properties properties) {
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
            if (entity.isOnFire() || entity.getRemainingFireTicks() > 0) {
                entity.clearFire();
            }
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }
            if (entity.hasEffect(MobEffects.BLINDNESS)) {
                entity.removeEffect(MobEffects.BLINDNESS);
            }
            if (entity.hasEffect(MobEffects.SLOWNESS)) {
                entity.removeEffect(MobEffects.SLOWNESS);
            }
            Holder<MobEffect> vaporVeilHolder = resolveVaporVeilHolder();
            if (vaporVeilHolder != null) {
                entity.addEffect(new MobEffectInstance(vaporVeilHolder, VAPOR_VEIL_DURATION_TICKS, 0));
            }
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.55F, 1.35F);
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

    public static Holder<MobEffect> resolveVaporVeilHolder() {
        return VaporVeilMobEffect.resolveHolder();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Drink: Restores 3 Hearts, clears fire, freeze, Blindness & Slowness, and grants Vapor Veil (60s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Vapor Veil: +15% Speed, updraft jump & fall cushioning, and -55% mist stealth; returns Medium Ampoule.")
                .withStyle(ChatFormatting.AQUA));
    }
}
