package dev.movingcastle.thaumicconcilium.integration.castlelib;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.movingcastle.castlelib.mobcast.CastBudget;
import dev.movingcastle.castlelib.mobcast.CastMoveType;
import dev.movingcastle.castlelib.mobcast.CastRegistries;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.resources.ResourceKey;
import org.slf4j.LoggerFactory;
import dev.movingcastle.castlelib.mobcast.MoveSpec;
import dev.movingcastle.thaumicconcilium.registry.TCEffects;
import dev.movingcastle.thaumicconcilium.spell.ShieldFoci;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * {@code thaumicconcilium:guard} {@code {ticks (40), aegis (false)}}: the mob raises the focus shield in its off hand for
 * {@code ticks} (a countdown in {@link MobGuard}), with the flag {@code thaumicconcilium:blocking} set while it is raised. With
 * {@code aegis} it also gets the Aegis effect for {@code ticks}.
 */
public record GuardMove(int ticks, boolean aegis) implements MoveSpec {
    /** The Aegis preset ({@code castlelib:mob_spell}, from gen_c2_bulwark.py): its spellCost at the kit's tier is the guard's price. */
    public static final ResourceKey<Spell> AEGIS_PRESET = ResourceKey.create(CastRegistries.MOB_SPELL_KEY, ThaumicConcilium.id("aegis"));
    private static boolean warnedMissing;

    /** Centivis for the Aegis of a guard with {@code aegis}: 0 if the preset is missing (logged once). Computed per evaluated move only. */
    static int aegisCost(Mob mob) {
        Spell spell = MobSpells.resolve(mob, Either.left(AEGIS_PRESET));
        if (spell == null) {
            if (!warnedMissing) {
                warnedMissing = true;
                LoggerFactory.getLogger("thaumicconcilium").warn("Aegis preset {} is missing: the guard's Aegis costs nothing", AEGIS_PRESET.location());
            }
            return 0;
        }
        return Math.max(0, CastBudget.spellCost(spell, MobSpells.tierOf(mob), mob.level()));
    }

    public static final MapCodec<GuardMove> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.optionalFieldOf("ticks", 40).forGetter(GuardMove::ticks),
            Codec.BOOL.optionalFieldOf("aegis", false).forGetter(GuardMove::aegis)
    ).apply(i, GuardMove::new));

    @Override
    public CastMoveType<?> type() {
        return CastleLibMobCast.GUARD.get();
    }

    public static final class Type implements CastMoveType<GuardMove> {
        @Override
        public MapCodec<GuardMove> codec() {
            return CODEC;
        }

        @Override
        public boolean canRun(Mob mob, GuardMove spec, LivingEntity target) {
            return ShieldFoci.holdsFocusShield(mob);
        }

        @Override
        public int telegraphTicks(GuardMove spec) {
            return 0;
        }

        @Override
        public int costCentivis(Mob mob, GuardMove spec) {
            return spec.aegis() ? aegisCost(mob) : 0;
        }

        @Override
        public void run(Mob mob, GuardMove spec, LivingEntity target, CastBudget budget) {
            if (!ShieldFoci.holdsFocusShield(mob)) {
                return;
            }
            int ticks = Math.max(1, spec.ticks());
            if (spec.aegis()) {
                if (!budget.pay(aegisCost(mob))) {
                    return;
                }
                mob.addEffect(new MobEffectInstance(TCEffects.AEGIS, ticks));
            }
            MobGuard.raise(mob, ticks);
        }
    }
}
