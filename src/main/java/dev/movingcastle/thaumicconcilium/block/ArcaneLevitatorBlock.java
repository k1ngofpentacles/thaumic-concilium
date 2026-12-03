package dev.movingcastle.thaumicconcilium.block;

import com.mojang.serialization.MapCodec;
import dev.movingcastle.thaumicconcilium.registry.TCBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.joml.Vector3f;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Arcane Levitator: a full block that lifts a column of air above it ({@link ArcaneLevitatorBlockEntity}). */
public class ArcaneLevitatorBlock extends BaseEntityBlock {
    public static final MapCodec<ArcaneLevitatorBlock> CODEC = simpleCodec(ArcaneLevitatorBlock::new);

    /** True while the column is live (not switched off, not empty). Set by the block entity only when that changes. */
    public static final BooleanProperty RUNNING = BooleanProperty.create("running");
    /** The haze: Vanilla dust in the cult red #b81428 is the stand-in for a tinted host mist (lq-217, not built). */
    private static final DustParticleOptions HAZE = new DustParticleOptions(new Vector3f(0xb8 / 255.0F, 0x14 / 255.0F, 0x28 / 255.0F), 0.7F);
    private static final double HAZE_RANGE = 16.0;
    private static final int HAZE_MAX_PER_CALL = 2;

    public ArcaneLevitatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(RUNNING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RUNNING);
    }

    /** A few slow red motes in the column, only while running and only with a player within 16 blocks (client; vanilla's display hook, no ticker). */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(RUNNING) || !(level.getBlockEntity(pos) instanceof ArcaneLevitatorBlockEntity be) || be.height() <= 0) {
            return;
        }
        if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, HAZE_RANGE, false) == null) {
            return;
        }
        for (int i = 0; i < HAZE_MAX_PER_CALL; i++) {
            if (random.nextInt(3) != 0) {
                continue;
            }
            level.addParticle(HAZE, pos.getX() + 0.15 + random.nextDouble() * 0.7, pos.getY() + 1.0 + random.nextDouble() * be.height(),
                    pos.getZ() + 0.15 + random.nextDouble() * 0.7, 0.0, 0.02, 0.0);
        }
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcaneLevitatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, TCBlocks.ARCANE_LEVITATOR_BLOCK_ENTITY.get(), ArcaneLevitatorBlockEntity::tick);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        refresh(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moved) {
        super.neighborChanged(state, level, pos, block, fromPos, moved);
        refresh(level, pos);
    }

    private static void refresh(Level level, BlockPos pos) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ArcaneLevitatorBlockEntity be) {
            be.refresh();
        }
    }
}
