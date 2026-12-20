package net.dawn_day.skill.stances;

import net.neoforged.neoforge.network.PacketDistributor;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;

import net.dawn_day.client.input.KeyMapHandler;
import net.dawn_day.gameasset.animation.WingStanceAnims;
import net.dawn_day.network.DDNetworkHandler;
import net.dawn_day.network.ServerBoundSkillResourceConsumePacket;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.skill.*;

import java.util.UUID;


public class WingStanceSkill extends Skill {

    public WingStanceSkill(SkillBuilder<?> builder) {
        super(builder);
    }

    private static final UUID EVENT_UUID = UUID.fromString("fa4819dd-fb7a-435c-968f-fffca42a09b8");

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);

        var listener = container.getExecutor().getEventListener();

        var data_manager = container.getDataManager();

        eventListener.registerEvent(EpicFightClientEventHooks.Control.MAPPED_MOVEMENT_INPUT_UPDATE, (event) -> {
            if (!data_manager.hasData(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE)) return;
            if (!Boolean.TRUE.equals(data_manager.getDataValue(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE))) return;

            KeyMapHandler.stopSprinting((net.minecraft.client.player.LocalPlayer) container.getExecutor().getOriginal());
        }, this);
        eventListener.registerEvent(EpicFightEventHooks.Player.CAST_SKILL, (event) -> {

            var original = container.getExecutor().getOriginal();
            boolean airSpecial = !original.onGround()
                    && !original.isInWater()
                    && !original.onClimbable()
                    && !original.isFallFlying()
                    && !original.getAbilities().flying;

            boolean innate = event.getSkillContainer().getSkill().getCategory() == SkillCategories.WEAPON_INNATE;


            int innateStackCount = container.getExecutor().getSkill(SkillSlots.WEAPON_INNATE).getStack();
         //   Skill innateSkill = container.getExecutor().getSkill(SkillSlots.WEAPON_INNATE).getSkill();
            boolean canActivate = innateStackCount >= 1 || container.getExecutor().getOriginal().isCreative();
            boolean isInWingStance = false;

            if (data_manager != null && data_manager.hasData(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE)) {
                isInWingStance = data_manager.getDataValue(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE);
            }

            if (!isInWingStance) return;
            if (!(innate && canActivate)) return;

            if (airSpecial && container.getExecutor().getEntityState().canUseSkill()) {
                container.getExecutor().playAnimationSynchronized(WingStanceAnims.WINGSTANCE_SKILL2, 0.0f);

                if (!original.isCreative()) {
                    PacketDistributor.sendToServer(new ServerBoundSkillResourceConsumePacket(1));
                }

                event.cancel();
                return;
            }
            if (container.sendCastRequest((LocalPlayerPatch) container.getExecutor(),
                    yesman.epicfight.client.events.engine.ControlEngine.getInstance()).isExecutable()) {

                container.getExecutor().playAnimationSynchronized(WingStanceAnims.WINGSTANCE_SKILL1, 0.0f);

                if (!container.getExecutor().getOriginal().isCreative()) {
                    PacketDistributor.sendToServer(new ServerBoundSkillResourceConsumePacket(1));
                }

                event.cancel();
            }

        }, this);
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);


    }


}
