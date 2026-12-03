package dev.movingcastle.thaumicconcilium.registry;

import dev.movingcastle.thaumicconcilium.ThaumicConcilium;
import dev.movingcastle.thaumicconcilium.fae.FaeBond;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Player attachments (C4c). */
public final class TCAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ThaumicConcilium.MODID);

    /** The fae companion and Tally Knot record; serialized, copied on death. */
    public static final Supplier<AttachmentType<FaeBond>> FAE_BOND = ATTACHMENTS.register("fae_bond",
            () -> AttachmentType.builder(() -> FaeBond.NONE).serialize(FaeBond.CODEC).copyOnDeath().build());

    private TCAttachments() {
    }
}
