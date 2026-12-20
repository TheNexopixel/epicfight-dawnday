package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;


/// NOTE: in future maybe EXPAND THIS to cover other resource types
public class ServerBoundSkillResourceConsumePacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ServerBoundSkillResourceConsumePacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("server_bound_skill_resource_consume"));
    public static final StreamCodec<FriendlyByteBuf, ServerBoundSkillResourceConsumePacket> STREAM_CODEC = StreamCodec.ofMember(ServerBoundSkillResourceConsumePacket::encode, ServerBoundSkillResourceConsumePacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private final int toconsume;

    public ServerBoundSkillResourceConsumePacket(int consume) {
        this.toconsume = consume;
    }

    public ServerBoundSkillResourceConsumePacket(FriendlyByteBuf buf) {
        this.toconsume = buf.readInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(toconsume);
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;

            ServerPlayerPatch serverPlayerPatch = EpicFightCapabilities.getServerPlayerPatch(player);
            if(serverPlayerPatch == null)return;
            Skill innateSkill = serverPlayerPatch.getSkill(SkillSlots.WEAPON_INNATE).getSkill();
            serverPlayerPatch.consumeForSkill(innateSkill, Skill.Resource.WEAPON_CHARGE,this.toconsume);
        });
    }



}
