package dev.movingcastle.thaumicconcilium.client.mob;

import com.leclowndu93150.thaumaturge.client.entity.TTModelLayers;
import com.leclowndu93150.thaumaturge.client.model.gear.FortressArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.entity.mob.Samurai;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Samurai's render-only Fortress armour (the original's FakeFortressArmorModel): the host's three Fortress models, baked from its
 * layers, drawn in its Fortress textures. PROVISIONAL(S1-look): the same for all three metals; the void and shadow textures are the
 * chief's look round.
 */
public final class SamuraiArmorLayer extends RenderLayer<Samurai, HumanoidModel<Samurai>> {
    private static final ResourceLocation LAYER_1 = ResourceLocation.fromNamespaceAndPath("thaumaturge", "textures/models/armor/fortress_layer_1.png");
    private static final ResourceLocation LAYER_2 = ResourceLocation.fromNamespaceAndPath("thaumaturge", "textures/models/armor/fortress_layer_2.png");

    private final HumanoidModel<LivingEntity> head;
    private final HumanoidModel<LivingEntity> chest;
    private final HumanoidModel<LivingEntity> legs;

    public SamuraiArmorLayer(RenderLayerParent<Samurai, HumanoidModel<Samurai>> parent, EntityRendererProvider.Context context) {
        super(parent);
        this.head = new FortressArmorModel(context.bakeLayer(TTModelLayers.FORTRESS_ARMOR_HEAD));
        this.chest = new FortressArmorModel(context.bakeLayer(TTModelLayers.FORTRESS_ARMOR_CHEST));
        this.legs = new FortressArmorModel(context.bakeLayer(TTModelLayers.FORTRESS_ARMOR_LEGS));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, Samurai samurai, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        draw(head, LAYER_1, pose, buffers, light, samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        draw(chest, LAYER_1, pose, buffers, light, samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        draw(legs, LAYER_2, pose, buffers, light, samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void draw(HumanoidModel<LivingEntity> model, ResourceLocation texture, PoseStack pose, MultiBufferSource buffers, int light,
                      Samurai samurai, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        getParentModel().copyPropertiesTo((HumanoidModel) model);
        model.setupAnim(samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, -1);
    }
}
