package net.dawn_day.network;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.InteractionHand;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;


public class ChangeLivingModifierPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ChangeLivingModifierPacket> TYPE = new CustomPacketPayload.Type<>(EpicFightDawnDay.identifier("change_living_modifier"));
    public static final StreamCodec<FriendlyByteBuf, ChangeLivingModifierPacket> STREAM_CODEC = StreamCodec.ofMember(ChangeLivingModifierPacket::encode, ChangeLivingModifierPacket::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private final boolean checkOldAnims;

    public ChangeLivingModifierPacket(boolean checkOldAnimations) {
        this.checkOldAnims = checkOldAnimations;
    }

    public ChangeLivingModifierPacket(FriendlyByteBuf buf) {
        this.checkOldAnims = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(checkOldAnims);
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) return;

            ServerPlayerPatch serverPlayerPatch = EpicFightCapabilities.getServerPlayerPatch(player);
            if (serverPlayerPatch == null) return;

            refreshInnateSkill(serverPlayerPatch, player);
            serverPlayerPatch.modifyLivingMotionByCurrentItem(checkOldAnims);
        });
    }

    private static void refreshInnateSkill(ServerPlayerPatch patch, ServerPlayer player) {
        SkillContainer innate = patch.getSkill(SkillSlots.WEAPON_INNATE);
        Skill previous = innate.getSkill();
        int stack = innate.getStack();
        float resource = innate.getResource();
        boolean wasFull = innate.isFull();

        patch.getHoldingItemCapability(InteractionHand.MAIN_HAND)
                .changeWeaponInnateSkill(patch, player.getMainHandItem());

        if (previous == null || innate.getSkill() == null || innate.getSkill() == previous) return;

        Skill.setSkillStackSynchronize(innate, Math.min(stack, innate.getSkill().getMaxStack()));

        float max = innate.getMaxResource();
        if (innate.isFull()) {
            Skill.setSkillConsumptionSynchronize(innate, max);
        } else if (!wasFull && resource > 0.0F) {
            Skill.setSkillConsumptionSynchronize(innate, Math.min(resource, max - 0.001F));
        }
    }

}
