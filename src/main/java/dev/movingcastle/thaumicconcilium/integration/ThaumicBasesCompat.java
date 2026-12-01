package dev.movingcastle.thaumicconcilium.integration;

import dev.movingcastle.thaumicconcilium.integration.thaumicbases.BasesHooks;
import dev.movingcastle.thaumicconcilium.integration.thaumicbases.TCBracelets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * The only door from Concilium's common code to Thaumic Bases (the casting-bracelet API, B2). Without Bases every method
 * answers "no bracelets" (false, null, empty, no-op) and the guard classes in {@code integration/thaumicbases/} are never
 * loaded; with it they delegate. Client code uses {@code client/ThaumicBasesClientCompat}.
 */
public final class ThaumicBasesCompat {
    /** Whether Thaumic Bases is installed. */
    public static final boolean BASES = ModList.get().isLoaded("thaumicbases");

    private ThaumicBasesCompat() {
    }

    /** Mod construction: registers Concilium's seven bracelets on the API (it must be called before the registries fire). */
    public static void construct(IEventBus modBus) {
        if (BASES) {
            TCBracelets.register(modBus);
        }
    }

    /** Common setup: the drum stance, the guard gate and the channel-ended subscriber. */
    public static void commonSetup() {
        if (BASES) {
            BasesHooks.init();
        }
    }

    /** Whether the stack is a casting bracelet (of any mod). */
    public static boolean isBracelet(ItemStack stack) {
        return BASES && BasesHooks.isBracelet(stack);
    }

    /** One token per terrasteel volley while its casts run, or null. */
    @Nullable
    public static Object volleyToken() {
        return BASES ? BasesHooks.volleyToken() : null;
    }

    /** Whether the cast running on this thread comes from a terrasteel (volley) bracelet; false without Thaumic Bases. */
    public static boolean isTerrasteelCast() {
        return BASES && BasesHooks.isTerrasteelCast();
    }

    /** The bracelet whose cast runs on this thread, or empty. */
    public static ItemStack casting() {
        return BASES ? BasesHooks.casting() : ItemStack.EMPTY;
    }

    /** Whether the cast running on this thread comes from the bracelet worn in the Curios slot; false without Thaumic Bases. */
    public static boolean castingFromCurio(net.minecraft.world.entity.LivingEntity entity) {
        return BASES && BasesHooks.castingFromCurio(entity);
    }

    /** Pays whole vis from the bracelet worn in the Curios slot (Aegis cover); false when none is worn, too little vis, or no Thaumic Bases. */
    public static boolean drawWornVis(net.minecraft.world.entity.player.Player player, float vis) {
        return BASES && BasesHooks.drawWornVis(player, vis);
    }

    /** Ticks left on V's own (cast key) cooldown; 0 without Thaumic Bases. */
    public static int vCooldownTicks(net.minecraft.world.entity.LivingEntity entity) {
        return BASES ? BasesHooks.vCooldownTicks(entity) : 0;
    }

    /** Sets V's own cooldown to at least {@code ticks} (raised, never lowered); no-op without Thaumic Bases. */
    public static void raiseVCooldown(net.minecraft.world.entity.LivingEntity entity, int ticks) {
        if (BASES) {
            BasesHooks.raiseVCooldown(entity, ticks);
        }
    }

    /** Sets V's own cooldown to exactly {@code ticks}; no-op without Thaumic Bases. */
    public static void setVCooldown(net.minecraft.world.entity.LivingEntity entity, int ticks) {
        if (BASES) {
            BasesHooks.setVCooldown(entity, ticks);
        }
    }

    /** DC-C4: the cast key holds a channel of one of the five open right now; false without Thaumic Bases. */
    public static boolean vHoldsFiveChannel(ServerPlayer player) {
        return BASES && BasesHooks.vHoldsFiveChannel(player);
    }

    /** Stops a keyed (held) bracelet channel. */
    public static void cancel(ServerPlayer player) {
        if (BASES) {
            BasesHooks.cancel(player);
        }
    }
}
