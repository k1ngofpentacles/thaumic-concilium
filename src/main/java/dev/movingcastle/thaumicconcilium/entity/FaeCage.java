package dev.movingcastle.thaumicconcilium.entity;

import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.content.taint.item.EssentiaCrystalFactory;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.entity.mob.CrimsonBulwark;
import dev.movingcastle.thaumicconcilium.entity.mob.Fae;
import dev.movingcastle.thaumicconcilium.registry.TCEntities;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * The fae cage cart (C4a part 2): a non-living entity that carries one caged {@link Fae} as its only passenger. A caravan is one
 * cage, one vanilla ravager that tows it, and two Crimson Bulwarks. Design note {@code docs/design/c4a-fae-cart-design.md}.
 * Idle cost: the tick returns at once unless a player is within 48 blocks (looked for at most every 20 ticks); a parked cart does
 * no work even then (it moves only when its ravager has moved).
 */
public class FaeCage extends Entity {
    /** PROVISIONAL(c4a-cage-health): hits the cage takes before it breaks. */
    public static final float CAGE_HEALTH = 20.0F;
    /** The tag a caravan's Bulwarks carry, naming their cage's UUID (read by the death listener). */
    public static final String GUARD_TAG_PREFIX = "fae_cage:";
    private static final double ACTIVE_RANGE = 48.0;
    private static final double GUARD_RANGE_SQR = 16.0 * 16.0;
    private static final double TOW_RANGE_SQR = 8.0 * 8.0;
    private static final double TOW_GAP = 2.5;

    private float health = CAGE_HEALTH;
    private UUID ravager;
    private UUID guardA;
    private UUID guardB;
    private boolean hadFae;
    private long nextPlayerCheck;
    private boolean playerNear;
    private long nextReflex;
    private Vec3 lastRavager;

    public FaeCage(EntityType<? extends FaeCage> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    // ------------------------------------------------------------------------------------------------ caravan

    /** Places a whole caravan at {@code pos}: ravager, the cage 2.5 blocks behind, two Bulwarks beside, the caged fae. All persistent. */
    public static FaeCage spawnCaravan(ServerLevel level, BlockPos pos) {
        Vec3 base = Vec3.atBottomCenterOf(pos);
        Mob rav = place(level, EntityType.RAVAGER.create(level), base.x, base.y, base.z);
        if (rav instanceof net.minecraft.world.entity.PathfinderMob walker) {
            CaravanLoopGoal.markAndAttach(walker, pos);   // its short walk out and back (part 3)
        }
        FaeCage cage = TCEntities.FAE_CAGE.get().create(level);
        cage.moveTo(base.x, base.y, base.z - TOW_GAP, 0.0F, 0.0F);
        level.addFreshEntity(cage);
        cage.ravager = rav.getUUID();
        cage.lastRavager = rav.position();
        CrimsonBulwark a = (CrimsonBulwark) place(level, TCEntities.CRIMSON_BULWARK.get().create(level), base.x + 2.5, base.y, base.z - 1.0);
        CrimsonBulwark b = (CrimsonBulwark) place(level, TCEntities.CRIMSON_BULWARK.get().create(level), base.x - 2.5, base.y, base.z - 1.0);
        a.addTag(GUARD_TAG_PREFIX + cage.getUUID());
        b.addTag(GUARD_TAG_PREFIX + cage.getUUID());
        cage.guardA = a.getUUID();
        cage.guardB = b.getUUID();
        Fae fae = TCEntities.FAE.get().create(level);
        fae.moveTo(cage.getX(), cage.getY(), cage.getZ(), 0.0F, 0.0F);
        EventHooks.finalizeMobSpawn(fae, level, level.getCurrentDifficultyAt(cage.blockPosition()), MobSpawnType.NATURAL, null);
        fae.setPersistenceRequired();
        fae.setCaged(true);
        fae.startRiding(cage, true);
        level.addFreshEntity(fae);
        cage.hadFae = true;
        return cage;
    }

    private static Mob place(ServerLevel level, Mob mob, double x, double y, double z) {
        mob.moveTo(x, y, z, 0.0F, 0.0F);
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.NATURAL, null);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        return mob;
    }

    public Fae fae() {
        for (Entity e : getPassengers()) {
            if (e instanceof Fae f) {
                return f;
            }
        }
        return null;
    }

    /** The caravan's ravager, or null when it is gone or unloaded. */
    public Entity ravagerEntity() {
        return ravager == null || level().isClientSide ? null : ((ServerLevel) level()).getEntity(ravager);
    }

