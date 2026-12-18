package net.epicfight_dd.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

import java.util.function.Supplier;

public class ChangeLivingModifierPacket {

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

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            ServerPlayerPatch serverPlayerPatch = EpicFightCapabilities.getServerPlayerPatch(player);
            if (serverPlayerPatch == null) return;

            refreshInnateSkill(serverPlayerPatch, player);
            serverPlayerPatch.modifyLivingMotionByCurrentItem(checkOldAnims);
        });
        ctx.get().setPacketHandled(true);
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
