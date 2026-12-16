package ddraig.net.entropica.item.biome36;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.HadalBuoyancyEffect;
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
 * Abyssal Draught Ampoule ({@code entropica:abyssal_draught_ampoule}) — Entropica's first
 * Abyss &amp; Taiga Materia deep-diving tonic ({@code 3.36 Cold Abyssal Chasm}).
 * <ul>
 *   <li>Drinks quickly in {@code 20} ticks ({@code 1.0s}), clearing freeze buildup and
 *       {@code Mining Fatigue}.</li>
 *   <li>Grants {@code Hadal Buoyancy} ({@code 3600} ticks = {@code 3:00}, replenishing breath &amp;
 *       negating Heavy-Water pressure) + {@code Night Vision} ({@code 3600} ticks = {@code 3:00}).</li>
 *   <li>Drawback: Drinking in dry air (`!inWater`) causes {@code 10s} ({@code 200} ticks) of
 *       {@code Slowness I} decompression heaviness.</li>
 * </ul>
 */
public class AbyssalDraughtAmpouleItem extends Item {

    public static final int USE_DURATION_TICKS = 20;
    public static final int HADAL_BUOYANCY_TICKS = 3600;
    public static final int NIGHT_VISION_TICKS = 3600;
    public static final int DRY_SLOWNESS_TICKS = 200;

    private static final ResourceLocation MEDIUM_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule");
    private static final ResourceLocation AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ampoule");

    public AbyssalDraughtAmpouleItem(Properties properties) {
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
            entity.setAirSupply(entity.getMaxAirSupply());
            if (entity.hasEffect(MobEffects.MINING_FATIGUE)) {
                entity.removeEffect(MobEffects.MINING_FATIGUE);
            }

            Holder<MobEffect> hadalHolder = HadalBuoyancyEffect.resolveHolder();
            if (hadalHolder != null) {
                entity.addEffect(new MobEffectInstance(hadalHolder, HADAL_BUOYANCY_TICKS, 0));
            }
            entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, HADAL_BUOYANCY_TICKS, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0));

            if (!entity.isInWater()) {
                entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, DRY_SLOWNESS_TICKS, 0));
            }

            serverLevel.playSound(null, entity.blockPosition(),
                    SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 0.9F, 0.95F);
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
        tooltipComponents.accept(Component.literal("Fast Drink (1s): Clears Freeze & Mining Fatigue; grants Hadal Buoyancy & Night Vision (3:00).")
                .withStyle(ChatFormatting.DARK_AQUA));
        tooltipComponents.accept(Component.literal("Drawback: Drinking in dry air causes 10s Slowness I decompression heaviness.")
                .withStyle(ChatFormatting.RED));
    }
}
