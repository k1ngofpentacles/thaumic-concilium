package dev.movingcastle.thaumicconcilium.fae;

import dev.movingcastle.thaumicconcilium.registry.TCDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** The keepsake a companion that died leaves (C4c, H1): it calls nothing; only its tooltip is code. */
public class CutThread extends Item {
    public CutThread(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        TallyKnot.Knot knot = stack.get(TCDataComponents.KNOT.get());
        if (knot != null) {
            lines.add(Component.translatable("thaumicconcilium.tooltip.knot_owner", knot.ownerName()).withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable("thaumicconcilium.tooltip.cut_thread").withStyle(ChatFormatting.GRAY));
    }
}
