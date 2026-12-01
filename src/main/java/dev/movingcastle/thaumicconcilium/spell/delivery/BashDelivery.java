package dev.movingcastle.thaumicconcilium.spell.delivery;

import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellStats;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.mojang.serialization.MapCodec;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import dev.movingcastle.thaumicconcilium.registry.TCSpellBehaviors;
import dev.movingcastle.thaumicconcilium.spell.BashDash;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

/**
 * Delivery: the Bash focus (design: docs/design/s5-bash-design.md, S5b). With the off-hand shield raised (the gate is
 * {@link dev.movingcastle.thaumicconcilium.spell.Bash}), stores the continuation and starts the dash ({@link BashDash}), which
 * shoves what it passes, fires the cone at the end and pays the price. Widen adds to the cone's reach.
 */
public final class BashDelivery implements SpellBehavior {
    public static final MapCodec<BashDelivery> CODEC = MapCodec.unit(new BashDelivery());
    /** Reach in blocks before Widen. */
    public static final double BASE_REACH = 3.0;
    /** Half the cone: 45 degrees (90 total), 60 (120 total) from a terrasteel bracelet. */
    public static final double HALF_ANGLE = Math.toRadians(45.0);
    public static final double HALF_ANGLE_WIDE = Math.toRadians(60.0);
    public static final int MAX_TARGETS = 8;
    /** Knockback strength: fixed, power does not scale it. */
    public static final double KNOCKBACK = 1.0;

    @Override
    public SpellBehaviorType<?> type() {
        return TCSpellBehaviors.BASH.get();
    }

    @Override
    public void execute(CastContext ctx, List<SpellTarget> incoming) {
        if (!(ctx.caster() instanceof ServerPlayer player) || !ctx.hasNext() || BashDash.active(player)) {
            return;
        }
        boolean wide = ThaumicBasesCompat.isTerrasteelCast();
        double reach = BASE_REACH + ctx.state().get(SpellStats.RADIUS);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), TTSounds.RUNICSHIELDEFFECT.get(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        BashDash.start(player, ctx.continuation(), wide, reach);   // the children run as the dash and its cone reach creatures
    }

    @Override
    public boolean standalone() {
        return false;
    }
}
