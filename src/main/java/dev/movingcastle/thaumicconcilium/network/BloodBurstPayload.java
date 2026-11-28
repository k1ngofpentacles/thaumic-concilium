package dev.movingcastle.thaumicconcilium.network;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server to players within 32 blocks of a bursting Overanimated (original {@code PacketFXBloodsplosion}): fifty blood particles at the spot. */
public record BloodBurstPayload(double x, double y, double z) implements CustomPacketPayload {
    public static final Type<BloodBurstPayload> TYPE = new Type<>(ThaumicConcilium.id("blood_burst"));
    public static final StreamCodec<ByteBuf, BloodBurstPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, BloodBurstPayload::x,
            ByteBufCodecs.DOUBLE, BloodBurstPayload::y,
            ByteBufCodecs.DOUBLE, BloodBurstPayload::z,
            BloodBurstPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BloodBurstPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> dev.movingcastle.thaumicconcilium.client.BloodBurst.spawn(payload.x(), payload.y(), payload.z()));
    }
}
