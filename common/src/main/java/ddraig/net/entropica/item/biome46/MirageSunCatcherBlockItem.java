package ddraig.net.entropica.item.biome46;

import ddraig.net.entropica.block.entity.MirageSunCatcherBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Portable &amp; Placeable {@link BlockItem} for {@code entropica:mirage_sun_catcher}.
 * <ul>
 *   <li>Preserves {@code 0–200 Mirage Materia} in {@link DataComponents#CUSTOM_DATA} ({@code "StoredMateria"})
 *       across mining, cloning, carrying, and placement, with a golden-cyan charge bar.</li>
 *   <li>Passively condenses Mirage Materia while carried under open daytime sky
 *       ({@code +1} every {@code 40t}, {@code +2} in Shimmering Glade &amp; Mirage biomes).</li>
 * </ul>
 */
public class MirageSunCatcherBlockItem extends BlockItem {

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final String NBT_LEGACY_STORED_MATERIA = "StoredMirageMateria";
    public static final int MAX_CAPACITY = MirageSunCatcherBlockEntity.MAX_CAPACITY;
    public static final int BAR_COLOR = 0xFDE68A;

    public MirageSunCatcherBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static int getStoredMateria(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        int stored = tag.contains(NBT_STORED_MATERIA)
                ? tag.getInt(NBT_STORED_MATERIA).orElse(0)
                : tag.getInt(NBT_LEGACY_STORED_MATERIA).orElse(0);
        return Mth.clamp(stored, 0, MAX_CAPACITY);
    }

    public static void setStoredMateria(ItemStack stack, int amount) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        int clamped = Mth.clamp(amount, 0, MAX_CAPACITY);
        if (clamped <= 0) {
            CustomData existing = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
            if (!existing.isEmpty()) {
                CompoundTag tag = existing.copyTag();
                tag.remove(NBT_STORED_MATERIA);
                tag.remove(NBT_LEGACY_STORED_MATERIA);
                if (tag.isEmpty()) {
                    stack.remove(DataComponents.CUSTOM_DATA);
                } else {
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                }
            }
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove(NBT_LEGACY_STORED_MATERIA);
            tag.putInt(NBT_STORED_MATERIA, clamped);
        });
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getStoredMateria(stack) / (float) MAX_CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return getStoredMateria(stack) >= MirageSunCatcherBlockEntity.CLARITY_AURA_MIN_MATERIA ? BAR_COLOR : 0x67E8F9;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof Player player) || !player.isAlive()) {
            return;
        }
        int current = getStoredMateria(stack);
        if (current >= MAX_CAPACITY) {
            return;
        }
        if (level.getGameTime() % MirageSunCatcherBlockEntity.SKY_CONDENSE_INTERVAL_TICKS == 0L
                && MirageSunCatcherBlockEntity.hasOpenDaytimeSky(level, player.blockPosition())) {
            int gain = MirageSunCatcherBlockEntity.isMirageResonantBiome(level, player.blockPosition()) ? 2 : 1;
            addChargeToStackOrSplit(player, stack, gain);
        }
    }

    public static void addChargeToStackOrSplit(Player player, ItemStack stack, int delta) {
        int current = getStoredMateria(stack);
        int updated = Mth.clamp(current + delta, 0, MAX_CAPACITY);
        if (updated == current) {
            return;
        }
        if (stack.getCount() <= 1) {
            setStoredMateria(stack, updated);
        } else {
            stack.shrink(1);
            ItemStack single = stack.copyWithCount(1);
            setStoredMateria(single, updated);
            if (!player.getInventory().add(single)) {
                player.drop(single, false);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        int stored = getStoredMateria(stack);
        int redstone = stored <= 0 ? 0 : Math.max(1, Math.min(15, Math.round((stored / (float) MAX_CAPACITY) * 15.0F)));
        tooltipComponents.accept(Component.literal("Stored Mirage Materia: " + stored + " / " + MAX_CAPACITY
                        + " (Redstone: " + redstone + "/15)")
                .withStyle(stored > 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal("Condenses Mirage Materia under open daytime sky:")
                .withStyle(ChatFormatting.YELLOW));
        tooltipComponents.accept(Component.literal(" • +2/2s in Shimmering Glade & Mirage biomes (+1 per nearby Mirage Lily/Blossom)")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal(" • Passively clears Double Vision within 12 blocks while >= 20 Materia")
                .withStyle(ChatFormatting.AQUA));
    }
}
