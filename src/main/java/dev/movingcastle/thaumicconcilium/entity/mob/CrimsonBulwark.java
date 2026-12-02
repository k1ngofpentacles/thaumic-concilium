package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.movingcastle.thaumicconcilium.TCConfig;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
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

    public CrimsonBulwark(EntityType<? extends CrimsonBulwark> type, Level level) {
        super(type, level);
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
