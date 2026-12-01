package dev.movingcastle.thaumicconcilium.client;

import dev.movingcastle.thaumicbases.api.bracelet.BraceletApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * The casting bracelet worn in the Curios slot, the only caster that bashes (S5b-7), for the "cannot bash" cue. Loaded only
 * with Thaumic Bases ({@code ThaumicBasesCompat.BASES}).
 */
final class BashBracelets {
    private BashBracelets() {
    }

    static ItemStack worn(LivingEntity who) {
        return BraceletApi.curio(who);
    }
}
