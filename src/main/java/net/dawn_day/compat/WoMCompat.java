package net.dawn_day.compat;

import java.util.function.Supplier;

import net.dawn_day.gameasset.animation.DawnDayAnimations;
import net.dawn_day.gameasset.animation.WoMCompatAnimations;
import net.dawn_day.world.capabilities.item.DawnDayWeaponCategories;
import net.neoforged.bus.api.IEventBus;
import reascer.wom.gameasset.WOMSkills;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.registry.SkillBuilderModificationEvent;
import yesman.epicfight.compat.ICompatModule;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.skill.guard.GuardSkill;
import yesman.epicfight.world.capabilities.item.WeaponCategory;

public class WoMCompat implements ICompatModule {

    @Override
    public void onModEventBus(IEventBus bus) {}

    @Override
    public void onGameEventBus(IEventBus bus) {
        EpicFightEventHooks.Registry.MODIFY_SKILL_BUILDER.registerEvent(WoMCompat::onGuardSkillCreate);
    }

    @Override
    public void onModEventBusClient(IEventBus bus) {}

    @Override
    public void onGameEventBusClient(IEventBus bus) {}

    public static void onGuardSkillCreate(SkillBuilderModificationEvent event) {
        boolean counterAttack = event.getRegistryName().equals(WOMSkills.COUNTER_ATTACK.getId());
        if (!counterAttack
                && !event.getRegistryName().equals(WOMSkills.VENGEFUL_PARRY.getId())
                && !event.getRegistryName().equals(WOMSkills.PERFECT_BULWARK.getId())) return;
        if (!(event.getSkillBuilder() instanceof GuardSkill.Builder builder)) return;

        entry(builder, counterAttack, DawnDayWeaponCategories.RITUS_DAGGER,
                () -> DawnDayAnimations.RITUS_DAGGER_GUARD_HIT,
                () -> DawnDayAnimations.RITUS_DAGGER_NEUTRALIZED,
                () -> DawnDayAnimations.RITUS_DAGGER_DUAL_DASH);

        entry(builder, counterAttack, DawnDayWeaponCategories.HORUS_FANG,
                () -> DawnDayAnimations.HORUS_GUARD_HIT,
                () -> DawnDayAnimations.POLEBLADE_NEUTRALIZE,
                () -> DawnDayAnimations.NIGHTINGALE_AUTO1);

        entry(builder, counterAttack, DawnDayWeaponCategories.LIGHT_GREATSWORD,
                () -> Animations.SWORD_GUARD_HIT,
                () -> Animations.BIPED_COMMON_NEUTRALIZED,
                () -> DawnDayAnimations.NIGHTINGALE_AUTO3);

        entry(builder, counterAttack, DawnDayWeaponCategories.POLEBLADE,
                () -> DawnDayAnimations.POLEBLADE_GUARD_HIT,
                () -> DawnDayAnimations.POLEBLADE_NEUTRALIZE,
                () -> WoMCompatAnimations.TWINBLADE_COUNTER);

        entry(builder, counterAttack, DawnDayWeaponCategories.MORNINGSTAR,
                () -> Animations.GREATSWORD_GUARD_HIT,
                () -> Animations.GREATSWORD_GUARD_BREAK,
                () -> WoMCompatAnimations.GRIMM_DFB_RELEASE);

        entry(builder, counterAttack, DawnDayWeaponCategories.IRON_FIST,
                () -> DawnDayAnimations.IRON_FIST_GUARD_HIT,
                () -> DawnDayAnimations.IRON_FIST_GUARD_BREAK,
                () -> WoMCompatAnimations.IRON_FIST_GUARD_COUNTER);

        entry(builder, counterAttack, DawnDayWeaponCategories.CLAWS,
                () -> DawnDayAnimations.HOOKCLAWS_GUARD_HIT,
                () -> DawnDayAnimations.HOOKCLAWS_NEUTRALIZE,
                () -> WoMCompatAnimations.HOOKCLAWS_COUNTER);

        entry(builder, counterAttack, DawnDayWeaponCategories.SICKLE,
                () -> Animations.SWORD_GUARD_HIT,
                () -> Animations.BIPED_COMMON_NEUTRALIZED,
                () -> DawnDayAnimations.SICKLE_ONEHAND_AUTO1);
    }

    private static void entry(GuardSkill.Builder builder, boolean advanced, WeaponCategory category,
                              Supplier<?> guardHit, Supplier<?> breakMotion, Supplier<?> advancedMotion) {
        builder.addGuardMotion(category, (item, player) -> guardHit.get())
                .addGuardBreakMotion(category, (item, player) -> breakMotion.get());
        if (advanced) {
            builder.addAdvancedGuardMotion(category, (item, player) -> advancedMotion.get());
        }
    }
}
