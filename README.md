# Thaumic Concilium (Thaumaturge port)

An unofficial port of Ilya3000's **Thaumic Concilium** (Forge 1.7.10, WTFPL) to **NeoForge 1.21.1**, rebuilt on
**Thaumaturge** instead of Thaumcraft 4. It also re-homes content from the mods Concilium leaned on (Forbidden Magic,
Thaumic Horizons, Gadomancy). Version history and per-feature notes: `docs/PORT_STATUS.md`.

Current version: **0.38.0**. Minecraft 1.21.1, NeoForge 21.1.265+.

## Requirements

Required:
- **Thaumaturge** 1.1.1 (1.1.x).
- **Castle Lib** 0.8.4+ (<https://github.com/k1ngofpentacles/castle-lib>), a small shared library (research tab background, mob casting helpers, combat windows, the shared Botania and Neo Vitae helpers).
- **Curios** 9.5.1+.
- **Thaumaturge Tinker** 1.1.3+, the 1.21.1 counterpart of Thaumic Tinkerer, which the original also required.
- **Forbidden Magic (Thaumaturge)** 2.0.3-thaumaturge.0.2.0+: the sin aspects, shards and the crystalwell.
- **Thaumic Horizons** 0.11.1+.
- **Gadomancy (Thaumaturge port)** 0.4.0+: the aura cores and the sin pylon effects.
- **Armor Series - Crimson Cult** 1.2.1+ (with GeckoLib): the crimson mobs wear its armour.

Optional:
- **Thaumic Bases** 0.15.0+: the casting-bracelet API, with dual casting. Without it Concilium has **no bracelets**: no
  bracelet items, recipes or research, and no shield-focus research, which hangs on the bracelet entry.
- Thaumic Additions CE (Infernum).
- Botania Revived: the livingwood, dreamwood and terrasteel bracelets, and mana reading on the Astral Monitor.
- Neo Vitae: blood content.
- Just Another Witchery Remake: the Chort, the Burning Site and the other witchery hooks.
- Sable and Sable Trees: the Bash dash shoves sublevels and fells natural trees.

## From the original

What Concilium 1.1.1 had and this port carries:
- **Foci** (as Thaumaturge spell parts, with TC4's upgrades mapped to Efficient/Amplify/Widen/Extend): signal, impulse,
  positive burst, cooling, reflection, scribing, wrath attraction, taint animation, ethereal manipulator, spotlight,
  alchemist's spree, warp extraction and Vis Conductor. Each also has a ready-inscribed focus from the original infusion.
- **Gear:** the Ring of Blustering Light, Runic Windings, Dump Jackboots, Elemental Surfer Shorts (creative only), Burdening
  Amulet, Tight Belt, the Clear Water and Thick Taint bottles, both Shard Mills, Primordial Life. Baubles are Curios.
- **Casting bracelets** (seven kinds), through Thaumic Bases' bracelet API.
- **Mobs:** the Thaumaturges (trading), Mad Thaumaturges, Nether Explorer, Withered Botanist; the crimson forces with the
  Crimson Pontifex, the cult's tower, the Annales, Hammer and Robe, Ethereal Shackles and the Crimson Raid.
- **Golems and bodies:** the Vengeful Golem, Valet seal, Assistant core and Golem Bydlo; the Protobody, which shatters into
  six Protolimbs; absorbing all six teaches Solid Void.
- **The rift workshop:** spatial rifts, Hex of Predictability, Destabilized Crystal, Vis Condenser, the Gem of Rifts,
  interdimensional rifts into the Causal Bouillon, and the Brightest One.
- **Machines:** the Astral Monitor and Lithographer (with Xylography and Coagulating Eye Drops), the Quicksilver Elemental
  and Reactor, the Thaumaturge's Drum and the Warped Drum.
- **Polished infusions:** twelve items come out of an infusion only if you draw the listed aspect from a Destabilized
  Crystal with the Vis Conductor as it completes. The list is a datapack registry.
- **Witchery hooks** (with Just Another Witchery Remake): the Chort, Sloppy Alchemist, Burned Witch, the imp pact and the Burning Site.
- **Dope Squid** and hint notes.
- Not yet ported: the Vessel, the Verdant Capital and the Concilium grove are parked (not in current builds; they will
  return as a mod of their own, tag `park/vessel-0.25.0`).

## New in this port

- **Shield foci** (Riposte and Aegis), cast from a worn bracelet with a thaumium shield raised: Riposte turns a parry
  into a counter strike, Aegis blocks from all sides and against magic.
- **Dual casting** (with Thaumic Bases 0.15.0+): the bracelet's cast key (V) has its own cooldown, separate from the held
  caster's. A shield focus cannot be grafted onto a spell cast from another caster. Only one of Spotlight, Warp Extraction,
  Vis Conductor, Reflection and the Ethereal Manipulator can be held open at a time across both hands.
- **Arcane Levitator** (Thaumcraft 4's lifter, rebuilt): stack them to lift players and mobs up a column, 10 blocks
  per lifter; sneak to sink slowly; redstone turns it off.
- **Terra-cast Gem**: held in use, it absorbs a solid block you look at (terra and aer vis from your wand) and remembers
  it; crafted with a Gem of Rifts, it adds that cast to the gem.
- **The Offertory**, a binding minigame in the crimson cult's raid. Its research text is still owed.
- Thaumaturge 1.1.1 adaptations: foci as spell parts, seals instead of golem cores, MineTweaker replaced by datapacks and KubeJS.

## Experimental (partly moved to Interstice)

These are unfinished and may change or move to **Interstice**, a separate content mod:
- Crimson Bulwark and Crimson Bard mobs, drum stance and mob beats stay here (user, 2026-12-03).
- Crimson Dagger: the item, poses, Offertory and Crimson Blood drop stay; its mechanics (raise, Death Gaze stun, stab Bleed, self-cut, the Bleed and Stunned effects, stab key) moved to Interstice behind `api/DaggerHooks`. Crimson Plating and Primordial Mote stay.
- The fae companion, Tally Knot and Gibbet Cart caravan moved to Interstice (`api/PortalHooks` is the seam).
- **Bash** (the dash shield focus, its bracelet and the Sable and tree compat).
- Earmuffs and the Seeing Eye.
- The Stockade and Burning Stake.
- Crimson Spells, witch afflictions and the Site hunter (Witchery).
- The Neo Vitae hooks (blood content and bracelet recharge).
- The sin pylon aura effects.

Interstice is not public yet; it ships in a later release. Without it, Concilium runs on its own.

## Looks still owed

The mechanics work; these visual pieces are still being made:

- The drum, dagger and casting poses are being rebuilt on Castle Lib's new smooth joints.
- Cast effects: ripples off the Thaumaturge Drum on each beat, motes drifting into the Gem of Rifts, the Terra-cast Gem's
  absorb bolt and stream as in the original.
- The Vis Conductor's drain line, and the Ethereal Shackles seen from outside (only the chained player sees them now).
- The Bottle of Clear Water icon, redrawn to read as a flask you throw.

## Download

The current pre-release is [0.43.0](https://github.com/k1ngofpentacles/thaumic-concilium/releases/tag/v0.43.0).
Take the newest build from this repository's **Releases** page. Builds marked **pre-release** have passed the automated
tests but not yet the in-game test sweep. The `main` branch is development and may be ahead of any release.

## Building

1. Copy `thaumaturge-1.21.1-NeoForge-1.1.1.jar` and `curios-neoforge-9.5.1+1.21.1.jar` into `libs/`
   (see `libs/README.md`). They are compile-only and must never be committed.
2. Run `gradle build` (or open the folder in IntelliJ and run the `build` task). The jar lands in `build/libs/`.

Requires Java 21. The build uses ModDevGradle 2.0.136 and NeoForge 21.1.265.

## Tests

The automated GameTest suite and its runner live in the
[moving-castle-kit](https://github.com/k1ngofpentacles/moving-castle-kit) repository.

## Licence

Port code: MIT. Original Concilium and Forbidden Magic material: WTFPL. Credits are in `CREDITS.md`. Thaumaturge assets
are used with its author's permission (`PERMISSIONS.md`).

The Aura Core (item, entity, wand event and art), adapted from Gadomancy under the LGPL, now lives in the separate LGPL mod
`gadomancy`, which this mod requires; nothing LGPL remains here, so this mod is MIT only (with the WTFPL material credited above).
