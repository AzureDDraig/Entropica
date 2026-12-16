package ddraig.net.entropica.item.biome37;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Scraper ({@code entropica:scraper}) — hand-held flared beveled iron scraping tool used to peel
 * Deep Moss strains cleanly off {@code Overgrown Deepslate} (and {@code Overgrown Deepslate Slab})
 * into {@code Deep Moss Scrap} while leaving bare {@code Deepslate} behind for regrowth.
 * <p>All vanilla and modded Axes ({@link AxeItem} / {@link ItemTags#AXES}) can also scrape
 * Deep Moss off {@code Overgrown Deepslate}.
 */
public class ScraperItem extends Item {

    public static final TagKey<Item> SCRAPERS_TAG = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "scrapers")
    );

    public ScraperItem(Properties properties) {
        super(properties);
    }

    public static boolean isDedicatedScraper(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof ScraperItem) {
            return true;
        }
        try {
            return stack.is(SCRAPERS_TAG);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Returns {@code true} for the dedicated {@link ScraperItem}, any item in {@code #entropica:scrapers},
     * or any vanilla/modded Axe ({@link AxeItem}, {@code BorealTimberHatchetItem}, or {@link ItemTags#AXES}).
     */
    public static boolean isScraper(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (isDedicatedScraper(stack)
                || stack.getItem() instanceof AxeItem
                || stack.getItem() instanceof ddraig.net.entropica.item.biome19.BorealTimberHatchetItem) {
            return true;
        }
        try {
            return stack.is(ItemTags.AXES);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltipComponents,
            TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(
                Component.translatable("tooltip.entropica.scraper.desc")
                        .withStyle(ChatFormatting.GRAY)
        );
    }
}
