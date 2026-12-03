package dev.movingcastle.thaumicconcilium.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.movingcastle.thaumicconcilium.entity.mob.Fae;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Stand-in look, PROVISIONAL(c4a-look): vanilla's vex model layer and vex texture by reference, scaled up to the fae's 0.5 x 0.9 box.
 * The look round (instruments, cage) replaces it. No new texture.
 */
public final class FaeRenderer extends MobRenderer<Fae, FaeRenderer.FaeModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/illager/vex.png");
    /** The fae's height over the vex's (0.9 / 0.8). */
    private static final float SCALE = 1.125F;

    public FaeRenderer(EntityRendererProvider.Context context) {
        super(context, new FaeModel(context.bakeLayer(ModelLayers.VEX)), 0.3F);
    }

    @Override
    protected void scale(Fae fae, PoseStack pose, float partialTick) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(Fae fae) {
        return TEXTURE;
    }

    /** The vex model's parts (the vex model class is typed to the Vex entity): head turn and a wing beat. */
    public static final class FaeModel extends HierarchicalModel<Fae> {
        private final ModelPart root;

        public FaeModel(ModelPart root) {
            super(RenderType::entityTranslucent);
            this.root = root;
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(Fae fae, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            root().getAllParts().forEach(ModelPart::resetPose);
            getAnyDescendantWithName("head").ifPresent(h -> {
                h.yRot = netHeadYaw * ((float) Math.PI / 180F);
                h.xRot = headPitch * ((float) Math.PI / 180F);
            });
            float beat = (float) Math.cos(ageInTicks * 45.836624F * ((float) Math.PI / 180F)) * (float) Math.PI * 0.05F;
            getAnyDescendantWithName("right_wing").ifPresent(w -> w.yRot = 0.4F + beat);
            getAnyDescendantWithName("left_wing").ifPresent(w -> w.yRot = -0.4F - beat);
        }
    }
}
