package dev.movingcastle.thaumicconcilium.spell;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import dev.movingcastle.thaumicconcilium.network.BashFxPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
    /** Durability the shield loses per creature struck (S5b-12). */
    public static final int WEAR_PER_CREATURE = 1;

    /** The volley token of each player's last bash, so the volley's refused follow-up casts stay silent. */
    private static final Map<UUID, Object> LAST_VOLLEY = new HashMap<>();

    private Bash() {
    }

    /** Using an off-hand shield right now (not vanilla's isBlocking, which waits five ticks). */
    public static boolean isRaised(LivingEntity entity) {
        return entity.isUsingItem() && entity.getUsedItemHand() == InteractionHand.OFF_HAND
                && entity.getUseItem().canPerformAction(ItemAbilities.SHIELD_BLOCK)
                && entity.getUseItem().is(ShieldFoci.SHIELDS);
    }

    /** Remembers the volley the bash started in, so its refused follow-up casts stay silent. */
    public static void noteVolley(ServerPlayer player) {
        Object token = ThaumicBasesCompat.volleyToken();
        if (token != null) {
            LAST_VOLLEY.put(player.getUUID(), token);
        }
    }

    private static boolean sameVolley(ServerPlayer player) {
        Object token = ThaumicBasesCompat.volleyToken();
        return token != null && LAST_VOLLEY.get(player.getUUID()) == token;
    }

    /**
     * Half the vanilla fall damage for the entity's current fall distance (S5b-2): raw damage is
     * {@code ceil((fallDistance - safeFallDistance) * fallDamageMultiplier)}, before armour and Feather Falling. Common code, no allocation.
     */
    public static float halfFallDamage(LivingEntity entity) {
        float fall = entity.fallDistance;
        if (fall <= 0.0F) {
            return 0.0F;
        }
        double raw = Mth.ceil((fall - entity.getAttributeValue(Attributes.SAFE_FALL_DISTANCE))
                * entity.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER));
        return raw > 0.0 ? (float) (raw / 2.0) : 0.0F;
    }

    /** True when the fall damage taken on activation (half the fall) would kill: health plus absorption not above it. */
    public static boolean fallWouldKill(LivingEntity entity) {
        float half = halfFallDamage(entity);
        return half > 0.0F && half >= entity.getHealth() + entity.getAbsorptionAmount();
    }

    /** True when {@code stack} is a focus whose spell holds the Bash part (pass the casting bracelet's socketed focus). */
    public static boolean isBashFocus(ItemStack stack) {
        Spell spell = Spells.spellOf(stack);
        return spell != null && SpellTrees.contains(spell, SpellTrees.part("bash"));
    }

    /** The price of a swing, hit or miss: cooldown on the shield item, the shield lowered, durability. */
    public static void pay(ServerPlayer player, int struck, boolean cancelled) {
        noteVolley(player);
        ItemStack shield = player.getOffhandItem();
        if (!cancelled) {
            player.getCooldowns().addCooldown(shield.getItem(), SHIELD_COOLDOWN_TICKS);
            player.stopUsingItem();
        }
        if (struck > 0 && !shield.isEmpty()) {
            shield.hurtAndBreak(WEAR_PER_CREATURE * struck, player, EquipmentSlot.OFFHAND);
        }
    }

    @SubscribeEvent
    public static void onCast(SpellCastEvent.Pre event) {
        if (!SpellTrees.contains(event.spell(), SpellTrees.part("bash"))) {
            return;
        }
        if (!(event.caster() instanceof ServerPlayer player)) {
            event.setCanceled(true);
            return;
        }
        BashFxPayload.Reason reason = null;
        if (BashDash.active(player)) {
            reason = BashFxPayload.Reason.ON_COOLDOWN;   // one bash per caster at a time
        } else if (!ThaumicBasesCompat.castingFromCurio(player)) {
            reason = BashFxPayload.Reason.NOT_WORN;
        } else if (!isRaised(player)) {
            reason = BashFxPayload.Reason.NOT_RAISED;
        } else if (fallWouldKill(player)) {
            reason = BashFxPayload.Reason.LETHAL_FALL;
        }
        if (reason == null) {
            return;
        }
        event.setCanceled(true);
        if (sameVolley(player)) {
            return;   // the rest of a volley whose first cast already bashed
        }
        String key = switch (reason) {
            case LETHAL_FALL -> "message.thaumicconcilium.bash_lethal_fall";
            case NOT_WORN -> "message.thaumicconcilium.shield_focus_needs_worn_bracelet";
            default -> ShieldFoci.holdsPlainShield(player) ? "message.thaumicconcilium.shield_focus_needs_thaumic_shield"
                    : "message.thaumicconcilium.bash_needs_shield";
        };
        if (reason != BashFxPayload.Reason.ON_COOLDOWN) {
            player.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable(key)
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC)));
        }
        GuardSync.bashRefused(player, reason);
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
