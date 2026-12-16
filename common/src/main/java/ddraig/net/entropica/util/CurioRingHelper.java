package ddraig.net.entropica.util;

import ddraig.net.entropica.item.SpaceRingItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Cross-platform equipment locator and mutator for {@link SpaceRingItem} across:
 * <ul>
 *     <li>Curios API {@code "ring"} slots (NeoForge)</li>
 *     <li>Accessories API {@code "ring"} slots (Fabric)</li>
 *     <li>Trinkets API {@code "hand"/"offhand"/"ring"} slots (Fabric fallback)</li>
 *     <li>Vanilla Mainhand, Offhand, and Player Inventory slots</li>
 * </ul>
 */
public final class CurioRingHelper {

    public enum LocationType {
        CURIO_RING,
        ACCESSORIES_RING,
        TRINKETS_RING,
        OFF_HAND,
        PLAYER_INVENTORY
    }

    public record RingLocation(LocationType type, int slotIndex, String extraKey) {
        public static final StreamCodec<FriendlyByteBuf, RingLocation> STREAM_CODEC = StreamCodec.of(
                (buf, loc) -> {
                    buf.writeEnum(loc.type());
                    buf.writeVarInt(loc.slotIndex());
                    buf.writeUtf(loc.extraKey() == null ? "" : loc.extraKey());
                },
                buf -> new RingLocation(
                        buf.readEnum(LocationType.class),
                        buf.readVarInt(),
                        buf.readUtf()
                )
        );

        public boolean isWornAccessory() {
            return type == LocationType.CURIO_RING
                    || type == LocationType.ACCESSORIES_RING
                    || type == LocationType.TRINKETS_RING;
        }
    }

    private CurioRingHelper() {
    }

