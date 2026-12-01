package dev.movingcastle.thaumicconcilium.entity;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import dev.movingcastle.thaumicconcilium.spell.SpellTrees;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The Alchemist's Spree field (original {@code DistortionEffectEntity}): follows its owner while they channel the Spree
 * focus and ends the moment they stop. It draws a 3x3x3 shimmering cube (client renderer); the server tick only keeps it
 * attached. Checks run in the original's order: owner present, within 2 blocks, using an item, that item a focus caster
 * whose spell holds the Spree part (the original tested the main-hand wand's focus; the port tests the item in use).
 */
public class DistortionEffect extends Entity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(DistortionEffect.class, EntityDataSerializers.OPTIONAL_UUID);

    /** Kept 1:1 with the original (random start, unused by the renderer); not synced. */
    public int age;
    /** QA/harness only, never saved: while above 0 the owner checks are skipped, it counts down and ends at 0. */
    public int showTicks;

    public DistortionEffect(EntityType<? extends DistortionEffect> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setDeltaMovement(0.0, 0.0, 0.0);
        this.age = this.random.nextInt(100000);
    }

    @Nullable
    public UUID ownerId() {
        return this.entityData.get(OWNER).orElse(null);
    }

    public void setOwner(@Nullable UUID owner) {
        this.entityData.set(OWNER, Optional.ofNullable(owner));
    }

    @Nullable
    public Player owner() {
        UUID id = ownerId();
        return id == null ? null : level().getPlayerByUUID(id);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, Optional.empty());
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            return;
        }
        if (this.showTicks > 0) {
            if (--this.showTicks == 0) {
                discard();
            }
            return;
        }
        Player owner = owner();
        if (owner == null || owner.distanceToSqr(this) > 4.0 || !owner.isUsingItem() || !channelsSpree(owner.getUseItem())) {
            discard();
            return;
        }
        setPos(owner.getX(), owner.getY(), owner.getZ());
        this.age++;
    }

    /** True when the stack is a focus caster whose socketed focus spell holds the Alchemist's Spree part. */
    public static boolean channelsSpree(ItemStack used) {
        if (!(used.getItem() instanceof FocusCaster caster)) {
            return false;
        }
        ItemStack focus = caster.socketedFocus(used);
        if (focus.isEmpty()) {
            return false;
        }
        Spell spell = Spells.spellOf(focus);
        return spell != null && SpellTrees.contains(spell, SpellTrees.part("alchemist_spree"));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setOwner(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.age = tag.getInt("age");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        UUID owner = ownerId();
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putInt("age", this.age);
    }
}
