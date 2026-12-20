package net.dawn_day.world.item;

import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import yesman.epicfight.world.item.WeaponItem;

public class HalberdItem extends WeaponItem {

    public HalberdItem(Tier materialIn) {
        super(new Properties().stacksTo(1).durability(materialIn.getUses())
                .attributes(SwordItem.createAttributes(materialIn, 4, -2.7F)));
    }
}
