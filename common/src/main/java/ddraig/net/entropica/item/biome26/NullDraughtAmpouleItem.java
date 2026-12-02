package ddraig.net.entropica.item.biome26;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.RiftStrideEffect;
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
 * Null Draught Ampoule ({@code entropica:null_draught_ampoule}) — distilled Void-Weaver Vine,
 * Void Crystal Shard, and Zephyr-Glass Grass spatial tonic sealed in a Small Ampoule.
 * <ul>
 *   <li>Drinks in {@code 32} ticks, clearing {@code Levitation} and {@code Slow Falling}.</li>
 *   <li>Grants {@code Rift-Stride} for {@code 3:00} ({@code 3600} ticks) and returns {@code entropica:small_ampoule_base}.</li>
 * </ul>
 */
public class NullDraughtAmpouleItem extends Item {

    public static final int RIFT_STRIDE_DURATION_TICKS = 3600;
    private static final ResourceLocation SMALL_AMPOULE_BASE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "small_ampoule_base");

    public NullDraughtAmpouleItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties properties) {
        Properties configured = properties
                .stacksTo(16)
                .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK);
        Item emptyAmpoule = BuiltInRegistries.ITEM.getOptional(SMALL_AMPOULE_BASE_ID).orElse(null);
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
            if (entity.hasEffect(MobEffects.LEVITATION)) {
                entity.removeEffect(MobEffects.LEVITATION);
            }
            if (entity.hasEffect(MobEffects.SLOW_FALLING)) {
                entity.removeEffect(MobEffects.SLOW_FALLING);
            }
            Holder<MobEffect> riftStrideHolder = RiftStrideEffect.resolveHolder();
            if (riftStrideHolder != null) {
                entity.addEffect(new MobEffectInstance(riftStrideHolder, RIFT_STRIDE_DURATION_TICKS, 0));
            }
            level.playSound(null, entity.blockPosition(),
                    SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.55F, 1.30F);
        }

        if (!hadUseRemainder && !(entity instanceof Player pl && pl.getAbilities().instabuild)) {
            Item emptyAmpouleItem = BuiltInRegistries.ITEM.getOptional(SMALL_AMPOULE_BASE_ID).orElse(null);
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
        tooltipComponents.accept(Component.literal("Drink: Clears Levitation & Slow Falling and grants Rift-Stride (3:00).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Rift-Stride: Higher leaps, +8m safe fall, & crouch-controlled chasm glide; returns Small Ampoule.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
