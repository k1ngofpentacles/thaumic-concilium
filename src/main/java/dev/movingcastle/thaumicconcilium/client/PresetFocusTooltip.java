package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.content.spell.SpellText;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.registry.TCItems;
import dev.movingcastle.thaumicconcilium.spell.FocusPresets;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * "Requires research: X" on a pre-inscribed focus (the host locks a part whose research the caster lacks; this names it),
 * and the Earmuffs line (a plain armour item, so its description is added here). The spell part registry is synced.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID, value = Dist.CLIENT)
public final class PresetFocusTooltip {
    private PresetFocusTooltip() {
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (stack.is(TCItems.EARMUFFS.get())) {
            event.getToolTip().add(Component.translatable("item.thaumicconcilium.earmuffs.desc").withStyle(ChatFormatting.GRAY));
            return;
        }
        var registries = event.getContext().registries();
        if (registries == null || !FocusPresets.isPreset(stack)) {
            return;
        }
        Spell spell = Spells.spellOf(stack);
        for (ResourceLocation entry : FocusPresets.requiredResearch(spell, registries)) {
            event.getToolTip().add(Component.translatable(ThaumicConcilium.MODID + ".focus.requires", SpellText.researchTitle(entry))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
