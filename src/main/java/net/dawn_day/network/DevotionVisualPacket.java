package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import net.dawn_day.client.particle.DevotionParticles;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collection;

public record DevotionVisualPacket(int playerId, int[] targetIds) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DevotionVisualPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("devotion_visual"));
    public static final StreamCodec<FriendlyByteBuf, DevotionVisualPacket> STREAM_CODEC = StreamCodec.ofMember(DevotionVisualPacket::encode, DevotionVisualPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public DevotionVisualPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readVarIntArray());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(playerId);
        buffer.writeVarIntArray(targetIds);
    }

    public void handle(IPayloadContext context) {
        ClientOnly.run(() -> DevotionParticles.accept(this));
    }

    public static void send(ServerPlayer player, Collection<LivingEntity> targets) {
        int[] ids = targets.stream().mapToInt(Entity::getId).toArray();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new DevotionVisualPacket(player.getId(), ids));
    }
}