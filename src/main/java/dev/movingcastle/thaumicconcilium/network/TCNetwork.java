package dev.movingcastle.thaumicconcilium.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** All custom packets. */
public final class TCNetwork {
    private static final String VERSION = "1";

    private TCNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToClient(FireworkBurstPayload.TYPE, FireworkBurstPayload.STREAM_CODEC, FireworkBurstPayload::handle);
        registrar.playToClient(LightningArcPayload.TYPE, LightningArcPayload.STREAM_CODEC, LightningArcPayload::handle);
        registrar.playToClient(ArcFxPayload.TYPE, ArcFxPayload.STREAM_CODEC, ArcFxPayload::handle);
        registrar.playToServer(EtherealRangePayload.TYPE, EtherealRangePayload.STREAM_CODEC, EtherealRangePayload::handle);
        registrar.playToServer(MillSelectPayload.TYPE, MillSelectPayload.STREAM_CODEC, MillSelectPayload::handle);
        registrar.playToClient(LithographSyncPayload.TYPE, LithographSyncPayload.STREAM_CODEC, LithographSyncPayload::handle);
        registrar.playToClient(QuicksilverFlowPayload.TYPE, QuicksilverFlowPayload.STREAM_CODEC, QuicksilverFlowPayload::handle);
        registrar.playToClient(PartyStatusPayload.TYPE, PartyStatusPayload.STREAM_CODEC, PartyStatusPayload::handle);
        registrar.playToClient(LithographerZapPayload.TYPE, LithographerZapPayload.STREAM_CODEC, LithographerZapPayload::handle);
        registrar.playToClient(EnslavePayload.TYPE, EnslavePayload.STREAM_CODEC, EnslavePayload::handle);
        registrar.playToClient(CrimsonStatePayload.TYPE, CrimsonStatePayload.STREAM_CODEC, CrimsonStatePayload::handle);
        registrar.playToServer(PontifexTogglePayload.TYPE, PontifexTogglePayload.STREAM_CODEC, PontifexTogglePayload::handle);
        registrar.playToClient(BindingPayload.TYPE, BindingPayload.STREAM_CODEC, BindingPayload::handle);
        registrar.playToClient(DaggerFxPayload.TYPE, DaggerFxPayload.STREAM_CODEC, DaggerFxPayload::handle);
        registrar.playToServer(DaggerStabPayload.TYPE, DaggerStabPayload.STREAM_CODEC, DaggerStabPayload::handle);
        registrar.playToServer(BydloSwingPayload.TYPE, BydloSwingPayload.STREAM_CODEC, BydloSwingPayload::handle);
        registrar.playToClient(GuardFxPayload.TYPE, GuardFxPayload.STREAM_CODEC, GuardFxPayload::handle);
        registrar.playToClient(BashFxPayload.TYPE, BashFxPayload.STREAM_CODEC, BashFxPayload::handle);
        registrar.playToClient(AegisCoverPayload.TYPE, AegisCoverPayload.STREAM_CODEC, AegisCoverPayload::handle);
        registrar.playToClient(BloodBurstPayload.TYPE, BloodBurstPayload.STREAM_CODEC, BloodBurstPayload::handle);
        registrar.playToClient(TaintBurstPayload.TYPE, TaintBurstPayload.STREAM_CODEC, TaintBurstPayload::handle);
        registrar.playToClient(KnotCuePayload.TYPE, KnotCuePayload.STREAM_CODEC, KnotCuePayload::handle);
        registrar.playToClient(FaeWardPayload.TYPE, FaeWardPayload.STREAM_CODEC, FaeWardPayload::handle);
    }
}
