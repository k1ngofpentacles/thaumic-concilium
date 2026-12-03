package dev.movingcastle.thaumicconcilium.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.entity.FaeCage;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The fae cage, PROVISIONAL(c4a-look): a stand-in. The vanilla iron bars block model drawn as four walls and a roof over a dark oak
 * slab floor, through the block renderer. No new textures. The real look is the cage in the look request
 * {@code docs/consults/concilium-fae-look.md} (Fable, via the chief).
 */
public class FaeCageRenderer extends EntityRenderer<FaeCage> {
    private static final BlockState BARS_X = Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
    private static final BlockState BARS_Z = Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
    private static final BlockState FLOOR = Blocks.DARK_OAK_SLAB.defaultBlockState();
    private final BlockRenderDispatcher blocks;

    public FaeCageRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockRenderDispatcher();
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(FaeCage cage, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.scale(1.4F, 1.4F, 1.4F);
        int o = OverlayTexture.NO_OVERLAY;
        // floor: a slab squashed to a plank
        pose.pushPose();
        pose.translate(-0.5F, 0.0F, -0.5F);
        pose.scale(1.0F, 0.4F, 1.0F);
        blocks.renderSingleBlock(FLOOR, pose, buffers, light, o);
        pose.popPose();
        int open = cage.openState();   // 0 closed, 1 open (front wall left out), 2 broken (no bars; the floor stays)
        if (open == 2) {
            pose.popPose();
            return;
        }
        // walls: north and south panes run along x, west and east along z
        wall(pose, buffers, light, BARS_X, -0.5F, 0.1F, -1.0F);
        if (open == 0) {
            wall(pose, buffers, light, BARS_X, -0.5F, 0.1F, 0.0F);
        }
        wall(pose, buffers, light, BARS_Z, -1.0F, 0.1F, -0.5F);
        wall(pose, buffers, light, BARS_Z, 0.0F, 0.1F, -0.5F);
        // roof: a straight pane laid flat
        pose.pushPose();
        pose.translate(0.0F, 1.0F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.translate(-0.5F, -0.5F, -0.5F);
        blocks.renderSingleBlock(BARS_X, pose, buffers, light, o);
        pose.popPose();
        pose.popPose();
    }

    private void wall(PoseStack pose, MultiBufferSource buffers, int light, BlockState state, float x, float y, float z) {
        pose.pushPose();
        pose.translate(x, y, z);
        blocks.renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FaeCage cage) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
