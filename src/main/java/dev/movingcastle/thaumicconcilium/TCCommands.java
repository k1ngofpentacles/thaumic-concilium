package dev.movingcastle.thaumicconcilium;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.content.research.ResearchGrants;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.movingcastle.thaumicconcilium.spell.FocusPresets;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Developer-only QA commands, registered only with {@code developer.qaCommands} on in the common config or on a GameTest
 * server ({@link #qaEnabled()}); otherwise {@code qa ...} parses but refuses with a message.
 * QA commands (op level 2), used by the generated FTB Quests QA chapters' rewards to hand out test kits
 * ({@code tools/qa-quests}):
 * <ul>
 *   <li>{@code /thaumicconcilium qa research}: all research and 100 of every aspect;</li>
 *   <li>{@code /thaumicconcilium qa focus <preset>}: a ready-inscribed focus ({@link FocusPresets});</li>
 *   <li>{@code /thaumicconcilium qa caster <item> <preset|none>}: a wand or bracelet with that focus socketed and its
 *   vis full.</li>
 *   <li>{@code /thaumicconcilium qa lithograph}: lithographed, watching yourself (the HUD without the bed).</li>
 * </ul>
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class TCCommands {
    private TCCommands() {
    }

    /** True with {@code developer.qaCommands} on in the common config, or always in a NeoForge GameTest server. */
    public static boolean qaEnabled() {
        return TCConfig.qaCommands() || net.neoforged.neoforge.gametest.GameTestHooks.isGametestServer();
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        register(event.getDispatcher(), qaEnabled());
    }

    private static int off(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendFailure(Component.literal(
                "Thaumic Concilium QA commands are off. Set developer.qaCommands = true in config/thaumicconcilium-common.toml and restart."));
        return 0;
    }

    public static void register(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher, boolean enabled) {
        if (!enabled) {
            dispatcher.register(Commands.literal(ThaumicConcilium.MODID).requires(s -> s.hasPermission(2))
                    .then(Commands.literal("qa").executes(TCCommands::off)
                            .then(Commands.argument("rest", StringArgumentType.greedyString()).executes(TCCommands::off))));
            return;
        }
        dispatcher.register(Commands.literal(ThaumicConcilium.MODID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("qa")
                        .then(Commands.literal("research").executes(TCCommands::research))
                        // one-click staging of a QA check (world/QaStaging, tools/qa-quests): a fresh far-away site, the kit, the build
                        .then(Commands.literal("stage")
                                .then(Commands.argument("key", StringArgumentType.word())
                                        .executes(c -> dev.movingcastle.thaumicconcilium.world.QaStaging.stage(c.getSource(), c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "key")))))
                        .then(Commands.literal("wear").executes(c -> dev.movingcastle.thaumicconcilium.world.QaStaging.wear(c.getSource(), c.getSource().getPlayerOrException())))
                        .then(Commands.literal("jars")
                                .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                        .executes(c -> dev.movingcastle.thaumicconcilium.world.QaStaging.jars(c.getSource().getLevel(),
                                                net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos")))))
                        .then(Commands.literal("verdict")
                                .then(Commands.argument("key", StringArgumentType.word())
                                        .then(Commands.literal("pass").executes(c -> verdict(c, "pass")))
                                        .then(Commands.literal("fail").executes(c -> verdict(c, "fail")))
                                        .then(Commands.literal("skip").executes(c -> verdict(c, "skip")))))
                        .then(Commands.literal("focus")
                                .then(Commands.argument("preset", StringArgumentType.word()).suggests(TCCommands::presets)
                                        .executes(TCCommands::focus)))
                        .then(Commands.literal("caster")
                                .then(Commands.argument("item", ResourceLocationArgument.id())
                                        .then(Commands.argument("preset", StringArgumentType.word()).suggests(TCCommands::presets)
                                                .executes(TCCommands::caster))))
                        // Phase 6a test scaffolding: a ready hex (full needs bedrock, which survival can't place).
                        .then(Commands.literal("hex")
                                .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                        .then(Commands.literal("full").executes(c -> hex(c, false, false)))
                                        .then(Commands.literal("chained").executes(c -> hex(c, false, true)))
                                        .then(Commands.literal("lesser").executes(c -> hex(c, true, false)))
                                        // A lesser hex holding a tamed rift.
                                        .then(Commands.literal("tamed").executes(TCCommands::hexTamed))))
                        // Phase 5a: a Lesser Crimson Portal (the rift route that sets the boss flag needs the eldritch object, a later cycle).
                        .then(Commands.literal("portal")
                                .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.Vec3Argument.vec3())
                                        .executes(c -> portal(c, false))
                                        .then(Commands.literal("boss").executes(c -> portal(c, true)))))
                        .then(Commands.literal("rift")
                                .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                        .then(Commands.argument("size", com.mojang.brigadier.arguments.IntegerArgumentType.integer(5, 100))
                                                .executes(TCCommands::rift))))
                        .then(Commands.literal("crystal")
                                .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                        .then(Commands.argument("aspect", ResourceLocationArgument.id())
                                                .then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 1000))
                                                        .executes(TCCommands::crystal)))))
                        // Phase 6b: lithograph the player, watching themselves (the HUD without the bed operation).
                        .then(Commands.literal("lithograph").executes(TCCommands::lithograph))
                        // C4c: the Tally Knot in a given state, and a fae companion for N seconds.
                        .then(Commands.literal("knot")
                                .then(Commands.argument("state", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.List.of("ready", "resting", "frayed", "dead", "cut"), b))
                                        .executes(TCCommands::knot)))
                        .then(Commands.literal("companion")
                                .then(Commands.argument("seconds", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100000))
                                        .executes(c -> companion(c.getSource().getPlayerOrException(),
                                                com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "seconds"), c.getSource()))))
                        // U-2 (render harness, QA): lithographed, slot 1 watching the Red-Powered Mind at pos, slot 2 yourself.
                        .then(Commands.literal("lithograph_mind")
                                .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                        .executes(TCCommands::lithographMind)))
                        // Phase 7 (render harness, QA): a Valet seal on top of the block at pos, you as its owner, its phrase item named "open sesame".
                        .then(Commands.literal("valet")
                                .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                        .executes(TCCommands::valet)))
                        // Shield foci look (render harness, QA): arm <charges> | release | aegis_block | clear. See Riposte.qa.
                        .then(Commands.literal("guard")
                                .then(Commands.literal("arm")
                                        .then(Commands.argument("charges", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 10))
                                                .executes(c -> guard(c, "arm", com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "charges")))))
                                .then(Commands.literal("release").executes(c -> guard(c, "release", 0)))
                                .then(Commands.literal("aegis_block").executes(c -> guard(c, "aegis_block", 0)))
                                .then(Commands.literal("clear").executes(c -> guard(c, "clear", 0))))
                        // Phase 5b: the crimson state (flesh amount, the ethereal state).
                        .then(Commands.literal("flesh")
                                .then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 200))
                                        .executes(c -> flesh(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n")))))
                        .then(Commands.literal("protolimbs")
                                .then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 20))
                                        .executes(c -> protolimbs(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n")))))
                        .then(Commands.literal("ethereal")
                                .then(Commands.literal("on").executes(c -> ethereal(c, true)))
                                .then(Commands.literal("off").executes(c -> ethereal(c, false))))
                        // S3 restored effects (render harness): arc <height> <life> | taint | burst.
                        .then(Commands.literal("fx")
                                .then(Commands.literal("arc")
                                        .then(Commands.argument("height", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.0F, 4.0F))
                                                .then(Commands.argument("life", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 40))
                                                        .executes(c -> fxArc(c,
                                                                com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "height"),
                                                                com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "life"))))))
                                .then(Commands.literal("taint").executes(TCCommands::fxTaint))
                                .then(Commands.literal("burst").executes(TCCommands::fxBurst))
                                .then(Commands.literal("distortion").executes(TCCommands::fxDistortion))
                                .then(Commands.literal("bash").executes(c -> fxBash(c, false))
                                        .then(Commands.literal("wide").executes(c -> fxBash(c, true)))
                                        .then(Commands.literal("cancel").executes(c -> {
                                            int r = fxBash(c, false);
                                            dev.movingcastle.thaumicconcilium.spell.BashDash.qaCancelAt(c.getSource().getPlayerOrException(), 2L);
                                            return r;
                                        })))
                                .then(Commands.literal("aegis_cover")
                                        .then(Commands.argument("k", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 40))
                                                .executes(c -> fxAegisCover(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "k"), 100.0F, 200.0F, true))
                                                .then(Commands.argument("meter", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.0F, 4000.0F))
                                                        .then(Commands.argument("max", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(1.0F, 4000.0F))
                                                                .executes(c -> fxAegisCover(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "k"),
                                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "meter"),
                                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "max"), true))
                                                                .then(Commands.literal("raised").executes(c -> fxAegisCover(c,
                                                                        com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "k"),
                                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "meter"),
                                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "max"), true)))
                                                                .then(Commands.literal("lowered").executes(c -> fxAegisCover(c,
                                                                        com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "k"),
                                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "meter"),
                                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "max"), false)))))))
                                .then(Commands.literal("wrath").executes(c -> fxWrath(c, false))
                                        .then(Commands.literal("burnout").executes(c -> fxWrath(c, true)))))));
    }

    /** Look scaffolding: Aegis cover's two messages (the cover starts, then one tanked hit, count k) to this player, with no cast. */
    /** QA look scaffold: cover (lifetime 6 x max, as a real cast), one meter message, one tank message; no real cover record. */
    private static int fxAegisCover(CommandContext<CommandSourceStack> ctx, int k, float meter, float max, boolean raised)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        long now = player.level().getGameTime();
        float m = Math.min(meter, max);
        dev.movingcastle.thaumicconcilium.spell.GuardSync.aegisCover(player, true, 6.0F, now + (long) (6.0F * max));
        dev.movingcastle.thaumicconcilium.spell.GuardSync.aegisMeter(player, raised, m, max, now, raised ? 0L : now + 100L);
        dev.movingcastle.thaumicconcilium.spell.GuardSync.aegisTank(player, player, k,
                dev.movingcastle.thaumicconcilium.spell.AegisCover.costOf(k + 1), now + dev.movingcastle.thaumicconcilium.spell.AegisCover.RESET_TICKS);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: aegis cover k=" + k), false);
        return 1;
    }

    private static int fxArc(CommandContext<CommandSourceStack> ctx, float height, int life) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        net.minecraft.server.level.ServerLevel level = player.serverLevel();
        net.minecraft.world.phys.Vec3 look = player.getLookAngle();
        net.minecraft.world.phys.Vec3 flat = new net.minecraft.world.phys.Vec3(look.x, 0.0, look.z);
        flat = flat.lengthSqr() < 1.0E-6 ? new net.minecraft.world.phys.Vec3(0.0, 0.0, 1.0) : flat.normalize();
        net.minecraft.world.phys.Vec3 right = new net.minecraft.world.phys.Vec3(-flat.z, 0.0, flat.x);
        net.minecraft.world.phys.Vec3 from = player.position().add(0.0, 1.0, 0.0).add(right.scale(1.5));
        net.minecraft.world.phys.Vec3 to = player.getEyePosition().add(flat.scale(4.0));
        int rgb = level.registryAccess().registry(com.leclowndu93150.thaumaturge.api.aspect.IAspect.REGISTRY_KEY)
                .flatMap(r -> r.getOptional(ResourceLocation.fromNamespaceAndPath("thaumaturge", "auram")))
                .map(com.leclowndu93150.thaumaturge.api.aspect.IAspect::color).orElse(0xFFFFFF);
        dev.movingcastle.thaumicconcilium.network.ArcFxPayload.send(level, from, to, rgb, height, life);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: arc height " + height + " life " + life), false);
        return 1;
    }

    private static net.minecraft.world.phys.Vec3 fxAhead(ServerPlayer player, double dist, boolean eye) {
        net.minecraft.world.phys.Vec3 look = player.getLookAngle();
        net.minecraft.world.phys.Vec3 flat = new net.minecraft.world.phys.Vec3(look.x, 0.0, look.z);
        flat = flat.lengthSqr() < 1.0E-6 ? new net.minecraft.world.phys.Vec3(0.0, 0.0, 1.0) : flat.normalize();
        return (eye ? player.getEyePosition() : player.position()).add(flat.scale(dist));
    }

    private static int fxTaint(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        dev.movingcastle.thaumicconcilium.spell.Taint.taintsplosion(player.serverLevel(), fxAhead(player, 3.0, false));
        ctx.getSource().sendSuccess(() -> Component.literal("QA: taint burst"), false);
        return 1;
    }

    private static int fxDistortion(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        var field = dev.movingcastle.thaumicconcilium.registry.TCEntities.DISTORTION_EFFECT.get().create(player.serverLevel());
        field.setPos(player.getX(), player.getY(), player.getZ());
        field.setOwner(player.getUUID());
        field.showTicks = 100;
        player.serverLevel().addFreshEntity(field);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: distortion field (100 ticks)"), false);
        return 1;
    }

    /** Plays a real bash on the caller without a cast (an empty continuation: shoves and cone, no spell, no price, no fall). */
    private static int fxBash(CommandContext<CommandSourceStack> ctx, boolean wide) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        dev.movingcastle.thaumicconcilium.spell.BashDash.start(player, null, wide, dev.movingcastle.thaumicconcilium.spell.delivery.BashDelivery.BASE_REACH);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: bash look" + (wide ? " (wide)" : "")), false);
        return 1;
    }

    private static int fxWrath(CommandContext<CommandSourceStack> ctx, boolean burnout) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        var sigil = dev.movingcastle.thaumicconcilium.registry.TCEntities.WRATH_EFFECT.get().create(player.serverLevel());
        sigil.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        sigil.setBurnout(burnout);
        player.serverLevel().addFreshEntity(sigil);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: wrath sigil" + (burnout ? " (burnout)" : "")), false);
        return 1;
    }

    private static int fxBurst(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        dev.movingcastle.thaumicconcilium.entity.MaterialPeeler.summonBurst(player.serverLevel(), fxAhead(player, 3.0, true));
        ctx.getSource().sendSuccess(() -> Component.literal("QA: peeler burst"), false);
        return 1;
    }

    private static int flesh(CommandContext<CommandSourceStack> ctx, int n) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        var s = dev.movingcastle.thaumicconcilium.world.CrimsonState.get(player);
        dev.movingcastle.thaumicconcilium.world.CrimsonState.set(player, s.withFlesh(n));
        ctx.getSource().sendSuccess(() -> Component.literal("QA: flesh " + n), false);
        return 1;
    }

    /** Phase 8-4 QA: sets the absorbed Protolimb count (6 lets the wand gather Solid Void) without the research. */
    private static int protolimbs(CommandContext<CommandSourceStack> ctx, int n) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        var s = dev.movingcastle.thaumicconcilium.world.CrimsonState.get(player);
        dev.movingcastle.thaumicconcilium.world.CrimsonState.set(player, s.withProtolimbs(n));
        ctx.getSource().sendSuccess(() -> Component.literal("QA: protolimbs " + n), false);
        return 1;
    }

    private static int ethereal(CommandContext<CommandSourceStack> ctx, boolean on) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        var s = dev.movingcastle.thaumicconcilium.world.CrimsonState.get(player);
        dev.movingcastle.thaumicconcilium.world.CrimsonState.set(player, s.withEthereal(on));
        ctx.getSource().sendSuccess(() -> Component.literal("QA: ethereal " + on), false);
        return 1;
    }

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> presets(
            CommandContext<CommandSourceStack> ctx, com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(
                java.util.stream.Stream.concat(java.util.stream.Stream.of("none", DRUM_AURA), FocusPresets.ALL.stream().map(FocusPresets.Preset::id)), builder);
    }

    /** QA-only focus (not a preset: no research or lang): Aura > Frost, to see the drum stance's radius and cost. */
    private static final String DRUM_AURA = "qa_drum_aura";

    private static ItemStack drumAura() {
        ItemStack focus = new ItemStack(com.leclowndu93150.thaumaturge.registry.TTItems.FOCUS_3.get());
        ResourceLocation aura = ResourceLocation.fromNamespaceAndPath("thaumaturge", "aura");
        ResourceLocation frost = ResourceLocation.fromNamespaceAndPath("thaumaturge", "frost");
        java.util.function.BiFunction<ResourceLocation, java.util.List<com.leclowndu93150.thaumaturge.api.spell.SpellNode>, com.leclowndu93150.thaumaturge.api.spell.SpellNode> node =
                (part, kids) -> new com.leclowndu93150.thaumaturge.api.spell.SpellNode(
                        net.minecraft.resources.ResourceKey.create(com.leclowndu93150.thaumaturge.api.spell.part.SpellPart.REGISTRY_KEY, part),
                        java.util.Optional.empty(), java.util.Map.of(), kids);
        var root = node.apply(com.leclowndu93150.thaumaturge.api.spell.Spell.ORIGIN.location(),
                java.util.List.of(node.apply(aura, java.util.List.of(node.apply(frost, java.util.List.of())))));
        com.leclowndu93150.thaumaturge.api.spell.Spells.setSpell(focus,
                new com.leclowndu93150.thaumaturge.api.spell.Spell(com.leclowndu93150.thaumaturge.api.spell.CastStyle.INSTANT, root));
        focus.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("QA Aura > Frost"));
        return focus;
    }

    private static ItemStack preset(String id) {
        if (id.equals(DRUM_AURA)) {
            return drumAura();
        }
        return FocusPresets.ALL.stream().filter(p -> p.id().equals(id)).findFirst().map(FocusPresets.Preset::stack).orElse(ItemStack.EMPTY);
    }

    private static int guard(CommandContext<CommandSourceStack> ctx, String what, int n) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        dev.movingcastle.thaumicconcilium.spell.Riposte.qa(ctx.getSource().getPlayerOrException(), what, n);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: guard " + what), false);
        return 1;
    }

    private static int knot(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String state = StringArgumentType.getString(ctx, "state");
        if (!dev.movingcastle.thaumicconcilium.fae.FaeQa.knot(player, state)) {
            ctx.getSource().sendFailure(Component.literal("QA: state must be ready, resting, frayed, dead or cut"));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.literal("QA: gave a " + state + " knot"), false);
        return 1;
    }

    /** {@code qa companion <seconds>}; public so a GameTest can call it. */
    public static int companion(ServerPlayer player, int seconds, CommandSourceStack source) {
        var fae = dev.movingcastle.thaumicconcilium.fae.FaeQa.companion(player, seconds);
        if (fae == null) {
            source.sendFailure(Component.literal("QA: could not spawn the companion"));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("QA: a companion for " + seconds + " seconds"), false);
        return 1;
    }

    private static int lithograph(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        dev.movingcastle.thaumicconcilium.lithograph.Lithograph.set(player, new dev.movingcastle.thaumicconcilium.lithograph.Lithograph.State(
                true, false, java.util.List.of(dev.movingcastle.thaumicconcilium.lithograph.Lithograph.playerTarget(player.getUUID()), "", "", "")));
        ctx.getSource().sendSuccess(() -> Component.literal("QA: lithographed, watching yourself"), false);
        return 1;
    }

    private static int lithographMind(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        net.minecraft.core.BlockPos pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
        var link = new dev.movingcastle.thaumicconcilium.item.SeeingEye.Link(ctx.getSource().getLevel().dimension(), pos);
        dev.movingcastle.thaumicconcilium.lithograph.Lithograph.set(player, new dev.movingcastle.thaumicconcilium.lithograph.Lithograph.State(
                true, false, java.util.List.of(dev.movingcastle.thaumicconcilium.lithograph.Lithograph.mindTarget(link),
                        dev.movingcastle.thaumicconcilium.lithograph.Lithograph.playerTarget(player.getUUID()), "", "")));
        ctx.getSource().sendSuccess(() -> Component.literal("QA: lithographed, slot 1 watching the mind at " + pos.toShortString()), false);
        return 1;
    }

    private static int valet(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        net.minecraft.core.BlockPos pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
        net.minecraft.server.level.ServerLevel level = ctx.getSource().getLevel();
        var at = new com.leclowndu93150.thaumaturge.api.golems.seals.SealPos(pos, net.minecraft.core.Direction.UP);
        if (!com.leclowndu93150.thaumaturge.content.golem.seals.SealHandler.place(level, at, ThaumicConcilium.id("valet"),
                dev.movingcastle.thaumicconcilium.registry.TCSeals.VALET.get(), player)) {
            ctx.getSource().sendFailure(Component.literal("QA: a seal is already there"));
            return 0;
        }
        var seal = com.leclowndu93150.thaumaturge.content.golem.seals.SealHandler.getSealEntity(level, at);
        net.minecraft.world.item.ItemStack phrase = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PAPER);
        phrase.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("open sesame"));
        seal.filter().orElseThrow().setStack(dev.movingcastle.thaumicconcilium.golem.ValetBehavior.PHRASE_SLOT, phrase);
        seal.markChanged(level);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: Valet seal placed, phrase 'open sesame'"), false);
        return 1;
    }

    private static int research(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ResearchGrants.grantAll(player);
        AspectPools.grantAllForCommand(player, 100);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: all research and aspects granted"), false);
        return 1;
    }

    private static int portal(CommandContext<CommandSourceStack> ctx, boolean boss) {
        net.minecraft.world.phys.Vec3 pos = net.minecraft.commands.arguments.coordinates.Vec3Argument.getVec3(ctx, "pos");
        return dev.movingcastle.thaumicconcilium.entity.mob.LesserCrimsonPortal.summon(ctx.getSource().getLevel(), pos, boss) != null ? 1 : 0;
    }

    /** Builds the ring and centre at {@code pos} and forms the hex; {@code chained} also opens its chained rift. */
    private static int hex(CommandContext<CommandSourceStack> ctx, boolean lesser, boolean chained) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        net.minecraft.core.BlockPos pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
        net.minecraft.server.level.ServerLevel level = ctx.getSource().getLevel();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(pos.offset(dx, 0, dz), dx == 0 && dz == 0
                        ? (lesser ? com.leclowndu93150.thaumaturge.registry.TTBlocks.PAVING_STONE_BARRIER.get() : net.minecraft.world.level.block.Blocks.BEDROCK).defaultBlockState()
                        : com.leclowndu93150.thaumaturge.registry.TTBlocks.STONE_ANCIENT.get().defaultBlockState(), 3);
            }
        }
        dev.movingcastle.thaumicconcilium.rift.Hexes.form(level, pos, lesser);
        if (chained) {
            level.setBlock(pos.above(), com.leclowndu93150.thaumaturge.registry.TTBlocks.JAR_NODE.get().defaultBlockState(), 3);
            dev.movingcastle.thaumicconcilium.rift.Hexes.chain(level, pos.above(), pos);
        }
        return 1;
    }

    private static int hexTamed(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        hex(ctx, true, false);
        net.minecraft.core.BlockPos pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
        net.minecraft.server.level.ServerLevel level = ctx.getSource().getLevel();
        if (!(level.getBlockEntity(pos) instanceof dev.movingcastle.thaumicconcilium.block.HexBlockEntity hex)) {
            return 0;
        }
        hex.setHasRift(true);
        var rift = com.leclowndu93150.thaumaturge.registry.TTEntities.FLUX_RIFT.get().create(level);
        rift.reseed(level.random.nextInt());
        rift.moveTo(pos.getX() + 0.5, pos.getY() + 3.5, pos.getZ() + 0.5, 0.0F, 0.0F);
        rift.resize(25);
        level.addFreshEntity(rift);
        dev.movingcastle.thaumicconcilium.rift.ConciliumRifts.mark(rift, dev.movingcastle.thaumicconcilium.rift.ConciliumRifts.Kind.TAMED, pos);
        ctx.getSource().sendSuccess(() -> Component.literal("QA: a lesser hex with a tamed rift"), false);
        return 1;
    }

    private static int verdict(CommandContext<CommandSourceStack> ctx, String verdict) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return dev.movingcastle.thaumicconcilium.world.QaStaging.verdict(ctx.getSource(), ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "key"), verdict);
    }

    /** A native flux rift (Thaumaturge's own) of that size at {@code pos}. */
    private static int rift(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        net.minecraft.core.BlockPos pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
        var level = ctx.getSource().getLevel();
        var rift = com.leclowndu93150.thaumaturge.registry.TTEntities.FLUX_RIFT.get().create(level);
        if (rift == null) {
            return 0;
        }
        rift.reseed(level.random.nextInt());
        rift.moveTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0F, 0.0F);
        rift.resize(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "size"));
        level.addFreshEntity(rift);
        return 1;
    }

    /** A destabilized crystal at {@code pos} holding {@code amount} of {@code aspect}. */
    private static int crystal(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        net.minecraft.core.BlockPos pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
        var level = ctx.getSource().getLevel();
        level.setBlock(pos, dev.movingcastle.thaumicconcilium.registry.TCBlocks.DESTABILIZED_CRYSTAL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof dev.movingcastle.thaumicconcilium.block.DestabilizedCrystalBlockEntity crystal) {
            crystal.charge(ResourceLocationArgument.getId(ctx, "aspect"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount"));
        }
        return 1;
    }

    private static int focus(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ItemStack stack = preset(StringArgumentType.getString(ctx, "preset"));
        if (stack.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("QA: no focus preset " + StringArgumentType.getString(ctx, "preset")));
            return 0;
        }
        ctx.getSource().getPlayerOrException().getInventory().placeItemBackInInventory(stack);
        return 1;
    }

    private static int caster(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "item");
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(id));
        if (stack.isEmpty() || !(stack.getItem() instanceof FocusCaster caster)) {
            ctx.getSource().sendFailure(Component.literal("QA: " + id + " is not a caster (is its mod loaded?)"));
            return 0;
        }
        String presetId = StringArgumentType.getString(ctx, "preset");
        if (!presetId.equals("none")) {
            caster.socketFocus(stack, preset(presetId));
        }
        if (stack.getItem() instanceof ItemWand) {
            WandVisHelper.fill(stack);
        }
        ctx.getSource().getPlayerOrException().getInventory().placeItemBackInInventory(stack);
        return 1;
    }
}
