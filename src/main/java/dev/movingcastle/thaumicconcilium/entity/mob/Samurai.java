package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.content.entity.EntityCultist;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.registry.TCSounds;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * The Paranoid Warrior (original {@code Samurai}): 50 health, armour 20, three metals (0 thaumium, 1 void, 2 shadow) that divide
 * every hit it takes by 3.5, 5 or 10 and add 7, 10 or 15 to its melee. Above a third of its health it closes in with the sword;
 * at or below, it backs off and zaps ({@link SamuraiAttackGoal}).
 */
public class Samurai extends Monster {
    private static final EntityDataAccessor<Byte> TYPE = SynchedEntityData.defineId(Samurai.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> ANGER = SynchedEntityData.defineId(Samurai.class, EntityDataSerializers.INT);

    private static final float[] DIVISOR = {3.5F, 5.0F, 10.0F};
    private static final double[] MELEE_BONUS = {7.0, 10.0, 15.0};
    private static final ResourceLocation MELEE_BONUS_ID = ThaumicConcilium.id("samurai_melee_bonus");

    public Samurai(EntityType<? extends Samurai> type, Level level) {
        super(type, level);
        this.xpReward = 450;
        setVariant(random.nextInt(3));
    }

    /** S1-1: natural spawns need a player within 128 blocks who has completed the void metal research. Eggs, spawners and /summon skip it. */
    private static final ResourceLocation GATE_RESEARCH = ResourceLocation.fromNamespaceAndPath("thaumaturge", "mat_stud_void");

    public static boolean naturalSpawnAllowed(ServerLevel level, BlockPos pos) {
        Player nearest = level.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 128.0, false);
        return nearest != null
                && com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess.of(nearest).hasCompleted(GATE_RESEARCH);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.ARMOR, 20.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new SamuraiAttackGoal(this, 0.25, 40, 20.0F));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        // Original chance 0 = a target check every tick (interval 1 here; vanilla default is 10).
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 1, true, false, null));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, ThaumaturgeEntity.class, 1, true, false, null));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, EntityCultist.class, 1, true, false, null));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TYPE, (byte) 0);
        builder.define(ANGER, 0);
    }

    /** 0 thaumium, 1 void, 2 shadow. */
    public int variant() {
        return entityData.get(TYPE);
    }

    public void setVariant(int variant) {
        entityData.set(TYPE, (byte) Math.max(0, Math.min(2, variant)));
    }

    public int anger() {
        return entityData.get(ANGER);
    }

    public void setAnger(int anger) {
        entityData.set(ANGER, anger);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, groupData);
        setVariant(random.nextInt(3));
        return data;
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof Samurai || super.isAlliedTo(other);
    }

    /** Original: every hit is divided by the metal's factor before armour; /kill and the void bypass (1.7.10 had no such tag). */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        // NeoForge 1.21.1: actuallyHurt ignores its amount parameter (it reads the damage container), so the division goes here.
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount /= DIVISOR[variant()];
        }
        return super.hurt(source, amount);
    }

    /** Original: attack damage plus 7, 10 or 15 by metal, then the vanilla mob's enchant, knockback and fire. */
    @Override
    public boolean doHurtTarget(Entity target) {
        AttributeInstance attack = getAttribute(Attributes.ATTACK_DAMAGE);
        attack.addTransientModifier(new AttributeModifier(MELEE_BONUS_ID, MELEE_BONUS[variant()], AttributeModifier.Operation.ADD_VALUE));
        try {
            return super.doHurtTarget(target);
        } finally {
            attack.removeModifier(MELEE_BONUS_ID);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TCSounds.SPEECH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return TCSounds.UAGH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Anger", anger());
        tag.putByte("Type", (byte) variant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setAnger(tag.getInt("Anger"));
        setVariant(tag.getByte("Type"));
    }
}