    /** The caravan's Bulwarks that are still loaded (alive or not). */
    public List<Entity> guardEntities() {
        List<Entity> out = new java.util.ArrayList<>();
        for (UUID id : new UUID[]{guardA, guardB}) {
            if (id != null && !level().isClientSide && ((ServerLevel) level()).getEntity(id) instanceof Entity g) {
                out.add(g);
            }
        }
        return out;
    }

    public float cageHealth() {
        return health;
    }

    /** Whether any living Bulwark of this caravan is within 16 blocks. */
    public boolean guardsNear() {
        return guardNear(guardA) || guardNear(guardB);
    }

    private boolean guardNear(UUID id) {
        return id != null && ((ServerLevel) level()).getEntity(id) instanceof LivingEntity g && g.isAlive() && g.distanceToSqr(this) <= GUARD_RANGE_SQR;
    }

    private boolean ravagerAlive() {
        return ravager != null && ((ServerLevel) level()).getEntity(ravager) instanceof LivingEntity r && r.isAlive();
    }

    // ------------------------------------------------------------------------------------------------ tick and tow

    @Override
    public void tick() {
        if (level().isClientSide) {
            super.tick();
            return;
        }
        if (hadFae && getPassengers().isEmpty()) {
            discard();   // the fae died or left, near a player or not (triage c4a row 10)
            return;
        }
        long now = level().getGameTime();
        if (now >= nextPlayerCheck) {
            playerNear = level().hasNearbyAlivePlayer(getX(), getY(), getZ(), ACTIVE_RANGE);
            nextPlayerCheck = now + 20;
        }
        if (!playerNear) {
            return;
        }
        super.tick();
        tow();
    }

    /** Keeps the cage about 2.5 blocks behind its ravager, only on a tick when the ravager has moved; beyond 8 blocks it is parked. */
    private void tow() {
        Vec3 delta = Vec3.ZERO;
        if (ravager != null && ((ServerLevel) level()).getEntity(ravager) instanceof LivingEntity r && r.isAlive()
                && r.distanceToSqr(this) <= TOW_RANGE_SQR) {
            Vec3 rp = r.position();
            if (lastRavager == null || lastRavager.distanceToSqr(rp) > 1.0E-6) {
                double ax = getX() - rp.x;
                double az = getZ() - rp.z;
                double len = Math.sqrt(ax * ax + az * az);
                if (len < 1.0E-4) {
                    ax = Mth.sin(r.getYRot() * Mth.DEG_TO_RAD);
                    az = -Mth.cos(r.getYRot() * Mth.DEG_TO_RAD);
                    len = 1.0;
                }
                double wx = rp.x + ax / len * TOW_GAP;
                double wz = rp.z + az / len * TOW_GAP;
                delta = new Vec3(wx - getX(), 0.0, wz - getZ());
                setYRot((float) (Mth.atan2(rp.z - getZ(), rp.x - getX()) * Mth.RAD_TO_DEG) - 90.0F);
            }
            lastRavager = rp;
        }
        if (delta.lengthSqr() < 1.0E-8 && onGround()) {
            return;   // parked on the ground: nothing to do
        }
        double vy = (getDeltaMovement().y - 0.08) * 0.98;
        move(MoverType.SELF, new Vec3(delta.x, vy, delta.z));
        setDeltaMovement(0.0, onGround() ? 0.0 : vy, 0.0);
    }

    @Override
    public float maxUpStep() {
        return 1.0F;
    }

