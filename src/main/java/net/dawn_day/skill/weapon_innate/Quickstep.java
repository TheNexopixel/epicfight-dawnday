package net.dawn_day.skill.weapon_innate;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;

import net.dawn_day.gameasset.animation.DawnDayAnimations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.CompoundTag;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import java.util.UUID;

public class Quickstep extends WeaponInnateSkill {
    private static final UUID CONSUME_EVENT_UUID = UUID.fromString("d4a7e913-6b20-4c58-9f1e-3a85c2b70e64");
    private static final float STAMINA_COST = 2.0F;

    public Quickstep(WeaponInnateSkill.Builder<?> builder) {
        super(builder);
    }

    @Override
    public void loadDatapackParameters(CompoundTag parameters) {
        super.loadDatapackParameters(parameters);
        this.consumption = 0.0F;
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);

        eventListener.registerEvent(EpicFightEventHooks.Player.CONSUME_SKILL, event -> {
                    if (event.getSkill() == this) {
                        event.setResourceType(Skill.Resource.NONE);
                    }
                }, this);
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);
    }

    @Override
    public boolean canExecute(SkillContainer container) {
        return hasStamina(container);
    }

    @Override
    public boolean checkExecuteCondition(SkillContainer container) {
        return hasStamina(container);
    }

    private static boolean hasStamina(SkillContainer container) {
        PlayerPatch<?> player = container.getExecutor();
        return player.getOriginal().isCreative() || player.getStamina() >= STAMINA_COST;
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);

        if (!container.getExecutor().isLogicalClient()
                && container.getStack() < this.getMaxStack()) {
            Skill.setSkillStackSynchronize(container, this.getMaxStack());
        }
    }

    @Override
    public void executeOnServer(SkillContainer container, CompoundTag args) {
        super.executeOnServer(container, args);
        PlayerPatch<?> player = container.getServerExecutor();

        if (!player.getOriginal().isCreative()) {
            player.setStamina(player.getStamina() - STAMINA_COST);
        }
        player.playAnimationSynchronized(DawnDayAnimations.QUICKSTEP_FORWARD, 0.0F);
    }
}