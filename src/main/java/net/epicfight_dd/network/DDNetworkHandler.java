package net.epicfight_dd.network;

import net.epicfight_dd.EpicFightDawnDay;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;


public class DDNetworkHandler {
    private static final String PROTOCOL_VERSION = "4";

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    private static int incrementID() {
        return packetId++;
    }

    public static void register() {
        INSTANCE.messageBuilder(ChangeLivingModifierPacket.class, incrementID())
                .encoder(ChangeLivingModifierPacket::encode)
                .decoder(ChangeLivingModifierPacket::new)
                .consumerMainThread(ChangeLivingModifierPacket::handle)
                .add();

        INSTANCE.messageBuilder(ServerBoundSkillResourceConsumePacket.class, incrementID())
                .encoder(ServerBoundSkillResourceConsumePacket::encode)
                .decoder(ServerBoundSkillResourceConsumePacket::new)
                .consumerMainThread(ServerBoundSkillResourceConsumePacket::handle)
                .add();

        INSTANCE.messageBuilder(AirDashPacket.class, incrementID())
                .encoder(AirDashPacket::encode)
                .decoder(AirDashPacket::new)
                .consumerMainThread(AirDashPacket::handle)
                .add();

        INSTANCE.messageBuilder(SanctuaryPacket.class, incrementID(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(SanctuaryPacket::encode)
                .decoder(SanctuaryPacket::new)
                .consumerMainThread(SanctuaryPacket::handle)
                .add();

        INSTANCE.messageBuilder(SanctuaryVisualPacket.class, incrementID(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SanctuaryVisualPacket::encode)
                .decoder(SanctuaryVisualPacket::new)
                .consumerMainThread(SanctuaryVisualPacket::handle)
                .add();

        INSTANCE.messageBuilder(UnstoppableVisualPacket.class, incrementID(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(UnstoppableVisualPacket::encode)
                .decoder(UnstoppableVisualPacket::new)
                .consumerMainThread(UnstoppableVisualPacket::handle)
                .add();

        INSTANCE.messageBuilder(HeatedStepsBurstPacket.class, incrementID(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(HeatedStepsBurstPacket::encode)
                .decoder(HeatedStepsBurstPacket::new)
                .consumerMainThread(HeatedStepsBurstPacket::handle)
                .add();


    }
}
