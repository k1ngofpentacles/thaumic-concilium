package dev.movingcastle.thaumicconcilium.integration.castlelib;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.movingcastle.castlelib.mobcast.CastBudget;
import dev.movingcastle.castlelib.mobcast.CastMoveType;
import dev.movingcastle.castlelib.mobcast.MoveSpec;
import dev.movingcastle.thaumicconcilium.TCConfig;
import dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum;
import dev.movingcastle.thaumicconcilium.spell.DrumCastable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * {@code thaumicconcilium:drum} {@code {preset | spell, beats (4)}}: the mob plays the drum it holds; on each contact tick of
 * the beat ({@link MobGuard#BEAT_TICKS}, {@link MobGuard#CONTACT_TICK}) it casts once through {@code DrumStance.run}, paying the
 * spell's cost times the drum multiplier from its budget. It stops early if the budget is short.
 */
public record DrumMove(Either<ResourceKey<Spell>, Spell> spell, int beats) implements MoveSpec {
    public static final MapCodec<DrumMove> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            MobSpells.FIELD.forGetter(DrumMove::spell),
            Codec.INT.optionalFieldOf("beats", 4).forGetter(DrumMove::beats)
    ).apply(i, DrumMove::new));

    @Override
    public CastMoveType<?> type() {
        return CastleLibMobCast.DRUM.get();
    }

    /** The mob's drum hand (the main hand wins), or null. Mirrors the client's {@code DrumPose.holdingHand}. */
    @Nullable
    static InteractionHand holdingHand(LivingEntity e) {
        if (e.getMainHandItem().getItem() instanceof ThaumaturgeDrum) {
            return InteractionHand.MAIN_HAND;
        }
        return e.getOffhandItem().getItem() instanceof ThaumaturgeDrum ? InteractionHand.OFF_HAND : null;
    }

    /** A {@code thaumaturge:focus_1} carrying the spell, the shape {@code DrumCastable} reads. */
    static ItemStack focusOf(Spell spell) {
        ItemStack focus = new ItemStack(TTItems.FOCUS_1.get());
        Spells.setSpell(focus, spell);
        return focus;
    }

    /** One beat's price in centivis: the spell's cost times the drum multiplier, rounded up. */
    static int beatCost(int spellCost) {
        return (int) Math.ceil(spellCost * TCConfig.DRUM_VIS_COST_MULTIPLIER.get() - 1e-4);
    }

    public static final class Type implements CastMoveType<DrumMove> {
        @Override
        public MapCodec<DrumMove> codec() {
            return CODEC;
        }

        @Override
        public boolean canRun(Mob mob, DrumMove spec, LivingEntity target) {
            Spell spell = MobSpells.resolve(mob, spec.spell());
            return spell != null && holdingHand(mob) != null && !mob.isUsingItem()
                    && CastBudget.spellCost(spell, MobSpells.tierOf(mob), mob.level()) >= 0
                    && DrumCastable.isCastable(focusOf(spell), mob.level().registryAccess());
        }

        @Override
        public int telegraphTicks(DrumMove spec) {
            return 0;
        }

        /** One beat's cost; the goal checks only the first. */
        @Override
        public int costCentivis(Mob mob, DrumMove spec) {
            Spell spell = MobSpells.resolve(mob, spec.spell());
            if (spell == null) {
                return 0;
            }
            return beatCost(Math.max(0, CastBudget.spellCost(spell, MobSpells.tierOf(mob), mob.level())));
        }

        @Override
        public void run(Mob mob, DrumMove spec, LivingEntity target, CastBudget budget) {
            Spell spell = MobSpells.resolve(mob, spec.spell());
            InteractionHand hand = holdingHand(mob);
            if (spell == null || hand == null || mob.isUsingItem()) {
                return;
            }
            int cost = CastBudget.spellCost(spell, MobSpells.tierOf(mob), mob.level());
            if (cost < 0) {
                return;
            }
            mob.startUsingItem(hand);
            MobGuard.startDrum(mob, spell, focusOf(spell), beatCost(cost), Math.max(1, spec.beats()));
        }
    }
}
