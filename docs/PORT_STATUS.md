# Port status

Legend: ✅ ported · 🟡 partial · ⬜ not started

## Phase 1: foundation and first foci (0.1.0)

| Area | Status | Notes |
|---|---|---|
| Project, registries, config, networking | ✅ | Compiles against NeoForge 21.1.265 and Thaumaturge 1.1.0 |
| Sin aspects | ✅ | Moved to Forbidden Magic (Thaumaturge) in 0.2.1 (`forbiddenmagic:*`); the infernum fallback moved with them |
| Research tab "Thaumic Concilium" | ✅ | Original icon and background. Root entry plus 4 focus entries |
| Signal focus | ✅ | `compressed_blast` delivery + `signal` effect. Colour (16 + chaos), shape (5 + random), flashbang |
| Impulse focus | ✅ | `impulse` effect: blast or pneumatic strike, potency 0-3. Vacuum lives on `compressed_blast` |
| Positive Burst focus | ✅ | `positive_burst` effect: heal, fulfillment, vitaminize; homing orbs skip the caster |
| Cooling focus | ✅ | `flurry` delivery, channelled; snowball or frost shard (Refreeze) |
| Ready-inscribed foci | ✅ | Creative tab, plus infusion recipes translated from the originals |

### Mapping decisions (phase 1)

- The compressed blast is a **delivery**, so any effect can ride it; Impulse and Signal are **effects**.
  The original's two foci are reproduced by the presets `blast → signal` and `blast → impulse`.
- Vacuum moved from Impulse to the blast delivery, because it acts during flight.
- TC4 focus ranks are gone. Every setting is available at once and costs complexity/vis instead.
- Recipe translation:
  - Fire focus / frost focus / Thaumic Tinkerer heal focus → blank Thaumaturge focus
  - Primal charm → `primal_charm`; obsidian totem → `obsidian_totem`; one-way tube → `tube_oneway`
  - Sano → victus, telum → aversio
- The billboard sprites use Thaumaturge's `sparkle` strip, because TC4's particle atlas is All Rights Reserved.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: the checks in **QA: Thaumic Concilium** (`qa_concilium`, check "Foundation foci"). Nothing is listed here.

## Phase 2: remaining foci, the Ring of Blustering Light (0.2.0)

| Area | Status | Notes |
|---|---|---|
| Reflection focus | ✅ | `reflection` effect: experience → temporary warp, or Oblivion (forget a research aspect point) |
| Scribing focus | ✅ | `scribing` effect: refills another player's Thaumaturge runic shield; preset is beam → scribing |
| Wrath Attraction focus | ✅ | `wrath_attraction` effect: hostiles target the caster (or whoever a delivery hits); Burnout; Ira sigil |
| Taint Animation focus | ✅ | `taint_animation` effect: fibre → taintacle, flux gas → swarm, goo → gas; command tainted mobs (sneak, as the original) |
| Ethereal Manipulator focus | ✅ | `ethereal_manipulator` effect: telekinesis for items and projectiles; mouse wheel sets distance 1-16 |
| Spotlight focus | ✅ | `spotlight` effect on a beam: ramping armour-piercing damage, Warming Up, Taint Purification; overheat cooldown |
| Alchemist's Spree focus | ✅ | `alchemist_spree` effect: snowball → frost shard, egg → taint spider, small → explosive fireball, eldritch orb → ray |
| Warp Extraction focus | ✅ | `warp_extraction` effect + Concentrated Warp Charge entity; Mass Hysteria, Self-flagellation |
| Ring of Blustering Light | ✅ | Curios ring: runic charge 50, primal vis trickle into a hotbar wand, 3 warp. Gates the three parts above |
| Primordial Life | 🟡 | Item and research only; it drops from the Brightest One, which arrives in phase 6 |
| Vis Conductor focus | ⬜ | Deferred to phase 6 with the Destabilized Crystal, rifts and the Material Peeler |

### Mapping decisions (phase 2)

- The ring requirement is checked on Thaumaturge's `SpellCastEvent.Pre`, before vis is paid. A refused cast costs nothing.
- Warp: TC4's temporary warp is Thaumaturge's `TEMPORARY`. Warp Extraction's damage uses permanent + normal warp
  (TC4 had permanent and sticky). A charge only burns warp on a successful hit (the original drained it every tick of contact).
- Per-tick TC4 effects are re-tuned per Thaumaturge channel pulse (about 5 ticks): Reflection drains 50 XP for
  `(1 + potency) × 5` temporary warp per pulse by default (JSON-tunable).
- Taint Animation's command strength is capped at amplifier 9 (original cap 200). Thought Manifestation makes a tainted
  spider; Concilium's "smart" taint spider arrives with the phase-4 mobs.
- Spotlight purification cures trait-tainted animals (Thaumaturge's tainted cows, sheep and so on are vanilla mobs with the
  `thaumaturge:tainted` trait), doubles damage on taint and eldritch creatures, and scrubs ecological pressure and
  fibres where the beam lands (TC4 changed the biome instead).
- Alchemist's Spree's fireball is always incendiary (vanilla large fireball). Bottles of clear water → thick taint
  join with the bottles in a later phase. TC4's primal orb → pech blast has no Thaumaturge counterpart and is dropped.
- Thaumic Tinkerer ingredients (ichor, bright nitor, smokey quartz, gaseous illuminae, the telekinesis, experience
  drain, shadowbeam, distortion and mending foci) come from **Thaumaturge Tinker**, a required dependency since 0.2.0.
  Recipes needing ichor carry a `neoforge:item_exists` condition, so they drop out if Tinker's KAMI is disabled.
- Since 0.2.1 the recipes use real Forbidden Magic shards (wrath, taint, pride, greed) and crystalwells where the
  original did; wispy essences stay as essentia crystals of their aspect. The original's shard metadata order was
  wrath, envy, taint, pride, lust, sloth, greed, so Taint Animation now takes taint shards (the stand-ins were lust).
- Research parents that are later-phase entries (Destabilized Crystal, Hex of Predictability, Brightest One) are replaced
  with Concilium and Thaumaturge entries for now. The original's hidden parents become Thaumaturge `~` parents,
  including Tinker's Bright Nitor, Telekinesis, Experience Drain and Ichor entries.
- Phase-1 research entries now list their infusion recipes on the last stage, so the book shows them.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: **QA: Thaumic Concilium** (`qa_concilium`: ring, Ethereal Manipulator, Scribing, Taint Animation, Warp Extraction). Nothing is listed here.

## Phase 3: gear, warp baubles, bottles, shard mills (0.3.0)

| Area | Status | Notes |
|---|---|---|
| Runic Body and Legs Windings | ✅ | Armour: runic charge 200 each, +5 shield a second, 3% vis discount, 3 warp each. Research hidden until Runic Shielding and the Crystalwell are known |
| Dump Jackboots | ✅ | Boots: sneak with a block in hand to rise steadily, laying it beneath you |
| Elemental Surfer Shorts | ✅ | Creative-only, as in the original (no recipe). While sneaking, vis-paid embers, frost shards, golem orbs and projectile deflection. Art is original (the 1.7.10 jar had none) |
| Burdening Amulet | ✅ | Curios necklace: your pets attack what you look at (32 blocks); temporary warp → Death Gaze, drained ~1 in 10 per tick |
| Tight Belt | ✅ | Curios belt: temporary warp → Thaumarhia (by total warp), drained ~1 in 25 per tick, leaking flux gas |
| Bottle of Clear Water | ✅ | Crucible (phial + aqua). Thrown: puts out fire and burning creatures, scalds blazes and magma cubes |
| Bottle of Thick Taint | ✅ | Crucible (bottle of taint + vitium, aqua, vitreus). Thrown: Flux Taint around, fibres, flux gas, ecological pressure |
| Shard Mill, Silverwood Shard Mill | 🟡 | Arcane / infusion recipes; all thirteen powders. Static OBJ model: the first-person cranking animation isn't ported yet |
| Casting bracelets | ✅ 0.4.1 | Worn (Curios bracelet slot) or in the shield slot, V to cast, F radial. Livingwood, dreamwood and terrasteel need Botania (Revived). Band model on the wrist in first and third person; the casting arm rises (synced) with particles. Checked in the render harness and by `BraceletTests`; feel untested in game |
| Polishment (and the Polishment Device) | ✅ 0.7.0 | The gate on the infusion and the creative-only device: see "Phase 6b". The Protobody's polishment is in "Phase 8-4" |
| Coagulating Eye Drops, Astral Monitor | ✅ 0.7.0 | See "Phase 6b" |
| Thaumaturge and Warped Drums | ✅ 0.7.0, off hand 0.7.3 | See "Phase 6b". 0.7.3: the drum plays from either hand (main hand empty or a casting bracelet); the drum stance (main-hand bracelet + off-hand drum) casts with V on plain wand terms; you cannot aim while drumming, so only spells whose root delivery is an area around the caster or the caster are cast (`drum_castable`: aura, self, cloud; effect-only spells too), refused if an effect reads the look (`drum_aimed_effects`: alchemist_spree, ethereal_manipulator, vis_conductor, warp_extraction). While the drum is played the cast's area radius and vis cost are x1.5 (config `drum.drumRadiusMultiplier`, `drum.drumVisCostMultiplier`; `spell/DrumStance`, no mixin). Taint Animation is castable and unaimed in the stance; Positive Burst (0.7.4) releases its orbs straight up there. Ready-made foci: Reflection, Wrath Attraction, Taint Animation, Positive Burst. Left-handed mirroring untested |

### Fixed in 0.3.1 (after the first in-game test)

- Greatwood Shard Mill: Thaumaturge's primal shards are essentia crystals (what crystal clusters drop); the mill only
  looked for the cluster block items, so it never loaded. It now takes both.
- Shard powder: each mote trails dust in its shard's colour. Powders that act on a creature act when they touch one
  (the original waited until the mote settled), and never act on the player who sprayed them.
- Shard Mill motion (0.3.2): tips towards you while loading. While grinding it is held out bottom-forward like a pepper
  grinder, the crank handle (a separate OBJ part, as in the original) spins about its shaft, and the other hand works
  the crank: drawn in first person, and in third person through a custom arm pose (`THAUMICCONCILIUM_MILL_CRANK`,
  added with NeoForge's enum extension) that other players see too. Since 0.3.3 the hand grips the crank: in first
  person the arm is drawn by the mill's renderer with the fist pinned to the grip; in third person the arm is aimed at
  the grip every frame. Since 0.3.4 third person is computed rather than tuned: the holding arm is lowered to chest
  height, the mill's bottom points forward and slightly up with the crank inward, and the free arm is aimed at the
  grip's exact position (found by following the game's held-item transform chain in `MillArmPose`).
  Since 0.3.5 the mill sits on the inside of the holding hand, and loading has a third-person pose too: the mill is
  held upright, tipping its top towards the chest, while the free hand lowers into its mouth.
- Dump Jackboots (0.3.9): a steady lift. Sneaking with a block in hand raises you 0.3 blocks a tick (six blocks a
  second) and lays the block under your feet as each space clears. The rise is kept below the point where letting go
  coasts you past a block (0.7 blocks of coast at 0.3, 1.7 at the earlier 0.5), so pillars can't be built in floating
  segments. (0.3.7-0.3.8 tried a placement-driven design; rolled back.)
- Bottles: glass, a coloured cloud and the potion-break sound on impact (water splash for Clear Water, witch sparks
  for Thick Taint).
- Burdening Amulet: Thaumaturge's Death Gaze withers every creature in sight, pets included. While the amulet is worn,
  the wearer's own pets are spared its Wither (exactly Wither I for 80 ticks; other sources still apply) and are never
  turned against their owner.

### Mapping decisions (phase 3)

- TC4 aspect amounts are kept and instability is divided by 2.5, as in phases 1-2. The one arcane recipe (Shard Mill)
  uses Forbidden Magic's rule: vis is the sum of the costs, crystals are each cost / 10.
- Ingredient stand-ins: TC4 balanced crystal cluster → primal charm; sinister lodestone → lodestone; girdle of hovering →
  thaumostatic harness (the research calls it the "thaumostatic girdle"); TC4 research notes → research note;
  nitor → any colour of Thaumaturge nitor (`#thaumaturge:nitors`); slime aspect → aqua, poison → mortuus.
