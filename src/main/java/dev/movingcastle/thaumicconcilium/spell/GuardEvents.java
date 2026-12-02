package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.registry.TTDamageTypeTags;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.registry.TCEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

/**
 * The one shield-block listener of the shield foci. {@code LivingShieldBlockEvent} fires on every hurt of every living entity,
 * so it returns at once unless the entity wears the Aegis effect or holds an armed Riposte.
 * <p>
 * Aegis comes first, so a block it forces counts for Riposte. It does exactly what Thaumaturge's {@code ShieldEvents.onShieldBlock}
 * does for its warding shields (a hit the shield did not stop is stopped, at double shield wear), but for every source with an
 * attacker or in {@code thaumaturge:warded_by_shields}, from any side, and only while the shield is raised. Never fall, fire,
 * drowning, starvation or the void. Runs after Thaumaturge's own listener (low priority).
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class GuardEvents {
    private GuardEvents() {
    }

    /**
     * The guard goes up: a shield of the thaumic line raised from the off hand (user, 2026-12-01: shield spells need audio for their
     * events). One sound per raise, played by the server to everyone near; the other shield sounds ride on the look messages.
     */
    @SubscribeEvent
    public static void raise(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start event) {
        LivingEntity who = event.getEntity();
        if (who.level().isClientSide || event.getItem() != who.getOffhandItem() || !ShieldFoci.holdsFocusShield(who)) {
            return;
        }
        who.level().playSound(null, who.getX(), who.getY(), who.getZ(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_IRON,
                net.minecraft.sounds.SoundSource.PLAYERS, RAISE_VOLUME, RAISE_PITCH);
    }

    static final float RAISE_VOLUME = 0.6F;
    static final float RAISE_PITCH = 1.2F;

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        LivingEntity who = event.getEntity();
        if (who.level().isClientSide) {
            return;
        }
        boolean aegis = who.hasEffect(TCEffects.AEGIS);
        boolean armed = Riposte.isArmed(who);
        boolean mob = who instanceof net.minecraft.world.entity.Mob;
        if (!aegis && !armed && !mob) {
            return;
        }
        // USER card cw-1 A: Riposte releases on a perfect block. Read before Castle Lib (LOWEST) consumes the window; a block
        // Aegis forces inside it is perfect too (USER card cw-2 B), so it releases and its double wear becomes 0.
        boolean perfect = dev.movingcastle.castlelib.combat.window.CombatWindows.isOpen(who,
                dev.movingcastle.castlelib.combat.window.PerfectBlock.KIND);
        if (aegis) {
            force(event, who);
        }
        if (armed) {
            Riposte.release(event, who, perfect);
        }
        // casting mobs C1: every block a mob's raised focus shield lands, released or not, is the riposte chain's trigger
        if (mob && event.getBlocked() && ShieldFoci.holdsFocusShield(who)) {
            dev.movingcastle.thaumicconcilium.integration.castlelib.MobGuard.blockLanded((net.minecraft.world.entity.Mob) who);
            // C2 part 3: a Bulwark that blocks a player's hit (a projectile's owner counts) teaches the hint entry
            if (who instanceof dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark
                    && event.getDamageSource().getEntity() instanceof ServerPlayer hitter) {
                dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark.teach(hitter);
            }
        }
    }

    /** C2 part 3: a player killed by a Bulwark learns the hint entry (the knowledge attachment is copyOnDeath, TTAttachments :48). */
    @SubscribeEvent
    public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().getEntity() instanceof dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark) {
            dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark.teach(player);
        }
        // C3b part 3: a player killed by a bard (its drum strike), or a player who kills one, learns the bard's hint and the drum key
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().getEntity() instanceof dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard) {
            dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard.teach(player);
        }
        if (event.getEntity() instanceof dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard
                && event.getSource().getEntity() instanceof ServerPlayer killer) {
            dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard.teach(killer);
        }
    }

    private static void force(LivingShieldBlockEvent event, LivingEntity who) {
        if (event.getOriginalBlock() || !who.isBlocking() || event.getBlockedDamage() <= 0.0F || !ShieldFoci.holdsFocusShield(who)) {
            return;
        }
        var source = event.getDamageSource();
        if (source.getEntity() != null || source.is(TTDamageTypeTags.WARDED_BY_SHIELDS)) {
            event.setBlocked(true);
            event.setShieldDamage(event.getBlockedDamage() * 2.0F);
            // USER card cw-2 B: inside the perfect window Castle Lib then sets this wear to 0 (a timed forced block is free)
            GuardSync.aegisBlock(who, source.getSourcePosition());   // the client plays its sound with the flash (client/ShieldSounds)
        }
    }
}
