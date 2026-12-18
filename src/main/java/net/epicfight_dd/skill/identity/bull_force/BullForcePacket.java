package net.epicfight_dd.skill.identity.bull_force;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import yesman.epicfight.skill.SkillContainer;

import java.util.function.Supplier;

public record BullForcePacket() {

    public BullForcePacket(FriendlyByteBuf buffer) {
        this();
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        SkillContainer container = player == null ? null : BullForceSkill.find(player);
        if (container != null) ((BullForceSkill) container.getSkill()).use(container, player);
        supplier.get().setPacketHandled(true);
    }
}