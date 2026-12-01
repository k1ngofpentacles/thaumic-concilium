package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.TTSpellParts;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellStats;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellCastEvent;
import com.leclowndu93150.thaumaturge.api.spell.part.SettingSpec;
import com.leclowndu93150.thaumaturge.registry.TTDamageTypeTags;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Aura > Aegis is cover (S5b-10; design: docs/design/s5-bash-design.md, "S5b Aegis: thaumic shield and Aura cover").
 * <p>
 * {@code AegisEffect} calls {@link #start} instead of giving allies the effect when its node sits under an Aura. The record lives
 * in a map ticked by nothing: it is checked lazily when a covered creature is hurt and expires by game time. While it lives and
 * its caster blocks with a thaumic shield off hand, a hit on another player, or on a pet the caster tamed, within the Aura's
 * radius of the caster is cancelled whole (no damage, no knockback) and the caster pays: the k-th tanked hit costs
 * {@link #costOf}(k) shield durability and {@link #visOf}(k) vis from the worn bracelet; k resets after
 * {@link #RESET_TICKS} ticks without a tanked hit. No vis, no cover for that hit.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class AegisCover {
    /** The count of tanked hits resets after this many ticks without one (design: five seconds). */
    public static final int RESET_TICKS = 100;
    private static final int MAX_K = 40;

    /** After lowering the shield the meter holds this many ticks, then refills (S5b-11). */
    public static final int HOLD_TICKS = 100;
    /** Meter refill per tick once the hold has passed (S5b-11). */
    public static final float REFILL_PER_TICK = 0.5F;
    /** The buff's lifetime is this many times the meter's maximum (S5b-11, lane choice: 6 x M). */
    public static final int LIFETIME_FACTOR = 6;

    private static final class Cover {
        ServerPlayer caster;
        double radius;
        long until;
        int n;
        long lastTank = Long.MIN_VALUE / 2;
    }

    /** The caster's up-time meter: a value and a tick stamp, read lazily by {@link #meterAt}; survives the buff. */
    private static final class Meter {
        float value;
        long stamp;
        boolean raised;
        float max;
    }

    private static final Map<UUID, Cover> COVERS = new HashMap<>();
    private static final Map<UUID, Meter> METERS = new HashMap<>();
    /** The tree of each caster's last Aegis cast: how an Aegis node finds the Aura above it (the context has no parent). */
    private static final Map<UUID, SpellNode> CASTS = new HashMap<>();

    private AegisCover() {
    }

    // ------------------------------------------------------------------------------ the cost curve (common, pure)

    /** Shield durability of the k-th tanked hit: fib(k) = 1, 1, 2, 3, 5, 8, ... (0 for k below 1). */
    public static int costOf(int k) {
        if (k < 1) {
            return 0;
        }
        int a = 1;
        int b = 1;
        for (int i = 2; i < Math.min(k, MAX_K); i++) {
            int next = a + b;
            a = b;
            b = next;
        }
        return k == 1 ? 1 : b;
    }

    /** Vis of the k-th tanked hit: max(1, fib(k) / 2), integer division. */
    public static int visOf(int k) {
        return Math.max(1, costOf(k) / 2);
    }

    /**
     * The meter at game tick {@code now} from its stamp (S5b-11; pure). Raised: {@code value} falls 1 per tick from {@code stamp}.
     * Lowered: {@code stamp} is the lowering; it holds {@link #HOLD_TICKS}, then rises {@link #REFILL_PER_TICK} per tick up to {@code max}.
     */
    public static float meterAt(float value, long stamp, boolean raised, long now, float max) {
        long dt = Math.max(0L, now - stamp);
        if (raised) {
            return Math.max(0.0F, value - dt);
        }
        long refill = dt - HOLD_TICKS;
        return refill <= 0 ? Math.min(value, max) : Math.min(max, value + REFILL_PER_TICK * refill);
    }

    /** Raised for the meter: blocking with a thaumic shield in the off hand. */
    private static boolean blocking(ServerPlayer player) {
        return player.isBlocking() && ShieldFoci.holdsFocusShield(player) && player.getUsedItemHand() == InteractionHand.OFF_HAND;
    }

    private static float read(Meter m, long now) {
        return meterAt(m.value, m.stamp, m.raised, now, m.max);
    }

    /** Folds a raise or lower into the meter at {@code now}; returns the value there. */
    private static float settle(Meter m, boolean blocking, long now) {
        float v = read(m, now);
        if (blocking != m.raised) {
            m.value = v;
            m.stamp = now;
            m.raised = blocking;
        }
        return v;
    }

    private static void sendMeter(ServerPlayer caster, Meter m, long now) {
        GuardSync.aegisMeter(caster, m.raised, read(m, now), m.max, now, m.raised ? 0L : m.stamp + HOLD_TICKS);
    }

    /** The caster's meter now (negative when they have none yet), for tests and the look. */
    public static float meter(ServerPlayer caster) {
        Meter m = METERS.get(caster.getUUID());
        return m == null ? -1.0F : read(m, caster.level().getGameTime());
    }

    /** Test and QA scaffolding: sets the caster's meter to {@code value} as of now. */
    public static void setMeter(ServerPlayer caster, float value) {
        Meter m = METERS.get(caster.getUUID());
        if (m != null) {
            m.value = Math.min(value, m.max);
            m.stamp = caster.level().getGameTime();
        }
    }

    // ------------------------------------------------------------------------------ the cast gate (S5b-11)

    private static boolean aegisUnderAura(SpellNode node, boolean underAura) {
        if (underAura && node.part().equals(SpellTrees.part("aegis"))) {
            return true;
        }
        boolean next = underAura || node.part().equals(TTSpellParts.AURA);
        for (SpellNode child : node.children()) {
            if (aegisUnderAura(child, next)) {
                return true;
            }
        }
        return false;
    }

    /** Aura > Aegis casts only with the shield raised and a meter above 0; refused before vis. Low priority: after the other refusals. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
    public static void gate(SpellCastEvent.Pre event) {
        if (!SpellTrees.contains(event.spell(), SpellTrees.part("aegis")) || !aegisUnderAura(event.spell().root(), false)) {
            return;
        }
        String refusal = null;
        if (!(event.caster() instanceof ServerPlayer player) || !blocking(player)) {
            refusal = "message.thaumicconcilium.aegis_cover_needs_raised";
        } else {
            Meter m = METERS.get(player.getUUID());
            if (m != null && read(m, player.level().getGameTime()) <= 0.0F) {
                refusal = "message.thaumicconcilium.aegis_spent";
            }
        }
        if (refusal != null) {
            event.setCanceled(true);
            if (event.caster() instanceof ServerPlayer player) {
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket(
                        net.minecraft.network.chat.Component.translatable(refusal)
                                .withStyle(net.minecraft.ChatFormatting.DARK_PURPLE, net.minecraft.ChatFormatting.ITALIC)));
            }
        }
    }

    // ------------------------------------------------------------------------------ finding the Aura

    @SubscribeEvent
    public static void onCast(SpellCastEvent.Pre event) {
        if (event.caster() instanceof ServerPlayer player && SpellTrees.contains(event.spell(), SpellTrees.part("aegis"))) {
            CASTS.put(player.getUUID(), event.spell().root());
        }
    }

    private record Hit(SpellNode aura) {
    }

    private static Hit walk(SpellNode node, SpellNode target, SpellNode aura, boolean identity) {
        if (identity ? node == target : node.equals(target)) {
            return new Hit(aura);
        }
        SpellNode next = node.part().equals(TTSpellParts.AURA) ? node : aura;
        for (SpellNode child : node.children()) {
            Hit hit = walk(child, target, next, identity);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    /** The nearest Aura above this Aegis node in the caster's last Aegis cast, or null (not under an Aura, or the tree is unknown). */
    public static SpellNode auraAbove(CastContext ctx) {
        SpellNode root = ctx.casterId().map(CASTS::get).orElse(null);
        if (root == null) {
            return null;
        }
        Hit hit = walk(root, ctx.node(), null, true);
        if (hit == null) {
            hit = walk(root, ctx.node(), null, false);
        }
        return hit == null ? null : hit.aura();
    }

    /** The Aura's radius as {@code AuraDelivery} computes it: its radius setting (at least 1) plus the Widen stat in force at the Aegis. */
    public static double auraRadius(CastContext ctx, SpellNode aura) {
        int setting = Spells.part(ctx.registries(), aura.part()).flatMap(part -> part.setting("radius")).map((SettingSpec spec) -> {
            Integer stored = aura.settings().get("radius");
            return spec.clamp(stored != null ? stored : spec.defaultValue());
        }).orElse(1);
        return Math.max(1, setting) + ctx.state().get(SpellStats.RADIUS);
    }

    // ------------------------------------------------------------------------------ the record

    // ------------------------------------------------------------------------------ the cast hook (S5b part 7)

    /** Seconds per step of Aegis's duration setting (as AegisEffect). */
    public static final int SECONDS_PER_STEP = 5;

    /**
     * The cover belongs to the caster from the cast, whoever the Aura picks (even nobody): started once per cast from the
     * cast's own tree on {@code SpellCastEvent.Post}. Radius and duration come from walking the modifiers above the Aegis
     * (host {@code StatModifier}: change = base + perLevel x level; DURATION multiplies, RADIUS adds).
     */
    @SubscribeEvent
    public static void onCastDone(SpellCastEvent.Post event) {
        if (!(event.caster() instanceof ServerPlayer player) || !SpellTrees.contains(event.spell(), SpellTrees.part("aegis"))) {
            return;
        }
        float[] state = {1.0F, 0.0F};   // DURATION, RADIUS at the node
        double[] found = findCover(player, event.spell().root(), null, state);
        if (found != null) {
            start(player, found[0], (int) found[1]);
        }
    }

    private static int settingOf(net.minecraft.core.HolderLookup.Provider registries, SpellNode node, String key, int fallback) {
        Integer stored = node.settings().get(key);
        return Spells.part(registries, node.part()).flatMap(part -> part.setting(key))
                .map((SettingSpec spec) -> spec.clamp(stored != null ? stored : spec.defaultValue()))
                .orElse(stored != null ? stored : fallback);
    }

    /** {radius, ticks} of the first Aegis under an Aura in this subtree, or null. */
    private static double[] findCover(ServerPlayer player, SpellNode node, SpellNode aura, float[] state) {
        var registries = player.level().registryAccess();
        float[] here = state;
        var part = Spells.part(registries, node.part()).orElse(null);
        if (part != null && part.behavior() instanceof com.leclowndu93150.thaumaturge.content.spell.modifier.StatModifier mod) {
            here = state.clone();
            int level = settingOf(registries, node, "level", 0);
            for (var change : mod.changes()) {
                int slot = change.stat().equals(SpellStats.DURATION.id()) ? 0 : change.stat().equals(SpellStats.RADIUS.id()) ? 1 : -1;
                if (slot < 0) {
                    continue;
                }
                float amount = change.base() + change.perLevel() * (change.level().isPresent() ? level : 0);
                here[slot] = switch (change.operation()) {
                    case ADD -> here[slot] + amount;
                    case MULTIPLY -> here[slot] * amount;
                    case SET -> amount;
                    case MAX -> Math.max(here[slot], amount);
                };
            }
        }
        if (node.part().equals(SpellTrees.part("aegis")) && aura != null) {
            int ticks = Math.round(Math.max(1, settingOf(registries, node, "duration", 1)) * SECONDS_PER_STEP * 20 * here[0]);
            double radius = Math.max(1, settingOf(registries, aura, "radius", 1)) + here[1];
            return new double[]{radius, ticks};
        }
        SpellNode next = node.part().equals(TTSpellParts.AURA) ? node : aura;
        for (SpellNode child : node.children()) {
            double[] hit = findCover(player, child, next, here);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    /**
     * Arms (or renews) the caster's cover buff (S5b-11). {@code maxMeter} is the old cover duration in ticks: the meter's maximum M;
     * the lifetime is {@link #LIFETIME_FACTOR} x M from now. A recast renews the lifetime and radius, keeps the meter (clamped to
     * the new M) and keeps the tank count.
     */
    public static void start(ServerPlayer caster, double radius, int maxMeter) {
        long now = caster.level().getGameTime();
        Cover cover = COVERS.get(caster.getUUID());
        if (cover == null) {
            cover = new Cover();
            COVERS.put(caster.getUUID(), cover);
        }
        cover.caster = caster;
        cover.radius = radius;
        cover.until = now + (long) LIFETIME_FACTOR * maxMeter;
        Meter m = METERS.get(caster.getUUID());
        boolean blocking = blocking(caster);
        if (m == null) {
            m = new Meter();
            m.value = maxMeter;
            m.max = maxMeter;
            m.stamp = now;
            m.raised = blocking;
            METERS.put(caster.getUUID(), m);
        } else {
            float v = settle(m, blocking, now);
            m.max = maxMeter;
            if (m.raised) {
                m.value = Math.min(v, maxMeter);
                m.stamp = now;
            } else {
                m.value = Math.min(m.value, maxMeter);
            }
        }
        GuardSync.aegisCover(caster, true, (float) radius, cover.until);
        sendMeter(caster, m, now);
    }

    /** One tick of every armed cover (negative {@code now}: each caster's own clock): raise and lower, empty meter, lifetime. Public for tests. */
    public static void tick(long now) {
        tick(now, null);
    }

    /** As {@link #tick(long)}, for one caster only ({@code only} null: every caster). Tests use it so parallel tests stay apart. */
    public static void tick(long now, UUID only) {
        Iterator<Map.Entry<UUID, Cover>> it = COVERS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Cover> entry = it.next();
            if (only != null && !only.equals(entry.getKey())) {
                continue;
            }
            Cover cover = entry.getValue();
            ServerPlayer caster = cover.caster;
            long t = now < 0 ? caster.level().getGameTime() : now;
            Meter m = METERS.get(entry.getKey());
            if (!caster.isAlive() || caster.isRemoved() || t >= cover.until || m == null) {
                it.remove();
                finish(caster, m, t);
                continue;
            }
            boolean b = blocking(caster);
            boolean was = m.raised;
            float v = settle(m, b, t);
            if (b != was) {
                sendMeter(caster, m, t);
            }
            if (b && v <= 0.0F) {
                it.remove();
                finish(caster, m, t);
            }
        }
    }

    /** The buff ends (lifetime, empty meter): the meter is kept, folded as lowered now, and the look is told. */
    private static void finish(ServerPlayer caster, Meter m, long now) {
        if (m != null) {
            m.value = read(m, now);
            m.stamp = now;
            m.raised = false;
        }
        GuardSync.aegisCover(caster, false, 0.0F, 0L);
    }

    @SubscribeEvent
    public static void onTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (!COVERS.isEmpty()) {
            tick(-1L);
        }
    }

    public static boolean active(ServerPlayer caster) {
        Cover cover = COVERS.get(caster.getUUID());
        return cover != null && caster.level().getGameTime() < cover.until;
    }

    /** The game tick the caster's cover ends (0 when none). */
    public static long until(ServerPlayer caster) {
        Cover cover = COVERS.get(caster.getUUID());
        return cover == null ? 0L : cover.until;
    }

    /** The meter's maximum M of the caster's last cast (0 when none). */
    public static float meterMax(ServerPlayer caster) {
        Meter m = METERS.get(caster.getUUID());
        return m == null ? 0.0F : m.max;
    }

    /** The tanked hits counted now (0 once the count has reset). */
    public static int count(ServerPlayer caster) {
        Cover cover = COVERS.get(caster.getUUID());
        return cover == null || caster.level().getGameTime() - cover.lastTank >= RESET_TICKS ? 0 : cover.n;
    }

    public static void clear(UUID id) {
        Cover cover = COVERS.remove(id);
        if (cover != null && cover.caster != null) {
            GuardSync.aegisCover(cover.caster, false, 0.0F, 0L);
        }
        CASTS.remove(id);
        METERS.remove(id);
    }

    // ------------------------------------------------------------------------------ the damage hook

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (COVERS.isEmpty()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) {
            return;
        }
        boolean isPlayer = victim instanceof Player;
        UUID owner = victim instanceof OwnableEntity pet ? pet.getOwnerUUID() : null;
        if (!isPlayer && owner == null) {
            return;
        }
        var source = event.getSource();
        if (source.getEntity() == null && !source.is(TTDamageTypeTags.WARDED_BY_SHIELDS)) {
            return;
        }
        long now = victim.level().getGameTime();
        List<Cover> candidates = null;
        Iterator<Map.Entry<UUID, Cover>> it = COVERS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Cover> entry = it.next();
            Cover cover = entry.getValue();
            ServerPlayer caster = cover.caster;
            if (now >= cover.until) {
                it.remove();   // lazily expired
                finish(caster, METERS.get(entry.getKey()), now);
                continue;
            }
            if (caster == victim || (!isPlayer && !entry.getKey().equals(owner)) || caster.level() != victim.level() || !caster.isAlive()) {
                continue;
            }
            Meter meter = METERS.get(entry.getKey());
            boolean blocking = blocking(caster);
            if (meter == null) {
                continue;
            }
            boolean was = meter.raised;
            float left = settle(meter, blocking, now);
            if (blocking != was) {
                sendMeter(caster, meter, now);
            }
            if (!blocking || left <= 0.0F) {
                continue;   // lowered, or spent (the tick ends the buff)
            }
            if (caster.distanceToSqr(victim) <= cover.radius * cover.radius) {
                if (candidates == null) {
                    candidates = new ArrayList<>(2);
                }
                candidates.add(cover);
            }
        }
        if (candidates == null) {
            return;
        }
        // Nearest first; the nearest caster who can pay the vis covers the hit (lane call, S5b-10).
        candidates.sort(Comparator.comparingDouble(c -> c.caster.distanceToSqr(victim)));
        Cover best = null;
        int k = 0;
        for (Cover c : candidates) {
            int ck = now - c.lastTank < RESET_TICKS && c.n > 0 ? c.n + 1 : 1;
            if (ThaumicBasesCompat.drawWornVis(c.caster, visOf(ck))) {
                best = c;
                k = ck;
                break;
            }
        }
        if (best == null) {
            return;   // nobody can pay: the hit lands
        }
        ServerPlayer caster = best.caster;
        best.n = k;
        best.lastTank = now;
        event.setCanceled(true);
        ItemStack shield = caster.getOffhandItem();
        shield.hurtAndBreak(costOf(k), caster, EquipmentSlot.OFFHAND);
        victim.level().playSound(null, victim.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F,
                0.8F + victim.getRandom().nextFloat() * 0.4F);
        GuardSync.aegisTank(caster, victim, k, costOf(k + 1), now + RESET_TICKS);
    }

    // ------------------------------------------------------------------------------ cleanup

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!COVERS.isEmpty() || !CASTS.isEmpty() || !METERS.isEmpty()) {
            clear(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && (!COVERS.isEmpty() || !METERS.isEmpty())) {
            clear(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        COVERS.clear();
        CASTS.clear();
        METERS.clear();
    }
}
