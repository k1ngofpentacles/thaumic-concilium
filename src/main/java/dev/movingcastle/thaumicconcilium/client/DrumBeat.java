package dev.movingcastle.thaumicconcilium.client;

/**
 * The drum's beat, as pure math (no rendering calls, so it can be unit-tested). One clock for both views: the beat is
 * {@link #DRUM_BEAT_TICKS} ticks long, matching the server's note, and the hand lands on the skin at
 * {@link #DRUM_CONTACT_TICK}. First person ({@link FirstPersonHands}) keeps its own curve; the third-person pose
 * ({@link DrumPose}) reads the rows and curves here.
 *
 * <p>Rows are written for hold arm = left, strike arm = right (degrees). When the hold arm is the right one, yRot and zRot
 * are mirrored. Spec: {@code docs/consults/concilium-lq3-drum-pose-look.md}. PROVISIONAL(lq-3 tuning): every number is
 * computed from the model geometry, not seen; the render harness {@code "tables"} key can write {@link #ROWS} and
 * {@link #TUNING}.
 *
 * <p>r3 tuning (lq-3, grounded in {@code docs/scouting/real-world-hand-drums.md}): the stroke comes from the elbow and
 * forearm with the hand raised well above the skin first (bodhran tipper, lunga stick), so HOVER lifts the hand to chin
 * height (a 57 degree arc, from 22) where it shows from the front and from behind; the carrying forearm holds the drum
 * between elbow and wrist (tabor), a little higher (HOLD -40) toward the striking hand.
 *
 * <p>r4 (the user: at the hip, not in front): the talking drum is held under the arm against the side, horizontal, the
 * elbow pressing its waist (Horniman HC.2014.33.1); the striking arm hangs loosely and strokes come from the elbow, toward
 * and away from the skin (Tufts lunga page); both in {@code docs/scouting/real-world-hand-drums.md}. HOLD hangs the arm by
 * the side, a little out; the drum lies from the hip forward and inward, its front head near the belly's left side
 * (display rotation z 49, x 24); HIT crosses the right hand to that end at belt height (yRot -55, xRot -42); HOVER lifts
 * it to the upper chest, below the face (about a 38 degree arc; r3's 57 would reach the face). The djembe strap carry
 * (head at hip or stomach height, instruments-du-monde) backs the hip height. Fact check against frames: lane notes r4.
 *
 * <p>r6 (the user: the hand starts near drum level, a smaller stroke; the fist must land on the skin): HOVER drops to
 * just above the skin (xRot -56, yRot -52), a short stroke from the elbow as in the real-world sources. Mobs hold the drum in
 * the right hand with a different body, so their fist fell short; {@link #MOB} turns their strike 20 degrees further in and
 * the drum 10 degrees toward it. HIT drops 4 degrees lower (xRot -46/-48) so the fist meets the skin point
 * ({@code tools/pose-check/realworld.py}, rule hit-lands-on-skin). Checked from the front and from above at the hit frame:
 * lane notes r6.
 *
 * <p>r7 (the user on r6: "bring it up a little"; a strike low at the hip read wrong): the drum rides at the stomach, across
 * the body (display rotation [40, 0, 65], translation [0, 1, 5]; HOLD yRot 15, zRot -14), and the striking fist never drops
 * below 4 px above the belt (rule strike-above-belt in docs/scouting/real-world-hand-drums.md). HOVER and HIT follow the
 * skin up. Every checkable rule of tools/pose-check/realworld.py matches: lane notes r7.
 */
public final class DrumBeat {
    /** The drum's beat length in ticks, and the tick of the beat on which the hand first lands on the skin. */
    public static final int DRUM_BEAT_TICKS = 8;
    public static final int DRUM_CONTACT_TICK = 2;

    public static final int HOLD = 0;
    public static final int HOVER = 1;
    public static final int HIT_EVEN = 2;
    public static final int HIT_ODD = 3;

    /** Rows of {xRot, yRot, zRot} in degrees: HOLD (left arm), HOVER, HIT on even beats, HIT on odd beats (right arm). */
    public static final float[][] ROWS = {
            {-6.0F, 15.0F, -14.0F},
            {-72.0F, -64.0F, 4.0F},
            {-58.0F, -66.0F, 0.0F},
            {-60.0F, -61.0F, 0.0F},
    };

    /** {hold arm's squeeze (xRot degrees at full squeeze), head nod (degrees at full squeeze), lift before the next drop (degrees)}. */
    public static final float[] TUNING = {5.0F, 3.0F, 6.0F};

    /**
     * Mob-only offsets in degrees, written for hold = left (mirrored like the rows): {strike xRot, strike yRot, hold xRot,
     * hold yRot, hold zRot}. Mobs hold the drum in the main (right) hand and their fist fell short of it (lq-3 r5). r7: all zero;
     * with the drum raised and laid across, the mob's fist lands on the skin unaided (candidates sheet, lane notes r7).
     */
    public static final float[] MOB = {0.0F, 0.0F, 0.0F, 0.0F, 0.0F};

