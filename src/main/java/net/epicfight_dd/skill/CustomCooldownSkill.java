package net.epicfight_dd.skill;

import yesman.epicfight.skill.SkillContainer;


public interface CustomCooldownSkill {
    void scaleCooldown(SkillContainer container, float factor);
}