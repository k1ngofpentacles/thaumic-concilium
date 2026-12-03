"""Builds assets/thaumicconcilium/lang/en_us.json. Original text (WTFPL) is pulled from the 1.7.10 lang file;
port-specific strings are written here. Re-run whenever new keys are added."""
import json, os
NS = 'thaumicconcilium'
ORIG = os.environ.get('TC_ORIGINAL_LANG', 'tools/original/en_US.lang')  # the 1.7.10 jar's lang file (WTFPL)
old = {}
for line in open(ORIG, encoding='utf-8'):
    line = line.rstrip('\n')
    if '=' in line and not line.startswith('#'):
        k, v = line.split('=', 1); old[k.strip()] = v
L = {}
def o(k): return old[k]
L['research_category.%s.concilium' % NS] = o('tc.research_category.CONCILIUM')
L['itemGroup.%s' % NS] = 'Thaumic Concilium'
# Sin aspect and infernum names come from Forbidden Magic (Thaumaturge).
# research
L[f'research.{NS}.concilium.title'] = o('tc.research_name.THAUMICCONCILIUM')
L[f'research.{NS}.concilium.stage_0'] = ("Thaumaturgy does not stay in the laboratory. It changes the people who practise it, the people who fear it, "
    "and the people who would profit from it. Some of your colleagues have formed a concilium of sorts: they trade knowledge, "
    "signal one another across the wilds, and watch for those who have gone too far.<BR>You should learn their methods.")
L[f'research.{NS}.concilium.stage_1'] = ("The concilium's foci are refinements of tools you already know, rebuilt to work alongside the parts you inscribe in your "
    "focal manipulator. Each can also be bound, ready-made, onto a blank focus.")
for key, orig in [('signal_focus','SIGNALFOCI'),('impulse_focus','IMPULSEFOCI'),('positive_burst_focus','POSITIVEBURSTFOCI'),('cooling_focus','COOLINGFOCI')]:
    L[f'research.{NS}.{key}.title'] = o(f'tc.research_name.{orig}')
    L[f'research.{NS}.{key}.stage_0'] = o(f'tc.research_text.{orig}')
    L[f'research.{NS}.{key}.stage_1'] = o(f'entry.{orig.lower()}.first')
# spell parts
parts = {
 'compressed_blast': ('Compressed Blast', 'Launches a clot of compressed energy that flies straight and bursts in mid-air when its fuse runs out.'),
 'impulse': ('Impulse', 'Detonates where it lands. Can instead be tuned into a pneumatic strike that spares blocks and hurls creatures away.'),
 'signal': ('Signal', 'A harmless, colourful firework burst, so your allies can find you. Can be made dazzling.'),
 'positive_burst': ('Positive Burst', 'Materialises motes of life energy that seek out nearby players other than you and heal, fortify or invigorate them.'),
 'flurry': ('Flurry', 'Throws snowballs, or fragile frost shards. Best channelled.'),
}
for p, (n, d) in parts.items():
    L[f'spell.{NS}.{p}.name'] = n; L[f'spell.{NS}.{p}.desc'] = d
settings = {'fuse':'Fuse','draw':'Draw','potency':'Potency','mode':'Mode','color':'Colour','shape':'Shape','flashbang':'Flashbang','shot':'Shot'}
for k, v in settings.items(): L[f'spell.{NS}.setting.{k}'] = v
values = {
 'compressed_blast.draw': {'none':'None','vacuum':o('focus.upgrade.vacuum.name')},
 'impulse.mode': {'blast':'Blast','pneumatic':o('focus.upgrade.pneumoStrike.name')},
 'signal.color': {c: c.replace('_',' ').title() for c in ['black','red','green','brown','blue','purple','cyan','light_gray','gray','pink','lime','yellow','light_blue','magenta','orange','white']},
 'signal.shape': {'small_ball':'Small Ball','large_ball':o('focus.upgrade.largeBall.name'),'star':o('focus.upgrade.star.name'),
                  'creeper':o('focus.upgrade.creeper.name'),'burst':'Burst','random':o('focus.upgrade.randomBang.name')},
 'signal.flashbang': {'off':'Off','on':'On'},
 'positive_burst.mode': {'heal':'Heal','fulfillment':o('focus.upgrade.fulfillment.name'),'vitaminize':o('focus.upgrade.vitaminize.name')},
 'flurry.shot': {'snowball':'Snowball','frost_shard':'Frost Shard'},
}
values['signal.color']['chaos'] = 'Chaos'
for path, vals in values.items():
    for v, txt in vals.items(): L[f'spell.{NS}.value.{path}.{v}'] = txt
# entities
for e, orig in [('compressed_blast',None),('positive_burst_orb','PositiveBurstOrbEntity'),('flurry_shot',None)]:
    L[f'entity.{NS}.{e}'] = o(f'entity.ThaumicConcilium.{orig}.name') if orig else {'compressed_blast':'Compressed Blast','flurry_shot':'Flurry Shot'}[e]
# sounds
for s in json.load(open(f'src/main/resources/assets/{NS}/sounds.json')):
    L[f'subtitles.{NS}.{s}'] = s.replace('_', ' ').replace('.', ' ').capitalize()
L[f'subtitles.{NS}.bulwark_windup'] = 'Bulwark winds up'
L[f'subtitles.{NS}.knot_answer'] = 'Tally Knot answers'
L[f'subtitles.{NS}.knot_thin'] = 'Tally Knot gutters'
L[f'subtitles.{NS}.knot_cult'] = 'Thread draws taut'
L[f'subtitles.{NS}.knot_empty'] = 'Bead slides down a thread'

# ---------------------------------------------------------------- phase 2
def join(*parts): return '<BR><BR>'.join(x for x in parts if x)
P2 = {
 'scribing_focus': ('SCRIBINGFOCI', 'entry.scribingfoci.first', None,
    "Channel a beam onto an ally to restore their runic shielding, two points (plus potency) each pulse, never beyond what their runic gear can hold. The runes cannot be written on yourself."),
 'ethereal_manipulator_focus': ('ETHEREALMANIPULATOR', 'entry.ethman.first', None,
    "While channeling, the dropped item or projectile you look at is held in the air in front of you. Turn the mouse wheel to draw it nearer or push it further, between one and sixteen blocks."),
 'wrath_attraction_focus': ('WRATHATTRACTION', 'entry.wrathattraction.first', None,
    "Every hostile creature nearby turns its anger on the target: on yourself when cast directly, or on whoever a delivery strikes. Reach widens the call; Burnout leaves the embittered creatures weakened."),
 'taint_animation_focus': ('TAINTANIMATION', 'entry.taintanimation.first', 'entry.taintanimation.second',
    "In the focal manipulator the part can be fixed to animating or commanding alone. Flux Vaporization boils flux goo into gas; Thought Manifestation twists mind spiders into taint spiders."),
 'reflection_focus': ('REFLECTIONFOCI', 'entry.reflectionfoci.first', 'entry.reflectionfoci.second',
    "While channeled, the focus drains experience and turns it into temporary warp. Tuned to Oblivion it takes research instead: a point of some compound aspect you know, forgotten for a larger dose of warp."),
 'ring_of_blustering_light': ('RINGOFBLUSTERINGLIGHT', 'entry.ringofblusteringlight.first', None,
    "Worn as a ring, it carries a deep runic shield and feeds raw primal vis into the wand on your belt. Only with it on can you command the Spotlight, the Alchemist's Spree and Warp Extraction."),
 'spotlight_focus': ('SPOTLIGHTFOCI', 'entry.spotlightfoci.first', None,
    "The beam's heat grows the longer it is held, and ignores armor. Letting go leaves the focus too hot to use for a while, longer the longer it burned. Warming Up turns it into a healing ray; Taint Purification cures tainted creatures, scorches the corrupted and scrubs taint from the ground. Requires the Ring of Blustering Light."),
 'alchemist_spree_focus': ('ALCHEMISTSPREE', 'entry.alchemistspreefoci.first', None,
    "While channeled, projectiles that reach you are re-forged and sent out along your aim: snowballs become frost shards, eggs hatch taint spiders, small fireballs become explosive ones and eldritch orbs become an eldritch ray. Primal Essence strengthens them further. Requires the Ring of Blustering Light."),
 'warp_extraction_focus': ('WARPEXTRACTIONFOCI', 'entry.warpextractionfoci.first', None,
    "Channel to draw out the charge; it needs temporary warp, which Reflection can supply. Keep channeling to hold it before you and release to hurl it. Start channeling while sneaking to dismiss it. Its touch hurts in proportion to your lasting warp, and you lose one point of temporary warp for every creature inside the charge, continually while it stays there, whether the charge harms it or not. Requires the Ring of Blustering Light."),
}
for key, (orig, first, second, how) in P2.items():
    L[f'research.{NS}.{key}.title'] = o(f'tc.research_name.{orig}')
    L[f'research.{NS}.{key}.stage_0'] = join(o(first))
    L[f'research.{NS}.{key}.stage_1'] = join(o(second) if second else None, how)
