package dev.movingcastle.thaumicconcilium.network;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.client.BashFx;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server to the caster and every client tracking them: the Bash dash's four messages (design: docs/design/s5-bash-design.md,
 * "Look contract (S5b)"). One record, a {@code kind} byte and the fields that kind uses (the rest stay zero); sent on events,
 * never per tick. All ticks are server game time, positions world coordinates, directions horizontal unit vectors.
 * <ul>
 *   <li>{@link #START}: {@code flag} wide, {@code tick} start, {@code a} origin, {@code b} dir, {@code f1} planned distance, {@code n} dash ticks.</li>
 *   <li>{@link #SHOVE}: {@code targetId}, {@code tick}, {@code flag} atCone.</li>
 *   <li>{@link #END}: {@code tick}, {@code a} end position, {@code flag} stoppedEarly, {@code b} cone apex, {@code c} cone axis,
 *       {@code f1} half angle in degrees, {@code f2} reach.</li>
 *   <li>{@link #REFUSED}: {@code n} is the {@link Reason} ordinal (to the caster only).</li>
 * </ul>
 */
public record BashFxPayload(byte kind, int casterId, int targetId, long tick, boolean flag, Vec3 a, Vec3 b, Vec3 c,
                            float f1, float f2, int n) implements CustomPacketPayload {
    public static final byte START = 0;
    public static final byte SHOVE = 1;
    public static final byte END = 2;
    public static final byte REFUSED = 3;

    /** Why a cast key press was refused (the look's "cannot bash" cue). */
    public enum Reason {
        LETHAL_FALL, NOT_RAISED, ON_COOLDOWN, NOT_WORN
    }

    public static final Type<BashFxPayload> TYPE = new Type<>(ThaumicConcilium.id("bash_fx"));
    public static final StreamCodec<ByteBuf, BashFxPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeByte(p.kind);
                buf.writeInt(p.casterId);
                buf.writeInt(p.targetId);
                buf.writeLong(p.tick);
                buf.writeBoolean(p.flag);
                writeVec(buf, p.a);
                writeVec(buf, p.b);
                writeVec(buf, p.c);
                buf.writeFloat(p.f1);
                buf.writeFloat(p.f2);
                buf.writeInt(p.n);
            },
            buf -> new BashFxPayload(buf.readByte(), buf.readInt(), buf.readInt(), buf.readLong(), buf.readBoolean(),
                    readVec(buf), readVec(buf), readVec(buf), buf.readFloat(), buf.readFloat(), buf.readInt()));

    private static void writeVec(ByteBuf buf, Vec3 v) {
        buf.writeDouble(v.x);
        buf.writeDouble(v.y);
        buf.writeDouble(v.z);
    }

    private static Vec3 readVec(ByteBuf buf) {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static BashFxPayload start(int casterId, boolean wide, long startTick, Vec3 origin, Vec3 dir, float plannedDistance, int dashTicks) {
        return new BashFxPayload(START, casterId, 0, startTick, wide, origin, dir, Vec3.ZERO, plannedDistance, 0.0F, dashTicks);
    }

    public static BashFxPayload shove(int casterId, int targetId, long tick, boolean atCone) {
        return new BashFxPayload(SHOVE, casterId, targetId, tick, atCone, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, 0.0F, 0.0F, 0);
    }

    public static BashFxPayload end(int casterId, long tick, Vec3 endPos, boolean stoppedEarly, Vec3 coneApex, Vec3 coneAxis,
                                    float halfAngleDeg, float reach, boolean cancelled) {
        return new BashFxPayload(END, casterId, 0, tick, stoppedEarly, endPos, coneApex, coneAxis, halfAngleDeg, reach, cancelled ? 1 : 0);
    }

    public static BashFxPayload refused(int casterId, Reason reason) {
        return new BashFxPayload(REFUSED, casterId, 0, 0L, false, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, 0.0F, 0.0F, reason.ordinal());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BashFxPayload p, IPayloadContext context) {
        context.enqueueWork(() -> {
            switch (p.kind) {
                case START -> BashFx.bashStart(p.casterId, p.flag, p.tick, p.a, p.b, p.f1, p.n);
                case SHOVE -> BashFx.bashShove(p.casterId, p.targetId, p.tick, p.flag);
                case END -> BashFx.bashEnd(p.casterId, p.tick, p.a, p.flag, p.b, p.c, p.f1, p.f2, p.n == 1);
                case REFUSED -> BashFx.bashRefused(p.casterId, Reason.values()[Math.floorMod(p.n, Reason.values().length)]);
                default -> {
                }
            }
        });
    }
}
