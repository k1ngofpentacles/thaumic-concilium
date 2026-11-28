package dev.movingcastle.thaumicconcilium.block;

import com.mojang.serialization.MapCodec;
import dev.movingcastle.thaumicconcilium.registry.TCBlocks;
import dev.movingcastle.thaumicconcilium.world.MindRecord;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Red-Powered Mind (original: {@code RedPoweredMindBlock}): a brain in a jar-less cradle that stores the redstone power fed
 * into it and emits nothing. The power is read by neighbour change, so the server never ticks it (one scheduled tick after placing
 * covers the placement routes that do not notify the block itself); the brain model and its turn are the client's
 * ({@code RedPoweredMindRenderer}, {@link RedPoweredMindBlockEntity#clientTick}). Its reading goes to the dimension's {@link MindRecord}.
 */
public class RedPoweredMindBlock extends BaseEntityBlock {
    public static final MapCodec<RedPoweredMindBlock> CODEC = simpleCodec(RedPoweredMindBlock::new);
    /** Original bounds: 0.15 to 0.85 across, 0.22 to 0.8 high. */
    private static final VoxelShape SHAPE = Block.box(2.4, 3.52, 2.4, 13.6, 12.8, 13.6);

    public RedPoweredMindBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RedPoweredMindBlockEntity(pos, state);
    }

    /** Client only: no ticker on the server. */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? createTickerHelper(type, TCBlocks.RED_POWERED_MIND_BLOCK_ENTITY.get(),
                RedPoweredMindBlockEntity::clientTick) : null;
    }

    /** The strongest signal any neighbour gives, stored in the tile and the record (server). */
    public static void refresh(Level level, BlockPos pos) {
        if (level.isClientSide || !(level instanceof ServerLevel server)) {
            return;
        }
        int power = level.getBestNeighborSignal(pos);
        MindRecord.get(server).set(pos, power);
        if (level.getBlockEntity(pos) instanceof RedPoweredMindBlockEntity be) {
            be.setPower(power);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (level instanceof ServerLevel server && !old.is(this)) {
            // The tile does not exist yet while the block is being placed: the record now, the tile one tick later.
            MindRecord.get(server).set(pos, level.getBestNeighborSignal(pos));
            server.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        refresh(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, neighbour, from, moving);
        refresh(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server) {
            MindRecord.get(server).remove(pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
