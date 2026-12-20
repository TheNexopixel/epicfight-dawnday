package net.dawn_day.skill.identity.sanctuary;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

import yesman.epicfight.skill.SkillContainer;


public record SanctuaryPacket(boolean cast) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SanctuaryPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("sanctuary"));
    public static final StreamCodec<FriendlyByteBuf, SanctuaryPacket> STREAM_CODEC = StreamCodec.ofMember(SanctuaryPacket::encode, SanctuaryPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public SanctuaryPacket(FriendlyByteBuf buffer) {
        this(buffer.readBoolean());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(cast);
    }

    public void handle(IPayloadContext supplier) {
        ServerPlayer player = (ServerPlayer) supplier.player();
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
    }
}