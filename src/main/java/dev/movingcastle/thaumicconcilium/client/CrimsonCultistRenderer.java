package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.client.entity.TTModelLayers;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** The Crimson mobs: Thaumaturge's cultist model (a plain biped) in their own texture, with worn armour and held items. */
public final class CrimsonCultistRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final ResourceLocation texture;

    public CrimsonCultistRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        this(context, texture, null, null);
    }

    /** With {@code overlayLayer} and {@code overlayTexture}: our extra parts (visor, quiver, spikes, cuffs) drawn after the worn armour. */
    public CrimsonCultistRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                                  net.minecraft.client.model.geom.ModelLayerLocation overlayLayer, ResourceLocation overlayTexture) {
        super(context, new Model<>(context.bakeLayer(TTModelLayers.CULTIST)), 0.5F);
        this.texture = texture;
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        if (overlayLayer != null) {
            addLayer(new CrimsonOverlayLayer<>(this, context.bakeLayer(overlayLayer), overlayTexture));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }

    /**
     * Thaumaturge's cultist model, plus vanilla's bow aim (both arms up, as a skeleton aims; lq-192) while the mob fights with a
     * bow in its main hand. Only that pose is set or undone here; any other arm pose on the model is left as it is.
     */
    static final class Model<T extends Mob> extends HumanoidModel<T> {
        Model(ModelPart root) {
            super(root);
        }

        @Override
        public void prepareMobModel(T mob, float limbSwing, float limbSwingAmount, float partialTick) {
            if (rightArmPose == ArmPose.BOW_AND_ARROW) {
                rightArmPose = ArmPose.EMPTY;
            }
            if (leftArmPose == ArmPose.BOW_AND_ARROW) {
                leftArmPose = ArmPose.EMPTY;
            }
            if (mob.isAggressive() && mob.getMainHandItem().getItem() instanceof BowItem) {
                if (mob.getMainArm() == HumanoidArm.RIGHT) {
                    rightArmPose = ArmPose.BOW_AND_ARROW;
                } else {
                    leftArmPose = ArmPose.BOW_AND_ARROW;
                }
            }
            super.prepareMobModel(mob, limbSwing, limbSwingAmount, partialTick);
        }
    }
}
