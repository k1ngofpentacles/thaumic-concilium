package dev.movingcastle.thaumicconcilium.network;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Port of the original's PacketFXLightning: a curved arc of lightning, {@code height} blocks above the higher end, with a sparkle at its end. */
public record ArcFxPayload(Vec3 from, Vec3 to, int color, float height, int life) implements CustomPacketPayload {
    public static final Type<ArcFxPayload> TYPE = new Type<>(ThaumicConcilium.id("arc_fx"));
    public static final double RADIUS = 32.0;

    /** One tick, as the original (it re-sent every tick). */
    public ArcFxPayload(Vec3 from, Vec3 to, int color, float height) {
        this(from, to, color, height, 1);
    }

    public ArcFxPayload {
        life = Math.max(1, life);
    }

    private static final StreamCodec<ByteBuf, Vec3> VEC3 = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vec3::x, ByteBufCodecs.DOUBLE, Vec3::y, ByteBufCodecs.DOUBLE, Vec3::z, Vec3::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, ArcFxPayload> STREAM_CODEC = StreamCodec.composite(
            VEC3, ArcFxPayload::from,
            VEC3, ArcFxPayload::to,
            ByteBufCodecs.INT, ArcFxPayload::color,
            ByteBufCodecs.FLOAT, ArcFxPayload::height,
            ByteBufCodecs.VAR_INT, ArcFxPayload::life,
            ArcFxPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Sends the arc to every player within 32 blocks of {@code from}. */
    public static void send(ServerLevel level, Vec3 from, Vec3 to, int color, float height) {
        send(level, from, to, color, height, 1);
    }

    /** As above, redrawn (freshly jittered) for {@code life} ticks. */
    public static void send(ServerLevel level, Vec3 from, Vec3 to, int color, float height, int life) {
        PacketDistributor.sendToPlayersNear(level, null, from.x, from.y, from.z, RADIUS, new ArcFxPayload(from, to, color, height, life));
    }

    public static void handle(ArcFxPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> dev.movingcastle.thaumicconcilium.client.ArcFx.add(payload));
    }
}
