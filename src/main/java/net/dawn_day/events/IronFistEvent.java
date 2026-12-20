package net.dawn_day.events;

import net.dawn_day.world.item.DawnDayItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class IronFistEvent {
    @SubscribeEvent
    public static void onLiving(LivingIncomingDamageEvent event) {

        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }

        Item mainHand = player.getMainHandItem().getItem();
        Item offHand = player.getOffhandItem().getItem();

        if (mainHand != DawnDayItems.IRON_FIST.get()) {
            return;
        }

        float damage = event.getAmount();

        if (offHand != DawnDayItems.IRON_FIST.get()) {
            event.setAmount(damage - 2.0f);
        }
    }
}
