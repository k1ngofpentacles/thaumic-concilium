package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.entity.WrathEffect;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;

// PROVISIONAL(S4-look): the look round may tune the particle density and the flame's collision.
/**
 * Draws the Ira sigil (original {@code WrathEffectRender}): nothing but particles, spawned every render frame for the
 * entity's {@code age} and {@code age + 1} rows, a flame at each of four points (and a lava spark with burnout after
 * age 20).
 */
public class WrathEffectRenderer extends EntityRenderer<WrathEffect> {
    public WrathEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(WrathEffect entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(WrathEffect e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        double rad = 0.01745 * e.getYRot();
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        boolean lava = e.age > 20 && e.burnout();
        for (int row = 0; row < 2; row++) {
            int[] px = WrathEffect.IRA[(e.age + row) % WrathEffect.IRA.length];
            double py = e.getY() + px[0] * 0.2;
            for (int side = -1; side <= 1; side += 2) {
                double x = e.getX() - cos * px[1] * 0.3 * side;
                double z = e.getZ() - sin * px[1] * 0.3 * side;
                if (lava) {
                    e.level().addParticle(ParticleTypes.LAVA, x, py, z, 0.0, 0.0, 0.0);
                }
                e.level().addParticle(ParticleTypes.FLAME, x, py, z, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(WrathEffect entity) {
        return TextureAtlas.LOCATION_PARTICLES;
    }
}
