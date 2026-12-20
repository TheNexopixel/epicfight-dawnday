package net.dawn_day.world.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import yesman.epicfight.world.item.WeaponItem;

import java.util.List;

public class BackHandBladeItem extends WeaponItem {
    public BackHandBladeItem(Tier materialIn) {
        super(new Properties().stacksTo(1).durability(materialIn.getUses())
                .attributes(SwordItem.createAttributes(materialIn, 3, -1.5F)));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.epicfight_dd.poleblade.tooltip"));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
