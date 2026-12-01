package dev.movingcastle.thaumicconcilium.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * The burning sigil of Ira (original {@code WrathEffectEntity}): lives 25 ticks ({@code age} rises by 2 a tick on both
 * sides; the server discards it at {@code age >= IRA.length}) and draws nothing itself; the client renderer traces the
 * sigil with flames every frame. Yaw is the caster's, carried by the spawn packet.
 */
public class WrathEffect extends Entity {
    /** The original's sigil, as (height, half-width) pixel pairs. */
    public static final int[][] IRA = {
            {0, 5}, {1, 4}, {2, 3}, {3, 3}, {4, 3}, {5, 3}, {6, 3}, {7, 3}, {8, 3}, {9, 3}, {10, 3}, {11, 3}, {12, 4}, {13, 4},
            {14, 1}, {14, 5}, {14, 10}, {14, 12}, {15, 2}, {15, 12}, {16, 3}, {16, 13}, {17, 1}, {17, 4}, {17, 9}, {17, 14},
            {18, 2}, {18, 5}, {18, 7}, {18, 9}, {18, 13}, {18, 16}, {19, 3}, {19, 11}, {19, 14}, {20, 3}, {20, 12}, {20, 14},
            {21, 3}, {21, 12}, {21, 14}, {22, 3}, {22, 12}, {22, 14}, {23, 3}, {25, 2}, {26, 1}, {24, 3}, {23, 2}, {22, 1}};

    private static final EntityDataAccessor<Boolean> BURNOUT = SynchedEntityData.defineId(WrathEffect.class, EntityDataSerializers.BOOLEAN);

    public int age;

    public WrathEffect(EntityType<? extends WrathEffect> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setDeltaMovement(0.0, 0.0, 0.0);
    }

    public boolean burnout() {
        return this.entityData.get(BURNOUT);
    }

    public void setBurnout(boolean burnout) {
        this.entityData.set(BURNOUT, burnout);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BURNOUT, false);
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.age += 2;
        if (!level().isClientSide() && this.age >= IRA.length) {
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setBurnout(tag.getBoolean("Burnout"));
        this.age = tag.getInt("LifeTime");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Burnout", burnout());
        tag.putInt("LifeTime", this.age);
    }
}
