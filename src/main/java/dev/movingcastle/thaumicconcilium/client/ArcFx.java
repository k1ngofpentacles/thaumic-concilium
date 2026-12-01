package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.client.effect.rendertype.BeamRenderType;
import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.leclowndu93150.thaumaturge.content.particle.SparkleParticleOptions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.fx.ArcPath;
import dev.movingcastle.thaumicconcilium.network.ArcFxPayload;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * The arcs of {@link ArcFxPayload}: a thin additive ribbon (about a quarter block wide, colour at alpha 0.8) along {@link ArcPath},
 * drawn for the one tick it was received in, plus one sparkle at its end. Holds nothing while idle.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID, value = Dist.CLIENT)
public final class ArcFx {
    private static final float WIDTH = 0.25F;
    private static final float ALPHA = 0.8F;
    private static final float SPARKLE_SIZE = 3.0F;
    private static final List<Arc> ARCS = new ArrayList<>();

    private record Arc(Vec3 from, Vec3 to, float height, float r, float g, float b, long until) {
    }

    private ArcFx() {
    }

    public static void add(ArcFxPayload p) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        ARCS.add(new Arc(p.from(), p.to(), p.height(), (p.color() >> 16 & 255) / 255F, (p.color() >> 8 & 255) / 255F,
                (p.color() & 255) / 255F, level.getGameTime() + p.life() - 1));
        level.addParticle(new SparkleParticleOptions(0xFF000000 | (p.color() & 0xFFFFFF), SPARKLE_SIZE, 0, 0.0F, 0.0F, 18, false),
                p.to().x, p.to().y, p.to().z, 0.0, 0.0, 0.0);
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ARCS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            ARCS.clear();
            return;
        }
        long now = level.getGameTime();
        for (Iterator<Arc> it = ARCS.iterator(); it.hasNext();) {
            if (it.next().until() < now) {
                it.remove();
            }
        }
        if (ARCS.isEmpty()) {
            return;
        }
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        Matrix4f m = pose.last().pose();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType type = TTRenderTypes.additiveTextured(BeamRenderType.BEAMH);
        VertexConsumer out = buffers.getBuffer(type);
        for (Arc arc : ARCS) {
            // A fresh jitter every tick, as the original (which re-sent the arc each tick).
            ribbon(out, m, arc, ArcPath.points(arc.from(), arc.to(), arc.height(), level.random), cam);
        }
        buffers.endBatch(type);
    }

    /** A camera-facing strip: at each point, the side vector is perpendicular to both the path and the view line. */
    private static void ribbon(VertexConsumer out, Matrix4f m, Arc arc, List<Vec3> pts, Vec3 cam) {
        int n = pts.size();
        if (n < 2) {
            return;
        }
        Vec3[] left = new Vec3[n];
        Vec3[] right = new Vec3[n];
        for (int i = 0; i < n; i++) {
            Vec3 prev = pts.get(Math.max(0, i - 1));
            Vec3 next = pts.get(Math.min(n - 1, i + 1));
            Vec3 dir = next.subtract(prev);
            Vec3 side = dir.cross(pts.get(i).subtract(cam));
            side = side.lengthSqr() < 1.0E-8 ? new Vec3(0.0, 0.0, 0.0) : side.normalize().scale(WIDTH / 2.0);
            left[i] = pts.get(i).subtract(cam).add(side);
            right[i] = pts.get(i).subtract(cam).subtract(side);
        }
        // The beam texture runs horizontally: u along the arc (repeating every WIDTH), v across it.
        float u = 0.0F;
        for (int i = 0; i < n - 1; i++) {
            float u2 = u + (float) pts.get(i).distanceTo(pts.get(i + 1)) / WIDTH;
            vertex(out, m, left[i], u, 0.0F, arc);
            vertex(out, m, right[i], u, 1.0F, arc);
            vertex(out, m, right[i + 1], u2, 1.0F, arc);
            vertex(out, m, left[i + 1], u2, 0.0F, arc);
            u = u2;
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Vec3 p, float u, float v, Arc arc) {
        out.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setUv(u, v).setColor(arc.r(), arc.g(), arc.b(), ALPHA);
    }
}
