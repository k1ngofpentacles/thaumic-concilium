package dev.movingcastle.thaumicconcilium.registry;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Mob effects: Aegis (the Crimson Dagger's Bleed and Stunned moved to Interstice, split 2026-12-03). */
public final class TCEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ThaumicConcilium.MODID);

    /**
     * Shield foci: while its holder's shield is raised, hits from any side and magic damage count as blocked, at double shield wear
     * (read by {@code spell.GuardEvents}; no tick). Beneficial, so it shows as the holder's own buff; the colour is the cycle 2 look's.
     */
    public static final DeferredHolder<MobEffect, MobEffect> AEGIS = EFFECTS.register("aegis",
            () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.BENEFICIAL, 0x7FB2FF) { });

    private TCEffects() {
    }
}
