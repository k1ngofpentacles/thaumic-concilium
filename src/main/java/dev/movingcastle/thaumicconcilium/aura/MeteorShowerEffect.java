package dev.movingcastle.thaumicconcilium.aura;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.movingcastle.gadomancy.aura.effect.AuraEffect;
import dev.movingcastle.gadomancy.aura.effect.AuraEffectType;
import dev.movingcastle.thaumicconcilium.registry.TCAuraEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Original terminus effect ({@code GadomancyIntegration.java:280-299}, stone shower {@code :348-359}): every 600 ticks one random block
 * within 32 blocks is the target of one randomly chosen meteor: 10 explosive orbs ({@code EntityExplosiveOrb}, strength 20, fire) dropped from the build limit
 * or, with Thaumic Horizons, five falling Overanimated (the Brethren Moon, uniform choice as the original's list). Unbound (user decision
 * g1-design 6); the Blood Magic and AM2 meteor kinds need mods we do not port.
 * The orb is a vanilla {@link LargeFireball} (no new entity type, no renderer): see {@link MeteorOrb}.
 */
public record MeteorShowerEffect(Timing timing) implements AuraEffect {
    public static final MapCodec<MeteorShowerEffect> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Timing.CODEC.forGetter(MeteorShowerEffect::timing)).apply(i, MeteorShowerEffect::new));

    public static final int ORBS = 10;
    public static final int STRENGTH = 20;

    @Override
    public AuraEffectType<?> type() {
        return TCAuraEffects.METEOR_SHOWER.get();
    }

    @Override
    public boolean affectsEntities() {
        return false;
    }

    @Override
    public int blockCount(RandomSource random) {
        return 1;
    }

    /** The original's meteor list here: the stone shower, plus the Brethren Moon when Thaumic Horizons is loaded (Blood Magic and AM2 kinds are not ported). */
    public static int kindCount() {
        return net.neoforged.fml.ModList.get().isLoaded("thaumichorizons") ? 2 : 1;
    }

    @Override
    public void affectBlock(ServerLevel level, BlockPos origin, BlockPos block) {
        if (level.random.nextInt(kindCount()) == 0) {
            stoneShower(level, block);
        } else {
            brethrenMoon(level, block);
        }
    }

    /** Original {@code spawnBrethrenMoon} ({@code GadomancyIntegration.java:333-346}): five persistent Overanimated drop from the build limit around the block. */
    public static void brethrenMoon(ServerLevel level, BlockPos block) {
        for (int i = 0; i < 5; i++) {
            dev.movingcastle.thaumicconcilium.entity.mob.Overanimated mob =
                    dev.movingcastle.thaumicconcilium.registry.TCEntities.OVERANIMATED.get().create(level);
            mob.setPersistenceRequired();
            mob.moveTo(block.getX() - 2.0 + level.random.nextGaussian() * 4.0, level.getMaxBuildHeight(),
                    block.getZ() - 2.0 + level.random.nextGaussian() * 4.0, 0.0F, 0.0F);
            level.addFreshEntity(mob);
        }
    }

    /** Original {@code spawnStoneShower}: ten explosive orbs from the build limit. */
    public static void stoneShower(ServerLevel level, BlockPos block) {
        for (int i = 0; i < ORBS; i++) {
            MeteorOrb orb = new MeteorOrb(level, STRENGTH);
            orb.setPos(block.getX(), level.getMaxBuildHeight(), block.getZ());
            orb.setDeltaMovement((-0.5 + level.random.nextGaussian()) * 0.1, -0.1, (-0.5 + level.random.nextGaussian()) * 0.1);
            level.addFreshEntity(orb);
        }
    }

    /**
     * A vanilla fireball (type {@code minecraft:fireball}, so clients draw an ordinary fireball) flying like TC4's explosive orb: drag 0.99,
     * gravity 0.01, gone after 500 ticks. A plain fireball's 0.95 inertia would stop it two blocks from the sky. The subclass is server-side
     * only; a saved one reloads as a plain fireball.
     */
    public static final class MeteorOrb extends LargeFireball {
        public MeteorOrb(Level level, int strength) {
            super(EntityType.FIREBALL, level);
            this.accelerationPower = 0.0;
            CompoundTag tag = new CompoundTag();
            tag.putByte("ExplosionPower", (byte) strength);
            this.readAdditionalSaveData(tag);
        }

        @Override
        protected float getInertia() {
            return 0.99F;
        }

        @Override
        public void tick() {
            super.tick();
            if (!level().isClientSide) {
                setDeltaMovement(getDeltaMovement().add(0.0, -0.01, 0.0));
                if (tickCount > 500) {
                    discard();
                }
            }
        }

        /** Test hook: the explosion power set above. */
        public int strength() {
            CompoundTag tag = new CompoundTag();
            this.addAdditionalSaveData(tag);
            return tag.getByte("ExplosionPower");
        }
    }
}
