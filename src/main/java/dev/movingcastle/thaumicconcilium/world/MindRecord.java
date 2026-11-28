package dev.movingcastle.thaumicconcilium.world;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * U-2: where every Red-Powered Mind stands and the redstone power it last stored (one record per dimension, in that
 * dimension's own saved data). The block writes it on place, on every change of its power and on removal; the Astral Monitor and
 * the Lithographer's HUD read it, so a mind is read at any distance and in any dimension without loading its chunk
 * (the original's server read force-loaded through {@code DimensionManager}; its held monitor read only loaded client chunks).
 */
public final class MindRecord extends SavedData {
    public static final String NAME = "thaumicconcilium_minds";
    /** Returned by {@link #power} when no mind stands at the position. */
    public static final int NONE = -1;

    private final Long2IntMap minds = new Long2IntOpenHashMap();

    public MindRecord() {
        this.minds.defaultReturnValue(NONE);
    }

    public static SavedData.Factory<MindRecord> factory() {
        return new SavedData.Factory<>(MindRecord::new, MindRecord::load, null);
    }

    public static MindRecord get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(factory(), NAME);
    }

    /** The stored power (0 to 15) of the mind at {@code pos}, or {@link #NONE}. One map lookup; never loads a chunk. */
    public static int power(MinecraftServer server, ResourceKey<Level> dimension, BlockPos pos) {
        ServerLevel level = server.getLevel(dimension);
        return level == null ? NONE : get(level).power(pos);
    }

    public int power(BlockPos pos) {
        return this.minds.get(pos.asLong());
    }

    public void set(BlockPos pos, int power) {
        if (this.minds.put(pos.asLong(), power) != power) {
            this.setDirty();
        }
    }

    public void remove(BlockPos pos) {
        if (this.minds.remove(pos.asLong()) != NONE) {
            this.setDirty();
        }
    }

    public int size() {
        return this.minds.size();
    }

    private static MindRecord load(CompoundTag tag, HolderLookup.Provider registries) {
        MindRecord record = new MindRecord();
        ListTag list = tag.getList("Minds", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompound(i);
            record.minds.put(e.getLong("Pos"), e.getInt("Power"));
        }
        return record;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Long2IntMap.Entry e : this.minds.long2IntEntrySet()) {
            CompoundTag c = new CompoundTag();
            c.putLong("Pos", e.getLongKey());
            c.putInt("Power", e.getIntValue());
            list.add(c);
        }
        tag.put("Minds", list);
        return tag;
    }
}
