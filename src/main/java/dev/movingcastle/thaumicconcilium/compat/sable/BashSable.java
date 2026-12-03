package dev.movingcastle.thaumicconcilium.compat.sable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Sable and Sable Trees contact for the Bash dash (S5b-3). This class holds no Sable type: the Sable calls sit in
 * {@link SableBash} and {@link TreesBash}, which are loaded only behind {@code ModList.isLoaded}.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class BashSable {
    /**
     * Impulse given to a sublevel the dash runs into, in Sable's impulse unit (mass units times blocks per second, read from
     * the arrow mixin and the {@code /sable} impulse command, which pass a velocity vector as the impulse; Sable's mass unit
     * is not documented). Start: an 80 kg body at the dash speed of 15 blocks per second.
     * PROVISIONAL(S5b-impulse)
     */
    public static final double IMPULSE = 80.0 * 15.0;

    private static boolean sable;
    private static boolean trees;
    private static boolean probed;

    /** Per player, the state of the bash that is running. */
    private static final Map<UUID, Bash> STATE = new HashMap<>();

    private static final class Bash {
        long startTick;
        final Set<UUID> pushed = new HashSet<>();
        boolean felled;
    }

    private BashSable() {
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!STATE.isEmpty()) {
            STATE.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        STATE.clear();
    }

    private static void probe() {
        if (!probed) {
            probed = true;
            ModList mods = ModList.get();
            sable = mods != null && mods.isLoaded("sable");
            trees = sable && mods.isLoaded("sabletrees");
        }
    }

    /** True when Sable is loaded (the holder flag: without it no class in this package but this one is ever loaded). */
    public static boolean sableLoaded() {
        probe();
        return sable;
    }

    public static boolean treesLoaded() {
        probe();
        return trees;
    }

    /**
     * Called once per dash tick, after the dash's own path shoves.
     *
     * @param player    the dashing player
     * @param dir       the horizontal dash direction (unit)
     * @param step      the distance the dash moves per tick
     * @param startTick the game time the bash began (one state per bash)
     * @return true when the dash must stop here (a tree was felled; the trunk is a wall until it falls)
     */
    public static boolean step(ServerPlayer player, Vec3 dir, double step, long startTick) {
        probe();
        if (!sable) {
            return false;
        }
        Bash b = STATE.computeIfAbsent(player.getUUID(), k -> new Bash());
        if (b.startTick != startTick) {
            b.startTick = startTick;
            b.pushed.clear();
            b.felled = false;
        }
        SableBash.push(player, dir, step, b.pushed);
        if (trees && !b.felled && TreesBash.fell(player, dir, step)) {
            b.felled = true;
            return true;
        }
        return false;
    }
}
