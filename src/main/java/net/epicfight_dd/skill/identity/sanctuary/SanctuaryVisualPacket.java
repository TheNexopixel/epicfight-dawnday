package net.epicfight_dd.skill.identity.sanctuary;

import net.epicfight_dd.network.DDNetworkHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public record SanctuaryVisualPacket(int entityId, UUID playerId, boolean active) {

    public SanctuaryVisualPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readUUID(), buffer.readBoolean());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeUUID(playerId);
        buffer.writeBoolean(active);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SanctuaryParticles.accept(this));
        context.get().setPacketHandled(true);
    }

    public static void send(ServerPlayer player, boolean active) {
        DDNetworkHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new SanctuaryVisualPacket(player.getId(), player.getUUID(), active));
    }

    public static void show(ServerPlayer observer, ServerPlayer player) {
        DDNetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> observer),
                new SanctuaryVisualPacket(player.getId(), player.getUUID(), true));
    }
}