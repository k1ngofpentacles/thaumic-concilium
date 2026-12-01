package dev.movingcastle.thaumicconcilium.compat.sable;

import com.snissac.sabletrees.fell.FellRules;
import com.snissac.sabletrees.fell.TreeFeller;
import com.snissac.sabletrees.fell.TreeMods;
import com.snissac.sabletrees.fell.TreeScanner;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

/**
 * Sable Trees types only: fells a natural tree in the dash's step, toward the dash. Reached only through {@link BashSable}.
 * The route is Sable Trees' own lightning strike ({@code LightningStrikes.strike}, 0.7.0; {@code SableTrees.crackAndFell} of the 0.6.0
 * source is gone): {@code TreeMods.topple} first (the registered mods, Dynamic Trees through {@code sabletrees_dtcompat}), then
 * {@code scanAboveCut} + {@code isNatural} + {@code TreeFeller.fell}.
 */
final class TreesBash {
    /** The sentinel Sable Trees passes for "no stump column" (lightning does the same). */
    private static final int NO_STUMP = -1073741824;
    /** The push of an unnotched fall, as the 7 argument {@code fell} uses. */
    private static final double SLIDE = 0.35;

    private TreesBash() {
    }

    /** True when a tree was felled this tick. */
    static boolean fell(ServerPlayer player, Vec3 dir, double step) {
        ServerLevel level = player.serverLevel();
        AABB ahead = player.getBoundingBox().move(dir.x * step, 0.0, dir.z * step).inflate(0.05);
        BlockPos hit = null;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(ahead.minX, ahead.minY, ahead.minZ),
                BlockPos.containing(ahead.maxX, ahead.maxY, ahead.maxZ))) {
            if (TreeScanner.isLog(level.getBlockState(p)) && (hit == null || p.getY() < hit.getY())) {
                hit = p.immutable();
            }
        }
        if (hit == null) {
            return false;
        }
        BlockPos base = TreeScanner.findTrunkBase(level, hit);
        if (base == null) {
            return false;
        }
        Vector3d fall = new Vector3d(dir.x, 0.0, dir.z);
        if (TreeMods.topple(level, base, hit, fall, hit.getY() - base.getY() + 1)) {
            return true;
        }
        TreeScanner.Tree tree = TreeScanner.scanAboveCut(level, base.below());
        if (tree.logs().isEmpty() || !TreeScanner.isNatural(level, tree)) {
            return false;
        }
        return TreeFeller.fell(level, tree, base, fall, NO_STUMP, NO_STUMP, FellRules.lightningPush, SLIDE) != null;
    }
}
