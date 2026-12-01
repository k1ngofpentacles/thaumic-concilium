package dev.movingcastle.thaumicconcilium.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/**
 * Clears every spawner from the given biomes in the REMOVE phase, after all mods have added theirs. The Causal Bouillon is in no
 * biome tag, so other mods' "every biome except ..." spawn rules reach it (in the pack: Alex's Mobs' farseer, Aquaculture's
 * fish); the original's Bouillon spawns nothing. Runs once as the server starts.
 */
public record NoSpawns(HolderSet<Biome> biomes) implements BiomeModifier {
    public static final MapCodec<NoSpawns> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(NoSpawns::biomes)
    ).apply(i, NoSpawns::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.REMOVE || !biomes.contains(biome)) {
            return;
        }
        for (MobCategory category : MobCategory.values()) {
            builder.getMobSpawnSettings().getSpawner(category).clear();
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ConfiguredSpawns.NO_SPAWNS.get();
    }
}
