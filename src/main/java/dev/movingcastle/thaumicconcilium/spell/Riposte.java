package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellContinuation;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellStats;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellCastEvent;
import dev.movingcastle.thaumicconcilium.TCConfig;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Riposte's armed state and release (design: docs/design/shield-foci-design.md section 2).
 * <p>
 * The delivery part ({@code RiposteDelivery}) calls {@link #arm}: the spell's continuation waits in a server-side map keyed by
 * the caster, with a number of charges and a game-time expiry. Nothing ticks: the expiry is checked lazily when the shield
 * blocks, and the entry is dropped on logout, death and server stop. {@link GuardEvents} calls {@link #release} from the one
 * {@code LivingShieldBlockEvent} listener, after Aegis.
 * <p>
 * A hit releases one charge when the shield blocked it, within {@code riposte.parryTicks} of being raised (the parry), the
 * attacker can be resolved (the direct attacker; a projectile's owner within {@code riposte.range}), and no charge was
 * already released in this raise. The continuation runs at power x1.5 on the attacker and the shield loses one extra
 * durability. Casting without a shield in the off hand is refused before any vis is paid.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class Riposte {
    /** A volley (ten casts) adds a charge per cast, up to this many. */
    public static final int MAX_CHARGES = 10;
    public static final float PARRY_POWER = 1.5F;

    private static final Map<UUID, Armed> ARMED = new HashMap<>();

    /** The spell waiting in a shield. {@code lastRaise} is the game tick the raise that last released began (-1: none yet). */
    private static final class Armed {
        SpellContinuation continuation;
        int charges;
        int windowTicks;
        long expiresAt;
        Object volley;
        long lastRaise = -1;
        /** Centivis a mob caster pays from its casting budget at release (worked out once at arming; 0 for a player, who paid at the cast). */
        int cost;
    }

    private Riposte() {
    }

    // ------------------------------------------------------------------------------ arming

    /**
     * Stores the spell. A new arming replaces the old one, except casts of the same volley (same non-null token), which add a
     * charge each up to {@link #MAX_CHARGES}. Returns the charges now held.
     */
    public static int arm(LivingEntity player, SpellContinuation continuation, int windowTicks, Object volleyToken) {
        return arm(player, continuation, windowTicks, volleyToken, 0);
    }

    /** As {@link #arm(LivingEntity, SpellContinuation, int, Object)}; {@code costCentivis} is what a mob pays at release. */
    public static int arm(LivingEntity player, SpellContinuation continuation, int windowTicks, Object volleyToken, int costCentivis) {
        long now = player.level().getGameTime();
        Armed held = ARMED.get(player.getUUID());
        if (held != null && volleyToken != null && held.volley == volleyToken && now < held.expiresAt) {
            held.charges = Math.min(MAX_CHARGES, held.charges + 1);
            held.expiresAt = now + held.windowTicks;
            GuardSync.armed(player, held.charges, held.expiresAt);
            return held.charges;
        }
        Armed armed = new Armed();
        armed.continuation = continuation;
        armed.charges = 1;
        armed.windowTicks = Math.max(1, windowTicks);
        armed.expiresAt = now + armed.windowTicks;
        armed.volley = volleyToken;
        armed.cost = Math.max(0, costCentivis);
        ARMED.put(player.getUUID(), armed);
        GuardSync.armed(player, 1, armed.expiresAt);
        return 1;
    }

    /** Charges held by a player whose arming has not run out, else 0. */
    public static int charges(LivingEntity player) {
        Armed armed = ARMED.get(player.getUUID());
        return armed == null || player.level().getGameTime() >= armed.expiresAt ? 0 : armed.charges;
    }

    public static boolean anyArmed() {
        return !ARMED.isEmpty();
    }

    public static boolean isArmed(LivingEntity entity) {
        return !ARMED.isEmpty() && ARMED.containsKey(entity.getUUID());
    }

    /** The armed state as the message a client is told it by (null: not armed, or run out). */
    static dev.movingcastle.thaumicconcilium.network.GuardFxPayload state(LivingEntity player) {
        Armed armed = ARMED.get(player.getUUID());
        if (armed == null || player.level().getGameTime() >= armed.expiresAt) {
            return null;
        }
        return dev.movingcastle.thaumicconcilium.network.GuardFxPayload.of(player.getId(),
                dev.movingcastle.thaumicconcilium.network.GuardFxPayload.ARMED, armed.charges, armed.expiresAt);
    }

    public static void clear(UUID id) {
        ARMED.remove(id);
    }

    public static void clearAll() {
        ARMED.clear();
    }

    /**
     * QA and render-harness scaffolding ({@code /thaumicconcilium qa guard ...}): {@code arm} holds {@code n} charges of an empty
     * spell for 30 seconds; {@code release} and {@code aegis_block} send the look's messages toward where the player faces
     * (nothing is cast or blocked).
     */
    public static void qa(ServerPlayer player, String what, int n) {
        Vec3 look = player.getLookAngle();
        switch (what) {
            case "arm" -> {
                Object token = new Object();
                SpellContinuation empty = new SpellContinuation(List.of(), com.leclowndu93150.thaumaturge.api.spell.cast.SpellState.DEFAULT,
                        java.util.Optional.of(player.getUUID()), UUID.randomUUID());
                for (int i = 0; i < Math.max(1, n); i++) {
                    arm(player, empty, 600, token);
                }
            }
            case "release" -> GuardSync.released(player, Math.max(0, charges(player) - 1), player.level().getGameTime() + 600, look);
            case "aegis_block" -> GuardSync.aegisBlock(player, player.getBoundingBox().getCenter().add(look.scale(3.0)));
            default -> {
                ARMED.remove(player.getUUID());
                GuardSync.disarmed(player);
            }
        }
    }

    // ------------------------------------------------------------------------------ release

    /** Called for every shield-block event of an armed entity (the caller has already returned for everyone else). */
    static void release(LivingShieldBlockEvent event, LivingEntity player, boolean perfect) {
        Armed armed = ARMED.get(player.getUUID());
        if (armed == null) {
            return;
        }
        long now = player.level().getGameTime();
        if (now >= armed.expiresAt) {
            ARMED.remove(player.getUUID());   // ran out unspent: the vis is lost
            GuardSync.disarmed(player);
            return;
        }
        if (!event.getBlocked() || !ShieldFoci.holdsFocusShield(player)) {
            return;
        }
        int raised = player.getTicksUsingItem();
        // PROVISIONAL(cw-riposte-perfect): releases on Castle Lib's perfect block, not on riposte.parryTicks
        if (!player.isUsingItem() || !perfect) {
            return;
        }
        long raiseStart = now - raised;
        if (armed.lastRaise == raiseStart) {
            return;   // one release per raise
        }
        LivingEntity attacker = attacker(event.getDamageSource(), player);
        if (attacker == null) {
            return;
        }
        if (!(player instanceof net.minecraft.world.entity.player.Player) && armed.cost > 0
                && !dev.movingcastle.thaumicconcilium.integration.castlelib.MobGuard.pay(player, armed.cost)) {
            return;   // a mob that cannot pay releases nothing; the block still counts and the charge stays
        }
        armed.lastRaise = raiseStart;
        armed.expiresAt = now + armed.windowTicks;
        if (--armed.charges <= 0) {
            ARMED.remove(player.getUUID());
        }
        SpellContinuation base = armed.continuation;
        SpellContinuation parried = new SpellContinuation(base.nodes(), base.state().multiply(SpellStats.POWER, PARRY_POWER),
                base.caster(), base.castId());
        Vec3 direction = attacker.getBoundingBox().getCenter().subtract(player.getEyePosition());
        // PROVISIONAL(cw-riposte-perfect): the price is taken from the shield itself; the perfect block sets event wear to 0
        player.getUseItem().hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        GuardSync.released(player, Math.max(0, armed.charges), armed.expiresAt, direction);
        if (player instanceof dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark
                && attacker instanceof net.minecraft.server.level.ServerPlayer riposted) {
            dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark.teach(riposted);   // C2 part 3: being riposted
        }
        Spells.resume((net.minecraft.server.level.ServerLevel) player.level(), parried, List.of(SpellTarget.entity(attacker, direction)));
    }

    /** The creature to strike: the melee attacker, or a projectile's owner within range; null if none can be reached. */
    private static LivingEntity attacker(DamageSource source, LivingEntity player) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof Projectile projectile) {
            if (projectile.getOwner() instanceof LivingEntity owner && owner != player && owner.isAlive()
                    && owner.distanceTo(player) <= TCConfig.RIPOSTE_RANGE.get()) {
                return owner;
            }
            return null;
        }
        if (direct instanceof LivingEntity living && living != player && living.isAlive()) {
            return living;
        }
        return null;
    }


    // ------------------------------------------------------------------------------ rules and cleanup

    /** Riposte needs a shield in the off hand: refused before any vis is paid. */
    @SubscribeEvent
    public static void onCast(SpellCastEvent.Pre event) {
        boolean riposte = SpellTrees.contains(event.spell(), SpellTrees.part("riposte"));
        // a mob caster is let through: its kit has already checked its shield (casting mobs C1)
        boolean mobCaster = event.caster() instanceof net.minecraft.world.entity.Mob;
        if ((riposte || SpellTrees.contains(event.spell(), SpellTrees.part("aegis"))) && !mobCaster && !ShieldFoci.castFromWornBracelet(event.caster())) {
            event.setCanceled(true);
            if (event.caster() instanceof ServerPlayer player) {
                player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("message.thaumicconcilium.shield_focus_needs_worn_bracelet")
                        .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC)));
            }
            return;
        }
        boolean aegis = !riposte && SpellTrees.contains(event.spell(), SpellTrees.part("aegis"));
        if (riposte
                && !((event.caster() instanceof ServerPlayer || mobCaster) && ShieldFoci.holdsFocusShield(event.caster()))) {
            event.setCanceled(true);
            if (event.caster() instanceof ServerPlayer player) {
                String key = ShieldFoci.holdsPlainShield(player) ? "message.thaumicconcilium.shield_focus_needs_thaumic_shield"
                        : "message.thaumicconcilium.riposte_needs_shield";
                player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable(key)
                        .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC)));
            }
        } else if (aegis && !ShieldFoci.holdsFocusShield(event.caster())) {
            // S5b-9: Aegis needs a thaumic shield in the off hand; no shield and a plain shield are both refused
            event.setCanceled(true);
            if (event.caster() instanceof ServerPlayer player) {
                player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("message.thaumicconcilium.shield_focus_needs_thaumic_shield")
                        .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC)));
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!ARMED.isEmpty()) {
            ARMED.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (!ARMED.isEmpty() && !event.getEntity().level().isClientSide && ARMED.remove(event.getEntity().getUUID()) != null) {
            GuardSync.disarmed(event.getEntity());
        }
    }

    /** A mob that leaves the level (unloaded, discarded) drops its arming; a player keeps theirs across dimensions. */
    @SubscribeEvent
    public static void left(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
        if (!ARMED.isEmpty() && !event.getLevel().isClientSide && event.getEntity() instanceof LivingEntity living
                && !(living instanceof net.minecraft.world.entity.player.Player)) {
            ARMED.remove(living.getUUID());
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        ARMED.clear();
    }
}
