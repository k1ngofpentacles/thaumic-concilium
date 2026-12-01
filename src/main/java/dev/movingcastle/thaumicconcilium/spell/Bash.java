package dev.movingcastle.thaumicconcilium.spell;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellCastEvent;

/**
 * Bash's gate and price (design: docs/design/s5-bash-design.md). A spell containing the {@code bash} part is refused before any
 * vis is paid unless the caster has the off-hand shield raised (in use). Every cast that passes pays the price in {@link #pay}:
 * the shield cooldown, the shield lowered, two durability. Nothing ticks.
 * <p>
 * A terrasteel volley casts up to ten times in one call: the first bash lowers the shield, so the rest fail the raised check;
 * they are refused without the action-bar message (the volley token of the last bash is remembered per player).
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class Bash {
    /** The shield cannot be raised again for this long after a bash (S5-3). */
    public static final int SHIELD_COOLDOWN_TICKS = 30;
    /** Durability the shield loses per bash (S5-3). */
    public static final int SHIELD_WEAR = 2;

    /** The volley token of each player's last bash, so the volley's refused follow-up casts stay silent. */
    private static final Map<UUID, Object> LAST_VOLLEY = new HashMap<>();

    private Bash() {
    }

    /** Using an off-hand shield right now (not vanilla's isBlocking, which waits five ticks). */
    public static boolean isRaised(LivingEntity entity) {
        return entity.isUsingItem() && entity.getUsedItemHand() == InteractionHand.OFF_HAND
                && entity.getUseItem().canPerformAction(ItemAbilities.SHIELD_BLOCK);
    }

    /** The price of a swing, hit or miss: cooldown on the shield item, the shield lowered, durability. */
    public static void pay(ServerPlayer player) {
        Object token = ThaumicBasesCompat.volleyToken();
        if (token != null) {
            LAST_VOLLEY.put(player.getUUID(), token);
        }
        ItemStack shield = player.getOffhandItem();
        player.getCooldowns().addCooldown(shield.getItem(), SHIELD_COOLDOWN_TICKS);
        player.stopUsingItem();
        shield.hurtAndBreak(SHIELD_WEAR, player, EquipmentSlot.OFFHAND);
    }

    @SubscribeEvent
    public static void onCast(SpellCastEvent.Pre event) {
        if (!SpellTrees.contains(event.spell(), SpellTrees.part("bash"))) {
            return;
        }
        if (event.caster() instanceof ServerPlayer player && isRaised(player)) {
            return;
        }
        event.setCanceled(true);
        if (event.caster() instanceof ServerPlayer player) {
            Object token = ThaumicBasesCompat.volleyToken();
            if (token != null && LAST_VOLLEY.get(player.getUUID()) == token) {
                return;   // the rest of a volley whose first cast already bashed
            }
            player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("message.thaumicconcilium.bash_needs_shield")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC)));
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!LAST_VOLLEY.isEmpty()) {
            LAST_VOLLEY.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void serverStopped(ServerStoppedEvent event) {
        LAST_VOLLEY.clear();
    }
}
