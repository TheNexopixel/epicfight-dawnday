package net.dawn_day.skill.mover;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.dawn_day.EpicFightDawnDay;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
        modid = EpicFightDawnDay.MODID,
        bus = EventBusSubscriber.Bus.GAME
)
public class AirDashServerEvents {

    // THIS CODE WAS MADE MOSTLY BY AI gez. Nexo

    private static final String DASH_USED =
            "epicfight_dd_air_dash_used";

    @SubscribeEvent
    public static void onPlayerTick(
            PlayerTickEvent.Post event
    ) {
        
        if (event.getEntity().level().isClientSide) {
            return;
        }

        if (event.getEntity().onGround()) {
            event.getEntity().getPersistentData().putBoolean(
                    DASH_USED,
                    false
            );
        }
    }
}
