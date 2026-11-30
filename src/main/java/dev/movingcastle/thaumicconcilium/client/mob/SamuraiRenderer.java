package dev.movingcastle.thaumicconcilium.client.mob;

import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.content.wands.WandParts;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.mob.CrimsonPaladin;
import dev.movingcastle.thaumicconcilium.entity.mob.Samurai;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.HumanoidArm;

/**
 * The Paranoid Warrior. PROVISIONAL(S1-look): the body is Thaumaturge's biped in the Thaumaturge texture, the armour is the host's
 * Fortress armour for all three metals, the sword is the host's thaumium sword and there is no scabbard; the chief's look round
 * replaces the katana, the scabbard and the void and shadow textures.
 */
public final class SamuraiRenderer extends HumanoidMobRenderer<Samurai, HumanoidModel<Samurai>> {
    private static final ResourceLocation TEXTURE = ThaumicConcilium.id("textures/entity/thaumaturge.png");

    public SamuraiRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(TCModelLayers.THAUMATURGE)), 0.5F);
        addLayer(new SamuraiArmorLayer(this, context));
        addLayer(new HeldLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Samurai entity) {
        return TEXTURE;
    }

    /** Render-only held item, from the synched health and anger: the wand at a third of its health or less, the sword when angry. */
    private static final class HeldLayer extends RenderLayer<Samurai, HumanoidModel<Samurai>> {
        private static ItemStack wand;
        private static ItemStack sword;

        HeldLayer(RenderLayerParent<Samurai, HumanoidModel<Samurai>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Samurai samurai, float limbSwing, float limbSwingAmount,
                           float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack stack;
            if (samurai.getHealth() < samurai.getMaxHealth() / 3.0F) {
                stack = wand();
            } else if (samurai.anger() != 0) {
                stack = sword();
            } else {
                return;
            }
            pose.pushPose();
            getParentModel().translateToHand(HumanoidArm.RIGHT, pose);
            pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            pose.translate(1 / 16.0F, 0.125F, -0.625F);
            Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(samurai, stack,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pose, buffers, light);
            pose.popPose();
        }

        private static ItemStack sword() {
            if (sword == null) {
                sword = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("thaumaturge", "thaumium_sword")));
                if (sword.isEmpty()) {
                    sword = new ItemStack(Items.IRON_SWORD);
                }
            }
            return sword;
        }

        /** The Paladin's staff recipe, with Forbidden Magic's profane rod and a crimson or cloth cap where they exist. */
        private static ItemStack wand() {
            if (wand == null) {
                wand = CrimsonPaladin.staff();
                WandRod rod = null;
                for (ResourceLocation key : TTWandParts.rods().keySet()) {
                    if (key.getPath().equals("profane_rod") || key.getPath().contains("profane")) {
                        rod = TTWandParts.rods().get(key);
                        break;
                    }
                }
                WandCap cap = null;
                for (ResourceLocation key : TTWandParts.caps().keySet()) {
                    if (key.getPath().contains("crimson") || key.getPath().contains("cloth")) {
                        cap = TTWandParts.caps().get(key);
                        break;
                    }
                }
                WandParts base = wand.get(TTDataComponents.WAND_PARTS.get());
                if (base != null && (rod != null || cap != null)) {
                    wand.set(TTDataComponents.WAND_PARTS.get(), new WandParts(cap != null ? cap : base.cap(), rod != null ? rod : base.rod(), false));
                }
            }
            return wand;
        }
    }
}
