package ddraig.net.entropica.item.biome28;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.TempestWardEffect;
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
 * Tempest-Ward Draught Ampoule ({@code entropica:tempest_ward_draught_ampoule}) — storm-charged
 * Aegis &amp; Aura Materia restorative brewed from Fulgurite Shards, Aegis Crystal Shards, and
 * Gale-Bloom Dandelion in a Medium Ampoule.
 * <ul>
 *   <li>Drinks in {@code 32} ticks, restoring {@code 6.0F} health (3 Hearts) and clearing freeze.</li>
 *   <li>Grants {@code Tempest Ward II} ({@code 2400} ticks), {@code Speed I} ({@code 1200} ticks),
 *       and {@code Slow Falling} ({@code 600} ticks), returning an empty {@code Medium Ampoule}.</li>
 * </ul>
 */
public class TempestWardDraughtAmpouleItem extends Item {

    public static final float INSTANT_HEAL_AMOUNT = 6.0F;
    public static final int TEMPEST_WARD_DURATION_TICKS = 2400;
    public static final int TEMPEST_WARD_AMPLIFIER = 1;
    public static final int SPEED_DURATION_TICKS = 1200;
    public static final int SLOW_FALLING_DURATION_TICKS = 600;

    private static final ResourceLocation MEDIUM_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule");

    public TempestWardDraughtAmpouleItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties properties) {
        Properties configured = properties
                .stacksTo(16)
                .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK);
        Item emptyAmpoule = BuiltInRegistries.ITEM.getOptional(MEDIUM_AMPOULE_ID).orElse(null);
        if (emptyAmpoule != null) {
            configured = configured
                    .craftRemainder(emptyAmpoule)
                    .usingConvertsTo(emptyAmpoule);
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

            Holder<MobEffect> tempestWardHolder = TempestWardEffect.resolveHolder();
            if (tempestWardHolder != null) {
                entity.addEffect(new MobEffectInstance(
                        tempestWardHolder, TEMPEST_WARD_DURATION_TICKS, TEMPEST_WARD_AMPLIFIER));
            } else {
                entity.addEffect(new MobEffectInstance(
                        MobEffects.RESISTANCE, TEMPEST_WARD_DURATION_TICKS, 0));
            }
            entity.addEffect(new MobEffectInstance(MobEffects.SPEED, SPEED_DURATION_TICKS, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALLING_DURATION_TICKS, 0));

            level.playSound(null, entity.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.90F, 1.28F);
        }

        if (!hadUseRemainder && !(entity instanceof Player pl && pl.getAbilities().instabuild)) {
            Item emptyAmpouleItem = BuiltInRegistries.ITEM.getOptional(MEDIUM_AMPOULE_ID).orElse(null);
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
        tooltipComponents.accept(Component.literal("Drink: Heals 3 Hearts, clears freeze, and gives Tempest Ward II (2:00), Speed (1:00) & Slow Falling (30s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Storm-Swept Ridges draught; returns an empty Medium Ampoule.")
                .withStyle(ChatFormatting.AQUA));
    }
}
