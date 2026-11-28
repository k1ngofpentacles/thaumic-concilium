package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.movingcastle.thaumicconcilium.block.RedPoweredMindBlockEntity;
import dev.movingcastle.thaumicconcilium.entity.mob.RedPoweredMind;
import dev.movingcastle.thaumicconcilium.registry.TCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * The three ways the Red-Powered Mind is drawn (originals: {@code RedPoweredMindTileRenderer}, {@code RedPoweredMindBlockRenderer}'s
 * inventory pass and {@code RedPoweredMindRender}): the block entity (brain turning towards the nearest player), the block item
 * (the same drawing, facing front, turned 90 degrees as the original's inventory pass did) and the creature (with its cord).
 */
public final class RedPoweredMindRenderer implements BlockEntityRenderer<RedPoweredMindBlockEntity> {
    private final RedPoweredMindModel model;

    public RedPoweredMindRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new RedPoweredMindModel(context.getModelSet());
    }

    @Override
    public void render(RedPoweredMindBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float turn = Mth.wrapDegrees((be.rota - be.rotb) * Mth.RAD_TO_DEG);
        float yaw = be.rotb * Mth.RAD_TO_DEG + turn * partialTick;
        float time = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.tickCount + partialTick : 0.0F;
        this.model.draw(pose, buffers, light, overlay, yaw, time, false, true);
    }

    /** Original: render box one block around the block, one below and two above. */
    @Override
    public AABB getRenderBoundingBox(RedPoweredMindBlockEntity be) {
        return new AABB(be.getBlockPos().getX(), be.getBlockPos().getY() - 1.0, be.getBlockPos().getZ(),
                be.getBlockPos().getX() + 1.0, be.getBlockPos().getY() + 2.0, be.getBlockPos().getZ() + 1.0);
    }

    /** The creature, as drawn in the vat. */
    public static final class Creature extends EntityRenderer<RedPoweredMind> {
        private final RedPoweredMindModel model;

        public Creature(EntityRendererProvider.Context context) {
            super(context);
            this.model = new RedPoweredMindModel(context.getModelSet());
        }

        @Override
        public void render(RedPoweredMind entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
            this.model.draw(pose, buffers, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0.0F,
                    entity.tickCount + partialTick, true, false);
        }

        @Override
        public ResourceLocation getTextureLocation(RedPoweredMind entity) {
            return RedPoweredMindModel.TEXTURE;
        }
    }

    /** The block item: builtin/entity model, drawn here. */
    public static final class Item extends BlockEntityWithoutLevelRenderer {
        private static Item instance;
        private final RedPoweredMindModel model;

        private Item() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            this.model = new RedPoweredMindModel(Minecraft.getInstance().getEntityModels());
        }

        public static Item get() {
            if (instance == null) {
                instance = new Item();
            }
            return instance;
        }

        public static final class Extensions implements IClientItemExtensions {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return Item.get();
            }
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (!stack.is(TCItems.RED_POWERED_MIND.get())) {
                return;
            }
            float time = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.tickCount : 0.0F;
            pose.pushPose();
            // Original inventory pass: turn 90 degrees about the block's middle, then draw the tile with no yaw.
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
            pose.translate(-0.5F, -0.5F, -0.5F);
            this.model.draw(pose, buffers, light, overlay, 0.0F, time, false, true);
            pose.popPose();
        }
    }
}