L[f'research.{NS}.primordial_life.title'] = o('tc.research_name.PRIMORDIALLIFE')
L[f'research.{NS}.primordial_life.stage_0'] = o('entry.primordiallife.first')
parts2 = {
 'reflection': ('Reflection', 'Trades experience (or forgotten research) for temporary warp.'),
 'scribing': ('Scribing', "Restores an ally's runic shielding."),
 'wrath_attraction': ('Wrath Attraction', 'Turns every nearby hostile creature against the target.'),
 'taint_animation': ('Taint Animation', 'Raises taintacles and swarms from fibres and flux gas, or sets tainted creatures on a victim.'),
 'ethereal_manipulator': ('Ethereal Manipulator', 'Holds the item or projectile you look at in mid-air. Mouse wheel adjusts the distance.'),
 'spotlight': ('Spotlight', 'A searing, armour-piercing heat that builds while held. Needs the Ring of Blustering Light.'),
 'spotlight_beam': ('Spotlight Beam', 'The Spotlight\'s fifty-block beam.'),
 'alchemist_spree': ("Alchemist's Spree", 'Re-forges projectiles that reach you and fires them along your aim. Needs the Ring of Blustering Light.'),
 'warp_extraction': ('Warp Extraction', 'Draws a harmful charge of warp out of your mind. Needs the Ring of Blustering Light.'),
}
for p_, (n_, d_) in parts2.items():
    L[f'spell.{NS}.{p_}.name'] = n_; L[f'spell.{NS}.{p_}.desc'] = d_
for k, v in {'reach': 'Reach', 'burnout': o('focus.upgrade.burnout.name'), 'vaporization': o('focus.upgrade.fluxVaporization.name'),
             'manifestation': o('focus.upgrade.thoughtManifestation.name'), 'distance': 'Distance', 'primal': o('focus.upgrade.primalEssence.name')}.items():
    L[f'spell.{NS}.setting.{k}'] = v
values2 = {
 'reflection.mode': {'experience': 'Experience', 'oblivion': o('focus.upgrade.oblivion.name')},
 'wrath_attraction.burnout': {'off': 'Off', 'on': 'On'},
 'taint_animation.mode': {'original': 'Sneak to Command', 'animate': 'Animate', 'command': 'Command'},
 'taint_animation.vaporization': {'off': 'Off', 'on': 'On'},
 'taint_animation.manifestation': {'off': 'Off', 'on': 'On'},
 'spotlight.mode': {'searing': 'Searing', 'warming': o('focus.upgrade.warmingUp.name'), 'purification': o('focus.upgrade.taintPurification.name')},
 'alchemist_spree.primal': {'off': 'Off', 'on': 'On'},
 'warp_extraction.mode': {'none': 'None', 'mass_hysteria': o('focus.upgrade.massHysteria.name'), 'self_flagellation': o('focus.upgrade.selfFlagellation.name')},
}
for path, vals in values2.items():
    for v, txt in vals.items(): L[f'spell.{NS}.value.{path}.{v}'] = txt
L[f'item.{NS}.ring_of_blustering_light'] = o('item.RingOfBlusteringLight.name')
L[f'item.{NS}.ring_of_blustering_light.desc'] = 'Worn in a ring slot, it lets you command the Spotlight, Alchemist\'s Spree and Warp Extraction.'
L[f'item.{NS}.primordial_life'] = o('item.PrimordialLife.name')
L[f'item.{NS}.primordial_life.desc'] = o('tc.tooltip.life.0') + ' ' + o('tc.tooltip.life.1')
L[f'entity.{NS}.concentrated_warp_charge'] = 'Concentrated Warp Charge'
L[f'message.{NS}.no_ring'] = o('TC.no_ring')
L[f'message.{NS}.no_warp'] = o('TC.no_warp')
L[f'message.{NS}.oblivion_response'] = o('TC.oblivion_response')

# ---------------------------------------------------------------- phase 3
P3 = {
 'bottle_of_clear_water': ('BOTTLEWATER', ['entry.clearwater.first'], None, None),
 'bottle_of_thick_taint': ('BOTTLEOFTHICKTAINT', ['entry.bottleofthicktaint.first'], None,
    "Thrown, it bursts into a cloud that gives Flux Taint to every living, untainted creature within five blocks, and "
    "seeds the ground around with taint fibers, flux gas and ecological pressure."),
 'shard_mill': ('SHARDMILL', ['entry.shardmill.first'], ['entry.shardmill.second', 'entry.shardmill.third'],
    "Sneak and use the mill to open or close its lid. With the lid open, hold use to tip in a shard of the selected kind; "
    "with it closed, hold use to crank out the powder. Sneak and turn the mouse wheel to choose the shard."),
 'silverwood_shard_mill': ('SILVERWOODSHARDMILL', ['entry.silverwoodshardmill.first'],
    ['entry.silverwoodshardmill.second', 'entry.silverwoodshardmill.third', 'entry.silverwoodshardmill.fourth'], None),
 'runic_windings': ('RUNICWINDINGS', ['entry.runicwindings.first'], None,
    "Each winding holds a great runic charge, refills the shield faster than any rune you know and eases the cost of vis by "
    "three parts in a hundred."),
 'dump_jackboots': ('DUMPJACKBOOTS', ['entry.dumpjackboots.first'], None,
    "Sneak with a block in hand and the boots lift you steadily upward, laying the block beneath your feet as you rise."),
 'tight_belt': ('TIGHTBELT', ['entry.tightbelt.first'], None,
    "While you carry temporary warp it squeezes you with Thaumarhia, and slowly wrings the warp out of you, leaking flux gas "
    "as it does."),
 'burdening_amulet': ('BURDENINGAMULET', ['entry.burdeningamulet.first'], ['entry.burdeningamulet.second'],
    "Your gaze turns on everything you look at, your own creatures too. A carved pumpkin over your face blinds it: the amulet "
    "still drinks your warp and your creatures still go where you look, but they do the killing."),
}
for key, (orig, first, second, how) in P3.items():
    L[f'research.{NS}.{key}.title'] = o(f'tc.research_name.{orig}')
    L[f'research.{NS}.{key}.stage_0'] = join(*(o(k) for k in first))
    if second or how:
        L[f'research.{NS}.{key}.stage_1'] = join(*([o(k) for k in (second or [])] + [how]))
items3 = {
 'runic_body_windings': o('item.RunicBodyWindings.name'), 'runic_legs_windings': o('item.RunicLegsWindings.name'),
 'dump_jackboots': o('item.DumpJackboots.name'), 'elemental_surfer_shorts': 'Elemental Surfer Shorts',
 'burdening_amulet': o('item.BurdeningAmulet.name'), 'tight_belt': o('item.TightBelt.name'),
 'bottle_of_thick_taint': o('item.BottleOfThickTaint.name'), 'bottle_of_clear_water': o('item.BottleOfClearWater.name'),
 'shard_mill': o('item.ShardMill.name'), 'silverwood_shard_mill': o('item.SilverShardMill.name'),
}
for k, v in items3.items():
    L[f'item.{NS}.{k}'] = v
L[f'item.{NS}.runic_windings.desc'] = 'Refills runic shielding by 5 a second. Vis discount 3%'
L[f'item.{NS}.dump_jackboots.desc'] = 'Sneak with a block in hand to tower upwards'
L[f'item.{NS}.elemental_surfer_shorts.desc'] = 'While sneaking, unleashes the elements, paid in vis from a wand on the hotbar'
L[f"item.{NS}.burdening_amulet.desc"] = "Your creatures attack what you look at. Feeds on temporary warp; a carved pumpkin blinds its gaze"
L[f'item.{NS}.tight_belt.desc'] = 'Wrings temporary warp out of you, leaking flux gas'
L[f'item.{NS}.shard_mill.selected'] = 'Shard: %s'
L[f'item.{NS}.shard_mill.loaded'] = 'Loaded: %s (%s)'
L[f'item.{NS}.shard_mill.open'] = 'Lid open'
L[f'item.{NS}.shard_mill.closed'] = 'Lid closed'
L[f'item.{NS}.shard_mill.desc'] = 'Sneak + use: lid. Sneak + mouse wheel: choose shard'
L[f'message.{NS}.mill_selected'] = 'Shard Mill: %s'
for e, n in {'bottle_of_thick_taint': o('item.BottleOfThickTaint.name'), 'bottle_of_clear_water': o('item.BottleOfClearWater.name'),
             'shard_powder': 'Shard Powder'}.items():
    L[f'entity.{NS}.{e}'] = n

# ---------------------------------------------------------------- phase 3b
BR = {
 'livingwood': o('item.CastingBracelet.livingwood'), 'dreamwood': o('item.CastingBracelet.dreamwood'),
 'terrasteel': o('item.CastingBracelet.terrasteel'), 'infernal': o('item.CastingBracelet.infernal'),
 'tainted': o('item.CastingBracelet.tainted'), 'eldritch': 'Void Attuned Eldritch Bracelet',
}
for k, v in BR.items():
    L[f'item.{NS}.{k}_bracelet'] = v
# The host names a wand from its rod id's path; bracelet rods are virtual (no item), but the rod registry is public.
for k in list(BR) + ['blood']:
    L[f'wand.thaumaturge.rod.bracelet_{k}'] = 'Bracelet'
