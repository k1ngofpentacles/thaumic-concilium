package dev.movingcastle.thaumicconcilium.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.mob.AliveLimb;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * An Alive Limb lying flat (original ThaumGibRenderer + GibbedBipedModel): one humanoid part per type on the Thaumaturge's texture,
 * every part at the model's origin, no back-face culling. Parts come from the Thaumaturge renderer's own biped layer, baked once.
 */
public final class AliveLimbRenderer extends EntityRenderer<AliveLimb> {
    private static final ResourceLocation TEXTURE = ThaumicConcilium.id("textures/entity/thaumaturge.png");
    /** Model part names by type: 0 head, 1 left arm, 2 right arm, 3 body, 4 left leg, 5 right leg. */
    private static final String[] PARTS = {"head", "left_arm", "right_arm", "body", "left_leg", "right_leg"};

    private final ModelPart[] parts = new ModelPart[6];

    public AliveLimbRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        ModelPart root = context.bakeLayer(TCModelLayers.THAUMATURGE);
        for (int i = 0; i < 6; i++) {
            ModelPart part = root.getChild(PARTS[i]);
            part.setPos(0.0F, 0.0F, 0.0F); // the original's gibbed model puts every part at the origin
            this.parts[i] = part;
        }
    }

    @Override
    public void render(AliveLimb limb, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int type = Mth.clamp(limb.limbType(), 0, 5);
        pose.pushPose();
        pose.translate(0.0F, type == 0 ? 0.25F : 0.125F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, limb.yRotO, limb.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
        if (type == 0) {
            pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        }
        this.parts[type].render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(AliveLimb limb) {
        return TEXTURE;
    }
}
