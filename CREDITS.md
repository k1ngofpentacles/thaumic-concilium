# Credits and licences

This mod is an unofficial port of **Thaumic Concilium** to NeoForge 1.21.1 and Thaumaturge. It is not affiliated with or endorsed by any of the authors below.

| Work | Author(s) | Licence | What this mod uses |
|---|---|---|---|
| Thaumic Concilium 1.1.1 (1.7.10) | Ilya3000 (Ilya3point999K), BreadX22; zh_CN by Fantasy5hark | WTFPL / CC0 | Design, behaviour, textures, models, sounds, shaders and lore text |
| Forbidden Magic 0.575 (1.7.10) | SpitefulFox | WTFPL | Recipe ingredients (via the Forbidden Magic (Thaumaturge) dependency) |
| Gadomancy 1.0.7.3 (1.7.10) | Makeo and the Gadomancy team | LGPL | Design inspiration for the Rift Gem and Seal research that builds on the Aura Core; the Aura Core itself (code, text, art) moved to the separate Gadomancy mod in 0.18.0 (never monetised) |
| Thaumaturge | Leclowndu93150 and contributors | All Rights Reserved; assets used with the author's permission | Compiled against; assets referenced by resource location; the only bundled files are the altered Fortress armour textures named below |
| Armor Series - Crimson Cult 1.2.1 | Enderghast | MIT (jar), All Rights Reserved (CurseForge page) | Required at runtime; our crimson mobs wear its armour, referenced by item ID. Nothing is bundled or copied |
| Thaumaturge Tinker | kajitsy | MIT (as declared) | Required at runtime; recipes and research reference its items and entries by ID. Nothing is bundled |

Content inspired by Tainted Magic, Witchery, Automagy, Thaumic Dyes and Thaumcraft 4 is re-created from scratch: none of their code, textures, models or text is included.

The Nether Membrane is the vanilla phantom membrane texture, referenced and tinted in code (0.16.0, replacing a 0.15.3 redraw), and the Bottle of Clear Water is the host Thaumaturge phial texture, referenced by resource location and not copied, under our own water layer; both replace 1.7.10 textures that were Thaumcraft 4 art. The Crimson Archer and Ranger use the host cultist skin by reference (0.16.0; the Archer's old Thaumcraft 4 skin edit is gone).

The Drainage Syringe's models (`syringe.obj`, `syringe_cap.obj`) and textures (`textures/entity/syringe/`) are Thaumic Concilium's own (Ilya3000, WTFPL), copied unaltered. The Blood Bracelet's band is Neo Vitae's bloodstone brick texture (MIT), referenced by resource location and not copied. The Earmuffs' icon and worn texture are original to this port.

The Paranoid Warrior wears Thaumaturge's Fortress armour model and texture by reference. Its void and shadow armours (`textures/entity/samurai/fortress_void_layer_1.png`, `fortress_void_layer_2.png`, `fortress_shadow_layer_1.png`, `fortress_shadow_layer_2.png`) are **altered copies** of Thaumaturge's `fortress_layer_1.png` and `fortress_layer_2.png` (Leclowndu93150 and contributors), recoloured by us and used with the author's permission (`docs/licences/thaumaturge-assets-permission.md` in the development workspace). Its katana and scabbard (model and `textures/entity/samurai/katana_*.png`) are original to this port: the 1.7.10 release drew Tainted Magic's, of which nothing is used.

The Dissolved's research picture (`textures/gui/dissolved.png`) is Thaumic Concilium's own (Ilya3000, WTFPL), copied unaltered.

The Polished Infusion and Void Permeation book pictures (`textures/gui/crystal_book.png`, `textures/gui/rift_book.png`) are Thaumic Concilium's own (Ilya3000, WTFPL), copied unaltered.

The Elemental Surfer Shorts' icon and armour texture are original to this port (the 1.7.10 release shipped none).

The Alchemist's Spree field uses Thaumic Concilium 1.1.1's own noise map (`textures/misc/noise.png`, Ilya3000, WTFPL/CC0), copied unaltered, and a core shader (`shaders/core/distortion.json`, `.vsh`, `.fsh`) adapted from its `distortion.frag` (WTFPL/CC0) to a 1.21.1 core shader.

## Sounds

Every `.ogg` in `assets/thaumicconcilium/sounds/` is Thaumic Concilium 1.1.1's own sound (Ilya3000, WTFPL/CC0), copied unaltered: `breath`, `bubbles`, `chant`, `clack`, `gargle_many`, `gargle_one`, `gargle_pain`, `gnaw1`, `gnaw2`, `growl`, `hum`, `ira`, `melted1`, `melted2`, `melted3`, `mill`, `sad1`, `sad2`, `sad3`, `shackles`, `shackles_throw`, `shard_drop1`, `shard_drop2`, `speech1`, `speech2`, `spell1`, `spell2`, `stab`, `think1`, `think2`, `thump`, `uagh`, `whispers` (all `.ogg`).

`bulwark_windup` is Minecraft's own `item.armor.equip_iron` played by reference at pitch 0.7; no file of ours (no host sound fits steel and armour).

These Thaumaturge sounds and sound types are played by reference from Thaumaturge (Leclowndu93150), used with the author's permission (`docs/licences/thaumaturge-assets-permission.md` in the development workspace), and are not bundled: `TTSounds` BUBBLE, CRAFTFAIL, EGATTACK, EVILPORTAL, GORE, HEARTBEAT, ICE, JACOBS, LEARN, MONOLITH, PECH_DICE, RUNICSHIELDCHARGE, RUNICSHIELDEFFECT, SHOCK, WAND, WANDFAIL, WHISPERS, WIND, WISPDEAD, WISPLIVE, WRITE, ZAP; `TTSoundTypes` CRYSTAL, GORE.

Everything not listed above is © 2026 k1ngofpentacles under the MIT licence (see LICENSE).
