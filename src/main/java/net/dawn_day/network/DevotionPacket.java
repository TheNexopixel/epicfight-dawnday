package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

import net.dawn_day.skill.identity.DevotionSkill;
import yesman.epicfight.skill.SkillContainer;


public record DevotionPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DevotionPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("devotion"));
    public static final StreamCodec<FriendlyByteBuf, DevotionPacket> STREAM_CODEC = StreamCodec.ofMember(DevotionPacket::encode, DevotionPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public DevotionPacket(FriendlyByteBuf buffer) {
        this();
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(IPayloadContext supplier) {
        ServerPlayer player = (ServerPlayer) supplier.player();
        SkillContainer container = player == null ? null : DevotionSkill.find(player);
        if (container != null) ((DevotionSkill) container.getSkill()).toggle(container, player);
    }
}