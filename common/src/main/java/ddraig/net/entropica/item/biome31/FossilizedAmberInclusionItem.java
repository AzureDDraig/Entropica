package ddraig.net.entropica.item.biome31;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Fossilized Amber Inclusion ({@code entropica:fossilized_amber_inclusion}) — ancient woodland
 * insect preserved inside clear cognac pine-amber from 3.31 Amber Pine-Vale.
 */
public class FossilizedAmberInclusionItem extends Item {

    public FossilizedAmberInclusionItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Ancient insect preserved in clear cognac amber.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Crafts Resin-Tread Ranger Boots & Amber-Vale Draughts, or smelts/crushes into 2 Amber Chunks.")
                .withStyle(ChatFormatting.GRAY));
    }
}
