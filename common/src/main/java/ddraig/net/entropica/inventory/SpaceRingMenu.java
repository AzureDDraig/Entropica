package ddraig.net.entropica.inventory;

import ddraig.net.entropica.component.SpaceRingState;
import ddraig.net.entropica.item.SpaceRingItem;
import ddraig.net.entropica.network.SpaceRingActionPayload;
import ddraig.net.entropica.network.SpaceRingSyncPayload;
import ddraig.net.entropica.registry.ModMenuTypes;
import ddraig.net.entropica.util.CurioRingHelper;
import ddraig.net.entropica.util.SpaceRingHelper;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Server-authoritative menu for {@link SpaceRingItem}, supporting:
 * <ul>
 *     <li>1 to 90 dynamic virtual slots with oversized stack limits (64 up to 8,192)</li>
 *     <li>Sealed (I–X) Locked View & higher-tier Materia "Break Seal" action</li>
 *     <li>Side tabs for switching between multiple worn/held Space Rings</li>
 *     <li>Eidolite 3x3 Auto-Crafter & Portable Materia Furnace tabs</li>
 * </ul>
 */
public class SpaceRingMenu extends AbstractContainerMenu {

    public static final int IMAGE_WIDTH = 194;
    public static final int IMAGE_HEIGHT = 222;

    public static final int SUB_MODE_STORAGE = 0;
    public static final int SUB_MODE_CRAFTER = 1;
    public static final int SUB_MODE_FURNACE = 2;

    public static final int GRID_LEFT = 8;
    public static final int GRID_TOP = 18;
    public static final int VISIBLE_ROWS = 6;
    public static final int COLS = 9;

    // Vanilla Slot(x, y) specifies the 16x16 item top-left inside an 18x18 recessed bevel at (x - 1, y - 1)
    public static final int PLAYER_INV_LEFT = 9;
    public static final int PLAYER_INV_TOP = 140;
    public static final int HOTBAR_TOP = 198;

    private final Player player;
    private List<CurioRingHelper.RingLocation> ringTabs;
    private int activeTabIndex;
    private boolean lockedView;
    private int sealedLevel;
    private SpaceRingState currentState;
    private List<ItemStack> clientCraftGrid = createEmptyCraftList();
    private ItemStack craftResultPreview = ItemStack.EMPTY;
    private int subMode = SUB_MODE_STORAGE;
    private int syncTickCounter = 0;

