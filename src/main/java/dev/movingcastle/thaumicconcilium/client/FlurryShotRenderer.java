package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.entity.FlurryShot;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/**
 * Draws a Cooling shot. A shot that started at the wand tip is shifted back toward the tip until it has flown a
 * short way, and is drawn from its first tick, so it is seen leaving the wand in both views; any other shot draws as a vanilla thrown item.
 */
public class FlurryShotRenderer extends ThrownItemRenderer<FlurryShot> {
    private final EntityRendererProvider.Context context;

    public FlurryShotRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.context = context;
    }

    @Override
    public void render(FlurryShot shot, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        Vec3 shift = shot.drawOffset(partialTick);
        if (shot.getTipOffset() == null || shift.lengthSqr() < 1.0E-8) {
            super.render(shot, yaw, partialTick, pose, buffer, light);
            return;
        }
        pose.pushPose();
        pose.translate(shift.x, shift.y, shift.z);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        this.context.getItemRenderer().renderStatic(shot.getItem(), ItemDisplayContext.GROUND, light,
                OverlayTexture.NO_OVERLAY, pose, buffer, shot.level(), shot.getId());
        pose.popPose();
    }
}
