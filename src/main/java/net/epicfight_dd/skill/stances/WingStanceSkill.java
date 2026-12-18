package net.epicfight_dd.skill.stances;

import net.epicfight_dd.client.input.KeyMapHandler;
import net.epicfight_dd.gameasset.animation.WingStanceAnims;
import net.epicfight_dd.network.DDNetworkHandler;
import net.epicfight_dd.network.ServerBoundSkillResourceConsumePacket;
import net.epicfight_dd.skill.DawnDaySkillDataKeys;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.skill.*;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener;

import java.util.UUID;


public class WingStanceSkill extends Skill {

    public WingStanceSkill(SkillBuilder<? extends Skill> builder) {
        super(builder);
    }

    private static final UUID EVENT_UUID = UUID.fromString("fa4819dd-fb7a-435c-968f-fffca42a09b8");

    @Override
    public void onInitiate(SkillContainer container) {
        super.onInitiate(container);

        var listener = container.getExecutor().getEventListener();

        var data_manager = container.getDataManager();

        listener.addEventListener(PlayerEventListener.EventType.MOVEMENT_INPUT_EVENT, EVENT_UUID, (event) -> {
            if (!data_manager.hasData(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE.get())) return;
            if (!Boolean.TRUE.equals(data_manager.getDataValue(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE.get()))) return;

            KeyMapHandler.stopSprinting(event.getPlayerPatch().getOriginal());
        });
        listener.addEventListener(PlayerEventListener.EventType.SKILL_CAST_EVENT, EVENT_UUID, (event) -> {

            var original = event.getPlayerPatch().getOriginal();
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

            if (data_manager != null && data_manager.hasData(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE.get())) {
                isInWingStance = data_manager.getDataValue(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE.get());
            }

            if (!isInWingStance) return;
            if (!(innate && canActivate)) return;

            if (airSpecial && event.getPlayerPatch().getEntityState().canUseSkill()) {
                event.getPlayerPatch().playAnimationSynchronized(WingStanceAnims.WINGSTANCE_SKILL2, 0.0f);

                if (!original.isCreative()) {
                    DDNetworkHandler.INSTANCE.sendToServer(new ServerBoundSkillResourceConsumePacket(1));
                }

                event.setCanceled(true);
                return;
            }
            if (container.sendCastRequest((LocalPlayerPatch) container.getExecutor(),
                    ClientEngine.getInstance().controlEngine).isExecutable()) {

                event.getPlayerPatch().playAnimationSynchronized(WingStanceAnims.WINGSTANCE_SKILL1, 0.0f);

                if (!event.getPlayerPatch().getOriginal().isCreative()) {
                    DDNetworkHandler.INSTANCE.sendToServer(new ServerBoundSkillResourceConsumePacket(1));
                }

                event.setCanceled(true);
            }

        });
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);

        container.getExecutor().getEventListener().removeListener(PlayerEventListener.EventType.SKILL_CAST_EVENT, EVENT_UUID);
        container.getExecutor().getEventListener().removeListener(PlayerEventListener.EventType.MOVEMENT_INPUT_EVENT, EVENT_UUID);

    }


}
