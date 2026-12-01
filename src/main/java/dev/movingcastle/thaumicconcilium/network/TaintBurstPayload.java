package dev.movingcastle.thaumicconcilium.network;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server to players within 32 blocks of a taintsplosion (original {@code PacketFXTaintsplosion}): fifty tainted slime particles at the spot. */
public record TaintBurstPayload(double x, double y, double z) implements CustomPacketPayload {
    public static final Type<TaintBurstPayload> TYPE = new Type<>(ThaumicConcilium.id("taint_burst"));
    public static final StreamCodec<ByteBuf, TaintBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, TaintBurstPayload::x,
            ByteBufCodecs.DOUBLE, TaintBurstPayload::y,
            ByteBufCodecs.DOUBLE, TaintBurstPayload::z,
            TaintBurstPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TaintBurstPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> dev.movingcastle.thaumicconcilium.client.TaintBurst.spawn(payload.x(), payload.y(), payload.z()));
    }
}
