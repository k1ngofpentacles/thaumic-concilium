package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.client.effect.LateWorldRenderQueue;
import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Draws the Bash's shove: a wall of the runic ward (the texture of the Riposte shell and the Aegis band) that leaves the
 * shield at the thrust and sweeps out through the cone the server tested ({@code bashEnd}: apex, axis, half angle, reach),
 * and the flat ward on the shield's face (the dash's shell, the thrust's flash, the "cannot bash" cue). Curves and numbers:
 * {@link BashKeys}.
 *
 * <p>The wall is an arc about the cone's apex, a strip of quads faded to nothing at its foot, its top and both ends, so no
 * hard edge shows. The terrasteel variant (the wide cone) is richer: a third taller, a hot rim along the front's foot and
 * top, and a second, fainter front behind the first. Everything is additive and unlit; nothing is kept between frames.
 */
public final class BashWave {
    private BashWave() {
    }

    private static final ResourceLocation WARD = ThaumicConcilium.id("textures/misc/guard_ward.png");
    private static final int LIGHT = 0xF000F0;
    private static final float PX = 1.0F / 16.0F;
    /** Arc segments per 90 degrees of cone. */
    private static final int SEGMENTS = 12;
    /** The share of the arc at each end, and of the wall's height at foot and top, over which the alpha runs out. */
    private static final float END_FADE = 0.22F;
    private static final float EDGE_FADE = 0.28F;
    /** Ward tiles per block along the arc and up the wall. */
    private static final float TILES = 0.75F;
    /** The hot rim's height, blocks. */
    private static final float RIM = 0.09F;
    /** The shield plate (12 x 22 px) and how far before its face the flat ward is drawn. */
    private static final float PLATE_W = 6.0F * PX;
    private static final float PLATE_H = 11.0F * PX;
    /** Before the outer face (past the boss of Thaumaturge's shields, 2.6 px) and behind the inner one (the plate is 1 to 2 px). */
    private static final float FACE_Z = 2.8F * PX;
    private static final float BACK_Z = 0.8F * PX;
    private static final float OWN_INSET = 0.96F;

    /**
     * Queues the wave of one bash for this frame (call each frame while {@code age < BashKeys.WAVE_KEEP}).
     *
     * @param apex  the cone's apex, world
     * @param axisX the cone's axis, a horizontal unit vector
     * @param from  the distance from the apex at which the wave leaves the shield
     * @param age   ticks since {@code bashEnd}
     */
    public static void enqueue(Vec3 apex, float axisX, float axisZ, float halfAngleDeg, float reach, float from, float age, boolean wide,
                               float gain) {
        if (age <= 0.0F || age >= BashKeys.WAVE_KEEP) {
            return;
        }
        LateWorldRenderQueue.enqueueEntity(apex, (pose, buffers) -> draw(pose, buffers, axisX, axisZ, halfAngleDeg, reach, from, age, wide, gain));
    }

    /** The wave about the origin of {@code pose} (the cone's apex, at the caster's feet). */
    public static void draw(PoseStack pose, MultiBufferSource buffers, float axisX, float axisZ, float halfAngleDeg, float reach, float from,
                            float age, boolean wide, float gain) {
        Matrix4f m = pose.last().pose();
        VertexConsumer vc = buffers.getBuffer(TTRenderTypes.fxAlphaAdditive(WARD));
        float mid = (float) Mth.atan2(axisX, axisZ);
        float half = halfAngleDeg * Mth.DEG_TO_RAD;
        float top = BashKeys.WAVE_TOP * (wide ? BashKeys.WIDE_TALLER : 1.0F);
        front(vc, m, mid, half, BashKeys.waveRadius(age, from, reach), BashKeys.waveAlpha(age) * gain, top, age, wide);
        if (wide) {
            float behind = age - BashKeys.TRAIL_LAG;
            front(vc, m, mid, half, BashKeys.waveRadius(behind, from, reach), BashKeys.waveAlpha(behind) * BashKeys.TRAIL_ALPHA * gain, top * 0.8F,
                    behind + 7.0F, false);
        }
    }

    private static void front(VertexConsumer vc, Matrix4f m, float mid, float half, float radius, float alpha, float top, float drift, boolean rim) {
        if (alpha <= 0.0F) {
            return;
        }
        int n = Math.max(4, Mth.ceil(SEGMENTS * half / Mth.HALF_PI * 2.0F));
        float foot = BashKeys.WAVE_FOOT;
        float low = foot + (top - foot) * EDGE_FADE;
        float high = top - (top - foot) * EDGE_FADE;
        float arc = 2.0F * half * radius;
        float dv = drift * 0.06F;
        for (int i = 0; i < n; i++) {
            float f0 = (float) i / n;
            float f1 = (float) (i + 1) / n;
            float a0 = mid - half + 2.0F * half * f0;
            float a1 = mid - half + 2.0F * half * f1;
            float x0 = Mth.sin(a0) * radius;
            float z0 = Mth.cos(a0) * radius;
            float x1 = Mth.sin(a1) * radius;
            float z1 = Mth.cos(a1) * radius;
            float u0 = f0 * arc * TILES;
            float u1 = f1 * arc * TILES;
            int c0 = (int) (255.0F * alpha * ends(f0));
            int c1 = (int) (255.0F * alpha * ends(f1));
            int body = GuardFxState.WARD_COLOR;
            // three bands up the wall: faded foot, full middle, faded top
            quad(vc, m, x0, z0, x1, z1, foot, low, u0, u1, dv, body, 0, 0, c0, c1);
            quad(vc, m, x0, z0, x1, z1, low, high, u0, u1, dv, body, c0, c1, c0, c1);
            quad(vc, m, x0, z0, x1, z1, high, top, u0, u1, dv, body, c0, c1, 0, 0);
            if (rim) {
                int hot = GuardFxState.WARD_HOT;
                quad(vc, m, x0, z0, x1, z1, low - RIM, low, u0, u1, dv, hot, c0, c1, c0, c1);
                quad(vc, m, x0, z0, x1, z1, high, high + RIM, u0, u1, dv, hot, c0, c1, c0, c1);
            }
        }
    }

