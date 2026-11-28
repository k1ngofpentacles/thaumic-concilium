package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.content.entity.EntityCultist;
import dev.movingcastle.thaumicconcilium.network.BloodBurstPayload;
import dev.movingcastle.thaumicconcilium.registry.TCSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Overanimated (original: {@code mobs.Overanimated}, registered only with Thaumic Horizons). A hostile biped with nothing
 * of its own to give: when it dies it comes apart at once into six {@link AliveLimb}s in a burst of blood (original
 * {@code onDeathUpdate}), drops nothing (empty loot table, no equipment) and is worth no experience.
 * <p>Melee speed: the original's {@code EntityAIAttackOnCollide(.., 0.6)} and wander {@code 0.6} map straight across (a 1.7.10
 * AI speed is a multiplier of the movement attribute, as here), the convention of the other phase 4 mobs.
 */
public class Overanimated extends Monster {
    public Overanimated(EntityType<? extends Overanimated> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        // Original: follow range 32, movement 0.5, health 20, damage 5 (and nothing else: no armour).
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.6, false));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.6));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        // Original chance 0 = every check; the player needs sight, the Thaumaturge and the cultist do not.
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 0, true, false, null));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, ThaumaturgeEntity.class, 0, false, false, null));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, EntityCultist.class, 0, false, false, null));
    }

    /** Original {@code onLivingUpdate}: with a target, the head snaps straight onto it (100/100). */
    @Override
    public void aiStep() {
        if (this.getTarget() != null) {
            this.getLookControl().setLookAt(this.getTarget(), 100.0F, 100.0F);
        }
        super.aiStep();
    }

    /** Original: the arm swings on every melee hit ({@code attackEntityAsMob}); vanilla's melee goal swings as well. */
    @Override
    public boolean doHurtTarget(Entity target) {
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        return super.doHurtTarget(target);
    }

    /**
     * Original {@code onDeathUpdate}: no death animation. On the death tick six limbs (types 0..5) and the blood burst, and the
     * body goes. The original skipped {@code onDeath} entirely; here the death event, message and kill credit still run (1.21
     * compatibility: executive call, lane concilium), then the body is removed instead of lying through vanilla's 20 death ticks.
     */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.dead && !this.isRemoved() && this.level() instanceof ServerLevel server) {
            for (int type = 0; type < 6; type++) {
                server.addFreshEntity(AliveLimb.fromParent(server, this, type));
            }
            PacketDistributor.sendToPlayersNear(server, null, this.getX(), this.getY(), this.getZ(), 32.0,
                    new BloodBurstPayload(this.getX(), this.getY(), this.getZ()));
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected int getBaseExperienceReward() {
        return 0;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TCSounds.GARGLE_MANY.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 65;
    }

    @Override
    protected float getSoundVolume() {
        return 0.6F;
    }
}
