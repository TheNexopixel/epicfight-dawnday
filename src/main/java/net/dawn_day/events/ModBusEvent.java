package net.dawn_day.events;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.gameasset.animation.AnimationBuildNexus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.api.animation.AnimationManager;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID,bus = EventBusSubscriber.Bus.MOD)
public class ModBusEvent {

    @SubscribeEvent //register animation on the mod bus to make it official
    public static void registerAnimation(AnimationManager.AnimationRegistryEvent event) {
        event.newBuilder(EpicFightDawnDay.MODID, AnimationBuildNexus::buildAnimations);
    }


}