    /** The hit lasts from the contact tick to this tick; the lift off the skin ends at {@link #LIFT_END}. */
    private static final float HIT_END = 2.5F;
    private static final float LIFT_END = 6.0F;
    private static final float SQUEEZE_END = 5.5F;

    private DrumBeat() {
    }

    /** True on the use tick on which the striking hand lands on the skin (read-only; for test harnesses). */
    public static boolean drumContactAt(int useTicks) {
        return useTicks >= 0 && useTicks % DRUM_BEAT_TICKS == DRUM_CONTACT_TICK;
    }

    /** The beat phase p in [0, 8) for the clock t (use ticks plus partial tick, or the entity's age for a mob). */
    public static float phase(float t) {
        float p = t % DRUM_BEAT_TICKS;
        return p < 0.0F ? p + DRUM_BEAT_TICKS : p;
    }

    /** Whether this is an odd beat (the nearer-the-rim slap), the same test as first person. */
    public static boolean oddBeat(float t) {
        return ((int) Math.floor(t / DRUM_BEAT_TICKS) & 1) == 1;
    }

    /** How far the striking hand is from HOVER (0) to HIT (1) at phase p, before the lift. */
    public static float strikeWeight(float p) {
        if (p < DRUM_CONTACT_TICK) {
            float u = p / DRUM_CONTACT_TICK;
            return u * u;
        }
        if (p <= HIT_END) {
            return 1.0F;
        }
        if (p < LIFT_END) {
            float u = (p - HIT_END) / (LIFT_END - HIT_END);
            return (1.0F - u) * (1.0F - u);
        }
        return 0.0F;
    }

    /** Extra xRot in degrees while the hand hovers before the next drop: zero at p = 6 and p = 8, a small bump between. */
    public static float lift(float p) {
        if (p < LIFT_END) {
            return 0.0F;
        }
        return -TUNING[2] * (float) Math.sin(Math.PI * (p - LIFT_END) / (DRUM_BEAT_TICKS - LIFT_END));
    }

    /** The hold arm's squeeze s in [0, 1]: rises over p = 2 to 2.5, falls linearly back to 0 by p = 5.5. */
    public static float squeeze(float p) {
        if (p < DRUM_CONTACT_TICK || p >= SQUEEZE_END) {
            return 0.0F;
        }
        if (p < HIT_END) {
            return (p - DRUM_CONTACT_TICK) / (HIT_END - DRUM_CONTACT_TICK);
        }
        return 1.0F - (p - HIT_END) / (SQUEEZE_END - HIT_END);
    }

    /** The head's extra pitch in radians for the clock t. */
    public static float nod(float t) {
        return (float) Math.toRadians(TUNING[1]) * squeeze(phase(t));
    }

    /**
     * The hold arm's angles in radians, {xRot, yRot, zRot}. {@code squeezing} false gives the resting HOLD row.
     *
     * @param m 1 when the hold arm is the left one (the rows as written), -1 for the right one (yRot and zRot flip)
     */
    public static void hold(float t, boolean squeezing, float m, float[] out) {
        float[] row = ROWS[HOLD];
        float s = squeezing ? squeeze(phase(t)) : 0.0F;
        out[0] = (float) Math.toRadians(row[0] + TUNING[0] * s);
        out[1] = (float) Math.toRadians(row[1] * m);
        out[2] = (float) Math.toRadians(row[2] * m);
    }

    /**
     * The striking arm's angles in radians, {xRot, yRot, zRot}, for the clock t. During the first beat's drop (t below the
     * contact tick) the arm comes from {@code vanilla} (the angles the game gave it) instead of from a hover it never
     * reached, with the same weight.
     *
     * @param m 1 when the hold arm is the left one, -1 for the right one
     * @param vanilla the arm's angles before the pose, radians
     */
    public static void strike(float t, float m, float[] vanilla, float[] out) {
        float p = phase(t);
        float w = strikeWeight(p);
        float[] hit = ROWS[oddBeat(t) ? HIT_ODD : HIT_EVEN];
        float[] from = ROWS[HOVER];
        float lift = lift(p);
        for (int i = 0; i < 3; i++) {
            float mm = i == 0 ? 1.0F : m;
            float h = hit[i] * mm;
            float base = from[i] * mm + (i == 0 ? lift : 0.0F);
            float deg = base + (h - base) * w;
            float rad = (float) Math.toRadians(deg);
            if (t >= 0.0F && t < DRUM_CONTACT_TICK && vanilla != null) {
                float v = vanilla[i];
                float hr = (float) Math.toRadians(h);
                rad = v + (hr - v) * w;
            }
            out[i] = rad;
        }
    }
}