# B2: the tooltip, the cast key and the no-focus message are Thaumic Bases' now (thaumicbases:...); these two are our hooks'.
L[f'message.{NS}.bracelet_drum_undirected'] = "You cannot aim while drumming"
L[f'message.{NS}.bracelet_shield_busy'] = 'You cannot aim past your shield'
L[f'message.{NS}.channel_busy'] = 'Your other hand already holds such a working open'
L[f'message.{NS}.shield_focus_no_graft'] = 'Shield foci need your shield raised, and cannot ride another caster\'s spell'
L[f'message.{NS}.riposte_needs_shield'] = 'Riposte needs a shield in your off hand'
L[f'message.{NS}.bash_needs_shield'] = 'Bash needs your shield raised'
L[f'message.{NS}.shield_focus_needs_worn_bracelet'] = 'Shield foci cast only from a bracelet worn on the wrist'
L[f'message.{NS}.shield_focus_needs_thaumic_shield'] = 'Shield foci need a thaumium shield in your off hand'
L[f'message.{NS}.bash_lethal_fall'] = 'The fall would kill you before the shove lands'
L[f'key.categories.{NS}'] ='Thaumic Concilium'
HOW = ("Worn on the wrist, it leaves both hands free: press the cast key (V unless you change it) to cast, hold it to "
       "channel or charge, and use the change-focus key with no wand in hand to choose its focus. Its casts cost two "
       "thirds of a wand's and cool down in half the time, but it holds far less vis.")
P3B = {
 'casting_bracelets': ('Casting Bracelets', 'A wand you wear',
    "A wand need not be a rod in the hand. Bent into a band about the wrist, a capped core still holds and channels vis, "
    "if rather less of it.", HOW + " The iron bracelet holds ten vis; the thaumium one, 20."),
 'livingwood_bracelet': (o('tc.research_name.LIVINGWOODBRACELET'), o('tc.research_text.LIVINGWOODBRACELET'),
    o('entry.livingwoodbracelet.first'), "It holds 30 vis, and while you wear it, it refills from the mana tablets and rings "
    "you carry, six mana for every hundredth of a vis."),
 'dreamwood_bracelet': (o('tc.research_name.DREAMWOODBRACELET'), o('tc.research_text.DREAMWOODBRACELET'),
    o('entry.dreamwoodbracelet.first'), "It holds 50 vis and refills from your mana items as the livingwood one does."),
 'terrasteel_bracelet': (o('tc.research_name.TERRASTEELBRACELET'), o('tc.research_text.TERRASTEELBRACELET'),
    o('entry.terrasteelbracelet.first'), "It holds 50 vis and refills from mana at twenty mana for every hundredth of a "
    "vis. Every instant spell it casts fires ten times over, each at three times a plain wand's price, and the "
    "wait before it may be cast again triples."),
 'infernal_bracelet': (o('tc.research_name.INFERNALBRACELET'), o('tc.research_text.INFERNALBRACELET'),
    o('entry.infernalbracelet.first'), "It holds 35 vis, and draws fire from the Nether as an infernal wand does."),
 'tainted_bracelet': (o('tc.research_name.TAINTEDBRACELET'), o('tc.research_text.TAINTEDBRACELET'),
    o('entry.taintedbracelet.first'), "It holds 35 vis, and feeds on taint as a tainted wand does."),
 'eldritch_bracelet': ('Eldritch Bracelet', 'It knows what you have seen',
    "The more permanently the Outer Lands have marked you, the faster this bracelet refills, a little of every primal at a "
    "time, unless you are warded against warp. It holds 90 vis.", None),
}
for key, (title, sub, first, second) in P3B.items():
    L[f'research.{NS}.{key}.title'] = title
    L[f'research.{NS}.{key}.stage_0'] = join(sub, first)
    L[f'research.{NS}.{key}.stage_1'] = second or HOW
# Shield foci: the guard stance page on the bracelet entry (docs/design/shield-foci-design.md section 1).
# Voice: the original Concilium author's second-person narrator (user's style rule, 2026-12-01).
GUARD_STANCE = ("With a shield in your off hand, a worn bracelet will cast only what needs no aim past the shield: spells that act "
                "on you or around you (Self, Aura, Cloud), what your hand can touch or raise where you stand (Touch, Wall), and "
                "Riposte, and any effect set straight on yourself. Whatever would be thrown or aimed refuses, and nothing is spent; "
                "so do the effects that read your gaze. A shield in the main hand does not hinder it.")
ONE_WORKING = ("Of the Spotlight, Warp Extraction, the Vis Conductor, Reflection and the Ethereal Manipulator, you can hold only "
               "one working open at a time, across the wand in your hand and the bracelet on your wrist.")
L[f'research.{NS}.casting_bracelets.stage_1'] = join(L[f'research.{NS}.casting_bracelets.stage_1'], GUARD_STANCE, ONE_WORKING)

# ---------------------------------------------------------------- shield foci (Riposte, Aegis, Bash)
SHIELD_RESEARCH = {
 'riposte_focus': ('Riposte', 'A blow answered',
    "You have long wondered why a shield should only ever take. Bound into it, a spell can wait - paid in full at once, sleeping "
    "in the steel until the next blow the shield stops, if only you raised it an instant before. Then it answers the one who "
    "struck, at half again its strength, and the shield pays a little more for the privilege.",
    "You build it in the focal manipulator as Riposte, then the effects. It arms you, so it wants a thaumium shield, or one of its "
    "line, in your off hand, and it casts only from a bracelet worn on the wrist. It waits as long as you set it to, from five "
    "seconds to twenty, and then the Vis is lost. A blade is always answered; an archer only within eight blocks. One answer for "
    "each raise of the shield - and a terrasteel bracelet's volley of ten leaves ten answers waiting."),
 'aegis_focus': ('Aegis', 'A ward that wants a shield',
    "You carved the runes of a shield into a spell and made them answer for a while. With the shield raised, blows from the side "
    "and from behind count as blocked, and so does magic - the shield cares little where the harm comes from, only that you "
    "stand behind it.",
    "Set on yourself, every blow it forces wears the shield twice over, unless the shield rose just in time to meet it. Through an Aura it becomes cover instead: you cast it with "
    "the shield raised, and while you hold it up you take the hits meant for nearby players and for your own pets. Its strength "
    "lasts as long as the spell is set to last, and drains only while the shield is raised; lowered, it holds for five seconds, "
    "then returns at half the pace it drained. Spent, the cover ends and will not take again until it has returned, and in any "
    "case it lapses after six times that span - casting it anew renews the span, never the strength. Each hit costs more of the "
    "shield and more Vis than the last, and the count is forgiven after five seconds without one. Where several of you cover the "
    "same companion, the nearest who can still pay takes the blow. It never stops a fall, fire, drowning, hunger or the void, and "
    "lowered it does nothing at all. It wants a thaumium shield, or one of its line, in your off hand, and casts only from a "
    "bracelet worn on the wrist."),
 'bash_focus': ('Bash', 'A shield is a door, and a door can be slammed',
    "Riposte waits for the blow; this one answers before it comes. With the shield up you throw your whole weight behind it, and "
    "the spell rides the shove - three paces forward in a heartbeat, and whatever stands in the way is thrown aside.",
    "You build it in the focal manipulator as Bash, then the effects. It casts only while the shield is raised in your off hand, "
    "and a worn bracelet allows it behind the guard. You lunge about three blocks straight ahead, level, even in mid-air, "
    "shoving whatever you pass, and as the lunge ends a quarter circle reaching out from its middle is thrown back hard. Eight "
    "creatures at most take the spell, each once; a widened spell reaches further with the last blow. Afterwards the shield "
    "drops and will not rise for a second and a half, five seconds pass before you can lunge again, and the shield wears once "
    "for every creature it strikes. Cut short, the lunge throws nothing more and leaves the shield up, though the five seconds "
    "pass all the same. Lunging out of a fall costs you half of it and ends it, but no lunge will save you from a fall that "
    "would kill you. A terrasteel bracelet throws your weight wider: a third of the circle. Where Sable's airships float, the "
    "lunge shoves any you run into, and with Sable Trees it fells a natural tree in your path the way you are going. It wants "
    "a thaumium shield, or one of its line, in your off hand, and casts only from a bracelet worn on the wrist."),
}
for key, (title, sub, first, second) in SHIELD_RESEARCH.items():
    L[f'research.{NS}.{key}.title'] = title
    L[f'research.{NS}.{key}.stage_0'] = join(sub, first)
    L[f'research.{NS}.{key}.stage_1'] = second
L[f'spell.{NS}.riposte.name'] = 'Riposte'
L[f'spell.{NS}.riposte.desc'] = 'Arms the spell in your shield. The next hit it blocks, just after you raise it, answers on the attacker at half again the power.'
L[f'spell.{NS}.bash.name'] = 'Bash'
L[f'spell.{NS}.bash.desc'] = ('With the shield raised, dashes about three blocks, shoving what it passes, then shoves everything in a '
                              'short cone from the middle of the dash as it ends, and casts the spell on each one. The shield stays down and loses 1 durability for each creature struck, and five '
                              'seconds pass before the next cast.')
L[f'spell.{NS}.aegis.name'] = 'Aegis'
L[f'spell.{NS}.aegis.desc'] = ('While their shield is raised, hits from any side and magic count as blocked, at double shield wear, or none if the shield was raised just in time. Through an Aura, cast with your shield raised, it '
                                    'covers nearby players and your pets while you hold the shield up; its strength drains while raised and returns at half pace from five seconds after you lower it.')
L[f'message.{NS}.aegis_cover_needs_raised'] = "Raise your shield to cast Aegis's cover"
L[f'message.{NS}.aegis_spent'] = 'Aegis is spent'
L[f'spell.{NS}.setting.window'] = 'Window'
L[f'spell.{NS}.setting.duration'] = 'Duration'
for part in ('riposte', 'aegis'):
    key = 'window' if part == 'riposte' else 'duration'
    for step, secs in (('s5', 5), ('s10', 10), ('s15', 15), ('s20', 20)):
        L[f'spell.{NS}.value.{part}.{key}.{step}'] = f'{secs} seconds'
L[f'effect.{NS}.aegis'] = 'Aegis'

