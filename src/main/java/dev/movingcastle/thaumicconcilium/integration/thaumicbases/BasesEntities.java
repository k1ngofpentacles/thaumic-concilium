package dev.movingcastle.thaumicconcilium.integration.thaumicbases;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Entity registration for the Bases-gated mobs (U-3). Loaded only with Bases, through {@code ThaumicBasesCompat}. */
public final class BasesEntities {
    private BasesEntities() {
    }

    /** Original: 0.95 x 0.95, tracked at 64 blocks (4 chunks), updated every 3 ticks. */
    public static DeferredHolder<EntityType<?>, EntityType<? extends Mob>> registerDopeSquid(DeferredRegister<EntityType<?>> types) {
        return types.<EntityType<? extends Mob>>register("dope_squid", () -> EntityType.Builder.<DopeSquid>of(DopeSquid::new, MobCategory.CREATURE)
                .sized(0.95F, 0.95F).clientTrackingRange(4).updateInterval(3).build("dope_squid"));
    }

    public static void attributes(EntityAttributeCreationEvent event, EntityType<? extends Mob> type) {
        @SuppressWarnings("unchecked")
        EntityType<DopeSquid> squid = (EntityType<DopeSquid>) type;
        event.put(squid, DopeSquid.createAttributes().build());
    }
}
