package net.dawn_day.compat;

import com.hm.efn.gameasset.animations.EFNSkillAnimations;
import net.dawn_day.gameasset.animation.DawnDayAnimations;
import net.dawn_day.world.capabilities.item.DawnDayWeaponCategories;
import net.dawn_day.world.item.DawnDayItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.event.types.registry.RegisterWeaponCategoryIconEvent;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.registry.SkillBuilderModificationEvent;
import yesman.epicfight.compat.ICompatModule;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.skill.guard.GuardSkill;

import java.util.List;

public class NightfallCompat implements ICompatModule {


    public static void onEnhancedParry(SkillBuilderModificationEvent event) {
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("efn", "efn_parry"))) {
            if (!(event.getSkillBuilder() instanceof GuardSkill.Builder builder)) return;
            builder

                    .addGuardMotion(
                            DawnDayWeaponCategories.LIGHT_GREATSWORD,
                            (i, p) -> Animations.LONGSWORD_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.LIGHT_GREATSWORD,
                            (i, p) -> Animations.GREATSWORD_GUARD_BREAK)
                    .addGuardMotion(
                            DawnDayWeaponCategories.RITUS_DAGGER,
                            (i, p) -> DawnDayAnimations.RITUS_DAGGER_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.RITUS_DAGGER,
                            (i, p) -> DawnDayAnimations.RITUS_DAGGER_NEUTRALIZED);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.POLEBLADE,
                    (i, p) -> DawnDayAnimations.POLEBLADE_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.POLEBLADE,
                    (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE)

                    .addGuardMotion(
                            DawnDayWeaponCategories.FLORETT,
                            (i, p) -> DawnDayAnimations.FLORETT_DUAL_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.FLORETT,
                            (i, p) -> DawnDayAnimations.FLORETT_DUAL_NEUTRALIZED)
                    .addGuardMotion(
                            DawnDayWeaponCategories.IRON_FIST,
                            (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.IRON_FIST,
                            (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK)
                    .addGuardMotion(
                            DawnDayWeaponCategories.GLORIA,
                            (i, p) -> DawnDayAnimations.GLORIA_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.GLORIA,
                            (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK)


                    .addGuardMotion(
                            DawnDayWeaponCategories.CLAWS,
                            (i, p) -> DawnDayAnimations.HOOKCLAWS_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.CLAWS,
                            (i, p) -> DawnDayAnimations.HOOKCLAWS_NEUTRALIZE)
                    .addGuardMotion(
                            DawnDayWeaponCategories.SICKLE,
                            (i, p) -> Animations.SWORD_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.SICKLE,
                            (i, p) -> Animations.BIPED_COMMON_NEUTRALIZED)
            .addGuardMotion(
                    DawnDayWeaponCategories.HORUS_FANG,
                    (i, p) -> DawnDayAnimations.HORUS_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.HORUS_FANG,
                    (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE)


                    .addAdvancedGuardMotion(DawnDayWeaponCategories.SICKLE, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.GLORIA, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))

                    .addAdvancedGuardMotion(DawnDayWeaponCategories.IRON_FIST, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))


                    .addAdvancedGuardMotion(DawnDayWeaponCategories.POLEBLADE, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.HORUS_FANG, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))


                    .addAdvancedGuardMotion(DawnDayWeaponCategories.FLORETT, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))

                    .addAdvancedGuardMotion(DawnDayWeaponCategories.CLAWS, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))

                    .addAdvancedGuardMotion(DawnDayWeaponCategories.RITUS_DAGGER, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))


                    .addAdvancedGuardMotion(DawnDayWeaponCategories.LIGHT_GREATSWORD, ((capabilityItem, pp) ->
                            List.of(EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT1, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT2, EFNSkillAnimations.EFN_GUARD_ACTIVE_HIT3)))


            ;

        }
    }

        public static void onIconCreate(RegisterWeaponCategoryIconEvent icon){

            icon.registerCategory(DawnDayWeaponCategories.LIGHT_GREATSWORD, new ItemStack(DawnDayItems.IRON_LIGHT_GREATSWORD.get()));
            icon.registerCategory(DawnDayWeaponCategories.RITUS_DAGGER, new ItemStack(DawnDayItems.BLOOD_RITUS_DAGGER.get()));
            icon.registerCategory(DawnDayWeaponCategories.CLAWS, new ItemStack(DawnDayItems.HOOKCLAWS.get()));
            icon.registerCategory(DawnDayWeaponCategories.POLEBLADE, new ItemStack(DawnDayItems.POLEBLADE.get()));
            icon.registerCategory(DawnDayWeaponCategories.FLORETT, new ItemStack(DawnDayItems.IRON_FLORETT.get()));
        }





    @Override
    public void onModEventBus(IEventBus eventBus) {
        EpicFightEventHooks.Registry.MODIFY_SKILL_BUILDER.registerEvent(NightfallCompat::onEnhancedParry);
    }

    @Override
    public void onGameEventBus(IEventBus eventBus) {

    }

    @Override
    public void onModEventBusClient(IEventBus eventBus) {
        EpicFightClientEventHooks.Registry.WEAPON_CATEGORY_ICON.registerEvent(NightfallCompat::onIconCreate);
    }

    @Override
    public void onGameEventBusClient(IEventBus eventBus) {

    }
}
