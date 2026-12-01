package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.entity.WrathEffect;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws the Ira sigil (original {@code WrathEffectRender}): nothing but particles. A round is a flame at each of four
 * points, the entity's {@code age} and {@code age + 1} rows mirrored left and right of its facing, and a lava spark with
 * each when the focus has burnout and the age is past 20.
 *
 * <p>The original spawned one round per rendered frame, so the sigil's weight followed the frame rate (thin at 30 frames a
 * second, solid columns of fire above 100). Here the rounds are paced by game time at {@link #ROUNDS_PER_TICK}, whatever the
 * frame rate (a slow frame catches up, to at most one tick's worth); nothing is spawned while the game is paused (the
 * frames go on, the particles do not age). Vanilla's flame ignores collision by itself (it overrides {@code move}), as the
 * original's no-clip flames.
 */
public class WrathEffectRenderer extends EntityRenderer<WrathEffect> {
    /**
     * Rounds a game tick: six, the original at 120 frames a second. Matched by eye to the original in the reference harness
     * (tools/reference-harness/scenes/concilium_s4_effects.json): three left the stems and the burnout cloud visibly thinner.
     */
    public static final float ROUNDS_PER_TICK = 6.0F;
    /** The last pacing slot drawn for each live sigil (a sigil lives 25 ticks; the keys are weak). */
    private final WeakHashMap<WrathEffect, int[]> drawn = new WeakHashMap<>();

    public WrathEffectRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(WrathEffect entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(WrathEffect e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (Minecraft.getInstance().isPaused()) {
            return;
        }
        int slot = (int) Math.floor((e.tickCount + partialTick) * ROUNDS_PER_TICK);
        int[] last = this.drawn.computeIfAbsent(e, k -> new int[]{slot - 1});
        int rounds = Math.min(slot - last[0], (int) ROUNDS_PER_TICK);
        if (rounds <= 0) {
            return;
        }
        last[0] = slot;
        double rad = 0.01745 * e.getYRot();
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        boolean lava = e.age > 20 && e.burnout();
        for (int round = 0; round < rounds; round++) {
            for (int row = 0; row < 2; row++) {
                int[] px = WrathEffect.IRA[(e.age + row) % WrathEffect.IRA.length];
                double py = e.getY() + px[0] * 0.2;
                for (int side = -1; side <= 1; side += 2) {
                    double x = e.getX() - cos * px[1] * 0.3 * side;
                    double z = e.getZ() - sin * px[1] * 0.3 * side;
                    if (lava) {
                        e.level().addParticle(ParticleTypes.LAVA, x, py, z, 0.0, 0.0, 0.0);
                    }
                    e.level().addParticle(ParticleTypes.FLAME, x, py, z, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(WrathEffect entity) {
        return TextureAtlas.LOCATION_PARTICLES;
    }
}
