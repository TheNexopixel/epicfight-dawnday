package net.dawn_day.skill.identity.bull_force;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

import yesman.epicfight.skill.SkillContainer;


public record BullForcePacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<BullForcePacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("bull_force"));
    public static final StreamCodec<FriendlyByteBuf, BullForcePacket> STREAM_CODEC = StreamCodec.ofMember(BullForcePacket::encode, BullForcePacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public BullForcePacket(FriendlyByteBuf buffer) {
        this();
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(IPayloadContext supplier) {
        ServerPlayer player = (ServerPlayer) supplier.player();
        SkillContainer container = player == null ? null : BullForceSkill.find(player);
        if (container != null) ((BullForceSkill) container.getSkill()).use(container, player);
    }
}