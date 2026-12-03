package dev.movingcastle.thaumicconcilium.client;

import com.leclowndu93150.thaumaturge.content.particle.SparkleParticleOptions;
import dev.movingcastle.thaumicconcilium.fae.KnotCue;
import dev.movingcastle.thaumicconcilium.network.KnotCuePayload;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/**
 * C4c part 4: the last Tally Knot cue per entity. {@link KnotClient} reads it for the item model state; arrival also spawns the
 * motes (answered: rising; thin land: falling and fading before the ground; cult and nothing to give: none).
 */
public final class KnotCues {
    /** A received cue; {@code at} is the client game time at receipt. */
    public record Cue(boolean offhand, byte cue, float dirX, float dirZ, long at) {
    }

    /** An entry older than this (ticks) is dropped when read. */
    public static final long KEEP_TICKS = 40L;
    /** PROVISIONAL(c4c-knot-motes): the pale light of the fae palette (crystal_ordo's pale end). */
    public static final int LIGHT = 0xD9E6FF;
    private static final int ANSWER_MOTES = 8;
    private static final int THIN_MOTES = 6;

    private static final Map<Integer, Cue> CUES = new HashMap<>();

    private KnotCues() {
    }

    public static void put(KnotCuePayload p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        CUES.put(p.entityId(), new Cue(p.offhand(), p.cue(), p.dirX(), p.dirZ(), level.getGameTime()));
        Entity e = level.getEntity(p.entityId());
        if (e instanceof LivingEntity holder) {
            motes(level, holder, p.offhand(), KnotCue.byId(p.cue()));
        }
    }

    /** The last cue for an entity, or null; an entry older than {@link #KEEP_TICKS} is dropped here. */
    public static Cue get(int entityId) {
        Cue c = CUES.get(entityId);
        if (c == null) {
            return null;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level.getGameTime() - c.at() >= KEEP_TICKS) {
            CUES.remove(entityId);
            return null;
        }
        return c;
    }

    /** Which arm holds the knot. */
    public static HumanoidArm armOf(LivingEntity holder, boolean offhand) {
        HumanoidArm main = holder.getMainArm();
        return offhand ? main.getOpposite() : main;
    }

    private static void motes(ClientLevel level, LivingEntity holder, boolean offhand, KnotCue cue) {
        if (cue != KnotCue.ANSWER && cue != KnotCue.THIN) {
            return;
        }
        double s = armOf(holder, offhand) == HumanoidArm.RIGHT ? 1.0 : -1.0;
        boolean firstPerson = holder == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson();
        double yaw = Math.toRadians(firstPerson ? holder.getYRot() : holder.yBodyRot);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);        // facing
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);       // the holder's right
        // first person: the hand in view, low in front of the eyes; otherwise the arm, at about chest height
        double reach = firstPerson ? 0.6 : 0.45;
        double side = firstPerson ? 0.4 : 0.35;
        double x = holder.getX() + fx * reach + rx * side * s;
        double z = holder.getZ() + fz * reach + rz * side * s;
        double y = firstPerson ? holder.getEyeY() - 0.4 : holder.getY() + holder.getBbHeight() * 0.6;
        var rng = level.random;
        if (cue == KnotCue.ANSWER) {
            // light, rising out of the loop; friction 1 keeps the drift, gravity 0
            for (int i = 0; i < ANSWER_MOTES; i++) {
                level.addParticle(new SparkleParticleOptions(LIGHT, 1.0F, i, 1.0F, 0.0F, 6, false),
                        x + (rng.nextDouble() - 0.5) * 0.12, y + (rng.nextDouble() - 0.5) * 0.1, z + (rng.nextDouble() - 0.5) * 0.12,
                        0.0, 0.025 + rng.nextDouble() * 0.015, 0.0);
            }
        } else {
            // light, falling: gentle gravity, and the particle's own fade ends it well before the ground (about 0.7 blocks of fall)
            for (int i = 0; i < THIN_MOTES; i++) {
                level.addParticle(new SparkleParticleOptions(LIGHT, 1.0F, i, 1.0F, 0.03F, 5, false),
                        x + (rng.nextDouble() - 0.5) * 0.12, y + (rng.nextDouble() - 0.5) * 0.1, z + (rng.nextDouble() - 0.5) * 0.12,
                        0.0, -0.02, 0.0);
            }
        }
    }
}
