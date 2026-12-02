package ddraig.net.entropica.recipe;

import ddraig.net.entropica.api.EssenceType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record FluidCraftingInput(List<ItemStack> items, @Nullable EssenceType essenceType) implements RecipeInput {

    public FluidCraftingInput(List<ItemStack> items) {
        this(items, null);
    }

    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < items.size() ? items.get(index) : ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return items.size();
    }
}