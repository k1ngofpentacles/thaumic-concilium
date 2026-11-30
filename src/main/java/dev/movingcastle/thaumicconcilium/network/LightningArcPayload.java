package dev.movingcastle.thaumicconcilium.network;

import com.leclowndu93150.thaumaturge.client.effect.instance.BoltInstance;
import com.leclowndu93150.thaumaturge.client.effect.manager.BeamManager;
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

/** Port of the original's PacketFXLightning: a lightning arc between two points, drawn as the host's bolt. */
public record LightningArcPayload(Vec3 from, Vec3 to, int color, float width) implements CustomPacketPayload {
    public static final Type<LightningArcPayload> TYPE = new Type<>(ThaumicConcilium.id("lightning_arc"));

    /** The Samurai's zap colour (original 6711005). */
    public static final int SAMURAI_COLOR = 0x6666DD;
    /** Matches the Gadomancy claw bolt; the host's width unit is not TC4's. To be checked by harness. */
    public static final float SAMURAI_WIDTH = 0.08F;
    public static final double SAMURAI_RADIUS = 32.0;

    private static final StreamCodec<ByteBuf, Vec3> VEC3 = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vec3::x, ByteBufCodecs.DOUBLE, Vec3::y, ByteBufCodecs.DOUBLE, Vec3::z, Vec3::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, LightningArcPayload> STREAM_CODEC = StreamCodec.composite(
            VEC3, LightningArcPayload::from,
            VEC3, LightningArcPayload::to,
            ByteBufCodecs.INT, LightningArcPayload::color,
            ByteBufCodecs.FLOAT, LightningArcPayload::width,
            LightningArcPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Sends the arc to every player within {@code radius} of {@code from}. */
    public static void send(ServerLevel level, Vec3 from, Vec3 to, int color, float width, double radius) {
        PacketDistributor.sendToPlayersNear(level, null, from.x, from.y, from.z, radius, new LightningArcPayload(from, to, color, width));
    }

    public static void handle(LightningArcPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientSide.draw(payload));
    }

    /** Kept in a nested class so the dedicated server never loads client classes. */
    private static final class ClientSide {
        static void draw(LightningArcPayload p) {
            BeamManager.addBolt(new BoltInstance(p.from, p.to, p.color, p.width, null));
        }
    }
}
