package ddraig.net.entropica.item;

import ddraig.net.entropica.component.SpaceRingState;
import ddraig.net.entropica.inventory.SpaceRingMenu;
import ddraig.net.entropica.network.OpenSpaceRingPayload;
import ddraig.net.entropica.registry.ModDataComponents;
import ddraig.net.entropica.util.CurioRingHelper;
import ddraig.net.entropica.util.SpaceRingHelper;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Dynamic spatial storage ring forged from Arcanite (with optional Eidolite Crafting & Smelting modules).
 *
 * <ul>
 *     <li>Dynamic capacity from {@code 1} up to {@code 90} slots and oversized stack limits ({@code 64..8,192})
 *         determined by the amount of Materia infused when creating or expanding it.</li>
 *     <li>Accessible on the go via Right-Click in hand, dedicated Keybind while worn in Curios/Accessories,
 *         or Right-Click directly inside any inventory/curio slot, costing a small spark of Materia to open.</li>
 *     <li>Supports the unique {@code Sealed} (I–X) enchantment from an Enchanting Table: binds to the first
 *         player who opens it after enchanting, and can only be unsealed by spending a strictly higher tier
 *         of Materia ({@code Tier > Seal Level}), unless enchanted with {@code Sealed X} (Tier 10).</li>
 * </ul>
 */
public class SpaceRingItem extends Item {

    public SpaceRingItem(Properties properties) {
        super(properties
                .stacksTo(1)
                .enchantable(22)
                .component(ModDataComponents.SPACE_RING_STATE.get(), SpaceRingState.DEFAULT));
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || !(stack.getItem() instanceof SpaceRingItem)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            openRingForPlayer(sp, CurioRingHelper.forHand(sp, hand));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean overrideOtherStackedOnMe(
            ItemStack ringStack,
            ItemStack otherStack,
            Slot slot,
            ClickAction action,
            Player player,
            SlotAccess access
    ) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }

        // Prevent interacting with the active open ring while already inside SpaceRingMenu
        if (player.containerMenu instanceof SpaceRingMenu) {
            return false;
        }

        if (otherStack.isEmpty()) {
            // Right-clicking the Space Ring with an empty cursor opens it directly!
            if (player.level().isClientSide()) {
                Optional<CurioRingHelper.RingLocation> loc = CurioRingHelper.locateStackOnPlayer(player, ringStack);
                NetworkManager.sendToServer(new OpenSpaceRingPayload(loc));
            }
            return true;
        }

