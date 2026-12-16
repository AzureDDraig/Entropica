package ddraig.net.entropica.network;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.util.CurioRingHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/**
 * C2S request to open a worn or inventory {@link ddraig.net.entropica.item.SpaceRingItem}.
 * If {@code targetLocation} is empty, opens the first worn Space Ring (or held fallback).
 */
public record OpenSpaceRingPayload(
        Optional<CurioRingHelper.RingLocation> targetLocation
) implements CustomPacketPayload {

    public static final Type<OpenSpaceRingPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "open_space_ring"));

    public static final StreamCodec<FriendlyByteBuf, OpenSpaceRingPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.targetLocation().isPresent());
                payload.targetLocation().ifPresent(loc -> CurioRingHelper.RingLocation.STREAM_CODEC.encode(buf, loc));
            },
            buf -> {
                boolean hasTarget = buf.readBoolean();
                Optional<CurioRingHelper.RingLocation> loc = hasTarget
                        ? Optional.of(CurioRingHelper.RingLocation.STREAM_CODEC.decode(buf))
                        : Optional.empty();
                return new OpenSpaceRingPayload(loc);
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
