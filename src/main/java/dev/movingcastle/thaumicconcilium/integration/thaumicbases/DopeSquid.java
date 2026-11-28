package dev.movingcastle.thaumicconcilium.integration.thaumicbases;

import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import dev.movingcastle.thaumicbases.api.ITobacco;
import dev.movingcastle.thaumicbases.api.TobaccoApi;
import dev.movingcastle.thaumicconcilium.entity.mob.SquidPose;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * The Doped Squid (original: {@code entities.other.DopeSquid}, an {@code EntityTameable}): a tamed squid that floats after its
 * owner and, every 400 ticks, smokes the flavour it was given for an owner carrying 10 or more temporary warp, taking 10 of it.
 * Lives in the Thaumic Bases guard package: it names {@link ITobacco} and is only loaded with Bases.
 */
public class DopeSquid extends TamableAnimal implements SquidPose {
    public static final ResourceLocation LEAVES = ResourceLocation.fromNamespaceAndPath("thaumicbases", "tobacco_leaves");
    /** Ticks between pulses (the original's {@code ticksExisted % 400}). */
    public static final int PULSE = 400;

    public float squidPitch;
    public float prevSquidPitch;
    public float squidYaw;
    public float prevSquidYaw;
    public float squidRotation;
    public float prevSquidRotation;
    public float tentacleAngle;
    public float lastTentacleAngle;
    private float randomMotionSpeed;
    private float rotationVelocity;
    private float swimPulse;
    public int charge;
    /** The tobacco it smokes: a copy of the powder the owner gave it; empty is the original's unknown flavour 9 (nothing happens). */
    private ItemStack flavour = ItemStack.EMPTY;

    public DopeSquid(EntityType<? extends DopeSquid> type, Level level) {
        super(type, level);
        this.rotationVelocity = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
    }