        // Right-clicking an item stack onto an unlocked/owned Space Ring quick-stashes it!
        if (!SpaceRingHelper.isLockedForPlayer(ringStack, player) && SpaceRingState.canStoreItem(otherStack)) {
            SpaceRingState state = SpaceRingHelper.getState(ringStack);
            int before = otherStack.getCount();
            SpaceRingState updated = state.insertMutating(otherStack);
            if (otherStack.getCount() != before) {
                SpaceRingHelper.setState(ringStack, updated);
                slot.setChanged();
                player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 1.1F);
                return true;
            }
        }
        return false;
    }

    public static void openPreferredOrTargetRing(ServerPlayer sp, Optional<CurioRingHelper.RingLocation> targetOpt) {
        if (sp == null) return;
        if (targetOpt.isPresent()) {
            ItemStack st = CurioRingHelper.getStackAt(sp, targetOpt.get());
            if (!st.isEmpty() && st.getItem() instanceof SpaceRingItem) {
                openRingForPlayer(sp, targetOpt.get());
                return;
            }
        }

        // Prefer worn Curios / Accessories Space Ring first, then Mainhand, then Offhand
        List<CurioRingHelper.RingLocation> tabs = CurioRingHelper.findAccessibleRingTabs(sp, null);
        if (tabs.isEmpty()) {
            sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.none_equipped"), true);
            return;
        }
        openRingForPlayer(sp, tabs.get(0));
    }

    public static void openRingForPlayer(ServerPlayer sp, CurioRingHelper.RingLocation location) {
        if (sp == null || location == null) return;
        ItemStack ringStack = CurioRingHelper.getStackAt(sp, location);
        if (ringStack.isEmpty() || !(ringStack.getItem() instanceof SpaceRingItem)) {
            return;
        }

        boolean locked = SpaceRingHelper.isLockedForPlayer(ringStack, sp);
        if (!locked) {
            if (!SpaceRingHelper.tryConsumeAnyPlayerMateria(sp, SpaceRingHelper.OPEN_COST_MFUM, false)) {
                sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.no_materia"), true);
                sp.level().playSound(null, sp.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.4F);
                return;
            }

            if (SpaceRingHelper.normalizeAndBindOnOpen(ringStack, sp)) {
                CurioRingHelper.setStackAt(sp, location, ringStack);
                sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.bound"), true);
            }
        }

        List<CurioRingHelper.RingLocation> tabs = CurioRingHelper.findAccessibleRingTabs(sp, location);
        int activeIdx = 0;
        for (int i = 0; i < tabs.size(); i++) {
            if (tabs.get(i).equals(location)) {
                activeIdx = i;
                break;
            }
        }
        if (tabs.isEmpty()) {
            tabs = List.of(location);
            activeIdx = 0;
        }

        SpaceRingState finalState = SpaceRingHelper.getState(ringStack);
        int sealedLevel = SpaceRingHelper.getSealedLevel(ringStack);
        final List<CurioRingHelper.RingLocation> menuTabs = tabs;
        final int menuActiveIdx = activeIdx;
        final Component menuTitle = ringStack.getHoverName();

        sp.level().playSound(null, sp.blockPosition(),
                locked ? SoundEvents.CHEST_LOCKED : SoundEvents.ENDER_CHEST_OPEN,
                SoundSource.PLAYERS, 0.55F, locked ? 0.9F : 1.3F);

        MenuRegistry.openExtendedMenu(sp, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return menuTitle;
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player p) {
                return new SpaceRingMenu(
                        containerId,
                        playerInventory,
                        menuTabs,
                        menuActiveIdx,
                        locked,
                        sealedLevel,
                        finalState
                );
            }
        }, (FriendlyByteBuf buf) -> SpaceRingMenu.writeOpeningData(
                buf,
                menuActiveIdx,
                menuTabs,
                locked,
                sealedLevel,
                finalState
        ));
    }

    /**
     * Ticks any worn or carried {@link SpaceRingItem}s that have the Eidolite Furnace upgrade installed.
     */
    public static void tickPlayerSpaceRings(ServerPlayer sp) {
        if (sp == null || !(sp.level() instanceof ServerLevel serverLevel)) return;
        for (CurioRingHelper.RingLocation loc : CurioRingHelper.findAllPlayerSpaceRings(sp)) {
            ItemStack st = CurioRingHelper.getStackAt(sp, loc);
            if (!st.isEmpty() && st.getItem() instanceof SpaceRingItem) {
                if (SpaceRingHelper.tickRingFurnace(serverLevel, sp, st)) {
                    CurioRingHelper.setStackAt(sp, loc, st);
                }
            }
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

        SpaceRingState state = SpaceRingHelper.getState(stack);
        int sealedLevel = SpaceRingHelper.getSealedLevel(stack);

        boolean hideOccupancy = sealedLevel > 0 && state.ownerUuid().isPresent();
        if (hideOccupancy) {
            tooltipComponents.accept(Component.translatable(
                    "tooltip.entropica.space_ring.capacity_sealed",
                    state.slotCount(),
                    state.stackLimitFor64()
            ).withStyle(ChatFormatting.AQUA));
        } else {
            tooltipComponents.accept(Component.translatable(
                    "tooltip.entropica.space_ring.capacity",
                    state.getOccupiedSlotCount(),
                    state.slotCount(),
                    state.stackLimitFor64()
            ).withStyle(ChatFormatting.AQUA));
        }

        if (state.hasEidolicCrafter() || state.hasEidolicFurnace()) {
            StringBuilder modules = new StringBuilder();
            if (state.hasEidolicCrafter()) modules.append("Crafter");
            if (state.hasEidolicFurnace()) {
                if (!modules.isEmpty()) modules.append(" & ");
                modules.append("Furnace");
            }
            tooltipComponents.accept(Component.translatable(
                    "tooltip.entropica.space_ring.eidolic_modules",
                    modules.toString()
            ).withStyle(ChatFormatting.WHITE));
        }

        if (sealedLevel > 0) {
            String roman = SpaceRingHelper.toRoman(sealedLevel);
            if (state.ownerUuid().isPresent()) {
                String owner = state.ownerName().isEmpty() ? "Unknown" : state.ownerName();
                tooltipComponents.accept(Component.translatable(
                        "tooltip.entropica.space_ring.sealed_bound",
                        roman,
                        owner
                ).withStyle(ChatFormatting.GOLD));
                if (sealedLevel >= 10) {
                    tooltipComponents.accept(Component.translatable(
                            "tooltip.entropica.space_ring.sealed_tier10"
                    ).withStyle(ChatFormatting.RED));
                } else {
                    tooltipComponents.accept(Component.translatable(
                            "tooltip.entropica.space_ring.sealed_unseal_hint",
                            sealedLevel + 1,
                            SpaceRingHelper.getMateriaStageName(sealedLevel + 1)
                    ).withStyle(ChatFormatting.DARK_AQUA));
                }
            } else {
                tooltipComponents.accept(Component.translatable(
                        "tooltip.entropica.space_ring.sealed_unbound",
                        roman
                ).withStyle(ChatFormatting.YELLOW));
            }
        }

        tooltipComponents.accept(Component.translatable("tooltip.entropica.space_ring.usage")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.translatable("tooltip.entropica.curios_slot.ring")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
    }
}
