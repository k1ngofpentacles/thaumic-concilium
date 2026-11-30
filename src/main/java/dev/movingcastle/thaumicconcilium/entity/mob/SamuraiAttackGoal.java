package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.movingcastle.thaumicconcilium.network.LightningArcPayload;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Port of the original SamuraiAttackAI, line by line: close in with the sword above a third of its health, back off and zap below. */
public class SamuraiAttackGoal extends Goal {
    private final Samurai attacker;
    private LivingEntity attackTarget;
    private final double moveSpeed;
    private final int attackCooldownDefault;
    private int attackCooldown;
    private final float maxAttackDistance;
    private int seeTime;
    private int meleeCooldown = 0;
    private int strafeTime = 0;
    private int strafeDirection = 1;

    public SamuraiAttackGoal(Samurai mob, double speed, int cooldownTicks, float maxDistance) {
        this.attacker = mob;
        this.moveSpeed = speed;
        this.attackCooldownDefault = cooldownTicks;
        this.attackCooldown = 0;
        this.maxAttackDistance = maxDistance;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** The original updated every tick. */
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = attacker.getTarget();
        if (target == null) {
            attacker.setAnger(0);
            return false;
        }
        attackTarget = target;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = attacker.getTarget();
        if (t == null) {
            attacker.setAnger(0);
            return false;
        } else if (!t.isAlive()) {
            attacker.setAnger(0);
            return false;
        }
        double dSq = attacker.distanceToSqr(t);
        if (dSq <= (double) (maxAttackDistance * maxAttackDistance) * 2.5) {
            return true;
        }
        attacker.setAnger(0);
        return false;
    }

    @Override
    public void start() {
        if (attacker.getHealth() > attacker.getMaxHealth() / 3.0F) {
            attacker.setAnger(1);
        }
        seeTime = 0;
        attackCooldown = 0;
        meleeCooldown = 0;
    }

    @Override
    public void stop() {
        attackTarget = null;
        attackCooldown = 0;
        attacker.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (attackTarget == null) {
            return;
        }
        var level = attacker.level();
        double dxLook = attackTarget.getX() - attacker.getX();
        double dzLook = attackTarget.getZ() - attacker.getZ();
        float desiredYaw = (float) (Math.atan2(dzLook, dxLook) * 180.0 / Math.PI) - 90.0F;
        float yaw = normalizeAngle(desiredYaw);
        attacker.setYRot(yaw);
        attacker.yRotO = yaw;
        attacker.yHeadRot = yaw;
        attacker.yBodyRot = yaw;
        double dx = attacker.getX() - attackTarget.getX();
        double dy = attacker.getY() - attackTarget.getY();
        double dz = attacker.getZ() - attackTarget.getZ();
        double distSq = dx * dx + dz * dz;
        boolean canSee = attacker.getSensing().hasLineOfSight(attackTarget);
        seeTime = canSee ? seeTime + 1 : 0;
        if (attacker.getHealth() > attacker.getMaxHealth() / 3.0F) {
            if (attacker.getHealth() > attacker.getMaxHealth() / 2.0F && distSq > 64.0 && attacker.getRandom().nextInt(10) > 7) {
                attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10, 3));
            }
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4) {
                len = 1.0E-4;
            }
            double nx = -dx / len;
            double nz = -dz / len;
            Vec3 motion = attacker.getDeltaMovement();
            attacker.setDeltaMovement(nx * moveSpeed, attacker.onGround() ? 0.0 : motion.y, nz * moveSpeed);
            attacker.getNavigation().moveTo(attackTarget, moveSpeed);
            attacker.setAnger(1);
            if (meleeCooldown > 0) {
                meleeCooldown--;
            }
            if (distSq <= 4.0 && dy * dy <= 4.0 && meleeCooldown <= 0) {
                attacker.swing(InteractionHand.MAIN_HAND);
                attacker.doHurtTarget(attackTarget);
                meleeCooldown = 20;
            }
        } else {
            double maxDistSq = (double) (maxAttackDistance * maxAttackDistance);
            if (distSq < maxDistSq * 0.85) {
                double lenx = Math.sqrt(dx * dx + dz * dz);
                if (lenx < 1.0E-4) {
                    lenx = 1.0E-4;
                }
                double nxx = dx / lenx;
                double nzx = dz / lenx;
                double sx = -nzx;
                if (strafeTime <= 0) {
                    strafeTime = 40;
                    strafeDirection = attacker.getRandom().nextBoolean() ? 1 : -1;
                } else {
                    strafeTime--;
                }
                Vec3 motion = attacker.getDeltaMovement();
                attacker.setDeltaMovement(nxx * moveSpeed + sx * 0.1 * strafeDirection, attacker.onGround() ? 0.0 : motion.y,
                        nzx * moveSpeed + nxx * 0.1 * strafeDirection);
                attacker.getNavigation().stop();
            } else {
                double lenxx = Math.sqrt(dx * dx + dz * dz);
                double nxxx = dx / lenxx;
                double nzxx = dz / lenxx;
                attacker.getNavigation().moveTo(attacker.getX() + nxxx * 6.0, attacker.getY(), attacker.getZ() + nzxx * 6.0, moveSpeed);
            }
            if (attackCooldown < attackCooldownDefault) {
                attackCooldown++;
            }
            if (seeTime > 0 && distSq <= maxDistSq && attackCooldown >= attackCooldownDefault) {
                level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), TTSounds.SHOCK.get(), SoundSource.HOSTILE, 0.25F, 1.0F);
                attackTarget.hurt(attacker.damageSources().mobAttack(attacker), (float) (2 * (attacker.variant() + 1)));
                if (level instanceof ServerLevel server) {
                    Vec3 from = new Vec3(attacker.getX(), attacker.getY() + attacker.getBbHeight() - 0.5, attacker.getZ());
                    Vec3 to = new Vec3(attackTarget.getX(), attackTarget.getY() + attackTarget.getBbHeight() / 2.0F, attackTarget.getZ());
                    LightningArcPayload.send(server, from, to, LightningArcPayload.SAMURAI_COLOR, LightningArcPayload.SAMURAI_WIDTH,
                            LightningArcPayload.SAMURAI_RADIUS);
                }
                attackCooldown = 0;
            }
        }
    }

    private float normalizeAngle(float angle) {
        while (angle >= 180.0F) {
            angle -= 360.0F;
        }
        while (angle < -180.0F) {
            angle += 360.0F;
        }
        return angle;
    }
}
