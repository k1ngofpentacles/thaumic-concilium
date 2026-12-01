package dev.movingcastle.thaumicconcilium.mixin;

import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayWidget;
import dev.movingcastle.thaumicconcilium.client.BookRecipePages;
import dev.movingcastle.thaumicconcilium.polishment.Polishment;
import dev.movingcastle.thaumicconcilium.recipe.RiftRecipe;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * S3-1: the original's Polished Infusion page and Void Permeation page on the host book's recipe display. The host has no page-type
 * extension point, so this hooks {@code RecipeDisplayWidget}:
 * <ul>
 * <li>{@code renderCrafting} (7-arg) HEAD: a rift recipe (host draws it as UNKNOWN: panel frame and result only) is drawn whole here and
 * the host's draw is cancelled; a polished infusion gets the crystal backdrop drawn first.</li>
 * <li>{@code renderCrafting} RETURN: the polishment's aspect tag beside the result.</li>
 * <li>{@code drawInfusionPage}'s call to {@code drawKindLabel}: the label key is swapped for "Polished Infusion", so the two labels never
 * overlap (the host label is drawn from a key string, so the key is the one thing replaced).</li>
 * <li>{@code hoverItemForDisplay} / {@code hoverPopupForDisplay} HEAD: hovers for the rift page and the polishment tag.</li>
 * </ul>
 * Everything {@code require = 0}: if Thaumaturge renames or moves one of these, the page loses that extra and nothing else
 * (watch on host updates: renderCrafting, drawInfusionPage, drawKindLabel, hoverItemForDisplay, hoverPopupForDisplay).
 */
@Mixin(value = RecipeDisplayWidget.class, remap = false)
public abstract class ConciliumRecipePageMixin {
    private static final String thaumicconcilium$RENDER =
            "renderCrafting(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/item/crafting/RecipeHolder;JFI)V";

    /** The polishment of the infusion page being drawn, set at the head of renderCrafting and cleared at its tail. */
    private static Polishment thaumicconcilium$polished;

    @Inject(method = thaumicconcilium$RENDER, at = @At("HEAD"), cancellable = true, require = 0)
    private static void thaumicconcilium$pageHead(GuiGraphics graphics, int x, int y, RecipeHolder<?> holder, long gameTime,
                                                   float rotation, int layer, CallbackInfo ci) {
        thaumicconcilium$polished = null;
        int cx = x + 52;
        int cy = y + 52;
        if (holder.value() instanceof RiftRecipe rift) {
            BookRecipePages.drawRift(graphics, cx, cy, rift);
            ci.cancel();
            return;
        }
        Polishment p = BookRecipePages.polishmentOf(holder);
        if (p != null) {
            thaumicconcilium$polished = p;
            BookRecipePages.drawCrystal(graphics, cx, cy);
        }
    }

    // RETURN, not TAIL: each page branch of renderCrafting returns on its own (the infusion one at bytecode 69); TAIL is only the last.
    @Inject(method = thaumicconcilium$RENDER, at = @At("RETURN"), require = 0)
    private static void thaumicconcilium$pageTail(GuiGraphics graphics, int x, int y, RecipeHolder<?> holder, long gameTime,
                                                   float rotation, int layer, CallbackInfo ci) {
        Polishment p = thaumicconcilium$polished;
        thaumicconcilium$polished = null;
        if (p != null) {
            BookRecipePages.drawTag(graphics, x + 52, y + 52, p);
        }
    }

    @ModifyArg(method = "drawInfusionPage", at = @At(value = "INVOKE", target = "drawKindLabel"), index = 4, require = 0)
    private static String thaumicconcilium$label(String key) {
        return thaumicconcilium$polished != null ? BookRecipePages.POLISHED_LABEL : key;
    }

    @Inject(method = "hoverItemForDisplay", at = @At("HEAD"), cancellable = true, require = 0)
    private static void thaumicconcilium$hoverItem(int x, int y, RecipeHolder<?> holder, double mx, double my,
                                                    CallbackInfoReturnable<RecipeDisplayWidget.ItemHit> cir) {
        if (holder.value() instanceof RiftRecipe rift) {
            Object[] hit = BookRecipePages.hoverItem(x + 52, y + 52, rift, mx, my);
            cir.setReturnValue(hit == null ? null : new RecipeDisplayWidget.ItemHit((ItemStack) hit[0], (Integer) hit[1], (Integer) hit[2]));
        }
    }

    @Inject(method = "hoverPopupForDisplay", at = @At("HEAD"), cancellable = true, require = 0)
    private static void thaumicconcilium$hoverPopup(int x, int y, RecipeHolder<?> holder, double mx, double my,
                                                     CallbackInfoReturnable<List<Component>> cir) {
        if (holder.value() instanceof RiftRecipe rift) {
            cir.setReturnValue(BookRecipePages.riftPopup(x + 52, y + 52, rift, mx, my));
            return;
        }
        Polishment p = BookRecipePages.polishmentOf(holder);
        if (p != null) {
            List<Component> tip = BookRecipePages.tagPopup(x + 52, y + 52, p, mx, my);
            if (tip != null) {
                cir.setReturnValue(tip);
            }
        }
    }
}
