package net.dawn_day.events;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.client.particle.DawnDayParticles;
import net.dawn_day.client.particle.HungerIndicatorParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModBusEvents {

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(DawnDayParticles.HUNGER_INDICATOR.get(), HungerIndicatorParticle.Provider::new);
    }
}