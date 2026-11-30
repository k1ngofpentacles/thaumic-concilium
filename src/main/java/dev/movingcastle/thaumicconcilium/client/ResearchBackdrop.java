package dev.movingcastle.thaumicconcilium.client;

/**
 * Pure math for the Concilium research tab background (no client imports, so a server-side test can call it). One copy of the
 * image is drawn at 2 units per texel (enlarged only when the view is bigger); the view is a window of it whose start follows the
 * clamped map position linearly, so the view never leaves one copy.
 */
public final class ResearchBackdrop {
    public static final int MIN_EXTENT = 512;

    private ResearchBackdrop() {}

    /** Fraction of the texture one axis of the view covers: {@code rect / max(512, w, h)}. */
    public static float window(int rect, int w, int h) {
        return rect / (float) Math.max(MIN_EXTENT, Math.max(w, h));
    }

    /** Start of the window along one axis, in [0, 1 - window]; centred when the bounds are empty. */
    public static float start(int loc, int lo, int hi, float window) {
        float t = hi <= lo ? 0.5F : Math.min(1.0F, Math.max(0.0F, (loc - lo) / (float) (hi - lo)));
        return t * (1.0F - window);
    }
}
