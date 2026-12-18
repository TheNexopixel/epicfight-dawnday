package net.epicfight_dd.skill.identity.bull_force;

import net.epicfight_dd.network.DDNetworkHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public record BullForceVisualPacket(double x, double y, double z, float radius, boolean strong) {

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
        DDNetworkHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new BullForceVisualPacket(player.getX(), player.getY(), player.getZ(), radius, strong));
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BullForceParticles.accept(this));
        supplier.get().setPacketHandled(true);
    }
}