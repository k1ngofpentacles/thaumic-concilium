package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.client.effect.LateWorldRenderQueue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.movingcastle.thaumicconcilium.entity.DistortionEffect;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws the Spree field (original {@code DistortionEffectRenderer}): a unit cube moved to (-1.5, -0.5, -1.5) and scaled 3,
 * so a 3x3x3 box around the owner from half a block below the feet, drawn with the distortion core shader.
 *
 * <p>The texture coordinates are those of the original's cube, a 16x16x16 model box at texture offset (0, 0) on a 64x32
 * sheet (1.7.10 {@code ModelBox}): every face shows a quarter of the noise map's width and half of its height, so the map
 * is enlarged four times across and twice upward, and v runs 0.5 (bottom) to 1 (top) on the sides and 0 to 0.5 on the
 * floor and the roof. The shader's warp is {@code 1 - v}: half strength at the foot of the walls, none at their top. The
 * faces are written in the original's order (east, west, floor, roof, north, south) and are not sorted: nothing writes
 * depth, so all six blend, as in the original's second render pass.
 *
 * <p>The geometry goes through the host's own-shader path, which draws it after the level when a shader pack is active
 * (a core shader of ours cannot draw inside a pack's entity pass).
 */
public class DistortionEffectRenderer extends EntityRenderer<DistortionEffect> {
    /** Six faces, four corners each: x, y, z, u, v. */
    private static final float[][] FACES = {
            // east (x = 1): u = 0.5 + z / 4
            {1, 0, 1, 0.75F, 0.5F, 1, 0, 0, 0.5F, 0.5F, 1, 1, 0, 0.5F, 1.0F, 1, 1, 1, 0.75F, 1.0F},
            // west (x = 0): u = 0.25 - z / 4
            {0, 0, 0, 0.25F, 0.5F, 0, 0, 1, 0.0F, 0.5F, 0, 1, 1, 0.0F, 1.0F, 0, 1, 0, 0.25F, 1.0F},
            // floor (y = 0): u = 0.25 + x / 4, v = 0.5 - z / 2
            {1, 0, 1, 0.5F, 0.0F, 0, 0, 1, 0.25F, 0.0F, 0, 0, 0, 0.25F, 0.5F, 1, 0, 0, 0.5F, 0.5F},
            // roof (y = 1): u = 0.5 + x / 4, v = 0.5 - z / 2
            {1, 1, 0, 0.75F, 0.5F, 0, 1, 0, 0.5F, 0.5F, 0, 1, 1, 0.5F, 0.0F, 1, 1, 1, 0.75F, 0.0F},
            // north (z = 0): u = 0.25 + x / 4
            {1, 0, 0, 0.5F, 0.5F, 0, 0, 0, 0.25F, 0.5F, 0, 1, 0, 0.25F, 1.0F, 1, 1, 0, 0.5F, 1.0F},
            // south (z = 1): u = 1 - x / 4
            {0, 0, 1, 1.0F, 0.5F, 1, 0, 1, 0.75F, 0.5F, 1, 1, 1, 0.75F, 1.0F, 0, 1, 1, 1.0F, 1.0F}};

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
        LateWorldRenderQueue.drawOwnShader(pose, buffers, TCRenderTypes.DISTORTION, DistortionEffectRenderer::cube);
        pose.popPose();
    }

    private static void cube(PoseStack.Pose pose, VertexConsumer v) {
        for (float[] f : FACES) {
            for (int i = 0; i < 20; i += 5) {
                v.addVertex(pose, f[i], f[i + 1], f[i + 2]).setUv(f[i + 3], f[i + 4]);
            }
        }
    }
}
