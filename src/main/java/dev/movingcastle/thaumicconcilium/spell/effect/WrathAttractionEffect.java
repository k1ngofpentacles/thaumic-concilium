package dev.movingcastle.thaumicconcilium.spell.effect;

import com.leclowndu93150.thaumaturge.api.spell.behavior.AbstractEffectBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.movingcastle.thaumicconcilium.entity.WrathEffect;
import dev.movingcastle.thaumicconcilium.registry.TCEntities;
import dev.movingcastle.thaumicconcilium.registry.TCSounds;
import dev.movingcastle.thaumicconcilium.registry.TCSpellBehaviors;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Wrath Attraction: every hostile creature within {@code 5 + 5 * reach} blocks turns its anger on the target.
 * Straight off the origin (or through Self) that is the caster, as in the original, so the best-armoured member of
 * a party can draw the mob; aimed with a delivery, it marks someone else. A burning sigil of Ira rises over the
 * target. With <b>burnout</b> (old upgrade) the embittered creatures are also badly weakened.
 */
public final class WrathAttractionEffect extends AbstractEffectBehavior {
    public static final MapCodec<WrathAttractionEffect> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.floatRange(1.0F, 64.0F).optionalFieldOf("base_radius", 5.0F).forGetter(WrathAttractionEffect::baseRadius),
            Codec.floatRange(0.0F, 64.0F).optionalFieldOf("radius_per_reach", 5.0F).forGetter(WrathAttractionEffect::radiusPerReach)
    ).apply(i, WrathAttractionEffect::new));

    private final float baseRadius;
    private final float radiusPerReach;

    public WrathAttractionEffect(float baseRadius, float radiusPerReach) {
        this.baseRadius = baseRadius;
        this.radiusPerReach = radiusPerReach;
    }

    public float baseRadius() {
        return this.baseRadius;
    }

    public float radiusPerReach() {
        return this.radiusPerReach;
    }

    @Override
    public SpellBehaviorType<?> type() {
        return TCSpellBehaviors.WRATH_ATTRACTION.get();
    }

    @Override
    protected boolean widens() {
        return false;
    }

    @Override
    protected void apply(CastContext ctx, SpellTarget target, float power, int index) {
        LivingEntity taunter = target.entity().orElse(null) instanceof LivingEntity l ? l : ctx.caster();
        if (taunter == null) {
            return;
        }
        ServerLevel level = ctx.level();
        boolean burnout = ctx.setting("burnout") == 1;
        double range = this.baseRadius + this.radiusPerReach * ctx.setting("reach");
        Vec3 at = target.position();
        for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(range),
                m -> m instanceof Enemy && m != taunter && m.isAlive())) {
            mob.setTarget(taunter);
            mob.setLastHurtByMob(taunter);
            if (burnout) {
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 3));
            }
        }
        level.playSound(null, taunter.getX(), taunter.getY(), taunter.getZ(), TCSounds.IRA.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
        WrathEffect sigil = TCEntities.WRATH_EFFECT.get().create(level);
        if (sigil != null) {
            sigil.moveTo(taunter.getX(), taunter.getY(), taunter.getZ(), taunter.getYRot(), 0.0F);
            sigil.setBurnout(burnout);
            level.addFreshEntity(sigil);
        }
    }
}
