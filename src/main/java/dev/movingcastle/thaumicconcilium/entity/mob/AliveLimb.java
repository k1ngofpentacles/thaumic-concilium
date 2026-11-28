package dev.movingcastle.thaumicconcilium.entity.mob;

import dev.movingcastle.thaumicconcilium.registry.TCEntities;
import dev.movingcastle.thaumicconcilium.registry.TCSounds;
import java.util.EnumSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * An Alive Limb (original {@code mobs.ThaumGib}): one organ of a burst {@link Overanimated}, still hunting. Type 0 head, 1 left arm,
 * 2 right arm, 3 body, 4 left leg, 5 right leg. Fast, leaps, and now and then lunges from two to six blocks away.
 * Drops are the loot table {@code entities/alive_limb} (meat chunks, 40/30/30, plus exactly the Looting level).
 */
public class AliveLimb extends Monster {
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(AliveLimb.class, EntityDataSerializers.INT);

    public AliveLimb(EntityType<? extends AliveLimb> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // Original: follow range 32, movement 0.85, health 20, damage 3.
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.85)
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    /**
     * Original {@code ThaumGib(World, parent, type)}: at the parent's x/z, at its box bottom plus 1.5 (head), 1.0 (arms, body) or 0
     * (legs), with its facing, thrown towards a random point around it at speed 0.5.
     */
    public static AliveLimb fromParent(Level level, LivingEntity parent, int type) {
        AliveLimb limb = new AliveLimb(TCEntities.ALIVE_LIMB.get(), level);
        limb.setLimbType(type);
        double lift = type == 0 ? 1.5 : type <= 3 ? 1.0 : 0.0;
        limb.moveTo(parent.getX(), parent.getBoundingBox().minY + lift, parent.getZ(), parent.getYRot(), parent.getXRot());
        double tx = limb.getX() + (-0.5 + level.random.nextGaussian()) * 2.0;
        double tz = limb.getZ() + (-0.5 + level.random.nextGaussian()) * 2.0;
        limb.setDeltaMovement(pushTowards(limb, tx, limb.getY(), tz, 0.5));
        return limb;
    }

    /** The vector from the limb's centre to the point, shortened to length one if longer, times {@code speed}. */
    private static Vec3 pushTowards(AliveLimb limb, double x, double y, double z, double speed) {
        Vec3 d = new Vec3(x - limb.getX(), y - (limb.getY() + limb.getBbHeight() / 2.0), z - limb.getZ());
        if (d.lengthSqr() > 1.0) {
            d = d.normalize();
        }
        return d.scale(speed);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TYPE, 0);
    }

    public int limbType() {
        return this.entityData.get(TYPE);
    }

    public void setLimbType(int type) {
        this.entityData.set(TYPE, Mth.clamp(type, 0, 5));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Type", (byte) this.limbType());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setLimbType(tag.getByte("Type"));
    }

    /**
     * Speed modifier for chasing and wandering. The original ThaumGib ran 1.7.10's legacy path (it never set isAIEnabled), where the walking
     * input is moveForward = the movement attribute (0.85) and the friction speed is the fixed getAIMoveSpeed 0.1, so each tick's push is
     * 0.85 x 0.1 = 0.085 (EntityCreature:131, EntityLivingBase.getAIMoveSpeed, moveFlying with the input kept as it is below 1). 1.21's
     * travel pushes by speed x speed, speed being modifier x attribute (Mob.setSpeed sets both; LivingEntity.getFrictionInfluencedSpeed and
     * Entity.getInputVector), and both formulas carry the same block-friction factor. So modifier x 0.85 squared must be 0.085:
     * modifier = sqrt(0.085) / 0.85 = 0.343.
     */
    public static final double LEGACY_SPEED = Math.sqrt(0.85 * 0.1) / 0.85;
    /** Original EntityMob.attackEntity: melee within 2.0 blocks, then 20 ticks before the next. */
    public static final int MELEE_COOLDOWN = 20;

    private int meleeCooldown;

    @Override
    protected void registerGoals() {
        // The original never enabled the 1.7.10 AI task system for ThaumGib (no isAIEnabled override), so only the legacy EntityCreature
        // behaviour ran: the nearest visible player within 16 blocks, whoever hurt it, chase, melee under 2 blocks, the lunge.
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new LegacyChaseGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, LEGACY_SPEED));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestPlayerWithin16(this));
    }

    /** EntityMob.findPlayerToAttack: the closest vulnerable player within 16 blocks that it can see (never creative or spectator). */
    private static final class NearestPlayerWithin16 extends NearestAttackableTargetGoal<Player> {
        NearestPlayerWithin16(AliveLimb limb) {
            super(limb, Player.class, 0, true, false, null);
        }

        @Override
        protected double getFollowDistance() {
            return 16.0;
        }
    }

    @Override
    public void aiStep() {
        if (this.meleeCooldown > 0) {
            this.meleeCooldown--;
        }
        super.aiStep();
    }

    /** Test hook. */
    public void meleeCooldownReset() {
        this.meleeCooldown = 0;
    }

    public int meleeCooldown() {
        return this.meleeCooldown;
    }

    /**
     * One call of the original's {@code attackEntity(target, distance)}: between 2 and 6 blocks, one chance in ten, on the ground, it
     * lunges (0.4 up, 0.4 along, keeping a fifth of its motion) in place of the melee call; otherwise EntityMob's melee: under 2.0 blocks
     * with the boxes overlapping vertically and no cooldown, it hits and waits 20 ticks. Returns whether it hit.
     */
    public boolean legacyAttack(Entity target, float dist) {
        if (dist > 2.0F && dist < 6.0F && this.getRandom().nextInt(10) == 0) {
            if (this.onGround()) {
                double dx = target.getX() - this.getX();
                double dz = target.getZ() - this.getZ();
                double flat = Math.sqrt(dx * dx + dz * dz);
                if (flat > 1.0E-6) {
                    Vec3 m = this.getDeltaMovement();
                    this.setDeltaMovement(dx / flat * 0.5 * 0.8 + m.x * 0.2, 0.4, dz / flat * 0.5 * 0.8 + m.z * 0.2);
                }
            }
            return false;
        }
        if (this.meleeCooldown <= 0 && dist < 2.0F && target.getBoundingBox().maxY > this.getBoundingBox().minY
                && target.getBoundingBox().minY < this.getBoundingBox().maxY) {
            this.meleeCooldown = MELEE_COOLDOWN;
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            return this.doHurtTarget(target);
        }
        return false;
    }

    /** EntityCreature.updateEntityActionState: with a target, path to it (re-pathed one tick in twenty), and act only while it can see it. */
    private static final class LegacyChaseGoal extends Goal {
        private final AliveLimb limb;

        LegacyChaseGoal(AliveLimb limb) {
            this.limb = limb;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = this.limb.getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void stop() {
            this.limb.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.limb.getTarget();
            if (target == null) {
                return;
            }
            if (this.limb.getNavigation().isDone() || this.limb.getRandom().nextInt(20) == 0) {
                this.limb.getNavigation().moveTo(target, LEGACY_SPEED);
            }
            if (this.limb.getSensing().hasLineOfSight(target)) {
                this.limb.getLookControl().setLookAt(target, 30.0F, 30.0F);
                this.limb.legacyAttack(target, this.limb.distanceTo(target));
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TCSounds.GARGLE_ONE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return TCSounds.GARGLE_PAIN.get();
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
