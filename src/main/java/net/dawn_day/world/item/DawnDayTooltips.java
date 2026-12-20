package net.dawn_day.world.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class DawnDayTooltips extends SwordItem {

    private final TooltipLine[] tooltips;

    public DawnDayTooltips(Tier tier, int damage, float speed,
                           Properties properties,
                           TooltipLine... tooltips) {
        super(tier, properties.attributes(SwordItem.createAttributes(tier, damage, speed)));
        this.tooltips = tooltips;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        for (TooltipLine line : tooltips) {
            tooltip.add(Component.translatable(line.key()).withStyle(line.formatting()));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
