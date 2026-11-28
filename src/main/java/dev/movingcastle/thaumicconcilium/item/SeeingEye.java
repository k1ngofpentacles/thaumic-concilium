package dev.movingcastle.thaumicconcilium.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.movingcastle.thaumicconcilium.registry.TCDataComponents;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The Seeing Eye (U-2; our own item, standing in for Automagy's Crystalline Eye, which is tier C and not ported). Right-click any
 * block to bind it (U2b B, as Automagy; a block that is not a mind reads as no mind) (dimension and position go in the {@code seeing_eye_link} component).
 * Put in an Astral Monitor's slot it makes the monitor read that mind ({@link AstralMonitor}). Crafting a Seeing Eye
 * alone gives a fresh, unbound one (a shapeless recipe: the result carries no link). Stack size 1, bound or not.
 */
public class SeeingEye extends Item {
    /** Where an eye is bound. */
    public record Link(ResourceKey<Level> dimension, BlockPos pos) {
        public static final Codec<Link> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Link::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(Link::pos)).apply(i, Link::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Link> STREAM_CODEC = StreamCodec.composite(
                ResourceKey.streamCodec(Registries.DIMENSION), Link::dimension, BlockPos.STREAM_CODEC, Link::pos, Link::new);

        /** The descriptor a Lithographer slot stores: {@code mind:<dimension id>;x;y;z}. */
        public String descriptor() {
            return "mind:" + this.dimension.location() + ";" + this.pos.getX() + ";" + this.pos.getY() + ";" + this.pos.getZ();
        }
    }

    public SeeingEye(Properties properties) {
        super(properties);
    }

    /** The mind a stack is bound to, or empty (not an eye, or not bound). */
    public static Optional<Link> link(ItemStack stack) {
        return stack.getItem() instanceof SeeingEye ? Optional.ofNullable(stack.get(TCDataComponents.SEEING_EYE_LINK.get())) : Optional.empty();
    }

    public static boolean bound(ItemStack stack) {
        return link(stack).isPresent();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.isClientSide()) {
            context.getItemInHand().set(TCDataComponents.SEEING_EYE_LINK.get(), new Link(level.dimension(), pos.immutable()));
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.thaumicconcilium.seeing_eye.bound",
                        pos.getX(), pos.getY(), pos.getZ()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        link(stack).ifPresent(l -> tooltip.add(Component.translatable("thaumicconcilium.tooltip.seeing_eye",
                l.pos().getX(), l.pos().getY(), l.pos().getZ(), l.dimension().location().toString()).withStyle(ChatFormatting.BLUE)));
    }
}
