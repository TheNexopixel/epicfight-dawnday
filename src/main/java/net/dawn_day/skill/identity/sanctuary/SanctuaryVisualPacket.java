package net.dawn_day.skill.identity.sanctuary;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.dawn_day.network.ClientOnly;

import net.dawn_day.network.DDNetworkHandler;

import java.util.UUID;

public record SanctuaryVisualPacket(int entityId, UUID playerId, boolean active) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SanctuaryVisualPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("sanctuary_visual"));
    public static final StreamCodec<FriendlyByteBuf, SanctuaryVisualPacket> STREAM_CODEC = StreamCodec.ofMember(SanctuaryVisualPacket::encode, SanctuaryVisualPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public SanctuaryVisualPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readUUID(), buffer.readBoolean());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeUUID(playerId);
        buffer.writeBoolean(active);
    }

    public void handle(IPayloadContext context) {
        ClientOnly.run(() -> SanctuaryParticles.accept(this));
    }

    public static void send(ServerPlayer player, boolean active) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new SanctuaryVisualPacket(player.getId(), player.getUUID(), active));
    }

    public static void show(ServerPlayer observer, ServerPlayer player) {
        PacketDistributor.sendToPlayer(observer, new SanctuaryVisualPacket(player.getId(), player.getUUID(), true));
    }
}