package dev.movingcastle.thaumicconcilium.network;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.client.AegisCoverFx;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server to the caster and every client tracking them: Aegis cover's two look messages (design: docs/design/s5-bash-design.md,
 * "Look contract additions" 5 and 6). Sent on events, never per tick; ticks are server game time.
 * <ul>
 *   <li>{@link #COVER}: {@code casterId}, {@code active}, {@code radius}, {@code until} (the record starts or ends).</li>
 *   <li>{@link #TANK}: {@code casterId}, {@code allyId}, {@code k} (count after this hit), {@code nextCost} ({@code fib(k + 1)}),
 *       {@code resetTick} (the game tick the count would reset).</li>
 * </ul>
 */
public record AegisCoverPayload(byte kind, int casterId, int allyId, boolean active, float radius, long until, int k, int nextCost,
                                long resetTick, float meter, float max) implements CustomPacketPayload {
    public static final byte COVER = 0;
    public static final byte TANK = 1;
    /**
     * Look contract 7 {@code aegisMeter}: {@code active} = raised, {@code meter} the value at {@code until} (the game tick it was read),
     * {@code max} the meter's maximum, {@code resetTick} = refillTick (lower + 100; 0 while raised).
     */
    public static final byte METER = 2;

    public static final Type<AegisCoverPayload> TYPE = new Type<>(ThaumicConcilium.id("aegis_cover"));
    public static final StreamCodec<ByteBuf, AegisCoverPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeByte(p.kind);
                buf.writeInt(p.casterId);
                buf.writeInt(p.allyId);
                buf.writeBoolean(p.active);
                buf.writeFloat(p.radius);
                buf.writeLong(p.until);
                buf.writeInt(p.k);
                buf.writeInt(p.nextCost);
                buf.writeLong(p.resetTick);
                buf.writeFloat(p.meter);
                buf.writeFloat(p.max);
            },
            buf -> new AegisCoverPayload(buf.readByte(), buf.readInt(), buf.readInt(), buf.readBoolean(), buf.readFloat(),
                    buf.readLong(), buf.readInt(), buf.readInt(), buf.readLong(), buf.readFloat(), buf.readFloat()));

    public static AegisCoverPayload cover(int casterId, boolean active, float radius, long until) {
        return new AegisCoverPayload(COVER, casterId, 0, active, radius, until, 0, 0, 0, 0.0F, 0.0F);
    }

    public static AegisCoverPayload tank(int casterId, int allyId, int k, int nextCost, long resetTick) {
        return new AegisCoverPayload(TANK, casterId, allyId, false, 0.0F, 0L, k, nextCost, resetTick, 0.0F, 0.0F);
    }

    public static AegisCoverPayload meter(int casterId, boolean raised, float meter, float max, long atTick, long refillTick) {
        return new AegisCoverPayload(METER, casterId, 0, raised, 0.0F, atTick, 0, 0, refillTick, meter, max);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AegisCoverPayload p, IPayloadContext context) {
        context.enqueueWork(() -> {
            switch (p.kind) {
                case COVER -> AegisCoverFx.aegisCover(p.casterId, p.active, p.radius, p.until);
                case TANK -> AegisCoverFx.aegisTank(p.casterId, p.allyId, p.k, p.nextCost, p.resetTick);
                case METER -> AegisCoverFx.aegisMeter(p.casterId, p.active, p.meter, p.max, p.until, p.resetTick);
                default -> {
                }
            }
        });
    }
}
