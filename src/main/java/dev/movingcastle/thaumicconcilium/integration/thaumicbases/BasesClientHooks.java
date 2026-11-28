package dev.movingcastle.thaumicconcilium.integration.thaumicbases;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletApi;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletKind;
import dev.movingcastle.thaumicbases.api.bracelet.client.BraceletBandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/** Client side of the Thaumic Bases hooks: the band for Concilium's drum first-person hands. Loaded only with Bases. */
public final class BasesClientHooks {
    private BasesClientHooks() {
    }

    public static void drawBand(ItemStack bracelet, PoseStack pose, MultiBufferSource buffers, HumanoidArm arm, boolean slim,
                                int light) {
        BraceletKind kind = BraceletApi.kindOf(bracelet);
        if (kind != null) {
            BraceletBandRenderer.draw(pose, buffers, kind, arm, slim, light, BraceletBandRenderer.gemColor(bracelet));
        }
    }
}
