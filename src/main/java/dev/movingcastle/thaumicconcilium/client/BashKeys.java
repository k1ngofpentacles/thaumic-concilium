package dev.movingcastle.thaumicconcilium.client;

/**
 * Every key and curve of the Bash look (docs/design/s5-bash-design.md, "Look contract"): the shield's keyed frames for the
 * dash and the thrust, the drop into the stays-down and the return, and the curves of the wave, the face flash and the
 * "cannot bash" cue. No client class is named here, so the numbers can be stepped in a test; {@link BashFx} poses and draws
 * from it, {@link BashWave} draws the wave.
 *
 * <p>The shield is not left to the hand while a bash shows: the cast ends its use at the thrust (the hand's own copy turns
 * edge-on at the side), and a shield held by a straight arm cannot face forward. So the look draws it itself. A key is an
 * offset from the <b>guard frame</b>, the frame vanilla's block guard holds the shield in (computed live from the model and
 * the shield's blocking display, so the dash starts without a jump): a move in pixels (out = toward the shield arm's side,
 * up, forward; first person: the same in view space, in blocks) and a turn of the shield about its plate's centre (radians).
 * The off arm is aimed at the shield's grip. After the thrust the keyed frame gives way to the live hand-attached one
 * ({@link Pose#live}), lowered a little further while the shield is forced down ({@link Pose#sink}).
 *
 * <p>Times are game ticks with the partial tick, counted from the arrival of {@code bashStart} and {@code bashEnd}. The
 * dash's length is not ours (the thrust waits for {@code bashEnd}).
 */
public final class BashKeys {
    private BashKeys() {
    }

    /** One sampled pose; each bash keeps one instance (nothing is allocated per frame). */
    public static final class Pose {
        /** Third person: the shield's move from the guard frame, model px. */
        public float out, up, forward;
        /** First person: the shield's move from the guard view, blocks (in = toward the middle of the view). */
        public float viewIn, viewUp, viewForward;
        /** The shield's turn about its plate's centre. */
        public float pitch, yaw, roll;
        /** The body's turn about its axis, shield shoulder forward (radians). */
        public float twist;
        /** The whole model's lean into the run (degrees, about the feet). */
        public float lean;
        /** 0 = the keyed frame, 1 = the live hand-attached frame and vanilla's arm. */
        public float live;
        /** 1 = the stays-down: the live frame lowered further; back to 0 over the forced-down's last ticks. */
        public float sink;
        /** The ward on the shield's face: the dash's shell (steady) and the thrust's flash (hot). */
        public float shell, flash;
    }

    // third person: out, up, forward (px), pitch, yaw, roll, twist, lean; first person: in, up, forward (blocks)
    private static final float[] GUARD = {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F};
    /** The dash: shield drawn in square before the chest, the run leaned into. */
    private static final float[] DASH = {-1.5F, 0.5F, 1.0F, 0.0F, 0.0F, 0.0F, 0.25F, 14.0F, 0.10F, 0.05F, 0.04F};
    /** The thrust: the arm's reach forward and a little up, half the lean given back so the hit reads as a stop. */
    private static final float[] THRUST = {-2.5F, 1.5F, 5.5F, 0.0F, 0.0F, 0.0F, 0.45F, 6.0F, 0.20F, 0.10F, 0.42F};

    /** Guard to dash key at the dash's start. */
    public static final float IN_TICKS = 1.5F;
    /** Dash key to thrust key: the snap. */
    public static final float THRUST_TICKS = 1.0F;
    /** The thrust is held this long before the shield drops. */
    public static final float HOLD_TICKS = 2.0F;
    /** Thrust key to the live (lowered) frame. */
    public static final float DROP_TICKS = 5.0F;
    /** A cancelled dash: dash key back to the live frame. */
    public static final float CANCEL_TICKS = 4.0F;
    /** The forced shield-down after {@code bashEnd} (the lane's {@code Bash.SHIELD_COOLDOWN_TICKS}; other players' cooldowns are not synced). */
    public static final float DOWN_TICKS = 30.0F;
    /** The last ticks of the forced-down, in which the lowered shield comes back up to its rest. */
    public static final float RETURN_TICKS = 4.0F;
    /** Stays down: the first-person shield sinks this far (blocks), the third-person arm hangs this much further back (radians). */
    public static final float SINK_VIEW = 0.30F;
    public static final float SINK_ARM = 0.40F;
    /** The dash's ward shell on the shield face. */
    public static final float DASH_SHELL = 0.40F;
    public static final float FLASH_TICKS = 5.0F;
    /** A shove on the path lifts the shell for this long. */
    public static final float SHOVE_TICKS = 3.0F;
    public static final float SHOVE_BOOST = 0.5F;
    /** A bash whose {@code bashEnd} never came is dropped this long after its dash should have ended. */
    public static final float LOST_TICKS = 14.0F;

