package dev.movingcastle.thaumicconcilium.entity.mob;

/**
 * What the Dope Squid's renderer reads (the original's {@code squidPitch}, {@code squidYaw}, {@code tentacleAngle}, each lerped
 * with its previous value). It names no Thaumic Bases type, so the client renderer never loads the entity class.
 */
public interface SquidPose {
    float squidPitch(float partialTick);

    float squidYaw(float partialTick);

    float tentacleAngle(float partialTick);
}
