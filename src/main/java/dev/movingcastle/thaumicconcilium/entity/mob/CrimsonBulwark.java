package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.movingcastle.thaumicconcilium.TCConfig;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import dev.movingcastle.thaumicconcilium.registry.TCEntities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * The Crimson Bulwark (C2 part 1): a Crimson Paladin that also holds a thaumium shield in the off hand. Its own entity type; the
 * kit and moves come in later parts. About one paladin in four is a Bulwark ({@link TCConfig#BULWARK_SHARE}).
 */
public class CrimsonBulwark extends CrimsonPaladin {
    /** User card 4 (2026-12-01): about 1 in 4 paladins become Bulwarks. */
    public static final int SHARE_PERCENT_DEFAULT = 25;

    /** The key the four encounter paths complete (blocked, riposted, killed by, scanned; the scan file names it too). */
    public static final ResourceLocation ENCOUNTER = ThaumicConcilium.id("scanned/crimson_bulwark");
    /** The hint entry; the shield research hangs on it as a hidden parent, and a parent needs it completed, not only learned. */
    public static final ResourceLocation HINT_ENTRY = ThaumicConcilium.id("crimson_bulwark");

    public static final byte LUNGE_NONE = 0;
    public static final byte LUNGE_WINDUP = 1;
    public static final byte LUNGE_LEAP = 2;
    public static final byte LUNGE_RECOVERY = 3;

    private static final EntityDataAccessor<Byte> LUNGE_PHASE = SynchedEntityData.defineId(CrimsonBulwark.class, EntityDataSerializers.BYTE);
    /** Game time this side saw the phase last change (set where it is written on the server, in the sync callback on the client); not synced. */
    private long lungePhaseSince;

    public CrimsonBulwark(EntityType<? extends CrimsonBulwark> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LUNGE_PHASE, LUNGE_NONE);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (LUNGE_PHASE.equals(key)) {
            lungePhaseSince = level().getGameTime();
        }
    }

    /** Server: set the lunge phase (0 none, 1 wind-up, 2 leap, 3 recovery); written only when it changes. */
    public void setLungePhase(byte phase) {
        if (entityData.get(LUNGE_PHASE) != phase) {
            entityData.set(LUNGE_PHASE, phase);
            lungePhaseSince = level().getGameTime();
        }
    }

    /**
     * The lunge phase, 0 none, 1 wind-up (15 ticks), 2 leap, 3 recovery (30 ticks).
     * Read by the Bulwark's pose layer, to come (docs/concepts/fae/round2/NOTES.md, "The Bulwark's lunge, A": the wind-up crouch with
     * shield thrown back and sword raised, the leap stretch, the kneeling recovery), which lq-214 builds on Castle Lib's smooth-joint rig.
     */
    public byte getLungePhase() {
        return entityData.get(LUNGE_PHASE);
    }

    /** Game time at which the current phase began, as seen by this side (time in phase = gameTime - this). */
    public long getLungePhaseSince() {
        return lungePhaseSince;
    }

    /** The player met a Bulwark's guard: completes the encounter key and the hint entry, with the heartbeat the first time. */
    public static void teach(ServerPlayer player) {
        boolean key = ResearchManager.complete(player, ENCOUNTER);
        boolean entry = ResearchManager.complete(player, HINT_ENTRY);
        if (key || entry) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), TTSounds.HEARTBEAT.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return CrimsonPaladin.createAttributes();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, groupData);
        ItemStack shield = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("thaumaturge", "thaumium_shield")));
        if (!shield.isEmpty()) {
            setItemSlot(EquipmentSlot.OFFHAND, shield);
            setDropChance(EquipmentSlot.OFFHAND, 0f);
        }
        return data;
    }

    /** A Bulwark with the configured share, else a plain Crimson Paladin (not yet finalised or placed). */
    public static CrimsonPaladin paladinOrBulwark(ServerLevel level, RandomSource random) {
        if (random.nextInt(100) < TCConfig.BULWARK_SHARE.get()) {
            return TCEntities.CRIMSON_BULWARK.get().create(level);
        }
        return TCEntities.CRIMSON_PALADIN.get().create(level);
    }
}
