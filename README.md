# Thaumic Concilium (Thaumaturge port)

An unofficial port of Ilya3000's **Thaumic Concilium** (Forge 1.7.10, WTFPL) to **NeoForge 1.21.1**, rebuilt on
**Thaumaturge** 1.1 instead of Thaumcraft 4. It also re-homes content from the mods Concilium leaned on
(Forbidden Magic, Thaumic Horizons, Gadomancy and others). Version history and per-feature notes: `docs/PORT_STATUS.md`.

## Download

Take the newest build from this repository's **Releases** page. Builds marked **pre-release** have passed the automated
tests but not yet the in-game test sweep. The `main` branch is development and may be ahead of any release.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.265+.
- **Thaumaturge** 1.1.1+ (1.1.x).
- **Castle Lib** 0.2.0+ (<https://github.com/k1ngofpentacles/castle-lib>), a small shared library: it draws the research tab background, among other things.
- **Curios** 9.5.1+.
- **Thaumaturge Tinker** 1.1.3+, the 1.21.1 counterpart of Thaumic Tinkerer, which the original also required.
- **Forbidden Magic (Thaumaturge)**: the sin aspects, shards and the crystalwell.
- **Thaumic Horizons** 0.11.1+.
- **Gadomancy (Thaumaturge port)** 0.4.0+: the aura cores and the sin pylon effects.
- **Armor Series - Crimson Cult** 1.2.1+ (Enderghast, with GeckoLib): the crimson mobs wear its armour.

Optional:
- **Thaumic Bases** 0.15.0+: the casting-bracelet API, with dual casting. Without it Concilium has **no bracelets**: no
  bracelet items, recipes or research, and no shield-focus research, which hangs on the bracelet entry.
- Thaumic Additions CE.
- Botania Revived: the livingwood, dreamwood and terrasteel bracelets, and the mana reading on the Astral Monitor.
- Neo Vitae: blood content.
- Just Another Witchery Remake: the Crimson Spells, Chort, the Burning Site and the rest of the witchery hooks.
- Sable: physics hooks for Bash.

Thaumaturge assets are used with its author's permission (`PERMISSIONS.md`).

## Building

1. Copy `thaumaturge-1.21.1-NeoForge-1.1.1.jar` and `curios-neoforge-9.5.1+1.21.1.jar` into `libs/`
   (see `libs/README.md`). They are compile-only and must never be committed.
2. Run `gradle build` (or open the folder in IntelliJ and run the `build` task). The jar lands in `build/libs/`.

Requires Java 21. The build uses ModDevGradle 2.0.136 and NeoForge 21.1.265.

## Tests

The automated GameTest suite and its runner live in the
[moving-castle-kit](https://github.com/k1ngofpentacles/moving-castle-kit) repository.

## How the port maps onto Thaumaturge

- **Foci become spell parts.** Each original focus is a signature part (an effect or a delivery), and its upgrades
  become settings on that part. TC4's generic Frugal/Potency/Enlarge/Extend upgrades become Thaumaturge's own
  Efficient/Amplify/Widen/Extend modifiers. Research unlocks the parts. An infusion recipe (the original's, translated)
  also makes a ready-inscribed focus that behaves like the original out of the box.
- **Sin aspects, shards and the crystalwell** come from **Forbidden Magic (Thaumaturge)**, a required dependency:
  `forbiddenmagic:ira`, `gula`, `invidia`, `superbia`, `desidia`, `luxuria`. Greed is Thaumaturge's desiderium.
  Infernum comes from Thaumic Additions CE when installed; otherwise Forbidden Magic supplies a fallback.
- Baubles become Curios, golem cores become seals, and MineTweaker support becomes datapacks plus KubeJS.
- The polished infusions' list is a datapack registry (`data/<namespace>/thaumicconcilium/polishment/*.json`), so a pack
  can add, change or remove entries.

## Content

- **Foci:** signal, impulse, positive burst, cooling, reflection, scribing, wrath attraction, taint animation, ethereal
  manipulator, spotlight, alchemist's spree, warp extraction and Vis Conductor.
- **Shield foci** cast from a worn bracelet with a thaumium shield raised: Riposte, Aegis and Bash.
- **Gear:** the Ring of Blustering Light, gear and baubles, and the casting bracelets (with Thaumic Bases).
- **Dual casting (with Thaumic Bases 0.15.0+):** the bracelet's cast key (V) has its own cooldown, separate from the
  held caster's, and Bash's recast and a bracelet Spotlight's overheat count on that cooldown. A shield focus cannot be
  grafted onto a spell cast from another caster, because the shield must be raised. Only one of Spotlight, Warp
  Extraction, Vis Conductor, Reflection and the Ethereal Manipulator can be held open at a time across both hands.
- **Mobs:** the Thaumaturges (trading) and their mad kin; the crimson forces, with the Crimson Pontifex, the cult's tower,
  the Crimson Dagger and the Offertory; the Vengeful Golem and the Valet seal.
- **The rift workshop:** spatial rifts, Hex of Predictability, Destabilized Crystal, Vis Condenser. Also the Gem of Rifts
  and Terra-cast Gem, interdimensional rifts into the Causal Bouillon, and the Brightest One.
- **Machines:** the Astral Monitor and Lithographer (with Xylography and Coagulating Eye Drops), the Quicksilver
  Elemental and Reactor, and Thaumaturge's and the Warped Drum.
- **Polished infusions:** twelve items only come out of an infusion if you draw the listed aspect from a Destabilized
  Crystal with the Vis Conductor as it completes.
- **The Protobody:** it shatters into six Protolimbs in the void; absorbing all six teaches the Solid Void research.
- **The witchery and Neo Vitae hooks:** with those mods installed.

The Vessel, the Verdant Capital and the Concilium grove are parked: they are not in current builds and will return as a
mod of their own (tag `park/vessel-0.25.0`).

## Licence

Port code: MIT. Original Concilium and Forbidden Magic material: WTFPL. Credits are in `CREDITS.md`.

The Aura Core (item, entity, wand event and art), adapted from Gadomancy under the LGPL, moved in 0.18.0 to the separate LGPL mod
`gadomancy`, which this mod now requires; nothing LGPL remains here, so this mod is MIT only (with the WTFPL material credited above).
