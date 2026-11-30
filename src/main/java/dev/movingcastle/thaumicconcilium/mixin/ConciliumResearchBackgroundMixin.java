package dev.movingcastle.thaumicconcilium.mixin;

import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.movingcastle.thaumicconcilium.client.ResearchBackdrop;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Thaumonomicon draws a tab background by wrapping a 256-unit window over the texture (GL repeat), so a background that is not
 * seamless "quilts" while panning. TC4's {@code genResearchBackground} slid one window across a single copy instead. For this mod's
 * tab only, the host's background blit is replaced by one clamped copy whose offset follows the clamped map position linearly.
 * Other tabs and the overlay layer pass through untouched. Both injects are {@code require = 0} (the same in all five addon mods):
 * if Thaumaturge renames {@code renderBackgroundLayers} or {@code blitLegacyBackground} the tab silently falls back to the host's
 * wrapped draw. Watch both on host updates. Each mod's copy acts only on its own namespace, so the five compose.
 */
@Mixin(value = ThaumonomiconBrowserScreen.class, remap = false)
public abstract class ConciliumResearchBackgroundMixin {
    private static final String thaumicconcilium$NS = "thaumicconcilium";

    private static int thaumicconcilium$locX, thaumicconcilium$locY;
    private static int thaumicconcilium$minX, thaumicconcilium$maxX, thaumicconcilium$minY, thaumicconcilium$maxY;
    private static boolean thaumicconcilium$armed;

    @Shadow private Holder.Reference<IResearchCategory> activeCategory;
    @Shadow private float screenZoom;
    @Shadow private int guiBoundsLeft;
    @Shadow private int guiBoundsTop;
    @Shadow private int guiBoundsRight;
    @Shadow private int guiBoundsBottom;

    @Inject(method = "renderBackgroundLayers", at = @At("HEAD"), require = 0)
    private void thaumicconcilium$captureView(GuiGraphics graphics, int locX, int locY, CallbackInfo ci) {
        if (this.activeCategory != null && thaumicconcilium$NS.equals(this.activeCategory.value().background().getNamespace())) {
            thaumicconcilium$locX = locX;
            thaumicconcilium$locY = locY;
            thaumicconcilium$minX = (int) (this.guiBoundsLeft * this.screenZoom);
            thaumicconcilium$maxX = (int) (this.guiBoundsRight * this.screenZoom - 1.0F);
            thaumicconcilium$minY = (int) (this.guiBoundsTop * this.screenZoom);
            thaumicconcilium$maxY = (int) (this.guiBoundsBottom * this.screenZoom - 1.0F);
            thaumicconcilium$armed = true;
        }
    }

    @Inject(method = "blitLegacyBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private static void thaumicconcilium$clampedBackground(GuiGraphics graphics, ResourceLocation texture, int x, int y, int w, int h,
                                                           float offsetU, float offsetV, int size, CallbackInfo ci) {
        if (!texture.getNamespace().equals(thaumicconcilium$NS) || !thaumicconcilium$armed) {
            return;
        }
        thaumicconcilium$armed = false;
        final int s = 4096;
        float fw = ResearchBackdrop.window(w, w, h);
        float fh = ResearchBackdrop.window(h, w, h);
        int uW = Math.round(fw * s);
        int vH = Math.round(fh * s);
        float u = Math.min(ResearchBackdrop.start(thaumicconcilium$locX, thaumicconcilium$minX, thaumicconcilium$maxX, fw) * s, s - uW);
        float v = Math.min(ResearchBackdrop.start(thaumicconcilium$locY, thaumicconcilium$minY, thaumicconcilium$maxY, fh) * s, s - vH);
        RenderSystem.enableBlend();
        graphics.blit(texture, x, y, w, h, u, v, uW, vH, s, s);
        ci.cancel();
    }
}
