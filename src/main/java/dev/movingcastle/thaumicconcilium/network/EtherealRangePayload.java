package dev.movingcastle.thaumicconcilium.network;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.spell.ChannelEvents;
import dev.movingcastle.thaumicconcilium.spell.SpellTrees;
import dev.movingcastle.thaumicconcilium.spell.effect.EtherealManipulatorEffect;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Mouse-wheel steps while channelling the Ethereal Manipulator, moving the held object nearer or further. */
public record EtherealRangePayload(int steps) implements CustomPacketPayload {
    public static final Type<EtherealRangePayload> TYPE = new Type<>(ThaumicConcilium.id("ethereal_range"));
    public static final StreamCodec<ByteBuf, EtherealRangePayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(EtherealRangePayload::new, EtherealRangePayload::steps);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(EtherealRangePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                apply(player, payload.steps());
            }
        });
    }

    /** Acts only while the player channels a spell holding the Ethereal Manipulator part (the test the client sends on). */
    public static void apply(ServerPlayer player, int steps) {
        if (player.isUsingItem() && SpellTrees.contains(ChannelEvents.channelledSpell(player.getUseItem()),
                SpellTrees.part("ethereal_manipulator"))) {
            EtherealManipulatorEffect.adjustRange(player, Math.max(-8, Math.min(8, steps)));
        }
    }
}