    private static List<ItemStack> createEmptyCraftList() {
        List<ItemStack> list = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            list.add(ItemStack.EMPTY);
        }
        return List.copyOf(list);
    }

    private final SimpleContainer craftGrid = new SimpleContainer(9) {
        @Override
        public void setChanged() {
            super.setChanged();
            SpaceRingMenu.this.onCraftGridChanged();
        }
    };

    // Client-side constructor (via MenuRegistry.ofExtended)
    public SpaceRingMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        super(ModMenuTypes.SPACE_RING_MENU.get(), containerId);
        this.player = playerInv.player;

        int activeIdx = extraData.readVarInt();
        int tabCount = Math.clamp(extraData.readVarInt(), 0, 8);
        List<CurioRingHelper.RingLocation> decodedTabs = new ArrayList<>(tabCount);
        for (int i = 0; i < tabCount; i++) {
            decodedTabs.add(CurioRingHelper.RingLocation.STREAM_CODEC.decode(extraData));
        }
        boolean locked = extraData.readBoolean();
        int sealLvl = extraData.readVarInt();
        SpaceRingState decodedState = (extraData instanceof RegistryFriendlyByteBuf rbuf)
                ? SpaceRingState.STREAM_CODEC.decode(rbuf)
                : SpaceRingState.DEFAULT;

        this.ringTabs = List.copyOf(decodedTabs);
        this.activeTabIndex = Math.clamp(activeIdx, 0, Math.max(0, decodedTabs.size() - 1));
        this.lockedView = locked;
        this.sealedLevel = sealLvl;
        this.currentState = decodedState;

        setupSlots(playerInv);
    }

    // Server-side constructor
    public SpaceRingMenu(
            int containerId,
            Inventory playerInv,
            List<CurioRingHelper.RingLocation> tabs,
            int activeTabIndex,
            boolean lockedView,
            int sealedLevel,
            SpaceRingState initialState
    ) {
        super(ModMenuTypes.SPACE_RING_MENU.get(), containerId);
        this.player = playerInv.player;
        this.ringTabs = List.copyOf(tabs);
        this.activeTabIndex = Math.clamp(activeTabIndex, 0, Math.max(0, tabs.size() - 1));
        this.lockedView = lockedView;
        this.sealedLevel = sealedLevel;
        this.currentState = initialState;

        setupSlots(playerInv);
    }

    public static void writeOpeningData(
            FriendlyByteBuf buf,
            int activeTabIndex,
            List<CurioRingHelper.RingLocation> tabs,
            boolean lockedView,
            int sealedLevel,
            SpaceRingState state
    ) {
        buf.writeVarInt(activeTabIndex);
        buf.writeVarInt(tabs.size());
        for (CurioRingHelper.RingLocation loc : tabs) {
            CurioRingHelper.RingLocation.STREAM_CODEC.encode(buf, loc);
        }
        buf.writeBoolean(lockedView);
        buf.writeVarInt(sealedLevel);
        if (buf instanceof RegistryFriendlyByteBuf rbuf) {
            SpaceRingState safeState = lockedView ? state.strippedForLockedClient() : state;
            SpaceRingState.STREAM_CODEC.encode(rbuf, safeState);
        }
    }

    private void setupSlots(Inventory playerInv) {
        // Slots 0..26: Player Main Inventory (rows 1..3 -> inventory indices 9..35)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                final int invIdx = col + row * 9 + 9;
                this.addSlot(createGuardedPlayerSlot(playerInv, invIdx,
                        PLAYER_INV_LEFT + col * 18, PLAYER_INV_TOP + row * 18));
            }
        }

        // Slots 27..35: Player Hotbar (inventory indices 0..8)
        for (int col = 0; col < 9; col++) {
            final int invIdx = col;
            this.addSlot(createGuardedPlayerSlot(playerInv, invIdx,
                    PLAYER_INV_LEFT + col * 18, HOTBAR_TOP));
        }
    }

    private Slot createGuardedPlayerSlot(Container inv, int invIdx, int x, int y) {
        return new Slot(inv, invIdx, x, y) {
            @Override
            public boolean mayPickup(Player p) {
                return !isActiveOpenRingInventorySlot(invIdx);
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return !isActiveOpenRingInventorySlot(invIdx);
            }
        };
    }

    public boolean isActiveOpenRingInventorySlot(int playerInvSlot) {
        CurioRingHelper.RingLocation activeLoc = getActiveRingLocation();
        return activeLoc != null
                && activeLoc.type() == CurioRingHelper.LocationType.PLAYER_INVENTORY
                && activeLoc.slotIndex() == playerInvSlot;
    }

    public CurioRingHelper.RingLocation getActiveRingLocation() {
        if (this.ringTabs.isEmpty()) return null;
        int idx = Math.clamp(this.activeTabIndex, 0, this.ringTabs.size() - 1);
        return this.ringTabs.get(idx);
    }

    public List<CurioRingHelper.RingLocation> getRingTabs() {
        return this.ringTabs;
    }

    public int getActiveTabIndex() {
        return this.activeTabIndex;
    }

    public boolean isLockedView() {
        return this.lockedView;
    }

    public int getSealedLevel() {
        return this.sealedLevel;
    }

    public SpaceRingState getCurrentState() {
        return this.currentState;
    }

    public ItemStack getCraftResultPreview() {
        return this.craftResultPreview;
    }

    public ItemStack getCraftSlotItem(int index) {
        if (index < 0 || index >= 9) return ItemStack.EMPTY;
        if (this.player.level().isClientSide()) {
            return index < this.clientCraftGrid.size() ? this.clientCraftGrid.get(index) : ItemStack.EMPTY;
        }
        return this.craftGrid.getItem(index);
    }

    private List<ItemStack> snapshotServerCraftGrid() {
        List<ItemStack> snap = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            ItemStack st = this.craftGrid.getItem(i);
            snap.add(st.isEmpty() ? ItemStack.EMPTY : st.copy());
        }
        return List.copyOf(snap);
    }

    public int getSubMode() {
        return this.subMode;
    }

    public void setSubModeClient(int mode) {
        this.subMode = mode;
    }

    public void applyClientSync(SpaceRingSyncPayload payload) {
        this.activeTabIndex = payload.activeTabIndex();
        this.ringTabs = payload.tabs();
        this.lockedView = payload.lockedView();
        this.sealedLevel = payload.sealedLevel();
        this.currentState = payload.ringState();
        this.clientCraftGrid = payload.craftGridItems() != null ? payload.craftGridItems() : createEmptyCraftList();
        this.craftResultPreview = payload.craftResultPreview();
        if (this.lockedView) {
            this.subMode = SUB_MODE_STORAGE;
        }
    }

    private ItemStack getLiveActiveRingStack() {
        CurioRingHelper.RingLocation loc = getActiveRingLocation();
        if (loc == null) return ItemStack.EMPTY;
        ItemStack st = CurioRingHelper.getStackAt(this.player, loc);
        return (!st.isEmpty() && st.getItem() instanceof SpaceRingItem) ? st : ItemStack.EMPTY;
    }

    private void saveActiveRingState(SpaceRingState updated) {
        CurioRingHelper.RingLocation loc = getActiveRingLocation();
        if (loc == null) return;
        ItemStack ringStack = getLiveActiveRingStack();
        if (ringStack.isEmpty()) return;
        this.currentState = updated;
        SpaceRingHelper.setState(ringStack, updated);
        CurioRingHelper.setStackAt(this.player, loc, ringStack);
    }

    private void onCraftGridChanged() {
        if (this.player.level() instanceof ServerLevel serverLevel) {
            CraftingInput input = buildCraftingInput();
            Optional<RecipeHolder<CraftingRecipe>> match =
                    serverLevel.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, serverLevel);
            this.craftResultPreview = match
                    .map(h -> h.value().assemble(input, serverLevel.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            if (this.player instanceof ServerPlayer sp) {
                syncToClient(sp);
            }
        }
    }

    private CraftingInput buildCraftingInput() {
        List<ItemStack> gridList = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            gridList.add(this.craftGrid.getItem(i));
        }
        return CraftingInput.of(3, 3, gridList);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (this.player instanceof ServerPlayer sp) {
            this.syncTickCounter++;
            if (this.syncTickCounter >= 4) {
                this.syncTickCounter = 0;
                ItemStack live = getLiveActiveRingStack();
                if (!live.isEmpty()) {
                    SpaceRingState fresh = SpaceRingHelper.getState(live);
                    int freshSeal = SpaceRingHelper.getSealedLevel(live);
                    boolean freshLocked = SpaceRingHelper.isLockedForPlayer(live, sp);
                    if (fresh != this.currentState || freshSeal != this.sealedLevel || freshLocked != this.lockedView) {
                        this.currentState = fresh;
                        this.sealedLevel = freshSeal;
                        this.lockedView = freshLocked;
                        syncToClient(sp);
                    }
                }
            }
        }
    }

    public void syncToClient(ServerPlayer sp) {
        SpaceRingState payloadState = this.lockedView
                ? this.currentState.strippedForLockedClient()
                : this.currentState;
        List<ItemStack> gridSnap = this.lockedView ? createEmptyCraftList() : snapshotServerCraftGrid();
        NetworkManager.sendToPlayer(sp, new SpaceRingSyncPayload(
                this.containerId,
                this.activeTabIndex,
                this.ringTabs,
                this.lockedView,
                this.sealedLevel,
                payloadState,
                gridSnap,
                this.lockedView ? ItemStack.EMPTY : this.craftResultPreview
        ));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (this.lockedView) return ItemStack.EMPTY;
        if (index < 0 || index >= this.slots.size()) return ItemStack.EMPTY;

        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }

        ItemStack stackInSlot = slot.getItem();
        if (stackInSlot.getItem() instanceof SpaceRingItem) {
            return ItemStack.EMPTY;
        }

        // Shift-Click Player Inventory (0..35) -> Insert straight into Oversized Ring Storage!
        ItemStack before = stackInSlot.copy();
        SpaceRingState updated = this.currentState.insertMutating(stackInSlot);
        if (stackInSlot.getCount() == before.getCount()) {
            return ItemStack.EMPTY;
        }

        if (stackInSlot.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        saveActiveRingState(updated);
        if (player instanceof ServerPlayer sp) {
            syncToClient(sp);
        }
        return before;
    }

    public void handleAction(ServerPlayer sp, SpaceRingActionPayload payload) {
        ItemStack ringStack = getLiveActiveRingStack();
        if (ringStack.isEmpty()) {
            sp.closeContainer();
            return;
        }

        // Refresh live state
        this.currentState = SpaceRingHelper.getState(ringStack);
        this.sealedLevel = SpaceRingHelper.getSealedLevel(ringStack);
        this.lockedView = SpaceRingHelper.isLockedForPlayer(ringStack, sp);

        switch (payload.actionType()) {
            case SpaceRingActionPayload.ACTION_SWITCH_RING_TAB -> handleSwitchTab(sp, payload.slotOrTabIndex());
            case SpaceRingActionPayload.ACTION_BREAK_SEAL -> handleBreakSeal(sp, ringStack);
            case SpaceRingActionPayload.ACTION_SET_SUB_MODE -> {
                if (!this.lockedView) {
                    int requested = payload.slotOrTabIndex();
                    if (requested == SUB_MODE_CRAFTER && !this.currentState.hasEidolicCrafter()) return;
                    if (requested == SUB_MODE_FURNACE && !this.currentState.hasEidolicFurnace()) return;
                    if (this.subMode == SUB_MODE_CRAFTER && requested != SUB_MODE_CRAFTER) {
                        flushCraftGridIntoRingOrPlayer(sp);
                    }
                    this.subMode = Math.clamp(requested, SUB_MODE_STORAGE, SUB_MODE_FURNACE);
                    syncToClient(sp);
                }
            }
            case SpaceRingActionPayload.ACTION_CLICK_VIRTUAL_SLOT -> {
                if (!this.lockedView) {
                    handleVirtualSlotClick(sp, payload.slotOrTabIndex(), payload.mouseButton(), payload.shiftDown());
                }
            }
            case SpaceRingActionPayload.ACTION_DROP_VIRTUAL_SLOT -> {
                if (!this.lockedView) {
                    handleVirtualSlotDrop(sp, payload.slotOrTabIndex(), payload.extraParam() == 1);
                }
            }
            case SpaceRingActionPayload.ACTION_HOTBAR_SWAP_VIRTUAL_SLOT -> {
                if (!this.lockedView) {
                    handleVirtualSlotHotbarSwap(sp, payload.slotOrTabIndex(), payload.extraParam());
                }
            }
            case SpaceRingActionPayload.ACTION_SORT_STORAGE -> {
                if (!this.lockedView) {
                    saveActiveRingState(this.currentState.sortedAndCompacted());
                    syncToClient(sp);
                }
            }
            case SpaceRingActionPayload.ACTION_QUICK_DEPOSIT -> {
                if (!this.lockedView) {
                    handleQuickDeposit(sp, payload.shiftDown());
                }
            }
            case SpaceRingActionPayload.ACTION_FURNACE_CLICK_SLOT -> {
                if (!this.lockedView && this.currentState.hasEidolicFurnace()) {
                    handleFurnaceSlotClick(sp, payload.slotOrTabIndex(), payload.mouseButton(), payload.shiftDown());
                }
            }
            case SpaceRingActionPayload.ACTION_FURNACE_TOGGLE -> {
                if (!this.lockedView && this.currentState.hasEidolicFurnace()) {
                    SpaceRingState.FurnaceState fs = this.currentState.furnaceState();
                    saveActiveRingState(this.currentState.withFurnaceState(new SpaceRingState.FurnaceState(
                            fs.inputTemplate(), fs.inputCount(),
                            fs.outputTemplate(), fs.outputCount(),
                            fs.smeltProgress(), fs.maxSmeltTime(), !fs.active()
                    )));
                    syncToClient(sp);
                }
            }
            case SpaceRingActionPayload.ACTION_EIDOLIC_CRAFT -> {
                if (!this.lockedView && this.currentState.hasEidolicCrafter()) {
                    handleEidolicCraft(sp, payload.shiftDown());
                }
            }
            case SpaceRingActionPayload.ACTION_CLEAR_CRAFT_GRID -> {
                if (!this.lockedView) {
                    flushCraftGridIntoRingOrPlayer(sp);
                    syncToClient(sp);
                }
            }
            case SpaceRingActionPayload.ACTION_CLICK_CRAFT_SLOT -> {
                if (!this.lockedView && this.currentState.hasEidolicCrafter()) {
                    handleCraftSlotClick(sp, payload.slotOrTabIndex(), payload.mouseButton(), payload.shiftDown());
                }
            }
        }
    }

    private void handleCraftSlotClick(ServerPlayer sp, int craftSlot, int mouseButton, boolean shiftDown) {
        if (craftSlot < 0 || craftSlot >= 9) return;

        ItemStack existing = this.craftGrid.getItem(craftSlot);
        ItemStack carried = this.getCarried();

        if (shiftDown) {
            if (existing.isEmpty()) return;
            ItemStack toReturn = existing.copy();
            this.craftGrid.setItem(craftSlot, ItemStack.EMPTY);
            if (SpaceRingState.canStoreItem(toReturn)) {
                SpaceRingState updated = this.currentState.insertMutating(toReturn);
                saveActiveRingState(updated);
            }
            if (!toReturn.isEmpty()) {
                if (!this.moveItemStackTo(toReturn, 0, 36, true) && !toReturn.isEmpty()) {
                    this.craftGrid.setItem(craftSlot, toReturn);
                }
            }
            this.broadcastChanges();
            syncToClient(sp);
            return;
        }

        if (carried.isEmpty()) {
            if (existing.isEmpty()) return;
            int take = (mouseButton == 1)
                    ? Math.max(1, (existing.getCount() + 1) / 2)
                    : existing.getCount();
            this.setCarried(existing.copyWithCount(take));
            existing.shrink(take);
            if (existing.isEmpty()) {
                this.craftGrid.setItem(craftSlot, ItemStack.EMPTY);
            } else {
                this.craftGrid.setChanged();
            }
        } else {
            if (carried.getItem() instanceof SpaceRingItem) return;
            int want = (mouseButton == 1) ? 1 : carried.getCount();

            if (existing.isEmpty()) {
                int place = Math.min(carried.getMaxStackSize(), want);
                this.craftGrid.setItem(craftSlot, carried.copyWithCount(place));
                carried.shrink(place);
                this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
            } else if (ItemStack.isSameItemSameComponents(existing, carried)) {
                int space = existing.getMaxStackSize() - existing.getCount();
                if (space > 0) {
                    int add = Math.min(space, want);
                    existing.grow(add);
                    this.craftGrid.setChanged();
                    carried.shrink(add);
                    this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                }
            } else if (mouseButton == 0) {
                ItemStack toCursor = existing.copy();
                this.craftGrid.setItem(craftSlot, carried.copy());
                this.setCarried(toCursor);
            }
        }

        this.broadcastChanges();
        syncToClient(sp);
    }

    private void handleSwitchTab(ServerPlayer sp, int newTabIndex) {
        this.ringTabs = CurioRingHelper.findAccessibleRingTabs(sp, getActiveRingLocation());
        if (newTabIndex < 0 || newTabIndex >= this.ringTabs.size() || newTabIndex == this.activeTabIndex) {
            return;
        }
        flushCraftGridIntoRingOrPlayer(sp);

        CurioRingHelper.RingLocation targetLoc = this.ringTabs.get(newTabIndex);
        ItemStack targetStack = CurioRingHelper.getStackAt(sp, targetLoc);
        if (targetStack.isEmpty() || !(targetStack.getItem() instanceof SpaceRingItem)) {
            return;
        }

        boolean targetLocked = SpaceRingHelper.isLockedForPlayer(targetStack, sp);
        if (!targetLocked) {
            if (!SpaceRingHelper.tryConsumeAnyPlayerMateria(sp, SpaceRingHelper.OPEN_COST_MFUM, false)) {
                sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.no_materia"), true);
                sp.level().playSound(null, sp.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.4F);
                return;
            }
            if (SpaceRingHelper.normalizeAndBindOnOpen(targetStack, sp)) {
                CurioRingHelper.setStackAt(sp, targetLoc, targetStack);
                sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.bound"), true);
            }
        }

        this.activeTabIndex = newTabIndex;
        this.currentState = SpaceRingHelper.getState(targetStack);
        this.sealedLevel = SpaceRingHelper.getSealedLevel(targetStack);
        this.lockedView = targetLocked;
        this.subMode = SUB_MODE_STORAGE;
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ENDER_CHEST_OPEN, SoundSource.PLAYERS, 0.45F, 1.35F);
        syncToClient(sp);
    }

    private void handleBreakSeal(ServerPlayer sp, ItemStack ringStack) {
        int seal = SpaceRingHelper.getSealedLevel(ringStack);
        if (seal <= 0) {
            this.lockedView = false;
            syncToClient(sp);
            return;
        }
        if (seal >= 10) {
            sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.unbreakable_tier_10"), true);
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.5F, 0.6F);
            return;
        }

        if (!SpaceRingHelper.tryConsumeHigherTierMateriaToUnseal(sp, seal, false)) {
            String neededStage = SpaceRingHelper.getMateriaStageName(seal + 1);
            sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.unseal_missing_materia", seal + 1, neededStage), true);
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6F, 0.9F);
            return;
        }

        SpaceRingHelper.clearSealAndOwner(ringStack);
        CurioRingHelper.RingLocation loc = getActiveRingLocation();
        if (loc != null) {
            CurioRingHelper.setStackAt(sp, loc, ringStack);
        }

        this.currentState = SpaceRingHelper.getState(ringStack);
        this.sealedLevel = 0;
        this.lockedView = false;

        sp.level().playSound(null, sp.blockPosition(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 0.9F, 1.25F);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1.0F, 1.15F);
        sp.displayClientMessage(Component.translatable("msg.entropica.space_ring.seal_broken"), true);
        syncToClient(sp);
    }

    private void handleVirtualSlotClick(ServerPlayer sp, int slotIndex, int mouseButton, boolean shiftDown) {
        if (slotIndex < 0 || slotIndex >= this.currentState.slotCount()) return;

        Map<Integer, SpaceRingState.StoredEntry> map = this.currentState.toMutableSlotMap();
        SpaceRingState.StoredEntry entry = map.get(slotIndex);
        ItemStack carried = this.getCarried();

        if (shiftDown) {
            if (entry == null || entry.isEmpty()) return;
            int maxVanilla = entry.template().getMaxStackSize();
            int toExtract = Math.min(entry.count(), maxVanilla);
            ItemStack extracted = entry.template().copyWithCount(toExtract);
            if (!this.moveItemStackTo(extracted, 0, 36, true)) {
                return;
            }
            int actuallyMoved = toExtract - extracted.getCount();
            if (actuallyMoved <= 0) return;
            int remaining = entry.count() - actuallyMoved;
            if (remaining <= 0) {
                map.remove(slotIndex);
            } else {
                map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, entry.template(), remaining));
            }
            saveActiveRingState(this.currentState.fromSlotMap(map));
            this.broadcastChanges();
            syncToClient(sp);
            return;
        }

        if (carried.isEmpty()) {
            if (entry == null || entry.isEmpty()) return;
            int maxVanilla = entry.template().getMaxStackSize();
            int take = (mouseButton == 1)
                    ? Math.max(1, (Math.min(entry.count(), maxVanilla) + 1) / 2)
                    : Math.min(entry.count(), maxVanilla);
            take = Math.min(take, entry.count());

            ItemStack picked = entry.template().copyWithCount(take);
            this.setCarried(picked);
            int remaining = entry.count() - take;
            if (remaining <= 0) {
                map.remove(slotIndex);
            } else {
                map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, entry.template(), remaining));
            }
            saveActiveRingState(this.currentState.fromSlotMap(map));
            this.broadcastChanges();
            syncToClient(sp);
        } else {
            if (!SpaceRingState.canStoreItem(carried)) return;
            int limit = this.currentState.getMaxCountForItem(carried);
            if (limit <= 0) return;

            int wantToDeposit = (mouseButton == 1) ? 1 : carried.getCount();

            if (entry == null || entry.isEmpty()) {
                int add = Math.min(limit, wantToDeposit);
                map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, carried.copyWithCount(1), add));
                carried.shrink(add);
                this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                saveActiveRingState(this.currentState.fromSlotMap(map));
                this.broadcastChanges();
                syncToClient(sp);
            } else if (ItemStack.isSameItemSameComponents(entry.template(), carried)) {
                int space = limit - entry.count();
                if (space > 0) {
                    int add = Math.min(space, wantToDeposit);
                    map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, entry.template(), entry.count() + add));
                    carried.shrink(add);
                    this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                    saveActiveRingState(this.currentState.fromSlotMap(map));
                    this.broadcastChanges();
                    syncToClient(sp);
                }
            } else if (mouseButton == 0 && entry.count() <= entry.template().getMaxStackSize() && carried.getCount() <= limit) {
                // Clean swap when the stored entry fits on the cursor
                ItemStack toCursor = entry.template().copyWithCount(entry.count());
                map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, carried.copyWithCount(1), carried.getCount()));
                this.setCarried(toCursor);
                saveActiveRingState(this.currentState.fromSlotMap(map));
                this.broadcastChanges();
                syncToClient(sp);
            } else {
                // Overflow fallback: insert into any matching or empty slot in the ring
                ItemStack toInsert = (mouseButton == 1) ? carried.copyWithCount(1) : carried.copy();
                int startCount = toInsert.getCount();
                SpaceRingState updated = this.currentState.insertMutating(toInsert);
                int inserted = startCount - toInsert.getCount();
                if (inserted > 0) {
                    carried.shrink(inserted);
                    this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                    saveActiveRingState(updated);
                    this.broadcastChanges();
                    syncToClient(sp);
                }
            }
        }
    }

    private void handleVirtualSlotDrop(ServerPlayer sp, int slotIndex, boolean fullStack) {
        if (slotIndex < 0 || slotIndex >= this.currentState.slotCount()) return;
        Map<Integer, SpaceRingState.StoredEntry> map = this.currentState.toMutableSlotMap();
        SpaceRingState.StoredEntry entry = map.get(slotIndex);
        if (entry == null || entry.isEmpty()) return;

        int amount = fullStack ? Math.min(entry.count(), entry.template().getMaxStackSize()) : 1;
        ItemStack toDrop = entry.template().copyWithCount(amount);
        int remaining = entry.count() - amount;
        if (remaining <= 0) {
            map.remove(slotIndex);
        } else {
            map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, entry.template(), remaining));
        }
        saveActiveRingState(this.currentState.fromSlotMap(map));
        sp.drop(toDrop, true);
        syncToClient(sp);
    }

    private void handleVirtualSlotHotbarSwap(ServerPlayer sp, int slotIndex, int hotbarIdx) {
        if (slotIndex < 0 || slotIndex >= this.currentState.slotCount()) return;
        if (hotbarIdx < 0 || hotbarIdx >= 9) return;
        if (isActiveOpenRingInventorySlot(hotbarIdx)) return;

        Inventory inv = sp.getInventory();
        ItemStack hotbarStack = inv.getItem(hotbarIdx);
        if (!hotbarStack.isEmpty() && !SpaceRingState.canStoreItem(hotbarStack)) return;

        Map<Integer, SpaceRingState.StoredEntry> map = this.currentState.toMutableSlotMap();
        SpaceRingState.StoredEntry entry = map.get(slotIndex);

        if (hotbarStack.isEmpty() && entry != null && !entry.isEmpty()) {
            int take = Math.min(entry.count(), entry.template().getMaxStackSize());
            inv.setItem(hotbarIdx, entry.template().copyWithCount(take));
            int rem = entry.count() - take;
            if (rem <= 0) map.remove(slotIndex);
            else map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, entry.template(), rem));
            inv.setChanged();
            saveActiveRingState(this.currentState.fromSlotMap(map));
            this.broadcastChanges();
            syncToClient(sp);
        } else if (!hotbarStack.isEmpty() && (entry == null || entry.isEmpty())) {
            int limit = this.currentState.getMaxCountForItem(hotbarStack);
            int add = Math.min(limit, hotbarStack.getCount());
            map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, hotbarStack.copyWithCount(1), add));
            hotbarStack.shrink(add);
            if (hotbarStack.isEmpty()) inv.setItem(hotbarIdx, ItemStack.EMPTY);
            inv.setChanged();
            saveActiveRingState(this.currentState.fromSlotMap(map));
            this.broadcastChanges();
            syncToClient(sp);
        } else if (!hotbarStack.isEmpty() && entry != null && ItemStack.isSameItemSameComponents(entry.template(), hotbarStack)) {
            int limit = this.currentState.getMaxCountForItem(hotbarStack);
            int space = limit - entry.count();
            if (space > 0) {
                int add = Math.min(space, hotbarStack.getCount());
                map.put(slotIndex, new SpaceRingState.StoredEntry(slotIndex, entry.template(), entry.count() + add));
                hotbarStack.shrink(add);
                if (hotbarStack.isEmpty()) inv.setItem(hotbarIdx, ItemStack.EMPTY);
                inv.setChanged();
                saveActiveRingState(this.currentState.fromSlotMap(map));
                this.broadcastChanges();
                syncToClient(sp);
            }
        }
    }

    private void handleQuickDeposit(ServerPlayer sp, boolean depositAllMainInv) {
        Inventory inv = sp.getInventory();
        SpaceRingState working = this.currentState;
        boolean changed = false;

        for (int i = 9; i < 36; i++) {
            if (isActiveOpenRingInventorySlot(i)) continue;
            ItemStack st = inv.getItem(i);
            if (st.isEmpty() || !SpaceRingState.canStoreItem(st)) continue;

            if (!depositAllMainInv) {
                boolean hasMatch = false;
                for (SpaceRingState.StoredEntry e : working.items()) {
                    if (ItemStack.isSameItemSameComponents(e.template(), st)) {
                        hasMatch = true;
                        break;
                    }
                }
                if (!hasMatch) continue;
            }

            int before = st.getCount();
            working = working.insertMutating(st);
            if (st.getCount() != before) {
                if (st.isEmpty()) inv.setItem(i, ItemStack.EMPTY);
                changed = true;
            }
        }

        if (changed) {
            inv.setChanged();
            saveActiveRingState(working);
            this.broadcastChanges();
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.7F, 1.15F);
            syncToClient(sp);
        }
    }

    private void handleFurnaceSlotClick(ServerPlayer sp, int furnaceSlot, int mouseButton, boolean shiftDown) {
        SpaceRingState.FurnaceState fs = this.currentState.furnaceState();
        ItemStack carried = this.getCarried();

        if (furnaceSlot == 0) {
            // Input slot
            if (shiftDown) {
                if (fs.inputTemplate().isEmpty() || fs.inputCount() <= 0) return;
                int take = Math.min(fs.inputCount(), fs.inputTemplate().getMaxStackSize());
                ItemStack ext = fs.inputTemplate().copyWithCount(take);
                if (!this.moveItemStackTo(ext, 0, 36, true)) return;
                int moved = take - ext.getCount();
                int rem = fs.inputCount() - moved;
                saveActiveRingState(this.currentState.withFurnaceState(new SpaceRingState.FurnaceState(
                        rem > 0 ? fs.inputTemplate() : ItemStack.EMPTY, rem,
                        fs.outputTemplate(), fs.outputCount(),
                        rem > 0 ? fs.smeltProgress() : 0, fs.maxSmeltTime(), fs.active()
                )));
            } else if (carried.isEmpty()) {
                if (fs.inputTemplate().isEmpty() || fs.inputCount() <= 0) return;
                int maxV = fs.inputTemplate().getMaxStackSize();
                int take = (mouseButton == 1) ? Math.max(1, (Math.min(fs.inputCount(), maxV) + 1) / 2) : Math.min(fs.inputCount(), maxV);
                this.setCarried(fs.inputTemplate().copyWithCount(take));
                int rem = fs.inputCount() - take;
                saveActiveRingState(this.currentState.withFurnaceState(new SpaceRingState.FurnaceState(
                        rem > 0 ? fs.inputTemplate() : ItemStack.EMPTY, rem,
                        fs.outputTemplate(), fs.outputCount(),
                        rem > 0 ? fs.smeltProgress() : 0, fs.maxSmeltTime(), fs.active()
                )));
            } else if (SpaceRingState.canStoreItem(carried)) {
                int limit = this.currentState.getMaxCountForItem(carried);
                int want = (mouseButton == 1) ? 1 : carried.getCount();
                if (fs.inputTemplate().isEmpty() || fs.inputCount() <= 0) {
                    int add = Math.min(limit, want);
                    ItemStack tpl = carried.copyWithCount(1);
                    carried.shrink(add);
                    this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                    saveActiveRingState(this.currentState.withFurnaceState(new SpaceRingState.FurnaceState(
                            tpl, add, fs.outputTemplate(), fs.outputCount(), 0, fs.maxSmeltTime(), fs.active()
                    )));
                } else if (ItemStack.isSameItemSameComponents(fs.inputTemplate(), carried)) {
                    int space = limit - fs.inputCount();
                    if (space > 0) {
                        int add = Math.min(space, want);
                        carried.shrink(add);
                        this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                        saveActiveRingState(this.currentState.withFurnaceState(new SpaceRingState.FurnaceState(
                                fs.inputTemplate(), fs.inputCount() + add,
                                fs.outputTemplate(), fs.outputCount(),
                                fs.smeltProgress(), fs.maxSmeltTime(), fs.active()
                        )));
                    }
                }
            }
        } else if (furnaceSlot == 1) {
            // Output slot (extract only)
            if (fs.outputTemplate().isEmpty() || fs.outputCount() <= 0) return;
            int maxV = fs.outputTemplate().getMaxStackSize();
            if (shiftDown) {
                int take = Math.min(fs.outputCount(), maxV);
                ItemStack ext = fs.outputTemplate().copyWithCount(take);
                if (!this.moveItemStackTo(ext, 0, 36, true)) return;
                int moved = take - ext.getCount();
                int rem = fs.outputCount() - moved;
                saveActiveRingState(this.currentState.withFurnaceState(new SpaceRingState.FurnaceState(
                        fs.inputTemplate(), fs.inputCount(),
                        rem > 0 ? fs.outputTemplate() : ItemStack.EMPTY, rem,
                        fs.smeltProgress(), fs.maxSmeltTime(), fs.active()
                )));
            } else if (carried.isEmpty() || (ItemStack.isSameItemSameComponents(carried, fs.outputTemplate()) && carried.getCount() < maxV)) {
                int space = carried.isEmpty() ? maxV : (maxV - carried.getCount());
                int take = (mouseButton == 1 && carried.isEmpty())
                        ? Math.max(1, (Math.min(fs.outputCount(), maxV) + 1) / 2)
                        : Math.min(fs.outputCount(), space);
                if (take > 0) {
                    if (carried.isEmpty()) {
                        this.setCarried(fs.outputTemplate().copyWithCount(take));
                    } else {
                        carried.grow(take);
                        this.setCarried(carried);
                    }
                    int rem = fs.outputCount() - take;
                    saveActiveRingState(this.currentState.withFurnaceState(new SpaceRingState.FurnaceState(
                            fs.inputTemplate(), fs.inputCount(),
                            rem > 0 ? fs.outputTemplate() : ItemStack.EMPTY, rem,
                            fs.smeltProgress(), fs.maxSmeltTime(), fs.active()
                    )));
                }
            }
        }
        this.broadcastChanges();
        syncToClient(sp);
    }

    private void handleEidolicCraft(ServerPlayer sp, boolean bulk) {
        if (!(sp.level() instanceof ServerLevel serverLevel)) return;

        int maxIterations = bulk ? 64 : 1;
        int craftedIterations = 0;

        for (int iter = 0; iter < maxIterations; iter++) {
            CraftingInput input = buildCraftingInput();
            Optional<RecipeHolder<CraftingRecipe>> match =
                    serverLevel.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, serverLevel);
            if (match.isEmpty()) break;

            CraftingRecipe recipe = match.get().value();
            ItemStack result = recipe.assemble(input, serverLevel.registryAccess());
            if (result.isEmpty()) break;

            if (!bulk) {
                ItemStack carried = this.getCarried();
                if (!carried.isEmpty()) {
                    if (!ItemStack.isSameItemSameComponents(carried, result)
                            || carried.getCount() + result.getCount() > carried.getMaxStackSize()) {
                        break;
                    }
                }
            }

            // Capture templates so we can auto-replenish from the Space Ring's storage!
            ItemStack[] prevTemplates = new ItemStack[9];
            for (int i = 0; i < 9; i++) {
                prevTemplates[i] = this.craftGrid.getItem(i).isEmpty()
                        ? ItemStack.EMPTY
                        : this.craftGrid.getItem(i).copyWithCount(1);
            }

            NonNullList<ItemStack> remainingItems = recipe.getRemainingItems(input);

            // Compute top/left bounding offset of non-empty 3x3 slots before shrinking
            int topOffset = 3;
            int leftOffset = 3;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (!this.craftGrid.getItem(r * 3 + c).isEmpty()) {
                        if (r < topOffset) topOffset = r;
                        if (c < leftOffset) leftOffset = c;
                    }
                }
            }
            if (topOffset > 2) topOffset = 0;
            if (leftOffset > 2) leftOffset = 0;

            // Consume 1 from each non-empty craftGrid slot
            for (int i = 0; i < 9; i++) {
                ItemStack slotStack = this.craftGrid.getItem(i);
                if (!slotStack.isEmpty()) {
                    slotStack.shrink(1);
                    if (slotStack.isEmpty()) {
                        this.craftGrid.setItem(i, ItemStack.EMPTY);
                    }
                }
            }

            // Place remainder items (e.g. empty buckets / drained Orbis Cells)
            int inW = input.width();
            int inH = input.height();
            for (int r = 0; r < inH; r++) {
                for (int c = 0; c < inW; c++) {
                    int remIdx = c + r * inW;
                    if (remIdx < remainingItems.size()) {
                        ItemStack rem = remainingItems.get(remIdx);
                        if (!rem.isEmpty()) {
                            int gridSlot = (topOffset + r) * 3 + (leftOffset + c);
                            if (this.craftGrid.getItem(gridSlot).isEmpty()) {
                                this.craftGrid.setItem(gridSlot, rem.copy());
                            } else {
                                giveToRingOrPlayer(sp, rem.copy());
                            }
                        }
                    }
                }
            }

            // Auto-replenish depleted craft grid slots directly from Space Ring oversized storage!
            replenishCraftGridFromRing(prevTemplates);

            // Deliver crafted result
            if (!bulk) {
                ItemStack carried = this.getCarried();
                if (carried.isEmpty()) {
                    this.setCarried(result.copy());
                } else {
                    carried.grow(result.getCount());
                    this.setCarried(carried);
                }
            } else {
                ItemStack toPlace = result.copy();
                if (!this.moveItemStackTo(toPlace, 0, 36, true) && !toPlace.isEmpty()) {
                    giveToRingOrPlayer(sp, toPlace);
                }
            }

            craftedIterations++;
        }

        if (craftedIterations > 0) {
            this.craftGrid.setChanged();
            this.broadcastChanges();
            syncToClient(sp);
        }
    }

    private void replenishCraftGridFromRing(ItemStack[] prevTemplates) {
        Map<Integer, SpaceRingState.StoredEntry> map = this.currentState.toMutableSlotMap();
        boolean changed = false;

        for (int i = 0; i < 9; i++) {
            if (!this.craftGrid.getItem(i).isEmpty() || prevTemplates[i].isEmpty()) continue;
            for (Map.Entry<Integer, SpaceRingState.StoredEntry> entry : map.entrySet()) {
                SpaceRingState.StoredEntry se = entry.getValue();
                if (!se.isEmpty() && ItemStack.isSameItemSameComponents(se.template(), prevTemplates[i])) {
                    this.craftGrid.setItem(i, se.template().copyWithCount(1));
                    int rem = se.count() - 1;
                    if (rem <= 0) {
                        map.remove(entry.getKey());
                    } else {
                        map.put(entry.getKey(), new SpaceRingState.StoredEntry(entry.getKey(), se.template(), rem));
                    }
                    changed = true;
                    break;
                }
            }
        }

        if (changed) {
            saveActiveRingState(this.currentState.fromSlotMap(map));
        }
    }

    private void giveToRingOrPlayer(ServerPlayer sp, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (SpaceRingState.canStoreItem(stack)) {
            SpaceRingState updated = this.currentState.insertMutating(stack);
            saveActiveRingState(updated);
        }
        if (!stack.isEmpty()) {
            if (!sp.getInventory().add(stack)) {
                sp.drop(stack, false);
            }
        }
    }

    private void flushCraftGridIntoRingOrPlayer(ServerPlayer sp) {
        for (int i = 0; i < 9; i++) {
            ItemStack st = this.craftGrid.removeItemNoUpdate(i);
            if (!st.isEmpty()) {
                giveToRingOrPlayer(sp, st);
            }
        }
        this.craftResultPreview = ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player instanceof ServerPlayer sp) {
            flushCraftGridIntoRingOrPlayer(sp);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !getLiveActiveRingStack().isEmpty();
    }
}
