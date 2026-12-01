package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.content.particle.LightningFlashParticleOptions;
import com.leclowndu93150.thaumaturge.content.particle.ShieldSparkParticleOptions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import dev.movingcastle.thaumicconcilium.network.BashFxPayload;
import dev.movingcastle.thaumicconcilium.spell.Bash;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.common.ItemAbilities;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The Bash look (design: docs/design/s5-bash-design.md, "Look contract (S5b)"): the four hooks the payload handler calls on
 * the client thread, what a client remembers of each running bash, and everything drawn from it. Keys and curves:
 * {@link BashKeys}; the wave and the ward on the shield's face: {@link BashWave}.
 *
 * <p>While a bash shows, the caster's off-hand shield is drawn here, not by the game: on a frame keyed from vanilla's block
 * guard (dash, thrust), then blended into the live hand-attached frame, lowered further while the shield is forced down.
 * <ul>
 *   <li><b>Third person.</b> {@link #before} (the player's render, before the model is posed) samples the pose, gives the off
 *       arm our arm pose, leans the whole model into the run and takes the shield out of the off hand for the length of the
 *       render (the held-item layer would draw a second, edge-on copy; a foreign shield's model cannot be given an override);
 *       {@link #after} puts it back. {@link #armPose} (inside {@code setupAnim}) twists the body, works the shield's frame out
 *       of the model and aims the arm at the grip. {@link #third} (from {@code GuardFx.Layer}) draws the shield and its ward.</li>
 *   <li><b>First person.</b> {@link #hand} takes the off hand over and draws the same sequence in view space.</li>
 * </ul>
 * Nothing runs for a client with no bash in sight: every handler leaves on an empty map. The "cannot bash" cue reads the
 * local player only ({@link #cue}).
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID, value = Dist.CLIENT)
public final class BashFx {
    private BashFx() {
    }

    /** The off arm's pose while a bash shows (META-INF/enumextensions.json). */
    public static final EnumProxy<HumanoidModel.ArmPose> ARM = new EnumProxy<>(HumanoidModel.ArmPose.class, false,
            (IArmPoseTransformer) BashFx::armPose);

    private static final float PX = 1.0F / 16.0F;
    /** Vanilla's block guard: the arm's pitch and its turn inward. */
    private static final float GUARD_PITCH = -0.9424779F;
    private static final float GUARD_YAW = 0.5235988F;
    /** Vanilla adds this to both arms of a crouching model after the arm poses ran. */
    private static final float CROUCH_PITCH = 0.4F;
    /** The shield's grip in its own frame: the handle's middle, behind the plate. */
    private static final float GRIP_Z = -3.0F * PX;
    /** The viewer's own shield fills a third of the screen: its ward is this much fainter. */
    private static final float OWN_GAIN = 0.5F;
    private static final float OWN_WAVE = 0.6F;
    /**
     * The blocking display of Thaumaturge's shields (the only ones a shield focus takes; models/item/thaumium_shield_blocking.json,
     * vanilla's but for one height: rotation in degrees, translation in px), for a
     * bash whose caster was not seen with the shield up when it began (the caster's own blocking model is used when it was).
     */
    private static final ItemTransform BLOCK_THIRD_RIGHT = display(45.0F, 155.0F, 0.0F, -3.49F, 11.0F, -2.0F, 1.0F);
    private static final ItemTransform BLOCK_THIRD_LEFT = display(45.0F, 155.0F, 0.0F, 11.51F, 7.0F, 2.5F, 1.0F);
    private static final ItemTransform BLOCK_FIRST_RIGHT = display(0.0F, 180.0F, -5.0F, -15.0F, 3.25F, -11.0F, 1.25F);
    private static final ItemTransform BLOCK_FIRST_LEFT = display(0.0F, 180.0F, -5.0F, 5.0F, 5.0F, -11.0F, 1.25F);

    private static ItemTransform display(float rx, float ry, float rz, float tx, float ty, float tz, float scale) {
        return new ItemTransform(new Vector3f(rx, ry, rz), new Vector3f(tx * PX, ty * PX, tz * PX), new Vector3f(scale, scale, scale));
    }

    /** One running bash, as this client saw it. Times are the client's game time at the message's arrival. */
    private static final class Running {
        boolean wide;
        double startAt;
        int dashTicks;
        float dirX, dirZ;
        double endAt = Double.NaN;
        /** The dash was cancelled while its caster lives (S5b-12): no shove, no forced shield-down, so no thrust, wave or stays-down. */
        boolean cancelled;
        double shoveAt = -1.0E9;
        Vec3 waveOrigin = Vec3.ZERO;
        float axisX, axisZ, halfAngle, reach, from;
        /** The shield's model with the guard up, when the caster was seen blocking at the start. */
        BakedModel guardModel;
        final BashKeys.Pose pose = new BashKeys.Pose();
        /** Third person: the keyed shield frame in model space, worked out in {@link #armPose} for {@link #third}. */
        final Matrix4f frame = new Matrix4f();
        ItemStack stack = ItemStack.EMPTY;
        boolean left;
    }

    private static final Map<Integer, Running> BASHES = new HashMap<>();
    private static double refusedAt = -1.0E9;
    /** Between {@link #before} and {@link #after}: the bash being drawn, its player and the shield taken out of the off hand. */
    private static Running drawing;
    private static Player drawingPlayer;
    // scratch (render thread only)
    private static final Matrix4f M = new Matrix4f();
    private static final Vector3f T0 = new Vector3f();
    private static final Vector3f T1 = new Vector3f();
    private static final Vector3f S0 = new Vector3f();
    private static final Vector3f S1 = new Vector3f();
    private static final Quaternionf Q0 = new Quaternionf();
    private static final Quaternionf Q1 = new Quaternionf();
    private static final Vector3f GRIP = new Vector3f();

    // ------------------------------------------------------------------------------ the four hooks

    public static void bashStart(int casterId, boolean wide, long startTick, Vec3 origin, Vec3 dir, float plannedDistance, int dashTicks) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        Running b = new Running();
        b.wide = wide;
        b.startAt = level.getGameTime();
        b.dashTicks = dashTicks;
        b.dirX = (float) dir.x;
        b.dirZ = (float) dir.z;
        if (level.getEntity(casterId) instanceof LivingEntity caster && Bash.isRaised(caster)) {
            b.guardModel = mc.getItemRenderer().getModel(caster.getUseItem(), level, caster, caster.getId());
        }
        BASHES.put(casterId, b);
        ShieldSounds.at(casterId, ShieldSounds.BASH_START);
        ShieldSounds.at(casterId, ShieldSounds.BASH_WIND);
    }

    public static void bashShove(int casterId, int targetId, long tick, boolean atCone) {
        ClientLevel level = Minecraft.getInstance().level;
        Running b = BASHES.get(casterId);
        if (level == null || b == null) {
            return;
        }
        if (!atCone) {
            b.shoveAt = level.getGameTime();
        }
        if (level.getEntity(targetId) instanceof LivingEntity target) {
            ShieldSounds.at(target, ShieldSounds.BASH_SHOVE);
            Vec3 at = target.position().add(0.0, target.getBbHeight() * 0.55, 0.0);
            double r = target.getBbWidth() * 0.5;
            for (int i = 0; i < 5; i++) {
                level.addParticle(new ShieldSparkParticleOptions(GuardFxState.WARD_COLOR, 0.8F, 0.5F, 6, i, true),
                        at.x + (level.random.nextDouble() * 2.0 - 1.0) * r, at.y + (level.random.nextDouble() * 2.0 - 1.0) * 0.4,
                        at.z + (level.random.nextDouble() * 2.0 - 1.0) * r, 0.0, 0.0, 0.0);
            }
        }
    }

    public static void bashEnd(int casterId, long tick, Vec3 endPos, boolean stoppedEarly, Vec3 coneApex, Vec3 coneAxis,
                               float halfAngleDeg, float reach, boolean cancelled) {
        ClientLevel level = Minecraft.getInstance().level;
        Running b = BASHES.get(casterId);
        if (level == null || b == null) {
            return;
        }
        b.endAt = level.getGameTime();
        b.cancelled = cancelled;
        if (cancelled) {
            return;   // the server shoved nothing and left the shield alone: the pose only eases back to the hand
        }
        // the apex is at eye height behind the caster (the middle of the dash); the wall stands on the caster's feet
        b.waveOrigin = new Vec3(coneApex.x, endPos.y, coneApex.z);
        b.axisX = (float) coneAxis.x;
        b.axisZ = (float) coneAxis.z;
        b.halfAngle = halfAngleDeg;
        b.reach = reach;
        double dx = endPos.x - coneApex.x;
        double dz = endPos.z - coneApex.z;
        b.from = (float) Math.sqrt(dx * dx + dz * dz) + BashKeys.WAVE_LEAVES;
        ShieldSounds.at(casterId, ShieldSounds.BASH_CONE);
        if (level.getEntity(casterId) instanceof LivingEntity caster) {
            boolean own = GuardFx.ownFirstPerson(caster);
            Vec3 at = GuardFx.shieldPoint(caster);
            level.addParticle(new LightningFlashParticleOptions(0xFF000000 | GuardFxState.WARD_HOT, 0.9F, own ? 3.0F : 6.0F), at.x, at.y, at.z, 0.0, 0.0, 0.0);
            GuardFx.shards(level, level.getRandom(), at, new Vec3(coneAxis.x, 0.0, coneAxis.z), own ? 4 : 10, GuardFxState.WARD_COLOR, 4, 4);
        }
    }

    public static void bashRefused(int casterId, BashFxPayload.Reason reason) {
        ClientLevel level = Minecraft.getInstance().level;
        ShieldSounds.at(casterId, ShieldSounds.REFUSED);
        if (level != null && reason == BashFxPayload.Reason.LETHAL_FALL) {
            refusedAt = level.getGameTime();
        }
    }

    // ------------------------------------------------------------------------------ state

    /** Samples the bash's pose at {@code t}; false when it no longer shows anything of its own. */
    private static boolean sample(Running b, double t, LivingEntity who) {
        float sinceStart = (float) (t - b.startAt);
        float sinceEnd = Double.isNaN(b.endAt) ? -1.0F : (float) (t - b.endAt);
        if (sinceEnd < 0.0F && sinceStart > b.dashTicks + BashKeys.LOST_TICKS || sinceEnd >= 0.0F && !BashKeys.showsAfterEnd(sinceEnd)) {
            return false;
        }
        boolean raised = sinceEnd > BashKeys.THRUST_TICKS + BashKeys.HOLD_TICKS && Bash.isRaised(who);
        BashKeys.sample(b.pose, sinceStart, sinceEnd, raised, b.cancelled);
        return !(b.pose.live >= 1.0F && b.pose.sink <= 0.0F);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (BASHES.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            BASHES.clear();
            return;
        }
        long now = level.getGameTime();
        for (Iterator<Map.Entry<Integer, Running>> it = BASHES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, Running> e = it.next();
            Running b = e.getValue();
            boolean over = Double.isNaN(b.endAt) ? now - b.startAt > b.dashTicks + BashKeys.LOST_TICKS : !BashKeys.showsAfterEnd((float) (now - b.endAt));
            Entity who = level.getEntity(e.getKey());
            if (over || who == null || !who.isAlive()) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        BASHES.clear();
        refusedAt = -1.0E9;
        restore();
    }

    // ------------------------------------------------------------------------------ the "cannot bash" cue

    /**
     * The alpha of the "cannot bash" cue on {@code who}'s raised shield at time {@code t}: the local player only. A refused
     * press pulses once; while the shield is up, the fall would kill and the caster holds a Bash focus, the face pulses slowly.
     * Costs two field reads a frame unless the player is falling with the shield up.
     */
    static float cue(LivingEntity who, double t) {
        if (!BashKeys.REFUSE_CUE || who != Minecraft.getInstance().player) {
            return 0.0F;
        }
        float pulse = BashKeys.refused((float) (t - refusedAt));
        if (who.fallDistance > 0.0F && Bash.isRaised(who) && Bash.fallWouldKill(who) && Bash.isBashFocus(focus(who))) {
            pulse = Math.max(pulse, BashKeys.warn(t));
        }
        return pulse;
    }

    /** The focus in the bracelet worn in the Curios slot: the only caster that bashes (S5b-7), so no other is looked at. */
    private static ItemStack focus(LivingEntity who) {
        if (!ThaumicBasesCompat.BASES) {
            return ItemStack.EMPTY;
        }
        ItemStack caster = BashBracelets.worn(who);
        return caster.getItem() instanceof FocusCaster holder ? holder.socketedFocus(caster) : ItemStack.EMPTY;
    }

    // ------------------------------------------------------------------------------ third person

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(RenderPlayerEvent.Pre event) {
        restore();
        if (BASHES.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Running b = BASHES.get(player.getId());
        ItemStack stack = player.getOffhandItem();
        if (b == null || player.isInvisible() || !stack.canPerformAction(ItemAbilities.SHIELD_BLOCK)
                || !sample(b, player.level().getGameTime() + event.getPartialTick(), player)) {
            return;
        }
        b.stack = stack;
        b.left = player.getMainArm() == HumanoidArm.RIGHT;
        PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
        if (b.left) {
            model.leftArmPose = ARM.getValue();
        } else {
            model.rightArmPose = ARM.getValue();
        }
        player.getInventory().offhand.set(0, ItemStack.EMPTY);
        drawing = b;
        drawingPlayer = player;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        if (b.pose.lean != 0.0F) {
            // about the feet, the head toward the dash's direction
            pose.mulPose(new Quaternionf().rotationAxis(b.pose.lean * Mth.DEG_TO_RAD, b.dirZ, 0.0F, -b.dirX));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(RenderPlayerEvent.Post event) {
        if (drawing != null && drawingPlayer == event.getEntity()) {
            event.getPoseStack().popPose();
            restore();
        }
    }

    /** Puts the shield back in the off hand (also run before every player render, should a render have ended early). */
    private static void restore() {
        if (drawing != null) {
            if (drawingPlayer.getInventory().offhand.get(0).isEmpty()) {
                drawingPlayer.getInventory().offhand.set(0, drawing.stack);
            }
            drawing = null;
            drawingPlayer = null;
        }
    }

    /**
     * The off arm while a bash shows (runs inside {@code setupAnim}, after the walk swing, before the crouch offsets): twists
     * the body, works out the keyed shield frame (vanilla's guard chain, moved and turned by the key) and aims the arm at
     * the shield's grip; with {@link BashKeys.Pose#live} the arm goes over to what vanilla would hold.
     */
    private static void armPose(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        Running b = drawing;
        if (b == null || drawingPlayer != entity) {
            return;
        }
        BashKeys.Pose p = b.pose;
        boolean left = arm == HumanoidArm.LEFT;
        int s = left ? 1 : -1;
        ModelPart part = left ? model.leftArm : model.rightArm;
        boolean using = Bash.isRaised(entity);
        float vanillaPitch = part.xRot * 0.5F + (using ? GUARD_PITCH : -Mth.PI / 10.0F);
        float vanillaYaw = using ? s * GUARD_YAW : 0.0F;
        // the body's turn, shield shoulder forward (the pivots as vanilla's attack swing moves them)
        model.body.yRot = s * p.twist;
        model.rightArm.z = Mth.sin(model.body.yRot) * 5.0F;
        model.rightArm.x = -Mth.cos(model.body.yRot) * 5.0F;
        model.leftArm.z = -Mth.sin(model.body.yRot) * 5.0F;
        model.leftArm.x = Mth.cos(model.body.yRot) * 5.0F;
        float crouch = model.crouching ? CROUCH_PITCH : 0.0F;
        float shoulderY = model.crouching ? 5.2F : 2.0F;
        // the guard frame: the hand chain of the held-item layer with the arm in vanilla's guard and the blocking display
        float keepY = part.y;
        part.y = shoulderY;
        part.xRot = GUARD_PITCH + crouch;
        part.yRot = s * GUARD_YAW;
        part.zRot = 0.0F;
        PoseStack chain = new PoseStack();
        chain.translate(s * p.out * PX, -p.up * PX, -p.forward * PX);
        handChain(model, arm, chain);
        guardDisplay(chain, b, left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, left);
        chain.translate(-0.5F, -0.5F, -0.5F);
        turn(chain, p, s);
        b.frame.set(chain.last().pose());
        part.y = keepY;
        // the arm, from the shoulder to the grip
        b.frame.transformPosition(0.0F, 0.0F, GRIP_Z, GRIP);
        float dx = GRIP.x * 16.0F - part.x;
        float dy = GRIP.y * 16.0F - shoulderY;
        float dz = GRIP.z * 16.0F - part.z;
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        float aimPitch = len < 1.0E-3F ? GUARD_PITCH : -(float) Math.acos(Mth.clamp(dy / len, -1.0F, 1.0F));
        float aimYaw = len < 1.0E-3F ? 0.0F : (float) Mth.atan2(-dx, -dz);
        part.xRot = Mth.lerp(p.live, aimPitch, vanillaPitch) - crouch + p.sink * BashKeys.SINK_ARM;
        part.yRot = Mth.lerp(p.live, aimYaw, vanillaYaw);
        part.zRot = 0.0F;
    }

    /** The held-item layer's chain from the model's root into the hand. */
    private static void handChain(HumanoidModel<?> model, HumanoidArm arm, PoseStack pose) {
        model.translateToHand(arm, pose);
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.translate((arm == HumanoidArm.LEFT ? -1 : 1) / 16.0F, 0.125F, -0.625F);
    }

    /** The shield's blocking display: the caster's own blocking model when it was seen, else vanilla's numbers. */
    private static void guardDisplay(PoseStack pose, Running b, ItemDisplayContext context, boolean left) {
        if (b.guardModel != null) {
            ClientHooks.handleCameraTransforms(pose, b.guardModel, context, left);
            return;
        }
        boolean first = context.firstPerson();
        (left ? first ? BLOCK_FIRST_LEFT : BLOCK_THIRD_LEFT : first ? BLOCK_FIRST_RIGHT : BLOCK_THIRD_RIGHT).apply(left, pose);
    }

    /** The key's turn of the shield about its plate's centre (the pose is in the shield's own frame). */
    private static void turn(PoseStack pose, BashKeys.Pose p, int s) {
        if (p.pitch != 0.0F) {
            pose.mulPose(Axis.XP.rotation(p.pitch));
        }
        if (p.yaw != 0.0F) {
            pose.mulPose(Axis.YP.rotation(s * p.yaw));
        }
        if (p.roll != 0.0F) {
            pose.mulPose(Axis.ZP.rotation(s * p.roll));
        }
    }

    /**
     * Draws the shield of the bash being rendered and the ward on it (called by {@code GuardFx.Layer}, in model space).
     *
     * @return true when a bash shows on this player (the layer then draws nothing of its own on the hand)
     */
    static boolean third(PlayerModel<AbstractClientPlayer> model, PoseStack pose, MultiBufferSource buffers, int light,
                         AbstractClientPlayer player, float partialTick) {
        Running b = drawing;
        if (b == null || drawingPlayer != player) {
            return false;
        }
        M.set(b.frame);
        if (b.pose.live > 0.0F) {
            PoseStack chain = new PoseStack();
            handChain(model, b.left ? HumanoidArm.LEFT : HumanoidArm.RIGHT, chain);
            GuardFx.itemSpace(chain, b.stack, player, b.left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, b.left);
            blend(M, chain.last().pose(), b.pose.live);
        }
        shield(pose, buffers, light, player, b, player.level().getGameTime() + partialTick, 1.0F);
        return true;
    }

    // ------------------------------------------------------------------------------ first person

    /**
     * The viewer's own bash: takes the off hand over and draws the shield on the guard view moved by the key (the dash's
     * tuck, the thrust away along the view), then blended into the hand's live place, sunk lower while it is forced down.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hand(RenderHandEvent event) {
        if (BASHES.isEmpty() || event.getHand() != InteractionHand.OFF_HAND) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isInvisible() || player.isScoping() || player.isAutoSpinAttack()) {
            return;
        }
        Running b = BASHES.get(player.getId());
        ItemStack stack = event.getItemStack();
        double t = player.level().getGameTime() + event.getPartialTick();
        if (b == null || !stack.canPerformAction(ItemAbilities.SHIELD_BLOCK) || !sample(b, t, player)) {
            return;
        }
        BashKeys.Pose p = b.pose;
        boolean right = player.getMainArm() == HumanoidArm.LEFT;
        boolean left = !right;
        int side = right ? 1 : -1;
        ItemDisplayContext context = right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        event.setCanceled(true);
        b.stack = stack;
        PoseStack chain = new PoseStack();
        chain.translate(side * (0.56F - p.viewIn), -0.52F + p.viewUp, -0.72F - p.viewForward);
        guardDisplay(chain, b, context, left);
        chain.translate(-0.5F, -0.5F, -0.5F);
        turn(chain, p, -side);
        M.set(chain.last().pose());
        if (p.live > 0.0F) {
            chain = new PoseStack();
            chain.translate(0.0F, -BashKeys.SINK_VIEW * p.sink, 0.0F);
            GuardFx.handChain(chain, side, event.getSwingProgress(), event.getEquipProgress(), Bash.isRaised(player));
            GuardFx.itemSpace(chain, stack, player, context, left);
            blend(M, chain.last().pose(), p.live);
        }
        shield(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), player, b, t, OWN_GAIN);
    }

    // ------------------------------------------------------------------------------ the shield and its ward

    /** The shield on frame {@link #M} (relative to {@code pose}), then the bash's ward on its face and the Riposte's round it. */
    private static void shield(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity who, Running b, double t, float gain) {
        pose.pushPose();
        pose.mulPose(M);
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);   // the item renderer shifts by half a block again
        Minecraft.getInstance().getItemRenderer().renderStatic(b.stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers,
                who.level(), who.getId());
        pose.popPose();
        GuardFx.flushBefore(buffers);   // the ward does not write depth: the shield has to be on screen first
        float shell = (b.pose.shell + BashKeys.shove((float) (t - b.shoveAt))) * gain;
        BashWave.face(pose, buffers, GuardFxState.WARD_COLOR, shell, 1.08F, t, gain < 1.0F);
        float flash = b.pose.flash;
        GuardFx.burst(pose, buffers, 1.0F + 0.6F * (1.0F - flash), GuardFxState.WARD_HOT, flash * gain, t);
        GuardFx.ward(pose, buffers, who, t, gain);
        pose.popPose();
    }

    /** {@code a} becomes the frame between {@code a} and {@code b}: place and size mixed, the turn taken the short way round. */
    private static void blend(Matrix4f a, Matrix4f b, float t) {
        a.getTranslation(T0);
        b.getTranslation(T1);
        a.getScale(S0);
        b.getScale(S1);
        a.getNormalizedRotation(Q0);
        b.getNormalizedRotation(Q1);
        a.translationRotateScale(T0.lerp(T1, t), Q0.slerp(Q1, t), S0.lerp(S1, t));
    }

    // ------------------------------------------------------------------------------ the wave

    @SubscribeEvent
    public static void level(RenderLevelStageEvent event) {
        if (BASHES.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        double t = level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Map.Entry<Integer, Running> e : BASHES.entrySet()) {
            Running b = e.getValue();
            if (Double.isNaN(b.endAt) || b.cancelled) {
                continue;
            }
            float age = (float) (t - b.endAt);
            if (age < BashKeys.WAVE_KEEP) {
                Entity who = level.getEntity(e.getKey());
                BashWave.enqueue(b.waveOrigin, b.axisX, b.axisZ, b.halfAngle, b.reach, b.from, age, b.wide,
                        who != null && GuardFx.ownFirstPerson(who) ? OWN_WAVE : 1.0F);
            }
        }
    }
}