    // ------------------------------------------------------------------------------------------------ strike, free, smash

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || !(source.getEntity() instanceof Player attacker)) {
            return false;
        }
        Fae fae = fae();
        if (fae != null && hitsFaeThroughBars(source, fae)) {
            return fae.hurt(source, amount);   // aimed at the fae: it can be hit through the bars (Kill)
        }
        health -= amount;
        if (health <= 0.0F) {
            smash();
            return true;
        }
        long now = level().getGameTime();
        if (fae != null && now >= nextReflex && guardsNear()) {
            nextReflex = now + 20;
            fae.castMove("bolt", attacker);   // the reflex (USER F1); quiet once the guards are down
        }
        onStruck(attacker);
        return true;
    }

    private static boolean hitsFaeThroughBars(DamageSource source, Fae fae) {
        Entity direct = source.getDirectEntity();
        if (direct == null) {
            return false;
        }
        Vec3 from = direct instanceof LivingEntity le ? le.getEyePosition() : direct.position();
        Vec3 dir = direct instanceof LivingEntity le ? le.getViewVector(1.0F) : direct.getDeltaMovement().normalize();
        var box = fae.getBoundingBox().inflate(0.1);
        return box.contains(from) || box.clip(from, from.add(dir.scale(8.0))).isPresent();
    }

    /** Free: an empty hand on the cage with no living Bulwark of the caravan within 16 blocks. With guards near nothing happens. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level().isClientSide || !(player instanceof ServerPlayer sp) || hand != InteractionHand.MAIN_HAND
                || !player.getItemInHand(hand).isEmpty() || guardsNear()) {
            return InteractionResult.PASS;
        }
        Fae fae = fae();
        if (fae == null) {
            return InteractionResult.PASS;
        }
        boolean bold = ravagerAlive();
        Vec3 from = position();
        fae.stopRiding();
        fae.setBoldFree(bold);
        Fae.teach(sp);
        // its gift: one essentia crystal, as the death drop (PROVISIONAL(c4a-crystal): auram)
        spawnAtLocation(EssentiaCrystalFactory.of(level().registryAccess(), TTAspects.AURAM));
        onFaeFreed(sp);
        discard();
        fae.beFreed(sp, true, from);
        return InteractionResult.SUCCESS;
    }

    /** The cage's health ran out: the fae flees at once and keeps its vis; no gift, no refund. The bars drop. */
    private void smash() {
        Fae fae = fae();
        Vec3 from = position();
        if (fae != null) {
            fae.stopRiding();
            fae.setBoldFree(false);
        }
        var state = Blocks.IRON_BARS.defaultBlockState();
        level().playSound(null, getX(), getY(), getZ(), state.getSoundType().getBreakSound(),
                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
        ((ServerLevel) level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), getX(), getY() + 0.7, getZ(),
                16, 0.5, 0.5, 0.5, 0.1);
        spawnAtLocation(new ItemStack(Items.IRON_BARS, 2));
        discard();
        if (fae != null) {
            fae.beFreed(null, false, from);
        }
    }

    // ------------------------------------------------------------------------------------------------ hooks for C4b (captor states)

    /** The cage was struck by a player (C4b: Alarm). Empty for now. */
    public void onStruck(LivingEntity attacker) {
    }

    /** A player freed the fae (C4b: Rout). Empty for now. */
    public void onFaeFreed(Player freer) {
    }

    /** One of the caravan's Bulwarks died (C4b: Guard, Alarm). Empty for now. */
    public void onGuardDied(Mob guard) {
    }

    @EventBusSubscriber(modid = ThaumicConcilium.MODID)
    public static final class GuardDeaths {
        private GuardDeaths() {
        }

        @SubscribeEvent
        public static void onDeath(LivingDeathEvent event) {
            LivingEntity dead = event.getEntity();
            if (dead.level().isClientSide || !(dead instanceof Mob mob) || dead.getTags().isEmpty()) {
                return;
            }
            for (String tag : dead.getTags()) {
                if (tag.startsWith(GUARD_TAG_PREFIX)) {
                    try {
                        if (((ServerLevel) dead.level()).getEntity(UUID.fromString(tag.substring(GUARD_TAG_PREFIX.length()))) instanceof FaeCage cage) {
                            cage.onGuardDied(mob);
                        }
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ entity plumbing

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        health = tag.contains("Health") ? tag.getFloat("Health") : CAGE_HEALTH;
        ravager = tag.hasUUID("Ravager") ? tag.getUUID("Ravager") : null;
        guardA = tag.hasUUID("GuardA") ? tag.getUUID("GuardA") : null;
        guardB = tag.hasUUID("GuardB") ? tag.getUUID("GuardB") : null;
        hadFae = tag.getBoolean("HadFae");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Health", health);
        if (ravager != null) {
            tag.putUUID("Ravager", ravager);
        }
        if (guardA != null) {
            tag.putUUID("GuardA", guardA);
        }
        if (guardB != null) {
            tag.putUUID("GuardB", guardB);
        }
        tag.putBoolean("HadFae", hadFae);
    }

    /** PROVISIONAL(c4a-qa-item): the creative-only item (no recipe) that places a caravan, for tests and QA. */
    public static class SpawnerItem extends Item {
        public SpawnerItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            if (context.getLevel() instanceof ServerLevel level) {
                spawnCaravan(level, context.getClickedPos().relative(context.getClickedFace()));
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.thaumicconcilium.fae_caravan_spawner.desc"));
        }
    }
}
