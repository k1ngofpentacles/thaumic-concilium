package dev.movingcastle.thaumicconcilium.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Overanimated's blood burst (original {@code ClientProxy.bloodsplosion}): fifty slime-ball breaking particles stained red, each from
 * a random height up to two blocks above the spot, flung out at 0.15 x (1..3) in a random direction plus a little up, living
 * {@code 66 / (random * 0.9 + 0.1)} ticks. Client only; one burst per death.
 */
public final class BloodBurst {
    private BloodBurst() {
    }

    public static void spawn(double x, double y, double z) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        for (int i = 0; i < 50; i++) {
            Minecraft.getInstance().particleEngine.add(new Drop(level, x, y + level.random.nextFloat() * 2.0F, z));
        }
    }

    /** One blood drop: the breaking particle of a slime ball with the original's tint, speed and lifetime. */
    private static final class Drop extends BreakingItemParticle {
        Drop(ClientLevel level, double x, double y, double z) {
            super(level, x, y, z, new ItemStack(Items.SLIME_BALL));
            if (level.random.nextBoolean()) {
                this.setColor(0.8F, 0.0F, 0.0F);
                this.setAlpha(0.4F);
            } else {
                this.setColor(0.6F, 0.0F, 0.0F);
                this.setAlpha(0.6F);
            }
            double dx = level.random.nextFloat() * 2.0 - 1.0;
            double dy = level.random.nextFloat() * 2.0 - 1.0;
            double dz = level.random.nextFloat() * 2.0 - 1.0;
            float speed = (float) (level.random.nextDouble() + level.random.nextDouble() + 1.0) * 0.15F;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 1.0E-6) {
                len = 1.0;
            }
            this.xd = dx / len * speed * 0.964;
            this.yd = dy / len * speed * 0.964 + 0.1F;
            this.zd = dz / len * speed * 0.964;
            this.lifetime = (int) (66.0F / (level.random.nextFloat() * 0.9F + 0.1F));
        }
    }
}
