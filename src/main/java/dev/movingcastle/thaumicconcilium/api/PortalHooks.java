package dev.movingcastle.thaumicconcilium.api;

import dev.movingcastle.thaumicconcilium.entity.mob.LesserCrimsonPortal;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What a Lesser Crimson Portal tells others after a wave. Interstice sets this (split, 2026-12-03); with none set the port
 * behaves as the original (nothing more happens).
 */
public final class PortalHooks {
    /** Called after a wave that spawned a minion. */
    public interface WaveListener {
        void onWave(LesserCrimsonPortal portal, ServerLevel level);
    }

    private static volatile WaveListener waveListener;

    private PortalHooks() {
    }

    /** Interstice sets this (split, 2026-12-03); with none set the port behaves as the original. */
    public static void setWaveListener(@Nullable WaveListener listener) {
        waveListener = listener;
    }

    /** Called by the portal after each minion wave. */
    public static void waveSpawned(LesserCrimsonPortal portal, ServerLevel level) {
        WaveListener listener = waveListener;
        if (listener != null) {
            listener.onWave(portal, level);
        }
    }
}
