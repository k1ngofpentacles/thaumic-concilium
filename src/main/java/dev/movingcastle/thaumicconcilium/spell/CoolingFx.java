package dev.movingcastle.thaumicconcilium.spell;

/**
 * Pure maths for the Cooling cast's look (the frost leaves the wand tip). Common code: no client classes here, so
 * the dedicated test server can load and check it.
 */
public final class CoolingFx {
    /** Ticks a shard takes to slide from the wand tip to its true position. */
    public static final int TIP_FADE_TICKS = 3;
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
     * How much of the tip offset still applies to a shot: 1 at age 0 (partial 0), falling linearly to 0 at
     * {@link #TIP_FADE_TICKS} ticks, 0 after.
     */
    public static float tipOffsetScale(int age, float partialTick) {
        float t = age + partialTick;
        if (t <= 0.0F) {
            return 1.0F;
        }
        if (t >= TIP_FADE_TICKS) {
            return 0.0F;
        }
        return 1.0F - t / TIP_FADE_TICKS;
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
