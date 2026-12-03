package dev.movingcastle.thaumicconcilium.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.mob.Fae;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * The Small Folk (C4b look 1): {@link FaeModel} on {@code textures/entity/fae.png}. The chest slit is the fae's only state display:
 * while it is lit, a second pass draws {@code fae_glow.png} (only the slit, {@code #d9e6ff}) with {@link RenderType#eyes}, which
 * ignores world light, so the slit does not darken at night; spent, the pass is skipped and the base texture's {@code #59607a} slit shows.
 */
public final class FaeRenderer extends MobRenderer<Fae, FaeModel> {
    private static final ResourceLocation TEXTURE = ThaumicConcilium.id("textures/entity/fae.png");
    private static final ResourceLocation GLOW = ThaumicConcilium.id("textures/entity/fae_glow.png");

    public FaeRenderer(EntityRendererProvider.Context context) {
        super(context, new FaeModel(context.bakeLayer(TCModelLayers.FAE)), 0.3F);
        addLayer(new GlowLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Fae fae) {
        return TEXTURE;
    }

    /** The light: the slit, full bright, only while the fae can pay a move. */
    private static final class GlowLayer extends RenderLayer<Fae, FaeModel> {
        GlowLayer(RenderLayerParent<Fae, FaeModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Fae fae, float limbSwing, float limbSwingAmount,
                float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!fae.isLit() || fae.isInvisible()) {
                return;
            }
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, -1);
        }
    }
}
