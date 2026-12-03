package dev.movingcastle.thaumicconcilium;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config. Values mirror the original TCConfig where a setting still makes sense on Thaumaturge.
 * Focus upgrade IDs are gone: upgrades are now spell-part settings.
 */
public final class TCConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue IMPULSE_BREAKS_BLOCKS = B
            .comment("Whether the Impulse spell's explosion breaks blocks (it still obeys the mobGriefing game rule).")
            .define("foci.impulseBreaksBlocks", true);

    public static final ModConfigSpec.IntValue POSITIVE_ORB_LIFETIME = B
            .comment("Ticks a Positive Burst orb lives before fading (original: 150).")
            .defineInRange("foci.positiveOrbLifetime", 150, 20, 1200);

    public static final ModConfigSpec.DoubleValue WANDERER_CHANCE = B
            .comment("Chance, checked once a minute in the overworld, that a wandering Thaumaturge (sometimes two) turns up near a",
                    "random player. 0 disables them. The default works out to about one visit every three days. (Not in the original:",
                    "its Thaumaturges spawned naturally, which here happens only as the chunk of a structure in",
                    "#thaumicconcilium:thaumaturge_haunts generates.)")
            .defineInRange("mobs.wandererChance", 0.015, 0.0, 1.0);

    public static final ModConfigSpec.IntValue MAD_REPLACES_BRAINY = B
            .comment("Percent of Brainy Zombies replaced by a Mad Thaumaturge as they spawn (original: madThaumaturgeReplacesBrainyZombieChance, 20).")
            .defineInRange("mobs.madThaumaturgeReplacesBrainyZombieChance", 20, 0, 100);

    public static final ModConfigSpec.IntValue NETHER_EXPLORERS = B
            .comment("Nether Explorers drift on the lava sea until this many are loaded (original: more spawn while at most 3 exist). 0 disables them.")
            .defineInRange("mobs.netherExplorerCap", 4, 0, 64);

    public static final ModConfigSpec.IntValue RIFT_CHANCE = B
            .comment("Percent chance that breaking an aura node tears open a spatial rift (original: chanceOfRiftOpening, 100).",
                    "0 is not recommended: the original warned it softlocks unmodified survival progress (the Rifts research is found",
                    "by scanning one; Thaumaturge's own flux rifts also count).")
            .defineInRange("balance.chanceOfRiftOpening", 100, 0, 100);

    public static final ModConfigSpec.IntValue QUICKSILVER_ELEMENTAL_SPAWN = B
            .comment("Percent chance that a natural Quicksilver Elemental spawn attempt (the biome modifier: weight 5, groups of 1-2, every",
                    "overworld biome, as the original) goes ahead. 0 disables them; they are the Quicksilver Reactor's only source.")
            .defineInRange("mobs.quicksilverElementalSpawnChance", 100, 0, 100);

    public static final ModConfigSpec.DoubleValue ARCHER_DAMAGE_MULTIPLIER = B
            .comment("Scales the base damage of the Crimson Archer's primal arrows (original 2 to 9 at speed 2.5; 1.0 keeps that).")
            .defineInRange("mobs.crimsonArcherDamageMultiplier", 1.0, 0.0, 10.0);

    public static final ModConfigSpec.IntValue PALADIN_REPLACES_KNIGHT = B
            .comment("Percent chance that a Crimson Knight (Thaumaturge's cultist knight) joining the world as a fresh spawn becomes a",
                    "Crimson Paladin instead (original: crimsonPaladinReplacesCultistWarriorChance, 20). 0 disables the replacement.")
            .defineInRange("mobs.crimsonPaladinReplacesKnightChance", 20, 0, 100);

    public static final ModConfigSpec.IntValue BULWARK_SHARE = B
            .comment("Percent of Crimson Paladins that spawn as Crimson Bulwarks")
            .defineInRange("mobs.crimsonBulwarkShare", dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark.SHARE_PERCENT_DEFAULT, 0, 100);

    public static final ModConfigSpec.IntValue BARD_SHARE = B
            .comment("Percent of crimson clerics (portal and Mad Thaumaturge) that spawn as Crimson Bards")
            .defineInRange("mobs.crimsonBardShare", dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBard.SHARE_PERCENT_DEFAULT, 0, 100);

    /** PROVISIONAL(c4a-caravan-share) */
    public static final ModConfigSpec.IntValue FAE_CARAVAN_SHARE = B
            .comment("Percent chance that a lesser crimson portal's wave also sends out a fae caravan (one per portal; never where the aura base is 0; at most one per 256 blocks)")
            .defineInRange("mobs.faeCaravanShare", 10, 0, 100);

    /** PROVISIONAL(fae3-token-cost) */
    public static final ModConfigSpec.IntValue KNOT_COST = B
            .comment("Vis a Tally Knot call drains from the caller's chunk (also the least the chunk must hold).")
            .defineInRange("fae.knotCallVisCost", 40, 0, 1000);
    /** PROVISIONAL(fae3-token-cooldown) */
    public static final ModConfigSpec.IntValue KNOT_COOLDOWN = B
            .comment("Ticks a Tally Knot rests after a call (12000 = 10 minutes).")
            .defineInRange("fae.knotRestTicks", 12000, 0, 1728000);
    /** PROVISIONAL(fae3-token-length) */
    public static final ModConfigSpec.IntValue KNOT_LENGTH = B
            .comment("Ticks a called fae stays and helps (400 = 20 seconds).")
            .defineInRange("fae.knotCallTicks", 400, 20, 24000);
    /** PROVISIONAL(fae3-crimson-radius) */
    public static final ModConfigSpec.IntValue KNOT_CRIMSON_RADIUS = B
            .comment("A Tally Knot call is refused while a crimson cultist is within this many blocks.")
            .defineInRange("fae.knotCrimsonRadius", 32, 1, 256);

    public static final ModConfigSpec.DoubleValue DRUM_RADIUS_MULTIPLIER = B
            .comment("Drum stance (casting bracelet in the main hand, a drum in the off hand): while the drum is being played (the use key",
                    "held) the area radius of the stance's cast is multiplied by this. Server-side. 1 turns the bonus off.")
            .defineInRange("drum.drumRadiusMultiplier", 1.5, 1.0, 4.0);

    public static final ModConfigSpec.DoubleValue DRUM_VIS_COST_MULTIPLIER = B
            .comment("Drum stance: while the drum is being played, the vis cost of the stance's cast is multiplied by this. Server-side.",
                    "A drum held silent casts at the plain wand cost.")
            .defineInRange("drum.drumVisCostMultiplier", 1.5, 0.0, 10.0);

    /** PROVISIONAL(c3-drum-summon-cost): five summons empty a default 50 vis budget. */
    public static final ModConfigSpec.DoubleValue MOB_SUMMON_COST_VIS = B
            .comment("A mob playing a drum pays this much vis from its casting budget for each wisp or mind spider it summons",
                    "(nothing is summoned if it cannot pay, or has no budget). Players' drums stay free. Server-side.")
            .defineInRange("drum.mobSummonCostVis", 10.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue RIPOSTE_RANGE = B
            .comment("Riposte: how far away a projectile's shooter may be for the riposte to reach them, in blocks. Farther away, the",
                    "shield just blocks and the charges stay. Melee attackers are always reached. Server-side.")
            .defineInRange("riposte.range", 8.0, 1.0, 64.0);

    public static final ModConfigSpec.BooleanValue GENERATE_AVANPOSTS = B
            .comment("Whether Crimson Avanposts (cultist towers with their archers and loot chest) generate in newly made overworld chunks",
                    "(original: generateCrimsonAvanposts, true). Their rarity is the structure set's spacing (data), about one attempt per 289",
                    "chunks as the original's 1 in 300. Takes effect for chunks generated after the change.")
            .define("world.generateCrimsonAvanposts", true);

    // ---------------------------------------------------------------- phase 7 (Vengeful Golem)
    public static final ModConfigSpec.IntValue VENGEFUL_GOLEM_SPAWN_WEIGHT = B
            .comment("Spawn weight of the Vengeful Golem (monster category, groups of 1-2, overworld, Nether and End; original:",
                    "vengefulGolemSpawnChance, 5). 0 disables its natural spawning. Read as the server starts.")
            .defineInRange("vengefulGolem.spawnWeight", 5, 0, 1000);

    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> VENGEFUL_GOLEM_BIOME_BLACKLIST = B
            .comment("Biome ids (for example \"minecraft:desert\") where the Vengeful Golem does not spawn naturally",
                    "(original: vengefulGolemBiomeBlacklist). Read as the server starts.")
            .defineListAllowEmpty("vengefulGolem.biomeBlacklist", java.util.List.of(), () -> "minecraft:plains",
                    o -> o instanceof String);

    /** The weight, or the default when the config is not loaded yet (data generation, early tooling). */
    public static int vengefulGolemSpawnWeight() {
        try {
            return VENGEFUL_GOLEM_SPAWN_WEIGHT.get();
        } catch (IllegalStateException e) {
            return 5;
        }
    }

    public static java.util.List<? extends String> vengefulGolemBiomeBlacklist() {
        try {
            return VENGEFUL_GOLEM_BIOME_BLACKLIST.get();
        } catch (IllegalStateException e) {
            return java.util.List.of();
        }
    }

    // ---------------------------------------------------------------- phase 10-1 (the Nether pair; only with Just Another Witchery Remake)
    public static final ModConfigSpec.IntValue IMP_PACT_TIME = B
            .comment("Ticks a pact with a Witchery imp lasts (right-click an imp: the Sloppy Alchemist and the Chort leave you alone",
                    "meanwhile; original: impPactTime, which the original declared and never read, hard-coding 72000). 0 turns the pact off.",
                    "Only used with Just Another Witchery Remake.")
            .defineInRange("witchery.impPactTime", 72000, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue SLOPPY_ALCHEMIST_SPAWN_WEIGHT = B
            .comment("Spawn weight of the Sloppy Alchemist (monster category, alone, every Nether biome; he comes with a Chort on his back;",
                    "original: sloppyAlchemistSpawnChance, 5). 0 disables its natural spawning. Read as the server starts. Only with",
                    "Just Another Witchery Remake.")
            .defineInRange("witchery.sloppyAlchemistSpawnChance", 5, 0, 1000);

    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> SLOPPY_ALCHEMIST_BIOME_BLACKLIST = B
            .comment("Biome ids (for example \"minecraft:basalt_deltas\") where the Sloppy Alchemist does not spawn naturally",
                    "(original: sloppyAlchemistBiomeBlacklist). Read as the server starts.")
            .defineListAllowEmpty("witchery.sloppyAlchemistBiomeBlacklist", java.util.List.of(), () -> "minecraft:basalt_deltas",
                    o -> o instanceof String);

    // ---------------------------------------------------------------- port finish S1 (the Paranoid Warrior)
    public static final ModConfigSpec.IntValue PARANOID_WARRIOR_SPAWN_WEIGHT = B
            .comment("Spawn weight of the Paranoid Warrior (monster category, groups of 3-5, every Overworld biome, and only near a",
                    "player who has completed Material Studies: Void Metal; original: paranoidWarriorSpawnChance, 5). 0 disables its",
                    "natural spawning. Read as the server starts.")
            .defineInRange("mobs.paranoidWarriorSpawnChance", 5, 0, 1000);

    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> PARANOID_WARRIOR_BIOME_BLACKLIST = B
            .comment("Biome ids (for example \"minecraft:plains\") where the Paranoid Warrior does not spawn naturally",
                    "(original: paranoidWarriorBiomeBlacklist). Read as the server starts.")
            .defineListAllowEmpty("mobs.paranoidWarriorBiomeBlacklist", java.util.List.of(), () -> "minecraft:plains",
                    o -> o instanceof String);

    // ---------------------------------------------------------------- port finish S2 (the Dissolved)
    public static final ModConfigSpec.IntValue DISSOLVED_SPAWN_WEIGHT = B
            .comment("Spawn weight of the Dissolved (monster category, groups of 1-2, every Overworld biome, and only near a player who",
                    "has completed the Rift focus research; original: dissolvedSpawnChance, 5). 0 disables its natural spawning.",
                    "Read as the server starts.")
            .defineInRange("mobs.dissolvedSpawnChance", 5, 0, 1000);

    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> DISSOLVED_BIOME_BLACKLIST = B
            .comment("Biome ids (for example \"minecraft:plains\") where the Dissolved does not spawn naturally",
                    "(original: dissolvedBiomeBlacklist). Read as the server starts.")
            .defineListAllowEmpty("mobs.dissolvedBiomeBlacklist", java.util.List.of(), () -> "minecraft:plains",
                    o -> o instanceof String);

    public static int dissolvedSpawnWeight() {
        try {
            return DISSOLVED_SPAWN_WEIGHT.get();
        } catch (IllegalStateException e) {
            return 5;
        }
    }

    public static java.util.List<? extends String> dissolvedBiomeBlacklist() {
        try {
            return DISSOLVED_BIOME_BLACKLIST.get();
        } catch (IllegalStateException e) {
            return java.util.List.of();
        }
    }

    // ---------------------------------------------------------------- phase 10-2 (the Burned Witch)
    public static final ModConfigSpec.IntValue BURNED_WITCH_SPAWN_WEIGHT = B
            .comment("Spawn weight of the Burned Witch (monster category, alone, every Nether biome; original: burnedWitchSpawnChance, 5).",
                    "0 disables its natural spawning. Read as the server starts. Only with Just Another Witchery Remake.")
            .defineInRange("witchery.burnedWitchSpawnChance", 5, 0, 1000);

    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> BURNED_WITCH_BIOME_BLACKLIST = B
            .comment("Biome ids (for example \"minecraft:basalt_deltas\") where the Burned Witch does not spawn naturally",
                    "(original: burnedWitchBiomeBlacklist). Read as the server starts.")
            .defineListAllowEmpty("witchery.burnedWitchBiomeBlacklist", java.util.List.of(), () -> "minecraft:basalt_deltas",
                    o -> o instanceof String);

    // ---------------------------------------------------------------- phase 10-4 (the Burning Site)
    public static final ModConfigSpec.BooleanValue GENERATE_BURNING_SITES = B
            .comment("Generate Burning Sites in villages (original: generateBurningSites, true). Read as the server starts.",
                    "Only with Just Another Witchery Remake.")
            .define("witchery.generateBurningSites", true);

    public static final ModConfigSpec.IntValue BURNING_SITES_GEN_CHANCE = B
            .comment("Chance to generate a Burning Site in villages (original: burningSitesGenChance, 10, the piece weight beside the 1.7.10",
                    "village's house weights of 91 in all; here it becomes the same share of each village house pool). There can be only 1 per",
                    "village. 0 disables. Read as the server starts. Only with Just Another Witchery Remake.")
            .defineInRange("witchery.burningSitesGenChance", 10, 0, 1000);

    public static boolean generateBurningSites() {
        try {
            return GENERATE_BURNING_SITES.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    public static int burningSitesGenChance() {
        try {
            return BURNING_SITES_GEN_CHANCE.get();
        } catch (IllegalStateException e) {
            return 10;
        }
    }

    public static int burnedWitchSpawnWeight() {
        try {
            return BURNED_WITCH_SPAWN_WEIGHT.get();
        } catch (IllegalStateException e) {
            return 5;
        }
    }

    public static java.util.List<? extends String> burnedWitchBiomeBlacklist() {
        try {
            return BURNED_WITCH_BIOME_BLACKLIST.get();
        } catch (IllegalStateException e) {
            return java.util.List.of();
        }
    }

    public static int impPactTime() {
        try {
            return IMP_PACT_TIME.get();
        } catch (IllegalStateException e) {
            return 72000;
        }
    }

    public static int paranoidWarriorSpawnWeight() {
        try {
            return PARANOID_WARRIOR_SPAWN_WEIGHT.get();
        } catch (IllegalStateException e) {
            return 5;
        }
    }

    public static java.util.List<? extends String> paranoidWarriorBiomeBlacklist() {
        try {
            return PARANOID_WARRIOR_BIOME_BLACKLIST.get();
        } catch (IllegalStateException e) {
            return java.util.List.of();
        }
    }

    public static int sloppyAlchemistSpawnWeight() {
        try {
            return SLOPPY_ALCHEMIST_SPAWN_WEIGHT.get();
        } catch (IllegalStateException e) {
            return 5;
        }
    }

    public static java.util.List<? extends String> sloppyAlchemistBiomeBlacklist() {
        try {
            return SLOPPY_ALCHEMIST_BIOME_BLACKLIST.get();
        } catch (IllegalStateException e) {
            return java.util.List.of();
        }
    }

    // ---------------------------------------------------------------- developer
    public static final ModConfigSpec.BooleanValue QA_COMMANDS = B
            .comment("Registers the /thaumicconcilium qa developer commands (op level 2) used by the pack's QA quest chapters to hand",
                    "out test kits and stage checks. Off for players. Read as the server loads its commands (restart or /reload after a change).",
                    "Always on in a NeoForge GameTest server.")
            .define("developer.qaCommands", false);

    public static boolean qaCommands() {
        try {
            return QA_COMMANDS.get();
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public static final ModConfigSpec SPEC = B.build();

    private TCConfig() {
    }
}
