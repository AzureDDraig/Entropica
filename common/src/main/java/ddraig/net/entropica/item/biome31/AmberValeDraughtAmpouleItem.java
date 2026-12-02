package ddraig.net.entropica.item.biome31;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.ResinStrideEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Amber-Vale Draught Ampoule ({@code entropica:amber_vale_draught_ampoule}) — fast-drinking
 * Oasis &amp; Taiga Materia warming sap tonic of 3.31 Amber Pine-Vale.
 * <ul>
 *   <li>Drinks quickly in {@code 20} ticks ({@code 1.0s}), clearing freeze buildup,
 *       {@code Poison}, and {@code Slowness}.</li>
 *   <li>Grants {@code Resin Stride} ({@code 1800} ticks = {@code 90s}) and {@code Regeneration I}
 *       ({@code 600} ticks = {@code 30s}), returning an empty ampoule.</li>
 *   <li>Drawback: Bitter resinous pine sap inflicts {@code Hunger II} ({@code 240} ticks = {@code 12s}).</li>
 * </ul>
 */
public class AmberValeDraughtAmpouleItem extends Item {

    public static final int USE_DURATION_TICKS = 20;
    public static final int RESIN_STRIDE_TICKS = 1800;
    public static final int REGENERATION_TICKS = 600;
    public static final int HUNGER_TICKS = 240;
    public static final int HUNGER_AMPLIFIER = 1;

    private static final ResourceLocation MEDIUM_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule");
    private static final ResourceLocation AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ampoule");

    public AmberValeDraughtAmpouleItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Item resolveEmptyAmpouleItem() {
        return BuiltInRegistries.ITEM.getOptional(MEDIUM_AMPOULE_ID)
                .or(() -> BuiltInRegistries.ITEM.getOptional(AMPOULE_ID))
                .orElse(Items.GLASS_BOTTLE);
    }

    public static Properties configureProperties(Properties properties) {
        Properties configured = properties
                .stacksTo(16)
                .component(
                        DataComponents.CONSUMABLE,
                        Consumables.defaultDrink().consumeSeconds(USE_DURATION_TICKS / 20.0F).build()
                );
        Item emptyModVessel = BuiltInRegistries.ITEM.getOptional(MEDIUM_AMPOULE_ID)
                .or(() -> BuiltInRegistries.ITEM.getOptional(AMPOULE_ID))
                .orElse(null);
        if (emptyModVessel != null) {
            configured = configured
                    .craftRemainder(emptyModVessel)
                    .usingConvertsTo(emptyModVessel);
        }
        return configured;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION_TICKS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        boolean hadUseRemainder = stack.has(DataComponents.USE_REMAINDER);
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            entity.setTicksFrozen(0);
            if (entity.hasEffect(MobEffects.POISON)) {
                entity.removeEffect(MobEffects.POISON);
            }
            if (entity.hasEffect(MobEffects.SLOWNESS)) {
                entity.removeEffect(MobEffects.SLOWNESS);
            }

            Holder<MobEffect> resinStrideHolder = ResinStrideEffect.resolveHolder();
            if (resinStrideHolder != null) {
                entity.addEffect(new MobEffectInstance(resinStrideHolder, RESIN_STRIDE_TICKS, 0));
            }
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_TICKS, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, HUNGER_TICKS, HUNGER_AMPLIFIER));

            serverLevel.playSound(null, entity.blockPosition(),
                    SoundEvents.HONEY_DRINK.value(), SoundSource.PLAYERS, 0.9F, 1.0F);
        }

        if (!hadUseRemainder && !(entity instanceof Player pl && pl.getAbilities().instabuild)) {
            Item emptyVessel = resolveEmptyAmpouleItem();
            if (emptyVessel != null) {
                ItemStack emptyStack = new ItemStack(emptyVessel);
                if (result.isEmpty()) {
                    return emptyStack;
                }
                if (entity instanceof Player player && !player.getInventory().add(emptyStack)) {
                    player.drop(emptyStack, false);
                }
            }
        }

        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Fast Drink (1s): Clears Freeze, Poison & Slowness; grants Resin Stride (1:30) & Regeneration I (30s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Drawback: Thick bitter pine-sap aftertaste causes Hunger II (12s).")
                .withStyle(ChatFormatting.RED));
    }
}
