package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.client.mob.GibbetCartModel;
import dev.movingcastle.thaumicconcilium.client.mob.TCModelLayers;
import dev.movingcastle.thaumicconcilium.entity.FaeCage;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * The fae cage cart as the gibbet cart (C4b look 2): {@link GibbetCartModel} on {@code gibbet_cart.png}, and a second pass of
 * {@code gibbet_cart_glow.png} with {@link RenderType#eyes} (the lantern always, the jar while closed), as the fae's slit is drawn.
 * <p>The cage's yaw points it at its ravager ({@code FaeCage.tow}: yRot = atan2(dz, dx) - 90 degrees, so the entity's +z, the front with
 * the pole, is the way to the ravager); the model is drawn in the entity's local space turned by 180 - yaw, as every entity model is.
 * <p>Sway, client only: the cage swings a few degrees on its chain from the cart's own motion (position now minus position at the last
 * draw, smoothed over partial-tick time), lagging behind a start and leaning out of a turn, and eases back to rest when the cart is parked.
 * Nothing is synced, nothing ticks: the figures live in a weak map and are only touched when the cart is drawn.
 */
public class FaeCageRenderer extends EntityRenderer<FaeCage> {
    private static final ResourceLocation TEXTURE = ThaumicConcilium.id("textures/entity/gibbet_cart.png");
    private static final ResourceLocation GLOW = ThaumicConcilium.id("textures/entity/gibbet_cart_glow.png");
    /** Degrees of lean per block per tick of speed (a ravager's walk is about 0.2 to 0.3). */
    private static final float SWAY_DEG_PER_SPEED = 14.0F;
    private static final float SWAY_MAX_DEG = 6.0F;
    /** The little roll while it is moving, in degrees, and its speed in radians per tick. */
    private static final float BOB_DEG = 0.8F;
    private static final float BOB_RATE = 0.45F;
    /** The share of the gap to the target closed per tick. */
    private static final float EASE = 0.12F;

    private final GibbetCartModel model;
    private final Map<FaeCage, Sway> sways = new WeakHashMap<>();

    public FaeCageRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new GibbetCartModel(context.bakeLayer(TCModelLayers.GIBBET_CART));
        this.shadowRadius = 0.9F;
    }

    /** The strike box is one block wide but the cart is four long with its pole: cull on a box that holds all of it. */
    @Override
    public boolean shouldRender(FaeCage cage, Frustum frustum, double camX, double camY, double camZ) {
        return frustum.isVisible(cage.getBoundingBox().inflate(2.8, 0.5, 2.8));
    }

    @Override
    public void render(FaeCage cage, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int state = cage.openState();
        Sway s = sways.computeIfAbsent(cage, c -> new Sway());
        s.update(cage, yaw, partialTick);
        model.pose(state, s.ax, s.az);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        model.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        model.render(pose, buffers.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(cage, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FaeCage cage) {
        return TEXTURE;
    }

    /** One cart's smoothed sway (degrees about the cart's local x and z) and where it was at the last draw. */
    private static final class Sway {
        private boolean seen;
        private double lastX;
        private double lastZ;
        private float lastTime;
        float ax;
        float az;

        void update(FaeCage cage, float yaw, float partialTick) {
            float now = cage.level().getGameTime() + partialTick;
            double x = Mth.lerp(partialTick, cage.xo, cage.getX());
            double z = Mth.lerp(partialTick, cage.zo, cage.getZ());
            if (!seen) {
                seen = true;
                lastX = x;
                lastZ = z;
                lastTime = now;
                return;
            }
            float dt = now - lastTime;
            if (dt < 1.0E-3F) {
                return;   // a second draw in the same frame
            }
            float vx = 0.0F;
            float vz = 0.0F;
            if (dt <= 10.0F) {   // longer than half a second unseen counts as a fresh start: no jerk from the gap
                double wx = (x - lastX) / dt;
                double wz = (z - lastZ) / dt;
                double rad = yaw * Mth.DEG_TO_RAD;
                vx = (float) (wx * Mth.cos((float) rad) + wz * Mth.sin((float) rad));      // local +x
                vz = (float) (-wx * Mth.sin((float) rad) + wz * Mth.cos((float) rad));     // local +z, the way the pole points
            }
            lastX = x;
            lastZ = z;
            lastTime = now;
            float speed = Mth.sqrt(vx * vx + vz * vz);
            float tx = Mth.clamp(vz * SWAY_DEG_PER_SPEED, -SWAY_MAX_DEG, SWAY_MAX_DEG);
            float tz = Mth.clamp(-vx * SWAY_DEG_PER_SPEED, -SWAY_MAX_DEG, SWAY_MAX_DEG);
            float bob = Math.min(1.0F, speed * 4.0F) * BOB_DEG * Mth.sin(now * BOB_RATE);
            float k = 1.0F - (float) Math.pow(1.0F - EASE, dt);
            ax += (tx + bob - ax) * k;
            az += (tz + bob * 0.4F - az) * k;
            if (speed == 0.0F && Math.abs(ax) < 0.01F && Math.abs(az) < 0.01F) {
                ax = 0.0F;
                az = 0.0F;
            }
        }
    }
}
