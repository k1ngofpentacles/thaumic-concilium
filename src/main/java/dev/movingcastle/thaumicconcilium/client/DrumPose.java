package dev.movingcastle.thaumicconcilium.client;

import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * Third person: the drum held on one forearm, and beaten by the other hand while it is played. One two-handed
 * {@link HumanoidModel.ArmPose} (added through {@code META-INF/enumextensions.json}); its transformer gets the hold arm
 * and sets both arms. The math is in {@link DrumBeat}; {@link #apply} is shared with the Thaumaturge mobs
 * ({@code client/mob/ThaumaturgeRenderer}).
 */
public final class DrumPose {
    public static final EnumProxy<HumanoidModel.ArmPose> HOLD = new EnumProxy<>(HumanoidModel.ArmPose.class,
            true, (IArmPoseTransformer) DrumPose::fromPlayerModel);

    private DrumPose() {
    }

    /** The extension for both drums: the pose, except while swimming, crawling or gliding (vanilla's own then). */
    public static final class Extensions implements IClientItemExtensions {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            if (entity.isSwimming() || entity.isVisuallyCrawling() || entity.isFallFlying()) {
                return null;
            }
            return HOLD.getValue();
        }
    }

    private static InteractionHand handOf(LivingEntity e, HumanoidArm arm) {
        return arm == e.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    private static void fromPlayerModel(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        float pt = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        InteractionHand hold = handOf(entity, arm);
        boolean playing = entity.isUsingItem() && entity.getUsedItemHand() == hold
                && entity.getUseItem().getItem() instanceof ThaumaturgeDrum && canStrike(entity, hold);
        apply(model, entity, arm, entity.getTicksUsingItem() + pt, playing);
    }

    /** Whether the other hand may beat the drum: empty, or (drum in the off hand) a casting bracelet in the main hand. */
    public static boolean canStrike(LivingEntity e, InteractionHand hold) {
        ItemStack other = e.getItemInHand(hold == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        return other.isEmpty() || (hold == InteractionHand.OFF_HAND && ThaumicBasesCompat.isBracelet(other));
    }

    /**
     * Pose the model. The rows are absolute; yRot and zRot are mirrored when the hold arm is the right one. Not playing:
     * the hold arm only.
     *
     * @param t the beat clock: use ticks plus partial tick (a mob that is not using the drum passes its age in ticks)
     */
    public static void apply(HumanoidModel<?> model, LivingEntity e, HumanoidArm holdArm, float t, boolean playing) {
        float m = holdArm == HumanoidArm.LEFT ? 1.0F : -1.0F;
        ModelPart hold = holdArm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        ModelPart strike = holdArm == HumanoidArm.RIGHT ? model.leftArm : model.rightArm;
        float[] a = new float[3];
        boolean mob = !(e instanceof net.minecraft.world.entity.player.Player);
        float[] o = DrumBeat.MOB;
        DrumBeat.hold(t, playing, m, a);
        hold.xRot = a[0] + (mob ? (float) Math.toRadians(o[2]) : 0.0F);
        hold.yRot = a[1] + (mob ? (float) Math.toRadians(o[3]) * m : 0.0F);
        hold.zRot = a[2] + (mob ? (float) Math.toRadians(o[4]) * m : 0.0F);
        if (!playing) {
            return;
        }
        float[] vanilla = {strike.xRot, strike.yRot, strike.zRot};
        DrumBeat.strike(t, m, vanilla, a);
        strike.xRot = a[0] + (mob ? (float) Math.toRadians(o[0]) : 0.0F);
        strike.yRot = a[1] + (mob ? (float) Math.toRadians(o[1]) * m : 0.0F);
        strike.zRot = a[2];
        float nod = DrumBeat.nod(t);
        model.head.xRot += nod;
        model.hat.xRot += nod;
    }

    /** For the mob model: the hand holding a drum, or null. The main hand wins. */
    public static InteractionHand holdingHand(LivingEntity e) {
        if (e.getMainHandItem().getItem() instanceof ThaumaturgeDrum) {
            return InteractionHand.MAIN_HAND;
        }
        return e.getOffhandItem().getItem() instanceof ThaumaturgeDrum ? InteractionHand.OFF_HAND : null;
    }
}