    /** Test hook: the number of goals (only the sit goal). */
    public int goalCount() {
        return this.goalSelector.getAvailableGoals().size();
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    /** The original's {@code moveEntityWithHeading}: its own motion, no gravity, drag or water physics. */
    @Override
    public void travel(Vec3 input) {
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    // ------------------------------------------------------------------ flavour

    public ItemStack flavour() {
        return this.flavour;
    }

    public void setFlavour(ItemStack stack) {
        this.flavour = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.flavour.isEmpty()) {
            tag.put("Tobacco", this.flavour.save(this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.flavour = tag.contains("Tobacco", 10)
                ? ItemStack.parse(this.registryAccess(), tag.getCompound("Tobacco")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
    }

    // ------------------------------------------------------------------ interaction (original func_70085_c)

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean server = !this.level().isClientSide;
        boolean owner = this.isTame() && player.getUUID().equals(this.getOwnerUUID());
        boolean leaves = !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(LEAVES);
        boolean acted = false;
        if (owner) {
            acted = true;
            if (stack.getItem() instanceof ITobacco) {
                if (server) {
                    this.setFlavour(stack);
                }
            } else if (server) {
                // The original's setSitting(!isSitting()): the pose bit directly, so it sits (and sinks) even in the air. The ordered flag
                // follows so the sit goal and the saved "Sitting" agree.
                boolean sit = !this.isInSittingPose();
                this.setOrderedToSit(sit);
                this.setInSittingPose(sit);
            }
        }
        if (leaves) {
            acted = true;
            if (server) {
                if (!this.isTame()) {
                    this.tame(player);
                    this.setOrderedToSit(true);
                    this.level().broadcastEntityEvent(this, (byte) 7);
                } else if (owner) {
                    this.heal(5.0F);
                    this.level().broadcastEntityEvent(this, (byte) 7);
                }
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
        }
        return acted ? InteractionResult.sidedSuccess(!server) : super.mobInteract(player, hand);
    }

    // ------------------------------------------------------------------ the living update (original func_70636_d)

    @Override
    public void aiStep() {
        super.aiStep();
        this.prevSquidPitch = this.squidPitch;
        this.prevSquidYaw = this.squidYaw;
        this.prevSquidRotation = this.squidRotation;
        this.lastTentacleAngle = this.tentacleAngle;
        this.squidRotation += this.rotationVelocity;
        if (this.squidRotation > (float) (Math.PI * 2)) {
            this.squidRotation -= (float) (Math.PI * 2);
            if (this.random.nextInt(10) == 0) {
                this.rotationVelocity = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
            }
        }
        if (!this.isInSittingPose()) {
            this.swim();
        } else {
            this.tentacleAngle = Mth.abs(Mth.sin(this.squidRotation)) * (float) Math.PI * 0.25F;
            if (!this.level().isClientSide) {
                Vec3 m = this.getDeltaMovement();
                this.setDeltaMovement(0.0, (m.y - 0.08) * 0.98F, 0.0);
            }
            this.squidPitch = (float) ((double) this.squidPitch + (double) (-90.0F - this.squidPitch) * 0.02);
        }
    }

    private void swim() {
        if (this.squidRotation < (float) Math.PI) {
            float f = this.squidRotation / (float) Math.PI;
            this.tentacleAngle = Mth.sin(f * f * (float) Math.PI) * (float) Math.PI * 0.25F;
            if ((double) f > 0.75) {
                this.randomMotionSpeed = 0.9F;
                this.swimPulse = 1.0F;
            } else {
                this.swimPulse *= 0.8F;
            }
        } else {
            this.tentacleAngle = 0.0F;
            this.randomMotionSpeed *= 0.9F;
            this.swimPulse *= 0.99F;
        }

        LivingEntity owner = this.getOwner();
        if (this.tickCount % PULSE == 0) {
            this.charge = 10;
            if (!this.level().isClientSide) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
        }
        if (this.charge > 0) {
            if (this.level().isClientSide) {
                Vec3 look = this.getLookAngle();
                this.level().addParticle(ParticleTypes.POOF, this.getX() + look.x / 5.0, this.getY() + this.getEyeHeight() + look.y / 5.0,
                        this.getZ() + look.z / 5.0, look.x / 5.0, look.y / 5.0, look.z / 5.0);
            }
            this.charge--;
        }

        if (!this.level().isClientSide && owner instanceof Player player && owner.level() == this.level()) {
            if (this.tickCount % PULSE == 0 && player instanceof ServerPlayer sp) {
                this.smokeFor(sp);
            }
            this.follow(owner);
        }

        double h = this.getDeltaMovement().horizontalDistance();
        this.yBodyRot += (float) ((-Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * 180.0 / Math.PI) - this.yBodyRot) * 0.1F;
        this.setYRot(this.yBodyRot);
        this.squidYaw += (float) Math.PI * this.swimPulse * 1.5F;
        this.squidPitch += (float) ((-Math.atan2(h, this.getDeltaMovement().y) * 180.0 / Math.PI) - this.squidPitch) * 0.1F;
    }

    /** The pulse: with 10 or more temporary warp the owner smokes the flavour (as from the plain pipe) and loses 10 of it. */
    public void smokeFor(ServerPlayer owner) {
        if (WarpHelper.getWarp(owner).get(WarpType.TEMPORARY) >= 10) {
            TobaccoApi.smoke(owner, this.flavour, false);
            WarpHelper.addWarp(owner, -10, WarpType.TEMPORARY);
        }
    }

    /** Steering towards a random cell within 1 of the owner, the motion scaled by the swim pulse, and the teleport beyond 15 blocks. */
    public void follow(LivingEntity owner) {
        double dx = owner.getX() + (double) (-1 + this.random.nextInt(3)) - this.getX();
        double dy = owner.getY() + (double) (-1 + this.random.nextInt(3)) - this.getY();
        double dz = owner.getZ() + (double) (-1 + this.random.nextInt(3)) - this.getZ();
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        Vec3 m = this.getDeltaMovement();
        double mx = m.x;
        double my = m.y;
        double mz = m.z;
        // Guard: the original divided by zero here (NaN motion) when the target cell was exactly its own position.
        if (len > 1.0E-6) {
            mx += dx / len * 0.1;
            my += dy / len * 0.1 + (this.getY() < owner.getY() + 2.0 ? 0.1 : 0.0);
            mz += dz / len * 0.1;
        } else if (this.getY() < owner.getY() + 2.0) {
            my += 0.1;
        }
        this.setDeltaMovement(mx * this.randomMotionSpeed, my * this.randomMotionSpeed, mz * this.randomMotionSpeed);
        if (this.distanceToSqr(owner) > 225.0) {
            this.setPos(owner.getX() + (double) (-1 + this.random.nextInt(3)), owner.getY() + (double) (-1 + this.random.nextInt(3)),
                    owner.getZ() + (double) (-1 + this.random.nextInt(3)));
        }
    }

    /** Test hook: sets the swim pulse so the first steering step moves (the original's value after a swim beat). */
    public void setRandomMotionSpeed(float speed) {
        this.randomMotionSpeed = speed;
    }

    // ------------------------------------------------------------------ SquidPose

    @Override
    public float squidPitch(float t) {
        return Mth.lerp(t, this.prevSquidPitch, this.squidPitch);
    }

    @Override
    public float squidYaw(float t) {
        return Mth.lerp(t, this.prevSquidYaw, this.squidYaw);
    }

    @Override
    public float tentacleAngle(float t) {
        return Mth.lerp(t, this.lastTentacleAngle, this.tentacleAngle);
    }
}
