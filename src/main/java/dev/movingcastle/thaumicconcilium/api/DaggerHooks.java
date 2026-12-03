package dev.movingcastle.thaumicconcilium.api;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The Crimson Dagger's mechanics (raise, gaze, stab, self-cut). Interstice sets this (split, 2026-12-03); with none set the
 * dagger is a plain blade: its attack attributes, no use.
 */
public final class DaggerHooks {
    /** The dagger's overridden item calls; each is asked by the item first. */
    public interface Mechanics {
        InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand);

        void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining);

        void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining);

        boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker);

        boolean onLeftClickEntity(ItemStack stack, Player player, Entity target);

        int getUseDuration(ItemStack stack, LivingEntity entity);

        UseAnim getUseAnimation(ItemStack stack);

        /** True while a bleed's damage is being dealt (read by the Crimson Blood drop). */
        boolean bleeding();
    }

    private static volatile Mechanics mechanics;

    private DaggerHooks() {
    }

    /** Interstice sets this (split, 2026-12-03); with none set the dagger is a plain blade. */
    public static void setMechanics(@Nullable Mechanics m) {
        mechanics = m;
    }

    @Nullable
    public static Mechanics mechanics() {
        return mechanics;
    }

    /** True while a bleed's damage is being dealt; false with no mechanics set. */
    public static boolean bleeding() {
        Mechanics m = mechanics;
        return m != null && m.bleeding();
    }
}