    /**
     * The pose of a bash.
     *
     * @param sinceStart ticks since {@code bashStart}
     * @param sinceEnd   ticks since {@code bashEnd}, negative while the dash runs
     * @param raised     the shield is in use again (the forced-down is over or was never set): no sink
     * @param cancelled  the dash was cancelled while its caster lives: no thrust, no flash, no stays-down; the dash key eases
     *                   straight back to the live hand frame (the guard, if the shield is still up)
     */
    public static void sample(Pose out, float sinceStart, float sinceEnd, boolean raised, boolean cancelled) {
        out.live = 0.0F;
        out.sink = 0.0F;
        out.flash = 0.0F;
        if (sinceEnd < 0.0F) {
            mix(out, GUARD, DASH, easeOut(sinceStart / IN_TICKS));
            out.shell = DASH_SHELL * clamp(sinceStart / IN_TICKS);
            return;
        }
        if (cancelled) {
            mix(out, GUARD, DASH, easeOut(sinceStart / IN_TICKS));
            out.live = smooth(sinceEnd / CANCEL_TICKS);
            out.shell = DASH_SHELL * clamp(sinceStart / IN_TICKS) * (1.0F - out.live);
            out.twist *= 1.0F - out.live;
            out.lean *= 1.0F - out.live;
            return;
        }
        float f = 1.0F - clamp(sinceEnd / FLASH_TICKS);
        out.shell = DASH_SHELL * f;
        out.flash = f * f;
        mix(out, DASH, THRUST, easeOut(sinceEnd / THRUST_TICKS));
        out.live = smooth((sinceEnd - THRUST_TICKS - HOLD_TICKS) / DROP_TICKS);
        out.twist *= 1.0F - out.live;
        out.lean *= 1.0F - out.live;
        out.sink = raised ? 0.0F : out.live * smooth((DOWN_TICKS - sinceEnd) / RETURN_TICKS);
    }

    /** True while a bash still shows, {@code sinceEnd} ticks after its end. */
    public static boolean showsAfterEnd(float sinceEnd) {
        return sinceEnd < DOWN_TICKS;
    }

    /** What a path shove adds to the shell, {@code since} ticks after its {@code bashShove}. */
    public static float shove(float since) {
        return since < 0.0F || since >= SHOVE_TICKS ? 0.0F : SHOVE_BOOST * (1.0F - since / SHOVE_TICKS);
    }

    // ------------------------------------------------------------------------------ the wave

    /** Ticks the wave takes from the shield to the cone's reach. */
    public static final float WAVE_TICKS = 4.5F;
    /** The terrasteel wave's second front follows this far behind, at this share of the alpha. */
    public static final float TRAIL_LAG = 0.9F;
    public static final float TRAIL_ALPHA = 0.45F;
    public static final float WAVE_ALPHA = 0.85F;
    /** The wall's foot and top above the caster's feet, blocks; terrasteel's is taller by a third. */
    public static final float WAVE_FOOT = 0.10F;
    public static final float WAVE_TOP = 1.60F;
    public static final float WIDE_TALLER = 1.33F;
    /** The wave is drawn until this age (the trailing front ends later than the first). */
    public static final float WAVE_KEEP = WAVE_TICKS + TRAIL_LAG;
    /** The wave leaves this far before the caster (the shield at the thrust), blocks. */
    public static final float WAVE_LEAVES = 0.8F;

    /** The front's distance from the cone's apex: from {@code from} (the shield) out to {@code reach}, fast then slowing. */
    public static float waveRadius(float age, float from, float reach) {
        return from + (Math.max(reach, from) - from) * easeOut(age / WAVE_TICKS);
    }

    /** The front's alpha: up within half a tick, full for two thirds of the way, then gone at the reach. */
    public static float waveAlpha(float age) {
        if (age <= 0.0F || age >= WAVE_TICKS) {
            return 0.0F;
        }
        float in = clamp(age / 0.5F);
        float out = clamp((WAVE_TICKS - age) / (WAVE_TICKS / 3.0F));
        return WAVE_ALPHA * in * out;
    }

    // ------------------------------------------------------------------------------ the "cannot bash" cue

    /**
     * For the user's approval (S5b look round): the cue is our proposal, one switch. Off, the refusal shows only as the lane's
     * action-bar text.
     */
    public static final boolean REFUSE_CUE = true;
    /** Dull red-brown: the ward gone cold. */
    public static final int REFUSE_COLOR = 0xA02A14;
    /** While a raised shield could not bash (the fall would kill): a slow pulse on its face. */
    public static final float WARN_PERIOD = 14.0F;
    public static final float WARN_BASE = 0.45F;
    public static final float WARN_SWING = 0.25F;
    /** A refused key press: one sharper pulse. */
    public static final float REFUSE_TICKS = 8.0F;
    public static final float REFUSE_ALPHA = 1.0F;

    /** The standing cue's alpha at time {@code t}. */
    public static float warn(double t) {
        return WARN_BASE + WARN_SWING * (float) Math.sin(t * (Math.PI * 2.0) / WARN_PERIOD);
    }

    /** The refused press's alpha, {@code since} ticks after {@code bashRefused}. */
    public static float refused(float since) {
        if (since < 0.0F || since >= REFUSE_TICKS) {
            return 0.0F;
        }
        float f = 1.0F - since / REFUSE_TICKS;
        return REFUSE_ALPHA * f * f;
    }

    // ------------------------------------------------------------------------------ helpers

    private static void mix(Pose out, float[] a, float[] b, float t) {
        out.out = a[0] + (b[0] - a[0]) * t;
        out.up = a[1] + (b[1] - a[1]) * t;
        out.forward = a[2] + (b[2] - a[2]) * t;
        out.pitch = a[3] + (b[3] - a[3]) * t;
        out.yaw = a[4] + (b[4] - a[4]) * t;
        out.roll = a[5] + (b[5] - a[5]) * t;
        out.twist = a[6] + (b[6] - a[6]) * t;
        out.lean = a[7] + (b[7] - a[7]) * t;
        out.viewIn = a[8] + (b[8] - a[8]) * t;
        out.viewUp = a[9] + (b[9] - a[9]) * t;
        out.viewForward = a[10] + (b[10] - a[10]) * t;
    }

    private static float clamp(float t) {
        return t < 0.0F ? 0.0F : Math.min(t, 1.0F);
    }

    private static float easeOut(float t) {
        float k = 1.0F - clamp(t);
        return 1.0F - k * k * k;
    }

    private static float smooth(float t) {
        float k = clamp(t);
        return k * k * (3.0F - 2.0F * k);
    }
}
