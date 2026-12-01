package dev.movingcastle.thaumicconcilium.integration.castlelib;

import dev.movingcastle.castlelib.mobcast.CastMoveType;
import dev.movingcastle.castlelib.mobcast.CastRegistries;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Our move types in Castle Lib's {@code castlelib:cast_move_type} registry (casting mobs C1). Registered from the mod constructor. */
public final class CastleLibMobCast {
    private CastleLibMobCast() {
    }

    public static final DeferredRegister<CastMoveType<?>> MOVES =
            DeferredRegister.create(CastRegistries.MOVE_TYPE_KEY, ThaumicConcilium.MODID);

    public static final DeferredHolder<CastMoveType<?>, GuardMove.Type> GUARD = MOVES.register("guard", GuardMove.Type::new);
    public static final DeferredHolder<CastMoveType<?>, RiposteMove.Type> RIPOSTE = MOVES.register("riposte", RiposteMove.Type::new);
    public static final DeferredHolder<CastMoveType<?>, DrumMove.Type> DRUM = MOVES.register("drum", DrumMove.Type::new);

    public static void init(IEventBus modBus) {
        MOVES.register(modBus);
    }
}
