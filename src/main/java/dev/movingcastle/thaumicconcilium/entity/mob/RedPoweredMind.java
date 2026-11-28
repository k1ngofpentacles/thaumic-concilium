package dev.movingcastle.thaumicconcilium.entity.mob;

import dev.movingcastle.thaumicconcilium.block.RedPoweredMindBlock;
import dev.movingcastle.thaumicconcilium.registry.TCBlocks;
import dev.movingcastle.thaumicconcilium.registry.TCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * What the Red-Powered Mind's creature infusion makes (original: {@code entities.other.RedPoweredMind}, an {@code EntityLiving}
 * 1 x 1): a transient entity with no behaviour. On its first server tick it becomes the block: if its cell is air the
 * {@link RedPoweredMindBlock} is placed there and the entity is gone.
 * <p>Lane call (U-2 brief): the original, when the cell was not air, let the entity waste away one health a tick and so lost the craft;
 * here the block drops as an item at the spot instead.
 */
public class RedPoweredMind extends Mob {
    public RedPoweredMind(EntityType<? extends RedPoweredMind> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setNoAi(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level && !this.isRemoved()) {
            this.become(level);
        }
    }

    /** Places the block in the entity's cell if it is air, else drops the block item there; the entity is discarded. */
    public void become(ServerLevel level) {
        BlockPos pos = BlockPos.containing(this.getX(), this.getY(), this.getZ());
        if (level.getBlockState(pos).isAir()) {
            level.setBlockAndUpdate(pos, TCBlocks.RED_POWERED_MIND.get().defaultBlockState());
            RedPoweredMindBlock.refresh(level, pos);
        } else {
            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    new ItemStack(TCItems.RED_POWERED_MIND.get())));
        }
        this.discard();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
