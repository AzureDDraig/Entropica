package ddraig.net.entropica.item.biome29;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.MycelialWardEffect;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Spore-Pine Draught Ampoule ({@code entropica:spore_pine_draught_ampoule}) — aromatic golden
 * Spore &amp; Taiga Materia alpine tonic brewed from Golden Spore Sacs, Silver Wintergreen, and
 * Mycelial Spore Caps in an Ampoule.
 * <ul>
 *   <li>Drinks in {@code 32} ticks, purging {@code Nausea}, {@code Poison}, {@code Blindness}, and freeze buildup.</li>
 *   <li>Grants {@code Mycelial Ward II} ({@code 1800} ticks = {@code 90s}) and {@code Regeneration II}
 *       ({@code 240} ticks = {@code 12s}), returning an empty ampoule.</li>
 * </ul>
 */
public class SporePineDraughtAmpouleItem extends Item {

    public static final int USE_DURATION_TICKS = 32;
    public static final int MYCELIAL_WARD_DURATION_TICKS = 1800;
    public static final int MYCELIAL_WARD_AMPLIFIER = 1;
    public static final int REGENERATION_DURATION_TICKS = 240;
    public static final int REGENERATION_AMPLIFIER = 1;

    private static final ResourceLocation MEDIUM_AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_ampoule");
    private static final ResourceLocation AMPOULE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ampoule");

    public SporePineDraughtAmpouleItem(Properties properties) {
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
                .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK);
        Item emptyVessel = resolveEmptyAmpouleItem();
        if (emptyVessel != null) {
            configured = configured
                    .craftRemainder(emptyVessel)
                    .usingConvertsTo(emptyVessel);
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

        if (!level.isClientSide()) {
            if (entity.hasEffect(MobEffects.NAUSEA)) {
                entity.removeEffect(MobEffects.NAUSEA);
            }
            if (entity.hasEffect(MobEffects.POISON)) {
                entity.removeEffect(MobEffects.POISON);
            }
            if (entity.hasEffect(MobEffects.BLINDNESS)) {
                entity.removeEffect(MobEffects.BLINDNESS);
            }
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }

            Holder<MobEffect> mycelialWardHolder = MycelialWardEffect.resolveHolder();
            if (mycelialWardHolder != null) {
                entity.addEffect(new MobEffectInstance(
                        mycelialWardHolder, MYCELIAL_WARD_DURATION_TICKS, MYCELIAL_WARD_AMPLIFIER));
            } else {
                entity.addEffect(new MobEffectInstance(
                        MobEffects.SPEED, MYCELIAL_WARD_DURATION_TICKS, MYCELIAL_WARD_AMPLIFIER));
            }
            entity.addEffect(new MobEffectInstance(
                    MobEffects.REGENERATION, REGENERATION_DURATION_TICKS, REGENERATION_AMPLIFIER));

            level.playSound(null, entity.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.26F);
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
        tooltipComponents.accept(Component.literal("Drink: Purges Nausea, Poison, Blindness & Freeze; grants Mycelial Ward II (1:30) & Regeneration II (12s).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Spore-Wood Alpine draught; outlines nearby monsters through spore mist and returns an empty Ampoule.")
                .withStyle(ChatFormatting.YELLOW));
    }
}
