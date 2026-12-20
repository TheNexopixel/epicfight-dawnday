package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.skill.identity.bull_force.BullForcePacket;
import net.dawn_day.skill.identity.bull_force.BullForceVisualPacket;
import net.dawn_day.skill.identity.sanctuary.SanctuaryPacket;
import net.dawn_day.skill.identity.sanctuary.SanctuaryVisualPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = EventBusSubscriber.Bus.MOD)
public class DDNetworkHandler {
    private static final String PROTOCOL_VERSION = "5";

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToServer(ChangeLivingModifierPacket.TYPE, ChangeLivingModifierPacket.STREAM_CODEC, ChangeLivingModifierPacket::handle);
        registrar.playToServer(ServerBoundSkillResourceConsumePacket.TYPE, ServerBoundSkillResourceConsumePacket.STREAM_CODEC, ServerBoundSkillResourceConsumePacket::handle);
        registrar.playToServer(AirDashPacket.TYPE, AirDashPacket.STREAM_CODEC, AirDashPacket::handle);
        registrar.playToServer(SanctuaryPacket.TYPE, SanctuaryPacket.STREAM_CODEC, SanctuaryPacket::handle);
        registrar.playToClient(SanctuaryVisualPacket.TYPE, SanctuaryVisualPacket.STREAM_CODEC, SanctuaryVisualPacket::handle);
        registrar.playToClient(UnstoppableVisualPacket.TYPE, UnstoppableVisualPacket.STREAM_CODEC, UnstoppableVisualPacket::handle);
        registrar.playToClient(HeatedStepsBurstPacket.TYPE, HeatedStepsBurstPacket.STREAM_CODEC, HeatedStepsBurstPacket::handle);
        registrar.playToServer(DevotionPacket.TYPE, DevotionPacket.STREAM_CODEC, DevotionPacket::handle);
        registrar.playToClient(DevotionVisualPacket.TYPE, DevotionVisualPacket.STREAM_CODEC, DevotionVisualPacket::handle);
        registrar.playToServer(BullForcePacket.TYPE, BullForcePacket.STREAM_CODEC, BullForcePacket::handle);
        registrar.playToClient(BullForceVisualPacket.TYPE, BullForceVisualPacket.STREAM_CODEC, BullForceVisualPacket::handle);
    }
}
