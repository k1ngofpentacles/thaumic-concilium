package dev.movingcastle.thaumicconcilium.client.mob;

import com.leclowndu93150.thaumaturge.client.entity.TTModelLayers;
import com.leclowndu93150.thaumaturge.client.model.gear.RobeArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.movingcastle.thaumicconcilium.entity.mob.Dissolved;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Dissolved: a humanoid in the starfield (vanilla's end portal render type, which is what the original's end shader showed) with a
 * full thaumaturge's robe drawn over it in the same starfield. The original drew its {@code FakeRobeModel} (Thaumcraft 4's robe: hood,
 * book, scroll, shoulder plates, belt, cloth); the port uses Thaumaturge's own robe armour model by reference ({@link RobeArmorModel},
 * head, chest and legs: hood, void tome, back scroll, pauldrons, sash, tails). Invisible, a viewer who can still see it (spectator,
 * teammate) gets body and robe at alpha 0.15, as the original; anyone else sees nothing.
 */
public final class DissolvedRenderer extends MobRenderer<Dissolved, HumanoidModel<Dissolved>> {
    /** Original: textures/entity/end_portal.png (vanilla has the same file). */
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/end_portal.png");
    /** The original's ghost alpha (0.15) on white. */
    private static final int GHOST = 0x26FFFFFF;

    public DissolvedRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        addLayer(new RobeLayer(this, context));
    }

    @Override
    public ResourceLocation getTextureLocation(Dissolved entity) {
        return TEXTURE;
    }

    @Nullable
    @Override
    protected RenderType getRenderType(Dissolved entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        if (bodyVisible) {
            return RenderType.endPortal();
        }
        return super.getRenderType(entity, bodyVisible, translucent, glowing);
    }

    /** Thaumaturge's robe (head, chest, legs) over the figure, in the starfield; a 0.15 ghost while invisible to a viewer who sees it. */
    private static final class RobeLayer extends RenderLayer<Dissolved, HumanoidModel<Dissolved>> {
        private final HumanoidModel<LivingEntity> head;
        private final HumanoidModel<LivingEntity> chest;
        private final HumanoidModel<LivingEntity> legs;

        RobeLayer(RenderLayerParent<Dissolved, HumanoidModel<Dissolved>> parent, EntityRendererProvider.Context context) {
            super(parent);
            this.head = new RobeArmorModel(context.bakeLayer(TTModelLayers.ROBE_ARMOR_HEAD));
            this.chest = new RobeArmorModel(context.bakeLayer(TTModelLayers.ROBE_ARMOR_CHEST));
            this.legs = new RobeArmorModel(context.bakeLayer(TTModelLayers.ROBE_ARMOR_LEGS));
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Dissolved entity, float limbSwing, float limbSwingAmount,
                           float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            VertexConsumer out;
            int color;
            if (!entity.isInvisible()) {
                out = buffers.getBuffer(RenderType.endPortal());
                color = -1;
            } else if (!entity.isInvisibleTo(Minecraft.getInstance().player)) {
                out = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
                color = GHOST;
            } else {
                return;
            }
            draw(head, out, color, pose, light, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            draw(chest, out, color, pose, light, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            draw(legs, out, color, pose, light, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private void draw(HumanoidModel<LivingEntity> model, VertexConsumer out, int color, PoseStack pose, int light, Dissolved entity,
                          float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            getParentModel().copyPropertiesTo((HumanoidModel) model);
            model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            model.renderToBuffer(pose, out, light, OverlayTexture.NO_OVERLAY, color);
        }
    }
}
