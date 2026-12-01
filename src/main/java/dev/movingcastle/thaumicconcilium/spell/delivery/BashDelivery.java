package dev.movingcastle.thaumicconcilium.spell.delivery;

import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellStats;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.content.spell.world.SpellTargeting;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.mojang.serialization.MapCodec;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import dev.movingcastle.thaumicconcilium.registry.TCSpellBehaviors;
import dev.movingcastle.thaumicconcilium.spell.Bash;
import dev.movingcastle.thaumicconcilium.spell.GuardSync;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Delivery: the Bash focus (design: docs/design/s5-bash-design.md). With the off-hand shield raised (the gate is {@link Bash}),
 * shoves up to eight creatures in a cone before the caster and runs the children once on each; the cone is the host spray's
 * (livingWithin + withinCone + canSee). Widen adds to the reach. The price is {@link Bash#pay}.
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

    /** The creatures a bash from {@code caster} reaches: in the cone before the eyes, in sight, nearest first, at most eight. */
    public static List<LivingEntity> targets(Level level, LivingEntity caster, double halfAngleRad, double reach) {
        Vec3 apex = caster.getEyePosition();
        Vec3 axis = caster.getLookAngle();
        double halfCos = Math.cos(halfAngleRad);
        List<LivingEntity> caught = SpellTargeting.livingWithin(level, apex, reach,
                living -> living != caster && living.isAlive()
                        && SpellTargeting.withinCone(apex, axis, living, reach, halfCos)
                        && SpellTargeting.canSee(level, apex, living, caster));
        caught = new ArrayList<>(caught);
        caught.sort(Comparator.comparingDouble(living -> living.distanceToSqr(apex)));
        return caught.size() > MAX_TARGETS ? new ArrayList<>(caught.subList(0, MAX_TARGETS)) : caught;
    }

    @Override
    public void execute(CastContext ctx, List<SpellTarget> incoming) {
        if (!(ctx.caster() instanceof ServerPlayer player) || !ctx.hasNext()) {
            return;
        }
        boolean wide = ThaumicBasesCompat.isTerrasteelCast();
        double reach = BASE_REACH + ctx.state().get(SpellStats.RADIUS);
        List<LivingEntity> hit = targets(ctx.level(), player, wide ? HALF_ANGLE_WIDE : HALF_ANGLE, reach);
        Vec3 apex = player.getEyePosition();
        List<SpellTarget> out = new ArrayList<>();
        for (LivingEntity living : hit) {
            living.knockback(KNOCKBACK, player.getX() - living.getX(), player.getZ() - living.getZ());
            living.hurtMarked = true;
            out.add(SpellTarget.entity(living, living.getBoundingBox().getCenter().subtract(apex)));
        }
        Bash.pay(player);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), TTSounds.RUNICSHIELDEFFECT.get(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        GuardSync.bash(player, wide);
        if (!out.isEmpty()) {
            ctx.proceed(out);
        }
    }

    @Override
    public boolean standalone() {
        return false;
    }
}
