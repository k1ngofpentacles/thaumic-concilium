package dev.movingcastle.thaumicconcilium.entity.mob;

import com.leclowndu93150.thaumaturge.content.entity.EntityCultist;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import dev.movingcastle.thaumicconcilium.TCConfig;
import dev.movingcastle.thaumicconcilium.registry.TCEntities;
import dev.movingcastle.thaumicconcilium.registry.TCItems;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import dev.movingcastle.thaumicconcilium.integration.castlelib.MobGuard;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * The Crimson Bard, drum (C3b part 1): a cleric-like crimson mob that holds a Thaumaturge's drum and never attacks. It keeps its
 * distance from its target and stays near crimson allies. The beat, the kit and the research come in later parts.
 */
public class CrimsonBard extends CrimsonCultist {
    /** The encounter key (the scan file names it too); a hidden hint entry hangs on it. */
    public static final net.minecraft.resources.ResourceLocation ENCOUNTER = dev.movingcastle.thaumicconcilium.ThaumicConcilium.id("scanned/crimson_bard");
    /** The hint entry (user card 2 A: it gates nothing). */
    public static final net.minecraft.resources.ResourceLocation HINT_ENTRY = dev.movingcastle.thaumicconcilium.ThaumicConcilium.id("crimson_bard");
    /** The hidden drum research's own key: a bard met also opens the drum research (user card 2 A). */
    public static final net.minecraft.resources.ResourceLocation DRUM_KEY = dev.movingcastle.thaumicconcilium.ThaumicConcilium.id("scanned/drum");

