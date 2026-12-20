package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import net.dawn_day.client.particle.UnstoppableParticles;
import net.dawn_day.client.sound.UnstoppableBarrierSound;

import java.util.UUID;

public record UnstoppableVisualPacket(int entityId, UUID playerId, int kind, int stacks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<UnstoppableVisualPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("unstoppable_visual"));
    public static final StreamCodec<FriendlyByteBuf, UnstoppableVisualPacket> STREAM_CODEC = StreamCodec.ofMember(UnstoppableVisualPacket::encode, UnstoppableVisualPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    public static final int GAIN = 0;
    public static final int LOSS = 1;
    public static final int BARRIER_START = 2;
    public static final int BARRIER_STOP = 3;
    public static final int BARRIER_AMBIENT = 4;

    public UnstoppableVisualPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readUUID(), buffer.readUnsignedByte(), buffer.readUnsignedByte());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeUUID(playerId);
        buffer.writeByte(kind);
        buffer.writeByte(stacks);
    }

    public void handle(IPayloadContext context) {
        ClientOnly.run(() -> {
            if (kind == BARRIER_AMBIENT) UnstoppableBarrierSound.play(this);
            else UnstoppableParticles.accept(this);
        });
    }

    public static void send(ServerPlayer player, int kind, int stacks) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new UnstoppableVisualPacket(player.getId(), player.getUUID(), kind, stacks));
    }

    public static void barrierFor(ServerPlayer observer, ServerPlayer player) {
        PacketDistributor.sendToPlayer(observer, new UnstoppableVisualPacket(player.getId(), player.getUUID(), BARRIER_START, 13));
    }
}
