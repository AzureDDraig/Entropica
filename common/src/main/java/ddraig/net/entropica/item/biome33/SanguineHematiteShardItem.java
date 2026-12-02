package ddraig.net.entropica.item.biome33;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Sanguine Hematite Shard ({@code entropica:sanguine_hematite_shard}) — quartz-veined
 * crimson iron-jasper mineral shard mined from {@code entropica:sanguine_stone} in
 * {@code 3.33 Blood-Stone Ridges}.
 */
public class SanguineHematiteShardItem extends Item {

    public SanguineHematiteShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Quartz-veined crimson iron-jasper shard cleaved from Sanguine Stone.")
                .withStyle(ChatFormatting.RED));
        tooltipComponents.accept(Component.literal("Crafts Sanguine Stone, Blood Glass, Sanguine Clay Bricks, and Hematite Ridge-Spikes.")
                .withStyle(ChatFormatting.GRAY));
    }
}
