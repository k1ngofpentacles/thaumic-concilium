package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellContinuation;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import com.leclowndu93150.thaumaturge.content.spell.world.SpellTargeting;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.compat.sable.BashSable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Bash dash (design: docs/design/s5-bash-design.md, "S5b build"). One record per dashing player, ticked from
 * {@code ServerTickEvent.Post} only while any exists. The server sets the player's horizontal motion each dash tick and the
 * client moves itself (so vanilla collision gives the wall stop); the server watches the result, shoves what the swept box
 * meets, and at the end fires the cone, pays the price and sends {@code bashEnd}.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class BashDash {
    /** Dash length in ticks (S5b-4). */
    public static final int DASH_TICKS = 4;
    /** Horizontal speed per tick: four ticks cover the planned 3 blocks. */
    public static final double STEP = 0.75;
    public static final float PLANNED_DISTANCE = (float) (STEP * DASH_TICKS);
    /** A record older than this many ticks is cancelled. */
    public static final int MAX_AGE = 10;
    /** The cast cooldown after a bash is at least this long (S5b-5). */
    public static final int MIN_RECAST_TICKS = 100;
    public static final int MAX_TARGETS = 8;
    public static final double KNOCKBACK = 1.0;
    /** The swept box is the player's box inflated by this much. */
    public static final double PATH_INFLATE = 0.5;

    private static final Map<UUID, Dash> DASHES = new HashMap<>();

    private BashDash() {
    }

    /** One bash in progress. {@code cont} null: a look-only dash (qa fx): shoves and cone as usual, nothing resumes, nothing is paid. */
    static final class Dash {
        final ServerPlayer player;
        final ServerLevel level;
        final SpellContinuation cont;
        final boolean wide;
        final double reach;
        final Vec3 start;
        final Vec3 dir;
        final long startTick;
        final Set<Integer> shoved = new HashSet<>();
        Vec3 last;
        boolean raised;   // the recast cooldown has been applied
        long qaCancelAge = -1L;   // QA only: cancel the dash at this age (qa fx bash cancel)

        Dash(ServerPlayer player, SpellContinuation cont, boolean wide, double reach, Vec3 dir) {
            this.player = player;
            this.level = player.serverLevel();
            this.cont = cont;
            this.wide = wide;
            this.reach = reach;
            this.start = player.position();
            this.dir = dir;
            this.startTick = level.getGameTime();
            this.last = start;
        }
    }

    public static boolean active(ServerPlayer player) {
        return !DASHES.isEmpty() && DASHES.containsKey(player.getUUID());
    }

    public static boolean idle() {
        return DASHES.isEmpty();
    }

    /** The caster's look flattened to horizontal; the body yaw when the look is straight up or down. */
    public static Vec3 direction(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4) {
            flat = Vec3.directionFromRotation(0.0F, player.getYRot());
            flat = new Vec3(flat.x, 0.0, flat.z);
        }
        return flat.normalize();
    }

    /**
     * Starts a dash: takes half the fall as fall damage and resets the fall (S5b-2), moves the player the first tick, sends
     * {@code bashStart}. {@code cont} null starts a look-only dash. Does nothing when a dash is already running.
     */
    /** QA only: the caller's running dash is cancelled (as the safety limit would) {@code age} ticks after its start. */
    public static void qaCancelAt(ServerPlayer player, long age) {
        Dash d = DASHES.get(player.getUUID());
        if (d != null) {
            d.qaCancelAge = age;
        }
    }

    public static void start(ServerPlayer player, SpellContinuation cont, boolean wide, double reach) {
        if (active(player)) {
            return;
        }
        Dash d = new Dash(player, cont, wide, reach, direction(player));
        DASHES.put(player.getUUID(), d);
        if (cont != null) {
            Bash.noteVolley(player);
            float half = Bash.halfFallDamage(player);
            if (half > 0.0F) {
                player.hurt(player.damageSources().fall(), half);
                player.fallDistance = 0.0F;
            }
        }
        push(player, d.dir);
        GuardSync.bashStart(player, wide, d.startTick, d.start, d.dir, PLANNED_DISTANCE, DASH_TICKS);
    }

    private static void push(ServerPlayer player, Vec3 dir) {
        player.setDeltaMovement(dir.x * STEP, 0.0, dir.z * STEP);
        player.hurtMarked = true;
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (DASHES.isEmpty()) {
            return;
        }
        tick(-1L);
    }

    /** One tick of every dash at game time {@code now} (negative: each dash reads its own level's clock). Public for tests. */
    public static void tick(long now) {
        Iterator<Dash> it = new ArrayList<>(DASHES.values()).iterator();
        while (it.hasNext()) {
            Dash d = it.next();
            long t = now >= 0L ? now : d.level.getGameTime();
            ServerPlayer p = d.player;
            if (p.isRemoved() || !p.isAlive() || p.level() != d.level) {
                finish(d, true, t, true);
                continue;
            }
            long age = t - d.startTick;
            if (age <= 0L) {
                continue;   // the cast's own tick
            }
            if (age > MAX_AGE || (d.qaCancelAge > 0L && age >= d.qaCancelAge)) {
                finish(d, true, t, true);
                continue;
            }
            if (!d.raised) {
                d.raised = true;
                raiseRecast(p, d.startTick, t);
            }
            Vec3 pos = p.position();
            shovePath(d, pos, t);
            boolean felled = BashSable.step(p, d.dir, STEP, d.startTick);
            double moved = Math.sqrt((pos.x - d.last.x) * (pos.x - d.last.x) + (pos.z - d.last.z) * (pos.z - d.last.z));
            d.last = pos;
            boolean walled = felled || (age >= 2L && p.horizontalCollision) || (age >= 3L && moved < STEP * 0.25);
            if (walled) {
                finish(d, false, t, true);
            } else if (age >= DASH_TICKS) {
                finish(d, false, t, false);
            } else {
                push(p, d.dir);
            }
        }
    }

    /** The cast cooldown is at least {@link #MIN_RECAST_TICKS} from the cast; raised, never lowered. */
    private static void raiseRecast(ServerPlayer p, long startTick, long now) {
        long want = startTick + MIN_RECAST_TICKS - now;
        if (want > 0L && ThaumicBasesCompat.vCooldownTicks(p) < want) {
            ThaumicBasesCompat.raiseVCooldown(p, (int) want);   // V's own cooldown (Bash casts only from the worn bracelet)
        }
    }

    private static void shovePath(Dash d, Vec3 pos, long t) {
        if (d.shoved.size() >= MAX_TARGETS) {
            return;
        }
        ServerPlayer p = d.player;
        Vec3 delta = d.last.subtract(pos);
        AABB box = p.getBoundingBox();
        AABB swept = box.minmax(box.move(delta)).inflate(PATH_INFLATE);
        Vec3 eye = p.getEyePosition();
        List<LivingEntity> found = new ArrayList<>(d.level.getEntitiesOfClass(LivingEntity.class, swept,
                living -> living != p && living.isAlive() && !d.shoved.contains(living.getId())
                        && SpellTargeting.canSee(d.level, eye, living, p)));
        if (found.isEmpty()) {
            return;
        }
        found.sort(Comparator.comparingDouble(living -> living.distanceToSqr(pos)));
        Vec3 side0 = new Vec3(-d.dir.z, 0.0, d.dir.x);
        List<SpellTarget> out = new ArrayList<>();
        for (LivingEntity living : found) {
            if (d.shoved.size() >= MAX_TARGETS) {
                break;
            }
            Vec3 rel = living.position().subtract(pos);
            Vec3 side = rel.dot(side0) >= 0.0 ? side0 : side0.scale(-1.0);
            Vec3 push = d.dir.add(side).normalize();
            living.knockback(KNOCKBACK, -push.x, -push.z);
            living.hurtMarked = true;
            d.shoved.add(living.getId());
            GuardSync.bashShove(p, living.getId(), t, false);
            out.add(SpellTarget.entity(living, push));
        }
        if (!out.isEmpty() && d.cont != null) {
            Spells.resume(d.level, d.cont, out);
        }
    }

    private static void finish(Dash d, boolean cancelled, long t, boolean early) {
        DASHES.remove(d.player.getUUID());
        ServerPlayer p = d.player;
        boolean alive = !p.isRemoved() && p.isAlive();
        Vec3 end = p.position();
        if (alive && p.level() == d.level) {
            p.setDeltaMovement(0.0, p.getDeltaMovement().y, 0.0);
            p.hurtMarked = true;
        }
        float half = (float) Math.toDegrees(d.wide ? dev.movingcastle.thaumicconcilium.spell.delivery.BashDelivery.HALF_ANGLE_WIDE
                : dev.movingcastle.thaumicconcilium.spell.delivery.BashDelivery.HALF_ANGLE);
        Vec3 apex = new Vec3((d.start.x + end.x) / 2.0, p.getEyeY(), (d.start.z + end.z) / 2.0);
        if (!cancelled) {
            cone(d, apex, end, t);
        }
        if (alive && d.cont != null) {
            Bash.pay(p, d.shoved.size(), cancelled);
            raiseRecast(p, d.startTick, t);
        }
        if (!p.isRemoved()) {
            GuardSync.bashEnd(p, t, end, early, apex, d.dir, half, (float) d.reach, cancelled && alive);
        }
    }

    private static void cone(Dash d, Vec3 apex, Vec3 end, long t) {
        ServerPlayer p = d.player;
        int room = MAX_TARGETS - d.shoved.size();
        if (room <= 0) {
            return;
        }
        double halfCos = Math.cos(d.wide ? dev.movingcastle.thaumicconcilium.spell.delivery.BashDelivery.HALF_ANGLE_WIDE
                : dev.movingcastle.thaumicconcilium.spell.delivery.BashDelivery.HALF_ANGLE);
        List<LivingEntity> caught = new ArrayList<>(SpellTargeting.livingWithin(d.level, apex, d.reach,
                living -> living != p && living.isAlive() && !d.shoved.contains(living.getId())
                        && SpellTargeting.withinCone(apex, d.dir, living, d.reach, halfCos)
                        && SpellTargeting.canSee(d.level, apex, living, p)));
        caught.sort(Comparator.comparingDouble(living -> living.distanceToSqr(apex)));
        List<SpellTarget> out = new ArrayList<>();
        for (LivingEntity living : caught) {
            if (out.size() >= room) {
                break;
            }
            living.knockback(KNOCKBACK, end.x - living.getX(), end.z - living.getZ());
            living.hurtMarked = true;
            d.shoved.add(living.getId());
            GuardSync.bashShove(p, living.getId(), t, true);
            out.add(SpellTarget.entity(living, living.getBoundingBox().getCenter().subtract(apex)));
        }
        if (!out.isEmpty() && d.cont != null) {
            Spells.resume(d.level, d.cont, out);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (DASHES.isEmpty()) {
            return;
        }
        Dash d = DASHES.get(event.getEntity().getUUID());
        if (d != null) {
            finish(d, true, d.level.getGameTime(), true);
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        DASHES.clear();
    }
}
