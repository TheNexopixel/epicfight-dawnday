package net.dawn_day.skill.weapon_innate;

import yesman.epicfight.api.event.EntityEventListener;

import com.google.common.collect.Maps;
import net.dawn_day.gameasset.animation.DawnDayAnimations;
import net.minecraft.nbt.CompoundTag;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import java.util.Map;
import java.util.Objects;

public class GloriaMaximaSkill extends WeaponInnateSkill {



    private final Map<AnimationManager.AnimationAccessor<? extends StaticAnimation>, AnimationManager.AnimationAccessor<? extends AttackAnimation>> comboAnimation = Maps.newHashMap();

    public GloriaMaximaSkill(WeaponInnateSkill.Builder<?> builder) {
        super(builder);
    }
    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);
    }

    @Override
    public void onRemoved(SkillContainer container) {
    }
    @Override
    public void executeOnServer(SkillContainer container, CompoundTag args) {
        PlayerPatch<?> player = container.getServerExecutor();

        AssetAccessor<? extends DynamicAnimation> animation =
                Objects.requireNonNull(
                        player.getAnimator().getPlayerFor(null)
                ).getAnimation();

        if (player.getOriginal().isShiftKeyDown()
                && (player.getOriginal().isCreative()
                || container.getStack() >= 4)) {

            player.playAnimationSynchronized(
                    DawnDayAnimations.GLORIA_SHOCKWAVE,
                    0.0F
            );

            if (!player.getOriginal().isCreative()) {
                Skill.setSkillStackSynchronize(container,0);
            }

            return;
        }
        if (this.comboAnimation.containsKey(animation)) {
            player.playAnimationSynchronized(
                    this.comboAnimation.get(animation),
                    0.0F
            );

            super.executeOnServer(container, args);
        }
    }
    @Override
    public boolean checkExecuteCondition(SkillContainer container) {
        PlayerPatch<?> player = container.getExecutor();

        AssetAccessor<? extends DynamicAnimation> animation =
                Objects.requireNonNull(
                        player.getAnimator().getPlayerFor(null)
                ).getAnimation();

        if (player.getOriginal().isShiftKeyDown()
                && (player.getOriginal().isCreative()
                || container.getStack() >= 4)) {
            return player.getEntityState().canUseSkill();
        }
        return this.comboAnimation.containsKey(animation)
                && player.getEntityState().canUseSkill()
                && player.getEntityState().inaction();
    }
    @Override
    public WeaponInnateSkill registerPropertiesToAnimation() {
        this.comboAnimation.clear();

        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_AUTO1,
                DawnDayAnimations.GLORIA_SKILL1
        );

        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_AUTO2,
                DawnDayAnimations.GLORIA_SKILL2
        );

        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_AUTO3,
                DawnDayAnimations.GLORIA_SKILL3
        );
        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_AUTO4,
                DawnDayAnimations.GLORIA_SKILL4
        );
        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_DASH,
                DawnDayAnimations.GLORIA_DASH_SKILL
        );
        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_AIRSLASH,
                DawnDayAnimations.GLORIA_AIRSLASH_SKILL
        );
        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_SKILL2,
                DawnDayAnimations.GLORIA_SKILL2_B
        );
        this.comboAnimation.put(
                DawnDayAnimations.GLORIA_SKILL3,
                DawnDayAnimations.GLORIA_SKILL3_B
        );


        return this;
    }


}
