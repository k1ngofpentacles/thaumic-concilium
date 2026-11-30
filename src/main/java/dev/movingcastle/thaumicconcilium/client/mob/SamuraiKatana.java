package dev.movingcastle.thaumicconcilium.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;

/**
 * The Paranoid Warrior's katana and scabbard: our own model and art (the original drew Tainted Magic's, which is not ours to copy),
 * render-only, three metals. Texture layout: {@code tools/gen_samurai_look.py}, which mirrors the boxes below.
 *
 * <p>The object: a single-edged, gently curved blade about half the wearer's height, a small flat guard, a cord-wrapped grip long
 * enough for two hands, and a lacquered wooden scabbard with a cord knob. It is worn at the left hip, thrust through the belt,
 * edge up: the mouth sits by the resting left hand, the grip points forward and up, the scabbard's end hangs back and down
 * (the original's 55 degree tilt). Drawn, it is held in the right fist with the edge away from the wielder.
 *
 * <p>Model units are half pixels (the parts are drawn at scale 0.5): the guard is the origin, the blade runs toward -y, the grip
 * toward +y, the cutting edge looks to -z and the back of the blade to +z.
 */
final class SamuraiKatana {
    private static final String[] METALS = {"thaumium", "void", "shadow"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[METALS.length];

    /** Scale of the half-pixel model. */
    private static final float SCALE = 0.5F;
    /** Bend between two blade or scabbard sections, toward the back of the blade (radians). */
    private static final float CURVE = -0.07F;

    /** Scabbard mouth in body space (model pixels: +x the mob's left, +y down, -z ahead). */
    private static final float HIP_X = 5.7F, HIP_Y = 10.2F, HIP_Z = -3.1F;
    /** The original's tilt: the scabbard's end hangs this far from straight down, to the back. */
    private static final float HIP_TILT = 55.0F;
    /** The end swings this far outward, so the scabbard clears the leg plates. */
    private static final float HIP_SPLAY = 7.0F;

    /** Middle of the fist in arm space (model pixels from the shoulder joint). */
    private static final float HAND_X = -1.0F, HAND_Y = 10.0F, HAND_Z = -2.0F;
    /** The drawn blade rises this far above level ahead of a hanging arm. */
    private static final float HELD_RISE = 40.0F;
    /** Where the fist closes on the grip, in half pixels from the guard. */
    private static final float GRIP = 2.5F;

    private static final ModelPart HILT;
    private static final ModelPart BLADE;
    private static final ModelPart SCABBARD;

    static {
        for (int i = 0; i < METALS.length; i++) {
            TEXTURES[i] = ThaumicConcilium.id("textures/entity/samurai/katana_" + METALS[i] + ".png");
        }
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hilt", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 1.0F, 5.0F)
                .texOffs(0, 19).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(10, 19).addBox(-1.0F, 11.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.35F))
                .texOffs(22, 0).addBox(-0.5F, -2.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.2F)), PartPose.ZERO);

        PartDefinition blade = root.addOrReplaceChild("blade", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -9.0F, -2.0F, 1.0F, 9.0F, 2.0F), PartPose.offset(0.0F, -2.0F, 1.0F));
        for (int i = 0; i < 2; i++) {
            blade = blade.addOrReplaceChild("next", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-0.5F, -9.0F, -2.0F, 1.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, CURVE, 0.0F, 0.0F));
        }
        blade.addOrReplaceChild("point", CubeListBuilder.create()
                .texOffs(8, 0).addBox(-0.5F, -5.0F, -2.0F, 1.0F, 5.0F, 2.0F)
                .texOffs(16, 0).addBox(-0.5F, -7.0F, -1.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, CURVE, 0.0F, 0.0F));

        PartDefinition scabbard = root.addOrReplaceChild("scabbard", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-1.0F, -9.0F, -3.0F, 2.0F, 9.0F, 3.0F)
                .texOffs(44, 13).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.3F))
                .texOffs(32, 19).addBox(-1.0F, -6.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.2F))
                .texOffs(44, 19).addBox(1.0F, -6.5F, -2.0F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 1.5F));
        for (int i = 0; i < 3; i++) {
            CubeListBuilder cubes = CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -9.0F, -3.0F, 2.0F, 9.0F, 3.0F);
            if (i == 2) {
                cubes.texOffs(32, 13).addBox(-1.0F, -10.0F, -3.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.25F));
            }
            scabbard = scabbard.addOrReplaceChild("next", cubes, PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, CURVE, 0.0F, 0.0F));
        }
        ModelPart baked = LayerDefinition.create(mesh, 64, 32).bakeRoot();
        HILT = baked.getChild("hilt");
        BLADE = baked.getChild("blade");
        SCABBARD = baked.getChild("scabbard");
    }

    private SamuraiKatana() {
    }

    private static VertexConsumer buffer(MultiBufferSource buffers, int variant) {
        return buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURES[Math.floorMod(variant, TEXTURES.length)]));
    }

    /** The scabbard at the left hip, with the katana's hilt at its mouth when {@code sheathed}. */
    static void renderAtHip(HumanoidModel<?> model, PoseStack pose, MultiBufferSource buffers, int light, int overlay, int variant, boolean sheathed) {
        pose.pushPose();
        model.body.translateAndRotate(pose);
        pose.translate(HIP_X / 16.0F, HIP_Y / 16.0F, HIP_Z / 16.0F);
        pose.mulPose(Axis.YP.rotationDegrees(HIP_SPLAY));
        pose.mulPose(Axis.XP.rotationDegrees(180.0F + HIP_TILT));
        pose.scale(SCALE, SCALE, SCALE);
        VertexConsumer consumer = buffer(buffers, variant);
        SCABBARD.render(pose, consumer, light, overlay);
        if (sheathed) {
            HILT.render(pose, consumer, light, overlay);
        }
        pose.popPose();
    }

    /** The drawn katana in the right fist. */
    static void renderInHand(HumanoidModel<?> model, PoseStack pose, MultiBufferSource buffers, int light, int overlay, int variant) {
        pose.pushPose();
        model.translateToHand(HumanoidArm.RIGHT, pose);
        pose.translate(HAND_X / 16.0F, HAND_Y / 16.0F, HAND_Z / 16.0F);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F - HELD_RISE));
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0.0F, -GRIP / 16.0F, 0.0F);
        VertexConsumer consumer = buffer(buffers, variant);
        HILT.render(pose, consumer, light, overlay);
        BLADE.render(pose, consumer, light, overlay);
        pose.popPose();
    }
}
