package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import net.dawn_day.client.particle.HeatedStepsParticles;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;


public record HeatedStepsBurstPacket(ResourceLocation dimension, Vec3 position) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<HeatedStepsBurstPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("heated_steps_burst"));
    public static final StreamCodec<FriendlyByteBuf, HeatedStepsBurstPacket> STREAM_CODEC = StreamCodec.ofMember(HeatedStepsBurstPacket::encode, HeatedStepsBurstPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    public HeatedStepsBurstPacket(FriendlyByteBuf buffer) {
        this(buffer.readResourceLocation(), new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(dimension);
        buffer.writeDouble(position.x);
        buffer.writeDouble(position.y);
        buffer.writeDouble(position.z);
    }

    public void handle(IPayloadContext context) {
        ClientOnly.run(() -> HeatedStepsParticles.accept(this));
    }

    public static void send(ServerPlayer player, Vec3 position) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new HeatedStepsBurstPacket(player.level().dimension().location(), position));
    }
}
