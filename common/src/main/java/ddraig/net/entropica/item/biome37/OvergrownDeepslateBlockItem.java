package ddraig.net.entropica.item.biome37;

import ddraig.net.entropica.block.biome37.DeepMossType;
import ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/**
 * Unified {@link BlockItem} for {@code entropica:overgrown_deepslate} and
 * {@code entropica:overgrown_deepslate_slab}: keeps the clean single block title
 * {@code "Overgrown Deepslate"} while showing the exact moss strain growing on it
 * ({@code Normal Overgrowth}, one of the {@code 5} Deep Moss colors, or one of the
 * {@code 5} Glowing Deep Moss variants) in its lore tooltip.
 */
public class OvergrownDeepslateBlockItem extends BlockItem {

    public OvergrownDeepslateBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static DeepMossType getMossType(ItemStack stack) {
        BlockItemStateProperties props = stack.get(DataComponents.BLOCK_STATE);
        if (props != null) {
            DeepMossType type = props.get(OvergrownDeepslateBlock.MOSS_TYPE);
            if (type != null) {
                return type;
            }
        }
        return DeepMossType.NORMAL;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltipComponents,
            TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        DeepMossType mossType = getMossType(stack);
        tooltipComponents.accept(
                Component.translatable("tooltip.entropica.overgrown_deepslate.moss_prefix")
                        .withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(mossType.getLoreTitle()).withStyle(mossType.getChatColor()))
        );
        if (mossType == DeepMossType.NORMAL) {
            tooltipComponents.accept(
                    Component.translatable("tooltip.entropica.overgrown_deepslate.normal_hint")
                            .withStyle(ChatFormatting.DARK_GRAY)
            );
        } else {
            tooltipComponents.accept(
                    Component.translatable("tooltip.entropica.overgrown_deepslate.scrape_hint")
                            .withStyle(ChatFormatting.DARK_GRAY)
            );
        }
    }
}
