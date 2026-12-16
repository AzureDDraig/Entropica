package ddraig.net.entropica.item.biome38;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.WhisperingHushEffect;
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
 * Whispering Hush-Ampoule ({@code entropica:whispering_hush_ampoule}) — Abyss &amp; Overgrowth
 * Materia stealth and woodland-pool tonic of {@code 4.38 Whispering Grove}.
 * <ul>
 *   <li>Drinks in {@code 20} ticks ({@code 1.0s}), granting {@code Whispering Hush} ({@code 3600} ticks = {@code 3:00}),
 *       {@code Water Breathing} ({@code 3600} ticks = {@code 3:00}), and canopy {@code Night Vision} ({@code 1800} ticks = {@code 1:30}).</li>
 *   <li>Trade-Off: Hushed calm-trance applies {@code 8s} ({@code 160} ticks) of mild {@code Weakness I}.</li>
 * </ul>
 */
public class WhisperingHushAmpouleItem extends Item {

    public static final int USE_DURATION_TICKS = 20;
    public static final int WHISPERING_HUSH_TICKS = 3600;
    public static final int WATER_BREATHING_TICKS = 3600;
    public static final int CANOPY_NIGHT_VISION_TICKS = 1800;
    public static final int CALM_TRANCE_WEAKNESS_TICKS = 160;

    private static final ResourceLocation MEDIUM_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule");
    private static final ResourceLocation AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ampoule");

    public WhisperingHushAmpouleItem(Properties properties) {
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
            entity.removeEffect(MobEffects.SLOWNESS);

            Holder<MobEffect> hush = WhisperingHushEffect.resolveHolder();
            if (hush != null) {
                entity.addEffect(new MobEffectInstance(hush, WHISPERING_HUSH_TICKS, 0, false, true, true));
            }
            entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, WATER_BREATHING_TICKS, 0, false, true, true));
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, CANOPY_NIGHT_VISION_TICKS, 0, false, true, true));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, CALM_TRANCE_WEAKNESS_TICKS, 0, false, true, true));

            level.playSound(null, entity.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.25F);
        }

        if (!hadUseRemainder && !(entity instanceof Player p && p.getAbilities().instabuild)) {
            Item emptyVessel = resolveEmptyAmpouleItem();
            if (result.isEmpty()) {
                return new ItemStack(emptyVessel);
            }
            if (entity instanceof Player player) {
                ItemStack rem = new ItemStack(emptyVessel);
                if (!player.getInventory().add(rem)) {
                    player.drop(rem, false);
                }
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay tooltipDisplay,
            Consumer<Component> tooltipAdder,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        tooltipAdder.accept(Component.literal("Whispering Hush (3:00) + Water Breathing (3:00) + Night Vision (1:30)").withStyle(ChatFormatting.AQUA));
        tooltipAdder.accept(Component.literal("Muffles footsteps & wards off Whispering Grove pool chill").withStyle(ChatFormatting.DARK_AQUA));
        tooltipAdder.accept(Component.literal("Calm Trance: 8s Weakness I").withStyle(ChatFormatting.GRAY));
    }
}
