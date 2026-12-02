package ddraig.net.entropica.item.biome32;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Scoured Grit-Shard ({@code entropica:scoured_grit_shard}) — wind-faceted silica and Aegis Materia
 * flake dropped from Abrasive Grit-Drift or sifted from Wind-Scoured Loess in 3.32 Dust-Scoured Alpine.
 */
public class ScouredGritShardItem extends Item {

    public ScouredGritShardItem(Properties properties) {
        super(properties.stacksTo(64));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Wind-faceted silica and Aegis flake from Abrasive Grit-Drift or sifted Wind-Scoured Loess.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Crafting: Used to make Dust Glass, Aegis Glass, and Scouring Grit-Pots.")
                .withStyle(ChatFormatting.AQUA));
    }
}
