package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellCastEvent;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * U-3 DC-C4: one working of Spotlight, Warp Extraction, Vis Conductor, Reflection or the Ethereal Manipulator at a time,
 * across the wand in the hand (right-click) and the cast key. This is the right-click side; the cast key's side is a
 * cast gate in {@code BasesHooks}. Only the start is refused; a running channel is never cut.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class ConciliumChannels {
    public static final Set<ResourceKey<SpellPart>> FIVE = Set.of(
            SpellTrees.part("spotlight"), SpellTrees.part("warp_extraction"), SpellTrees.part("vis_conductor"),
            SpellTrees.part("reflection"), SpellTrees.part("ethereal_manipulator"));

    private ConciliumChannels() {
    }

    public static boolean isOneOfFive(Spell spell) {
        return SpellTrees.containsAny(spell, FIVE);
    }

    /** One of the five, cast as a held channel. */
    public static boolean isFiveChannel(Spell spell) {
        return spell != null && spell.style() == CastStyle.CHANNELED && isOneOfFive(spell);
    }

    public static void showBusy(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.thaumicconcilium.channel_busy")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), true);
    }

    /** The main-hand caster's cast (not a cast-key one) of one of the five, while the cast key holds one open. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onCast(SpellCastEvent.Pre event) {
        if (event.isCanceled() || !(event.caster() instanceof ServerPlayer player) || !isFiveChannel(event.spell())) {
            return;
        }
        if (ThaumicBasesCompat.casting().isEmpty() && ThaumicBasesCompat.vHoldsFiveChannel(player)) {
            event.setCanceled(true);   // the host stops a channel whose pulse is cancelled (SpellCasting.tick)
            showBusy(player);
        }
    }
}