L[f'{NS}.focus.preset'] = 'Pre-inscribed: %s'
L[f'{NS}.focus.requires'] = 'Requires research: %s'

# ---------------------------------------------------------------- phase 4
for i in range(4):
    L[f'{NS}.thaumaturge.taunt.{i}'] = o(f'tc.thaumaturge.taunt.{i}')
L[f'{NS}.thaumaturge.no_more'] = o('tc.thaumaturge.no_more')
for i in range(1, 4):
    L[f'{NS}.thaumaturge.trade.{i}'] = o(f'tc.thaumaturge.trade.{i}')
for k in ['mad_complete', 'reflection', 'thicktaint', 'windings', 'destcrystal', 'visconductor', 'positiveburst', 'impulse']:
    L[f'{NS}.tooltip.hint.{k}'] = o(f'tc.tooltip.hint.{k}').replace('§5', '')
L[f'{NS}.tooltip.nether_membrane'] = o('tc.tooltip.nether_membrane').replace('§c', '')
for e, orig in [('thaumaturge', 'Thaumaturge'), ('mad_thaumaturge', 'MadThaumaturge'), ('nether_explorer', 'NetherExplorer'),
                ('withered_botanist', 'WitheredBotanist')]:
    L[f'entity.{NS}.{e}'] = o(f'entity.ThaumicConcilium.{orig}.name')
    L[f'item.{NS}.{e}_spawn_egg'] = o(f'entity.ThaumicConcilium.{orig}.name') + ' Spawn Egg'
L[f'container.{NS}.thaumaturge'] = o('entity.ThaumicConcilium.Thaumaturge.name')
L[f'item.{NS}.nether_membrane'] = o('item.NetherMembrane.name')
L[f'item.{NS}.research_hint'] = 'Scribbled Research Notes'
L[f'research.{NS}.thaumaturges.title'] = o('tc.research_name.THAUMATURGES')
L[f'research.{NS}.thaumaturges.stage_0'] = join(o('tc.research_text.THAUMATURGES'), o('entry.thaumaturges.first'))
L[f'research.{NS}.thaumaturges.stage_1'] = join(o('entry.thaumaturges.second'),
    "Now they will talk to you. Offered something they value at the trade table (mana beans, skulls, wands, bottles o' "
    "enchanting, enchanted books) they lay out what they feel it is worth. A finished research note interests them most: "
    "in exchange they share an idea of their own.")
L[f'research.{NS}.mad_thaumaturges.title'] = o('tc.research_name.MADTHAUMATURGES')
L[f'research.{NS}.mad_thaumaturges.stage_0'] = join(o('tc.research_text.MADTHAUMATURGES'), o('entry.madthaumaturges.first'))
L[f'research.{NS}.mad_thaumaturges.stage_1'] = o('entry.madthaumaturges.second')
# The original's bestiary entry was also called "Thaumic Concilium", like the tab's root here; it takes its subtitle.
L[f'research.{NS}.fallen.title'] = o('tc.research_text.THAUMICCONCILIUM')
L[f'research.{NS}.fallen.stage_0'] = o('entry.thaumicconcilium.first')
L[f'research.{NS}.fallen.stage_1'] = join(o('entry.thaumicconcilium.second'), o('entry.thaumicconcilium.netherexplorer1'),
                                          o('entry.thaumicconcilium.netherexplorer2'))
L[f'research.{NS}.fallen.botanist'] = join(o('entry.thaumicconcilium.witheredbotanist1'), o('entry.thaumicconcilium.witheredbotanist2'))
L[f'research.{NS}.nether_membrane.title'] = o('tc.research_name.NETHER_MEMBRANE')
L[f'research.{NS}.nether_membrane.stage_0'] = join(o('tc.research_text.NETHER_MEMBRANE'), o('entry.nether_membrane.first'))
L[f'research.{NS}.nether_membrane.stage_1'] = ("Wrapping anything in the membrane at a crafting table, one item at a time, leaves it "
    "proof against fire and lava.")

# ---------------------------------------------------------------- phase 6a
L[f'block.{NS}.hex_of_predictability'] = o('tc.research_name.HEXOFPREDICTABILITY')
L[f'block.{NS}.destabilized_crystal'] = o('tile.DestabilizedCrystalBlock.name')
L[f'block.{NS}.vis_condenser'] = o('tile.VisCondenserBlock.name')
L[f'item.{NS}.void_slag'] = o('item.VoidSlag.name')
L[f'entity.{NS}.charged_wisp'] = o('entity.ThaumicConcilium.ChargedWispEntity.name')
L[f'entity.{NS}.primal_orb'] = 'Primal Orb'
L[f'message.{NS}.hex_no_vis'] = 'The hex needs %1$s ordo and %1$s terra vis in your wand'
L[f'spell.{NS}.vis_conductor.name'] = 'Vis Conductor'
L[f'spell.{NS}.vis_conductor.desc'] = ("Channel at a destabilized crystal cluster to draw its charge, then let go at a target. Letting go at "
    "nothing bursts the cluster. Dematerialization turns the charge on creatures, and an auram charge on rifts.")
L[f'spell.{NS}.setting.upgrade'] = 'Upgrade'
L[f'spell.{NS}.setting.extend'] = 'Extend'
for v, txt in [('none', 'None'), ('dematerialization', o('focus.upgrade.dematerialization.name')), ('wisp_launcher', o('focus.upgrade.wispLauncher.name'))]:
    L[f'spell.{NS}.value.vis_conductor.upgrade.{v}'] = txt
CLUSTER = ("Feed a cluster crystallized essentia by hand, one at a time: the first sets its aspect, each of that aspect "
           "adds one. It holds what it is given; break it and it is lost.")
P6A = {
 'vis_conductor_focus': (o('tc.research_name.VISCONDUCTOR'), o('tc.research_text.VISCONDUCTOR'), o('entry.visconductor.first'),
    join(o('entry.visconductor.second'), "Channeled at a destabilized crystal cluster, it draws the cluster's charge into "
    "itself. What happens when you let go depends on where you point it, and on the upgrade you set in the focal manipulator: "
    "Dematerialization, once you understand rifts, or the Wisp Launcher, which reels in a wisp and flings it, charged.")),
 'destabilized_crystal': (o('tc.research_name.DESTCRYSTAL'), o('tc.research_text.DESTCRYSTAL'), o('entry.destcrystal.first'), CLUSTER),
 'rifts': (o('tc.research_name.RIFTS'), o('tc.research_text.RIFTS'), o('entry.rifts.first'), join(o('entry.rifts.second'),
    "A rift torn from a node grows, lashes out at whatever lives near it, and taints the ground as it closes. The rifts "
    "that flux tears open are kin to it, if calmer.")),
 'dematerialization': (o('tc.research_name.DEMATUPGRADE'), o('tc.research_text.DEMATUPGRADE'), o('entry.dematupgrade.first'),
    o('focus.upgrade.dematerialization.text')),
 'vis_condenser': (o('tc.research_name.VISCONDENSER'), o('tc.research_text.VISCONDENSER'), o('entry.viscondenser.first'),
    join(o('entry.viscondenser.second'), "A signal from below sends the whole charge into a Hex of Predictability holding a "
    "rift within eight blocks. A signal from the side fires a bolt of up to sixteen vis instead. Its harm is the charge plus one, less the signal's strength, never below nothing nor above sixteen. After a side signal fires it, the condenser rests for about two seconds before another side signal can fire it, and only one side fires at a time. The signal from below is not delayed.")),
 'hex_of_predictability': (o('tc.research_name.HEXOFPREDICTABILITY'), o('tc.research_text.HEXOFPREDICTABILITY'), o('entry.hex.first'),
    join(o('entry.hex.second'), "Eight ancient stone around a bedrock block, struck with a wand (100 ordo and 100 terra): "
    "the Hex. A jarred node set on its center and struck again unseals into a young rift, chained above it. Condensers send "
    "it essentia; throw one item onto the hex and wait while the runes burn: the rift remakes it, if you know how. Void slag "
    "keeps it hot; too hot and the rift collapses.<BR>The same ring around a Barrier Stone makes a lesser hex (50 and 50). "
    "It cannot open a rift, but it calms a flux rift hanging above it: no more growth, no more taint when it closes, and it "
    "will remake things too, for twice the essentia. A rift tamed by a lesser hex never summons the Brightest One. Only a chained rift does. Keep the rift three blocks or more above the ring, or it eats what you "
    "throw.")),
}
for key, (title, sub, first, second) in P6A.items():
    L[f'research.{NS}.{key}.title'] = title
    L[f'research.{NS}.{key}.stage_0'] = join(sub, first)
    L[f'research.{NS}.{key}.stage_1'] = second

