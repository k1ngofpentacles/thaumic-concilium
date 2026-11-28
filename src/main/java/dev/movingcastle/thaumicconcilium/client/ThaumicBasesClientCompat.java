package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import dev.movingcastle.thaumicconcilium.integration.thaumicbases.BasesClientHooks;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/** The client's door to Thaumic Bases' bracelet renderer (B2); a no-op without Bases. */
public final class ThaumicBasesClientCompat {
    private ThaumicBasesClientCompat() {
    }

    /** U-3: registers the Dope Squid's renderer when Bases is present. */
    public static void registerRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        if (ThaumicBasesCompat.BASES) {
            BasesClientHooks.registerRenderers(event, dev.movingcastle.thaumicconcilium.registry.TCEntities.DOPE_SQUID.get());
        }
    }

    /** Draws the bracelet's band on the arm the pose stack is at; nothing when the stack is no bracelet. */
    public static void drawBand(ItemStack bracelet, PoseStack pose, MultiBufferSource buffers, HumanoidArm arm, boolean slim,
                                int light) {
        if (ThaumicBasesCompat.BASES && ThaumicBasesCompat.isBracelet(bracelet)) {
            BasesClientHooks.drawBand(bracelet, pose, buffers, arm, slim, light);
        }
    }
}
