package dev.movingcastle.thaumicconcilium.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.mob.SquidPose;
import net.minecraft.client.model.SquidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** The Dope Squid: the vanilla squid model with Concilium's own skin, posed by the original's {@code rotateCorpse}. Names no Bases type. */
public class DopeSquidRenderer<T extends Mob & SquidPose> extends MobRenderer<T, SquidModel<T>> {
    private static final ResourceLocation TEXTURE = ThaumicConcilium.id("textures/entity/dope_squid.png");

    public DopeSquidRenderer(EntityRendererProvider.Context context) {
        super(context, new SquidModel<>(context.bakeLayer(ModelLayers.SQUID)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(T entity, PoseStack pose, float bob, float bodyYaw, float partialTick, float scale) {
        pose.translate(0.0F, 0.5F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        pose.mulPose(Axis.XP.rotationDegrees(entity.squidPitch(partialTick)));
        pose.mulPose(Axis.YP.rotationDegrees(entity.squidYaw(partialTick)));
        pose.translate(0.0F, -1.2F, 0.0F);
    }

    @Override
    protected float getBob(T entity, float partialTick) {
        return entity.tentacleAngle(partialTick);
    }
}