# ---------------------------------------------------------------- phase 6b (first cycle)
L[f'block.{NS}.quicksilver_reactor'] = o('tile.QuicksilverCrucible.name')
L[f'item.{NS}.thaumaturge_drum'] = o('item.ThaumaturgeDrum.name')
L[f'item.{NS}.warped_drum'] = o('item.WarpedDrum.name')
L[f'item.{NS}.polishment_device'] = o('item.PolishmentDevice.name')
L[f'item.{NS}.coagulating_eye_drops'] = o('item.CoagulatingEyeDrops.name')
L[f'entity.{NS}.quicksilver_elemental'] = o('entity.ThaumicConcilium.QuicksilverElemental.name')
L[f'item.{NS}.quicksilver_elemental_spawn_egg'] = o('entity.ThaumicConcilium.QuicksilverElemental.name') + ' Spawn Egg'
L[f'{NS}.tooltip.xylography'] = o('tc.tooltip.xylography').replace('§6§n', '')
L[f'{NS}.tooltip.polishment'] = o('tc.tooltip.polishment')
L[f'{NS}.tooltip.creative'] = o('tc.tooltip.creative').replace('§6', '')
P6B = {
 'thaumdrum': (o('tc.research_name.THAUMDRUM'), o('tc.research_text.THAUMDRUM'), o('entry.thaumdrum.first'),
    "Hold the use key to play it: a bass beat two and a half times a second, and every one and a half seconds a wisp "
    "of a random primal aspect answers the call, until sixteen roam within sixty-four blocks. They are not grateful."),
 'warpdrum': (o('tc.research_name.WARPDRUM'), o('tc.research_text.WARPDRUM'), o('entry.warpdrum.first'),
    "Throw a Thaumaturge's Drum onto a Hex of Predictability whose rift holds 128 sensus, 128 perditio, 64 cognitio, 64 bestia "
    "and 64 vitium. Played, the Warped Drum calls a harmless mind spider every half second, up to sixteen within thirty-two blocks."),
 'xylography': (o('tc.research_name.XYLOGRAPHY'), o('tc.research_text.XYLOGRAPHY'), o('entry.xylography.first'), None),
 'quicksilver_reactor': (o('tc.research_name.QUICKSILVERCRUCIBLE'), o('tc.research_text.QUICKSILVERCRUCIBLE'),
    o('entry.quicksilvercrucible.first'),
    join(o('entry.quicksilvercrucible.second').replace('no more than two blocks away', 'within eight blocks'),
         "Throw quicksilver into the reactor to feed it (each fraction is two points of permutatio, up to sixty-four); a redstone "
         "signal pauses it, and a comparator reads how full it is. Creatures standing in the mercury are burned.")),
}
for key, (title, sub, first, second) in P6B.items():
    L[f'research.{NS}.{key}.title'] = title
    L[f'research.{NS}.{key}.stage_0'] = join(sub, first)
    if second:
        L[f'research.{NS}.{key}.stage_1'] = second

# ---------------------------------------------------------------- phase 6b (second cycle)
L[f'item.{NS}.astral_monitor'] = o('item.AstralMonitor.name')
L[f'block.{NS}.lithographer'] = o('tile.Lithographer.name')
L[f'container.{NS}.astral_monitor'] = o('item.AstralMonitor.name')
L[f'container.{NS}.lithographer'] = o('tile.Lithographer.name')
L[f'{NS}.tooltip.monitor'] = o('tc.tooltip.monitor').replace('§9', '')
L[f'message.{NS}.lithographer_no_vis'] = 'The Lithographer needs 100 ignis, 100 ordo, 50 aqua and 100 aer vis in your wand'
P6B2 = {
 'astral_monitor': (o('tc.research_name.ASTRALMONITOR'), o('tc.research_text.ASTRALMONITOR'), o('entry.astralmonitor.first'),
    join(o('entry.astralmonitor.second'), o('entry.astralmonitor.third'),
         "Throw a Thaumometer onto a Hex of Predictability whose rift holds 128 sensus, 128 vacuos and 64 cognitio. Sneak and "
         "use the monitor to open its slot, which takes a xylographed wand; held in the main hand it reads that player's "
         "health, mana (with Botania) and runic shielding every half second and shows them as constellation glyphs over its screen. With Neo Vitae it also reads blood, the soul network of the best blood orb the member carries.")),
 'lithographer': (o('tc.research_name.LITHOGRAPHER'), o('tc.research_text.LITHOGRAPHER'), o('entry.lithographer.first'),
    join(o('entry.lithographer.second'),
         "Build it with a wand (100 ignis, 100 ordo, 50 aqua, 100 aer): over the head of a bed set a thaumium block, with a block "
         "of gold either side of it and either side of the bed, in a line along one axis; stand an Alchemical Construct on the "
         "thaumium block and strike it with the wand. The Lithographer takes the thaumium block's place. Four Astral Monitors "
         "that are watching someone go in its slots. A redstone signal starts it: it needs a Vis Condenser directly above it, "
         "a destabilized crystal of sensus holding at least 32 above that, and someone asleep in the bed.",
         "Coagulating Eye Drops (a phial of sensus, four perditio, two sensus, two victus in a crucible) switch the sight off and on again.")),
}
for key, (title, sub, first, second) in P6B2.items():
    L[f'research.{NS}.{key}.title'] = title
    L[f'research.{NS}.{key}.stage_0'] = join(sub, first)
    L[f'research.{NS}.{key}.stage_1'] = second

# ---------------------------------------------------------------- phase 6c (first cycle): the Aura Cores moved to the Gadomancy mod (0.18.0)

# ---------------------------------------------------------------- phase 6c (second cycle): Gem of Rifts, Terra-cast Gem, Causal Bouillon
L[f'item.{NS}.inert_rift_gem'] = o('item.RiftGemInert.name')
L[f'item.{NS}.rift_gem'] = o('item.RiftGem.name')
L[f'item.{NS}.inert_terra_cast_gem'] = o('item.TerraGemInert.name')
L[f'item.{NS}.terra_cast_gem'] = o('item.TerraGem.name')
L[f'block.{NS}.void_reality'] = o('tile.VoidRealityBlock.name')
L[f'{NS}.tooltip.gem_cost'] = 'Vis cost:'
L[f'{NS}.tooltip.riftgem'] = o('tc.tooltip.riftgem').replace('§9', '')
L[f'{NS}.tooltip.riftgem.inflate'] = o('tc.tooltip.riftgem.inflate').replace('§e', '')
L[f'{NS}.tooltip.riftgem.deflate'] = o('tc.tooltip.riftgem.deflate').replace('§e', '')
L[f'{NS}.tooltip.terragem'] = o('tc.tooltip.terragem').replace('§9', '')
L['death.attack.%s.void_reality' % NS] = '%1$s was lost to the Void Reality'
L[f'research.{NS}.rift_gem.title'] = o('tc.research_name.RIFTGEM')
L[f'research.{NS}.rift_gem.stage_0'] = join(o('tc.research_text.RIFTGEM'), o('entry.riftgem.first'), o('entry.riftgem.second'))
L[f'research.{NS}.rift_gem.stage_1'] = join(
    o('entry.riftgem.third'), o('entry.riftgem.fourth'),
    "Hold the use key with the gem in your hand and a wand at your belt holding ten perditio and ten aer; every four seconds, "
    "where no other rift is within sixteen blocks, it opens a rift that lives about ten seconds. Step into it with the gem in your "
    "main hand to enter the Causal Bouillon at the same x and z; step into another rift there to leave, at ten times (or, with the "
    "space deflated, a tenth of) your x and z, to a safe surface. Shift + use cycles the casts. The gem is made by infusion from an "
    "entropy aura core, and woken by throwing it onto a Hex of Predictability whose rift holds 128 motus, 128 perditio, 128 vitreus, "
    "128 vacuos and 64 auram. Crafting it with a Terra-cast Gem that holds a cast adds the cast (sixteen at most).")
L[f'research.{NS}.terra_cast_gem.title'] = o('tc.research_name.TERRACAST')
L[f'research.{NS}.terra_cast_gem.stage_0'] = join(o('tc.research_text.TERRACAST'), o('entry.terracast.first'), o('entry.terracast.second'))
L[f'research.{NS}.terra_cast_gem.stage_1'] = join(
    "Hold the use key on a solid block that holds terra (ten terra and ten aer from a wand at your belt). The block "
    "vanishes without a drop and the gem remembers it and your dimension. The gem is made by infusion from an earth aura core, and "
    "woken by throwing it onto a Hex of Predictability whose rift holds 128 motus, 128 perditio, 128 vitreus, 128 cognitio and 64 auram.")

# ---------------------------------------------------------------- phase 6c (third cycle): the Brightest One
L[f'entity.{NS}.brightest_one'] = o('entity.ThaumicConcilium.BrightestOne.name')
L[f'research.{NS}.brightest_one.title'] = o('tc.research_name.BRIGHTESTONE')
L[f'research.{NS}.brightest_one.stage_0'] = join(o('tc.research_text.BRIGHTESTONE'), o('entry.brightestone.first'))
L[f'research.{NS}.brightest_one.stage_1'] = join(o('entry.brightestone.second'),
    "A charged wisp (from the Vis Conductor with the wisp launcher), flung into a chained rift on a Hex of Predictability, turns the rift "
    "interdimensional and collapses it, and the Brightest One is born from it. It cannot be hurt, though every charged wisp that "
    "reaches it changes its aspect and costs it one of its fifteen health.")

# ---------------------------------------------------------------- phase 5a (first cycle): primal arrows (Thaumcraft 4 mechanics, port text)
PA = {'aer': 'Aer', 'ignis': 'Ignis', 'aqua': 'Aqua', 'terra': 'Terra', 'ordo': 'Ordo', 'perditio': 'Perditio'}
PA_TIP = {
    'aer': 'Magic damage that ignores armour',
    'ignis': 'Sets the target alight for five more seconds',
    'aqua': 'Slows the target (V, 10 s) and never ignites',
    'terra': 'Hits half as hard again and knocks back further',
    'ordo': 'Weakens the target (V, 10 s); magic damage that ignores armour; hits softer',
    'perditio': 'Withers the target (5 s); hits softer',
}
for k, n in PA.items():
    L[f'item.{NS}.primal_arrow_{k}'] = f'{n} Arrow'
    L[f'{NS}.tooltip.primal_arrow.{k}'] = PA_TIP[k]