    /** The player met a bard (slowed by its beat, killed by or killed it): completes the key, the hint and the drum key, the heartbeat the first time. */
    public static void teach(net.minecraft.server.level.ServerPlayer player) {
        boolean key = com.leclowndu93150.thaumaturge.content.research.ResearchManager.complete(player, ENCOUNTER);
        boolean entry = com.leclowndu93150.thaumaturge.content.research.ResearchManager.complete(player, HINT_ENTRY);
        boolean drum = com.leclowndu93150.thaumaturge.content.research.ResearchManager.complete(player, DRUM_KEY);
        if (key || entry || drum) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    com.leclowndu93150.thaumaturge.registry.TTSounds.HEARTBEAT.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    /** PROVISIONAL(c3-bard-spawn): one in three crimson clerics (portal, Mad Thaumaturge) is a bard (user, card 1, 2026-12-01). */
    public static final int SHARE_PERCENT_DEFAULT = 33;

    /** PROVISIONAL(c3-bard-strike): the last-resort drum strike on a player within this many blocks. */
    static final double STRIKE_RANGE = 2.0;
    /** PROVISIONAL(c3-bard-strike): damage of the strike. */
    static final float STRIKE_DAMAGE = 2.0F;
    /** PROVISIONAL(c3-bard-strike): knockback strength, away from the bard. */
    static final double STRIKE_KNOCKBACK = 0.6;
    /** PROVISIONAL(c3-bard-strike): ticks between strikes. */
    static final int STRIKE_COOLDOWN = 30;
    /**
     * Retreat speed modifier: the bard's speed attribute is 0.3 (about 6 blocks/s) and a sprinting player moves 5.6 blocks/s, so the
     * retreat is run at 0.9 (about 5.4 blocks/s), never faster than a sprint (card 3 B: "at or below sprint speed").
     */
    static final double RETREAT_SPEED = 0.9;

    /** PROVISIONAL(c3-bard-cornered): nearer than this to its target it backs away. */
    static final double TOO_CLOSE = 6.0;
    /** PROVISIONAL(c3-bard-cornered): farther than this from its target it walks toward it. */
    static final double TOO_FAR = 12.0;
    /** PROVISIONAL(c3-bard-cornered): the ally it stays near is searched within this many blocks. */
    static final double ALLY_SEARCH = 16.0;
    /** PROVISIONAL(c3-bard-cornered): farther than this from that ally it walks back to it. */
    static final double ALLY_STAY = 8.0;
    /** The ally search runs at most this often (ticks); the result is cached between searches. */
    static final int ALLY_SEARCH_INTERVAL = 20;

    public CrimsonBard(EntityType<? extends CrimsonBard> type, Level level) {
        super(type, level);
    }

    /** The host cleric's attributes: 24 health, speed 0.3, follow 32, attack 4 (never used). */
    public static AttributeSupplier.Builder createAttributes() {
        return createCultistAttributes().add(Attributes.MAX_HEALTH, 24.0);
    }

    /** PROVISIONAL(c3-bard-strike), card 3 B: no melee or ranged attack goal; only the last-resort drum strike. */
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new DrumStrikeGoal(this));
        goalSelector.addGoal(2, new KeepDistanceGoal(this));
        goalSelector.addGoal(3, new StayNearAllyGoal(this));
        addIdleGoals();
        addTargetGoals();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, groupData);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(TCItems.THAUMATURGE_DRUM.get()));
        setDropChance(EquipmentSlot.MAINHAND, 0f);
        setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        return data;
    }

    /** PROVISIONAL(c3-bard-spawn): a bard with the configured share, else a host Cultist Cleric (not yet finalised or placed). */
    public static EntityCultist clericOrBard(ServerLevel level, RandomSource random) {
        if (random.nextInt(100) < TCConfig.BARD_SHARE.get()) {
            return TCEntities.CRIMSON_BARD.get().create(level);
        }
        return TTEntities.CULTIST_CLERIC.get().create(level);
    }

    /** Last resort: one drum swing at a player target within 2 blocks, unless a drum move is playing. No flags: it never blocks movement. */
    private static final class DrumStrikeGoal extends Goal {
        private final CrimsonBard bard;
        private long readyAt;

        DrumStrikeGoal(CrimsonBard bard) {
            this.bard = bard;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = bard.getTarget();
            return target instanceof Player && target.isAlive() && bard.level().getGameTime() >= readyAt
                    && bard.distanceToSqr(target) <= STRIKE_RANGE * STRIKE_RANGE && !MobGuard.busy(bard);
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            LivingEntity target = bard.getTarget();
            readyAt = bard.level().getGameTime() + STRIKE_COOLDOWN;
            if (target == null) {
                return;
            }
            bard.swing(InteractionHand.MAIN_HAND);
            if (target.hurt(bard.damageSources().mobAttack(bard), STRIKE_DAMAGE)) {
                target.knockback(STRIKE_KNOCKBACK, bard.getX() - target.getX(), bard.getZ() - target.getZ());
            }
        }
    }

    /** Backs away from its target inside 6 blocks, walks toward it beyond 12; no attack. No scans: it reads the current target. */
    private static final class KeepDistanceGoal extends Goal {
        private final CrimsonBard bard;
        private int repath;

        KeepDistanceGoal(CrimsonBard bard) {
            this.bard = bard;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = bard.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            double d = bard.distanceToSqr(target);
            return d < TOO_CLOSE * TOO_CLOSE || d > TOO_FAR * TOO_FAR;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            repath = 0;
        }

        @Override
        public void stop() {
            bard.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = bard.getTarget();
            if (target == null || --repath > 0) {
                return;
            }
            repath = 10;
            if (bard.distanceToSqr(target) < TOO_CLOSE * TOO_CLOSE) {
                Vec3 away = DefaultRandomPos.getPosAway(bard, 10, 5, target.position());
                if (away != null) {
                    bard.getNavigation().moveTo(away.x, away.y, away.z, RETREAT_SPEED);
                }
            } else {
                bard.getNavigation().moveTo(target, 1.0);
            }
        }
    }

    /** Walks back toward the nearest cultist within 16 blocks when farther than 8 from it; the ally is searched every 20 ticks. */
    private static final class StayNearAllyGoal extends Goal {
        private final CrimsonBard bard;
        private EntityCultist ally;
        private long nextSearch;
        private int repath;

        StayNearAllyGoal(CrimsonBard bard) {
            this.bard = bard;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            long now = bard.level().getGameTime();
            if (now >= nextSearch) {
                nextSearch = now + ALLY_SEARCH_INTERVAL;
                ally = nearestAlly();
            }
            return far();
        }

        @Override
        public boolean canContinueToUse() {
            return far();
        }

        private boolean far() {
            return ally != null && ally.isAlive() && bard.distanceToSqr(ally) > ALLY_STAY * ALLY_STAY;
        }

        @Nullable
        private EntityCultist nearestAlly() {
            EntityCultist best = null;
            double bestD = Double.MAX_VALUE;
            for (EntityCultist c : bard.level().getEntitiesOfClass(EntityCultist.class,
                    bard.getBoundingBox().inflate(ALLY_SEARCH), e -> e != bard && e.isAlive())) {
                double d = bard.distanceToSqr(c);
                if (d < bestD && d <= ALLY_SEARCH * ALLY_SEARCH) {
                    best = c;
                    bestD = d;
                }
            }
            return best;
        }

        @Override
        public void start() {
            repath = 0;
        }

        @Override
        public void stop() {
            bard.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (ally != null && --repath <= 0) {
                repath = 10;
                bard.getNavigation().moveTo(ally, 1.0);
            }
        }
    }
}
