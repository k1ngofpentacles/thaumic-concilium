package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * The Red-Powered Mind's brain (original: {@code RedPoweredMindModel}, four boxes on a 128 x 64 sheet, ported 1:1: the cradle block,
 * the brain stem, the tilted spine, and the cord, drawn only for the creature). The tile renderer, the item renderer and the creature
 * renderer all draw it through {@link #draw}, which is the original renderers' transform sequence.
 */
public final class RedPoweredMindModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ThaumicConcilium.id("red_powered_mind"), "main");
    public static final ResourceLocation TEXTURE = ThaumicConcilium.id("textures/block/red_powered_mind.png");

    private final ModelPart root;
    private final ModelPart cord;

    public RedPoweredMindModel(EntityModelSet models) {
        this.root = models.bakeLayer(LAYER);
        this.cord = this.root.getChild("cord");
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0.0F, 0.0F, 0.0F, 12, 10, 16),
                PartPose.offset(-6.0F, 8.0F, -8.0F));
        root.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(64, 0).mirror().addBox(0.0F, 0.0F, 0.0F, 8, 3, 7),
                PartPose.offset(-4.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0.0F, 0.0F, 0.0F, 2, 6, 2),
                PartPose.offsetAndRotation(-1.0F, 18.0F, -2.0F, 0.4089647F, 0.0F, 0.0F));
        // The cord: the original's box offset by 1.0 (y) and 0.12 (z) model units, which is 16 and 1.92 of our pixels.
        root.addOrReplaceChild("cord", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0.0F, 0.0F, 0.0F, 2, 16, 2),
                PartPose.offset(-1.0F, 18.0F + 16.0F, -2.0F + 1.92F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /**
     * Draws the brain at {@code pose}'s origin (the block's corner for a tile, the entity's feet for the creature).
     * {@code yaw} is the brain's turn in degrees (original: rota eased with the partial tick), {@code bob} the original's
     * {@code sin(tick / 14) * 0.03 + 0.03}.
     */
    public void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay, float yaw, float time, boolean withCord, boolean centred) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        float bob = Mth.sin(time / 14.0F) * 0.03F + 0.03F;
        pose.pushPose();
        if (centred) {
            pose.translate(0.5F, 0.3F, 0.5F);
        } else {
            pose.translate(0.0F, 0.3F, 0.0F);
        }
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        pose.translate(0.0F, -0.8F + bob, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
        pose.scale(0.6F, 0.6F, 0.6F);
        this.cord.visible = withCord;
        this.root.render(pose, out, light, overlay);
        pose.popPose();
    }
}
