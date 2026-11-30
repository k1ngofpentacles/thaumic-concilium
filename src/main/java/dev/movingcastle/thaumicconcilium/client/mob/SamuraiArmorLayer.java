package dev.movingcastle.thaumicconcilium.client.mob;

import com.leclowndu93150.thaumaturge.client.entity.TTModelLayers;
import com.leclowndu93150.thaumaturge.client.model.gear.FortressArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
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
 * layers. Thaumium (variant 0) is the host's Fortress texture by reference; void and shadow are altered copies of it
 * ({@code tools/gen_samurai_look.py}, credited in CREDITS.md).
 */
public final class SamuraiArmorLayer extends RenderLayer<Samurai, HumanoidModel<Samurai>> {
    /** Per variant: the texture of the helm and chest models, then of the legs model. */
    private static final ResourceLocation[][] TEXTURES = {
            {ResourceLocation.fromNamespaceAndPath("thaumaturge", "textures/models/armor/fortress_layer_1.png"),
                    ResourceLocation.fromNamespaceAndPath("thaumaturge", "textures/models/armor/fortress_layer_2.png")},
            {ThaumicConcilium.id("textures/entity/samurai/fortress_void_layer_1.png"), ThaumicConcilium.id("textures/entity/samurai/fortress_void_layer_2.png")},
            {ThaumicConcilium.id("textures/entity/samurai/fortress_shadow_layer_1.png"), ThaumicConcilium.id("textures/entity/samurai/fortress_shadow_layer_2.png")}};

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
        ResourceLocation[] textures = TEXTURES[Math.floorMod(samurai.variant(), TEXTURES.length)];
        draw(head, textures[0], pose, buffers, light, samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        draw(chest, textures[0], pose, buffers, light, samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        draw(legs, textures[1], pose, buffers, light, samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void draw(HumanoidModel<LivingEntity> model, ResourceLocation texture, PoseStack pose, MultiBufferSource buffers, int light,
                      Samurai samurai, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        getParentModel().copyPropertiesTo((HumanoidModel) model);
        model.setupAnim(samurai, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, -1);
    }
}
