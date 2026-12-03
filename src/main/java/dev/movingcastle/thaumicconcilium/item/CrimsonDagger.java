package dev.movingcastle.thaumicconcilium.item;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.api.DaggerHooks;
import dev.movingcastle.thaumicconcilium.network.DaggerFxPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Crimson Dagger (ours; user design 2026-11-21): weak and fast, the Crimson Initiation tool. Since the split (2026-12-03)
 * its raise, gaze, stab and self-cut live in Interstice and reach the item through {@link DaggerHooks}; with none set it is a
 * plain blade (its attack attributes, no use) that still leaves Crimson Blood ({@link DaggerEvents}) and plays its poses.
 */
public class CrimsonDagger extends Item {
    /** PROVISIONAL (a branch decision): ticks of holding right-click before the dagger counts as raised. Proposal 15 (0.75 s). Read by the pose clock. */
    public static final int RAISE_TICKS = 15;
    /** Sub-decision (memo): a stab while raised spends the charge, so the raise recharges from nothing. Read by the pose clock. */
    public static final boolean STAB_SPENDS_CHARGE = true;
    /** Animation clock lengths, shared with the client ({@code DaggerAnim}). */
    public static final int STAB_TICKS = 6;
    public static final int CUT_TICKS = 16;
    public static final int LOWER_TICKS = 4;
    /** The tick of the cut animation on which the blade meets the palm (the harness marker {@code dagger_cut} is stamped). */
    public static final int CUT_MARK_TICK = 8;

    /** Every crimson cultist, bosses included (the Crimson Blood drop). */
    public static final TagKey<EntityType<?>> CRIMSON_CULTISTS = TagKey.create(Registries.ENTITY_TYPE, ThaumicConcilium.id("crimson_cultists"));

    /** Attack damage 3 (player base 1 + 2) and speed 2.6: a vanilla sword's 1.6, plus 1. */
    public static final double ATTACK_DAMAGE_BONUS = 2.0;
    public static final double ATTACK_SPEED_MODIFIER = -1.4;

    public CrimsonDagger(Properties properties) {
        super(properties);
    }

    /** Unbreakable, one per stack, the attack damage and speed above (the same attribute slots a vanilla sword fills). */
    public static Properties properties() {
        return new Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)
                .attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new net.minecraft.world.entity.ai.attributes.AttributeModifier(BASE_ATTACK_DAMAGE_ID,
                                ATTACK_DAMAGE_BONUS, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new net.minecraft.world.entity.ai.attributes.AttributeModifier(BASE_ATTACK_SPEED_ID,
                                ATTACK_SPEED_MODIFIER, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .build());
    }

    /** Drives the poses: the moved mechanics call this (split, 2026-12-03). */
    public static void fx(ServerPlayer player, byte mode, boolean mainHand) {
        if (player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new DaggerFxPayload(player.getId(), mode, mainHand));
    }

    // ---------------------------------------------------------------- the hooks (none set: a plain blade)
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        DaggerHooks.Mechanics m = DaggerHooks.mechanics();
        return m != null ? m.use(level, player, hand) : InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        DaggerHooks.Mechanics m = DaggerHooks.mechanics();
        return m != null ? m.getUseAnimation(stack) : super.getUseAnimation(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        DaggerHooks.Mechanics m = DaggerHooks.mechanics();
        return m != null ? m.getUseDuration(stack, entity) : super.getUseDuration(stack, entity);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        DaggerHooks.Mechanics m = DaggerHooks.mechanics();
        if (m != null) {
            m.onUseTick(level, entity, stack, remaining);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        DaggerHooks.Mechanics m = DaggerHooks.mechanics();
        if (m != null) {
            m.releaseUsing(stack, level, entity, remaining);
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        DaggerHooks.Mechanics m = DaggerHooks.mechanics();
        return m != null ? m.hurtEnemy(stack, target, attacker) : super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        DaggerHooks.Mechanics m = DaggerHooks.mechanics();
        return m != null && m.onLeftClickEntity(stack, player, target);
    }
}
