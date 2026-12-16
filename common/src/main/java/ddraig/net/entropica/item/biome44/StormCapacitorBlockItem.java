package ddraig.net.entropica.item.biome44;

import ddraig.net.entropica.block.entity.StormCapacitorBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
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
 * Portable &amp; Placeable {@link BlockItem} for {@code entropica:storm_capacitor}.
 * <ul>
 *   <li>Stores {@code 0–200 Storm Materia} in {@link DataComponents#CUSTOM_DATA} ({@code "StoredStormMateria"})
 *       with a cyan charge bar ({@code 0x4CE4FF}).</li>
 *   <li>Charges while carried in a player's inventory: {@code +1} every {@code 80t} in Storm-Swept Plains/biomes,
 *       {@code +2} every {@code 30t} outdoors in thunderstorms ({@code +1} every {@code 60t} in rain).</li>
 *   <li>Grounds lightning strikes hitting the carrier ({@link #absorbPlayerLightningStrike}), absorbing
 *       {@code +100 Storm Materia} and allowing callers to halve lightning damage by {@code 50%}.</li>
 * </ul>
 */
public class StormCapacitorBlockItem extends BlockItem {

    public static final String NBT_STORED_MATERIA = "StoredStormMateria";
    public static final int MAX_CAPACITY = StormCapacitorBlockEntity.MAX_CAPACITY;
    public static final int BAR_COLOR = 0x4CE4FF;

    public StormCapacitorBlockItem(Block block, Properties properties) {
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
                : tag.getInt("StoredMateria").orElse(0);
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
                tag.remove("StoredMateria");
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
        return BAR_COLOR;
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

        long gameTime = level.getGameTime();
        int gain = 0;

        // (a) +1 Storm Materia every 80 ticks (4.0s) inside Storm-Swept Plains & sister Storm biomes
        if (gameTime % StormCapacitorBlockEntity.BIOME_CHARGE_INTERVAL_TICKS == 0L
                && StormCapacitorBlockEntity.isStormResonantBiome(level, player.blockPosition())) {
            gain += 1;
        }

        // (b) +2 every 30 ticks (1.5s) in thunderstorms, +1 every 60 ticks (3.0s) in rain under open sky
        if (level.canSeeSky(player.blockPosition().above())) {
            if (level.isThundering()) {
                if (gameTime % StormCapacitorBlockEntity.THUNDER_CHARGE_INTERVAL_TICKS == 0L) {
                    gain += 2;
                }
            } else if (level.isRaining()) {
                if (gameTime % StormCapacitorBlockEntity.RAIN_CHARGE_INTERVAL_TICKS == 0L) {
                    gain += 1;
                }
            }
        }

        if (gain > 0) {
            addChargeToStackOrSplit(player, stack, gain);
        }
    }

    /**
     * Scans the player's hands and inventory for any carried {@link StormCapacitorBlockItem}.
     * Absorbs {@code +chargeGain} Storm Materia (up to {@code 200}) into the first non-full capacitor
     * — or still grounds half the shock even if every carried capacitor is already full — playing spark
     * and chime feedback and returning {@code true} so callers reduce lightning damage by {@code 50%}.
     */
    public static boolean absorbPlayerLightningStrike(Player player, int chargeGain) {
        if (player == null) {
            return false;
        }

        ItemStack candidateToCharge = ItemStack.EMPTY;
        boolean hasAnyCapacitor = false;

        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof StormCapacitorBlockItem) {
            hasAnyCapacitor = true;
            if (getStoredMateria(offhand) < MAX_CAPACITY) {
                candidateToCharge = offhand;
            }
        }

        ItemStack mainhand = player.getMainHandItem();
        if (mainhand.getItem() instanceof StormCapacitorBlockItem) {
            hasAnyCapacitor = true;
            if (candidateToCharge.isEmpty() && getStoredMateria(mainhand) < MAX_CAPACITY) {
                candidateToCharge = mainhand;
            }
        }

        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack slotStack = inv.getItem(i);
            if (slotStack.getItem() instanceof StormCapacitorBlockItem) {
                hasAnyCapacitor = true;
                if (candidateToCharge.isEmpty() && getStoredMateria(slotStack) < MAX_CAPACITY) {
                    candidateToCharge = slotStack;
                    break;
                }
            }
        }

        if (!hasAnyCapacitor) {
            return false;
        }

        int effectiveGain = chargeGain > 0 ? chargeGain : StormCapacitorBlockEntity.LIGHTNING_STRIKE_SURGE;
        if (!candidateToCharge.isEmpty()) {
            addChargeToStackOrSplit(player, candidateToCharge, effectiveGain);
        }

        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    18, 0.35D, 0.5D, 0.35D, 0.12D);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.95F, 1.4F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.COPPER_HIT, SoundSource.PLAYERS, 0.85F, 1.3F);
        }
        return true;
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
        tooltipComponents.accept(Component.literal("Stored Storm Materia: " + stored + " / " + MAX_CAPACITY
                        + " (Redstone: " + redstone + "/15)")
                .withStyle(stored > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal("Charges while placed or carried:")
                .withStyle(ChatFormatting.YELLOW));
        tooltipComponents.accept(Component.literal(" • Trickles over time in Storm-Swept Plains")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal(" • Charges faster outdoors in rain & thunderstorms")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal(" • +100 surge from lightning (cuts strike damage by 50% when carried)")
                .withStyle(ChatFormatting.AQUA));
    }
}
