package dev.movingcastle.thaumicconcilium.client.mob;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.client.DrumPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;

/** Original ThaumaturgeRenderer / MadThaumaturgeRenderer: a biped with its texture, holding its wand or tool. */
public final class ThaumaturgeRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final ResourceLocation texture;

    public ThaumaturgeRenderer(EntityRendererProvider.Context context, String texture) {
        super(context, new DrumModel<>(context.bakeLayer(TCModelLayers.THAUMATURGE)), 0.5F);
        this.texture = ThaumicConcilium.id("textures/entity/" + texture + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }

    /** A biped that holds and beats a drum in its hand with the player's pose ({@link DrumPose}); otherwise vanilla's. */
    private static final class DrumModel<T extends Mob> extends HumanoidModel<T> {
        DrumModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(T mob, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(mob, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            InteractionHand hand = DrumPose.holdingHand(mob);
            if (hand == null) {
                return;
            }
            HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? mob.getMainArm() : mob.getMainArm().getOpposite();
            float partial = ageInTicks - mob.tickCount;
            float t = mob.isUsingItem() ? mob.getTicksUsingItem() + partial : ageInTicks;
            DrumPose.apply(this, mob, arm, t, DrumPose.canStrike(mob, hand));
        }
    }
}
