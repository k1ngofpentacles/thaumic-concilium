package dev.movingcastle.thaumicconcilium;

import dev.movingcastle.thaumicconcilium.network.TCNetwork;
import dev.movingcastle.thaumicconcilium.registry.TCArmorMaterials;
import dev.movingcastle.thaumicconcilium.registry.TCCreativeTabs;
import dev.movingcastle.thaumicconcilium.registry.TCDataComponents;
import dev.movingcastle.thaumicconcilium.registry.TCEntities;
import dev.movingcastle.thaumicconcilium.registry.TCItems;
import dev.movingcastle.thaumicconcilium.registry.TCSounds;
import dev.movingcastle.thaumicconcilium.registry.TCSpellBehaviors;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Thaumic Concilium, ported to NeoForge 1.21.1 on top of Thaumaturge.
 * <p>
 * The original (Ilya3000, Forge 1.7.10, WTFPL) was built on Thaumcraft 4. Its systems are re-homed onto
 * Thaumaturge's own: foci become spell parts, golem cores become seals, baubles become Curios.
 */
@Mod(ThaumicConcilium.MODID)
public final class ThaumicConcilium {
    public static final String MODID = "thaumicconcilium";
    public static final Logger LOG = LoggerFactory.getLogger("Thaumic Concilium");

    public ThaumicConcilium(IEventBus modBus, ModContainer container) {
        dev.movingcastle.castlelib.feature.CastleLibFeatures.require(dev.movingcastle.castlelib.feature.Feature.COMBAT_WINDOWS);
        TCArmorMaterials.MATERIALS.register(modBus);
        TCDataComponents.COMPONENTS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCLootFunctions.FUNCTIONS.register(modBus);
        dev.movingcastle.thaumicconcilium.lithograph.Lithograph.ATTACHMENTS.register(modBus);
        dev.movingcastle.thaumicconcilium.world.CrimsonState.ATTACHMENTS.register(modBus);
        dev.movingcastle.thaumicconcilium.world.BloodCeiling.ATTACHMENTS.register(modBus);
        dev.movingcastle.thaumicconcilium.spell.DrumSummons.ATTACHMENTS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCAttachments.ATTACHMENTS.register(modBus);
        // B2: the seven bracelets register on Thaumic Bases' API (items into TCItems.ITEMS, rods into their own register).
        dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat.construct(modBus);
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) ->
                dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat.commonSetup());
        dev.movingcastle.thaumicconcilium.registry.TCEffects.EFFECTS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCAuraEffects.TYPES.register(modBus);
        TCItems.ITEMS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCSeals.SEALS.register(modBus);
        TCEntities.ENTITY_TYPES.register(modBus);
        dev.movingcastle.thaumicconcilium.world.ConfiguredSpawns.SERIALIZERS.register(modBus);
        TCSounds.SOUNDS.register(modBus);
        TCCreativeTabs.TABS.register(modBus);
        TCSpellBehaviors.BEHAVIORS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCMenus.MENUS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCRecipes.SERIALIZERS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCRecipes.TYPES.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCBlocks.BLOCKS.register(modBus);
        dev.movingcastle.thaumicconcilium.registry.TCBlocks.BLOCK_ENTITIES.register(modBus);
        dev.movingcastle.thaumicconcilium.world.TCStructures.STRUCTURE_TYPES.register(modBus);
        dev.movingcastle.thaumicconcilium.world.TCStructures.STRUCTURE_PIECES.register(modBus);
        dev.movingcastle.thaumicconcilium.world.TCStructures.POOL_ELEMENTS.register(modBus);
        modBus.addListener(TCNetwork::register);
        // casting mobs C1: our guard, riposte and drum moves in Castle Lib's move registry
        dev.movingcastle.thaumicconcilium.integration.castlelib.CastleLibMobCast.init(modBus);
        // phase 10: the Chort, the Sloppy Alchemist and the imp pact exist only with Just Another Witchery Remake (R1)
        if (dev.movingcastle.thaumicconcilium.compat.witchery.WitcheryGate.loaded()) {
            dev.movingcastle.thaumicconcilium.compat.witchery.NetherPair.init(modBus);
            dev.movingcastle.thaumicconcilium.compat.witchery.CrimsonSpells.init(modBus);
            dev.movingcastle.thaumicconcilium.compat.witchery.SiteBlocks.init(modBus);
            dev.movingcastle.thaumicconcilium.compat.witchery.SiteHunter.init();
            dev.movingcastle.thaumicconcilium.compat.witchery.BurningSites.init();
        }
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
            TCItems.PRIMAL_ARROWS.values().forEach(i -> net.minecraft.world.level.block.DispenserBlock.registerProjectileBehavior(i.get()));
        }));
        container.registerConfig(ModConfig.Type.COMMON, TCConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
