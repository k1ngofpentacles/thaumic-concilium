package dev.movingcastle.thaumicconcilium.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * What a client knows of the Aegis cover (docs/design/s5-bash-design.md, look contract items 5 and 6), per caster id, and every
 * number and curve of its look. No client class is named here. Times are game ticks (the level's game time plus the partial tick).
 *
 * <p>The picture: a shield bearer holding the line plants themself and holds the shield out; the protection is a boundary on the
 * ground that comrades stand inside. A blow taken for a comrade runs along a tether from them into the shield, and the whole
 * ward heats with what the next one will cost: amber at rest, the family's own hot gold, white-hot, then a warning red that is a
 * break in hue and cannot be taken for a brighter amber. Five quiet seconds and it cools back to amber.
 */
public final class AegisCoverState {
    // ---- the colour ramp, over heat 0..1
    /** Heat at which each stop sits; heat is log2(nextCost) / log2(HOT_COST), so the stops fall on k = 0-1, 3, 5 and 7 up. */
    public static final float[] RAMP_AT = {0.0F, 0.36F, 0.68F, 1.0F};
    /** Amber (the ward at rest), the ward's hot gold, white-hot, warning red. */
    public static final int[] RAMP = {GuardFxState.WARD_COLOR, GuardFxState.WARD_HOT, 0xFFF4E0, 0xFF2A30};
    /** The next hit's cost at which the ramp tops out (the 8th hit: 21 durability). */
    public static final int HOT_COST = 21;
    /** From this heat up the look is also drawn blended over the world, not only added: red added to a bright ground is pale. */
    public static final float BLEND_FROM = 0.60F;
    /** The share of the blended pass at full heat. */
    public static final float BLEND_MAX = 0.85F;
    /** The heat moves to its new value over these ticks after a tanked hit. */
    public static final float HEAT_TICKS = 6.0F;
    /** After the reset tick the heat cools to amber over these ticks. */
    public static final float COOL_TICKS = 20.0F;
    /** From this heat up the ward flickers ({@link #ALARM_PERIOD}). */
    public static final float ALARM_FROM = 0.80F;
    public static final float ALARM_PERIOD = 8.0F;
    // ---- the ground ring at the cover's radius
    public static final float GROUND_LIFT = 0.04F;
    public static final float GROUND_WALL = 0.24F;
    public static final float GROUND_WALL_ALPHA = 0.45F;
    public static final float GROUND_EDGE_ALPHA = 0.60F;
    public static final float GROUND_RUNE_HALF = 0.15F;
    /** One rune for about this many blocks of the ring. */
    public static final float GROUND_RUNE_EVERY = 2.4F;
    public static final float GROUND_SPIN = 0.15F;
    /** The edge line's half height: at rest, and what full heat adds. */
    public static final float EDGE_HALF = 0.018F;
    public static final float EDGE_HALF_HOT = 0.014F;
    public static final float BREATH_PERIOD = 48.0F;
    public static final float BREATH_SWING = 0.12F;
    // ---- the caster's heat ring (two lines just outside the Aegis band) and the covered ally's band
    public static final float CASTER_MARGIN = 0.63F;
    public static final float CASTER_LINES_AT = 0.24F;
    public static final float CASTER_ALPHA = 0.60F;
    public static final float ALLY_MARGIN = 0.38F;
    public static final float ALLY_WALL_HALF = 0.10F;
    public static final float ALLY_WALL_ALPHA = 0.22F;
    public static final float ALLY_EDGE_ALPHA = 0.55F;
    public static final float BAND_HEIGHT = GuardFxState.RING_HEIGHT;
    /** The viewer's own band is this much fainter (as the Aegis band's). */
    public static final float OWN_GAIN = 0.6F;
    // ---- a tanked hit
    public static final float FLASH_TICKS = 8.0F;
    public static final float FLASH_BOOST = 0.55F;
    public static final float FLASH_SWELL = 0.30F;
    public static final float FLASH_RUNE_HALF = 0.36F;
    /** The tether from the ally to the caster's shield: its life, how long the pulse takes to run it, its half width and rise. */
    public static final float TETHER_TICKS = 7.0F;
    public static final float TETHER_RUN_TICKS = 4.0F;
    public static final float TETHER_HALF = 0.07F;
    public static final float TETHER_RISE = 0.30F;
    public static final float TETHER_BASE_ALPHA = 0.30F;
    public static final float TETHER_PULSE = 0.22F;
    public static final int TETHER_SEGMENTS = 10;
    // ---- the up-time meter (S5b-11): how much of the ground ring and of the caster's lines is there. Amount is length, cost is colour.
    /** The ground ring is cut into dashes about this long (blocks); each shortens about its middle with the meter. */
    public static final float DASH_LENGTH = 1.25F;
    /** The caster's lines are cut into this many dashes. */
    public static final int CASTER_DASHES = 8;
    /** A dash never gets shorter than this share: the last of the meter still shows. */
    public static final float DASH_MIN = 0.05F;
    /** Below this share of the meter the ring and the lines blink: {@link #LOW_PERIOD} ticks, half of them at {@link #LOW_DIM}. */
    public static final float LOW_FROM = 0.15F;
    public static final float LOW_PERIOD = 4.0F;
    public static final float LOW_DIM = 0.25F;
    /** The refill rate while lowered, after the hold (the logic's number). */
    public static final float REFILL_PER_TICK = dev.movingcastle.thaumicconcilium.spell.AegisCover.REFILL_PER_TICK;
    /** A meter message that arrives before its cover keeps the record this many ticks. */
    public static final int METER_GRACE = 5;
    /** Covered allies are looked up this often while a cover is up (never while none is). */
    public static final int SCAN_EVERY = 5;

    private static final long NEVER = Long.MIN_VALUE / 2;

    /** One caster's cover. */
    public static final class Cover {
        public float radius;
        public long until = NEVER;
        public int k;
        public int nextCost = 1;
        public long resetTick = NEVER;
        public long tankAt = NEVER;
        public int allyId = -1;
        public float heatFrom;
        /** Ids of the covered allies, refreshed every {@link #SCAN_EVERY} ticks by the client class. */
        public int[] allies = new int[0];
        public long scannedAt = NEVER;
        // the meter as last sent (look contract item 7); none sent = shown full
        public boolean metered;
        public boolean raised;
        public float meter;
        public float max;
        public long meterAt = NEVER;
        public long refillTick = NEVER;
        public long meterSeenAt = NEVER;

        /** The share of the meter left at {@code t}, 0..1: falls 1 a tick while raised, holds until the refill tick, then rises. */
        public float left(double t) {
            if (!metered || max <= 0.0F) {
                return 1.0F;
            }
            double v = raised ? meter - Math.max(0.0, t - meterAt) : meter + REFILL_PER_TICK * Math.max(0.0, t - refillTick);
            return clamp01((float) (v / max));
        }

        public boolean active(double t) {
            return t < until;
        }

        /** The heat the count stands for. */
        public float target() {
            return k <= 0 ? 0.0F : heatOf(nextCost);
        }

        /** The heat shown at {@code t}: eased toward the count's after a tanked hit, cooling after the reset tick. */
        public float heat(double t) {
            if (k <= 0) {
                return 0.0F;
            }
            if (t >= resetTick) {
                return target() * (1.0F - smooth((float) ((t - resetTick) / COOL_TICKS)));
            }
            return heatFrom + (target() - heatFrom) * smooth((float) ((t - tankAt) / HEAT_TICKS));
        }

        /** 1 at a tanked hit, 0 from {@link #FLASH_TICKS} later. */
        public float flash(double t) {
            return fade(t - tankAt, FLASH_TICKS);
        }

        /** The tether's age in ticks, or -1 when none shows. */
        public float tetherAge(double t) {
            double age = t - tankAt;
            return age < 0.0 || age >= TETHER_TICKS ? -1.0F : (float) age;
        }

        boolean live(long now) {
            return now < until || now - tankAt <= FLASH_TICKS || now - meterSeenAt <= METER_GRACE;
        }
    }

    /** 0..1 for the cost of the next tanked hit: slow at first, then quick, as the cost itself. */
    public static float heatOf(int nextCost) {
        if (nextCost <= 1) {
            return 0.0F;
        }
        return clamp01((float) (Math.log(nextCost) / Math.log(HOT_COST)));
    }

    /** The ramp's colour (0xRRGGBB) at a heat. */
    public static int color(float heat) {
        float h = clamp01(heat);
        for (int i = 1; i < RAMP_AT.length; i++) {
            if (h <= RAMP_AT[i]) {
                float f = (h - RAMP_AT[i - 1]) / (RAMP_AT[i] - RAMP_AT[i - 1]);
                return mix(RAMP[i - 1], RAMP[i], f);
            }
        }
        return RAMP[RAMP.length - 1];
    }

    /** The share of the look drawn blended (not added) at a heat. */
    public static float blendShare(float heat) {
        return BLEND_MAX * smooth((heat - BLEND_FROM) / (1.0F - BLEND_FROM));
    }

    /** The flicker of a ward near its top: 1 below {@link #ALARM_FROM}, else 0.6 to 1 over {@link #ALARM_PERIOD} ticks. */
    public static float alarm(float heat, double t) {
        if (heat < ALARM_FROM) {
            return 1.0F;
        }
        return 0.8F + 0.2F * (float) Math.sin(Math.PI * 2.0 * t / ALARM_PERIOD);
    }

    public static float breath(double t) {
        return 1.0F - BREATH_SWING + BREATH_SWING * (float) Math.sin(Math.PI * 2.0 * t / BREATH_PERIOD);
    }

    /** The tether's alpha at {@code s} along it (0 the ally, 1 the shield) at an age: a faint line and a pulse running to the shield. */
    public static float tetherAlpha(float s, float age) {
        float life = 1.0F - clamp01((age - TETHER_RUN_TICKS) / (TETHER_TICKS - TETHER_RUN_TICKS));
        float head = age / TETHER_RUN_TICKS;
        float d = (s - head) / TETHER_PULSE;
        float pulse = head > 1.0F + TETHER_PULSE ? 0.0F : Math.max(0.0F, 1.0F - d * d);
        float ends = Math.min(1.0F, Math.min(s, 1.0F - s) * 8.0F + 0.25F);
        return Math.min(1.0F, (TETHER_BASE_ALPHA * life + pulse) * ends);
    }

    private static int mix(int a, int b, float f) {
        int r = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * f);
        int g = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * f);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * f);
        return r << 16 | g << 8 | bl;
    }

    private static float smooth(float v) {
        float x = clamp01(v);
        return x * x * (3.0F - 2.0F * x);
    }

    private static float fade(double age, float over) {
        return age < 0.0 ? 0.0F : clamp01(1.0F - (float) (age / over));
    }

    private static float clamp01(float v) {
        return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
    }

    private static final Map<Integer, Cover> COVERS = new HashMap<>();
    private static long lastPrune;

    private AegisCoverState() {
    }

    public static boolean isEmpty() {
        return COVERS.isEmpty();
    }

    public static Map<Integer, Cover> all() {
        return COVERS;
    }

    public static void clear() {
        COVERS.clear();
    }

    /** Message 5: the cover starts or ends. */
    public static void cover(int casterId, boolean active, float radius, long untilTick) {
        if (!active) {
            Cover c = COVERS.get(casterId);
            if (c != null) {
                c.until = NEVER;
            }
            return;
        }
        Cover c = COVERS.computeIfAbsent(casterId, id -> new Cover());
        c.radius = radius;
        c.until = untilTick;
    }

    /** Message 6: a tanked hit at game time {@code now}. Returns the cover (made if the start was missed, with no ring to show). */
    public static Cover tank(int casterId, int allyId, int k, int nextCost, long resetTick, long now) {
        Cover c = COVERS.computeIfAbsent(casterId, id -> new Cover());
        c.heatFrom = c.heat(now);
        c.k = k;
        c.nextCost = nextCost;
        c.resetTick = resetTick;
        c.tankAt = now;
        c.allyId = allyId;
        return c;
    }

    /** Message 7: the caster's meter as of {@code atTick}; {@code now} is the game time it arrived. */
    public static void meter(int casterId, boolean raised, float meter, float max, long atTick, long refillTick, long now) {
        Cover c = COVERS.computeIfAbsent(casterId, id -> new Cover());
        c.metered = true;
        c.raised = raised;
        c.meter = meter;
        c.max = max;
        c.meterAt = atTick;
        c.refillTick = refillTick;
        c.meterSeenAt = now;
    }

    /** The share of a dash that is drawn for a share of the meter left (1 = the dashes meet: an unbroken line). */
    public static float dash(float left) {
        return left >= 0.999F ? 1.0F : Math.max(DASH_MIN, left);
    }

    /** The blink of a meter nearly spent: 1 above {@link #LOW_FROM}, else full and dim by turns. */
    public static float low(float left, double t) {
        if (left >= LOW_FROM) {
            return 1.0F;
        }
        return t % LOW_PERIOD < LOW_PERIOD * 0.5 ? 1.0F : LOW_DIM;
    }

    /** Drops what has run out and zeroes a count that has cooled. Called from the render hook, at most once a game tick. */
    public static void prune(long now) {
        if (now == lastPrune || COVERS.isEmpty()) {
            return;
        }
        lastPrune = now;
        for (Iterator<Cover> it = COVERS.values().iterator(); it.hasNext(); ) {
            Cover c = it.next();
            if (c.k > 0 && now >= c.resetTick + (long) COOL_TICKS) {
                c.k = 0;
                c.nextCost = 1;
                c.heatFrom = 0.0F;
            }
            if (!c.live(now)) {
                it.remove();
            }
        }
    }
}
