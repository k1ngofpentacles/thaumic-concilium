package dev.movingcastle.thaumicconcilium.integration.thaumicbases;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.wands.IWandRodOnUpdate;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletApi;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletKind;
import dev.movingcastle.thaumicbases.api.bracelet.CastingBracelet;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.registry.TCItems;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

/**
 * Concilium's seven casting bracelets, registered on Thaumic Bases' bracelet API (B2, 0.24.0). The iron, thaumium and void
 * bracelets are Bases' own now. Item ids ({@code thaumicconcilium:<kind>_bracelet}) and rod ids
 * ({@code thaumicconcilium:bracelet_<kind>}) are unchanged. Loaded only when Thaumic Bases is: the main class reaches it
 * through {@link dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat}. The livingwood, dreamwood and terrasteel
 * bracelets exist only with Botania, the blood one only with Neo Vitae, as before.
 * <p>
 * The numbers are the old enum's, unchanged: capacities, caps, bands, rims, rarity, glow, and the terrasteel volley.
 */
public final class TCBracelets {
    /** The wand rods the API registers (one per bracelet); registered on the mod bus by {@link #register}. */
    public static final DeferredRegister<WandRod> RODS = DeferredRegister.create(WandRod.REGISTRY_KEY, ThaumicConcilium.MODID);
    /** Tainted Magic's WARP_WAND_REFRESH_BASE. */
    private static final float WARP_REFRESH_BASE = 10000.0F;

    private static final Map<String, BraceletKind> KINDS = new LinkedHashMap<>();
    private static final Map<String, DeferredItem<CastingBracelet>> BRACELETS = new LinkedHashMap<>();

    private TCBracelets() {
    }

    /** Called once from mod construction, only when Thaumic Bases is loaded. */
    public static void register(IEventBus modBus) {
        boolean botania = ModList.get().isLoaded("botania");
        boolean neoVitae = ModList.get().isLoaded("neovitae");
        if (botania) {
            // Botania (Botania Revived) only, on Forbidden Magic's Botania caps and rods, as in the original.
            add(kind("livingwood").capacity(30).cap("forbiddenmagic:manasteel").band("botania:block/livingwood_log")
                    .rim("botania:block/manasteel_block").rarity(Rarity.UNCOMMON)
                    .recharge((stack, player) -> BotaniaBracelets.refill(stack, player, false)));
            add(kind("dreamwood").capacity(50).cap("forbiddenmagic:elementium").band("botania:block/dreamwood_log")
                    .rim("botania:block/elementium_block").rarity(Rarity.RARE)
                    .recharge((stack, player) -> BotaniaBracelets.refill(stack, player, false)));
            add(kind("terrasteel").capacity(50).cap("forbiddenmagic:terrasteel").band("botania:block/terrasteel_block")
                    .rim("botania:block/terrasteel_block").rarity(Rarity.EPIC)
                    .recharge((stack, player) -> BotaniaBracelets.refill(stack, player, true)).volley());
        }
        add(kind("infernal").capacity(35).cap("thaumaturge:thaumium").band("minecraft:block/netherrack")
                .rim("thaumaturge:block/metal_thaumium").rarity(Rarity.RARE).recharge(delegate("infernal")).glow());
        add(kind("tainted").capacity(35).cap("thaumaturge:thaumium").band("thaumaturge:block/taint_crust_0")
                .rim("thaumaturge:block/metal_thaumium").rarity(Rarity.RARE).recharge(delegate("tainted")));
        add(kind("eldritch").capacity(90).cap("thaumaturge:void").band("thaumaturge:block/eldritch_stone")
                .rim("thaumaturge:block/metal_void").rarity(Rarity.EPIC).recharge(TCBracelets::warpRecharge).glow());
        if (neoVitae) {
            // Phase 10-5: the original's "alchemist" bracelet, on Forbidden Magic's alchemical cap and blood staff rod, its band the
            // large bloodstone brick (Neo Vitae has only the plain brick). The alchemical cap has no block sprite: gold rims.
            add(kind("blood").capacity(50).cap("forbiddenmagic:alchemical").band("neovitae:block/bloodstone_brick")
                    .rim("minecraft:block/gold_block").rarity(Rarity.UNCOMMON)
                    .recharge((stack, player) -> NeoVitaeBracelets.refill(stack, player)));
        }
        RODS.register(modBus);
    }

    private static BraceletKind.Builder kind(String id) {
        return BraceletKind.builder(ThaumicConcilium.id(id));
    }

    private static void add(BraceletKind.Builder builder) {
        BraceletKind kind = builder.build();
        String id = kind.id().getPath();
        KINDS.put(id, kind);
        BRACELETS.put(id, BraceletApi.register(TCItems.ITEMS, RODS, kind));
    }

    /** The bracelets that exist in this game, by kind id ({@code livingwood}), in registration order. */
    public static Map<String, DeferredItem<CastingBracelet>> bracelets() {
        return Collections.unmodifiableMap(BRACELETS);
    }

    /** The kinds that exist in this game, by kind id. */
    public static Map<String, BraceletKind> kinds() {
        return Collections.unmodifiableMap(KINDS);
    }

    /** Forbidden Magic's rod of that name, if it is installed. */
    private static IWandRodOnUpdate delegate(String rod) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("forbiddenmagic", rod);
        return (stack, player) -> {
            WandRod fm = TTWandParts.rods().get(id);
            if (fm != null && fm.onUpdate() != null) {
                fm.onUpdate().onUpdate(stack, player);
            }
        };
    }

    /** Tainted Magic's warpwood: one vis of each primal every 10000 / permanent warp ticks, unless warded. */
    private static void warpRecharge(ItemStack stack, Player player) {
        if (player.hasEffect(TTMobEffects.WARP_WARD)) {
            return;
        }
        int permanent = WarpHelper.getWarp(player).get(WarpType.PERMANENT);
        if (permanent <= 0) {
            return;
        }
        int period = Math.max(1, Math.round(WARP_REFRESH_BASE / permanent));
        if (player.tickCount % period == 0) {
            for (ResourceKey<IAspect> primal : TTAspects.PRIMALS) {
                WandVisHelper.addRealVis(stack, primal, 100, true);   // one vis, or what still fits
            }
        }
    }

    @Nullable
    public static BraceletKind kindById(String id) {
        return KINDS.get(id);
    }
}
