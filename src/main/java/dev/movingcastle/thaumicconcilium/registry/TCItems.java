package dev.movingcastle.thaumicconcilium.registry;

import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.ClearWaterBottle;
import dev.movingcastle.thaumicconcilium.entity.ThickTaintBottle;
import dev.movingcastle.thaumicconcilium.item.BurdeningAmulet;
import dev.movingcastle.thaumicconcilium.item.DumpJackboots;
import dev.movingcastle.thaumicconcilium.item.ElementalSurferShorts;
import dev.movingcastle.thaumicconcilium.item.PrimordialLife;
import dev.movingcastle.thaumicconcilium.item.RunicWindings;
import dev.movingcastle.thaumicconcilium.item.ShardKind;
import dev.movingcastle.thaumicconcilium.item.ShardMill;
import dev.movingcastle.thaumicconcilium.item.ThrowableBottle;
import dev.movingcastle.thaumicconcilium.item.TightBelt;
import net.minecraft.world.item.ArmorItem;
import dev.movingcastle.thaumicconcilium.item.RingOfBlusteringLight;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Items. Foci are not items: they are spell parts inscribed onto Thaumaturge's own focus items (see
 * {@link dev.movingcastle.thaumicconcilium.spell.FocusPresets}).
 */
public final class TCItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ThaumicConcilium.MODID);

    /** Original: runic charge 50, 3 warp, epic. */
    public static final DeferredItem<RingOfBlusteringLight> RING_OF_BLUSTERING_LIGHT = ITEMS.register("ring_of_blustering_light",
            () -> new RingOfBlusteringLight(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
                    .component(TTDataComponents.RUNIC_CHARGE.get(), 50)
                    .component(TTDataComponents.STACK_WARP.get(), 3)));

    public static final DeferredItem<PrimordialLife> PRIMORDIAL_LIFE = ITEMS.register("primordial_life",
            () -> new PrimordialLife(new Item.Properties().rarity(Rarity.EPIC)));

    // ---------------------------------------------------------------- phase 3
    /** Original: runic charge 200 each, 3 warp each, uncommon. */
    public static final DeferredItem<RunicWindings> RUNIC_BODY_WINDINGS = ITEMS.register("runic_body_windings",
            () -> new RunicWindings(TCArmorMaterials.WINDINGS, ArmorItem.Type.CHESTPLATE, windings()));
    public static final DeferredItem<RunicWindings> RUNIC_LEGS_WINDINGS = ITEMS.register("runic_legs_windings",
            () -> new RunicWindings(TCArmorMaterials.WINDINGS, ArmorItem.Type.LEGGINGS, windings()));

    public static final DeferredItem<DumpJackboots> DUMP_JACKBOOTS = ITEMS.register("dump_jackboots",
            () -> new DumpJackboots(TCArmorMaterials.DUMP_JACKBOOTS, ArmorItem.Type.BOOTS,
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE).durability(ArmorItem.Type.BOOTS.getDurability(25))));

    /** Creative-only, as in the original. */
    public static final DeferredItem<ElementalSurferShorts> ELEMENTAL_SURFER_SHORTS = ITEMS.register("elemental_surfer_shorts",
            () -> new ElementalSurferShorts(TCArmorMaterials.SURFER_SHORTS, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().stacksTo(1).durability(ArmorItem.Type.LEGGINGS.getDurability(25))));

    /** Original: necklace (TC4 amulet), 3 warp, uncommon. */
    public static final DeferredItem<BurdeningAmulet> BURDENING_AMULET = ITEMS.register("burdening_amulet",
            () -> new BurdeningAmulet(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
                    .component(TTDataComponents.STACK_WARP.get(), 3)));
    /** Original: belt, 3 warp, uncommon. */
    public static final DeferredItem<TightBelt> TIGHT_BELT = ITEMS.register("tight_belt",
            () -> new TightBelt(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
                    .component(TTDataComponents.STACK_WARP.get(), 3)));

    /** Original: 2 warp. */
    public static final DeferredItem<ThrowableBottle> BOTTLE_OF_THICK_TAINT = ITEMS.register("bottle_of_thick_taint",
            () -> new ThrowableBottle(new Item.Properties().component(TTDataComponents.STACK_WARP.get(), 2), ThickTaintBottle::new));
    public static final DeferredItem<ThrowableBottle> BOTTLE_OF_CLEAR_WATER = ITEMS.register("bottle_of_clear_water",
            () -> new ThrowableBottle(new Item.Properties(), ClearWaterBottle::new));

    public static final DeferredItem<ShardMill> SHARD_MILL = ITEMS.register("shard_mill",
            () -> new ShardMill(new Item.Properties().rarity(Rarity.UNCOMMON), ShardKind.GREATWOOD));
    /** Original: 1 warp. */
    public static final DeferredItem<ShardMill> SILVERWOOD_SHARD_MILL = ITEMS.register("silverwood_shard_mill",
            () -> new ShardMill(new Item.Properties().rarity(Rarity.RARE).component(TTDataComponents.STACK_WARP.get(), 1),
                    ShardKind.SILVERWOOD));

    // ---------------------------------------------------------------- phase 3b
    // The casting bracelets are registered by integration/thaumicbases/TCBracelets on Thaumic Bases' API (B2, 0.24.0), into
    // this register, only when Thaumic Bases is loaded; this class names none of their types.

    // ---------------------------------------------------------------- phase 4
    /** Notes from Thaumaturges and Mad Thaumaturges; the entry is in the {@code thaumicconcilium:hint} component. */
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.ResearchHint> RESEARCH_HINT = ITEMS.register("research_hint",
            () -> new dev.movingcastle.thaumicconcilium.item.ResearchHint(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    /** Original: resource meta 4, dropped as a fire-resistant item. */
    public static final DeferredItem<Item> NETHER_MEMBRANE = ITEMS.register("nether_membrane",
            () -> new Item(new Item.Properties().fireResistant()));

    // ---------------------------------------------------------------- C4c part 1
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.fae.TallyKnot> TALLY_KNOT = ITEMS.register("tally_knot",
            () -> new dev.movingcastle.thaumicconcilium.fae.TallyKnot(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.fae.CutThread> CUT_THREAD = ITEMS.register("cut_thread",
            () -> new dev.movingcastle.thaumicconcilium.fae.CutThread(new Item.Properties().stacksTo(1)));

    // ---------------------------------------------------------------- phase 6a
    /** Original: resource meta 2, shed by a Hex of Predictability while it works a transmutation. */
    public static final DeferredItem<Item> VOID_SLAG = ITEMS.register("void_slag", () -> new Item(new Item.Properties()));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> DESTABILIZED_CRYSTAL = ITEMS.registerSimpleBlockItem(
            "destabilized_crystal", TCBlocks.DESTABILIZED_CRYSTAL, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> VIS_CONDENSER = ITEMS.registerSimpleBlockItem(
            "vis_condenser", TCBlocks.VIS_CONDENSER, new Item.Properties());

    // ---------------------------------------------------------------- phase 6b
    /** Original: rare; 3 warp (on the plain drum). */
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum> THAUMATURGE_DRUM = ITEMS.register("thaumaturge_drum",
            () -> new dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .component(TTDataComponents.STACK_WARP.get(), 3), false));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum> WARPED_DRUM = ITEMS.register("warped_drum",
            () -> new dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), true));
    /** Creative-only, no recipe. */
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.PolishmentDevice> POLISHMENT_DEVICE = ITEMS.register("polishment_device",
            () -> new dev.movingcastle.thaumicconcilium.item.PolishmentDevice(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.CoagulatingEyeDrops> COAGULATING_EYE_DROPS = ITEMS.register("coagulating_eye_drops",
            () -> new dev.movingcastle.thaumicconcilium.item.CoagulatingEyeDrops(new Item.Properties().durability(100).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.AstralMonitor> ASTRAL_MONITOR = ITEMS.register("astral_monitor",
            () -> new dev.movingcastle.thaumicconcilium.item.AstralMonitor(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> LITHOGRAPHER = ITEMS.registerSimpleBlockItem(
            "lithographer", TCBlocks.LITHOGRAPHER, new Item.Properties());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> QUICKSILVER_REACTOR =ITEMS.registerSimpleBlockItem(
            "quicksilver_reactor", TCBlocks.QUICKSILVER_REACTOR, new Item.Properties());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> FLESH_CRUCIBLE = ITEMS.registerSimpleBlockItem(
            "flesh_crucible", TCBlocks.FLESH_CRUCIBLE, new Item.Properties());
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> QUICKSILVER_ELEMENTAL_SPAWN_EGG =
            egg("quicksilver_elemental", TCEntities.QUICKSILVER_ELEMENTAL);

    // Original egg colours: 65535 / 139.
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> THAUMATURGE_SPAWN_EGG = egg("thaumaturge", TCEntities.THAUMATURGE);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> MAD_THAUMATURGE_SPAWN_EGG = egg("mad_thaumaturge", TCEntities.MAD_THAUMATURGE);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> NETHER_EXPLORER_SPAWN_EGG = egg("nether_explorer", TCEntities.NETHER_EXPLORER);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> WITHERED_BOTANIST_SPAWN_EGG =
            TCEntities.hasBotanist() ? egg("withered_botanist", TCEntities.WITHERED_BOTANIST) : null;

    /** U-3: the Dope Squid's egg, only with Thaumic Bases (null otherwise). */
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> DOPE_SQUID_SPAWN_EGG =
            TCEntities.hasDopeSquid() ? egg("dope_squid", TCEntities.DOPE_SQUID) : null;

    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> VENGEFUL_GOLEM_SPAWN_EGG =
            egg("vengeful_golem", TCEntities.VENGEFUL_GOLEM);

    /** U-1: the Overanimated's egg (the Alive Limb has none). */
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> OVERANIMATED_SPAWN_EGG =
            egg("overanimated", TCEntities.OVERANIMATED);

    /** U-2: the Red-Powered Mind block (no egg: the creature is a transient step of the infusion) and the Seeing Eye. */
    public static final DeferredItem<net.minecraft.world.item.BlockItem> RED_POWERED_MIND = ITEMS.registerSimpleBlockItem(
            "red_powered_mind", TCBlocks.RED_POWERED_MIND, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.SeeingEye> SEEING_EYE = ITEMS.register("seeing_eye",
            () -> new dev.movingcastle.thaumicconcilium.item.SeeingEye(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    private static DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> egg(String name,
            java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> type) {
        return ITEMS.register(name + "_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(type, 0x00FFFF, 0x00008B,
                new Item.Properties()));
    }

    // ---------------------------------------------------------------- phase 6c, cycle 2 (rift gems and the Causal Bouillon)
    public static final DeferredItem<Item> INERT_RIFT_GEM = ITEMS.register("inert_rift_gem",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.RiftGem> RIFT_GEM = ITEMS.register("rift_gem",
            () -> new dev.movingcastle.thaumicconcilium.item.RiftGem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> INERT_TERRA_CAST_GEM = ITEMS.register("inert_terra_cast_gem",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.TerraCastGem> TERRA_CAST_GEM = ITEMS.register("terra_cast_gem",
            () -> new dev.movingcastle.thaumicconcilium.item.TerraCastGem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> VOID_REALITY = ITEMS.registerSimpleBlockItem(
            "void_reality", TCBlocks.VOID_REALITY, new Item.Properties());

    // ---------------------------------------------------------------- phase 5a, cycle 1 (Thaumcraft's primal arrows)
    public static final java.util.Map<dev.movingcastle.thaumicconcilium.entity.PrimalType, DeferredItem<dev.movingcastle.thaumicconcilium.item.PrimalArrowItem>> PRIMAL_ARROWS = primalArrows();

    private static java.util.Map<dev.movingcastle.thaumicconcilium.entity.PrimalType, DeferredItem<dev.movingcastle.thaumicconcilium.item.PrimalArrowItem>> primalArrows() {
        java.util.Map<dev.movingcastle.thaumicconcilium.entity.PrimalType, DeferredItem<dev.movingcastle.thaumicconcilium.item.PrimalArrowItem>> map =
                new java.util.EnumMap<>(dev.movingcastle.thaumicconcilium.entity.PrimalType.class);
        for (dev.movingcastle.thaumicconcilium.entity.PrimalType kind : dev.movingcastle.thaumicconcilium.entity.PrimalType.values()) {
            map.put(kind, ITEMS.register(kind.itemName(),
                    () -> new dev.movingcastle.thaumicconcilium.item.PrimalArrowItem(kind, new Item.Properties())));
        }
        return map;
    }

    // ---------------------------------------------------------------- phase 5a, cycle 2 (the Crimson forces)
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CRIMSON_PALADIN_SPAWN_EGG = egg("crimson_paladin", TCEntities.CRIMSON_PALADIN);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CRIMSON_BULWARK_SPAWN_EGG = egg("crimson_bulwark", TCEntities.CRIMSON_BULWARK);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CRIMSON_BARD_SPAWN_EGG = egg("crimson_bard", TCEntities.CRIMSON_BARD);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> FAE_SPAWN_EGG = egg("fae", TCEntities.FAE);
    /** C4a part 2, PROVISIONAL(c4a-qa-item): creative-only (no recipe) item that places a fae caravan, for tests and QA. */
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.entity.FaeCage.SpawnerItem> FAE_CARAVAN_SPAWNER = ITEMS.register("fae_caravan_spawner",
            () -> new dev.movingcastle.thaumicconcilium.entity.FaeCage.SpawnerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> SAMURAI_SPAWN_EGG = egg("samurai", TCEntities.SAMURAI);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> DISSOLVED_SPAWN_EGG = egg("dissolved", TCEntities.DISSOLVED);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CRIMSON_ARCHER_SPAWN_EGG = egg("crimson_archer", TCEntities.CRIMSON_ARCHER);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CRIMSON_RANGER_SPAWN_EGG = egg("crimson_ranger", TCEntities.CRIMSON_RANGER);
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> LESSER_CRIMSON_PORTAL_SPAWN_EGG = egg("lesser_crimson_portal", TCEntities.LESSER_CRIMSON_PORTAL);
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.CrimsonAnnales> CRIMSON_ANNALES = ITEMS.register("crimson_annales",
            () -> new dev.movingcastle.thaumicconcilium.item.CrimsonAnnales(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CRIMSON_PONTIFEX_SPAWN_EGG = egg("crimson_pontifex", TCEntities.CRIMSON_PONTIFEX);

    // ---------------------------------------------------------------- phase 5a cycle 5
    public static final DeferredItem<net.minecraft.world.item.BlockItem> ARCANE_LEVITATOR = ITEMS.registerSimpleBlockItem(
            "arcane_levitator", TCBlocks.ARCANE_LEVITATOR, new Item.Properties());

    // ---------------------------------------------------------------- phase 5a cycle 4b: the Pontifex's gear
    /** Original: epic, 3 warp. */
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.PontifexHammer> PONTIFEX_HAMMER = ITEMS.register("pontifex_hammer",
            () -> new dev.movingcastle.thaumicconcilium.item.PontifexHammer(new Item.Properties().rarity(Rarity.EPIC).durability(1000)
                    .component(TTDataComponents.STACK_WARP.get(), 3)));
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.PontifexRobe> PONTIFEX_HELM = robe("pontifex_helm", ArmorItem.Type.HELMET, true);
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.PontifexRobe> PONTIFEX_CHEST = robe("pontifex_chest", ArmorItem.Type.CHESTPLATE, false);
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.PontifexRobe> PONTIFEX_LEGS = robe("pontifex_legs", ArmorItem.Type.LEGGINGS, false);
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.PontifexRobe> PONTIFEX_BOOTS = robe("pontifex_boots", ArmorItem.Type.BOOTS, false);

    // ---------------------------------------------------------------- phase 5a cycle 6
    /** The gilded Paladin's helm (original: dropped by the Paladin, no recipe). Defence 2 and durability 18 as Thaumaturge's crimson plate helm. */
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> GILDED_CRIMSON_HELM = ITEMS.register("gilded_crimson_helm",
            () -> new net.minecraft.world.item.ArmorItem(TCArmorMaterials.GILDED_CRIMSON, ArmorItem.Type.HELMET,
                    new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).durability(ArmorItem.Type.HELMET.getDurability(18))));

    /** Original: epic, durability factor 30, runic charge 5, 3 warp, dyeable (default 0xA01818), the helm shows nodes (goggles). */
    private static DeferredItem<dev.movingcastle.thaumicconcilium.item.PontifexRobe> robe(String name, ArmorItem.Type type, boolean goggles) {
        return ITEMS.register(name, () -> {
            Item.Properties p = new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).durability(type.getDurability(30))
                    .component(TTDataComponents.RUNIC_CHARGE.get(), 5)
                    .component(TTDataComponents.STACK_WARP.get(), 3)
                    .component(net.minecraft.core.component.DataComponents.DYED_COLOR,
                            new net.minecraft.world.item.component.DyedItemColor(dev.movingcastle.thaumicconcilium.item.PontifexRobe.DEFAULT_COLOR, false));
            if (goggles) {
                p.component(TTDataComponents.GOGGLES_UPGRADE.get(), net.minecraft.util.Unit.INSTANCE);
            }
            return new dev.movingcastle.thaumicconcilium.item.PontifexRobe(TCArmorMaterials.PONTIFEX_ROBE, type, p);
        });
    }

    // ---------------------------------------------------------------- phase 5b trunk: the Crimson Dagger and its materials
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.CrimsonDagger> CRIMSON_DAGGER = ITEMS.register("crimson_dagger",
            () -> new dev.movingcastle.thaumicconcilium.item.CrimsonDagger(dev.movingcastle.thaumicconcilium.item.CrimsonDagger.properties()));
    /** Only from a dagger kill of a crimson cultist (DaggerEvents). */
    public static final DeferredItem<Item> CRIMSON_BLOOD = ITEMS.register("crimson_blood", () -> new Item(new Item.Properties()));
    /** Infused from Crimson Blood; three go into the Flesh Crucible. */
    public static final DeferredItem<Item> CRIMSON_PLATING = ITEMS.register("crimson_plating", () -> new Item(new Item.Properties()));
    /** Three from each Primordial Pearl (arcane crafting; the original: Tainted Magic's pearl route). Three go into the Flesh Crucible. */
    public static final DeferredItem<Item> PRIMORDIAL_MOTE = ITEMS.register("primordial_mote", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

    // ---------------------------------------------------------------- phase 7 (golem cores as seals)
    /** Control Seal: Valet (original: the Valet golem core). Places the seal registered as {@code thaumicconcilium:valet}. */
    public static final DeferredItem<com.leclowndu93150.thaumaturge.content.golem.ItemSealPlacer> SEAL_VALET = ITEMS.register("seal_valet",
            () -> new com.leclowndu93150.thaumaturge.content.golem.ItemSealPlacer(ThaumicConcilium.id("valet"), new Item.Properties()));

    /** Control Seal: Assistant (original: the Assistant golem core). Places the seal registered as {@code thaumicconcilium:assistant}. */
    public static final DeferredItem<com.leclowndu93150.thaumaturge.content.golem.ItemSealPlacer> SEAL_ASSISTANT = ITEMS.register("seal_assistant",
            () -> new com.leclowndu93150.thaumaturge.content.golem.ItemSealPlacer(ThaumicConcilium.id("assistant"), new Item.Properties()));

    /** Golem Bydlo's spawn egg (original colours 0x00FFFF / 0x555555). */
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> GOLEM_BYDLO_SPAWN_EGG =
            ITEMS.register("golem_bydlo_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    TCEntities.GOLEM_BYDLO, 0x00FFFF, 0x555555, new Item.Properties()));

    // ---------------------------------------------------------------- phase 8-4 (Protobody, Solid Void)
    /** Original: stack 1, rare, no use. Dropped below the void line it shatters into six Protolimbs. */
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.Protobody> PROTOBODY = ITEMS.register("protobody",
            () -> new dev.movingcastle.thaumicconcilium.item.Protobody(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<net.minecraft.world.item.BlockItem> SOLID_VOID = ITEMS.registerSimpleBlockItem(
            "solid_void", TCBlocks.SOLID_VOID, new Item.Properties());

    // ---------------------------------------------------------------- phase 10-5 (Earmuffs, Drainage Syringe)
    /** R6 A: a head item with no defence; in {@code thaumicconcilium:muffles_bells}. Always registered. */
    public static final DeferredItem<ArmorItem> EARMUFFS = ITEMS.register("earmuffs",
            () -> new ArmorItem(TCArmorMaterials.EARMUFFS, ArmorItem.Type.HELMET,
                    new Item.Properties().stacksTo(1).durability(ArmorItem.Type.HELMET.getDurability(5))));

    /** Original: uncommon, 3 warp, no repair. Q6 B: only with Thaumic Horizons, Botania and Neo Vitae. */
    public static final DeferredItem<dev.movingcastle.thaumicconcilium.item.DrainageSyringe> DRAINAGE_SYRINGE = drainageSyringe();

    /** Q6 B: the syringe needs all three mods; null otherwise. */
    public static boolean hasDrainageSyringe() {
        net.neoforged.fml.ModList mods = net.neoforged.fml.ModList.get();
        return mods.isLoaded("thaumichorizons") && mods.isLoaded("botania") && mods.isLoaded("neovitae");
    }

    private static DeferredItem<dev.movingcastle.thaumicconcilium.item.DrainageSyringe> drainageSyringe() {
        return hasDrainageSyringe() ? ITEMS.register("drainage_syringe",
                () -> new dev.movingcastle.thaumicconcilium.item.DrainageSyringe(new Item.Properties()
                        .component(TTDataComponents.STACK_WARP.get(), 3))) : null;
    }

    private static Item.Properties windings() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
                .component(TTDataComponents.RUNIC_CHARGE.get(), 200)
                .component(TTDataComponents.STACK_WARP.get(), 3);
    }

    private TCItems() {
    }
}
