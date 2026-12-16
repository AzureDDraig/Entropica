package ddraig.net.entropica.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ddraig.net.entropica.item.SpaceRingItem;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistent & network-synchronized state for {@link SpaceRingItem}.
 *
 * <p>Stores dynamic slot capacity ({@code 1..90}), dynamic oversized stack limit ({@code 64..8192}
 * for standard 64-stack items), optional Sealed owner binding, optional Eidolite Auto-Crafter and
 * Eidolite Materia Furnace upgrades, and count-1 template entries so oversized item counts never
 * trip vanilla's 1..99 {@link ItemStack#CODEC} cap.</p>
 */
public record SpaceRingState(
        long investedMfum,
        int slotCount,
        int stackLimitFor64,
        Optional<UUID> ownerUuid,
        String ownerName,
        boolean hasEidolicCrafter,
        boolean hasEidolicFurnace,
        List<StoredEntry> items,
        FurnaceState furnaceState
) {

    public static final int MIN_SLOTS = 1;
    public static final int MAX_SLOTS = 90;
    public static final int MIN_STACK_LIMIT_64 = 64;
    public static final int MAX_STACK_LIMIT_64 = 8192;

    public static final long MIN_MFUM_REF = 8L; // 1 Weak Raw Essence
    public static final long MAX_MFUM_REF = 345_600_000_000L; // 10,000 T10 Liminalia

    public static final SpaceRingState DEFAULT = fromInvestedMfum(10_000L, false, false);

    public record StoredEntry(int slot, ItemStack template, int count) {
        public StoredEntry {
            if (!template.isEmpty() && template.getCount() != 1) {
                template = template.copyWithCount(1);
            }
            count = Math.max(0, count);
        }

        public boolean isEmpty() {
            return template.isEmpty() || count <= 0;
        }

        public static final Codec<StoredEntry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("slot").forGetter(StoredEntry::slot),
                ItemStack.OPTIONAL_CODEC.fieldOf("template").forGetter(StoredEntry::template),
                Codec.INT.fieldOf("count").forGetter(StoredEntry::count)
        ).apply(inst, StoredEntry::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, StoredEntry> STREAM_CODEC = StreamCodec.of(
                (buf, entry) -> {
                    buf.writeVarInt(entry.slot());
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, entry.template());
                    buf.writeVarInt(entry.count());
                },
                buf -> {
                    int slot = buf.readVarInt();
                    ItemStack template = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                    int count = buf.readVarInt();
                    return new StoredEntry(slot, template, count);
                }
        );
    }

    public record FurnaceState(
            ItemStack inputTemplate,
            int inputCount,
            ItemStack outputTemplate,
            int outputCount,
            int smeltProgress,
            int maxSmeltTime,
            boolean active
    ) {
        public static final FurnaceState EMPTY = new FurnaceState(
                ItemStack.EMPTY, 0, ItemStack.EMPTY, 0, 0, 100, true
        );

        public FurnaceState {
            if (!inputTemplate.isEmpty() && inputTemplate.getCount() != 1) {
                inputTemplate = inputTemplate.copyWithCount(1);
            }
            if (inputTemplate.isEmpty() || inputCount <= 0) {
                inputTemplate = ItemStack.EMPTY;
                inputCount = 0;
            }
            if (!outputTemplate.isEmpty() && outputTemplate.getCount() != 1) {
                outputTemplate = outputTemplate.copyWithCount(1);
            }
            if (outputTemplate.isEmpty() || outputCount <= 0) {
                outputTemplate = ItemStack.EMPTY;
                outputCount = 0;
            }
            smeltProgress = Math.max(0, smeltProgress);
            maxSmeltTime = Math.max(20, maxSmeltTime);
        }

        public static final Codec<FurnaceState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ItemStack.OPTIONAL_CODEC.optionalFieldOf("in_item", ItemStack.EMPTY).forGetter(FurnaceState::inputTemplate),
                Codec.INT.optionalFieldOf("in_count", 0).forGetter(FurnaceState::inputCount),
                ItemStack.OPTIONAL_CODEC.optionalFieldOf("out_item", ItemStack.EMPTY).forGetter(FurnaceState::outputTemplate),
                Codec.INT.optionalFieldOf("out_count", 0).forGetter(FurnaceState::outputCount),
                Codec.INT.optionalFieldOf("progress", 0).forGetter(FurnaceState::smeltProgress),
                Codec.INT.optionalFieldOf("max_time", 100).forGetter(FurnaceState::maxSmeltTime),
                Codec.BOOL.optionalFieldOf("active", true).forGetter(FurnaceState::active)
        ).apply(inst, FurnaceState::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, FurnaceState> STREAM_CODEC = StreamCodec.of(
                (buf, fs) -> {
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, fs.inputTemplate());
                    buf.writeVarInt(fs.inputCount());
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, fs.outputTemplate());
                    buf.writeVarInt(fs.outputCount());
                    buf.writeVarInt(fs.smeltProgress());
                    buf.writeVarInt(fs.maxSmeltTime());
                    buf.writeBoolean(fs.active());
                },
                buf -> new FurnaceState(
                        ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                        buf.readVarInt(),
                        ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                        buf.readVarInt(),
                        buf.readVarInt(),
                        buf.readVarInt(),
                        buf.readBoolean()
                )
        );
    }

    public static final Codec<SpaceRingState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.LONG.optionalFieldOf("invested_mfum", 10_000L).forGetter(SpaceRingState::investedMfum),
            Codec.INT.optionalFieldOf("slot_count", 27).forGetter(SpaceRingState::slotCount),
            Codec.INT.optionalFieldOf("stack_limit_64", 256).forGetter(SpaceRingState::stackLimitFor64),
            UUIDUtil.CODEC.optionalFieldOf("owner_uuid").forGetter(SpaceRingState::ownerUuid),
            Codec.STRING.optionalFieldOf("owner_name", "").forGetter(SpaceRingState::ownerName),
            Codec.BOOL.optionalFieldOf("eidolic_crafter", false).forGetter(SpaceRingState::hasEidolicCrafter),
            Codec.BOOL.optionalFieldOf("eidolic_furnace", false).forGetter(SpaceRingState::hasEidolicFurnace),
            StoredEntry.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(SpaceRingState::items),
            FurnaceState.CODEC.optionalFieldOf("furnace", FurnaceState.EMPTY).forGetter(SpaceRingState::furnaceState)
    ).apply(inst, SpaceRingState::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpaceRingState> STREAM_CODEC = StreamCodec.of(
            (buf, state) -> {
                buf.writeVarLong(state.investedMfum());
                buf.writeVarInt(state.slotCount());
                buf.writeVarInt(state.stackLimitFor64());
                ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC).encode(buf, state.ownerUuid());
                buf.writeUtf(state.ownerName());
                buf.writeBoolean(state.hasEidolicCrafter());
                buf.writeBoolean(state.hasEidolicFurnace());
                buf.writeVarInt(state.items().size());
                for (StoredEntry e : state.items()) {
                    StoredEntry.STREAM_CODEC.encode(buf, e);
                }
                FurnaceState.STREAM_CODEC.encode(buf, state.furnaceState());
            },
            buf -> {
                long mfum = buf.readVarLong();
                int slots = buf.readVarInt();
                int limit = buf.readVarInt();
                Optional<UUID> owner = ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC).decode(buf);
                String ownerName = buf.readUtf();
                boolean crafter = buf.readBoolean();
                boolean furnace = buf.readBoolean();
                int itemSize = Math.clamp(buf.readVarInt(), 0, MAX_SLOTS);
                List<StoredEntry> list = new ArrayList<>(itemSize);
                for (int i = 0; i < itemSize; i++) {
                    StoredEntry decoded = StoredEntry.STREAM_CODEC.decode(buf);
                    if (!decoded.isEmpty()) {
                        list.add(decoded);
                    }
                }
                FurnaceState fs = FurnaceState.STREAM_CODEC.decode(buf);
                return new SpaceRingState(mfum, slots, limit, owner, ownerName, crafter, furnace, List.copyOf(list), fs);
            }
    );

    public SpaceRingState {
        investedMfum = Math.max(0L, investedMfum);
        slotCount = Math.clamp(slotCount, MIN_SLOTS, MAX_SLOTS);
        stackLimitFor64 = Math.clamp(stackLimitFor64, MIN_STACK_LIMIT_64, MAX_STACK_LIMIT_64);
        ownerName = ownerName == null ? "" : ownerName;
        furnaceState = furnaceState == null ? FurnaceState.EMPTY : furnaceState;

        if (items == null || items.isEmpty()) {
            items = List.of();
        } else {
            List<StoredEntry> cleaned = new ArrayList<>(items.size());
            for (StoredEntry e : items) {
                if (e != null && !e.isEmpty() && e.slot() >= 0 && e.slot() < MAX_SLOTS) {
                    cleaned.add(e);
                }
            }
            cleaned.sort(Comparator.comparingInt(StoredEntry::slot));
            items = List.copyOf(cleaned);
        }
    }

    public static double computeProgress(long totalMfum) {
        if (totalMfum <= MIN_MFUM_REF) return 0.0D;
        if (totalMfum >= MAX_MFUM_REF) return 1.0D;
        double minLog = Math.log10((double) MIN_MFUM_REF);
        double maxLog = Math.log10((double) MAX_MFUM_REF);
        double curLog = Math.log10((double) totalMfum);
        return Math.clamp((curLog - minLog) / (maxLog - minLog), 0.0D, 1.0D);
    }

    public static int computeSlotCount(long totalMfum) {
        double t = computeProgress(totalMfum);
        int computed = MIN_SLOTS + (int) Math.round((MAX_SLOTS - MIN_SLOTS) * t);
        return Math.clamp(computed, MIN_SLOTS, MAX_SLOTS);
    }

    public static int computeStackLimitFor64(long totalMfum) {
        double t = computeProgress(totalMfum);
        if (t <= 0.001D) return MIN_STACK_LIMIT_64;
        double raw = MIN_STACK_LIMIT_64 * Math.pow((double) MAX_STACK_LIMIT_64 / (double) MIN_STACK_LIMIT_64, t);
        int rounded = (int) (Math.round(raw / 16.0D) * 16L);
        return Math.clamp(rounded, MIN_STACK_LIMIT_64, MAX_STACK_LIMIT_64);
    }

    public static SpaceRingState fromInvestedMfum(long totalMfum, boolean crafter, boolean furnace) {
        long safeMfum = Math.max(MIN_MFUM_REF, totalMfum);
        return new SpaceRingState(
                safeMfum,
                computeSlotCount(safeMfum),
                computeStackLimitFor64(safeMfum),
                Optional.empty(),
                "",
                crafter,
                furnace,
                List.of(),
                FurnaceState.EMPTY
        );
    }

    /**
     * Returns a sanitized copy with all stored items stripped — used when syncing a Locked/Sealed
     * ring to a non-owner client so contents cannot be inspected over the network.
     */
    public SpaceRingState strippedForLockedClient() {
        return new SpaceRingState(
                this.investedMfum,
                this.slotCount,
                this.stackLimitFor64,
                this.ownerUuid,
                this.ownerName,
                this.hasEidolicCrafter,
                this.hasEidolicFurnace,
                List.of(),
                FurnaceState.EMPTY
        );
    }

    public SpaceRingState withAdditionalMateriaAndModules(long addedMfum, boolean addCrafter, boolean addFurnace) {
        long newTotal;
        try {
            newTotal = Math.addExact(this.investedMfum, Math.max(0L, addedMfum));
        } catch (ArithmeticException overflow) {
            newTotal = Long.MAX_VALUE / 2L;
        }
        int newSlots = Math.max(this.slotCount, computeSlotCount(newTotal));
        int newStackLimit = Math.max(this.stackLimitFor64, computeStackLimitFor64(newTotal));
        return new SpaceRingState(
                newTotal,
                newSlots,
                newStackLimit,
                this.ownerUuid,
                this.ownerName,
                this.hasEidolicCrafter || addCrafter,
                this.hasEidolicFurnace || addFurnace,
                this.items,
                this.furnaceState
        );
    }

    public SpaceRingState withOwner(UUID uuid, String name) {
        return new SpaceRingState(
                this.investedMfum,
                this.slotCount,
                this.stackLimitFor64,
                Optional.of(uuid),
                name == null ? "" : name,
                this.hasEidolicCrafter,
                this.hasEidolicFurnace,
                this.items,
                this.furnaceState
        );
    }

    public SpaceRingState withoutOwner() {
        if (this.ownerUuid.isEmpty() && this.ownerName.isEmpty()) return this;
        return new SpaceRingState(
                this.investedMfum,
                this.slotCount,
                this.stackLimitFor64,
                Optional.empty(),
                "",
                this.hasEidolicCrafter,
                this.hasEidolicFurnace,
                this.items,
                this.furnaceState
        );
    }

    public SpaceRingState withItems(List<StoredEntry> updatedItems) {
        return new SpaceRingState(
                this.investedMfum,
                this.slotCount,
                this.stackLimitFor64,
                this.ownerUuid,
                this.ownerName,
                this.hasEidolicCrafter,
                this.hasEidolicFurnace,
                updatedItems,
                this.furnaceState
        );
    }

    public SpaceRingState withFurnaceState(FurnaceState updatedFurnace) {
        return new SpaceRingState(
                this.investedMfum,
                this.slotCount,
                this.stackLimitFor64,
                this.ownerUuid,
                this.ownerName,
                this.hasEidolicCrafter,
                this.hasEidolicFurnace,
                this.items,
                updatedFurnace
        );
    }

    public static boolean canStoreItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        // Prevent nesting Space Rings inside Space Rings
        return !(stack.getItem() instanceof SpaceRingItem);
    }

    public int getMaxCountForItem(ItemStack stack) {
        if (!canStoreItem(stack)) return 0;
        int vanillaMax = stack.getMaxStackSize();
        if (vanillaMax <= 1) {
            return 1;
        }
        long scaled = Math.round((double) this.stackLimitFor64 * (double) vanillaMax / 64.0D);
        return (int) Math.clamp(scaled, vanillaMax, MAX_STACK_LIMIT_64);
    }

    public StoredEntry getEntryAt(int slotIndex) {
        for (StoredEntry e : this.items) {
            if (e.slot() == slotIndex) {
                return e;
            }
        }
        return new StoredEntry(slotIndex, ItemStack.EMPTY, 0);
    }

    public int getOccupiedSlotCount() {
        return this.items.size();
    }

    public long getTotalStoredItemCount() {
        long sum = 0L;
        for (StoredEntry e : this.items) {
            sum += e.count();
        }
        return sum;
    }

    public Map<Integer, StoredEntry> toMutableSlotMap() {
        Map<Integer, StoredEntry> map = new LinkedHashMap<>();
        for (StoredEntry e : this.items) {
            if (!e.isEmpty()) {
                map.put(e.slot(), e);
            }
        }
        return map;
    }

    public SpaceRingState fromSlotMap(Map<Integer, StoredEntry> map) {
        List<StoredEntry> list = new ArrayList<>(map.size());
        for (StoredEntry e : map.values()) {
            if (e != null && !e.isEmpty()) {
                list.add(e);
            }
        }
        return withItems(list);
    }

    /**
     * Inserts as much of {@code stackToInsert} (mutating its count downward) as fits into this ring's
     * unlocked slots {@code 0 .. slotCount - 1}, merging into matching stacks first.
     *
     * @return updated {@link SpaceRingState}
     */
    public SpaceRingState insertMutating(ItemStack stackToInsert) {
        if (stackToInsert.isEmpty() || !canStoreItem(stackToInsert)) {
            return this;
        }
        int limit = getMaxCountForItem(stackToInsert);
        if (limit <= 0) return this;

        Map<Integer, StoredEntry> map = toMutableSlotMap();

        // Pass 1: Merge into existing matching stacks within unlocked slots
        for (int s = 0; s < this.slotCount && !stackToInsert.isEmpty(); s++) {
            StoredEntry existing = map.get(s);
            if (existing != null && !existing.isEmpty()
                    && ItemStack.isSameItemSameComponents(existing.template(), stackToInsert)) {
                int space = limit - existing.count();
                if (space > 0) {
                    int add = Math.min(space, stackToInsert.getCount());
                    map.put(s, new StoredEntry(s, existing.template(), existing.count() + add));
                    stackToInsert.shrink(add);
                }
            }
        }

        // Pass 2: Place into empty unlocked slots
        for (int s = 0; s < this.slotCount && !stackToInsert.isEmpty(); s++) {
            StoredEntry existing = map.get(s);
            if (existing == null || existing.isEmpty()) {
                int add = Math.min(limit, stackToInsert.getCount());
                map.put(s, new StoredEntry(s, stackToInsert.copyWithCount(1), add));
                stackToInsert.shrink(add);
            }
        }

        return fromSlotMap(map);
    }

    /**
     * Sorts all stored entries compactly across {@code 0 .. slotCount - 1}, consolidating identical stacks
     * up to their oversized slot limit.
     */
    public SpaceRingState sortedAndCompacted() {
        if (this.items.isEmpty()) return this;
        List<StoredEntry> merged = new ArrayList<>();
        for (StoredEntry entry : this.items) {
            if (entry.isEmpty()) continue;
            int remaining = entry.count();
            int limit = getMaxCountForItem(entry.template());
            for (int i = 0; i < merged.size() && remaining > 0; i++) {
                StoredEntry m = merged.get(i);
                if (ItemStack.isSameItemSameComponents(m.template(), entry.template()) && m.count() < limit) {
                    int add = Math.min(limit - m.count(), remaining);
                    merged.set(i, new StoredEntry(0, m.template(), m.count() + add));
                    remaining -= add;
                }
            }
            while (remaining > 0) {
                int put = Math.min(limit, remaining);
                merged.add(new StoredEntry(0, entry.template(), put));
                remaining -= put;
            }
        }

        merged.sort((a, b) -> {
            String nameA = a.template().getHoverName().getString();
            String nameB = b.template().getHoverName().getString();
            int cmp = nameA.compareToIgnoreCase(nameB);
            if (cmp != 0) return cmp;
            return Integer.compare(b.count(), a.count());
        });

        List<StoredEntry> reassigned = new ArrayList<>(merged.size());
        for (int i = 0; i < merged.size() && i < MAX_SLOTS; i++) {
            StoredEntry m = merged.get(i);
            reassigned.add(new StoredEntry(i, m.template(), m.count()));
        }
        return withItems(reassigned);
    }
}
