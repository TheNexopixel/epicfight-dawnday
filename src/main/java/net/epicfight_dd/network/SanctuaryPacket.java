package net.epicfight_dd.network;

import net.epicfight_dd.skill.identity.SanctuaryEvents;
import net.epicfight_dd.skill.identity.SanctuarySkill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import yesman.epicfight.skill.SkillContainer;

import java.util.function.Supplier;

public record SanctuaryPacket(boolean cast) {

    public SanctuaryPacket(FriendlyByteBuf buffer) {
        this(buffer.readBoolean());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(cast);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null) {
            if (cast) {
                SkillContainer container = SanctuarySkill.find(player);
                if (container != null) {
                    ((SanctuarySkill) container.getSkill()).startCast(container);
                }
            } else {
                SanctuaryEvents.breakFor(player);
            }
        }
        supplier.get().setPacketHandled(true);
    }
}