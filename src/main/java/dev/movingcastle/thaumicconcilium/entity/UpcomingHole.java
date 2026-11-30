package dev.movingcastle.thaumicconcilium.entity;

import com.leclowndu93150.thaumaturge.content.particle.SparkleParticleOptions;
import com.leclowndu93150.thaumaturge.content.spell.block.PortableHoles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * The warning before the Dissolved's hole (original {@code UpcomingHoleEntity}): sparkles on the client for 30 ticks, then the host's
 * timed hole (33 deep, 120 ticks, the call the Brightest One makes) one block below, and it is gone. Not saved, draws nothing.
 * {@code PacketMakeHole} is not ported: the server's block changes reach the client by themselves.
 */
public class UpcomingHole extends Entity {
    public static final int WARNING_TICKS = 30;
    public static final int DEPTH = 33;
    public static final int HOLE_TICKS = 120;

    public UpcomingHole(EntityType<? extends UpcomingHole> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setDeltaMovement(0.0, 0.0, 0.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            SparkleParticleOptions sparkle = new SparkleParticleOptions(0xFFFFFF, 1.0F, 0, 0.0F, 0.0F, 18, false);
            level().addParticle(sparkle, getX() + random.nextFloat() - 0.5, getY() + 0.1, getZ() + random.nextFloat() - 0.5, 0.0, 0.0, 0.0);
        } else if (tickCount >= WARNING_TICKS) {
            PortableHoles.open(level(), BlockPos.containing(getX(), Math.floor(getY()) - 1.0, getZ()), Direction.UP, DEPTH, HOLE_TICKS);
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
