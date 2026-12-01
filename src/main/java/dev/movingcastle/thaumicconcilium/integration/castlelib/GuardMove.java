package dev.movingcastle.thaumicconcilium.integration.castlelib;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.movingcastle.castlelib.mobcast.CastBudget;
import dev.movingcastle.castlelib.mobcast.CastMoveType;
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
    /**
     * PROVISIONAL(c1-aegis-cost): the host Aegis spell's cost in centivis. There is no Aegis focus preset in the generators
     * (only the spell part, {@code vis 3.0}, so 300 centivis as a bare part), so the brief's rule applies: 0.
     */
    public static final int AEGIS_COST_CENTIVIS = 0;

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
            return spec.aegis() ? AEGIS_COST_CENTIVIS : 0;
        }

        @Override
        public void run(Mob mob, GuardMove spec, LivingEntity target, CastBudget budget) {
            if (!ShieldFoci.holdsFocusShield(mob)) {
                return;
            }
            int ticks = Math.max(1, spec.ticks());
            if (spec.aegis()) {
                if (!budget.pay(AEGIS_COST_CENTIVIS)) {
                    return;
                }
                mob.addEffect(new MobEffectInstance(TCEffects.AEGIS, ticks));
            }
            MobGuard.raise(mob, ticks);
        }
    }
}
