package dev.movingcastle.thaumicconcilium.integration.castlelib;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import dev.movingcastle.castlelib.mobcast.CastBudget;
import dev.movingcastle.castlelib.mobcast.CastKits;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum;
import dev.movingcastle.thaumicconcilium.spell.BeatSides;
import dev.movingcastle.thaumicconcilium.spell.DrumStance;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * The server-side state of the mob guard and drum moves, and the hooks the shield foci call for mobs (casting mobs C1).
 * Nothing ticks for idle mobs: {@link #tick} returns at once while both maps are empty, and a mob is in a map only between a
 * move starting and ending. Server thread only.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class MobGuard {
    private MobGuard() {
    }

    public static final ResourceLocation BLOCK_LANDED = ThaumicConcilium.id("block_landed");
    public static final String BLOCKING = ThaumicConcilium.MODID + ":blocking";

    /**
     * The drum's beat, as the client's {@code DrumBeat} has it ({@code DRUM_BEAT_TICKS}, {@code DRUM_CONTACT_TICK}); that class is
     * in {@code client/}, which common code must not load, so the numbers are repeated here and a test asserts they are equal.
     */
    public static final int BEAT_TICKS = 8;
    public static final int CONTACT_TICK = 2;

    private static final class Guard {
        int remaining;
    }

    private static final class Drum {
        Spell spell;
        ItemStack focus;
        int cost;
        int beatsLeft;
        int lastTick = -1;
    }

    private static final Map<UUID, Guard> GUARDS = new HashMap<>();
    private static final Map<UUID, Drum> DRUMS = new HashMap<>();

    /** A mob pays from its casting budget; false (nothing taken) if it cannot. */
    public static boolean pay(LivingEntity who, int centivis) {
        return centivis <= 0 || (who instanceof Mob mob && CastBudget.of(mob).pay(centivis));
    }

    /** A focus shield blocked a hit: the riposte chain's trigger. */
    public static void blockLanded(Mob mob) {
        CastKits.fire(mob, BLOCK_LANDED);
    }

    static void raise(Mob mob, int ticks) {
        if (!mob.isUsingItem()) {
            mob.startUsingItem(InteractionHand.OFF_HAND);
        }
        Guard guard = GUARDS.computeIfAbsent(mob.getUUID(), k -> new Guard());
        guard.remaining = ticks;
        CastKits.setFlag(mob, BLOCKING, true);
    }

    static void startDrum(Mob mob, Spell spell, ItemStack focus, int cost, int beats) {
        Drum drum = new Drum();
        drum.spell = spell;
        drum.focus = focus;
        drum.cost = cost;
        drum.beatsLeft = beats;
        DRUMS.put(mob.getUUID(), drum);
    }

    /** Whether a guard countdown or drum is running for the mob (tests). */
    public static boolean busy(Mob mob) {
        return GUARDS.containsKey(mob.getUUID()) || DRUMS.containsKey(mob.getUUID());
    }

    private static void lower(Mob mob) {
        GUARDS.remove(mob.getUUID());
        CastKits.setFlag(mob, BLOCKING, false);
        mob.stopUsingItem();
    }

    private static void endDrum(Mob mob) {
        DRUMS.remove(mob.getUUID());
        mob.stopUsingItem();
    }

    @SubscribeEvent
    public static void tick(EntityTickEvent.Post event) {
        if (GUARDS.isEmpty() && DRUMS.isEmpty()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide) {
            return;
        }
        Guard guard = GUARDS.get(mob.getUUID());
        if (guard != null && (--guard.remaining <= 0 || !mob.isUsingItem())) {
            lower(mob);
        }
        Drum drum = DRUMS.get(mob.getUUID());
        if (drum == null) {
            return;
        }
        if (!mob.isUsingItem() || !(mob.getUseItem().getItem() instanceof ThaumaturgeDrum)) {
            DRUMS.remove(mob.getUUID());
            return;
        }
        int used = mob.getTicksUsingItem();
        if (used == drum.lastTick) {
            return;
        }
        drum.lastTick = used;
        if (used < 0 || used % BEAT_TICKS != CONTACT_TICK) {
            return;
        }
        if (!CastBudget.of(mob).pay(drum.cost)) {
            endDrum(mob);
            return;
        }
        BeatSides.run(mob, () -> DrumStance.run(mob, () -> Spells.cast(mob, drum.focus, drum.spell, List.of(SpellTarget.origin(mob)), 1.0F)));
        if (--drum.beatsLeft <= 0) {
            endDrum(mob);
        }
    }

    @SubscribeEvent
    public static void left(EntityLeaveLevelEvent event) {
        if ((!GUARDS.isEmpty() || !DRUMS.isEmpty()) && !event.getLevel().isClientSide && event.getEntity() instanceof Mob mob) {
            if (GUARDS.remove(mob.getUUID()) != null) {
                CastKits.setFlag(mob, BLOCKING, false);
            }
            DRUMS.remove(mob.getUUID());
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        GUARDS.clear();
        DRUMS.clear();
    }
}
