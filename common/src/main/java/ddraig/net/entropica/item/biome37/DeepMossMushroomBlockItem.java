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
 * Strain-aware {@link BlockItem} for {@code entropica:deep_moss_mushroom_cap_block},
 * {@code entropica:deep_moss_mushroom_gill_block}, and {@code entropica:deep_moss_mushroom}.
 * Displays each variant's exact color/glow title (e.g. {@code "Deep Moss Teal Mushroom Cap"},
 * {@code "Glowing Neon Deep-Moss Mushroom"}) and strain lore tooltip while keeping registry count compact.
 */
public class DeepMossMushroomBlockItem extends BlockItem {

    private final String suffixTranslationKey;

    public DeepMossMushroomBlockItem(Block block, String suffixTranslationKey, Properties properties) {
        super(block, properties);
        this.suffixTranslationKey = suffixTranslationKey;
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
    public Component getName(ItemStack stack) {
        DeepMossType mossType = getMossType(stack);
        return Component.translatable(
                this.suffixTranslationKey,
                Component.literal(mossType.getMushroomPrefix())
        );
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
    }
}
