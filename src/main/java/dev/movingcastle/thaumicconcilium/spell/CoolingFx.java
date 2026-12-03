package dev.movingcastle.thaumicconcilium.spell;

/**
 * Pure maths for the Cooling cast's look (the frost leaves the wand tip). Common code: no client classes here, so
 * the dedicated test server can load and check it.
 */
public final class CoolingFx {
    /** Blocks a shot flies before it is drawn at its true position instead of at the wand tip (one tick at the default speed). */
    public static final double TIP_FADE_DISTANCE = 1.5;
    /** Safety: a shot that never moves stops being shifted toward the tip after this many ticks (half a second). */
    public static final int TIP_HOLD_TICKS = 10;
    /** A spray stays alive this many ticks after the last shard. */
    public static final int SPRAY_TICKS = 20;
    /** The wisp after letting go lasts this many ticks (half a second). */
    public static final int WISP_TICKS = 10;
    /** Mist particles per tick while spraying (min, then extra chance one in two). */
    public static final int SPRAY_PARTICLES_MIN = 1;
    public static final int SPRAY_PARTICLES_MAX = 2;
    /** Speed of the spray mist's drift. */
    public static final double SPRAY_DRIFT = 0.01;
    /** One wisp particle every this many ticks. */
    public static final int WISP_EVERY = 2;
    /** Rising speed of a wisp particle. */
    public static final double WISP_RISE = 0.02;
    /** Frost puff where a shard lands: count and outward speed. */
    public static final int PUFF_COUNT = 6;
    public static final double PUFF_SPEED = 0.05;
    /** Vapour trail particles per tick behind a shard. */
    public static final int TRAIL_PARTICLES = 2;

    public enum MistPhase { SPRAY, WISP, DONE }

    private CoolingFx() {
    }

    /**
     * How much of the tip offset still applies to a shot: 1 while it has not moved from where it joined the client
     * level, falling linearly to 0 once it has flown {@link #TIP_FADE_DISTANCE} blocks. A shot older than
     * {@link #TIP_HOLD_TICKS} ticks is not shifted at all.
     */
    public static float tipOffsetScale(double travelled, int age) {
        if (age >= TIP_HOLD_TICKS) {
            return 0.0F;
        }
        double s = 1.0 - travelled / TIP_FADE_DISTANCE;
        return (float) Math.max(0.0, Math.min(1.0, s));
    }

    /**
     * Which mist a caster shows: SPRAY while channelling and a shard left within {@link #SPRAY_TICKS}; else WISP while
     * {@code sinceStop} (ticks from the first tick the owner was seen not spraying) is under {@link #WISP_TICKS}; else DONE.
     */
    public static MistPhase mistPhase(boolean channelling, int sinceShard, int sinceStop) {
        if (channelling && sinceShard < SPRAY_TICKS) {
            return MistPhase.SPRAY;
        }
        if (sinceStop < WISP_TICKS) {
            return MistPhase.WISP;
        }
        return MistPhase.DONE;
    }
}
