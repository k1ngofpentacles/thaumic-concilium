package dev.movingcastle.thaumicconcilium.compat.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Sable types only: the impulse a dash gives a sublevel. Reached only through {@link BashSable}. */
final class SableBash {
    private SableBash() {
    }

    /**
     * Each sublevel whose box meets the player's box moved one step ahead gets one impulse per bash, at the contact point
     * (the nearest point of the player's box to the sublevel's centre, clamped), along {@code dir}, in the sublevel's local frame.
     */
    static void push(ServerPlayer player, Vec3 dir, double step, Set<UUID> pushed) {
        AABB ahead = player.getBoundingBox().move(dir.x * step, 0.0, dir.z * step).inflate(0.05);
        for (SubLevel sub : Sable.HELPER.getAllIntersecting(player.level(), new BoundingBox3d(ahead))) {
            if (!(sub instanceof ServerSubLevel server) || server.isRemoved() || !pushed.add(server.getUniqueId())) {
                continue;
            }
            RigidBodyHandle handle = RigidBodyHandle.of(server);
            if (handle == null) {
                pushed.remove(server.getUniqueId());
                continue;
            }
            Vec3 contact = new Vec3(
                    Math.max(ahead.minX, Math.min(ahead.maxX, server.logicalPose().position().x())),
                    player.getY() + player.getBbHeight() * 0.5,
                    Math.max(ahead.minZ, Math.min(ahead.maxZ, server.logicalPose().position().z())));
            Vec3 local = server.logicalPose().transformPositionInverse(contact);
            Vec3 impulse = server.logicalPose().transformNormalInverse(dir.scale(BashSable.IMPULSE));
            handle.applyImpulseAtPoint(local, impulse);
        }
    }
}
