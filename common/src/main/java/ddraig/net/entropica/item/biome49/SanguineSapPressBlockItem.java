package ddraig.net.entropica.item.biome49;

import ddraig.net.entropica.block.entity.SanguineSapPressBlockEntity;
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
 * Portable &amp; Placeable {@link BlockItem} for {@code entropica:sanguine_sap_press} (I2).
 * <ul>
 *   <li>Preserves {@code 0–200 Blood Materia} in {@link DataComponents#CUSTOM_DATA} ({@code "StoredMateria"}).</li>
 *   <li>Passively presses crimson sap while carried <b>ONLY</b> inside biomes that have {@code Blood} Materia
 *       in their biome list ({@code +2} every {@code 40t} in {@code entropica:crimson_orchard}, {@code +1} in
 *       other Blood biomes).</li>
 * </ul>
 */
public class SanguineSapPressBlockItem extends BlockItem {

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final int MAX_CAPACITY = SanguineSapPressBlockEntity.MAX_CAPACITY;
    public static final int BAR_COLOR = 0xE11D48;

    public SanguineSapPressBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static int getStoredMateria(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return Mth.clamp(data.copyTag().getInt(NBT_STORED_MATERIA).orElse(0), 0, MAX_CAPACITY);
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
                if (tag.isEmpty()) {
                    stack.remove(DataComponents.CUSTOM_DATA);
                } else {
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                }
            }
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(NBT_STORED_MATERIA, clamped));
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
        return getStoredMateria(stack) >= SanguineSapPressBlockEntity.VITALITY_AURA_MIN_MATERIA ? BAR_COLOR : 0x659E52;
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
        if (level.getGameTime() % SanguineSapPressBlockEntity.PRESS_INTERVAL_TICKS == 0L
                && SanguineSapPressBlockEntity.isBloodMateriaBiome(level, player.blockPosition())) {
            int gain = SanguineSapPressBlockEntity.isCrimsonOrchardBiome(level, player.blockPosition()) ? 2 : 1;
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
        tooltipComponents.accept(Component.literal("Stored Blood Materia: " + stored + " / " + MAX_CAPACITY
                        + " (Redstone: " + redstone + "/15)")
                .withStyle(stored > 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal("Requires a biome with Blood Materia to press sap:")
                .withStyle(ChatFormatting.DARK_RED));
        tooltipComponents.accept(Component.literal(" - +2/2s in Crimson Orchard (+1/2s in other Blood biomes, +bonus near Iron-Oak & Sanguine Lilies)")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal(" - Crimson Vitality Aura within 12 blocks while >= 20 Materia")
                .withStyle(ChatFormatting.YELLOW));
    }
}