L[f'entity.{NS}.primal_arrow'] = 'Primal Arrow'
L[f'death.attack.{NS}.air_arrow'] = '%1$s was torn apart by a gale arrow'
L[f'death.attack.{NS}.air_arrow.player'] = '%1$s was torn apart by a gale arrow from %2$s'
L[f'death.attack.{NS}.fire_arrow'] = '%1$s was burnt by a fire arrow'
L[f'death.attack.{NS}.fire_arrow.player'] = '%1$s was burnt by a fire arrow from %2$s'
L[f'death.attack.{NS}.order_arrow'] = '%1$s was unravelled by an arrow of order'
L[f'death.attack.{NS}.order_arrow.player'] = '%1$s was unravelled by an arrow of order from %2$s'
L[f'research.{NS}.primal_arrows.title'] = 'Primal Arrows'
L[f'research.{NS}.primal_arrows.stage_0'] = join('Arrows with a crystal heart',
    "A crystal of a primal, set in the head of an ordinary arrow, makes the arrow carry that primal with it. Six kinds are possible, "
    "one for each primal. They fly half as fast again as a plain arrow drawn the same, and any bow or crossbow will take them.")
L[f'research.{NS}.primal_arrows.stage_1'] = join(
    "Aer and Ordo arrows strike as magic and pass through armor; Ordo also saps the target's strength for ten seconds, but hits "
    "a fifth softer than a plain arrow. Ignis arrows burn, adding five seconds of fire to anything they hit (but never endermen), "
    "and Aqua arrows chill the target to a crawl for ten seconds and will not set it alight.",
    "Terra arrows hit half as hard again, and when a player shot them they knock the target back like an extra level of Punch. "
    "Perditio arrows wither what they hit for five seconds and also hit a fifth softer than a plain arrow.",
    "Eight arrows of one kind are made at an arcane workbench from an arrow in every slot but the middle, which takes an "
    "essentia crystal of that primal, and cost eight vis of the primal. Infinity does not make them free. A player's own arrows can be picked up again.")

# ---------------------------------------------------------------- phase 5a (second cycle): the Crimson Paladin, Archer and Ranger
for e, orig in (('crimson_paladin', 'CrimsonPaladin'), ('crimson_archer', 'CrimsonArcher'), ('crimson_ranger', 'CrimsonRanger')):
    L[f'entity.{NS}.{e}'] = o(f'entity.ThaumicConcilium.{orig}.name')
    L[f'item.{NS}.{e}_spawn_egg'] = o(f'entity.ThaumicConcilium.{orig}.name') + ' Spawn Egg'
L[f'entity.{NS}.crimson_bulwark'] = 'Crimson Bulwark'
L[f'item.{NS}.crimson_bulwark_spawn_egg'] = 'Crimson Bulwark Spawn Egg'
L[f'entity.{NS}.crimson_bard'] = 'Crimson Bard'
L[f'item.{NS}.crimson_bard_spawn_egg'] = 'Crimson Bard Spawn Egg'
L[f'research.{NS}.crimson_bulwark.title'] = 'Crimson Bulwark'
L[f'research.{NS}.crimson_bulwark.stage_0'] = (
    'Some of the crimson paladins carry a thaumic shield, and they use it well. When you close in, the paladin raises the '
    'shield, and the shield then covers it from every side; walking round behind it gains you nothing. A blow that lands '
    'on the raised shield is answered at once with a bolt that throws you back, and soon after a landed block it follows '
    'with a bolt of fire. At a distance it casts fire instead. <BR>You have been shown that a shield can carry a focus. '
    'The thing is not a trick of the crimson alone, and a shield of your own may be taught the same arts.')
L[f'research.{NS}.crimson_bard.title'] = 'Crimson Bard'
L[f'research.{NS}.crimson_bard.stage_0'] = (
    'Some of the crimson clerics have taken up a drum. The one that carries it keeps its distance and plays, and it will not '
    'close with you. On each beat the crimson near it move faster and shrug off blows, while you are slowed, as though the '
    'air had thickened about you. It strikes with the drum only when you corner it, and then but weakly. Silence the '
    'drummer first, and the rest fight as they did before. <BR>You have been shown where the crimson learned the beat. They '
    'play the drum; they did not invent it. The thaumaturge\'s drum is older than they, and its own research tells how it is made.')
L[f'entity.{NS}.fae'] = 'Small Folk'
L[f'item.{NS}.fae_spawn_egg'] = 'Small Folk Spawn Egg'
L[f'entity.{NS}.fae_cage'] = 'Fae Cage'
L[f'item.{NS}.fae_caravan_spawner'] = 'Fae Caravan'
L[f'item.{NS}.fae_caravan_spawner.desc'] = 'Creative only'
# C4c part 1: the Tally Knot and the Cut Thread (our own text)
L[f'item.{NS}.tally_knot'] = 'Tally Knot'
L[f'item.{NS}.cut_thread'] = 'Cut Thread'
L[f'{NS}.tooltip.knot_owner'] = 'Tied for %s'
L[f'{NS}.tooltip.knot_resting'] = 'Resting'
L[f'{NS}.tooltip.knot_frayed'] = 'Frayed'
L[f'{NS}.tooltip.cut_thread'] = 'A keepsake. It calls nothing.'
L[f'research.{NS}.fae.title'] = 'Small Folk'
L[f'research.{NS}.fae.stage_0'] = (
    'The crimson keep small folk in cages, and where the cult passes they carry them. Each is a living wellspring of vis: it '
    'draws the aura in, spends it on small wards and bolts, and gives some of it back to the air about it. <BR>A small one '
    'freed while one of its captors still lives will stay with whoever freed it for a day, following and warding. At '
    'the day\'s end, or when you send it away, it leaves and ties a Tally Knot for its friend. One that dies in that day leaves '
    'only a cut thread. <BR>Raised, the knot calls one of the Small Folk for a short while, for a share of the land\'s vis '
    'and a small sweet gift of food. It will not answer where the land is thin, where the cult is near, or when you have '
    'nothing to give, and it rests between calls. A small one killed while called leaves the knot frayed for a day.')
L[f'entity.{NS}.crimson_orb'] =o('entity.ThaumicConcilium.CrimsonOrbEntity.name')
L[f'entity.{NS}.ethereal_shackles'] = 'Ethereal Shackles'

# cycle 3: the portal and the Pontifex (the original's name is a format string "Pontifex %s the %d"; ours drops the champion modifier)
L[f'entity.{NS}.lesser_crimson_portal'] = o('entity.ThaumicConcilium.LesserPortal.name')
L[f'item.{NS}.lesser_crimson_portal_spawn_egg'] = o('entity.ThaumicConcilium.LesserPortal.name') + ' Spawn Egg'
L[f'entity.{NS}.crimson_pontifex'] = 'Crimson Pontifex'
L[f'item.{NS}.crimson_pontifex_spawn_egg'] = 'Crimson Pontifex Spawn Egg'
L[f'message.{NS}.pontifex_enrage'] = '%s is enraged!'

# cycle 4a: Crimson Annales and the two research entries
L[f'item.{NS}.crimson_annales'] = o('item.CrimsonAnnales.name')
L[f'message.{NS}.annales_unclear'] = o('tc.tooltip.book.2')
L[f'research.{NS}.crimson_annales.title'] = o('tc.research_name.CRIMSONANNALES')
L[f'research.{NS}.crimson_annales.stage_0'] = join(o('tc.research_text.CRIMSONANNALES'), o('entry.crimsonannales.first'))
L[f'research.{NS}.crimson_annales.stage_1'] = o('entry.crimsonannales.second')
L[f'research.{NS}.crimson_pontifex.title'] = o('tc.research_name.CRIMSONPONTIFEX')
L[f'research.{NS}.crimson_pontifex.stage_0'] = join(o('tc.research_text.CRIMSONPONTIFEX'), o('entry.crimsonpontifex.first'),
    "With this knowledge, a Crimson Rites thrown into a chained rift is not wasted. The rift swallows it, turns on itself and "
    "collapses, and a Lesser Crimson Portal that will not stop until it has brought the Pontifex through opens in its place.")

# cycle 4b: the Pontifex's hammer and robe
L[f'item.{NS}.gilded_crimson_helm'] = 'Gilded Crimson Helm'
L[f'item.{NS}.pontifex_hammer'] = o('item.PontifexHammer.name')
L[f'item.{NS}.pontifex_helm'] = o('item.ItemPontifexRobeHead.name')
L[f'item.{NS}.pontifex_chest'] = o('item.ItemPontifexRobeChest.name')
L[f'item.{NS}.pontifex_legs'] = o('item.ItemPontifexRobeLegs.name')
L[f'item.{NS}.pontifex_boots'] = o('item.ItemPontifexRobeFeet.name')
L[f'item.{NS}.pontifex_hammer.desc'] = 'Hold use to drain the life of everything within six blocks'
L[f'item.{NS}.pontifex_robe.desc'] = 'Full set: press the toggle key to let go of your body. Cultists will not hunt you. Can be dyed'
L[f'key.{NS}.pontifex_toggle'] = "Toggle Pontifex's Robe"
L[f'research.{NS}.pontifex_hammer.title'] = o('tc.research_name.PONTIFEXHAMMER')
L[f'research.{NS}.pontifex_hammer.stage_0'] = join(o('tc.research_text.PONTIFEXHAMMER'), o('entry.pontifexhammer.first'))
L[f'research.{NS}.pontifex_hammer.stage_1'] = "Infused on a Crimson Blade with gold, void metal, thaumium and void seeds. Hold the use button: everything living within six blocks loses health and you gain it."
L[f'research.{NS}.pontifex_robe.title'] = o('tc.research_name.PONTIFEXROBE')
L[f'research.{NS}.pontifex_robe.stage_0'] = join(o('tc.research_text.PONTIFEXROBE'), o('entry.pontifexrobe.first'))
L[f'research.{NS}.pontifex_robe.stage_1'] = join(o('entry.pontifexrobe.second'),
    "Each piece is made by throwing a Crimson Robe piece (helm, robe, legs, boots) onto a hex whose chained rift holds the essentia.")
