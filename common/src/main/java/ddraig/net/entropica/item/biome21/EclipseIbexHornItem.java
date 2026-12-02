package ddraig.net.entropica.item.biome21;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Eclipse Ibex Horn — swept ringed basalt & Void Quartz horn peacefully shed by adult
 * Eclipse Crag-Ibex in 3.21 Shaded Ridge. Crafts the Eclipse Climber's Crag-Pick and
 * Eclipse Ridge Lantern, and brews Potions of Umbral Aegis.
 */
public class EclipseIbexHornItem extends Item {

    public EclipseIbexHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Shed peacefully by Eclipse Crag-Ibex on high basalt peaks.")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal("Crafts Eclipse Climber's Crag-Pick & Eclipse Ridge Lantern; brews Umbral Aegis.")
                .withStyle(ChatFormatting.DARK_PURPLE));
    }
}