    public static RingLocation forHand(Player player, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND) {
            return new RingLocation(LocationType.OFF_HAND, 0, "");
        }
        return new RingLocation(LocationType.PLAYER_INVENTORY, player.getInventory().getSelectedSlot(), "");
    }

    public static RingLocation forInventorySlot(int invSlot) {
        return new RingLocation(LocationType.PLAYER_INVENTORY, invSlot, "");
    }

    /**
     * Collects all accessible {@link SpaceRingItem} tabs for the side switcher:
     * all worn Ring slots first (Ring 1, Ring 2), plus any Space Ring currently held
     * in mainhand or offhand (or the explicitly opened inventory slot).
     */
    public static List<RingLocation> findAccessibleRingTabs(Player player, RingLocation activeOrExplicit) {
        if (player == null) return List.of();
        List<RingLocation> result = new ArrayList<>();
        Set<ItemStack> seenStacks = Collections.newSetFromMap(new IdentityHashMap<>());

        // 1. Worn Curios / Accessories / Trinkets ring slots
        for (RingLocation worn : findWornSpaceRings(player)) {
            ItemStack st = getStackAt(player, worn);
            if (!st.isEmpty() && st.getItem() instanceof SpaceRingItem && seenStacks.add(st)) {
                result.add(worn);
            }
        }

        // 2. Mainhand held Space Ring
        int selected = player.getInventory().getSelectedSlot();
        ItemStack mainStack = player.getInventory().getItem(selected);
        if (!mainStack.isEmpty() && mainStack.getItem() instanceof SpaceRingItem && seenStacks.add(mainStack)) {
            result.add(new RingLocation(LocationType.PLAYER_INVENTORY, selected, ""));
        }

        // 3. Offhand held Space Ring
        ItemStack offStack = player.getOffhandItem();
        if (!offStack.isEmpty() && offStack.getItem() instanceof SpaceRingItem && seenStacks.add(offStack)) {
            result.add(new RingLocation(LocationType.OFF_HAND, 0, ""));
        }

        // 4. Explicitly opened inventory ring (e.g., right-clicked inside player inventory)
        if (activeOrExplicit != null) {
            ItemStack exp = getStackAt(player, activeOrExplicit);
            if (!exp.isEmpty() && exp.getItem() instanceof SpaceRingItem && seenStacks.add(exp)) {
                result.add(activeOrExplicit);
            }
        }

        return List.copyOf(result);
    }

    /**
     * Finds all {@link SpaceRingItem}s equipped in Curios, Accessories, or Trinkets ring slots.
     */
    public static List<RingLocation> findWornSpaceRings(Player player) {
        if (player == null) return List.of();
        List<RingLocation> found = new ArrayList<>();

        // 1. Curios API (NeoForge)
        try {
            Class<?> curiosApiClass = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getInvMethod = curiosApiClass.getMethod("getCuriosInventory", LivingEntity.class);
            Object optInv = getInvMethod.invoke(null, player);
            if (optInv instanceof Optional<?> opt && opt.isPresent()) {
                Object handler = opt.get();
                Method getStacksHandler = handler.getClass().getMethod("getStacksHandler", String.class);
                Object optRingHandler = getStacksHandler.invoke(handler, "ring");
                if (optRingHandler instanceof Optional<?> ringOpt && ringOpt.isPresent()) {
                    Object stacksHandler = ringOpt.get();
                    Method getStacks = stacksHandler.getClass().getMethod("getStacks");
                    Object dynStacks = getStacks.invoke(stacksHandler);
                    Method getSlots = dynStacks.getClass().getMethod("getSlots");
                    Method getStackInSlot = dynStacks.getClass().getMethod("getStackInSlot", int.class);
                    int slots = (int) getSlots.invoke(dynStacks);
                    for (int i = 0; i < slots; i++) {
                        Object stObj = getStackInSlot.invoke(dynStacks, i);
                        if (stObj instanceof ItemStack st && !st.isEmpty() && st.getItem() instanceof SpaceRingItem) {
                            found.add(new RingLocation(LocationType.CURIO_RING, i, "ring"));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 2. Accessories API (Fabric)
        try {
            Class<?> accCapClass = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
            Method getMethod = accCapClass.getMethod("get", LivingEntity.class);
            Object cap = getMethod.invoke(null, player);
            if (cap != null) {
                Method getContainers = cap.getClass().getMethod("getContainers");
                Object mapObj = getContainers.invoke(cap);
                if (mapObj instanceof Map<?, ?> containers) {
                    Object ringContainer = containers.get("ring");
                    if (ringContainer != null) {
                        Method getAccessories = ringContainer.getClass().getMethod("getAccessories");
                        Object accInv = getAccessories.invoke(ringContainer);
                        if (accInv instanceof Container container) {
                            for (int i = 0; i < container.getContainerSize(); i++) {
                                ItemStack st = container.getItem(i);
                                if (!st.isEmpty() && st.getItem() instanceof SpaceRingItem) {
                                    found.add(new RingLocation(LocationType.ACCESSORIES_RING, i, "ring"));
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 3. Trinkets API (Fabric fallback)
        try {
            Class<?> trinketsClass = Class.forName("dev.emi.trinkets.api.TrinketsApi");
            Method getComp = trinketsClass.getMethod("getTrinketComponent", LivingEntity.class);
            Object optComp = getComp.invoke(null, player);
            if (optComp instanceof Optional<?> opt && opt.isPresent()) {
                Object comp = opt.get();
                Method getInventory = comp.getClass().getMethod("getInventory");
                Object groupsObj = getInventory.invoke(comp);
                if (groupsObj instanceof Map<?, ?> groups) {
                    for (Map.Entry<?, ?> groupEntry : groups.entrySet()) {
                        String groupName = String.valueOf(groupEntry.getKey());
                        if (groupEntry.getValue() instanceof Map<?, ?> slotsMap) {
                            Object ringInv = slotsMap.get("ring");
                            if (ringInv instanceof Container container) {
                                for (int i = 0; i < container.getContainerSize(); i++) {
                                    ItemStack st = container.getItem(i);
                                    if (!st.isEmpty() && st.getItem() instanceof SpaceRingItem) {
                                        found.add(new RingLocation(LocationType.TRINKETS_RING, i, groupName + ":ring"));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        return found;
    }

    /**
     * Finds every {@link SpaceRingItem} worn or carried by the player (used for background Eidolic Furnace ticking).
     */
    public static List<RingLocation> findAllPlayerSpaceRings(Player player) {
        if (player == null) return List.of();
        List<RingLocation> all = new ArrayList<>(findWornSpaceRings(player));

        Inventory inv = player.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.getItem() instanceof SpaceRingItem) {
                all.add(new RingLocation(LocationType.PLAYER_INVENTORY, i, ""));
            }
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.getItem() instanceof SpaceRingItem) {
            all.add(new RingLocation(LocationType.OFF_HAND, 0, ""));
        }
        return all;
    }

    /**
     * Resolves a {@link RingLocation} from any {@link ItemStack} reference currently sitting in a player's
     * inventory, offhand, or curio/accessory ring slot (used when right-clicking a ring inside an open screen).
     */
    public static Optional<RingLocation> locateStackOnPlayer(Player player, ItemStack targetStack) {
        if (player == null || targetStack == null || targetStack.isEmpty()) return Optional.empty();

        for (RingLocation worn : findWornSpaceRings(player)) {
            ItemStack st = getStackAt(player, worn);
            if (st == targetStack) {
                return Optional.of(worn);
            }
        }
        if (player.getOffhandItem() == targetStack) {
            return Optional.of(new RingLocation(LocationType.OFF_HAND, 0, ""));
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (inv.getItem(i) == targetStack) {
                return Optional.of(new RingLocation(LocationType.PLAYER_INVENTORY, i, ""));
            }
        }
        // Value fallback if the container wrapped a copy
        for (RingLocation worn : findWornSpaceRings(player)) {
            ItemStack st = getStackAt(player, worn);
            if (ItemStack.isSameItemSameComponents(st, targetStack)) {
                return Optional.of(worn);
            }
        }
        if (ItemStack.isSameItemSameComponents(player.getOffhandItem(), targetStack)) {
            return Optional.of(new RingLocation(LocationType.OFF_HAND, 0, ""));
        }
        for (int i = 0; i < 36; i++) {
            if (ItemStack.isSameItemSameComponents(inv.getItem(i), targetStack)) {
                return Optional.of(new RingLocation(LocationType.PLAYER_INVENTORY, i, ""));
            }
        }
        return Optional.empty();
    }

    public static ItemStack getStackAt(Player player, RingLocation loc) {
        if (player == null || loc == null) return ItemStack.EMPTY;
        return switch (loc.type()) {
            case PLAYER_INVENTORY -> {
                int idx = loc.slotIndex();
                Inventory inv = player.getInventory();
                yield (idx >= 0 && idx < 36) ? inv.getItem(idx) : ItemStack.EMPTY;
            }
            case OFF_HAND -> player.getOffhandItem();
            case CURIO_RING -> getCurioStack(player, "ring", loc.slotIndex());
            case ACCESSORIES_RING -> getAccessoriesStack(player, "ring", loc.slotIndex());
            case TRINKETS_RING -> getTrinketsStack(player, loc.extraKey(), loc.slotIndex());
        };
    }

    public static boolean setStackAt(Player player, RingLocation loc, ItemStack updated) {
        if (player == null || loc == null) return false;
        return switch (loc.type()) {
            case PLAYER_INVENTORY -> {
                int idx = loc.slotIndex();
                Inventory inv = player.getInventory();
                if (idx >= 0 && idx < 36) {
                    inv.setItem(idx, updated);
                    inv.setChanged();
                    yield true;
                }
                yield false;
            }
            case OFF_HAND -> {
                player.setItemInHand(InteractionHand.OFF_HAND, updated);
                player.getInventory().setChanged();
                yield true;
            }
            case CURIO_RING -> setCurioStack(player, "ring", loc.slotIndex(), updated);
            case ACCESSORIES_RING -> setAccessoriesStack(player, "ring", loc.slotIndex(), updated);
            case TRINKETS_RING -> setTrinketsStack(player, loc.extraKey(), loc.slotIndex(), updated);
        };
    }

    private static ItemStack getCurioStack(Player player, String slotId, int index) {
        try {
            Class<?> curiosApiClass = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getInvMethod = curiosApiClass.getMethod("getCuriosInventory", LivingEntity.class);
            Object optInv = getInvMethod.invoke(null, player);
            if (optInv instanceof Optional<?> opt && opt.isPresent()) {
                Object handler = opt.get();
                Method getStacksHandler = handler.getClass().getMethod("getStacksHandler", String.class);
                Object optRingHandler = getStacksHandler.invoke(handler, slotId);
                if (optRingHandler instanceof Optional<?> ringOpt && ringOpt.isPresent()) {
                    Object stacksHandler = ringOpt.get();
                    Method getStacks = stacksHandler.getClass().getMethod("getStacks");
                    Object dynStacks = getStacks.invoke(stacksHandler);
                    Method getSlots = dynStacks.getClass().getMethod("getSlots");
                    Method getStackInSlot = dynStacks.getClass().getMethod("getStackInSlot", int.class);
                    int slots = (int) getSlots.invoke(dynStacks);
                    if (index >= 0 && index < slots) {
                        Object st = getStackInSlot.invoke(dynStacks, index);
                        if (st instanceof ItemStack stack) return stack;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static boolean setCurioStack(Player player, String slotId, int index, ItemStack updated) {
        try {
            Class<?> curiosApiClass = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getInvMethod = curiosApiClass.getMethod("getCuriosInventory", LivingEntity.class);
            Object optInv = getInvMethod.invoke(null, player);
            if (optInv instanceof Optional<?> opt && opt.isPresent()) {
                Object handler = opt.get();
                Method setEquippedCurio = handler.getClass().getMethod("setEquippedCurio", String.class, int.class, ItemStack.class);
                setEquippedCurio.invoke(handler, slotId, index, updated);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static ItemStack getAccessoriesStack(Player player, String slotId, int index) {
        try {
            Class<?> accCapClass = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
            Method getMethod = accCapClass.getMethod("get", LivingEntity.class);
            Object cap = getMethod.invoke(null, player);
            if (cap != null) {
                Method getContainers = cap.getClass().getMethod("getContainers");
                Object mapObj = getContainers.invoke(cap);
                if (mapObj instanceof Map<?, ?> containers) {
                    Object ringContainer = containers.get(slotId);
                    if (ringContainer != null) {
                        Method getAccessories = ringContainer.getClass().getMethod("getAccessories");
                        Object accInv = getAccessories.invoke(ringContainer);
                        if (accInv instanceof Container container && index >= 0 && index < container.getContainerSize()) {
                            return container.getItem(index);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static boolean setAccessoriesStack(Player player, String slotId, int index, ItemStack updated) {
        try {
            Class<?> accCapClass = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
            Method getMethod = accCapClass.getMethod("get", LivingEntity.class);
            Object cap = getMethod.invoke(null, player);
            if (cap != null) {
                Method getContainers = cap.getClass().getMethod("getContainers");
                Object mapObj = getContainers.invoke(cap);
                if (mapObj instanceof Map<?, ?> containers) {
                    Object ringContainer = containers.get(slotId);
                    if (ringContainer != null) {
                        Method getAccessories = ringContainer.getClass().getMethod("getAccessories");
                        Object accInv = getAccessories.invoke(ringContainer);
                        if (accInv instanceof Container container && index >= 0 && index < container.getContainerSize()) {
                            container.setItem(index, updated);
                            container.setChanged();
                            try {
                                Method markChanged = ringContainer.getClass().getMethod("markChanged");
                                markChanged.invoke(ringContainer);
                            } catch (Throwable ignored2) {
                            }
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static ItemStack getTrinketsStack(Player player, String groupAndSlot, int index) {
        try {
            String[] parts = groupAndSlot.split(":", 2);
            String group = parts.length == 2 ? parts[0] : "hand";
            String slot = parts.length == 2 ? parts[1] : "ring";
            Class<?> trinketsClass = Class.forName("dev.emi.trinkets.api.TrinketsApi");
            Method getComp = trinketsClass.getMethod("getTrinketComponent", LivingEntity.class);
            Object optComp = getComp.invoke(null, player);
            if (optComp instanceof Optional<?> opt && opt.isPresent()) {
                Object comp = opt.get();
                Method getInventory = comp.getClass().getMethod("getInventory");
                Object groupsObj = getInventory.invoke(comp);
                if (groupsObj instanceof Map<?, ?> groups && groups.get(group) instanceof Map<?, ?> slotsMap) {
                    if (slotsMap.get(slot) instanceof Container container && index >= 0 && index < container.getContainerSize()) {
                        return container.getItem(index);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static boolean setTrinketsStack(Player player, String groupAndSlot, int index, ItemStack updated) {
        try {
            String[] parts = groupAndSlot.split(":", 2);
            String group = parts.length == 2 ? parts[0] : "hand";
            String slot = parts.length == 2 ? parts[1] : "ring";
            Class<?> trinketsClass = Class.forName("dev.emi.trinkets.api.TrinketsApi");
            Method getComp = trinketsClass.getMethod("getTrinketComponent", LivingEntity.class);
            Object optComp = getComp.invoke(null, player);
            if (optComp instanceof Optional<?> opt && opt.isPresent()) {
                Object comp = opt.get();
                Method getInventory = comp.getClass().getMethod("getInventory");
                Object groupsObj = getInventory.invoke(comp);
                if (groupsObj instanceof Map<?, ?> groups && groups.get(group) instanceof Map<?, ?> slotsMap) {
                    if (slotsMap.get(slot) instanceof Container container && index >= 0 && index < container.getContainerSize()) {
                        container.setItem(index, updated);
                        container.setChanged();
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
