package dev.movingcastle.thaumicconcilium.fx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** The path of an arc (original Thaumcraft-style arc lightning): common and pure, so a GameTest can check its shape. */
public final class ArcPath {
    public static final double STEP = 0.25;
    public static final int MAX_POINTS = 50;
    public static final double JITTER = 0.25;

    private ArcPath() {
    }

    /**
     * A parabola from {@code from} to {@code to} whose peak is {@code height} above the higher end (0: straight), sampled about
     * every quarter block (at most 50 points, both ends exact), each inner point jittered by up to 0.25 on each axis.
     */
    public static List<Vec3> points(Vec3 from, Vec3 to, double height, RandomSource rand) {
        int segments = (int) Math.ceil(from.distanceTo(to) / STEP);
        segments = Math.max(1, Math.min(MAX_POINTS - 1, segments));
        double bulge = height > 0.0 ? bulge(from.y, to.y, height, segments) : 0.0;
        List<Vec3> out = new ArrayList<>(segments + 1);
        out.add(from);
        for (int i = 1; i < segments; i++) {
            double t = i / (double) segments;
            Vec3 p = from.lerp(to, t).add(0.0, 4.0 * bulge * t * (1.0 - t), 0.0);
            out.add(p.add((rand.nextDouble() * 2.0 - 1.0) * JITTER, (rand.nextDouble() * 2.0 - 1.0) * JITTER,
                    (rand.nextDouble() * 2.0 - 1.0) * JITTER));
        }
        out.add(to);
        return out;
    }

    /** The extra rise (at the middle) that puts the highest sample {@code height} above the higher end; found by bisection. */
    private static double bulge(double y0, double y1, double height, int segments) {
        double target = Math.max(y0, y1) + height;
        double lo = 0.0;
        double hi = 4.0 * (height + Math.abs(y1 - y0) + 1.0);
        for (int n = 0; n < 40; n++) {
            double mid = (lo + hi) / 2.0;
            double top = Math.min(y0, y1) - 1.0;
            for (int i = 0; i <= segments; i++) {
                double t = i / (double) segments;
                top = Math.max(top, y0 + (y1 - y0) * t + 4.0 * mid * t * (1.0 - t));
            }
            if (top < target) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return (lo + hi) / 2.0;
    }
}
