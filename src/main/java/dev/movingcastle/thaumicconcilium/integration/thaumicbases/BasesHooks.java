package dev.movingcastle.thaumicconcilium.integration.thaumicbases;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletApi;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletCastGate;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletChannelEndedEvent;
import dev.movingcastle.thaumicbases.api.bracelet.BraceletStance;
import dev.movingcastle.thaumicbases.api.bracelet.CastingBracelet;
import dev.movingcastle.thaumicconcilium.item.ThaumaturgeDrum;
import dev.movingcastle.thaumicconcilium.spell.ChannelEvents;
import dev.movingcastle.thaumicconcilium.spell.ConciliumChannels;
import dev.movingcastle.thaumicconcilium.spell.DrumCastable;
import dev.movingcastle.thaumicconcilium.spell.DrumStance;
import dev.movingcastle.thaumicconcilium.spell.ShieldFoci;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Concilium's hooks on Thaumic Bases' bracelet API (B2): the drum stance, the guard stance gate and the channel-ended
 * subscriber (what {@code BraceletCasting} used to call directly). Loaded only with Thaumic Bases, from
 * {@link dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat#commonSetup()}; the rest of the mod reaches Bases
 * through that facade.
 */
public final class BasesHooks {
    private BasesHooks() {
    }

    /** Common setup: registers the stance, the gate and the event subscriber. */
    public static void init() {
        BraceletApi.addStance(new DrumBraceletStance());
        BraceletApi.addCastGate(BasesHooks::guardGate);
        BraceletApi.addCastGate(BasesHooks::channelGate);
        BraceletApi.registerGraftGate(BasesHooks::graftRefusal);
        NeoForge.EVENT_BUS.addListener(BasesHooks::channelEnded);
    }

    /**
     * The drum stance: a bracelet in the main hand and a drum in the off hand. The drum is no caster, so the main-hand bracelet
     * casts from the cast key, on plain main-hand terms, whatever else is worn. The cast key's refusal and wrapper are the
     * drum's: only spells that need no aim ({@link DrumCastable}), flagged as a stance cast ({@link DrumStance}).
     */
    private static final class DrumBraceletStance implements BraceletStance {
        @Override
        public boolean applies(LivingEntity entity) {
            return entity.getMainHandItem().getItem() instanceof CastingBracelet
                    && entity.getOffhandItem().getItem() instanceof ThaumaturgeDrum;
        }

        @Override
        public boolean allow(ServerPlayer player, ItemStack focus) {
            if (DrumCastable.isCastable(focus, player.registryAccess())) {
                return true;
            }
            player.displayClientMessage(Component.translatable("message.thaumicconcilium.bracelet_drum_undirected")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    TTSounds.WANDFAIL.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
            return false;
        }

        @Override
        public void run(ServerPlayer player, Runnable cast) {
            DrumStance.run(player, cast);
        }
    }

    /** The guard stance: a worn bracelet behind a shield only casts what needs no aim past it ({@link ShieldFoci}). */
    private static boolean guardGate(ServerPlayer player, ItemStack bracelet, ItemStack focus, boolean stance) {
        if (!stance && bracelet != player.getOffhandItem() && ShieldFoci.holdsShield(player)
                && !ShieldFoci.castableBehindShield(focus, player.registryAccess())) {
            player.displayClientMessage(Component.translatable("message.thaumicconcilium.bracelet_shield_busy")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), true);
            return false;
        }
        return true;
    }

    /** Warp Extraction's throw, Spotlight's overheat... after a keyed channel is let go. */
    private static void channelEnded(BraceletChannelEndedEvent event) {
        ChannelEvents.channelEnded(event.player(), event.spell(), event.ticksUsed(), true);
    }

    // ------------------------------------------------------------------ the facade's answers

    public static boolean isBracelet(ItemStack stack) {
        return BraceletApi.isBracelet(stack);
    }

    public static Object volleyToken() {
        return BraceletApi.volleyToken();
    }

    public static ItemStack casting() {
        return BraceletApi.casting();
    }

    /** The casting bracelet is the volley kind (terrasteel, the only one that volleys). */
    public static boolean isTerrasteelCast() {
        return BraceletApi.casting().getItem() instanceof CastingBracelet bracelet && bracelet.kind().volley();
    }

    /** The casting bracelet is the one worn in the Curios slot (the same stack instance), not a wand-hand or off-hand one. */
    public static boolean castingFromCurio(net.minecraft.world.entity.LivingEntity entity) {
        ItemStack casting = BraceletApi.casting();
        return !casting.isEmpty() && casting == BraceletApi.curio(entity);
    }

    /** Pays {@code vis} (whole vis, not centivis) from the bracelet worn in the Curios slot; false (nothing paid) if there is none or it holds too little. */
    public static boolean drawWornVis(net.minecraft.world.entity.player.Player player, float vis) {
        ItemStack worn = BraceletApi.curio(player);
        if (worn.isEmpty() || !(worn.getItem() instanceof com.leclowndu93150.thaumaturge.content.wands.ItemWand wand)) {
            return false;
        }
        return wand.drawVis(worn, player, vis, false, true) && wand.drawVis(worn, player, vis, false, false);
    }

    public static int vCooldownTicks(LivingEntity entity) {
        return BraceletApi.cooldown(entity);
    }

    public static void raiseVCooldown(LivingEntity entity, int ticks) {
        if (BraceletApi.cooldown(entity) < ticks) {
            BraceletApi.setCooldown(entity, ticks);
        }
    }

    public static void setVCooldown(LivingEntity entity, int ticks) {
        BraceletApi.setCooldown(entity, ticks);
    }

    /** DC-C1: a shield focus as the tone of a graft is refused (the focus's spell holds a part of the shield_foci tag). */
    static Component graftRefusal(ServerPlayer player, ItemStack toneFocus) {
        if (ShieldFoci.isShieldFocus(toneFocus, player.registryAccess())) {
            return Component.translatable("message.thaumicconcilium.shield_focus_no_graft")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC);
        }
        return null;
    }

    /** The spell of the focus the cast key casts from ({@link BraceletApi#caster}), or null. */
    private static com.leclowndu93150.thaumaturge.api.spell.Spell vSpell(ServerPlayer player) {
        ItemStack bracelet = BraceletApi.caster(player);
        if (bracelet.getItem() instanceof CastingBracelet item) {
            ItemStack focus = item.socketedFocus(bracelet);
            return focus.isEmpty() ? null : com.leclowndu93150.thaumaturge.api.spell.Spells.spellOf(focus);
        }
        return null;
    }

    /** DC-C4: the cast key is channelling (Bases' held set) and its focus is a channel of one of the five. */
    public static boolean vHoldsFiveChannel(ServerPlayer player) {
        return BraceletApi.vChannelling(player) && ConciliumChannels.isFiveChannel(vSpell(player));
    }

    /**
     * DC-C4: the cast key would start its own channel of one of the five while the main hand holds a channel of one of the
     * five open. Not when a dual graft takes the press: Bases' {@code BraceletCasting.press} offers the press to the graft
     * after the gates, when it is not a stance cast, no stance applies and the research is done (then the graft starts or is
     * refused with its own message; it never falls through to a plain V cast).
     */
    private static boolean channelGate(ServerPlayer player, ItemStack bracelet, ItemStack focus, boolean stance) {
        com.leclowndu93150.thaumaturge.api.spell.Spell tone = com.leclowndu93150.thaumaturge.api.spell.Spells.spellOf(focus);
        if (!ConciliumChannels.isFiveChannel(tone)) {
            return true;
        }
        ItemStack main = BraceletApi.mainCaster(player);
        if (main.isEmpty() || !(main.getItem() instanceof com.leclowndu93150.thaumaturge.api.casters.FocusCaster caster)) {
            return true;
        }
        if (!ConciliumChannels.isFiveChannel(com.leclowndu93150.thaumaturge.api.spell.Spells.spellOf(caster.socketedFocus(main)))) {
            return true;
        }
        if (!stance && BraceletApi.stanceOf(player) == null
                && com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess.of(player).hasCompleted(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("thaumicbases", "dual_casting"))) {
            return true;   // a graft takes this press
        }
        ConciliumChannels.showBusy(player);
        return false;
    }

    public static void cancel(ServerPlayer player) {
        BraceletApi.cancel(player);
    }
}
