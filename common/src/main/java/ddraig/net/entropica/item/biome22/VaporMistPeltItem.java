package ddraig.net.entropica.item.biome22;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Vapor-Mist Pelt (entropica:vapor_mist_pelt) — rolled & cinched mist-silver alpine wolf pelt
 * peacefully shed when brushing or feeding an adult Vapor-Mist Wolf in 3.22 Vaporous Alpine.
 * Brews Potions of Vapor Veil and crafts Geyser-Draft Bellows, Alpine Vapor Lanterns, and Vapor Draught Ampoules.
 */
public class VaporMistPeltItem extends Item {

    public VaporMistPeltItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Warm mist-silver wolf fur infused with soothing Vapor & Aura Materia.")
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.accept(Component.literal("Peacefully shed by brushing or feeding Vapor-Mist Wolves; brews Potion of Vapor Veil.")
                .withStyle(ChatFormatting.GRAY));
    }
}
