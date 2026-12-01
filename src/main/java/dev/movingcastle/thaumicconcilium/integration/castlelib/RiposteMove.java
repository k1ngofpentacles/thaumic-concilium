package dev.movingcastle.thaumicconcilium.integration.castlelib;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellContinuation;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellState;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.movingcastle.castlelib.mobcast.CastBudget;
import dev.movingcastle.castlelib.mobcast.CastMoveType;
import dev.movingcastle.castlelib.mobcast.MoveSpec;
import dev.movingcastle.thaumicconcilium.spell.Riposte;
import dev.movingcastle.thaumicconcilium.spell.ShieldFoci;
import dev.movingcastle.thaumicconcilium.spell.SpellTrees;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

/**
 * {@code thaumicconcilium:riposte} {@code {preset | spell, window (200)}}: arms the mob's shield with a spell. No player is
 * needed: the continuation is built directly (the nodes beneath the spell's riposte part if it has one, else the root's
 * children) and handed to {@link Riposte#arm}, with the spell's cost stored for the release to pay. The move itself is free.
 */
public record RiposteMove(Either<ResourceKey<Spell>, Spell> spell, int window) implements MoveSpec {
    public static final MapCodec<RiposteMove> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            MobSpells.FIELD.forGetter(RiposteMove::spell),
            Codec.INT.optionalFieldOf("window", 200).forGetter(RiposteMove::window)
    ).apply(i, RiposteMove::new));

    @Override
    public CastMoveType<?> type() {
        return CastleLibMobCast.RIPOSTE.get();
    }

    /** The nodes to release: beneath the riposte part if the spell has one, else the root's children. */
    static List<SpellNode> payload(Spell spell) {
        SpellNode found = find(spell.root());
        return (found != null ? found : spell.root()).children();
    }

    @Nullable
    private static SpellNode find(SpellNode node) {
        if (node.part().equals(SpellTrees.part("riposte"))) {
            return node;
        }
        for (SpellNode child : node.children()) {
            SpellNode hit = find(child);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    public static final class Type implements CastMoveType<RiposteMove> {
        @Override
        public MapCodec<RiposteMove> codec() {
            return CODEC;
        }

        @Override
        public boolean canRun(Mob mob, RiposteMove spec, LivingEntity target) {
            return ShieldFoci.holdsFocusShield(mob) && Riposte.charges(mob) == 0 && cost(mob, spec) >= 0;
        }

        private static int cost(Mob mob, RiposteMove spec) {
            Spell spell = MobSpells.resolve(mob, spec.spell());
            return spell == null ? -1 : CastBudget.spellCost(spell, MobSpells.tierOf(mob), mob.level());
        }

        @Override
        public int telegraphTicks(RiposteMove spec) {
            return 0;
        }

        /** Free now: the spell's cost is paid at release. */
        @Override
        public int costCentivis(Mob mob, RiposteMove spec) {
            return 0;
        }

        @Override
        public void run(Mob mob, RiposteMove spec, LivingEntity target, CastBudget budget) {
            Spell spell = MobSpells.resolve(mob, spec.spell());
            if (spell == null) {
                return;
            }
            int cost = CastBudget.spellCost(spell, MobSpells.tierOf(mob), mob.level());
            if (cost < 0 || !ShieldFoci.holdsFocusShield(mob)) {
                return;
            }
            SpellContinuation continuation = new SpellContinuation(payload(spell), SpellState.DEFAULT,
                    Optional.of(mob.getUUID()), UUID.randomUUID());
            Riposte.arm(mob, continuation, Math.max(1, spec.window()), null, cost);
        }
    }
}
