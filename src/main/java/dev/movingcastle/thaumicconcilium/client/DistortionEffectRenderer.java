package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.movingcastle.thaumicconcilium.entity.DistortionEffect;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

// PROVISIONAL(S4-look): face v direction and time smoothing
/**
 * Draws the Spree field (original {@code DistortionEffectRenderer}): a unit cube moved to (-1.5, -0.5, -1.5) and scaled 3,
 * so a 3x3x3 box around the owner from half a block below the feet, drawn with the distortion core shader. Side faces
 * have v = 0 at the bottom.
 */
public class DistortionEffectRenderer extends EntityRenderer<DistortionEffect> {
    public DistortionEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(DistortionEffect entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(DistortionEffect entity) {
        return TCRenderTypes.NOISE_TEXTURE;
    }

    @Override
    public void render(DistortionEffect e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(-1.5, -0.5, -1.5);
        pose.scale(3.0F, 3.0F, 3.0F);
        Matrix4f m = pose.last().pose();
        VertexConsumer v = buffers.getBuffer(TCRenderTypes.DISTORTION);
        // sides (v = 0 at the bottom)
        face(v, m, 0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0); // north (z = 0)
        face(v, m, 1, 0, 1, 0, 0, 1, 0, 1, 1, 1, 1, 1); // south (z = 1)
        face(v, m, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 1, 1); // west (x = 0)
        face(v, m, 1, 0, 0, 1, 0, 1, 1, 1, 1, 1, 1, 0); // east (x = 1)
        // bottom and top: u = x, v = z
        face(v, m, 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1);
        face(v, m, 0, 1, 0, 1, 1, 0, 1, 1, 1, 0, 1, 1);
        pose.popPose();
    }

    /** One face from four corners (x, y, z each); u and v come from the corner order: (0,0), (1,0), (1,1), (0,1). */
    private static void face(VertexConsumer v, Matrix4f m, float... c) {
        float[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            v.addVertex(m, c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).setUv(uv[i][0], uv[i][1]);
        }
    }
}
