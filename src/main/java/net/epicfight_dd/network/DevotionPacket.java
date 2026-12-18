package net.epicfight_dd.network;

import net.epicfight_dd.skill.identity.DevotionSkill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import yesman.epicfight.skill.SkillContainer;

import java.util.function.Supplier;

public record DevotionPacket() {

    public DevotionPacket(FriendlyByteBuf buffer) {
        this();
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        SkillContainer container = player == null ? null : DevotionSkill.find(player);
        if (container != null) ((DevotionSkill) container.getSkill()).toggle(container, player);
        supplier.get().setPacketHandled(true);
    }
}