package dev.movingcastle.thaumicconcilium.client;

/**
 * Client hooks of Aegis cover (look contract additions 5 and 6, docs/design/s5-bash-design.md). The lane's builder wrote the
 * call sites ({@code AegisCoverPayload.handle}); the bodies are the look worker's: the look is {@link AegisCoverLook}, its numbers {@link AegisCoverState}.
 * Never per tick: both are called once per server message. {@code AegisCover.costOf(k)} (common, pure) gives any curve label.
 */
public final class AegisCoverFx {
    private AegisCoverFx() {
    }

    /** The caster's cover record starts ({@code active}, until the game tick {@code untilTick}, around the caster within {@code radius}) or ends. */
    public static void aegisCover(int casterId, boolean active, float radius, long untilTick) {
        AegisCoverLook.cover(casterId, active, radius, untilTick);
        if (active) {
            ShieldSounds.at(casterId, ShieldSounds.COVER_ON);
        }
    }

    /** One hit tanked for {@code allyId}: {@code k} the count after it, {@code nextCost} the shield wear of the next, {@code resetTick} when the count would reset. */
    public static void aegisTank(int casterId, int allyId, int k, int nextCost, long resetTick) {
        AegisCoverLook.tank(casterId, allyId, k, nextCost, resetTick);
        ShieldSounds.at(allyId, ShieldSounds.TANK);
        ShieldSounds.at(allyId, ShieldSounds.TANK_RING);
    }

    /**
     * Look contract 7: the caster's up-time meter, sent on cast, raise and lower while armed. {@code meter} is the value at
     * {@code atTick}; while raised it falls 1 per tick; while lowered it holds until {@code refillTick}, then rises 0.5 per tick to {@code max}.
     */
    public static void aegisMeter(int casterId, boolean raised, float meter, float max, long atTick, long refillTick) {
        AegisCoverLook.meter(casterId, raised, meter, max, atTick, refillTick);
    }
}
