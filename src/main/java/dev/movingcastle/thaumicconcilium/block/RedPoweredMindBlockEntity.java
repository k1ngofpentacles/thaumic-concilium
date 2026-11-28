package dev.movingcastle.thaumicconcilium.block;

import dev.movingcastle.thaumicconcilium.registry.TCBlocks;
import dev.movingcastle.thaumicconcilium.world.MindRecord;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Red-Powered Mind's tile (original: {@code RedPoweredMindTile}). The server half only stores the strongest redstone power the
 * block last received ({@code Power}, 0 to 15) and syncs it; there is no server ticker. The client half is the brain's slow turn
 * towards the nearest player within 6 blocks (yaw eased 0.04 per tick), else a drift of 0.01 radians per tick.
 */
public class RedPoweredMindBlockEntity extends BlockEntity {
    private int power;
    /** Client only (original: rota, rotb, field_40066_q): the brain's yaw now and last tick, and where it is heading. */
    public float rota;
    public float rotb;
    public float heading;

    public RedPoweredMindBlockEntity(BlockPos pos, BlockState state) {
        super(TCBlocks.RED_POWERED_MIND_BLOCK_ENTITY.get(), pos, state);
    }

    public int power() {
        return this.power;
    }

    /** Stores a new power (server): saved, synced to watchers and written to the dimension's {@link MindRecord}. */
    public void setPower(int power) {
        if (this.level instanceof ServerLevel server) {
            MindRecord.get(server).set(this.worldPosition, power);
        }
        if (power == this.power) {
            return;
        }
        this.power = power;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    /** Client ticker (the block registers it on the client side only). */
    public static void clientTick(Level level, BlockPos pos, BlockState state, RedPoweredMindBlockEntity be) {
        be.rotb = be.rota;
        Player near = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6.0, false);
        if (near != null) {
            be.heading = (float) Math.atan2(near.getZ() - (pos.getZ() + 0.5), near.getX() - (pos.getX() + 0.5));
        } else {
            be.heading += 0.01F;
        }
        be.rota = wrap(be.rota);
        be.heading = wrap(be.heading);
        be.rota += wrap(be.heading - be.rota) * 0.04F;
    }

    private static float wrap(float angle) {
        while (angle >= (float) Math.PI) {
            angle -= (float) (Math.PI * 2.0);
        }
        while (angle < -(float) Math.PI) {
            angle += (float) (Math.PI * 2.0);
        }
        return angle;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Power", this.power);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.power = tag.getInt("Power");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