- Research parents that are later-phase entries (Thaumaturges, Destabilized Crystal) are replaced by the Concilium root.
  Entries keep their original positions, which don't collide with phases 1-2.
- Thick Taint: Thaumaturge has no taint biome, so the original's biome change becomes 0.04 ecological pressure per spot
  (a flux lightning strike's worth) plus an attempt at fibre growth.
- Shard Mill: the shard is chosen with sneak + mouse wheel (the original used a radial menu). The balanced shard is Thaumic
  Horizons' `thaumichorizons:balanced_shard` (tag `c:balanced_shards`), a Greatwood mill choice whose powder does nothing, as
  in the original (0.15.1); the gluttony shard (its powder did nothing) is left out. The Aura Core infusion takes four
  balanced shards (the tag), not essentia crystals (0.15.1). Pride powder keeps the
  original's intent, flinging creatures away; the original's formula aimed them at the world origin.
- Strong original numbers are kept for now and worth judging in play: Runic Windings' 200 charge each, entropy powder's
  Wither 51, wrath powder's 50000-second burn, pride and greed powders' speed of 3.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: **QA: Thaumic Concilium** (`qa_concilium`: art, mill cranking, windings and the strong numbers, belt, bottles, jackboots, amulet, powders) and **Casting Bracelets** (`qa_concilium`). Nothing is listed here.

See `../../../docs/design/concilium-fidelity-review.md` for every deviation from the original awaiting a decision.

## Phase 4: Thaumaturges, Mad Thaumaturges, the corpses (0.5.0)

| Area | Status | Notes |
|---|---|---|
| Thaumaturge | ✅ | `entity/mob/ThaumaturgeEntity`: 20 HP, 6 attack, 0.4 speed, +2 armour, heals 1 per 2 s. Fire wand (five fire bolts through Thaumaturge's own `projectile → fire` spell); hunts cultists, zombies, skeletons, eldritch and tainted mobs. Hit one: every Thaumaturge within 32 is angry for 20-40 s. Taunts until the Thaumaturges research is done; says it has nothing left to surprise you with once all three traded hints are known |
| Trading | ✅ | `ThaumaturgeMenu` + `ThaumaturgeScreen` (Pech layout; the background is Thaumaturge's `gui_pech.png`, used from its jar). `ThaumaturgeTrades`: the original values and weighted table, 1:1 |
| Mad Thaumaturge | ✅ | Void hoe or shovel; hunts players, Thaumaturges, cultists; leaps onto whoever hurt it and claws; drops hint notes (20%) or Curios of Knowledge. Replaces 20% of Brainy Zombies (config) |
| Research hints | ✅ | `research_hint` with a `thaumicconcilium:hint` component; an `obtain` requirement on the first stage of Reflection, Thick Taint, Runic Windings, Positive Burst and Impulse (consumed). Original tooltips, including "these lunatics" once all Mad hints are known |
| Nether Explorer | ✅ | Floats on lava and water (the original's boat physics); touch or hit: Nether Membrane + the Nether Membrane research. Spawner: near a player in the Nether, on the lava sea, while fewer than 4 are loaded |
| Nether Membrane | ✅ | Special crafting recipe: membrane + one item → that item with vanilla `fire_resistant` (plus a "Nether Protection" tooltip) |
| Withered Botanist | ✅ | Only with Botania. Touch or hit: 3-4 random mystical flowers bloom; it blows away |
| Smart taint spider | ✅ | `SmartTaintSpiders`: a tainted spider without self-targeting or drops; Taint Animation's command mode and Thought Manifestation make them (phase 2 used a taint crawler) |
| Research | ✅ | Thaumaturges (bought), Mad Thaumaturges (scan one), The Price of Scientific Advances (the bestiary: scan a Nether Explorer or Botanist; the Botanist page appears once one is scanned), Nether Membrane |
| Drums | ⬜ | Moved to phase 6: the Thaumaturge's Drum hangs off the Vis Conductor entry and the Warped Drum is a rift recipe |

### Mapping decisions (phase 4)

- **Spawning** (agreed 2026-11-21: Thaumaturges a welcome, uncommon sight, not a constant presence): the original's
  creature spawn (weight 5, groups of 1-3) only takes as the chunk of an overworld surface structure in
  `#thaumicconcilium:thaumaturge_haunts` generates (villages, temples, witch huts, igloos, ruined portals, Thaumaturge's
  mounds and obelisks, Villages & Pillages' witch village), and those Thaumaturges stay. The periodic creature
  respawns never bring them. On top of that, rare wanderers: checked once a minute, 1.5% (config), one or two near a
  random player, gone after one or two days.
- Mad Thaumaturges and Withered Botanists spawn in every biome, as in the original (the Botanist's own rule keeps it in
  the overworld). Mad Thaumaturges carry a void hoe or shovel, as in the original code (not an axe).
- Knowledge fragment → Thaumaturge's Curio of Knowledge; TC4 shards → essentia crystals; crystal clusters → the six
  primal clusters (Thaumaturge has no balanced cluster); the fire focus → a focus inscribed `projectile → fire`.
- Hints for entries that don't exist yet (Vis Conductor, Destabilized Crystal: phase 6) are skipped: the Mad roll drops
  nothing, the trade falls back to Positive Burst or Impulse.
- Not ported: the Mad Thaumaturge's crimson-dagger conversion (needs Tainted Magic, not in the pack).

### Needs in-game testing

The FTB Quests chapter **QA: Thaumic Concilium** (`qa_concilium`) walks through each check. Not covered by the
pack test: the trade screen itself, the fire bolts and anger in play, the Mad Thaumaturge leaping onto a player, lava
floating, flowers blooming, natural spawns near structures, wanderers, and the bestiary appearing on scans.

## Phase 6a: the rift workshop (0.6.0)

| Area | Status | Notes |
|---|---|---|
| Spatial rifts | ✅ | `rift/ConciliumRifts`: Thaumaturge flux rifts tagged by Concilium. Breaking an aura node opens one (config `chanceOfRiftOpening`, 100); the original's growth, event table and collapse taint, on top of Thaumaturge's sweep |
| Taming native rifts | ✅ | Port addition (to be revisited, see the scope doc): a lesser hex (ancient stone around a Barrier Stone) pins a native flux rift very stable (no events, growth or taint), reins it to size 25, transmutes at double essentia |
| Hex of Predictability | ✅ | `rift/Hexes`, `block/Hex*`: bedrock + 8 ancient stone, wand trigger; jarred node -> chained rift; heat, void slag, transmutation; OBJ rings with a tinted ink layer (`client/HexRenderer`) |
| Rift recipes | ✅ | `recipe/RiftRecipe` (`thaumicconcilium:rift`). Astral Monitor and Warped Drum use it (6b); the pack test also has a test recipe |
| Vis Conductor | ✅ | `spell/effect/VisConductorEffect`: drain a crystal, burst it, Dematerialization (creatures, auram into rifts), Wisp Launcher -> `entity/ChargedWisp` |
| Destabilized Crystal, Vis Condenser | ✅ | `block/DestabilizedCrystal*`, `block/VisCondenserBlock` (original OBJ) |
| Primal orb | ✅ | The port's own (`entity/PrimalOrb`) for the rift's orb event |
| Research | ✅ | Vis Conductor and Destabilized Crystal (hint-gated), Rifts (scan a flux rift), Dematerialization, Vis Condenser, Hex; Cooling Focus and Dump Jackboots back under the crystal |

QA commands: `/thaumicconcilium qa hex <pos> full|chained|lesser`, `qa rift <pos> <size>`, `qa crystal <pos> <aspect> <amount>`.
QA chapter: **QA: Thaumic Concilium** (`qa_concilium`). Deviations: the fidelity review, "Phase 6a".

Restored to the original (0.38.2):
- The Vis Conductor's look (wisp pull, release target) ignores a creature behind a wall, as `EntityUtils.getPointedEntity` does.
- Binding reaches ten blocks, as `BlockUtils.getTargetBlock` does (keeping the bond stays at eight).
- The drum's research text gives the bass beat as two and a half times a second, as played.
- The Ethereal Manipulator's range payload now checks that the player channels a spell holding that part.

Kept as the original (user, 2026-12-03, lq-183): a Destabilized Crystal takes every right-click in reach, whatever is held
(original `DestabilizedCrystalBlock.onBlockActivated`, lines 90-102, returns true for every item), so the Vis Conductor is
started away from the cluster and bound from beyond block reach, up to ten blocks.

Cooling frost from the wand (0.38.3, lq-198/lq-205; look card E-1 (a)): each shot is drawn from the wand's tip (Castle
Lib's `CastTip`, 0.7.9.6+) and slides onto its real path within three ticks, in third and first person; the server path,
count, speed and damage are unchanged. A frost shard plays Thaumaturge's ice sound again (the original's `thaumcraft:ice`,
`CoolingFoci.java:80`; the port had a glass hit). Additions (deviations): a cold mist at the tip while spraying and for
half a second after letting go, a vapour trail behind each shard, a frost puff where a shard lands. Client only; nothing
runs while nobody casts (one empty-map check a tick). 0.38.4: the slide onto the real path now follows the distance the shot has flown (one tick's flight at the default speed), not a three-tick clock, so the snowball no longer drops back in front of the face. Not yet seen in game; the look goes to the user through the chief.

## Phase 6b: monitors and machines (0.7.0)

| Area | Status | Notes |
|---|---|---|
| Polished infusions | ✅ | `polishment/Polishment` (synced datapack registry, twelve JSON files from `gen_phase6b_data.py`) and `PolishmentGate` on `InfusionCraftedEvent`: the crafter must be channelling the Vis Conductor at a crystal of the entry's aspect with the listed draw drawn, else the result is lost. Book line and item tooltip state the requirement |
| Polishment Device | ✅ | Creative-only; right-click a rift to remove it |
| Xylography | ✅ | A lone wand in the grid is signed with the crafter's name |
| Astral Monitor | ✅ | Rift recipe from a thaumometer; sneak-use opens the wand slot; constellation glyphs of the signed player's health, mana (Botania) and runes |
| Lithographer | ✅ | Built with a wand from the 3x3 pattern; four monitors, redstone pulse, Vis Condenser and a sensus crystal above, a sleeper in the bed; lithograph HUD |
| Coagulating Eye Drops | ✅ | Toggle the HUD; 1 damage |
| Quicksilver Elemental and Reactor | ✅ | Spawns in the overworld; burnt in a crucible it makes the reactor; the reactor merges a crucible's last two aspects |
| Thaumaturge's Drum, Warped Drum | ✅ | Wisps of random primals / harmless mind spiders while played; from the off hand too (0.7.3); drum stance casting (`bracelet_drum_stance`, `bracelet_drum_taint`, `drum_offhand`) |
| Research | ✅ | Thaumdrum, Warpdrum, Xylography, Quicksilver Crucible, Astral Monitor, Lithographer |

Deviations: the fidelity review, "Phase 6b". QA chapter: **QA: Thaumic Concilium** (`qa_concilium`). Pack test:
`Phase6bTests` (lookup, gate, reactor merge, xylography, Lithographer build); the build, the research audit (0 errors)
and all 30 GameTests pass.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: **QA: Thaumic Concilium** (`qa_concilium`: polished infusions, Xylography, the monitor, Lithographer and HUD, elemental, reactor, Polishment Device, the drums and the drum stance) and **QA: Thaumic Concilium** (`qa_concilium`: primal orb). Nothing is listed here.

## Phase 6c: aura cores, gems, subspace and the Brightest One (0.8.0)

| Area | Status | Notes |
|---|---|---|
| Aura cores | moved | Moved to the Gadomancy mod in 0.18.0 (`gadomancy:aura_core`, `gadomancy:core_type`); see `mods/gadomancy/docs/PORT_STATUS.md` |
| Gem of Rifts, Terra-cast Gem | ✅ | Held use opens an interdimensional rift (no rift within 16 blocks; perditio 10 + aer 10, terra 10 + aer 10 for the terra gem); the terra gem absorbs a block with terra and binds a dimension; crafting adds a cast to the Rift Gem (16 at most). Held rendering in first person (both hands), third person, GUI, ground and frame |
| Interdimensional rift | ✅ | Grows 5 to 50, teleports a player holding a gem, collapses by shrinking; no taint, no warp |
| Causal Bouillon, Void Reality | ✅ | Flat void dimension with a Void Reality floor, fixed noon, no beds; crossing keeps x and z in, scales x10 or /10 out, safe landing, Nether pocket exit |
| The Brightest One | ✅ | Summoned by a charged wisp (Wisp Launcher) from a researched player into a chained rift; immune to damage, short-circuited by charged wisps (1 of 15 health each); four attack sets by aspect; pink boss bar and darkened sky; despawns on peaceful |
| Primordial Life | ✅ | Now obtainable: the Brightest One drops it once |
| Solid Void | ✅ 0.17.0 | Phase 8-4: gathered with a wand below the world after six Protolimbs |
| Burning Site | moved | To phase 10 (the Witchery re-imagining) |

Deviations: the fidelity review, "Phase 6c". Added a `wisp_launcher` focus preset (`/thaumicconcilium qa focus wisp_launcher`) for testing. QA chapter: **QA: Thaumic Concilium** (`qa_concilium`). Pack test: `Phase6cTests`, `Phase6cGemTests`, `Phase6cBossTests`.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: **QA: Thaumic Concilium** (`qa_concilium`). Nothing is listed here.

## Phase 5a: Crimson forces (0.9.0)

| Area | Status | Notes |
|---|---|---|
| Primal Arrows | ✅ | Six arrows (aer, ignis, aqua, terra, ordo, perditio) as real arrows: bows, crossbows, enchantments and dispensers fire them; per-type effects and multipliers from Thaumcraft's; arcane recipe (8 arrows around a primal essentia crystal, 8 vis); research `primal_arrows` |
| Crimson Paladin, Archer, Ranger | ✅ | Wear Thaumaturge's crimson armour plus our own overlays (Archer visor and quiver, Ranger spikes and cuffs); 50% of Paladins wear the **Gilded Crimson Helm** (our item, droppable, wearable). Crimson Orb, Ethereal Shackles (no visual yet), shard spray. The Archer draws its bow before each shot (vanilla's skeleton aim and pull frames, 0.38.1, lq-192; the original drew none). 20% of Thaumaturge's Crimson Knight spawns become Paladins; Rangers spawn naturally. Archer damage as the original, scaled by `mobs.crimsonArcherDamageMultiplier` |
| Lesser Crimson Portal | ✅ | Staged cycle and minion waves; opens linearly over 50 ticks to 2.6 x 3 blocks; Thaumaturge's red portal texture (the original's was its host's, violet) |
| Crimson Pontifex | ✅ | Summoned by throwing Crimson Rites into a chained rift (with the research): the rift collapses into a boss portal. Boss bar and darkened sky, life drain, damage split by nearby cultists, enslave walk, loot bag and note drops |
| Crimson Annales | ✅ | Unlocks `crimson_annales` after Crimson Rites; in chests at the original's effective chances (11-44%) and the rare loot bag |
| Pontifex Hammer, Pontifex Robe | ✅ | Pulled forward from 5b. Hammer life steal and held render; dyeable four-piece robe with the original model and art, toggle L (minimal ethereal state), cultists ignore a full-set wearer; research for both and Crimson Initiation (text only) |
| Arcane Levitator | ✅ | Our own block (Thaumcraft's lifter mechanics, original code and art): lifts the column above it, 10 blocks per stacked levitator, redstone off, sneak damps falls; cached column |
| Cultist tower | ✅ | The Crimson Avanpost: original layout with mapped blocks, about 1 per 289 chunks on dirt, grass, sand or stone, armed archer guards, chest loot |
| Material Peeler, flesh economy, Crimson Raid, Shackles visual | 5b | 70% of Pontifex note drops wait for the Peeler |

Deviations: the fidelity review, "Phase 5a". Pack test: `Phase5a*Tests` (batches `phase5a_*`); the Brightest One tests now poll and run in their own batches.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: **QA: Thaumic Concilium** (`qa_concilium`). Nothing is listed here.

## Phase 5b: Peeler, flesh and the Crimson Dagger (0.10.0)

| Area | Status | Notes |
|---|---|---|
| Player state, ethereal, flesh | built | One attachment `crimson_state`; no-clip, damage and healing cancelled (void too, by decision), flesh as reserved max health; replaces 5a's minimal state |
| Material Peeler | built | Entity summoned by Primordial Life thrown into a chained rift; bursts without a Hex below; touch flips ethereal; whiter rim (option B) over a vanilla end-portal core |
| Flesh Crucible | built | Sip every tick, smelt leaves a Quicksilver Reactor, burns others every 10 ticks; recipe needs 3 plating + 3 motes (motes from the pearl since 0.26.0). Open: nothing in play adds aspect to a fresh crucible (the smelt's +2 goes with the replaced block) |
| Crimson Initiation, Crimson Raid | built | Our Crimson Dagger (tag `initiation_tools`) converts a Mad Thaumaturge in the full robe; Raid spell part, complexity 22, 400-tick owned portal |
| Ethereal Shackles visual | built | Projectile and first-person chained hand from the original's art |
| Crimson Dagger | built | Infusion (Rites centre), 15-tick raise, stun by tier, Bleed (3 counters), self-cut with Neo Vitae, Neo Vitae sacrifice damage (PROVISIONAL(R7)), Crimson Blood drop |
| Crimson Plating, Primordial Mote | built | Plating: the Gilded Cult Plate (2 blood + 4 gold nuggets around an iron block, 9 out). Mote: since 0.26.0 an arcane recipe breaks a Primordial Pearl (any wear; the pearl comes back one step more worn) into 3 motes, perditio 25, on the Flesh Crucible page (Tainted Magic's pearl route, decision P2a) |
| The Offertory (infusion minigame) | built as D1-c | Binding chain, flesh-offering demands, drain and snap; the ritual never kills the binder |
| Cult aspects | built | Real `base_aspects` for 8 Thaumaturge ids and our new items; Aspect Interpreter 1.8.0 (separate jar) |
| D1-c2: Yank, snap completes the rite and opens a Crimson Raid, Paladin champion, human-flesh offerings | pending merge | User's revision of the Offertory; replaces the offering list and the snap |
| D8: dagger animation | pending merge | Fable; option still to be chosen |

Deviations: the fidelity review, "Phase 5b". The decision record is `docs/design/5b-decision-tree.md`. Pack test: `Phase5bStateTests`, `Phase5bPeelerTests`, `Phase5bCrucibleTests`, `Phase5bCrimsonTests`, `Phase5bTrunkTests`, `Phase5bMinigameTests`. Known pre-existing gap: with Thaumaturge's aspect cache cleared, `items_have_aspects` fails on `polishment_device`.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: **QA: Thaumic Concilium** (`qa_concilium`). Nothing is listed here.

## Phase 5c: The Vessel, pure half (0.11.0) (parked)

> **Parked in 0.26.0** (tag `park/vessel-0.25.0`; `../../docs/design/concilium-park-decisions.md`): removed from Concilium for launch, to return as its own mod with the ecology work. The sections below are the record of what was built; none of it is in Concilium from 0.26.0 on.


The Vessel is our own design (no original to port); the Brightest One is its sibling. Design canon: `docs/design/5c-design.md`; cycle notes in `docs/agents/retro/5c-cycle*-notes.md`.

| Area | Status | Notes |
|---|---|---|
| The sink | built | Only a **lesser hex** (Barrier Stone centre) holding a **tamed** rift feeds. Burden routes: F1 aura flux, F2 vitium through condensers, F3 goo and gas within 4 blocks, W1 sneak-use warp (temporary, then normal, never permanent), W2 thrown warp items (destroyed). Rift grows 25 -> 75 with burden and **eats no blocks**; three crack states on the hex, a hidden strain threshold (400, +-15%). Break on the next chunk load once strained, or leak (150% back as flux) and break when all players sleep. Chained rifts (the Brightest One's) and full hexes are exactly as before |
| Break cinematic | built | About 6.5 s: the hex becomes a **Sable sub-level** and rises, spins inside the Vessel, cracks with light, bursts; the four edge stones fly out as shards and land as anchors. Without Sable (or `vessel.break.sable = false`) a rendered stand-in plays the same timeline. Interrupted sequences finish at once on load; the Vessel cannot be woken until it ends. The hex is permanently broken (nothing restored) |
| Crater | built | Shallow bowl (about 4 deep, tapering), ragged rim, debris-block mound; carved from the centre outward by a queue over about 3 s; blast-resistant blocks stay, containers spill; the burst damages and throws players and mobs inside (explosion damage). Anchors land on the finished floor on radial spokes (roughly a circle, 8-12 out) |
| Anchor shards | built | Eight shapes, four picked per Vessel; textured from the hex's own stone, glyphs rise as particles (charge reads through them), a hovering shard bobs and turns; states `charges`, `tethered`, cooling. They crumble when the rite ends |
| The fight | built | Entity with a Mass bar; pull and horizon; draws at the anchors with cooldown; clots batted back as the stagger; Feeding, Spin-up and Collapse; dormancy when abandoned; weapons never hurt it. Mass 0 subdues. Darkness inside about 8 blocks of the hole, Blindness inside about 4 |
| Sable pull | built | Airships near the hole get impulses toward it (`compat/SablePull`, the only class naming Sable); capped impulse, approach speed and angular speed; one query per 20 ticks while active |
| The look | built | Black core, violet ring, haze, halo, clots, tether ribbons, vignette, sounds; harness-measured against the design numbers |
| The rite | built | Subdued Vessel, 20 charge units drained by held wand tethers at the anchors (resumable, per-anchor progress saved); 1 temporary warp per unit and one normal per 5 units; taint pulses on a widening ring; the Vessel is a living taint origin while draining |
| Taint Seed scar | built | Left at the end, sized by missed clots and spilled goo (Prime from score 12); the blight withers when it dies (Thaumaturge's rule, not tested) |
| Primordial Motes | built | To every participant at the subdue, second mote 10% each; absent contributors' share is paid on login. Makes the Flesh Crucible craftable |
| Research | built | Our tab: Rifts That Hold, What It Keeps, The Vessel, Drawing It Out (gated with `thaumaturge:unlock_eldritch`, permanent warp 3), Primordial Mote; notes granted by code |
| Absent-contributor debt | built | Level saved data keyed by UUID: temporary warp and a warp event (`rift/WarpKick`, by reflection, fails soft) on next login; teleport of contributors from any dimension |

Configurable numbers that are **first guesses** (all `TCConfig`, groups `vessel.*`): every burden rate and the threshold and its spread, the leak ratio and sleep threshold, growth 25 -> 75, the pull, horizon, Mass, clot and gulp numbers, the Sable caps (impulse 150, 4 blocks/s, angular 1.0 rad/s), Darkness and Blindness radii, crater size and blast damage and knockback (24, 1.6), the rite's charge (20 units), unit time (1200 ticks, about 20 min solo), pulse ring and goo rates, seed score and strength, and the second-mote chance. The QA chapter judges them.

Mixin `RiftSweepMixin` (`defaultRequire: 1`): one cancellable inject at the head of Thaumaturge's `RiftSegmentSweep.tick`, skipping the sweep for a tamed rift under a lesser hex. Justification: the sweep is called straight from the rift's own tick with no event, config or state to flip, and cancelling `EntityTickEvent.Pre` would also drop the collapse and outline refresh. Wild, chained, Gem and spatial rifts are unchanged (control test `wild_rift_still_eats`). Other mixins: `CrucibleAccessor`, `InfusionMatrixMixin`.

Deviations: the fidelity review, "Phase 5c". Pack test: `Phase5cSinkTests`, `Phase5cVesselTests`, `Phase5cSableTests`, `Phase5cShardTests`, `Phase5cBreakTests`, `Phase5cRiteTests` (214 GameTests in all, 0 failures; `pontifex_attack_rolls` is a known flake). Render harness: `phase5c.json`, `phase5c_break.json`.

### Needs in-game testing

Every manual check is a QA quest in the FTB Quests book: **QA: Thaumic Concilium** (`qa_concilium`). Nothing is listed here. Not covered by any test or shot: the real player teleport and the break with real players, the feel of the pull, the 6.5 s sequence and the blast throw, bob and glyph motion, blight withering, the Sable twist and aboard rules, shaders, and multiplayer over LAN.

## Phase 5d: The Vessel, Botania half (0.12.0) (parked)

> **Parked in 0.26.0** (tag `park/vessel-0.25.0`; `../../docs/design/concilium-park-decisions.md`): removed from Concilium for launch, to return as its own mod with the ecology work. The sections below are the record of what was built; none of it is in Concilium from 0.26.0 on.


Our own design (no original to port); everything is gated on Botania (and Dynamic Trees for the trees), so without them the Vessel ends by the pure 5c rite. Design canon: `docs/design/5d-design.md` (with `5d-look.md`, `5d-pond-look.md`, `5d-finale-growth.md`, `5d-capital-breath.md`); cycle notes in `docs/agents/retro/5d-cycle*-notes.md`. Last full pack test: 301 of 301 GameTests, two runs. Phase 5d is **done and not tested in game**.

| Area | Status | Notes |
|---|---|---|
| Verdant Capital | built | Infused from terrasteel and a rune; placed on an anchor shard, a 10k Botania mana receiver and spark attachable. A capped anchor drains by mana alone (no drawer); starved, it pauses, then after a grace (6000 ticks) unwinds and refunds a unit. The capital count (0-4) sets the ending. The model is a star of two counter-rotating triforces (8 small tetrahedra) around a translucent sphere, with the mana beam through its centre; the whole look is `CapitalMotion`/`CapitalStar` (breath, anger, panic, relief, crossing choreography from a generated loop table) |
| Taint at every tier | built | The 5c pulses run in full whatever the capitals. Capitals instead raise the chance that strangling roots (variant C) kill a Taint Seed: 0/25/50/75/100% for 0-4 capitals, in the fight and at the ending |
| Endings | built | Tier 0 accelerated seed with children, tier 1 bound seed held at the rim, tier 2 starving seed, tiers 3-4 no seed at the centre (grove, pond, mound). Second mote chance by tier; tier 4 removes permanent warp (3 solo, 1 each with a Heartstone partner). Offline participants are paid on login |
| The finale | built | Every ending: the dying Vessel swells to fill the crater and blinds those inside while the painter paints it at 3x pace (tiers 0-2: 8 s dark, no light; tiers 3-4: dark until the crater is done, then a shadowy light stage with a wisp rising from the pond, a burst, and a white flash outside) |
| Concilium Grove | built | Biome `thaumicconcilium:concilium_grove` (magical forest plus ours), painted ring by ring from the hex by a queue on the server thread (4 ms budget, never force-loads); radius 24-48 by burden at tier 4, rim + 2 at tier 3. Two node mixins and a taint-restore mixin keep the grove from being tainted back by the vanilla rules |
| Grove life | built | Botania flowers, double flowers, shade mushrooms, meadow flowers, grass and fern; Thaumaturge's own flora and mana pods; nodes (15% a chunk, at most one); grove trees grown on screen: 8 greatwood and 10 silverwood landmark shapes (Dynamic Trees JoCodes) in stages, growth slowing exponentially from the centre, and Dynamic Trees saplings by accelerated pulses |
| Grove growth boost | built | +25% extra growth step for crops (`CropGrowEvent.Post`) and trees (two optional mixins), grove columns only |
| Mana pond | built | Our fluid, 13 still source blocks in a rough round pool that reads the crater floor, in a livingrock mound with mossy and cracked variants; animated chart texture on the standard fluid path. Botania pools and spreaders draw from it; a ledger (10k a painted chunk, 50k a node) then drains grove node vis, and at last breaks the weakest node into a rift of 25 |
| Research and lexicon | built | *The Green Translation* (hidden, Botania) and *The Glade* (granted by code to every tier 3-4 participant); one entry in Botania's lexicon pointing at our tab |

Mixins added: `NodeDriftMixin`, `NodePurifyMixin`, `TaintRestoreMixin` (all `defaultRequire: 1`, justified in their javadoc) and `SoilGrowthBoostMixin`, `SaplingGrowthBoostMixin` (`thaumicconcilium.growth.mixins.json`, optional). `heartstone` and `dynamictrees` are optional dependencies.

Configurable numbers that are **first guesses** (`TCConfig`, `vessel.rite.*`, `grove.*`, `growth.*`): mana per unit (250000), capital buffer (10000) and starve grace, the root chances, the grove radius and burden span, the flora densities, the pond ledger (10k, 50k, 1000 mana a vis, overdraw step 50k), the finale timings, the growth falloff and apex pulses (500, a choice not a measurement) and the boost (25%).

Known unverified: the sapling pulse count, Voxy LOD of grown leaves, Sable Trees, seasons, roots on a seed in a real fight (tested with fake seeds), several sequences overlapping, the violet rim of the black orb (very faint), the cinematic path against the final capital and landmark positions.

Deviations: the fidelity review, "Phase 5d". Pack test: `Phase5dCapitalTests`, `Phase5dEndingsTests`, `Phase5dPainterTests`, `Phase5dFloraTests`, `Phase5dLandmarkTests`, `Phase5dPondTests`, `Phase5dGladeTests`, `Phase5dLookTests`, `Phase5dFinaleTests`, `Phase5dGrowthTests`, `Phase5dRootsTests`. `5c` rite tests moved to template `big` and an order-dependent flake (`shade_mushrooms_under_a_roof_and_nodes_at_most_one_per_chunk`, `unloaded_chunks_wait_...`) is known (`docs/design/5d-rite-flake.md`). Render harness: `phase5d_look.json`, `phase5d_star.json`, `phase5d_pond2.json`, `phase5d_pond3.json`, `phase5d_landmarks.json`, `phase5d_pool.json`, `phase5d_growth.json`, `phase5d_lexicon.json`.

### Needs in-game testing

The QA chapter `qa_concilium` (`tools/qa-quests/specs/concilium.json`).

## 5d follow-up: the grove's own trees on a hill (0.12.1) (parked)

> **Parked in 0.26.0** (tag `park/vessel-0.25.0`; `../../docs/design/concilium-park-decisions.md`): removed from Concilium for launch, to return as its own mod with the ecology work. The sections below are the record of what was built; none of it is in Concilium from 0.26.0 on.


The Concilium Grove grows trees of its own (`docs/design/5d-grove-trees.md`, every user decision; notes
`docs/agents/retro/5d-trees-a-notes.md` and `5d-trees-c-notes.md`; Fable consult `docs/consults/5d-grove-options.md`):

- **Species:** our own Dynamic Trees families and six species (heroes `elder_`, the finale's lineage `grove_`, regular grove trees
  `glade_`, greatwood and silverwood), on our template shapes (heroes 38-40 tall, grove trees 24-26), with Thaumaturge's wood, bark,
  textures and seeds. Natural growth follows each tree's template to its cap (`TemplateGrowthLogic`): heroes 40; finale trees on the
  hill, 26 beside the heroes and never under 19; regular grove trees 19. Self-seeded saplings keep the lineage; a seed a player picks up
  is a plain Thaumaturge seed; a Thaumaturge sapling that becomes a tree in a grove becomes a regular grove tree.
- **The hill:** tier 4 groves are 70 to 120 blocks across (by burden; config keys renamed `grove.radius.min/max`); always three heroes a
  few blocks past the crater's lip; after the finale the forest slopes from them (heroes 30, neighbours 26) to saplings at the edge and
  down toward the pond.
- **Growth on screen:** small steps (no tree pops in whole); the meadow ripples outward at a ring every 4 s and the trees follow on one
  clock from sight returning: a radius-70 forest stands about 2 minutes after sight. Trees no player can see grow in one step.
- **No decay** in a grove that is still growing or whose pond still gives mana (two optional Dynamic Trees mixins): no leaf death,
  twig rot or disease; felled trees still clear.
- **The pond** at tier 4 starts with 1,000 mana per point of burden (about 0.34-0.6 M), sized when it is placed.
- **Painter:** waiting chunks rotate (an unloaded one no longer blocks the rest); decor stays within the step budget. A one-time
  warm-up hitch (first node or hero of a session, 30-40 ms) remains.
- Executive calls (mechanical): our own families (signal depth 64); our leaves `light_requirement` 8 and `smother` 6 (fuller crowns
  than Thaumaturge's own); `soil_longevity` 32/40/64; finale trees within 4 of the pond, and the edge band, are saplings.

Pack test: 320 of 320 (two full runs at the close). New tests `Phase5dTreeTemplateTests`, `Phase5dGroveSpeciesTests`,
`Phase5dFinaleTreesTests`, `a_living_grove_keeps_its_leaves_and_twigs`. Render harness: `tools/render-harness/scenes/phase5d_trees.json`
(needs render distance 12). Known flakes (pass alone): `shade_mushrooms_...`, `tier4_flora_counts_...`, `sable_break_holds_the_hex_...`.

### Needs in-game testing

The QA chapter `qa_concilium`: checks `grove_trees`, `grove_ripple`, `grove_natural_growth`, `grove_lineage`, `grove_no_decay`,
`grove_species_look`, and the updated `grove_biome`, `pond_mana_draw`, `teaser`.

## Shield foci (0.13.0)

New content (the original had no shield foci). Design `docs/design/shield-foci-design.md`, look `docs/design/shield-foci-look.md`
(accepted by the user after round 4: runic amber wards; the spell parts keep their own steel and blue on purpose).

**Built:**
- Guard stance: a worn bracelet with a shield in the off hand casts only spells whose first-order deliveries are in
  `thaumicconcilium:guard_castable` (self, aura, cloud, touch, wall, riposte); `DrumCastable` generalised over the tag.
- Riposte (delivery): arms the caster; a blocked hit within `riposte.parryTicks` (10) of raising releases the spell at x1.5 on
  the attacker (projectile owner within `riposte.range` 8); terrasteel volley gives 10 charges; window 5-20 s; vis lost on expiry.
- Aegis (effect + mob effect): all-round and magic shield blocking at double wear, never fall or fire; shares through an aura.
- One `LivingShieldBlockEvent` listener (`spell/GuardEvents`), sync payload (`GuardSync`, `client/GuardFx*`), art and data from
  `tools/gen_shield_foci_data.py`; research `riposte_focus`, `aegis_focus`.
- Pack test 331 of 331; render scenes `shield_foci.json` (`sf_*`). Bash (concept D) is later, with the animation agent.

**Known caveats:** the real hurt path is untested (the GameTests post the block event directly); the first-person off-hand
render takeover and the third-person batch end are untested with Iris and other off-hand mods; during a bracelet cast
`BraceletFirstPerson` owns the off hand (no ward for those ticks); a first-person forced block from behind only brightens the band.

### Needs in-game testing

The QA chapter `qa_concilium` (spec `tools/qa-quests/specs/concilium.json`).

## Phase 7: Valet seal and Vengeful Golem (0.14.0)

Designs: `docs/design/phase7-design.md`; decisions in the scope doc ("Settled 2026-11-23"). The Assistant core and Golem
Bydlo moved to after the Horizons port; the Burlak core is not ported (unfinished in the original).

**Built:**
- Valet seal `thaumicconcilium:valet` (a Thaumaturge `SealType`, placer `seal_valet`): filter slot 0 the tool, slot 1 a
  renamed phrase item; armed (transient, 200 ticks) by the owner's exact chat phrase within 32 blocks of the seal (every
  matching seal fires) or by a renamed golem bell rung in the air or at a seal-less block; one click task per arming;
  idle cost nothing. Infusion `seal_valet`, research `valet_seal`, the original `valet_core` art, `/thaumicconcilium qa valet`.
- Vengeful Golem (`thaumicconcilium:vengeful_golem`): attributes, goals and the enslave/release ranged attack as the
  original, golem bell in hand, gnaw sounds, loot, our own model port and brain/jar layer, spawn egg, bestiary scan and
  addendum page. Spawns in the Overworld, Nether and End through the `configured_spawns` biome modifier (config weight and
  biome blacklist); items of the `thaumicconcilium:muffles_bells` tag on the head protect (PROVISIONAL(R6): the tag is empty until our own Earmuffs item exists). Added to the `enslavers` tag.
- Pack test: batches `phase7_valet` (5) and `phase7_vengeful` (7); render scenes `phase7.json`.

**Known caveats:** nothing is run in game (a real golem walking to a seal, a real chat message, real spawning, a real
enslave); the brain/jar colours are approximate (our own art, the original's is All Rights Reserved); our bell is
Thaumaturge's silver bell model; the Valet GUI shows only Thaumaturge's generic seal title.

### Needs in-game testing

The QA chapter `qa_concilium` (spec `tools/qa-quests/specs/concilium.json`).

## Phase 8-4: Protobody, Protolimbs, Solid Void (0.17.0)

Original: `Protobody`, `EntityItemProtobody`, `Protolimb`, `SolidVoidBlock`, `TCEntityEventHandler:272-275`, Thaumonomicon 1123-1146, TCRecipeRegistry 885-912 and 1460-1462.
Needs Thaumic Horizons 0.11.0 (Corpse Effigy, Void Putty, Wisp Essence, the clone villager research); compiled against it from `libs/`.

| Area | Status | Notes |
|---|---|---|
| Protobody (item) | done | Stack 1, rare, no use. Dropped it becomes a `ProtobodyItemEntity` (pickup delay 40); below `minBuildHeight - 16` it breaks into six Protolimbs and is gone. Drawn as a vanilla humanoid in the end portal starfield (builtin/entity, `client/VoidItemRenderer`) |
| Protolimb (mob) | done | Flying mob, 0.6 x 0.5, 1 health, `MISC`, not an Enemy, never despawns. Drifts and flees a player within 4 blocks; touching it counts on `crimson_state.protolimbs`, the sixth grants `solid_void` research once. In `thaumichorizons:creature_infusion_banned` |
| Solid Void (block) | done | Hardness 0, resistance 6000, drops itself. A non-ticking block entity hosts a renderer (the starfield cannot be a static model) |
| Wand trick | done | Wand right-clicked in the air below `minBuildHeight - 1` with six limbs puts a Solid Void in the inventory (event only) |
| Infusion, polishment, research | done | Corpse Effigy centre; putty and wisp essences of vacuos, victus, auram, humanus; humanus 128, vacuos 256, alienis 64, auram 128; instability 4; polishment corpus 64. Research `protobody` (-8,13) and the code-granted `solid_void` (-8,14) |

Deviations are in `docs/agents/retro/phase8-4-notes.md` (workspace root): gates dropped (Horizons required; Tainted Magic and Thaumic Dyes not needed), void depths per dimension, limb pivot and initial target, wisp essence in the infusion, a port-only hint line in the Protobody's recipe page.

### Needs in-game testing

The QA chapter `qa_concilium` (spec `tools/qa-quests/specs/concilium.json`); `/thaumicconcilium qa protolimbs <n>` sets the absorbed count for it.

### Flesh is Corpus (0.17.0)

TC4 FLESH is now `forbiddenmagic:corpus` (Forbidden Magic 0.2.0; Horizons 0.11.1 compiled against). Switched where the original says FLESH: Nether Membrane research note and item aspects, Pontifex Robe rift recipes (victus 128 + corpus 256 of the original LIFE 128 + FLESH 256), Material Peeler research and entity aspects, Flesh Crucible infusion and research, Quicksilver Crucible research, Taint Animation infusion (victus 96 + corpus 64) and research note, Protobody (wisp essence, polishment, research). LIFE/HEAL stay victus.

## QA staging (0.16.1)

Testing tools only (op commands, nothing runs unless called): `world/QaStaging`, driven by the generated QA chapters
(`tools/qa-quests`, see `.claude/skills/qa-quests/SKILL.md`).
- `qa stage <spec>.<check>`: the check's own far slot (x/z from 48000, 96 apart, y 120), chunks generated on the spot,
  a 31x28x31 box cleared (golem seals and entities too), grass pad with a glass rim; the player emptied (Curios too),
  healed, hotbar slot 1 selected, research reset to the check's list (`ResearchProgression.grant`, parents included), all
  aspects at 100, warp cleared; the kit as the player; the build 5 ticks later at the pad centre (chunks entity-ticking
  by then); then a chat card with the steps and [Pass, next] [Fail, next] [Again] [Skip].
- `qa verdict <key> pass|fail|skip`: appends to `qa_verdicts.log` in the game folder, a pass completes the quest
  (`ftbquests change_progress`), then stages the next check.
- `qa wear`: main-hand item into the first free Curios slot that takes it. `qa jars <pos>`: creative jars of every
  aspect, 9 wide, for infusion altars (the matrix drains jars within 12).

## Crimson outfits (0.16.0)

Our crimson mobs (Paladin, Archer, Ranger; also the tower guards, Offertory and binding raids, the Lesser Crimson Portal and
the world's knight-to-Paladin replacement, which all go through `finalizeSpawn`) wear an outfit picked by weight from
`data/thaumicconcilium/crimson_outfits/<mob>.json` (generated by `tools/gen_crimson_outfits.py`, in `gen_all.py`; loaded by
`world/CrimsonOutfits`, a reload listener). Half of each table's weight is the host's (Thaumaturge) crimson armour, half
**Armor Series - Crimson Cult** (Enderghast, `armor_series__crimson_cult_`, now a **required** dependency, `[1.2.1,)`; items
referenced by id only, never shipped). Host-spawned cultists and the Pontifex are untouched (`outfitTable()` is null for the
Pontifex). Weapons are unchanged; armour drop chance stays the host cultist's 0.05 per slot. Unknown item ids are skipped with
one log line per table. The Gilded Crimson Helm is one weighted Paladin outfit (the old fifty-fifty roll is gone).

| Mob | Host (50) | Armor Series (50) |
|---|---|---|
| Paladin | gilded helm + plate chest + robe legs + boots 25; praetor 25 | paladin helm + knight chest/legs 20; knight 15; praetor 15 |
| Archer | cleric robes 50 | crossbowman 50 |
| Ranger | ranger set 50 | ranger 25; madcap 25 |
| Cultist (default table, no concrete mob uses it yet) | cleric 25, knight plate 25 | robes 25, knight 25 |

Armor Series sets without boots leave the feet slot bare. Skins: the Archer now uses the host cultist skin by reference
(`thaumaturge:textures/entity/cultist.png`, like the Ranger); the Thaumcraft 4 edit `crimson_archer.png` is deleted. The
Paladin keeps its own original WTFPL skin (not named in the brief: say if it should go too). Overlays: the Archer's visor and
the Ranger's spikes and cuffs are removed (they clashed with worn helmets and shoulders); the Archer's quiver stays.
Also (asset cleanup follow-up): the Nether Membrane is the vanilla phantom membrane tinted 0xC8405A (`TCClient.itemColors`),
its model written by `gen_art_redraw.py`; the redrawn PNG is deleted.

Tests: `CrimsonOutfitTests` (tables resolve, 50/50 split, 40 spawns per mob each a whole table outfit with both sources seen,
host cultists and Pontifex untouched); `Phase5aMobTests` armour asserts now defer to it. Harness: `scenes/crimson_outfits.json`
(`co_paladin`, `co_archer`, `co_ranger`, `co_ranger_series`, `co_nether_membrane`): Armor Series gear draws on our mobs through
GeckoLib, both sources show on the host skin.

### Needs in-game testing

QA chapter `qa_concilium` (spec `tools/qa-quests/specs/concilium.json`).

## U-1: the Overanimated and its Alive Limbs (0.22.0)

Ported 1:1 from `mobs.Overanimated` and `mobs.ThaumGib`, decision U1 A (gated on Thaumic Horizons).

- **Overanimated** (`entity/mob/Overanimated`): follow 32, speed 0.5, health 20, damage 5; goals and targets as the original (player with
  sight, Thaumaturge and cultist without; head snaps onto the target); gargle_many every 65 ticks. Dies in one tick into six Alive Limbs and a
  blood burst (`BloodBurstPayload`, `client/BloodBurst`: 50 slime-ball drops), drops nothing, no experience. Natural spawn: biome modifier
  `overanimated` (weight 5, 1-2, every biome but the Causal Bouillon) with `mod_loaded thaumichorizons`. Egg 0x00FFFF / 0x00008B.
- **Alive Limb** (`entity/mob/AliveLimb`, `client/mob/AliveLimbRenderer`): types 0..5, attribute 0.85, damage 3. Runs the original's legacy
  1.7.10 behaviour (ThaumGib never enabled the task AI): targets the nearest visible player within 16 blocks or whoever hurt it, melee only
  within 2 blocks with a 20-tick cooldown, the 2-6 block lunge, no leap, no Thaumaturge or cultist targets; chase and wander modifier 0.343
  (`AliveLimb.LEGACY_SPEED`, arithmetic in the notes). Drops one meat chunk (40/30/30) of `nextInt(2)` plus exactly the Looting level (`thaumicconcilium:exact_enchant_bonus`).
- **Bestiary**: hidden entry `thaumicconcilium:overanimated` (child of `fallen`, conditioned on Horizons, opened by scanning an Overanimated);
  its page is the original's text and picture. Scanning one also opens `fallen`.
- Mapping: AI speeds 0.6 map straight onto `MeleeAttackGoal`/stroll (as Quicksilver Elemental); both entity types and the egg are always
  registered (as the Golem Bydlo), only the spawn and the research are gated.
- Executive calls: the death event, message and kill credit still happen (1.21); the body is removed in `die` instead of lying through 20 ticks.
- **Brethren Moon**: with Horizons the terminus meteor shower (`aura/MeteorShowerEffect`) picks uniformly between the stone shower and
  five persistent Overanimated dropped at the build limit around the block (original `spawnBrethrenMoon`); without Horizons, stone shower only.

Needs in-game testing: the burst (limbs fly out, blood, no drops from the body), limb hunting and lunge, meat drops with a Looting sword, the
natural spawn in a Horizons pack, the bestiary page after scanning one.

## U-2: the Red-Powered Mind and the Seeing Eye (0.23.0)

Decision U2 A (our own eye item, in Concilium); U2a A and U2c A confirmed, U2b answered B (the eye binds to any block).

- **Block** `red_powered_mind` (`block/RedPoweredMind*`): hardness 0.7, resistance 1.0, light 7, original bounds, no occlusion, emits nothing, drops itself.
  Stores `getBestNeighborSignal` (0 to 15) in the tile (`Power`, synced in the update tag) on every neighbour change; **no server ticker**
  (one scheduled tick after placing reads the first value: the tile does not exist yet inside `onPlace`). Client ticker: the brain eases towards the
  nearest player within 6 blocks (0.04), else drifts 0.01 rad per tick. Drawn by `client/RedPoweredMindRenderer` with `RedPoweredMindModel`, the original's
  four boxes (128 x 64) and texture; the item is a builtin/entity BEWLR (the original's inventory pass); the creature shows the cord.
- **Record** (`world/MindRecord`, U2c A): per-dimension saved data, position to power, written on place, change and removal; `MindRecord.power(server, dim, pos)`
  is one map lookup, -1 when no mind, never loads a chunk.
- **Creature infusion** `creature_infusion/red_powered_mind`: Mad Thaumaturge -> `red_powered_mind` entity, the original's 12 components in order
  (3 Liquid Death buckets, repeater, 6 redstone blocks, void seed, comparator), vitreus 64, cognitio 64, sensus 32, machina 32, instability 4 (display 2),
  gated on the research as the other Bydlo-chain recipes. The entity (`entity/mob/RedPoweredMind`, 1 x 1, no AI) becomes the block on its first tick.
- **Research** `red_powered_mind` (9, 4), complexity 3, hidden, warp 5; parents `brain_littering`, `thaumaturge:liquid_death`, hidden `thaumaturge:base_eldritch`
  (stands in for ELDRITCHMINOR); original name, subtitle and both pages; the third paragraph and the crucible page are the port's (the eye).
- **Seeing Eye** `seeing_eye` (`item/SeeingEye`, stack 1): crucible, spider eye + vitreus 2 + sensus 4 (U2a A, listed on the research page). Right-click any block
  binds it (component `seeing_eye_link`: dimension and position); U2b B, as Automagy: a monitor bound to a non-mind reads -1 and draws four dark glyphs, as does its Lithograph HUD slot. Tooltip "Linked to X Y Z (dimension)". A lone eye in the
  crafting grid gives a fresh unbound one. Icon: the vanilla spider eye with a cold blue tint (final, must read apart from the vanilla eye) (model `item/seeing_eye.json` only).
- **Astral Monitor** takes a bound eye in its slot (the `monitor_wand` component holds either); the held monitor gets the mind's power in `monitor_stats`
  (`brains`) within the 10-tick beat, only on change, removed when the mind is gone; first person draws the original's four glyphs (bit 3 first, original
  placement and light flicker). **Lithographer** accepts a monitor with a bound eye and writes `mind:<dimension>;x;y;z`; the party payload carries `brains`
  (-1 for player slots) and the HUD draws four glyphs per mind slot at the original's positions with the slight blink turn.
- Lane calls: the creature drops the block item where its cell is not air (the original lost the craft); the eye is read at any distance and dimension (U2c A);
  `PartyStats` gained a fifth field `brains` instead of a second array; `PartyUpdates.step` and `updateMonitor` are public for the tests; `/thaumicconcilium qa lithograph_mind <pos>`.

Needs in-game testing: the vat makes the mind (the creature appears on release and becomes the block), the brain turning and its look, power 0 to 15 from redstone,
binding and clearing the eye, the monitor's glyphs at two powers, the Lithograph HUD slot, the eye icon.

## U-3: the Dope Squid (0.25.0)

Decision U5 A (port 1:1 in Concilium, gated on Thaumic Bases and Thaumic Horizons). Facts `docs/design/concilium-unscheduled-facts.md` section 3; notes `docs/agents/retro/concilium-u3-notes.md`.

- **Gating**: the entity class, its registration (`BasesEntities`), the attributes and the renderer hook (`BasesClientHooks.registerRenderers`) live in `integration/thaumicbases/`
  and are reached through `ThaumicBasesCompat` / `ThaumicBasesClientCompat`; `TCEntities.DOPE_SQUID` and `TCItems.DOPE_SQUID_SPAWN_EGG` are null without Bases. The vat recipe, the display recipe,
  the research entry and the scan-aspect data-map value are conditioned on `thaumicbases` (all but the data map also on `thaumichorizons`). Generator `tools/gen_u3_data.py`, lang `tools/gen_u3_c1.py`.
- **Entity** `thaumicconcilium:dope_squid` (`DopeSquid extends TamableAnimal`): 0.95 x 0.95, 30 health, creature, silent, volume 0.4, no fall damage, not breedable, only the sit goal; own movement
  (`travel` = `move(SELF, motion)`); the squid swim pulse, the 400-tick fizz (server) and ten smoke puffs (client), owner steering at 0.1 scaled by the swim pulse, the teleport beyond 15 blocks and
  the sitting sink, all as the original. Every 400 ticks an owner (a player in the same level) with 10 or more temporary warp smokes the flavour through `TobaccoApi.smoke(owner, flavour, false)` and
  loses 10 temporary warp (also with no flavour, 1:1). Flavour = the powder stack, saved as `Tobacco`.
- **Interaction**: owner + powder sets the flavour; owner + anything else toggles sitting (pose bit directly, as the original's `setSitting`); tobacco leaves tame a wild squid (sits, hearts) or heal an
  owned one by 5, one leaf used unless creative; an owner feeding leaves also toggles sitting (1:1).
- **Renderer** `client/mob/DopeSquidRenderer`: vanilla `SquidModel` (`ModelLayers.SQUID`), the original skin, shadow 0.5, `rotateCorpse` = translate 0.5, 180 - yaw, pitch, squid yaw, translate -1.2; reads the pulse fields through `entity/mob/SquidPose`.
- **Vat recipe** `creature_infusion/dope_squid` (squid to dope squid; air crystal, eldritch, angry, saturating, wisdom, fire crystal, miner's, relaxing, tainted, wispy powders; herba 64, praecantatio 64, humanus 32,
  volatus 64; instability 4; research gate) and `infusion/display_dope_squid` (result: the egg). **Research** `dope_squid` (11, -2), complexity 2, hidden, warp 1, parent `thaumic_horizons`, hidden
  parents the infusion vat and Bases' eight flavour entries; original name, subtitle and text. Spawn egg 0x00FFFF / 0x00008B. Loot `entities/dope_squid` (ink sac).
- Lane calls: the aspect fallback and shards map to essentia crystals of aer/ignis; scan aspects 10 each (x2.5 as U-1); loot is uniform 1-3 plus Looting levels (the original's range widened by Looting instead); no water physics port.

Needs in-game testing: the vat makes the squid, taming and the hearts, flavour by powder, the 20 s fizz and puffs, Strength II for 10 warp, following and the 15-block snap, sitting and sinking, the look beside a vanilla squid.

## The Vessel and the Verdant Capital parked (0.26.0, launch sweep)

Phases 5c, 5d and 5d+ leave Concilium for launch and wait at the local tag `park/vessel-0.25.0` (module commit `06194ac`) to come back
as their own mod with the ecology work. Decisions: `../../docs/design/concilium-park-decisions.md` (P1 tag + removal commit, P2a
the pearl route for the mote, P3 keep `RiftSweepMixin`). What changed in Concilium:

| Piece | State |
|---|---|
| Vessel, Verdant Capital, grove, pond, Sable/Heartstone/Dynamic Trees compat | removed (73 Java files, their data, generators, assets, sounds, lexicon entry); `dynamictrees` and `heartstone` leave `neoforge.mods.toml` |
| Lesser hex | back to 6a: a tamed rift is held at size 25 and eats no blocks (`RiftSweepMixin` kept); no feeding, strain, cracks, growth or break |
| Primordial Mote | arcane recipe: Primordial Pearl (any wear, comes back one step more worn) -> 3 motes, perditio 25, on the Flesh Crucible page; the Flesh Crucible is craftable |
| Tests | the 22 Phase 5c/5d classes and `CapitalAccess` removed; `Phase5bCrucibleTests` covers the pearl route |

### Needs in-game testing
The pearl route and the Flesh Crucible craft (QA chapter `qa_concilium`, check `flesh_crucible`).

## Launch audit fixes (0.26.1, launch sweep)

From `../../docs/audits/launch-audit/concilium.md`. The Vis Conductor's binding and the Ethereal Manipulator's distance are
dropped on logout and cleared on server stop (B1, A1). The Pontifex toggle (10 ticks) and Shard Mill select (2 ticks) are
throttled per player by an unsaved attachment (A2). The toml licence is the SPDX id `MIT` (C4). `PERMISSIONS.md` now says
no Thaumaturge file is bundled (C3). The op `qa` commands stay (A3; the QA book uses them). Bug fixes only: no QA check.

## Oculifelis audit fixes (0.26.4)

From `../../docs/audits/oculifelis-comparison.md`. **Spotlight reach is 50 again** (original `SpotlightFoci.java:124-128`).
It was 24 because the host beam clamps its `range` setting to 8-24 (`SpellPartBootstrap.java:128`). The focus now uses
a hidden part, `thaumicconcilium:spotlight_beam`, on the host's `thaumaturge:ray` delivery with `range` 50 and no
setting. Tests: `PhaseAuditSpotlightTests` (batch `concilium_audit_spotlight`). Scope: the Samurai is to be ported 1:1
later (user); the Eldritch Trap is not ported (never registered in the original). Burlak was already recorded. Client
classes on the server path (`PontifexHammer:88`, `EnslavePayload`, `BloodBurstPayload`) are all safe; details in the lane file.

## Remaining phases (planned)

Dependencies mirror the original's (`required-after: Thaumcraft, ForbiddenMagic, ThaumicTinkerer`):
Thaumaturge, **Thaumaturge Tinker** (replaces our planned Tinkerer module) and a **Forbidden Magic** mod built from
Forbidden Magic Reforged (MIT) with a new Thaumaturge host adapter, which now holds the sin aspects in its
`forbiddenmagic` namespace.

| Phase | Content |
|---|---|
| FM | ✅ (0.2.1) Forbidden Magic (Thaumaturge) built; sin aspects moved; shard stand-ins swapped for real shards |
| 3 | ✅ (0.3.0) Gear, warp baubles, bottles, shard mills. 3b: casting bracelets |
| 4 | ✅ (0.5.0) Thaumaturges, Mad Thaumaturges, Nether Explorer, Withered Botanist, hint notes, Nether Membrane |
| 5 | ✅ 5a, 5b done (0.9.0, 0.10.0): Crimson forces, flesh and Peeler. 5c, 5d (The Vessel, the Capital, the grove) parked in 0.26.0 at tag `park/vessel-0.25.0` |
| 6 | ✅ 6a, 6b, 6c done (0.6.0, 0.7.0, 0.8.0): Brightest One, Gem of Rifts, Causal Bouillon dimension |
| 7 | ✅ (0.14.0) Valet seal and Vengeful Golem. The Assistant core and Golem Bydlo moved to after the Horizons port; Burlak not ported |
| 8 | Thaumic Horizons is now its own LGPL mod, ported whole; Gadomancy its own LGPL mod, with the aura cores moving there; then the Assistant core, Golem Bydlo and the Protobody with Solid Void (8-4, 0.17.0), Thaumic Bases picks |
| 10 | ✅ (0.21.0) Just Another Witchery Remake and Neo Vitae hooks: Nether pair, Burned Witch, Crimson Spells, Burning Site, Earmuffs, Blood Bracelet, Drainage Syringe |

Phase 9 (a Tinkerer KAMI module) is dropped: Thaumaturge Tinker already ports KAMI.

- Wisp essence (0.15.2): Taint Animation, Ring of Blustering Light, Thaumdrum and Ethereal Manipulator infusions (the original wisp-essence recipes) take Thaumic Horizons wisp essence when it is loaded (`<id>`), else the crystal stand-in (`<id>_no_horizons`); `tools/gen_wisp_variants.py`, research pages list both. Wrath Attraction keeps its blank-focus catalyst. Protobody not built.

## Release prep (0.17.1)

Dependency minimums set to the tested set: NeoForge 21.1.265, Thaumaturge [1.1.0,1.2), Curios 9.5.1, Forbidden Magic 0.2.0 (corpus), Thaumic Horizons 0.11.1. No content change. First public beta release.

## Aura cores move to Gadomancy (0.18.0, G1-1)

The Aura Core item, entity, `core_type` component, wand event, textures, models, infusion, six washes, research entry and item aspects moved to the new `gadomancy` mod under the ids `gadomancy:aura_core`, `gadomancy:core_type` and the item property `gadomancy:blank`. Concilium now **requires** `gadomancy` [0.1.0,) (after both); its jar sits in `libs/` for the compile path only.

- Rift Gem and Terra-cast Gem infusions use `gadomancy:aura_core` (entropy and earth) as the catalyst; the research parents of `rift_gem`, `terra_cast_gem`, `valet_seal` and `assistant_seal` are `gadomancy:aura_core` (cross-tab). Their stage text is unchanged.
- `data/gadomancy/tags/item/no_core_attunement.json` lists the casting bracelets, so they still do not start an attunement (the old `AuraCores` excluded `CastingBracelet` by class).
- No migration (pre-launch policy): old worlds lose their `thaumicconcilium:aura_core` items and entities and the old research key.
- The LGPL exception is gone from the README: Concilium is MIT only (the WTFPL material is still credited).
- Tests: the core tests moved to `GadomancyCoreTests` in the pack test.

## Thaumaturge 1.1.1 fixes (0.18.1)

Three things the 1.1.1 host update broke (`docs/thaumaturge-api.md` in the workspace, "Changes in 1.1.1"). Minimum host is
now **1.1.1** (`[1.1.1,1.2)`); compiles against it.

- **Grove repaint:** the Ethereal Bloom now restores biomes through `restoreProtectedBiomeSamples`; `TaintRestoreMixin`
  hooks it as well as `restoreColumn`, so a cleansed grove column goes back to grove (it became the worldgen biome).
- **Bracelet beams:** ending a channel held with the cast key (release or cancel) sends the host's beam stop, as a wand
  does when let go.
- **Partial vis:** the host's `addVis` now takes whole vis only. The Ring of Blustering Light and the warp bracelet rod use
  `addRealVis` (100 centivis), and the ring finds wands with any room, so the last partial vis fills again.
- Tests: `Host111Tests` (batch `conc_host111`, 3 tests; all three failed on 0.18.0 for these reasons). Full pack test
  2026-11-27: 615 of 615 pass on the second run; the first had three unrelated random or timing failures (grove finale
  driver, tier 1 taint spread, nightmare plane shift) that passed on rerun. Deployed to the pack 2026-11-27 (0.18.0
  archived); the installed jars also pass a load check with these three tests and the golem batch.

Needs in-game testing: a Bloom clearing taint inside the grove; the ring and the Eldritch Bracelet filling a nearly full
wand; a channelled focus on the cast key as **another player** sees it (beam ends on release). Not fixed, from source
reading: Thaumaturge 1.1.1's client stops a channel beam at once for the caster when no item is in use
(`BeamInstance.tick`), so the caster's own view of a keyed channel may flicker.

## Phase 10: Witchery and Blood Magic hooks on Just Another Witchery Remake and Neo Vitae (0.21.0, closed 2026-11-27)

Decisions `docs/design/phase10-decisions.md` (workspace; S1, Q6, R1-R12 answered); every change from the original in
`docs/design/concilium-fidelity-review.md`, "Phase 10". Builder notes `docs/agents/retro/phase10-*-notes.md`.

- **10-1b:** Chort and Sloppy Alchemist renderers (seated Chort, all-fours alchemist when ridden); hidden research entry `sloppy_alchemist`.
- **10-2:** the Burned Witch (`entity/mob/BurnedWitch`, Nether, flies and orbits, throws the remake's Brew of Webs / Wasting, Sun Grenade
  at vampires, wolfsbane at werewolves; immune to brews by impact stamp; the remake's broom); hidden entry `burned_witch`.
- **10-3:** six Crimson Spells in the remake's symbology registry (`compat/witchery/CrimsonSpells`), learned from research
  `crimson_spells` (the Pontifex's 40% note); cost 600, the long anti-undead stroke 1200 at level 2 through the optional client mixin
  `SymbologyGridWidenMixin`.
- **10-4:** the Burning Site village piece (`world/BurningSiteElement`, `compat/witchery/BurningSites`) in all five village types, one per
  village, a guard `witchery:hunter` with the original's target rule (`compat/witchery/SiteHunter`), our own Stockade and Burning Stake
  blocks (`compat/witchery/SiteBlocks`, a deliberate redesign).
- **10-5:** Earmuffs (in `muffles_bells`); Blood Bracelet (`BraceletKind.BLOOD`, refills while worn on Neo Vitae); Drainage Syringe
  (only with Horizons, Botania and Neo Vitae; held rendering `client/DrainageSyringe{FirstPerson,Renderer}`); party HUD and Astral Monitor
  blood from Neo Vitae (`BloodCeiling`). Fix: `/summon` of a Sloppy Alchemist failed on a duplicate Chort UUID (0.20.0).
- **Close (0.21.0):** review fix: a fresh syringe writes its state on first use, so its cap shows from then on (as the original).
  Full pack test 2026-11-27: without the remake 745/745; with it see the lane file. QA checks added: `burned_witch`, `crimson_spells`.
- **0.21.1:** the Burned Witch's Looting bonus is exact at every level (user, 2026-11-27): loot function `thaumicconcilium:uniform_enchant_bonus` (`registry/TCLootFunctions`) adds `nextInt(L + 1)` per stack as the original; test `loot_looting_bonus_as_the_original`.
- **0.21.2 (deviation change, user 2026-11-27):** the Verdant Capital infusion's tempestas is `thaumadditions:ventus` 28 (was `potentia` 28,
  picked when no weather aspect was thought to exist). Without Thaumic Additions a second recipe, `infusion/verdant_capital_no_thaumadditions`,
  asks `potentia` 42 (add-on fallback rule, x1.5 rounded up). Research 5 lists both ids. Generator `tools/gen_phase5d_data.py`; test
  `capital_infusion_recipe_is_loaded` checks that exactly one variant loads and both carry the right aspect.

Needs in-game testing: the QA chapter `qa_concilium` (`requires: witchery` / `neovitae` checks): a real village with a Burning Site, a
real cast and the long stroke on the remake's draw screen, a brew hit on the witch, the syringe on a player, the syringe's sway.

## Phase 10-1: the Chort, the Sloppy Alchemist and the imp pact (0.20.0)

Only with Just Another Witchery Remake (`witchery`): their own registers (`compat/witchery/NetherPair`) go on the mod bus only when it is loaded; data files carry `mod_loaded witchery`. The Sloppy Alchemist (Nether monster, weight and biome blacklist in the config) spawns with a Chort on his back that spits three globs every 40 ticks; while ridden he evades and rams. Killing the Chort frees him: right-click for 1-3 demon's blood or bottles of blood. Right-clicking a Witchery imp starts a pact (`witchery.impPactTime`, 72000 ticks) during which neither mob targets you. Placeholder renderers until 10-1b. Needs in-game testing: the pair in the Nether, the ram and its knockback, the freed reward, the pact line, an imp's soul trading still opening. Notes: `docs/agents/retro/phase10-1-notes.md`.

## Phase 10-0: off Enchanted: Witchcraft (0.19.2)

The pack replaced Enchanted: Witchcraft with Just Another Witchery Remake (`witchery`). Concilium no longer references Enchanted:
the Crimson Dagger's hits and Bleed use `neovitae:sacrifice` damage when Neo Vitae is loaded (PROVISIONAL(R7)), magic otherwise;
the Vengeful Golem's bell is muffled by head items in the tag `thaumicconcilium:muffles_bells`, empty for now (PROVISIONAL(R6));
the Crimson Pontifex's spells note stays off until the spells exist (`CRIMSON_SPELLS_BUILT`, phase 10 R4). The `enchanted`
optional dependency is gone from `neoforge.mods.toml`. Needs in-game testing: a dagger kill with a blood orb in the offhand.

## Phase 8-5: the seven sin pylon effects (0.19.0)

Gadomancy's Aura Pylon (0.4.0) runs an effect per burning aspect; we register our own effect types in its open registry (`registry/TCAuraEffects`, one record per effect in `aura/`) and bind them in `data/gadomancy/data_maps/thaumaturge/aspect/aura_effect.json` (generator `tools/gen_phase8_sin_auras.py`). Original: `GadomancyIntegration.java:56-198`.

| Aspect | Type | Every / range |
|---|---|---|
| infernum | `smelt_items` (dropped items with a furnace recipe, same count) | 5 / 8 |
| luxuria | `reset_breeding` (inactive when Forbidden Magic's no_lust is set) | 40 / 8 |
| gula | `feed_players` | 20 / 8 |
| ira | `provoke` | 80 / 8 |
| invidia | `disarm` (not players) | 80 / 8 |
| desidia | `prolong_effects` (+20 ticks; infinite effects skipped) | 4 / 8 |
| superbia | `repel` | 8 / 32 |
| (none) | `meteor_shower`: registered, unbound (user decision g1-design 6) | 600 / 32 |

Each sin has a hidden research entry (`gadomancy:aura/<ns>/<aspect>`) that a pylon unlocks. Superbia keeps the original's world-coordinate vector (`RepelEffect.FAITHFUL_VECTOR = true`, user decision S1, 2026-11-27): the push points toward the world origin, as the original's code does. The meteor orb is a vanilla fireball (a server-side subclass flying like TC4's explosive orb), no new entity.

Needs in-game testing: each sin's effect at a real pylon; the superbia push; a meteor shower on a bound test aspect (explosion strength 20, fire follows mobGriefing). Notes: `docs/agents/retro/phase8-5-notes.md` (workspace root).

## B2: the bracelets move onto Thaumic Bases (0.24.0)

The casting-bracelet system (item class, cast key, radial, HUD, arm layer, first-person band, payloads, Curios slot) now lives in Thaumic Bases' API (`dev.movingcastle.thaumicbases.api.bracelet`). Thaumic Bases is an **optional** dependency (`[0.2.0,)`); without it Concilium loads with no bracelets.

- **Removed (now Bases'):** `item/CastingBracelet`, `item/BraceletKind`, `spell/BraceletCasting`, `registry/TCWandParts`, `client/Bracelet*`, `network/Bracelet*Payload`, the iron, thaumium and void bracelets (items, recipes, `void_bracelet` research, models, textures), the Curios entity file, the arm pose enum extension and the lang keys for the cast key, tooltips and no-focus message. Thaumic Bases ships `thaumicbases:{iron,thaumium,void}_bracelet`.
- **Kept, on the API:** the seven kinds (livingwood, dreamwood, terrasteel with Botania; infernal, tainted, eldritch; blood with Neo Vitae) with ids, numbers, caps, bands, rims, rarity, glow and the terrasteel volley unchanged, built in `integration/thaumicbases/TCBracelets` with `BraceletApi.register`; each rod's recharge is the old one passed to `.recharge(...)`. Moved to `integration/thaumicbases/`: `BotaniaBracelets`, `NeoVitaeBracelets`.
- **Hooks (`integration/thaumicbases/BasesHooks`):** the drum stance (`BraceletStance`: applies / allow = `DrumCastable` / run = `DrumStance.run`), the guard stance (`BraceletCastGate`: `ShieldFoci`, message `bracelet_shield_busy`), and the `BraceletChannelEndedEvent` subscriber calling `ChannelEvents.channelEnded`. Kept lang: `bracelet_drum_undirected`, `bracelet_shield_busy`.
- **Facade:** classes loaded without Bases reach it only through `integration/ThaumicBasesCompat` (a static `BASES` flag; `isBracelet`, `volleyToken`, `casting`, `cancel`; the no-Bases answer is false / null / empty / no-op) and `client/ThaumicBasesClientCompat` (`drawBand`). Guard classes are never loaded without Bases.
- **Data without Bases:** every bracelet recipe and research entry, `riposte_focus` and `aegis_focus` carry `neoforge:mod_loaded thaumicbases`; the curios and `gadomancy:no_core_attunement` tag entries are `required: false`. `casting_bracelets` is still Concilium's (hidden parent `~thaumicbases:iron_bracelet`, no recipes); `eldritch_bracelet` has the hidden parent `~thaumicbases:void_bracelet` and the visible parent `casting_bracelets`.
- **Tests:** `BraceletTests` (batch `bracelet_`) keeps parts for the seven, the casting, drum, volley and Botania tests on `BraceletApi`; `ShieldFociTests` (batch `shield_`), `Host111Tests`, `Phase10BloodTests` use the `thaumicbases:` items. Notes: `docs/agents/retro/concilium-b2-notes.md`. Deploy: remove the old 0.23.0 jar and install Thaumic Bases 0.2.0 with it (two cast keys otherwise).

Needs in-game testing: nothing new beyond the bracelets QA checks (they now use Bases' items).

## 0.26.3: QA commands gated (2026-11-28, launch audit concilium-A3)

- `/thaumicconcilium qa ...` is registered only with `developer.qaCommands = true` (common config, default off) or on a GameTest server (`TCCommands.qaEnabled`). Otherwise `qa ...` parses to a stub that refuses with a message. Tests: `PhaseA3QaGateTests` (batch `concilium_a3_qagate`). For the QA sweep the lane sets `developer.qaCommands = true` in the live pack's `config/thaumicconcilium-common.toml` as part of the 0.26.3 deploy; the pack export for launch must set it back to false (or drop the line).

## Audio pass (2026-11-28)

- Flesh Crucible: bubbling (`melted`, original numbers) on `animateTick` while it holds flesh (the amount is already synced by its update tag).
- Crimson Pontifex opening a Lesser Crimson Portal, and a portal releasing a cultist or the Pontifex: Thaumaturge's `wandfail`.
- Interdimensional rifts: Thaumaturge's `evilportal` ambient at age 1 and every 300 ticks (host tick is cancelled for them; the numbers are the host's and the original's).
- Crimson Ranger shot and Positive Burst: Thaumaturge's `ice` (0.3 volume, as the original); Gem of Rifts and Terra-cast Gem: `zap`.
- Red Powered Mind block: Thaumaturge's `GORE` sound type; Destabilized Crystal: `CRYSTAL`.
- Thaumaturge's fire loop stays the vanilla fire-charge sound (the host has none). The polished infusion screen's page sound does not apply (no such screen; the requirement is book text).
- Removed the never-played events `pull`, `speech`, `uagh` (events, files, subtitles). QA check: `concilium_sounds`.

## Research background (bug fix)

- Bug: the Thaumonomicon tab background of our category tiled several copies of the image as the map was panned or zoomed.
- Cause: the host draws the legacy background as a repeating tile; TC4 draws one copy and clamps the view.
- Fix (as the original): one copy at 2 units per texel, the view a window whose start follows the clamped map position (first our own mixin, since 0.32.1 Castle Lib's).
- Tests: `ConciliumResearchBackdropTests` (batch `concilium_research_bg`): `research_background_registered_with_castlelib`, `concilium_category_background_is_ours`.
- 0.32.1: moved onto Castle Lib (`castlelib` [0.2.0,)). The own mixin `ConciliumResearchBackgroundMixin` and `client/ResearchBackdrop` are gone (so are their host watch items `renderBackgroundLayers`, `blitLegacyBackground`); Castle Lib draws the one copy from `assets/thaumicconcilium/castlelib/research_backgrounds.json`. No behaviour change.
- 0.32.1: research id `thaumicconcilium:quicksilver_crucible` renamed to `thaumicconcilium:quicksilver_reactor` (entry, lang keys, Flesh Crucible parent, `QuicksilverElemental.RESEARCH`); no save migration.
- 0.32.2: research text brought up to the built mechanics (user's standing rule): `bash_focus.stage_1` (level dash that works in mid-air, cone from the middle of the dash, 1.5 s shield drop, cancelled lunge, fall rule, Sable shove and Sable Trees felling), `aegis_focus.stage_1` (meter = Duration, 5 s hold then half-pace refill, lifetime six times Duration, recast renews the span, nearest caster who can pay), `spell.*.bash.desc`, `spell.*.aegis.desc`. The shield foci entries (`riposte_focus`, `aegis_focus`, `bash_focus`, both stages), the guard stance page and the shared bracelet how-to (`casting_bracelets.stage_1`, `eldritch_bracelet.stage_1`) rewritten from the first person into the original author's second-person narrator (user's style rule). Text only.
- 0.33.8 (look, lq-3): the drum in third person. One two-handed arm pose (`client/DrumPose`, math in `client/DrumBeat`): the drum held on one forearm, and while played the free hand drops on the skin on the 8-tick beat (contact tick 2, even and odd beats differ), the holding arm gives a little, the head nods 3 degrees. The Thaumaturge mobs (`ThaumaturgeRenderer`) drum too when they hold one. Numbers and the drum's third-person display transform are PROVISIONAL (computed, not seen; harness tuning pending). Built, not deployed.
- 0.34.0 (casting mobs C1, needs Castle Lib 0.4.0+): mobs can guard with a focus shield and riposte. The Riposte
  arming, release and look sync work for any living entity. A mob pays its riposte from its Castle Lib casting budget at
  release; if it cannot pay, the block still counts but nothing is released. Every block a mob's focus shield lands fires
  `thaumicconcilium:block_landed`, the riposte chain's trigger. There are three Castle Lib move types,
  `thaumicconcilium:guard`, `riposte` and `drum` (in `integration/castlelib/`). The Aegis cost of the guard move is 0
  until an Aegis preset exists (PROVISIONAL c1-aegis-cost). Player shield foci are unchanged. Pack test batch
  `concilium_c1` (MobGuardTests). No mob uses these moves yet; that is C2. Built, not deployed.
- 0.33.10 (look lq-3 r7): the drum is held higher, at the stomach, and lies across the body. The striking fist lands
  on its inner skin and stays at least 4 px above the belt through the whole stroke. Mobs use the same pose, with no
  offsets. The real-world pose lint passes. Built, not deployed.
- 0.33.9 (look lq-3 r6, shield audio): the drum stroke starts just above the skin (HOVER -56/-52/4, a 14 degree stroke) and the fist lands on the skin (HIT xRot -46/-48; the real-world pose lint reads every rule MATCHES except the two elbow rules it cannot check); mobs get their own offset (`DrumBeat.MOB`: strike turned 20 degrees further in, drum 10 degrees toward it). Shield foci sound for every event, played on the client by the same look message that draws it (`client/ShieldSounds`): guard raised (vanilla iron equip, server), Riposte armed (runic shield charge) and released (runic shield effect plus sweep), Aegis on (runic shield charge, low) and its block flash (runic shield effect), the Aura Aegis cover (beacon power-up, high) and an ally's ward taking a hit (shield block plus a faint runic ring), Bash start (runic shield effect plus wind), each shove (knockback), the cone (mace ground smash), a refused Bash (wand fail). The server no longer plays the old Riposte, Aegis cover and Bash sounds. Timing checked in the background harness (kept/conc_sf_audio_r1): every sound within four frames of its event at 60 fps. Built, not deployed.
- 0.33.6 (bug fix): Concilium no longer switches off mipmapping for the block atlas. The Astral Monitor's 54x9 gem strips sat in textures/item, so they were stitched into the atlas and capped every block's mip levels at 0, pack-wide (client log: "limits mip level from 4 to 0"). The renderer binds them directly, so they moved to textures/misc. The shard mill textures (16x28) and the hex caps (140x120) would still cap it at 2: the generators now write them scaled up by whole texels (64x112, 560x480; genlib.write_atlas_png), which looks the same. Built, not deployed.
- 0.33.5 (bug fix): the Causal Bouillon spawns nothing again. Its biome is in no biome tag, so other mods' spawn rules for every biome reached it (in the pack: Alex's Mobs' farseer, Aquaculture's fish); a REMOVE-phase biome modifier (world/NoSpawns, bouillon_no_spawns.json) clears its spawners after all mods have added theirs. 0.33.4 is the P6 demo build on branch p6-offhand-gate. Built, not deployed.
- 0.33.3 (bug fix): Reflection's refund now gives back exactly its own share of what the spell cost. The share was taken from part vis alone, which leaves out the complexity price (most of Reflection's cost) and other parts' settings, so a spell carrying Reflection refunded too little. Each part is now priced as Thaumaturge prices it. Built, not deployed.
- 0.33.2 (bug fix): Concilium boots without Botania again. The Withered Botanist's scan entry moved to its own file behind `mod_loaded botania` (same scan key), and its entity-aspect entry got the same condition; before, a server without Botania stopped at datapack load (`thaumaturge:scan`, `withered_botanist`). Affected every version since 0.5.0.
- 0.33.1: one Concilium channel at a time across both hands (U-3 DC-C4): while the wand or the cast key holds Spotlight, Warp Extraction, Vis Conductor, Reflection or the Ethereal Manipulator open, the other cannot start one of them (refused with a message, nothing spent; a dual graft is one channel and is allowed). Warp Extraction's throw ends only its own channel. Tests `concilium_dual_channel`.
- 0.33.0: dual casting with Thaumic Bases 0.15.0+ (now the minimum optional Bases): the bracelet's cast key has its own cooldown (Bash's recast and a bracelet Spotlight's overheat count there; a held caster's overheat stays on the host's); a shield focus cannot be the tone of a graft. Known until 0.33.1 (fixed there): two of Concilium's channels (one per hand) shared per-player state. Tests `concilium_dual_casting`.
- 0.32.5: two port bugs fixed to the original (user): the Vis Condenser waits 40 ticks after a side shot and fires one side at a time (east, west, south, north; red dust while it waits; the signal from below is not delayed); the Concentrated Warp Charge spares the Crimson Pontifex (no harm, no warp cost). Warp Extraction text corrected (the caster loses the temporary warp). Tests `concilium_bugfix_condenser_pontifex`.
- 0.32.4: research text style pass: second-person narrator, American spelling, numbers in words, world words for hotbar and cooldown in 32 entries; six stale facts fixed (Crimson Spells' sixth stroke, Astral Monitor blood, levitator cap of eight, Vis Condenser side bolt, lesser hex never summons, warp extraction per creature). Text only.
- 0.32.3: five text conflicts from the deviation sweep fixed (user): `flesh_crucible.stage_1` (a Mad Thaumaturge adds two, up to sixty-four, and the basin stays a Flesh Crucible; burns a little every half second), `crimson_initiation.stage_0` (two tallow; Crimson Blood falls when the dagger or its bleed kills a cultist), `tooltip.crimson_dagger` (self-cut with Neo Vitae), `red_powered_mind.stage_1` (Seeing Eye, in the original page and our note; `gen_u2_c1.py`). Text only.

## Port finish S3 (0.29.0): arcs, bursts, book pages

- Arcs: `ArcFxPayload` (from, to, colour, height, life), `client/ArcFx`, `fx/ArcPath`; senders in `VisConductorEffect`, `VisCondenserBlock`, `PolishmentGate`, `rift/Hexes`.
- Bursts: `TaintBurstPayload` + `client/TaintBurst` (sent by `spell/Taint`); the host burst at `MaterialPeeler.summonBurst`.
- Vis Conductor at a Material Peeler (A5): branch in `VisConductorEffect`.
- Book: `mixin/ConciliumRecipePageMixin` (client), `client/BookRecipePages`, `client/BookPageLayout`, art by `tools/gen_s3_book_assets.py` (`textures/gui/crystal_book.png`, `rift_book.png`).
- Quicksilver Reactor reach 8.
- QA commands: `qa fx arc <height> <life>`, `qa fx taint`, `qa fx burst`; harness scene `concilium_s3_fx.json`.
- Tests: `PhaseS3Tests` (batch `concilium_s3`, 11). `conductor_kills_a_peeler` is probabilistic (about 1 in 1000 places no taint block).
- Quicksilver Crucible picture page: built (S4 bump), stage 0 construct with a Castle Lib creature cell (`entity:` above `thaumaturge:crucible`); castlelib required (>= 0.1.1).

Needs in-game testing: QA check `polished_infusion` (book pages); arcs and bursts by look.

## Fae caravan looks (0.42.1, look round lq-247)

- Fae instruments: pale pipe across the back on two hemp cords, brass chime in the hand, iron jaw harp at the hip on a thong; cords hang from the iron collar (`client/mob/FaeModel`, `tools/gen_c4b_fae_art.py`).
- Tally Knot: hangs as a loop in the hand in both views; answer motes bead sized (`client/KnotCues`, `tools/gen_c4c_knot.py`).
- Ravager gear: crimson blanket, a leather girth strap with gold buckles and an iron ring under the belly (`tools/gen_c4b_ravager_gear_art.py`).
- Gibbet cart, client only (`client/mob/CartRide`, `client/FaeCageRenderer`): round plank wheels that turn by distance over radius (outer wheel further in a turn); the bed tips about the axle while the ravager stands higher or lower; the cage hangs plumb; the pole is hinged on the bed and turned and stretched to the ring. Going up a step a moving, drawn cart looks 0.48 blocks ahead once a client tick and rises before the game lifts it, so it is never drawn inside the step. `entity/FaeCage` glides to its sent position on the client (`lerpTo`), as a boat does.
- A called fae's ward (the host's terra Imbue, vanilla Resistance): its swirls are not drawn in the warded player's own first-person view. One packet to that player at the cast (`network/FaeWardPayload`), `client/FaeWardView`, client mixin `mixin/OwnWardSwirlMixin` on `LivingEntity.tickEffects` (`require = 0`). Everyone else, and third person, still see them.
- Scenes: `conc_lq247.json`, `conc_lq247_ride.json`, `conc_lq247_r3.json` (render harness).

Needs in-game testing: by look only (the ride over real terrain, the ward seen by a second player). The user passed the looks from harness shots and clips (2026-12-03); caravans are to be routed along slopes and half steps (lane queue), since a full step lifts the cart through the air for a moment.

## 0.43.0 split (lq-113, lq-121)

- Left Concilium for Interstice: the fae companion, Tally Knot (and Cut Thread) and the Gibbet Cart caravan (part 1; seam `api/PortalHooks`, a wave listener called from `LesserCrimsonPortal.fire`; `OwnWardSwirlMixin` moved with them), and the Crimson Dagger's mechanics (part 1b; seam `api/DaggerHooks.Mechanics`: raise, Death Gaze stun/slow, stab Bleed, self-cut, the Bleed and Stunned effects, the stab key and payload). The dagger item, its poses, the Offertory and the Crimson Blood drop stay.
- Stays (user, 2026-12-03: finished, or riding on mob casting): shield foci (Aegis, Riposte), Bash, the Bard, the Crimson Bulwark, drum stance and beats, mob casting. Cards S1-S4 kept, S5-S8 held (`docs/design/concilium-split-cards.md`).
- Castle Lib `[0.8.4,)` (lq-121): `BotaniaMana` and `NvLp` come from `castlelib.shared`; Concilium's own `integration/botania/BotaniaMana` is deleted (the Castle Lib copy has the same take/give/tenths bodies); the constructor requires `COMBAT_WINDOWS`.
- Forbidden Magic is still imported (`FmConfig`, `BloodRods`); only `NvLp` stopped coming from it.
