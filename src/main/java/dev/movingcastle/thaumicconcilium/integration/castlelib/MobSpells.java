package dev.movingcastle.thaumicconcilium.integration.castlelib;

import com.leclowndu93150.thaumaturge.api.spell.FocusTier;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.movingcastle.castlelib.mobcast.CastKits;
import dev.movingcastle.castlelib.mobcast.CastRegistries;
import dev.movingcastle.castlelib.mobcast.CastingKit;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/** The spell field shared by our move types: a {@code castlelib:mob_spell} preset id or an inline spell, as {@code castlelib:cast}. */
final class MobSpells {
    private MobSpells() {
    }

    static final MapCodec<Either<ResourceKey<Spell>, Spell>> FIELD = Codec.mapEither(
            ResourceKey.codec(CastRegistries.MOB_SPELL_KEY).fieldOf("preset"),
            Spell.CODEC.fieldOf("spell"));

    /** The spell, or null if a preset id is not in the level's {@code castlelib:mob_spell} registry. */
    @Nullable
    static Spell resolve(Mob mob, Either<ResourceKey<Spell>, Spell> spell) {
        return spell.map(
                key -> mob.level().registryAccess().registry(CastRegistries.MOB_SPELL_KEY).map(r -> r.get(key)).orElse(null),
                direct -> direct);
    }

    /** The analyze tier of the mob's kit (null: no kit or no data map, so no tier limits). */
    @Nullable
    static FocusTier tierOf(Mob mob) {
        Optional<CastingKit> kit = CastKits.kitFor(mob);
        if (kit.isEmpty()) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.get(kit.get().tier());
        return item.builtInRegistryHolder().getData(FocusTier.DATA_MAP);
    }
}
