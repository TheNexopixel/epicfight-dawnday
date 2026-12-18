package net.epicfight_dd.network;

import net.epicfight_dd.client.particle.DevotionParticles;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.Collection;
import java.util.function.Supplier;

public record DevotionVisualPacket(int playerId, int[] targetIds) {

    public DevotionVisualPacket(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readVarIntArray());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(playerId);
        buffer.writeVarIntArray(targetIds);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DevotionParticles.accept(this));
        context.get().setPacketHandled(true);
    }

    public static void send(ServerPlayer player, Collection<LivingEntity> targets) {
        int[] ids = targets.stream().mapToInt(Entity::getId).toArray();
        DDNetworkHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new DevotionVisualPacket(player.getId(), ids));
    }
}