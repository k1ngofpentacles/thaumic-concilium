package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.TTSpellParts;
import com.leclowndu93150.thaumaturge.content.entity.EntityCultist;
import com.leclowndu93150.thaumaturge.content.particle.SparkleParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.movingcastle.thaumicconcilium.entity.UpcomingHole;
import dev.movingcastle.thaumicconcilium.registry.TCEntities;
import dev.movingcastle.thaumicconcilium.spell.SpellTrees;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Dissolved (original {@code Dissolved}): a starfield silhouette that no ordinary damage touches. Only out-of-world, in-wall and
 * the kill tags hurt it; a wand whose focus carries the rift part, used on it, kills it. Its melee is out-of-world damage (armour does
 * nothing), and every 200 ticks of age, with a target, it drops an {@link UpcomingHole} at the target's feet.
 */
public class Dissolved extends Monster {
    /** Original: the hole entity is dropped when the age is a multiple of 200. */
    private static final int HOLE_PERIOD = 200;

    public Dissolved(EntityType<? extends Dissolved> type, Level level) {
        super(type, level);
    }

    /** S2-2: natural spawns need a player within 128 blocks who has completed the rift focus research. Eggs, spawners and /summon skip it. */
    private static final net.minecraft.resources.ResourceLocation GATE_RESEARCH =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("thaumaturge", "focus_rift");

    public static boolean naturalSpawnAllowed(ServerLevel level, net.minecraft.core.BlockPos pos) {
        Player nearest = level.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 128.0, false);
        return nearest != null
                && com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess.of(nearest).hasCompleted(GATE_RESEARCH);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.ATTACK_DAMAGE, 10.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 0.4, false));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.4));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 0.4));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        // Original chance 0 = a target check every tick (interval 1 here; vanilla default is 10), as the Samurai.
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 1, true, false, null));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, MadThaumaturge.class, 1, true, false, null));
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, ThaumaturgeEntity.class, 1, true, false, null));
        targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, EntityCultist.class, 1, true, false, null));
    }

    /** Original (TCEntityEventHandler:697): only "outOfWorld" and "inWall" get through; the bypass tag keeps /kill working. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(source.is(DamageTypes.FELL_OUT_OF_WORLD) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))) {
            return false;
        }
        return super.hurt(source, amount);
    }

    /** Original: damage = attack damage, dealt as out-of-world damage (armour ignored). */
    @Override
    public boolean doHurtTarget(Entity target) {
        return target.hurt(damageSources().fellOutOfWorld(), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    /** S2-1: right-click with a caster whose focus spell contains the rift part: 9000 out-of-world damage. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (holdsRiftFocus(player.getItemInHand(hand))) {
            if (!level().isClientSide()) {
                hurt(damageSources().fellOutOfWorld(), 9000.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public static boolean holdsRiftFocus(ItemStack held) {
        if (!(held.getItem() instanceof FocusCaster caster)) {
            return false;
        }
        ItemStack focus = caster.socketedFocus(held);
        if (focus.isEmpty()) {
            return false;
        }
        Spell spell = Spells.spellOf(focus);
        return spell != null && SpellTrees.contains(spell, TTSpellParts.RIFT);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() && tickCount % HOLE_PERIOD == 0) {
            LivingEntity target = getTarget();
            if (target != null) {
                UpcomingHole hole = TCEntities.UPCOMING_HOLE.get().create(level());
                if (hole != null) {
                    hole.moveTo(target.getX(), target.getY(), target.getZ(), random.nextFloat() * 360.0F, random.nextFloat() * 360.0F);
                    level().addFreshEntity(hole);
                }
            }
        }
    }

    /** Original: 15 sparkles around the body on death. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel server) {
            SparkleParticleOptions sparkle = new SparkleParticleOptions(0xFFFFFF, 1.5F, 0, 0.0F, 0.0F, 18, false);
            server.sendParticles(sparkle, getX(), getY() + getBbHeight() / 2.0, getZ(), 15, getBbWidth() / 2.0, getBbHeight() / 2.0, getBbWidth() / 2.0, 0.0);
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 100;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TTSounds.EGIDLE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return TTSounds.EGDEATH.get();
    }
}
