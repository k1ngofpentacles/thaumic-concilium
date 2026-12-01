package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.client.effect.LateWorldRenderQueue;
import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.leclowndu93150.thaumaturge.content.particle.BoltParticleOptions;
import com.leclowndu93150.thaumaturge.content.particle.LightningFlashParticleOptions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.client.AegisCoverState.Cover;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * The Aegis cover's look (numbers and curves: {@link AegisCoverState}). While a covering caster blocks: a low ward ring on the
 * ground at the cover's radius, two lines round the caster just outside the Aegis band, and a small ward band round every
 * covered ally (other players and the caster's pets inside the ring). A tanked hit flashes the ally's band, runs a pulse along a
 * tether from the ally to the caster's shield and bursts there. All of it is tinted by the cost of the next tanked hit
 * ({@link AegisCoverState#color}); from white-hot up it is also drawn blended, so the warning red reads on bright ground.
 * Every hook returns at once while no cover is known. The ward and rune textures are the shield foci's own; Thaumaturge's
 * particles and additive render types are used by id.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID, value = Dist.CLIENT)
public final class AegisCoverLook {
    private static final ResourceLocation WARD = ThaumicConcilium.id("textures/misc/guard_ward.png");
    private static final ResourceLocation RUNES = ThaumicConcilium.id("textures/misc/aegis_runes.png");
    private static final int LIGHT = 0xF000F0;
    private static final int RUNE_CELLS = 9;   // eight runes and a white cell
    private static final float WHITE_U = 8.5F / RUNE_CELLS;
    private static final float WARD_SCROLL = 0.007F;

    private AegisCoverLook() {
    }

    // ------------------------------------------------------------------------------ the two messages

    /** Look contract item 5: the cover record starts (sent on cast) or ends. */
    public static void cover(int casterId, boolean active, float radius, long untilTick) {
        AegisCoverState.cover(casterId, active, radius, untilTick);
    }

    /** Look contract item 6: one tanked hit; {@code k} the count after it, {@code nextCost} the cost of the next. */
    public static void tank(int casterId, int allyId, int k, int nextCost, long resetTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (allyId == casterId && level.getEntity(casterId) instanceof LivingEntity self) {
            // never sent by a real cover (the caster is not their own ally); the QA command does: show it on the nearest covered ally
            Cover known = AegisCoverState.all().get(casterId);
            double best = Double.MAX_VALUE;
            for (int id : covered(level, self, known == null ? 0.0F : known.radius)) {
                Entity other = level.getEntity(id);
                if (other != null && other.distanceToSqr(self) < best) {
                    best = other.distanceToSqr(self);
                    allyId = id;
                }
            }
        }
        Cover c = AegisCoverState.tank(casterId, allyId, k, nextCost, resetTick, level.getGameTime());
        int color = AegisCoverState.color(c.target());
        RandomSource random = level.getRandom();
        Entity caster = level.getEntity(casterId);
        Entity ally = allyId == casterId ? null : level.getEntity(c.allyId);
        int more = Math.round(c.target() * 4.0F);
        if (ally instanceof LivingEntity hit) {
            Vec3 at = hit.position().add(0.0, hit.getBbHeight() * AegisCoverState.BAND_HEIGHT, 0.0);
            Vec3 out = caster == null ? Vec3.ZERO : flat(hit.position().subtract(caster.position()));
            GuardFx.shards(level, random, at.add(out.scale(-(hit.getBbWidth() * 0.5 + AegisCoverState.ALLY_MARGIN))), out.scale(-1.0),
                    GuardFx.ownFirstPerson(hit) ? 3 : 6, color, 4, 4);
        }
        if (caster instanceof LivingEntity who) {
            boolean own = GuardFx.ownFirstPerson(who);
            Vec3 at = GuardFx.shieldPoint(who);
            Vec3 dir = Vec3.directionFromRotation(0.0F, who.yBodyRot);
            level.addParticle(new LightningFlashParticleOptions(0xFF000000 | color, 0.8F, own ? 2.0F : 3.5F + c.target()), at.x, at.y, at.z, 0.0, 0.0, 0.0);
            GuardFx.shards(level, random, at, dir, (own ? 3 : 6) + more, color, 4, 4);
            float r = (color >> 16 & 255) / 255.0F;
            float g = (color >> 8 & 255) / 255.0F;
            float b = (color & 255) / 255.0F;
            for (int i = 0, n = (own ? 1 : 2) + more / 2; i < n; i++) {
                Vec3 to = at.add(dir.scale(0.3).add(jitter(random, 0.7)).normalize().scale(0.5 + random.nextDouble() * 0.6));
                level.addParticle(new BoltParticleOptions(to.x, to.y, to.z, r, g, b, 0.45F), at.x, at.y, at.z, 0.0, 0.0, 0.0);
            }
        }
    }

    /** Look contract item 7: the caster's up-time meter as of {@code atTick} (sent on cast, raise and lower; extrapolated here). */
    public static void meter(int casterId, boolean raised, float meter, float max, long atTick, long refillTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            AegisCoverState.meter(casterId, raised, meter, max, atTick, refillTick, level.getGameTime());
        }
    }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0.0, v.z);
        return f.lengthSqr() < 1.0E-4 ? Vec3.ZERO : f.normalize();
    }

    private static Vec3 jitter(RandomSource random, double by) {
        return new Vec3((random.nextDouble() * 2.0 - 1.0) * by, (random.nextDouble() * 2.0 - 1.0) * by, (random.nextDouble() * 2.0 - 1.0) * by);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        AegisCoverState.clear();
    }

    // ------------------------------------------------------------------------------ who is covered

    /**
     * Looks up the covered allies of every blocking caster, every {@link AegisCoverState#SCAN_EVERY} ticks: other players and the
     * caster's pets inside the ring (the server's own test; telling hostile players apart is a later mod's job). Idle while no
     * cover is known.
     */
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (AegisCoverState.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) {
            return;
        }
        long now = level.getGameTime();
        for (Map.Entry<Integer, Cover> e : AegisCoverState.all().entrySet()) {
            Cover c = e.getValue();
            if (now - c.scannedAt < AegisCoverState.SCAN_EVERY) {
                continue;
            }
            c.scannedAt = now;
            if (!c.active(now) || !(level.getEntity(e.getKey()) instanceof LivingEntity caster) || !caster.isBlocking()) {
                c.allies = new int[0];
                continue;
            }
            c.allies = covered(level, caster, c.radius);
        }
    }

    private static int[] covered(ClientLevel level, LivingEntity caster, float radius) {
        if (radius <= 0.0F) {
            return new int[0];
        }
        UUID owner = caster.getUUID();
        double r2 = (double) radius * radius;
        List<LivingEntity> found = level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(radius),
                other -> other != caster && other.isAlive() && other.distanceToSqr(caster) <= r2
                        && (other instanceof Player || other instanceof OwnableEntity pet && owner.equals(pet.getOwnerUUID())));
        int[] ids = new int[found.size()];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = found.get(i).getId();
        }
        return ids;
    }

    // ------------------------------------------------------------------------------ drawing

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || AegisCoverState.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        long now = level.getGameTime();
        AegisCoverState.prune(now);
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double t = now + partial;
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
        for (Map.Entry<Integer, Cover> e : AegisCoverState.all().entrySet()) {
            Cover c = e.getValue();
            if (!(level.getEntity(e.getKey()) instanceof LivingEntity who) || !who.isAlive() || who.isInvisible()) {
                continue;
            }
            float flash = c.flash(t);
            boolean up = c.active(t) && who.isBlocking();
            float in = up ? GuardFxState.ringIn(who.getTicksUsingItem() + partial) : 0.0F;
            if (in <= 0.0F && flash <= 0.0F) {
                continue;
            }
            float heat = c.heat(t);
            Tint tint = new Tint(AegisCoverState.color(heat), AegisCoverState.blendShare(heat));
            float live = in * AegisCoverState.breath(t) * AegisCoverState.alarm(heat, t);
            // the meter: how much of the ring and of the caster's lines is there (the allies' bands stay whole)
            float left = c.left(t);
            float dash = AegisCoverState.dash(left);
            float metered = live * AegisCoverState.low(left, t);
            float edge = AegisCoverState.EDGE_HALF + AegisCoverState.EDGE_HALF_HOT * heat;
            float scroll = (float) (t * WARD_SCROLL % 1.0);
            Vec3 feet = who.getPosition(partial);
            boolean own = GuardFx.ownFirstPerson(who);

            // the ground ring and the caster's two lines
            float radius = c.radius;
            float spin = (float) (t * AegisCoverState.GROUND_SPIN % 360.0);
            float casterR = who.getBbWidth() * 0.5F + AegisCoverState.CASTER_MARGIN + (flash > 0.0F ? AegisCoverState.FLASH_SWELL * 0.5F * (1.0F - flash) : 0.0F);
            float casterY = who.getBbHeight() * AegisCoverState.BAND_HEIGHT;
            float casterA = Math.min(1.0F, (metered * AegisCoverState.CASTER_ALPHA + AegisCoverState.FLASH_BOOST * flash) * (own ? AegisCoverState.OWN_GAIN : 1.0F));
            int cell = e.getKey() & 7;
            float facing = -(own ? who.getViewYRot(partial) : Mth.rotLerp(partial, who.yBodyRotO, who.yBodyRot)) * Mth.DEG_TO_RAD;
            if (metered > 0.0F && radius > 0.0F) {
                LateWorldRenderQueue.enqueueEntity(feet, (pose, buffers) -> ground(pose, buffers, tint, radius, metered, edge, spin, scroll, cell, dash));
            }
            if (casterA > 0.0F) {
                LateWorldRenderQueue.enqueueEntity(feet.add(0.0, casterY, 0.0), (pose, buffers) -> lines(pose, buffers, tint, casterR, casterA, edge, own, dash, facing));
            }

            // the covered
            Entity tanked = flash > 0.0F && c.allyId != e.getKey() ? level.getEntity(c.allyId) : null;
            for (int id : c.allies) {
                if (level.getEntity(id) instanceof LivingEntity ally && ally != tanked && ally.isAlive() && !ally.isInvisible() && in > 0.0F) {
                    band(ally, feet, tint, live, 0.0F, edge, scroll, partial);
                }
            }
            if (tanked instanceof LivingEntity ally && ally.isAlive()) {
                band(ally, feet, tint, live, flash, edge, scroll, partial);
                float age = c.tetherAge(t);
                if (age >= 0.0F) {
                    Vec3 from = ally.getPosition(partial).add(0.0, ally.getBbHeight() * AegisCoverState.BAND_HEIGHT, 0.0);
                    Vec3 to = GuardFx.shieldPoint(who);
                    Vec3 mid = from.add(to).scale(0.5);
                    Vec3 a = from.subtract(mid);
                    Vec3 b = to.subtract(mid);
                    Vec3 eye = camera.subtract(mid);
                    LateWorldRenderQueue.enqueueEntity(mid, (pose, buffers) -> tether(pose, buffers, tint, a, b, eye, age, scroll));
                }
            }
        }
    }

    /** The colour of a draw and how much of it is blended over the world rather than added to it. */
    private record Tint(int color, float blend) {
    }

    @FunctionalInterface
    private interface Geometry {
        void write(VertexConsumer vc, Matrix4f m, int color, float gain);
    }

    /**
     * Writes one texture's geometry added, and from white-hot up blended as well. One buffer at a time: asking the buffer source
     * for the next type ends the batch before it.
     */
    private static void passes(PoseStack pose, MultiBufferSource buffers, ResourceLocation texture, Tint tint, Geometry geometry) {
        Matrix4f m = pose.last().pose();
        geometry.write(buffers.getBuffer(TTRenderTypes.fxAlphaAdditive(texture)), m, tint.color, 1.0F - 0.5F * tint.blend);
        if (tint.blend > 0.01F) {
            geometry.write(buffers.getBuffer(TTRenderTypes.fxTranslucent(texture)), m, tint.color, tint.blend);
        }
    }

    /** The ring on the ground at the cover's radius: a low wall of the ward with a line along its top and a few runes on it. */
    private static void ground(PoseStack pose, MultiBufferSource buffers, Tint tint, float radius, float live, float edge, float spin, float scroll, int cell,
                               float dash) {
        int segments = Mth.clamp((int) (radius * 10.0F), 32, 96);
        int dashes = Math.max(6, Math.round(Mth.TWO_PI * radius / AegisCoverState.DASH_LENGTH));
        int pieces = Math.max(1, Mth.ceil(segments * dash / dashes));
        float y0 = AegisCoverState.GROUND_LIFT;
        float y1 = y0 + AegisCoverState.GROUND_WALL;
        float tiles = Math.max(4.0F, Math.round(Mth.TWO_PI * radius / 0.9F));
        passes(pose, buffers, WARD, tint, (vc, m, color, gain) -> {
            int a = alpha(live * AegisCoverState.GROUND_WALL_ALPHA * gain);
            for (int i = 0, n = dashes * pieces; i < n; i++) {
                float a0 = dashAngle(i / pieces, i % pieces, dashes, pieces, dash);
                float a1 = dashAngle(i / pieces, i % pieces + 1, dashes, pieces, dash);
                float u0 = tiles * a0 / Mth.TWO_PI;
                float u1 = tiles * a1 / Mth.TWO_PI;
                vertex(vc, m, Mth.sin(a0) * radius, y0, Mth.cos(a0) * radius, u0, 0.3F + scroll, color, a);
                vertex(vc, m, Mth.sin(a0) * radius, y1, Mth.cos(a0) * radius, u0, scroll, color, 0);
                vertex(vc, m, Mth.sin(a1) * radius, y1, Mth.cos(a1) * radius, u1, scroll, color, 0);
                vertex(vc, m, Mth.sin(a1) * radius, y0, Mth.cos(a1) * radius, u1, 0.3F + scroll, color, a);
            }
        });
        int runes = Math.max(4, Math.round(Mth.TWO_PI * radius / AegisCoverState.GROUND_RUNE_EVERY));
        passes(pose, buffers, RUNES, tint, (vc, m, color, gain) -> {
            int a = alpha(live * AegisCoverState.GROUND_EDGE_ALPHA * gain);
            circle(vc, m, radius, y0 + edge, edge, dashes, pieces, dash, color, a);
            float half = AegisCoverState.GROUND_RUNE_HALF;
            for (int k = 0; k < runes; k++) {
                float angle = (spin + k * 360.0F / runes) * Mth.DEG_TO_RAD;
                rune(vc, m, Mth.sin(angle), Mth.cos(angle), radius, y0 + 2.0F * edge + half, half, cell + k & 7, color, a);
            }
        });
    }

    /**
     * The caster's two lines, just outside where the Aegis band's own lines run. In the caster's own view the upper one would lie
     * at eye height, a streak along the horizon: there it is one line at the band's middle.
     */
    private static void lines(PoseStack pose, MultiBufferSource buffers, Tint tint, float radius, float alpha, float edge, boolean own, float dash,
                              float facing) {
        int dashes = AegisCoverState.CASTER_DASHES;
        int pieces = Math.max(1, Mth.ceil(28.0F * dash / dashes));
        pose.pushPose();
        pose.mulPose(com.mojang.math.Axis.YP.rotation(facing));   // a dash's middle dead ahead of the caster, never a gap
        passes(pose, buffers, RUNES, tint, (vc, m, color, gain) -> {
            int a = alpha(alpha * gain);
            if (own) {
                circle(vc, m, radius, 0.0F, edge * AegisCoverState.OWN_GAIN, dashes, pieces, dash, color, a);
                return;
            }
            circle(vc, m, radius, -AegisCoverState.CASTER_LINES_AT, edge, dashes, pieces, dash, color, a);
            circle(vc, m, radius, AegisCoverState.CASTER_LINES_AT, edge, dashes, pieces, dash, color, a);
        });
        pose.popPose();
    }

    /**
     * The angle of the edge {@code piece} (0..pieces) of dash {@code d}: the ring is cut into {@code dashes} equal arcs and each
     * is drawn over the share {@code dash} about its middle (the meter: 1 = an unbroken ring). Dash 0's middle is at angle 0.
     */
    private static float dashAngle(int d, int piece, int dashes, int pieces, float dash) {
        float arc = Mth.TWO_PI / dashes;
        return d * arc + arc * dash * (piece / (float) pieces - 0.5F);
    }

    /** A line round the origin at height {@code y} in dashes (see {@link #dashAngle}), from the rune strip's white cell. */
    private static void circle(VertexConsumer vc, Matrix4f m, float radius, float y, float half, int dashes, int pieces, float dash, int color, int a) {
        for (int i = 0, n = dashes * pieces; i < n; i++) {
            float a0 = dashAngle(i / pieces, i % pieces, dashes, pieces, dash);
            float a1 = dashAngle(i / pieces, i % pieces + 1, dashes, pieces, dash);
            float x0 = Mth.sin(a0) * radius;
            float z0 = Mth.cos(a0) * radius;
            float x1 = Mth.sin(a1) * radius;
            float z1 = Mth.cos(a1) * radius;
            vertex(vc, m, x0, y - half, z0, WHITE_U, 0.5F, color, a);
            vertex(vc, m, x0, y + half, z0, WHITE_U, 0.5F, color, a);
            vertex(vc, m, x1, y + half, z1, WHITE_U, 0.5F, color, a);
            vertex(vc, m, x1, y - half, z1, WHITE_U, 0.5F, color, a);
        }
    }

    /** A covered ally's band; {@code flash} 1 to 0 after a hit tanked for them (the band swells, with a rune toward the caster). */
    private static void band(LivingEntity ally, Vec3 casterFeet, Tint tint, float live, float flash, float edge, float scroll, float partial) {
        Vec3 at = ally.getPosition(partial);
        Vec3 origin = at.add(0.0, ally.getBbHeight() * AegisCoverState.BAND_HEIGHT, 0.0);
        float gainOwn = GuardFx.ownFirstPerson(ally) ? AegisCoverState.OWN_GAIN : 1.0F;
        float radius = (ally.getBbWidth() * 0.5F + AegisCoverState.ALLY_MARGIN) * (1.0F + AegisCoverState.FLASH_SWELL * (flash > 0.0F ? 1.0F - flash : 0.0F));
        float wallA = Math.min(1.0F, (live * AegisCoverState.ALLY_WALL_ALPHA + AegisCoverState.FLASH_BOOST * flash) * gainOwn);
        float edgeA = Math.min(1.0F, (live * AegisCoverState.ALLY_EDGE_ALPHA + AegisCoverState.FLASH_BOOST * flash) * gainOwn);
        Vec3 toCaster = flat(casterFeet.subtract(at));
        float dx = (float) toCaster.x;
        float dz = (float) toCaster.z;
        int cell = ally.getId() & 7;
        float half = AegisCoverState.ALLY_WALL_HALF;
        LateWorldRenderQueue.enqueueEntity(origin, (pose, buffers) -> {
            passes(pose, buffers, WARD, tint, (vc, m, color, gain) -> {
                int a = alpha(wallA * gain);
                int segments = 20;
                for (int i = 0; i < segments; i++) {
                    float a0 = i * Mth.TWO_PI / segments;
                    float a1 = (i + 1) * Mth.TWO_PI / segments;
                    float u0 = 4.0F * i / segments;
                    float u1 = 4.0F * (i + 1) / segments;
                    vertex(vc, m, Mth.sin(a0) * radius, -half, Mth.cos(a0) * radius, u0, 0.25F + scroll, color, a);
                    vertex(vc, m, Mth.sin(a0) * radius, half, Mth.cos(a0) * radius, u0, scroll, color, a);
                    vertex(vc, m, Mth.sin(a1) * radius, half, Mth.cos(a1) * radius, u1, scroll, color, a);
                    vertex(vc, m, Mth.sin(a1) * radius, -half, Mth.cos(a1) * radius, u1, 0.25F + scroll, color, a);
                }
            });
            passes(pose, buffers, RUNES, tint, (vc, m, color, gain) -> {
                int a = alpha(edgeA * gain);
                circle(vc, m, radius, -half, edge, 20, 1, 1.0F, color, a);
                circle(vc, m, radius, half, edge, 20, 1, 1.0F, color, a);
                if (flash > 0.0F && (dx != 0.0F || dz != 0.0F)) {
                    float grow = 0.7F + 0.45F * (1.0F - flash);
                    rune(vc, m, dx, dz, radius + 0.02F, 0.0F, AegisCoverState.FLASH_RUNE_HALF * grow, cell, color, alpha(flash * gain));
                }
            });
        });
    }

    /**
     * The tether of a tanked hit, from the ally ({@code a}) up and over to the caster's shield ({@code b}), both relative to the
     * draw's origin: a ribbon of the ward turned to the camera ({@code eye}), with a pulse that runs to the shield.
     */
    private static void tether(PoseStack pose, MultiBufferSource buffers, Tint tint, Vec3 a, Vec3 b, Vec3 eye, float age, float scroll) {
        int n = AegisCoverState.TETHER_SEGMENTS;
        float[] xs = new float[(n + 1) * 2];
        float[] ys = new float[(n + 1) * 2];
        float[] zs = new float[(n + 1) * 2];
        Vec3 along = b.subtract(a);
        double length = along.length();
        if (length < 0.3) {
            return;
        }
        float rise = AegisCoverState.TETHER_RISE * (float) Math.min(1.0, length / 4.0);
        for (int i = 0; i <= n; i++) {
            float s = i / (float) n;
            Vec3 p = a.add(along.scale(s)).add(0.0, Mth.sin(s * Mth.PI) * rise, 0.0);
            Vec3 side = along.cross(eye.subtract(p));
            side = side.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 1.0, 0.0) : side.normalize();
            float w = AegisCoverState.TETHER_HALF;
            xs[i * 2] = (float) (p.x - side.x * w);
            ys[i * 2] = (float) (p.y - side.y * w);
            zs[i * 2] = (float) (p.z - side.z * w);
            xs[i * 2 + 1] = (float) (p.x + side.x * w);
            ys[i * 2 + 1] = (float) (p.y + side.y * w);
            zs[i * 2 + 1] = (float) (p.z + side.z * w);
        }
        float tiles = (float) Math.max(1.0, length / 1.2);
        passes(pose, buffers, RUNES, tint, (vc, m, color, gain) -> {
            for (int i = 0; i < n; i++) {
                int a0 = alpha(AegisCoverState.tetherAlpha(i / (float) n, age) * gain);
                int a1 = alpha(AegisCoverState.tetherAlpha((i + 1) / (float) n, age) * gain);
                // the white cell: a solid core, a third of the ribbon's width
                float c0 = 1.0F / 3.0F;
                float c1 = 2.0F / 3.0F;
                vertex(vc, m, Mth.lerp(c0, xs[i * 2], xs[i * 2 + 1]), Mth.lerp(c0, ys[i * 2], ys[i * 2 + 1]), Mth.lerp(c0, zs[i * 2], zs[i * 2 + 1]), WHITE_U, 0.5F, color, a0);
                vertex(vc, m, Mth.lerp(c1, xs[i * 2], xs[i * 2 + 1]), Mth.lerp(c1, ys[i * 2], ys[i * 2 + 1]), Mth.lerp(c1, zs[i * 2], zs[i * 2 + 1]), WHITE_U, 0.5F, color, a0);
                vertex(vc, m, Mth.lerp(c1, xs[i * 2 + 2], xs[i * 2 + 3]), Mth.lerp(c1, ys[i * 2 + 2], ys[i * 2 + 3]), Mth.lerp(c1, zs[i * 2 + 2], zs[i * 2 + 3]), WHITE_U, 0.5F, color, a1);
                vertex(vc, m, Mth.lerp(c0, xs[i * 2 + 2], xs[i * 2 + 3]), Mth.lerp(c0, ys[i * 2 + 2], ys[i * 2 + 3]), Mth.lerp(c0, zs[i * 2 + 2], zs[i * 2 + 3]), WHITE_U, 0.5F, color, a1);
            }
        });
        passes(pose, buffers, WARD, tint, (vc, m, color, gain) -> {
            for (int i = 0; i < n; i++) {
                int a0 = alpha(AegisCoverState.tetherAlpha(i / (float) n, age) * 0.8F * gain);
                int a1 = alpha(AegisCoverState.tetherAlpha((i + 1) / (float) n, age) * 0.8F * gain);
                float u0 = tiles * i / n - scroll * 6.0F;
                float u1 = tiles * (i + 1) / n - scroll * 6.0F;
                vertex(vc, m, xs[i * 2], ys[i * 2], zs[i * 2], u0, 0.0F, color, a0);
                vertex(vc, m, xs[i * 2 + 1], ys[i * 2 + 1], zs[i * 2 + 1], u0, 0.2F, color, a0);
                vertex(vc, m, xs[i * 2 + 3], ys[i * 2 + 3], zs[i * 2 + 3], u1, 0.2F, color, a1);
                vertex(vc, m, xs[i * 2 + 2], ys[i * 2 + 2], zs[i * 2 + 2], u1, 0.0F, color, a1);
            }
        });
    }

    /** A square rune at unit direction (dx, dz) and height {@code y}, facing outward, seen from both sides. */
    private static void rune(VertexConsumer vc, Matrix4f m, float dx, float dz, float radius, float y, float half, int cell, int c, int a) {
        float cx = dx * radius;
        float cz = dz * radius;
        float tx = dz * half;
        float tz = -dx * half;
        float u0 = (float) cell / RUNE_CELLS;
        float u1 = (float) (cell + 1) / RUNE_CELLS;
        vertex(vc, m, cx - tx, y - half, cz - tz, u0, 1.0F, c, a);
        vertex(vc, m, cx - tx, y + half, cz - tz, u0, 0.0F, c, a);
        vertex(vc, m, cx + tx, y + half, cz + tz, u1, 0.0F, c, a);
        vertex(vc, m, cx + tx, y - half, cz + tz, u1, 1.0F, c, a);
    }

    private static int alpha(float a) {
        return Mth.clamp((int) (a * 255.0F), 0, 255);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float x, float y, float z, float u, float v, int c, int a) {
        vc.addVertex(m, x, y, z).setUv(u, v).setColor(c >> 16 & 255, c >> 8 & 255, c & 255, a).setLight(LIGHT);
    }
}
