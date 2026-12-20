package net.dawn_day.skill.identity.bull_force;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.dawn_day.network.ClientOnly;

import net.dawn_day.network.DDNetworkHandler;


public record BullForceVisualPacket(double x, double y, double z, float radius, boolean strong) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<BullForceVisualPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("bull_force_visual"));
    public static final StreamCodec<FriendlyByteBuf, BullForceVisualPacket> STREAM_CODEC = StreamCodec.ofMember(BullForceVisualPacket::encode, BullForceVisualPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public BullForceVisualPacket(FriendlyByteBuf buffer) {
        this(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat(), buffer.readBoolean());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeDouble(x);
        buffer.writeDouble(y);
        buffer.writeDouble(z);
        buffer.writeFloat(radius);
        buffer.writeBoolean(strong);
    }

    public static void send(ServerPlayer player, float radius, boolean strong) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new BullForceVisualPacket(player.getX(), player.getY(), player.getZ(), radius, strong));
    }

    public void handle(IPayloadContext supplier) {
        ClientOnly.run(() -> BullForceParticles.accept(this));
    }
}