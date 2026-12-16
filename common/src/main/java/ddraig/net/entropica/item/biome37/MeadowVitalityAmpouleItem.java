package ddraig.net.entropica.item.biome37;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.MeadowVitalityEffect;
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
 * Meadow Vitality Ampoule ({@code entropica:meadow_vitality_ampoule}) — Overgrowth &amp; Vitae
 * Materia restorative field tonic of {@code 4.37 Mossy Meadow} ({@code 16x16} pixel art).
 * <ul>
 *   <li>Drinks in {@code 20} ticks ({@code 1.0s}), purging {@code Poison}, {@code Wither}, and {@code Hunger}.</li>
 *   <li>Grants {@code Meadow Vitality} ({@code 3600} ticks = {@code 3:00}) + {@code Regeneration I}
 *       ({@code 300} ticks = {@code 15s}) + instant {@code +2} food &amp; saturation nourishment.</li>
 *   <li>Drawback: Warm pollen-honey richness brings {@code 8s} ({@code 160} ticks) of mild {@code Slowness I} drowsiness.</li>
 * </ul>
 */
public class MeadowVitalityAmpouleItem extends Item {

    public static final int USE_DURATION_TICKS = 20;
    public static final int MEADOW_VITALITY_TICKS = 3600;
    public static final int REGEN_BURST_TICKS = 300;
    public static final int POLLEN_DROWSY_SLOWNESS_TICKS = 160;

    private static final ResourceLocation MEDIUM_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule");
    private static final ResourceLocation AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ampoule");

    public MeadowVitalityAmpouleItem(Properties properties) {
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

        if (!level.isClientSide() && level instanceof ServerLevel) {
            entity.removeEffect(MobEffects.POISON);
            entity.removeEffect(MobEffects.WITHER);
            entity.removeEffect(MobEffects.HUNGER);

            Holder<MobEffect> vitality = MeadowVitalityEffect.resolveHolder();
            if (vitality != null) {
                entity.addEffect(new MobEffectInstance(vitality, MEADOW_VITALITY_TICKS, 0, false, true, true));
            }
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_BURST_TICKS, 0, false, true, true));
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, POLLEN_DROWSY_SLOWNESS_TICKS, 0, false, true, true));

            if (entity instanceof Player player) {
                player.getFoodData().eat(2, 0.6F);
            }

            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.HONEY_DRINK.value(), SoundSource.PLAYERS, 0.85F, 1.15F);
        }

        if (entity instanceof Player player && !player.getAbilities().instabuild && !hadUseRemainder) {
            ItemStack emptyVessel = new ItemStack(resolveEmptyAmpouleItem());
            if (result.isEmpty()) {
                return emptyVessel;
            }
            if (!player.getInventory().add(emptyVessel)) {
                player.drop(emptyVessel, false);
            }
        }
        return result;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay tooltipDisplay,
            Consumer<Component> tooltipAdder,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        tooltipAdder.accept(Component.literal("Meadow Vitality (3:00) + Regeneration I (0:15) & Nourishment")
                .withStyle(ChatFormatting.GREEN));
        tooltipAdder.accept(Component.literal("Purges Poison, Wither & Hunger; stronger under sunlight")
                .withStyle(ChatFormatting.YELLOW));
        tooltipAdder.accept(Component.literal("Drawback: 8s Slowness I pollen drowsiness")
                .withStyle(ChatFormatting.RED));
    }
}
