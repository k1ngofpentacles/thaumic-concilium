package dev.movingcastle.thaumicconcilium.spell;

import com.mojang.serialization.Codec;
import dev.movingcastle.castlelib.mobcast.CastBudget;
import dev.movingcastle.thaumicconcilium.TCConfig;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * What a mob playing a Thaumaturge's Drum summons (casting mobs C3): each summon is paid from the mob's cast budget and carries
 * its summoner's UUID, and while the summoner is loaded the summon fights the summoner's enemies only (the sides rules in the
 * brief). Idle cost: every handler returns at once while no mob has summoned ({@link #SUMMONS} empty). Server thread only.
 * Players are not touched: their drum summons free and untagged.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class DrumSummons {
    private DrumSummons() {
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ThaumicConcilium.MODID);
    /** The summoner's UUID as a string; empty (the default) = not a drum summon. */
    public static final Supplier<AttachmentType<String>> SUMMONER = ATTACHMENTS.register("drum_summoner",
            () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());

    /** summoner UUID -> loaded summons. */
    private static final Map<UUID, Set<UUID>> SUMMONS = new HashMap<>();
    /** True while a summoner's new target is being pushed to its summons (they skip their own filter). */
    private static boolean pushing;

    /** Centivis one summon costs (the config, in vis). */
    public static int costCentivis() {
        return (int) Math.ceil(TCConfig.MOB_SUMMON_COST_VIS.get() * 100.0 - 1e-4);
    }

    /** A non-player pays one summon from its budget: false (nothing taken) if it cannot. Only a {@link Mob} can. */
    public static boolean pay(LivingEntity user) {
        if (!(user instanceof Mob mob)) {
            return false;
        }
        int cost = costCentivis();
        return cost <= 0 || CastBudget.of(mob).pay(cost);
    }

    /** Tags a freshly spawned summon with its summoner and gives it the summoner's target. Call after it is in the level. */
    public static void adopt(LivingEntity summoner, Mob summon) {
        summon.setData(SUMMONER.get(), summoner.getUUID().toString());
        SUMMONS.computeIfAbsent(summoner.getUUID(), k -> new HashSet<>()).add(summon.getUUID());
        if (summoner instanceof Mob m && m.getTarget() != null && m.getTarget().isAlive()) {
            summon.setTarget(m.getTarget());
        }
    }

    /** The summoner's UUID, or null if this is not a drum summon. */
    public static UUID summonerOf(Entity e) {
        if (!e.hasData(SUMMONER.get())) {
            return null;
        }
        String s = e.getData(SUMMONER.get());
        if (s.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(s);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static LivingEntity loaded(Entity near, UUID id) {
        return near.level() instanceof ServerLevel sl && sl.getEntity(id) instanceof LivingEntity l && l.isAlive() ? l : null;
    }

    private static boolean allied(Entity a, Entity b) {
        return a == b || a.isAlliedTo(b) || b.isAlliedTo(a);
    }

    /** Whether {@code t} is on the summoner's side: itself, an ally, or a summon of it or of an ally. */
    private static boolean friendly(Entity near, LivingEntity summoner, LivingEntity t) {
        if (allied(summoner, t)) {
            return true;
        }
        UUID other = summonerOf(t);
        if (other == null) {
            return false;
        }
        if (other.equals(summoner.getUUID())) {
            return true;
        }
        LivingEntity theirs = loaded(near, other);
        return theirs != null && allied(summoner, theirs);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (SUMMONS.isEmpty() || pushing || event.isCanceled()) {
            return;
        }
        LivingEntity self = event.getEntity();
        if (self.level().isClientSide()) {
            return;
        }
        LivingEntity next = event.getNewAboutToBeSetTarget();
        UUID mine = summonerOf(self);
        if (mine != null) {
            // a summon: it fights its summoner's enemies only
            LivingEntity summoner = loaded(self, mine);
            if (summoner != null && next != null && next != summoner) {
                if (friendly(self, summoner, next) || !isEnemyOf(summoner, self, next)) {
                    event.setCanceled(true);
                }
            } else if (summoner != null && next == summoner) {
                event.setCanceled(true);
            }
            return;
        }
        if (next != null) {
            // anyone on a summoner's side refuses that summoner's summons
            UUID theirs = summonerOf(next);
            if (theirs != null) {
                LivingEntity summoner = loaded(self, theirs);
                if (summoner != null && allied(self, summoner)) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
        // a summoner: its loaded summons follow its new target
        Set<UUID> mine2 = SUMMONS.get(self.getUUID());
        if (mine2 != null && next != null && self.level() instanceof ServerLevel sl) {
            pushing = true;
            try {
                for (UUID id : List.copyOf(mine2)) {
                    if (sl.getEntity(id) instanceof Mob summon && summon.isAlive() && !friendly(summon, self, next)) {
                        summon.setTarget(next);
                    }
                }
            } finally {
                pushing = false;
            }
        }
    }

    private static boolean isEnemyOf(LivingEntity summoner, LivingEntity summon, LivingEntity t) {
        return (summoner instanceof Mob m && m.getTarget() == t) || summoner.getLastHurtByMob() == t || summon.getLastHurtByMob() == t;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        UUID s = summonerOf(mob);
        if (s != null) {
            SUMMONS.computeIfAbsent(s, k -> new HashSet<>()).add(mob.getUUID());
        }
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (SUMMONS.isEmpty() || event.getLevel().isClientSide()) {
            return;
        }
        Entity e = event.getEntity();
        SUMMONS.remove(e.getUUID());
        UUID s = summonerOf(e);
        if (s != null) {
            Set<UUID> set = SUMMONS.get(s);
            if (set != null) {
                set.remove(e.getUUID());
                if (set.isEmpty()) {
                    SUMMONS.remove(s);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        SUMMONS.clear();
    }

    /** Tests: whether anything is indexed. */
    public static boolean indexed(UUID summoner) {
        return SUMMONS.containsKey(summoner);
    }
}
