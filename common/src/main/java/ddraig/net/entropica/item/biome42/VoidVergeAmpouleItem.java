package ddraig.net.entropica.item.biome42;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.VoidVergeGraceMobEffect;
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
 * Void-Verge Draught Ampoule ({@code entropica:void_verge_ampoule}) — {@code 32x32}
 * {@code Medium Ampoule} sister flask to {@code Mire-Ward} and {@code Sepulcher-Ward}
 * from {@code 4.42 Void-Touched Grasslands} ({@code Null-U + Overgrowth} Materia).
 * <ul>
 *   <li>Restores {@code 3 Hearts} ({@code 6.0F} HP) and cleanses {@code Levitation},
 *       {@code Slowness}, and {@code Weakness}.</li>
 *   <li>Grants {@code 60s} ({@code 1200} ticks) of {@code Void-Verge Grace} ({@code +0.5} Step Height,
 *       cushioned falls, and automatic emergency chasm/void blink-save) and returns an empty {@code Medium Ampoule}.</li>
 * </ul>
 */
public class VoidVergeAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 6.0F;
    public static final int DURATION_TICKS = 1200;

    public VoidVergeAmpouleItem(Properties properties) {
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
            if (entity.hasEffect(MobEffects.LEVITATION)) {
                entity.removeEffect(MobEffects.LEVITATION);
            }
            if (entity.hasEffect(MobEffects.SLOWNESS)) {
                entity.removeEffect(MobEffects.SLOWNESS);
            }
            if (entity.hasEffect(MobEffects.WEAKNESS)) {
                entity.removeEffect(MobEffects.WEAKNESS);
            }
            Holder<MobEffect> graceHolder = VoidVergeGraceMobEffect.resolveHolder();
            if (graceHolder != null) {
                entity.addEffect(new MobEffectInstance(graceHolder, DURATION_TICKS, 0));
            }
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.55F, 1.18F);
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
        tooltipComponents.accept(Component.literal("Drink: Restores 3 Hearts, cleanses Levitation, Slowness & Weakness, and grants Void-Verge Grace (60s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Void-Verge Grace: +0.5 Step Height, cushioned falls & emergency chasm blink-save; returns Medium Ampoule.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
