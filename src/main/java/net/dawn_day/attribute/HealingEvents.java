package net.dawn_day.attribute;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class HealingEvents {
    private HealingEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void heal(LivingHealEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getAmount() > 0)) {
            return;
        }
        AttributeInstance attribute = event.getEntity().getAttribute(DawnDayAttributes.HEALING);
        if (attribute == null) {
            return;
        }
        double amount = event.getAmount() * attribute.getValue();
        event.setAmount((float) Math.min(Float.MAX_VALUE, Math.max(0, amount)));
    }
}
