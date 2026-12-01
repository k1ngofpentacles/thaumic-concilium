package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

import java.util.function.Supplier;

/**
 * The shield foci's sounds (user, 2026-12-01: "All the shield spells need audio for their events"). Each one is played on the
 * client by the same look message that draws the event (GuardFx, BashFx, AegisCoverFx), so sound and picture land on the same
 * tick, in play and in the render harness alike; the server no longer plays them. The guard raise has no message: it is played
 * by the server ({@code spell/GuardEvents#raise}).
 *
 * <p>Thaumaturge's own sounds first (its author allows our use; credited in CREDITS.md), vanilla where it has none that fits:
 * runic shield charge for anything going up (Riposte armed, the Aegis ward), runic shield effect for anything a ward stops,
 * wind for the Bash dash, wand fail for a refused cast; vanilla beacon power-up for the Aegis cover spreading, sweep for the Riposte strike, knockback for a Bash shove and
 * the mace's ground smash for the Bash cone.
 */
public final class ShieldSounds {
    private ShieldSounds() {
    }

    /** A state message for an entity the client has had for fewer ticks than this is a tracking catch-up, not an event: no sound. */
    public static final int CATCH_UP_TICKS = 5;

    public static final int ARMED = 0;
    public static final int RELEASED = 1;
    public static final int RELEASED_STRIKE = 2;
    public static final int AEGIS_ON = 3;
    public static final int AEGIS_BLOCK = 4;
    public static final int COVER_ON = 5;
    public static final int TANK = 6;
    public static final int TANK_RING = 7;
    public static final int BASH_START = 8;
    public static final int BASH_WIND = 9;
    public static final int BASH_SHOVE = 10;
    public static final int BASH_CONE = 11;
    public static final int REFUSED = 12;

    /** {volume, pitch, pitch spread} per sound above; a table so the render harness can tune it ("tables"). */
    public static final float[][] LEVELS = {
            {0.8F, 1.3F, 0.0F},    // ARMED: runic shield charge, quick and high
            {0.7F, 1.3F, 0.1F},    // RELEASED: runic shield effect, the discharge
            {1.0F, 1.15F, 0.1F},   // RELEASED_STRIKE: vanilla sweep, the counter-blow
            {0.8F, 0.8F, 0.0F},    // AEGIS_ON: runic shield charge, low: the ward rises
            {0.66F, 1.1F, 0.1F},   // AEGIS_BLOCK: runic shield effect (as the host's runic shielding plays it)
            {0.6F, 1.6F, 0.0F},    // COVER_ON: vanilla beacon power-up, high: the ward spreads to allies (layers over AEGIS_ON on the caster)
            {1.0F, 0.8F, 0.4F},    // TANK: vanilla shield block
            {0.5F, 1.4F, 0.1F},    // TANK_RING: runic shield effect, faint
            {0.6F, 1.0F, 0.0F},    // BASH_START: runic shield effect, the shield flares
            {0.9F, 1.4F, 0.1F},    // BASH_WIND: wind, the dash
            {0.9F, 0.9F, 0.2F},    // BASH_SHOVE: vanilla knockback, per creature
            {0.7F, 1.1F, 0.1F},    // BASH_CONE: vanilla mace ground smash
            {0.5F, 1.0F, 0.0F},    // REFUSED: wand fail (caster only)
    };

    private static final java.util.List<Supplier<SoundEvent>> EVENTS = java.util.List.of(
            TTSounds.RUNICSHIELDCHARGE::get,
            TTSounds.RUNICSHIELDEFFECT::get,
            () -> SoundEvents.PLAYER_ATTACK_SWEEP,
            TTSounds.RUNICSHIELDCHARGE::get,
            TTSounds.RUNICSHIELDEFFECT::get,
            () -> SoundEvents.BEACON_ACTIVATE,
            () -> SoundEvents.SHIELD_BLOCK,
            TTSounds.RUNICSHIELDEFFECT::get,
            TTSounds.RUNICSHIELDEFFECT::get,
            TTSounds.WIND::get,
            () -> SoundEvents.PLAYER_ATTACK_KNOCKBACK,
            () -> SoundEvents.MACE_SMASH_GROUND,
            TTSounds.WANDFAIL::get);

    private static long lastTick = Long.MIN_VALUE;
    private static int lastEntity;
    private static int lastWhich = -1;

    /** Plays sound {@code which} at the entity with this id, if the client has it. */
    public static void at(int entityId, int which) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            at(level.getEntity(entityId), which);
        }
    }

    public static void at(Entity e, int which) {
        if (e == null) {
            return;
        }
        long now = e.level().getGameTime();
        if (now == lastTick && e.getId() == lastEntity && which == lastWhich) {
            return;   // the same sound for the same entity twice in one tick (charges armed together): play it once
        }
        lastTick = now;
        lastEntity = e.getId();
        lastWhich = which;
        float[] l = LEVELS[which];
        float pitch = l[1] + (l[2] > 0.0F ? (e.getRandom().nextFloat() - 0.5F) * l[2] : 0.0F);
        e.level().playLocalSound(e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), EVENTS.get(which).get(),
                SoundSource.PLAYERS, l[0], pitch, false);
    }
}