L[f'research.{NS}.crimson_initiation.title'] = o('tc.research_name.CRIMSONINITIATION')
L[f'research.{NS}.crimson_initiation.stage_0'] = join(o('tc.research_text.CRIMSONINITIATION'), o('entry.crimsonimitiation.first'),
    "Tainted Magic's crystal dagger is not in this pack, and the Cult's own dagger will take its place. In the full vestments, "
    "right-click a Mad Thaumaturge with it and it is made a Crimson Knight, Cleric or Paladin.")
L[f'{NS}.tooltip.hint.pontifexhammer'] = 'The weapon of the Pontifex: a hammer that drinks life. Its making is set down here...'
L[f'{NS}.tooltip.hint.pontifexrobe'] = 'The vestments of the Pontifex, and how the Cult came to fear them. The method is set down here...'
L[f'{NS}.tooltip.hint.materialpeeler'] = 'Where did the Pontifex go? These notes say how to follow...'

# phase 5b cycle 2: the Peeler of Matter
L[f'entity.{NS}.material_peeler'] = o('entity.ThaumicConcilium.MaterialPeeler.name')
L[f'research.{NS}.material_peeler.title'] = o('tc.research_name.MATERIALPEELER')
L[f'research.{NS}.material_peeler.stage_0'] = join(o('tc.research_text.MATERIALPEELER'), o('entry.materialpeeler.first'))
L[f'research.{NS}.material_peeler.stage_1'] = join(o('entry.materialpeeler.second'),
    "Throw a Primordial Life into a chained rift above a Hex of Predictability. The rift swallows it, collapses, and leaves a "
    "Peeler hanging two blocks above the hex. Touching it every second flips you between flesh and ethereal and makes you sick, unless "
    "the Pontifex's robe is what holds you ethereal. While it hangs there, a wand will not tear a new rift from a jarred node on that hex.")

# phase 5b cycle 3: the Flesh Crucible
L[f'block.{NS}.flesh_crucible'] = o('tile.FleshCrucible.name')
L[f'research.{NS}.flesh_crucible.title'] = o('tc.research_name.FLESHCRUCIBLE')
L[f'research.{NS}.flesh_crucible.stage_0'] = join(o('tc.research_text.FLESHCRUCIBLE'), o('entry.fleshcrucible.first'))
L[f'research.{NS}.flesh_crucible.stage_1'] = (
    "Infused on a Quicksilver Reactor with a nether shard, three Crimson Plating, a bright nitor and three Primordial Motes. "
    "The motes are broken from a Primordial Pearl at an arcane workbench: three from each pearl, which comes back one wear step on. "
    "Stand in it carrying flesh and it takes one flesh from you every moment, one point of what it holds for each, up to sixty-four. "
    "Feed it by herding a Mad Thaumaturge into it: each is dissolved for two points, up to sixty-four, and the basin remains a Flesh Crucible. "
    "Anything else that stands in it is burned, a little every half second. A redstone signal quiets it.")

# phase 5b trunk: the Crimson Dagger, Crimson Blood, Crimson Plating, Primordial Mote (our own text)
L[f'item.{NS}.crimson_dagger'] = 'Crimson Dagger'
L[f'item.{NS}.crimson_blood'] = 'Crimson Blood'
L[f'item.{NS}.crimson_plating'] = 'Crimson Plating'
L[f'item.{NS}.primordial_mote'] = 'Primordial Mote'
L[f'{NS}.tooltip.crimson_dagger'] = ('Hold right-click to raise it. Raised, with Death Gaze, it stills the lesser cultists you look at. '
                                     'Then stab: the wound bleeds. With Neo Vitae, sneak and right-click to cut your own hand for an Ara Vitae.')
L[f'message.{NS}.dagger_no_vitae'] = 'The dagger has nothing to bleed into'
L[f'message.{NS}.dagger_no_altar'] = 'No Ara Vitae within reach'
L[f'death.attack.{NS}.binding'] = '%1$s was drunk dry by the chain'
L[f'message.{NS}.binding_demand'] = 'The chain wants %s'
L[f'message.{NS}.binding_fed'] = 'The chain is fed'
L[f'message.{NS}.binding_unbound'] = 'The Rites was never bound: nothing is signed'
L[f'message.{NS}.binding_miss'] = 'The chain bites: it was not fed'
L[f'message.{NS}.binding_open'] = 'The chain binds you. Feed it on a spare pedestal'
L[f'message.{NS}.binding_snap.health'] = 'The chain snaps: you have given all you can. The rite finishes, and the Raid answers'
L[f'message.{NS}.binding_snap.away'] = 'The chain snaps: you strayed too far. The rite finishes, and the Raid answers'
L[f'message.{NS}.binding_snap.other'] = 'The chain snaps. The rite finishes, and the Raid answers'
L[f'message.{NS}.binding_yank'] = 'The chain tightens'
L[f'message.{NS}.raid_champion'] = 'Raid Champion'
L[f'message.{NS}.raid_champion_took'] = 'The Raid Champion takes the dagger from %s'
L[f'effect.{NS}.bleed'] = 'Bleed'
L[f'effect.{NS}.stunned'] = 'Stunned'
L[f'research.{NS}.crimson_initiation.stage_0'] = join(L[f'research.{NS}.crimson_initiation.stage_0'],
    "The Cult's own dagger is infused at the center of the Crimson Rites, with a brain, two tallow, a phial, a bone and a void sword in the ring. "
    "When it, or the bleeding it leaves, kills one of the Cult, a drop of Crimson Blood falls, and that blood is what the Cult's plating "
    "is made of: infuse an iron block with Crimson Blood and gold nuggets.")

# phase 5b cycle 4: the Crimson Raid
L[f'spell.{NS}.crimson_raid.name'] = o('am2.spell.crimson_raid')
L[f'spell.{NS}.crimson_raid.desc'] = o('am2.entry.crimson_raid')
L[f'research.{NS}.crimson_raid.title'] = o('tc.research_name.CRIMSONRAID')
L[f'research.{NS}.crimson_raid.stage_0'] = join(o('tc.research_text.CRIMSONRAID'), o('entry.crimsonraid.first').replace(
    '<BR>Refer to Arcane Compendium for details on casting.', ''))
L[f'research.{NS}.crimson_raid.stage_1'] = (
    "Here: a spell part for the focal manipulator, an effect. Where the spell lands, a caster in the full Pontifex Robe opens a Lesser "
    "Crimson Portal that is theirs and closes by itself after twenty seconds; its cultists ignore the robe's wearer. Only one portal "
    "of yours may stand at a time. Without the robe the cast is spent and nothing opens.")

# cycle 5: the Arcane Levitator (our own text; Thaumcraft 4's levitator is mechanics only)
L[f'block.{NS}.arcane_levitator'] = 'Sanguine Levitator'
L[f'block.{NS}.arcane_levitator.desc'] = 'Lifts what stands above it. Sneak to settle. Stack them for height; redstone switches it off'
L[f'research.{NS}.arcane_levitator.title'] = 'Sanguine Levitator'
L[f'research.{NS}.arcane_levitator.stage_0'] = join('Rising on a breath',
    'The cult does not trust its lifters to wood. This one is coursed black stone bound in Crimson Plating, with a nitor sealed beneath a gold-ringed iris. Bound air rises through the iris, and anything above it, a dropped item, a beast or yourself, is carried up the column. While it runs, the iris and the two small ports glow a deep ruby, and a thin red haze hangs in the column.')
L[f'research.{NS}.arcane_levitator.stage_1'] = join(
    'The column is ten blocks tall and ends at the first solid block. Levitators set one above another add ten blocks for each lifter, up to eight lifters. Sneaking settles you gently. Redstone on the levitator, or on the block above it, switches it off.')

# ---------------------------------------------------------------- phase 8-4: Protobody, Protolimb, Solid Void
# (before the polishment block below, which reads the Protobody's stage_1). The original's first page opens with a stray capital Pe (an
# encoding slip); dropped. The second sentence of stage_1 is port-only: the original book never said how the Protobody is used.
L[f'item.{NS}.protobody'] = o('item.Protobody.name')
L[f'block.{NS}.solid_void'] = o('tile.SolidVoid.name')
L[f'entity.{NS}.protolimb'] = o('entity.ThaumicConcilium.Protolimb.name')
L[f'entity.{NS}.protobody_item'] = o('item.Protobody.name')
L[f'research.{NS}.protobody.title'] = o('tc.research_name.PROTOBODY')
L[f'research.{NS}.protobody.stage_0'] = join(o('tc.research_text.PROTOBODY'), o('entry.protobody.first').lstrip('П'))
L[f'research.{NS}.protobody.stage_1'] = join(o('entry.protobody.second'),
    "Let the Protobody fall into the Void, far below the world's floor: it shatters into six Protolimbs, which drift about and shy away from you. "
    "Let each touch you and it is absorbed.")
