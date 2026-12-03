package dev.movingcastle.thaumicconcilium.client;

import dev.movingcastle.castlelib.client.cast.CastTip;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.FlurryShot;
import dev.movingcastle.thaumicconcilium.spell.CoolingFx;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * The Cooling cast's frost leaves the wand tip: a new shard remembers where the tip was (the renderer slides it from
 * there), and a small cold mist shows at the tip while the caster sprays and for half a second after. Idle cost: one
 * empty-map check per tick.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID, value = Dist.CLIENT)
public final class CoolingTipFx {
    /** Casters seen throwing shards: entity id to their mist state. */
    private static final Int2ObjectOpenHashMap<Mist> CASTERS = new Int2ObjectOpenHashMap<>();

    private static final class Mist {
        long lastShard;
        long stopTick = -1L;
    }

    private CoolingTipFx() {
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ClientLevel level) || !(event.getEntity() instanceof FlurryShot shot)
                || !(shot.getOwner() instanceof LivingEntity owner)) {
            return;
        }
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        Vec3 tip = tipOf(owner, partial);
        if (tip != null) {
            shot.setTipOffset(tip.subtract(shot.position()));
        }
        Mist mist = CASTERS.get(owner.getId());
        if (mist == null) {
            mist = new Mist();
            CASTERS.put(owner.getId(), mist);
        }
        mist.lastShard = level.getGameTime();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (CASTERS.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            CASTERS.clear();
            return;
        }
        long now = level.getGameTime();
        var it = CASTERS.int2ObjectEntrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            Entity e = level.getEntity(entry.getIntKey());
            if (!(e instanceof LivingEntity owner) || e.isRemoved()) {
                it.remove();
                continue;
            }
            Mist mist = entry.getValue();
            boolean channelling = owner.isUsingItem();
            int sinceShard = (int) Math.min(Integer.MAX_VALUE, now - mist.lastShard);
            boolean spraying = channelling && sinceShard < CoolingFx.SPRAY_TICKS;
            if (spraying) {
                mist.stopTick = -1L;
            } else if (mist.stopTick < 0L) {
                mist.stopTick = now;
            }
            int sinceStop = mist.stopTick < 0L ? 0 : (int) (now - mist.stopTick);
            CoolingFx.MistPhase phase = CoolingFx.mistPhase(channelling, sinceShard, sinceStop);
            if (phase == CoolingFx.MistPhase.DONE) {
                it.remove();
                continue;
            }
            Vec3 tip = tipOf(owner, 0.0F);
            if (tip == null) {
                continue;
            }
            var rand = level.random;
            if (phase == CoolingFx.MistPhase.SPRAY) {
                int n = CoolingFx.SPRAY_PARTICLES_MIN + rand.nextInt(CoolingFx.SPRAY_PARTICLES_MAX - CoolingFx.SPRAY_PARTICLES_MIN + 1);
                for (int i = 0; i < n; i++) {
                    level.addParticle(ParticleTypes.SNOWFLAKE, tip.x, tip.y, tip.z,
                            (rand.nextDouble() - 0.5) * CoolingFx.SPRAY_DRIFT,
                            (rand.nextDouble() - 0.5) * CoolingFx.SPRAY_DRIFT,
                            (rand.nextDouble() - 0.5) * CoolingFx.SPRAY_DRIFT);
                }
            } else if (sinceStop % CoolingFx.WISP_EVERY == 0) {
                level.addParticle(ParticleTypes.SNOWFLAKE, tip.x, tip.y, tip.z, 0.0, CoolingFx.WISP_RISE, 0.0);
            }
        }
    }

    @SubscribeEvent
    public static void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CASTERS.clear();
    }

    /** The wand tip of a caster now, in the hand being used (else main hand, then off hand); null when unknown. */
    private static Vec3 tipOf(LivingEntity owner, float partial) {
        if (owner.isUsingItem()) {
            return CastTip.tip(owner, owner.getUsedItemHand(), partial);
        }
        Vec3 tip = CastTip.tip(owner, InteractionHand.MAIN_HAND, partial);
        return tip != null ? tip : CastTip.tip(owner, InteractionHand.OFF_HAND, partial);
    }
}
