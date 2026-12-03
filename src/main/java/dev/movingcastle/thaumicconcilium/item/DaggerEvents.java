package dev.movingcastle.thaumicconcilium.item;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.api.DaggerHooks;
import dev.movingcastle.thaumicconcilium.registry.TCItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Crimson Blood. Exactly one, guaranteed, when a crimson cultist (tag {@code thaumicconcilium:crimson_cultists}) dies to the
 * dagger's melee hit or to a bleed window ({@link DaggerHooks#bleeding()}, false with no mechanics set); every other death gives
 * nothing (user decision). It is added at the drops event, so it follows the corpse and ignores looting and loot tables.
 */
@EventBusSubscriber(modid = ThaumicConcilium.MODID)
public final class DaggerEvents {
    /** Crimson Blood a dagger kill leaves. */
    public static final int BLOOD_PER_KILL = 1;

    private DaggerEvents() {
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide() || !dead.getType().is(CrimsonDagger.CRIMSON_CULTISTS)) {
            return;
        }
        boolean stab = event.getSource().getDirectEntity() instanceof Player killer && killer.getMainHandItem().is(TCItems.CRIMSON_DAGGER.get());
        if (stab || DaggerHooks.bleeding()) {
            event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY(), dead.getZ(),
                    new ItemStack(TCItems.CRIMSON_BLOOD.get(), BLOOD_PER_KILL)));
        }
    }

}