L[f'research.{NS}.solid_void.title'] = o('tc.research_name.SOLIDVOID')
L[f'research.{NS}.solid_void.stage_0'] = join(o('tc.research_text.SOLIDVOID'), o('entry.solidvoid.first'))

# ---------------------------------------------------------------- phase 6b (third cycle): polished infusions
# Thaumaturge's book has no page type for the original's "Polished Infusion" page, so the recipe stage says it in words.
# Polishment files are named after their research entry (gen_phase6b_data.py).
import glob
def aspect_name(a):
    return a.split(':')[1].capitalize()
L['message.%s.polishment_failed' % NS] = 'The infusion unravels: it needed a polished draw from a crystal'
L['tooltip.%s.polished_infusion' % NS] = 'Polished Infusion: %s %s'
for f in sorted(glob.glob(f'src/main/resources/data/{NS}/{NS}/polishment/*.json')):
    pol = json.load(open(f, encoding='utf-8'))
    key = os.path.basename(f)[:-5]
    L[f'research.{NS}.{key}.stage_1'] = join(L[f'research.{NS}.{key}.stage_1'],
        f"Polished Infusion: needs {pol['amount']} {aspect_name(pol['aspect'])} drawn from a Destabilized Crystal with a Vis Conductor, "
        "held as the infusion completes; without it the result is lost.")

# S3-1: the book page headers (client/mixin ConciliumRecipePageMixin): original tc.crafting.polishment / tc.crafting.chainedrift.
L[f'gui.{NS}.polished_infusion'] = o('tc.crafting.polishment')
L[f'gui.{NS}.void_permeation'] = o('tc.crafting.chainedrift')

# ---------------------------------------------------------------- phase 7 (first cycle): the Valet seal
# Original: tc.research_name.VALETCORE, tc.research_text.VALETCORE, entry.valetcore.first (golem core, markers and slips of paper).
L[f'item.{NS}.seal_valet'] = 'Control Seal: Valet'
L[f'research.{NS}.valet_seal.title'] = 'Control Seal: Valet'
L[f'research.{NS}.valet_seal.stage_0'] = o('tc.research_text.VALETCORE')
L[f'research.{NS}.valet_seal.stage_1'] = join(o('entry.valetcore.first'),
    "Here the golem needs no marker: the seal itself is the point of responsibility. Put the tool in its first filter slot (as on the Use seal) "
    "and, in the second, any item renamed in an anvil: its name is the command. Say exactly that name in chat (case and spaces count) "
    "and every one of your Valet seals within 32 blocks wakes for ten seconds; a golem with the right tool clicks once, then the seal "
    "sleeps again. A golem bell renamed in an anvil and rung in the air says its name silently. Only the seal's owner can wake it.")

# ---------------------------------------------------------------- phase 7 (second cycle): the Vengeful Golem
L[f'entity.{NS}.vengeful_golem'] = o('entity.ThaumicConcilium.VengefulGolem.name')
L[f'item.{NS}.vengeful_golem_spawn_egg'] = o('entity.ThaumicConcilium.VengefulGolem.name') + ' Spawn Egg'
for i in range(4):
    L[f'{NS}.golem.taunt.{i}'] = o(f'tc.golem.taunt.{i}')
L[f'research.{NS}.fallen.vengeful'] = o('entry.thaumicconcilium.vengefulgolem1')

# ---------------------------------------------------------------- phase 8 (first cycle): the Assistant seal, the Bydlo chain's research, the Golem Bydlo
import re as _re
def clean(k):
    """Original page text without the TC4 page images and the section sign formatting."""
    return _re.sub(r'\s+', ' ', _re.sub(r'<IMG>.*?</IMG>', '', o(k)).replace('§n', '').replace('§r', '')).strip()
L[f'item.{NS}.seal_assistant'] = 'Control Seal: Assistant'
L[f'gui.{NS}.seal.setting.only_weakened'] = 'Only weakened prey'
L[f'gui.{NS}.seal.setting.hostile_too'] = 'Hostile creatures too'
L[f'research.{NS}.assistant_seal.title'] = o('tc.research_name.ASSISTANCECORE')
L[f'research.{NS}.assistant_seal.stage_0'] = o('tc.research_text.ASSISTANCECORE')
L[f'research.{NS}.assistant_seal.stage_1'] = join(o('entry.assistancecore.first'),
    "In the first filter slots (nine) put blood samples of the creatures you want: the golem then jars only those species. " + clean('entry.assistancecore.second'),
    "With the Entropy Upgrade unlocked, switch on <Hostile creatures too> and the golem will try to put aggressive creatures in the jar as well. " + clean('entry.assistancecore.third').split('Unlocked')[1].strip(),
    "With the Order Upgrade unlocked, switch on <Only weakened prey> and the golem will only put into jars creatures already weak enough to do so. " + clean('entry.assistancecore.fourth').split('Unlocked')[1].strip(),
    "The seal is the golem's point of work, with an area as the Butcher's: the golem must carry an empty warded jar (a Provider seal on a chest of them will do), "
    "hits its quarry until its next blow would finish it, puts the creature in the jar instead and drops the filled jar at its feet. Players, other golems and bosses "
    "are never jarred.")
L[f'research.{NS}.thaumic_horizons.title'] = o('tc.research_name.TCHORIZONS')
L[f'research.{NS}.thaumic_horizons.stage_0'] = o('entry.tchorizons.first')
L[f'research.{NS}.brain_littering.title'] = o('tc.research_name.BRAINLITTERING')
L[f'research.{NS}.brain_littering.stage_0'] = o('tc.research_text.BRAINLITTERING')
L[f'research.{NS}.brain_littering.stage_1'] = join(o('entry.brainlittering.first'), o('entry.brainlittering.second'))
L[f'research.{NS}.buff_golem.title'] = o('tc.research_name.BUFFGOLEM')
L[f'research.{NS}.buff_golem.stage_0'] = o('tc.research_text.BUFFGOLEM')
L[f'research.{NS}.buff_golem.stage_1'] = join(o('entry.buffgolem.first'), o('entry.buffgolem.second'), o('entry.buffgolem.third'), o('entry.buffgolem.fourth'),
    "Anyone can climb on the golem's shoulder (use it, not sneaking): you steer it, it walks at your look and only a little to the side. With a wand in your hand, "
    "left-click to command its arms.")
L[f'research.{NS}.buff_golem.addendum_0'] = "Wand Focus Control: " + clean('entry.buffgolem.fifth') + " Here the focus must hold the Break part; its Fortune and Silk Touch apply, and what the golem may not break (a protected block) it leaves."
L[f'research.{NS}.buff_golem.addendum_1'] = "Wand Focus Control: " + clean('entry.buffgolem.sixth') + " It spares its rider, other players and tamed creatures."
L[f'entity.{NS}.golem_bydlo'] = o('entity.ThaumicConcilium.GolemBydlo.name')
L[f'item.{NS}.golem_bydlo_spawn_egg'] = o('entity.ThaumicConcilium.GolemBydlo.name') + ' Spawn Egg'

# ---------------------------------------------------------------- phase 8-5: the sin pylon effects' research keys (original lines joined into one sentence)
for _ns, _path, _orig, _title in [('forbiddenmagic', 'desidia', 'desidia', 'Desidia'), ('forbiddenmagic', 'gula', 'gula', 'Gula'),
        ('thaumadditions', 'infernum', 'infernus', 'Infernum'), ('forbiddenmagic', 'invidia', 'invidia', 'Invidia'),
        ('forbiddenmagic', 'ira', 'ira', 'Ira'), ('forbiddenmagic', 'luxuria', 'luxuria', 'Luxuria'), ('forbiddenmagic', 'superbia', 'superbia', 'Superbia')]:
    _lines = [old[f'gadomancy.aura.effect.{_orig}_{n}'] for n in range(3) if f'gadomancy.aura.effect.{_orig}_{n}' in old]
    L[f'research.gadomancy.aura/{_ns}/{_path}.title'] = _title
    L[f'research.gadomancy.aura/{_ns}/{_path}.stage_0'] = ' '.join(_lines) + '.'

# ---------------------------------------------------------------- per-cycle lang files (second builder lane)
# tools/gen_<phase>_c<N>.py may define a module-level LANG dict; its keys are merged here, so two lanes never edit this
# file's text at the same place. The cycle file is imported (not run as __main__): put its data generation under
# `if __name__ == '__main__':`. A key already defined (here or by another cycle file) with different text is an error.
import importlib.util, re, sys
def _cycle_key(name):
    m = re.match(r'gen_(.+)_c(\d+)\.py$', name)
    return (m.group(1), int(m.group(2))) if m else None
_here = os.path.join(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, _here)   # a cycle file may use genlib
for _name in sorted((n for n in os.listdir(_here) if _cycle_key(n)), key=_cycle_key):
    _spec = importlib.util.spec_from_file_location('cyclelang_' + _name[:-3], os.path.join(_here, _name))
    _mod = importlib.util.module_from_spec(_spec)
    _spec.loader.exec_module(_mod)
    for _k, _v in getattr(_mod, 'LANG', {}).items():
        if _k in L and L[_k] != _v:
            raise SystemExit(f'{_name}: lang key {_k} is already defined with different text')
        L[_k] = _v

out = f'src/main/resources/assets/{NS}/lang/en_us.json'
os.makedirs(os.path.dirname(out), exist_ok=True)
json.dump(dict(sorted(L.items())), open(out, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
print(len(L), 'keys')
