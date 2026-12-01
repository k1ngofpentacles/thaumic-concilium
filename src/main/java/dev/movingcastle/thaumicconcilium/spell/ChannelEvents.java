package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.content.casters.CasterManager;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.ConcentratedWarpCharge;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import dev.movingcastle.thaumicconcilium.spell.effect.EtherealManipulatorEffect;
import dev.movingcastle.thaumicconcilium.spell.effect.VisConductorEffect;
import dev.movingcastle.thaumicconcilium.spell.effect.WarpExtractionEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * What happens when a channel ends, for the parts whose original foci reacted to the player letting go:
 * Spotlight overheats (cooldown of one second plus a tenth of a second per tick channelled), Warp Extraction hurls
 * its charge, and the Ethereal Manipulator's wheel-adjusted distance resets.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class ChannelEvents {
    private ChannelEvents() {
    }

    @Nullable
    public static Spell channelledSpell(ItemStack caster) {
        if (caster.getItem() instanceof FocusCaster focusCaster) {
            ItemStack focus = focusCaster.socketedFocus(caster);
            return focus.isEmpty() ? null : Spells.spellOf(focus);
        }
        return null;
    }

    @SubscribeEvent
    public static void onStop(LivingEntityUseItemEvent.Stop event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        Spell spell = channelledSpell(event.getItem());
        if (spell == null) {
            return;
        }
        channelEnded(entity, spell, event.getItem().getUseDuration(entity) - event.getDuration(), false);
    }

    /** A channelled spell let go, from a held caster or a worn bracelet ({@link the bracelet API's channel-ended event}). */
    public static void channelEnded(LivingEntity entity, Spell spell, int used, boolean fromBracelet) {
        if (SpellTrees.contains(spell, SpellTrees.part("spotlight"))) {
            int overheat = Math.min(1200, 20 + 2 * Math.max(0, used));
            if (fromBracelet) {
                ThaumicBasesCompat.setVCooldown(entity, overheat);   // V's own cooldown
            } else {
                CasterManager.setCooldown(entity, overheat);
            }
        }
        if (entity instanceof Player player && SpellTrees.contains(spell, SpellTrees.part("warp_extraction"))) {
            for (ConcentratedWarpCharge charge : WarpExtractionEffect.chargesOf(player, 10.0)) {
                charge.hurl(player.getLookAngle());
            }
        }
        if (entity instanceof Player player && SpellTrees.contains(spell, SpellTrees.part("vis_conductor"))) {
            VisConductorEffect.released(player);
        }
        if (SpellTrees.contains(spell, SpellTrees.part("ethereal_manipulator"))) {
            EtherealManipulatorEffect.resetRange(entity);
        }
    }

    /** A logout mid-channel never fires {@code Stop}: drop the player's channel state here (launch audit B1, A1). */
    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        VisConductorEffect.forget(event.getEntity().getUUID());
        EtherealManipulatorEffect.forget(event.getEntity().getUUID());
    }

    /** An integrated server reopened into another world must not inherit the last one's bindings. */
    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        VisConductorEffect.clearAll();
        EtherealManipulatorEffect.clearAll();
    }
}
