package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.recipe.IInfusionRecipe;
import com.leclowndu93150.thaumaturge.client.render.aspect.AspectTagRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.polishment.Polishment;
import dev.movingcastle.thaumicconcilium.recipe.RiftRecipe;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * The client half of {@code ConciliumRecipePageMixin} (S3-1): the Polished Infusion extras and the whole Void Permeation page, drawn on
 * the host book's recipe page. The mixin only forwards here, so a host update that moves the hooks loses the extras and nothing else.
 * The polishment of the shown infusion is looked up once per recipe and cached (the book asks for it on every frame).
 */
public final class BookRecipePages {
    private static final ResourceLocation CRYSTAL = ThaumicConcilium.id("textures/gui/crystal_book.png");
    private static final ResourceLocation RIFT = ThaumicConcilium.id("textures/gui/rift_book.png");
    public static final String POLISHED_LABEL = "gui.thaumicconcilium.polished_infusion";
    public static final String RIFT_LABEL = "gui.thaumicconcilium.void_permeation";

    private static Object cachedRecipe;
    private static Object cachedRegistries;
    @Nullable
    private static Polishment cachedPolishment;
    @Nullable
    private static Holder<IAspect> cachedAspect;

    private BookRecipePages() {
    }

    /** The polishment of an infusion recipe's result, or null (cached for the last recipe shown). */
    @Nullable
    public static Polishment polishmentOf(RecipeHolder<?> holder) {
        Recipe<?> value = holder.value();
        if (!(value instanceof IInfusionRecipe infusion)) {
            return null;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        HolderLookup.Provider registries = mc.level.registryAccess();
        if (cachedRecipe != value || cachedRegistries != registries) {
            cachedRecipe = value;
            cachedRegistries = registries;
            cachedPolishment = Polishment.find(registries, infusion.resultItem());
            cachedAspect = cachedPolishment == null ? null : aspect(cachedPolishment.aspect());
        }
        return cachedPolishment;
    }

    @Nullable
    private static Holder<IAspect> aspect(ResourceLocation id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        return mc.level.registryAccess().lookupOrThrow(IAspect.REGISTRY_KEY)
                .get(ResourceKey.create(IAspect.REGISTRY_KEY, id)).map(h -> (Holder<IAspect>) h).orElse(null);
    }

    // ------------------------------------------------------------------------------------------------------ polished infusion

    /** Before the host draws: the crystal backdrop. */
    public static void drawCrystal(GuiGraphics graphics, int cx, int cy) {
        int[] p = BookPageLayout.crystalPicture(cx, cy);
        drawPicture(graphics, CRYSTAL, p[0], p[1]);
    }

    /** After the host draws: the polishment's aspect tag beside the result. */
    public static void drawTag(GuiGraphics graphics, int cx, int cy, Polishment p) {
        if (cachedAspect != null) {
            int[] t = BookPageLayout.polishTag(cx, cy);
            AspectTagRenderer.render(graphics, Minecraft.getInstance().font, t[0], t[1], cachedAspect, p.amount());
        }
    }

    @Nullable
    public static List<Component> tagPopup(int cx, int cy, Polishment p, double mx, double my) {
        int[] t = BookPageLayout.polishTag(cx, cy);
        if (cachedAspect != null && hit(t[0], t[1], mx, my)) {
            return List.of(AspectComponents.name(cachedAspect), AspectComponents.description(cachedAspect));
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------ void permeation

    public static void drawRift(GuiGraphics graphics, int cx, int cy, RiftRecipe recipe) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        Component label = Component.translatable(RIFT_LABEL);
        graphics.drawString(font, label, cx - font.width(label) / 2, BookPageLayout.headerY(cy), BookPageLayout.LABEL_COLOR, false);
        int[] pic = BookPageLayout.riftPicture(cx, cy);
        drawPicture(graphics, RIFT, pic[0], pic[1]);
        List<RiftRecipe.AspectAmount> sorted = sorted(recipe);
        for (int i = 0; i < sorted.size(); i++) {
            Holder<IAspect> aspect = aspect(sorted.get(i).aspect());
            if (aspect != null) {
                int[] cell = BookPageLayout.riftAspectCell(cx, cy, i, sorted.size());
                AspectTagRenderer.render(graphics, font, cell[0], cell[1], aspect, sorted.get(i).amount());
            }
        }
        int[] result = BookPageLayout.riftResult(cx, cy);
        drawStack(graphics, font, recipe.result(), result[0], result[1]);
        ItemStack catalyst = catalystOf(recipe);
        if (!catalyst.isEmpty()) {
            int[] cat = BookPageLayout.riftCatalyst(cx, cy);
            drawStack(graphics, font, catalyst, cat[0], cat[1]);
        }
    }

    /** The item under the mouse as {x, y, which}: the stack and its corner, or null. */
    @Nullable
    public static Object[] hoverItem(int cx, int cy, RiftRecipe recipe, double mx, double my) {
        int[] result = BookPageLayout.riftResult(cx, cy);
        if (hit(result[0], result[1], mx, my) && !recipe.result().isEmpty()) {
            return new Object[] {recipe.result(), result[0], result[1]};
        }
        int[] cat = BookPageLayout.riftCatalyst(cx, cy);
        ItemStack catalyst = catalystOf(recipe);
        if (hit(cat[0], cat[1], mx, my) && !catalyst.isEmpty()) {
            return new Object[] {catalyst, cat[0], cat[1]};
        }
        return null;
    }

    @Nullable
    public static List<Component> riftPopup(int cx, int cy, RiftRecipe recipe, double mx, double my) {
        List<RiftRecipe.AspectAmount> sorted = sorted(recipe);
        for (int i = 0; i < sorted.size(); i++) {
            int[] cell = BookPageLayout.riftAspectCell(cx, cy, i, sorted.size());
            if (hit(cell[0], cell[1], mx, my)) {
                Holder<IAspect> aspect = aspect(sorted.get(i).aspect());
                if (aspect != null) {
                    return new ArrayList<>(List.of(AspectComponents.name(aspect), AspectComponents.description(aspect)));
                }
            }
        }
        return null;
    }

    private static List<RiftRecipe.AspectAmount> sorted(RiftRecipe recipe) {
        return recipe.aspects().stream().sorted(Comparator.comparing(a -> a.aspect().toString())).toList();
    }

    private static ItemStack catalystOf(RiftRecipe recipe) {
        Ingredient ingredient = recipe.catalyst();
        ItemStack[] items = ingredient.getItems();
        if (items.length == 0) {
            return ItemStack.EMPTY;
        }
        return items[(int) Math.floorMod(System.currentTimeMillis() / 1000L, (long) items.length)];
    }

    // ------------------------------------------------------------------------------------------------------ drawing helpers

    /** A 256x256 picture at half scale with its top-left at (x, y), alpha-blended (the original's glScalef(0.5) blit). */
    private static void drawPicture(GuiGraphics graphics, ResourceLocation texture, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate((float) x, (float) y, 0.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        RenderSystem.enableBlend();
        graphics.blit(texture, 0, 0, 0, 0, 256, 256, 256, 256);
        graphics.pose().popPose();
    }

    private static void drawStack(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(font, stack, x, y);
    }

    private static boolean hit(int x, int y, double mx, double my) {
        return mx >= x && my >= y && mx < x + 16 && my < y + 16;
    }
}
