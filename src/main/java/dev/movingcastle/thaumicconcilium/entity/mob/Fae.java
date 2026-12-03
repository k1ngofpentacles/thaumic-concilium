package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.content.taint.item.EssentiaCrystalFactory;
import dev.movingcastle.castlelib.mobcast.CastBudget;
import dev.movingcastle.castlelib.mobcast.CastKits;
import dev.movingcastle.castlelib.mobcast.CastMoveType;
import dev.movingcastle.castlelib.mobcast.CastingKit;
import dev.movingcastle.castlelib.mobcast.KitMove;
import dev.movingcastle.castlelib.mobcast.MoveSpec;
import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.spell.FaeGiveBack;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The fae, "Small Folk" (C4a part 1): a cult captive and a living wellspring of vis. It never attacks and is never crimson-allied
 * (it extends {@link PathfinderMob}, not a cultist). Its casting kit is {@code castlelib/casting_kit/fae.json}; Concilium code, not the
 * kit goal, decides when it casts ({@link #castMove}), and each cast gives a small capped share back to the chunk
 * ({@link FaeGiveBack}). Idle cost: no tick work of its own.
 */
public class Fae extends PathfinderMob {
    /** The encounter key (a scan file names it too); the hidden hint entry hangs on it. */
    public static final ResourceLocation ENCOUNTER = ThaumicConcilium.id("scanned/fae");
    public static final ResourceLocation HINT_ENTRY = ThaumicConcilium.id("fae");

    /** PROVISIONAL(c4a-help): how long a freed fae helps before it flees, in ticks (20 s). */
    public static final int HELP_TICKS = 400;
    /** How far a fleeing fae runs from the cage, in blocks. */
    private static final double FLEE_BLOCKS = 30.0;

    /** Instruments, one per fae, picked once at spawn (render-only; the held look is client/mob/FaeModel). */
    public static final byte INSTRUMENT_PIPE = 0;
    public static final byte INSTRUMENT_CHIME = 1;
    public static final byte INSTRUMENT_HARP = 2;
    private static final int INSTRUMENTS = 3;

    /** True while the budget can pay one move: the chest slit's light. Written only when it changes. */
    private static final EntityDataAccessor<Boolean> LIT = SynchedEntityData.defineId(Fae.class, EntityDataSerializers.BOOLEAN);
    /** Mirrors {@link #setCaged}: the shackle is drawn only when not caged. */
    private static final EntityDataAccessor<Boolean> CAGED = SynchedEntityData.defineId(Fae.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> INSTRUMENT = SynchedEntityData.defineId(Fae.class, EntityDataSerializers.BYTE);

    private boolean refunded;
    /** Freed from a cage (or smashed out of it): no longer persistent, so it may despawn far away later. */
    private boolean freed;
    /** Whether the caravan's ravager was alive when the player freed it; the C4c companion reads this. */
    private boolean boldFree;

    public Fae(EntityType<? extends Fae> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            entityData.set(INSTRUMENT, (byte) random.nextInt(INSTRUMENTS));
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LIT, true);
        builder.define(CAGED, false);
        builder.define(INSTRUMENT, INSTRUMENT_PIPE);
    }

    public boolean isLit() {
        return entityData.get(LIT);
    }

    public byte getInstrument() {
        return entityData.get(INSTRUMENT);
    }

    public void setInstrument(byte instrument) {
        entityData.set(INSTRUMENT, (byte) Math.floorMod(instrument, INSTRUMENTS));
    }

    /**
     * Lit while the budget can pay the cheapest move of the kit. Written only on a change. Castle Lib's refill has no hook for us, so a
     * spent, uncaged fae re-checks every 20 ticks; a lit or caged fae does nothing here. The flag is saved, so a loaded fae needs no
     * first-tick check (that check read the budget and wrote Castle Lib's budget attachment on an idle fae: look part 2 tests).
     */
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 20 == 0 && !isLit() && !isCaged()) {
            refreshLit();
        }
    }

    private void refreshLit() {
        boolean can = canPayAMove();
        if (isLit() != can) {
            entityData.set(LIT, can);
        }
    }

    private boolean canPayAMove() {
        Optional<CastingKit> kit = CastKits.kitFor(this);
        if (kit.isEmpty()) {
            return false;
        }
        for (KitMove move : kit.get().moves()) {
            if (payable(move.spec())) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private <S extends MoveSpec> boolean payable(S spec) {
        CastMoveType<S> type = (CastMoveType<S>) spec.type();
        int cost = type.costCentivis(this, spec);
        return cost >= 0 && CastBudget.of(this).canPay(cost);
    }

    /** 8 health, speed 0.3, the rest vanilla defaults. */
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.FloatGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, CrimsonCultist.class, 8.0F, 1.0, 1.2));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Ravager.class, 8.0F, 1.0, 1.2));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    /** A caged fae has no AI at all; the flag is saved. */
    public void setCaged(boolean caged) {
        if (entityData.get(CAGED) != caged) {
            entityData.set(CAGED, caged);
        }
        setNoAi(caged);
    }

    public boolean isCaged() {
        return entityData.get(CAGED);
    }

    public boolean isFreed() {
        return freed;
    }

    public boolean isBoldFree() {
        return boldFree;
    }

    public void setBoldFree(boolean boldFree) {
        this.boldFree = boldFree;
    }

    /** A freed fae can despawn far away (a caged one never does: the cage sets persistence). */
    @Override
    public boolean isPersistenceRequired() {
        return !freed && super.isPersistenceRequired();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Caged", isCaged());
        tag.putByte("Instrument", getInstrument());
        tag.putBoolean("Lit", isLit());
        tag.putBoolean("Refunded", refunded);
        tag.putBoolean("Freed", freed);
        tag.putBoolean("BoldFree", boldFree);
        tag.putBoolean("HelpOwed", helpOwed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCaged(tag.getBoolean("Caged"));
        if (tag.contains("Instrument")) {
            setInstrument(tag.getByte("Instrument"));
        }
        if (tag.contains("Lit")) {
            entityData.set(LIT, tag.getBoolean("Lit"));
        }
        refunded = tag.getBoolean("Refunded");
        freed = tag.getBoolean("Freed");
        boldFree = tag.getBoolean("BoldFree");
        helpOwed = tag.getBoolean("HelpOwed");
        if (freed && !isCaged()) {
            // Goals are not saved (triage c4a row 3): a fae saved while freed goes straight to its flight; the help's refund is paid
            // when the flight starts if the help had not finished.
            goalSelector.addGoal(0, new FreedGoal(this, helpOwed, position(), HELP_TICKS));
        }
    }

    /** True from a helped freeing until its flight starts (saved), so a reload still pays the help's refund once. */
    private boolean helpOwed;

    /**
     * Out of the cage (the caller has dismounted it). With {@code help} and a player, the first cast is {@code ward} on that player,
     * then it casts {@code bolt} at the nearest cultist or ravager every 40 ticks for {@link #HELP_TICKS}; at the end of the help
     * its unspent vis goes back once ({@link FaeGiveBack#refund}) and it flees about 30 blocks from {@code from}. Without help
     * (the cage was smashed) it flees at once and keeps its vis. The goal is added here, so a caged fae has none.
     */
    public void beFreed(@org.jetbrains.annotations.Nullable Player freer, boolean help, Vec3 from) {
        setCaged(false);
        freed = true;
        helpOwed = help;
        if (help && freer != null) {
            castMove("ward", freer);
        }
        goalSelector.addGoal(0, new FreedGoal(this, help, from, 0));
    }

    /** Help, then flee; after that it can no longer be used and the usual goals take over. */
    private static final class FreedGoal extends Goal {
        private final Fae fae;
        private final boolean help;
        private final Vec3 from;
        private int ticks;
        private boolean done;
        private boolean fleeing;

        FreedGoal(Fae fae, boolean help, Vec3 from, int startTicks) {
            this.fae = fae;
            this.help = help;
            this.from = from;
            this.ticks = startTicks;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return !done;
        }

        @Override
        public boolean canContinueToUse() {
            return !done;
        }

        @Override
        public void tick() {
            ticks++;
            if (help && ticks <= HELP_TICKS) {
                fae.getNavigation().stop();
                if (ticks % 40 == 0) {
                    LivingEntity t = nearestFoe();
                    if (t != null) {
                        fae.castMove("bolt", t);
                    }
                }
                return;
            }
            if (!fleeing) {
                fleeing = true;
                fae.helpOwed = false;
                if (help && !fae.refunded) {
                    fae.refunded = true;
                    FaeGiveBack.refund(fae);
                }
            }
            if (fae.distanceToSqr(from) >= FLEE_BLOCKS * FLEE_BLOCKS || ticks > HELP_TICKS + 900) {
                done = true;
                return;
            }
            if (fae.getNavigation().isDone()) {
                Vec3 p = DefaultRandomPos.getPosAway(fae, 16, 7, from);
                if (p != null) {
                    fae.getNavigation().moveTo(p.x, p.y, p.z, 1.3);
                }
            }
        }

        private LivingEntity nearestFoe() {
            LivingEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (LivingEntity e : fae.level().getEntitiesOfClass(LivingEntity.class, fae.getBoundingBox().inflate(16.0),
                    e -> e.isAlive() && (e instanceof CrimsonCultist || e instanceof Ravager))) {
                double d = fae.distanceToSqr(e);
                if (d < bestD) {
                    bestD = d;
                    best = e;
                }
            }
            return best;
        }
    }

    /**
     * Runs the kit's move {@code moveId} now on {@code target} through Castle Lib's public API: the kit's move spec, its type's
     * {@code canRun}, {@code costCentivis} and {@code run} (which pays from {@link CastBudget}), then {@link FaeGiveBack#afterCast}.
     * False, and nothing spent, when there is no such move, the move cannot run, or the budget cannot pay.
     */
    public boolean castMove(String moveId, LivingEntity target) {
        if (level().isClientSide || !isAlive() || target == null) {
            return false;
        }
        Optional<CastingKit> kit = CastKits.kitFor(this);
        if (kit.isEmpty()) {
            return false;
        }
        for (KitMove move : kit.get().moves()) {
            if (move.id().equals(moveId)) {
                return run(move.spec(), target);
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private <S extends MoveSpec> boolean run(S spec, LivingEntity target) {
        CastMoveType<S> type = (CastMoveType<S>) spec.type();
        if (!type.canRun(this, spec, target)) {
            return false;
        }
        int cost = type.costCentivis(this, spec);
        CastBudget budget = CastBudget.of(this);
        if (cost < 0 || !budget.canPay(cost)) {
            return false;
        }
        int before = budget.stored();
        type.run(this, spec, target, budget);
        int spent = before - budget.stored();
        FaeGiveBack.afterCast(this, spent / 100.0F);
        refreshLit();
        return true;
    }

    /** The unspent budget in vis goes back once, through the aura's capacity cap, and the budget is emptied. */
    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && !refunded) {
            refunded = true;
            FaeGiveBack.refund(this);
        }
        super.die(source);
    }

    /** As the host wisp does ({@code WispEntity.dropCustomDeathLoot}, lines 205-209): one essentia crystal. PROVISIONAL(c4a-crystal): auram. */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(EssentiaCrystalFactory.of(level.registryAccess(), TTAspects.AURAM));
    }

    /** The player met a fae (a scan, for now; part 2 adds freeing): completes the key and the hint entry. */
    public static void teach(ServerPlayer player) {
        boolean key = ResearchManager.complete(player, ENCOUNTER);
        boolean entry = ResearchManager.complete(player, HINT_ENTRY);
        if (key || entry) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    com.leclowndu93150.thaumaturge.registry.TTSounds.HEARTBEAT.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }
}
