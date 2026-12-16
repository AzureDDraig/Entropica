package ddraig.net.entropica.network;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.component.SpaceRingState;
import ddraig.net.entropica.util.CurioRingHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * S2C synchronization of the open {@link ddraig.net.entropica.inventory.SpaceRingMenu}'s
 * oversized virtual storage, Seal lock state, available worn/held ring tabs, and Eidolic Crafter grid & preview.
 */
public record SpaceRingSyncPayload(
        int containerId,
        int activeTabIndex,
        List<CurioRingHelper.RingLocation> tabs,
        boolean lockedView,
        int sealedLevel,
        SpaceRingState ringState,
        List<ItemStack> craftGridItems,
        ItemStack craftResultPreview
) implements CustomPacketPayload {

    public static final Type<SpaceRingSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "space_ring_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpaceRingSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.containerId());
                buf.writeVarInt(payload.activeTabIndex());
                buf.writeVarInt(payload.tabs().size());
                for (CurioRingHelper.RingLocation loc : payload.tabs()) {
                    CurioRingHelper.RingLocation.STREAM_CODEC.encode(buf, loc);
                }
                buf.writeBoolean(payload.lockedView());
                buf.writeVarInt(payload.sealedLevel());
                SpaceRingState toEncode = payload.lockedView()
                        ? payload.ringState().strippedForLockedClient()
                        : payload.ringState();
                SpaceRingState.STREAM_CODEC.encode(buf, toEncode);

                List<ItemStack> grid = payload.craftGridItems();
                for (int i = 0; i < 9; i++) {
                    ItemStack st = (!payload.lockedView() && grid != null && i < grid.size())
                            ? grid.get(i)
                            : ItemStack.EMPTY;
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, st);
                }
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, payload.lockedView() ? ItemStack.EMPTY : payload.craftResultPreview());
            },
            buf -> {
                int cid = buf.readVarInt();
                int activeTab = buf.readVarInt();
                int tabCount = Math.clamp(buf.readVarInt(), 0, 8);
                List<CurioRingHelper.RingLocation> tabs = new ArrayList<>(tabCount);
                for (int i = 0; i < tabCount; i++) {
                    tabs.add(CurioRingHelper.RingLocation.STREAM_CODEC.decode(buf));
                }
                boolean locked = buf.readBoolean();
                int sealedLevel = buf.readVarInt();
                SpaceRingState state = SpaceRingState.STREAM_CODEC.decode(buf);
                List<ItemStack> craftGrid = new ArrayList<>(9);
                for (int i = 0; i < 9; i++) {
                    craftGrid.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
                }
                ItemStack preview = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                return new SpaceRingSyncPayload(cid, activeTab, List.copyOf(tabs), locked, sealedLevel, state, List.copyOf(craftGrid), preview);
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
