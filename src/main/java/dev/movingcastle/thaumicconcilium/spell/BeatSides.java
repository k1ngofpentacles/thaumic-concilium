package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.api.spell.event.SpellEffectEvent;
import com.leclowndu93150.thaumaturge.content.entity.EntityCultist;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * The side filter of a mob's drum beat (C3b part 2). Thaumaturge's Aura takes every living thing but the caster, so while a
 * {@code Mob} plays a beat through {@code MobGuard} an Imbue lands only on the caster's side and every other effect only on
 * the other side; a harmful effect (the Burst's splash, which skips {@link SpellEffectEvent}) is refused on the caster's side.
 * Players' drums never set the beat caster, so they are untouched. Both listeners return at once when no beat runs.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class BeatSides {
    private static final String IMBUE = "thaumaturge:imbue";
    private static final ThreadLocal<LivingEntity> CASTER = new ThreadLocal<>();

    private BeatSides() {
    }

    /** Runs one beat with {@code caster} as the beat caster; a nested beat restores the outer caster after it. */
    public static void run(LivingEntity caster, Runnable beat) {
        LivingEntity outer = CASTER.get();
        CASTER.set(caster);
        try {
            beat.run();
        } finally {
            if (outer == null) {
                CASTER.remove();
            } else {
                CASTER.set(outer);
            }
        }
    }

    /** Whether {@code t} is on {@code c}'s side: itself, an ally, a cultist beside a cultist, or a drum summon of either side. */
    static boolean friendly(LivingEntity c, LivingEntity t) {
        if (c == t || c.isAlliedTo(t) || t.isAlliedTo(c)) {
            return true;
        }
        if (c instanceof EntityCultist && t instanceof EntityCultist) {
            return true;
        }
        return DrumSummons.friendly(c, c, t);
    }

    @SubscribeEvent
    public static void onEffect(SpellEffectEvent event) {
        LivingEntity caster = CASTER.get();
        if (caster == null || event.context().caster() != caster) {
            return;
        }
        Entity hit = event.target().entity().orElse(null);
        if (!(hit instanceof LivingEntity t)) {
            return;
        }
        boolean imbue = IMBUE.equals(event.context().partKey().location().toString());
        if (friendly(caster, t) != imbue) {
            event.setCanceled(true);
        } else if (!imbue && t instanceof net.minecraft.server.level.ServerPlayer player
                && caster instanceof dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard) {
            // C3b part 3: a bard's non-imbue effect passed the filter on a player: it is met
            dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard.teach(player);
        }
    }

    @SubscribeEvent
    public static void onApplicable(MobEffectEvent.Applicable event) {
        LivingEntity caster = CASTER.get();
        if (caster == null || event.getEffectInstance().getEffect().value().getCategory() != MobEffectCategory.HARMFUL) {
            return;
        }
        if (friendly(caster, event.getEntity())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        } else if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player
                && caster instanceof dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard) {
            // C3b part 3: the Burst's splash skips SpellEffectEvent; a harmful effect reaching a player is the beat's other way in
            dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard.teach(player);
        }
    }
}
