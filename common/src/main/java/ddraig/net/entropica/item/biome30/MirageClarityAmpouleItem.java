package ddraig.net.entropica.item.biome30;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.DoubleVisionEffect;
import ddraig.net.entropica.effect.PolarizedSightEffect;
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
 * Mirage-Pine Draught Ampoule ({@code entropica:mirage_clarity_ampoule}) — fast-drinking emergency
 * Mirage &amp; Taiga Materia optical clarity tonic of 3.30 Mirage Peaks.
 * <ul>
 *   <li>Drinks quickly in {@code 20} ticks ({@code 1.0s}), purging {@link DoubleVisionEffect},
 *       {@code Blindness}, {@code Nausea}, and freeze buildup.</li>
 *   <li>Grants {@code Polarized Sight} ({@code 1800} ticks = {@code 90s}) and {@code Speed I}
 *       ({@code 900} ticks = {@code 45s}), returning an empty ampoule.</li>
 *   <li>Drawback: Harsh pine-silica shock deals {@code 6.0F} ({@code 3} hearts) of instant magic damage.</li>
 * </ul>
 */
public class MirageClarityAmpouleItem extends Item {

    public static final int USE_DURATION_TICKS = 20;
    public static final int POLARIZED_SIGHT_TICKS = 1800;
    public static final int SPEED_TICKS = 900;
    public static final float INSTANT_DAMAGE_AMOUNT = 6.0F;

    private static final ResourceLocation MEDIUM_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule");
    private static final ResourceLocation AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ampoule");

    public MirageClarityAmpouleItem(Properties properties) {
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
            DoubleVisionEffect.removeDoubleVision(entity);
            if (entity.hasEffect(MobEffects.BLINDNESS)) {
                entity.removeEffect(MobEffects.BLINDNESS);
            }
            if (entity.hasEffect(MobEffects.NAUSEA)) {
                entity.removeEffect(MobEffects.NAUSEA);
            }
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }

            Holder<MobEffect> polarizedSightHolder = PolarizedSightEffect.resolveHolder();
            if (polarizedSightHolder != null) {
                entity.addEffect(new MobEffectInstance(polarizedSightHolder, POLARIZED_SIGHT_TICKS, 0));
            }
            entity.addEffect(new MobEffectInstance(MobEffects.SPEED, SPEED_TICKS, 0));

            entity.hurtServer(serverLevel, serverLevel.damageSources().magic(), INSTANT_DAMAGE_AMOUNT);

            serverLevel.playSound(null, entity.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.32F);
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
        tooltipComponents.accept(Component.literal("Fast Drink (1s): Clears Double Vision, Blindness, Nausea & Freeze; grants Polarized Sight (1:30) & Speed I (45s).")
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.accept(Component.literal("Drawback: Harsh pine-silica shock deals 3 Hearts (6 damage) of instant magic damage.")
                .withStyle(ChatFormatting.RED));
    }
}
