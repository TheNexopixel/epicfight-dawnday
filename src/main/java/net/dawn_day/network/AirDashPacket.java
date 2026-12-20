package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import net.dawn_day.skill.DawnDaySkills;
import net.dawn_day.skill.mover.AirDashSkill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;


public class AirDashPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AirDashPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("air_dash"));
    public static final StreamCodec<FriendlyByteBuf, AirDashPacket> STREAM_CODEC = StreamCodec.ofMember(AirDashPacket::encode, AirDashPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // THIS CODE WAS MADE MOSTLY BY AI
    // gez. Nexo

    public AirDashPacket() {
    }

    public AirDashPacket(FriendlyByteBuf buffer) {
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(IPayloadContext supplier) {
        IPayloadContext context = supplier;

        ServerPlayer sender = (ServerPlayer) context.player();

        if (sender != null) {
            context.enqueueWork(() -> {
                ServerPlayerPatch playerPatch =
                        EpicFightCapabilities.getEntityPatch(
                                sender,
                                ServerPlayerPatch.class
                        );

                if (playerPatch == null) {
                    return;
                }

                SkillContainer container =
                        playerPatch.getSkill(DawnDaySkills.AIR_DASH.get());

                if (container == null) {
                    return;
                }

                if (!(container.getSkill() instanceof AirDashSkill skill)) {
                    return;
                }

                skill.performServerDash(playerPatch, container);

                skill.performServerDash(playerPatch, container);
            });
        }
    }
}
