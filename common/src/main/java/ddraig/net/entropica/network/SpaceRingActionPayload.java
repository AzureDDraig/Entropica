package ddraig.net.entropica.network;

import ddraig.net.entropica.Entropica;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * C2S interactive actions inside {@link ddraig.net.entropica.inventory.SpaceRingMenu}.
 */
public record SpaceRingActionPayload(
        int containerId,
        int actionType,
        int slotOrTabIndex,
        int mouseButton,
        boolean shiftDown,
        int extraParam
) implements CustomPacketPayload {

    public static final int ACTION_CLICK_VIRTUAL_SLOT = 0;
    public static final int ACTION_BREAK_SEAL = 1;
    public static final int ACTION_SWITCH_RING_TAB = 2;
    public static final int ACTION_SORT_STORAGE = 3;
    public static final int ACTION_QUICK_DEPOSIT = 4;
    public static final int ACTION_FURNACE_CLICK_SLOT = 5;
    public static final int ACTION_FURNACE_TOGGLE = 6;
    public static final int ACTION_EIDOLIC_CRAFT = 7;
    public static final int ACTION_CLEAR_CRAFT_GRID = 8;
    public static final int ACTION_DROP_VIRTUAL_SLOT = 9;
    public static final int ACTION_HOTBAR_SWAP_VIRTUAL_SLOT = 10;
    public static final int ACTION_SET_SUB_MODE = 11;
    public static final int ACTION_CLICK_CRAFT_SLOT = 12;

    public static final Type<SpaceRingActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "space_ring_action"));

    public static final StreamCodec<FriendlyByteBuf, SpaceRingActionPayload> STREAM_CODEC =
            CustomPacketPayload.codec(SpaceRingActionPayload::write, SpaceRingActionPayload::new);

    public SpaceRingActionPayload(FriendlyByteBuf buf) {
        this(
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readVarInt()
        );
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.containerId);
        buf.writeVarInt(this.actionType);
        buf.writeVarInt(this.slotOrTabIndex);
        buf.writeVarInt(this.mouseButton);
        buf.writeBoolean(this.shiftDown);
        buf.writeVarInt(this.extraParam);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
