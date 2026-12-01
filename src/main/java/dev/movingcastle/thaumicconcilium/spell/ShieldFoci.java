package dev.movingcastle.thaumicconcilium.spell;

import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbilities;

/**
 * The guard stance (decided with the user 2026-11-23): a worn bracelet casts with a shield in the off hand only if the spell
 * needs no aim past the shield. The gate is the drum's first-order walk ({@link DrumCastable}) against the delivery tag
 * {@link #GUARD_CASTABLE} ({@code thaumicconcilium:guard_castable}: self, aura, cloud, touch, wall and our riposte); an
 * effect straight off the origin passes, and the aimed effects of {@link DrumCastable#AIMED_EFFECTS} are refused.
 * <p>
 * {@link #TAG} ({@code thaumicconcilium:shield_foci}) only marks our shield parts (riposte, aegis) for tooltips and research
 * text; it is no longer the gate (the old "any tagged node" rule let self + projectile through).
 * A shield in the main hand stays ungated (user decision 8).
 */
public final class ShieldFoci {
    public static final TagKey<SpellPart> TAG = TagKey.create(SpellPart.REGISTRY_KEY, ThaumicConcilium.id("shield_foci"));
    public static final TagKey<SpellPart> GUARD_CASTABLE = TagKey.create(SpellPart.REGISTRY_KEY, ThaumicConcilium.id("guard_castable"));

    /** The shields the shield foci work with (S5b-8): the thaumium line; packs can extend the tag. */
    public static final TagKey<Item> SHIELDS = TagKey.create(Registries.ITEM, ThaumicConcilium.id("shield_foci_shields"));

    private ShieldFoci() {
    }

    /** Any shield in the off hand (the guard stance's test; not a shield-focus test). */
    public static boolean holdsShield(LivingEntity entity) {
        return entity.getOffhandItem().canPerformAction(ItemAbilities.SHIELD_BLOCK);
    }

    /** A shield of the thaumic line in the off hand: the test of every shield focus (S5b-8). */
    public static boolean holdsFocusShield(LivingEntity entity) {
        ItemStack stack = entity.getOffhandItem();
        return stack.canPerformAction(ItemAbilities.SHIELD_BLOCK) && stack.is(SHIELDS);
    }

    /** True when an off-hand shield is held but is not of the thaumic line (the refusal that names the thaumium shield). */
    public static boolean holdsPlainShield(LivingEntity entity) {
        return holdsShield(entity) && !entity.getOffhandItem().is(SHIELDS);
    }

    /** Riposte, Aegis and Bash cast only from the bracelet worn in the Curios slot (S5b-7, S5b-7b); false without Thaumic Bases. */
    public static boolean castFromWornBracelet(LivingEntity caster) {
        return dev.movingcastle.thaumicconcilium.integration.ThaumicBasesCompat.castingFromCurio(caster);
    }

    /** Whether any part of the focus's spell is tagged {@link #TAG} (Riposte, Aegis, Bash). */
    public static boolean isShieldFocus(ItemStack focus, RegistryAccess registries) {
        com.leclowndu93150.thaumaturge.api.spell.Spell spell = com.leclowndu93150.thaumaturge.api.spell.Spells.spellOf(focus);
        if (spell == null) {
            return false;
        }
        var parts = registries.registryOrThrow(SpellPart.REGISTRY_KEY);
        for (var node : spell.root().children()) {
            if (hasShieldPart(node, parts)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasShieldPart(com.leclowndu93150.thaumaturge.api.spell.SpellNode node, net.minecraft.core.Registry<SpellPart> parts) {
        var holder = parts.getHolder(node.part()).orElse(null);
        if (holder != null && holder.is(TAG)) {
            return true;
        }
        for (var child : node.children()) {
            if (hasShieldPart(child, parts)) {
                return true;
            }
        }
        return false;
    }

    /** Whether the focus's spell may be cast from behind a shield: every branch is delivered unaimed from the body. */
    public static boolean castableBehindShield(ItemStack focus, RegistryAccess registries) {
        return DrumCastable.isCastable(focus, registries, GUARD_CASTABLE);
    }
}