    /** 0 at either end of the arc, 1 across its middle. */
    private static float ends(float f) {
        return Mth.clamp(Math.min(f, 1.0F - f) / END_FADE, 0.0F, 1.0F);
    }

    /** One wall quad from height y0 to y1; alphas: bottom at the first and second corner, then top. */
    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float z0, float x1, float z1, float y0, float y1, float u0, float u1,
                             float dv, int color, int ab0, int ab1, int at0, int at1) {
        float v0 = -y0 * TILES + dv;
        float v1 = -y1 * TILES + dv;
        vertex(vc, m, x0, y0, z0, u0, v0, color, ab0);
        vertex(vc, m, x0, y1, z0, u0, v1, color, at0);
        vertex(vc, m, x1, y1, z1, u1, v1, color, at1);
        vertex(vc, m, x1, y0, z1, u1, v0, color, ab1);
    }

    /**
     * The flat ward on the shield's face, in the shield's own frame (plate centre at the origin, +y its top, +z its outer
     * face): the dash's shell and the thrust's flash in amber, the "cannot bash" cue in {@link BashKeys#REFUSE_COLOR}.
     *
     * @param swell the plate's size, 1 = the plate itself
     * @param t     game time, for the ward's drift
     * @param own   the holder's own first-person view: that is of the shield's back, so the ward goes on the inner face only,
     *              kept inside the plate (the outer one would show as a pale sliver round the edge)
     */
    public static void face(PoseStack pose, MultiBufferSource buffers, int color, float alpha, float swell, double t, boolean own) {
        int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
        if (a == 0) {
            return;
        }
        Matrix4f m = pose.last().pose();
        VertexConsumer vc = buffers.getBuffer(TTRenderTypes.fxAlphaAdditive(WARD));
        float w = PLATE_W * (own ? OWN_INSET : swell);
        float h = PLATE_H * (own ? OWN_INSET : swell);
        float du = (float) (t * 0.004 % 1.0);
        float dv = (float) (t * 0.007 % 1.0);
        if (!own) {
            vertex(vc, m, -w, -h, FACE_Z, du, 0.7F + dv, color, a);
            vertex(vc, m, -w, h, FACE_Z, du, dv, color, a);
            vertex(vc, m, w, h, FACE_Z, 0.4F + du, dv, color, a);
            vertex(vc, m, w, -h, FACE_Z, 0.4F + du, 0.7F + dv, color, a);
        }
        vertex(vc, m, -w, -h, BACK_Z, du, 0.7F + dv, color, a);
        vertex(vc, m, -w, h, BACK_Z, du, dv, color, a);
        vertex(vc, m, w, h, BACK_Z, 0.4F + du, dv, color, a);
        vertex(vc, m, w, -h, BACK_Z, 0.4F + du, 0.7F + dv, color, a);
    }

    /**
     * The "cannot bash" cue: the ward's crackle on the shield's face in {@link BashKeys#REFUSE_COLOR}, blended over it (not
     * added: the cue is a ward gone cold, darker than the amber, and has to read on a bright shield too).
     */
    public static void cold(PoseStack pose, MultiBufferSource buffers, float alpha, double t, boolean own) {
        int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
        if (a == 0) {
            return;
        }
        PoseStack.Pose last = pose.last();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(WARD));
        int c = BashKeys.REFUSE_COLOR;
        float w = PLATE_W * (own ? OWN_INSET : 1.0F);
        float h = PLATE_H * (own ? OWN_INSET : 1.0F);
        float dv = (float) (t * 0.004 % 1.0);
        for (int side = own ? 1 : 0; side < 2; side++) {   // outer face, then the inner one (all the holder's own view shows)
            float z = side == 0 ? FACE_Z : BACK_Z;
            coldVertex(vc, last, -w, -h, z, 0.0F, 0.7F + dv, c, a);
            coldVertex(vc, last, w, -h, z, 0.4F, 0.7F + dv, c, a);
            coldVertex(vc, last, w, h, z, 0.4F, dv, c, a);
            coldVertex(vc, last, -w, h, z, 0.0F, dv, c, a);
        }
    }

    private static void coldVertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v, int c, int a) {
        vc.addVertex(pose, x, y, z).setColor(c >> 16 & 255, c >> 8 & 255, c & 255, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LIGHT).setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float x, float y, float z, float u, float v, int c, int a) {
        vc.addVertex(m, x, y, z).setUv(u, v).setColor(c >> 16 & 255, c >> 8 & 255, c & 255, a).setLight(LIGHT);
    }
}
