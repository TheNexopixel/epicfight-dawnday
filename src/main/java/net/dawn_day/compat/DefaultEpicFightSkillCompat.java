package net.dawn_day.compat;

import net.neoforged.fml.loading.FMLEnvironment;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.gameasset.animation.DawnDayAnimations;
import net.dawn_day.world.capabilities.item.DawnDayWeaponCategories;
import net.dawn_day.world.item.DawnDayItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.event.types.registry.RegisterWeaponCategoryIconEvent;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.registry.SkillBuilderModificationEvent;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.skill.guard.GuardSkill;
import yesman.epicfight.skill.identity.MeteorSlamSkill;
import yesman.epicfight.skill.passive.SwordmasterSkill;

import java.util.List;

public class DefaultEpicFightSkillCompat {

    public static void register() {
        EpicFightEventHooks.Registry.MODIFY_SKILL_BUILDER.registerEvent(DefaultEpicFightSkillCompat::onGuardSkillcreate);
        EpicFightEventHooks.Registry.MODIFY_SKILL_BUILDER.registerEvent(DefaultEpicFightSkillCompat::onImpactGuardSkillcreate);
        EpicFightEventHooks.Registry.MODIFY_SKILL_BUILDER.registerEvent(DefaultEpicFightSkillCompat::onMeteorSlamSkillCreate);
        EpicFightEventHooks.Registry.MODIFY_SKILL_BUILDER.registerEvent(DefaultEpicFightSkillCompat::onParrySkillcreate);
        EpicFightEventHooks.Registry.MODIFY_SKILL_BUILDER.registerEvent(DefaultEpicFightSkillCompat::onSwordSkillCreate);

        if (FMLEnvironment.dist.isClient()) {
            EpicFightClientEventHooks.Registry.WEAPON_CATEGORY_ICON.registerEvent(DefaultEpicFightSkillCompat::onIconCreate);
        }
    }


    public static void onGuardSkillcreate(SkillBuilderModificationEvent event) {
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("epicfight","guard"))) {
            if (!(event.getSkillBuilder() instanceof GuardSkill.Builder builder)) return;

            builder.addGuardMotion(
                    DawnDayWeaponCategories.LIGHT_GREATSWORD,
                    (i, p) -> Animations.LONGSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.LIGHT_GREATSWORD,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.MORNINGSTAR,
                    (i, p) -> Animations.GREATSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.MORNINGSTAR,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.GLORIA,
                    (i, p) -> DawnDayAnimations.GLORIA_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.GLORIA,
                    (i, p) -> Animations.BIPED_COMMON_NEUTRALIZED);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.CLAWS,
                    (i, p) -> DawnDayAnimations.HOOKCLAWS_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.CLAWS,
                    (i, p) -> DawnDayAnimations.HOOKCLAWS_NEUTRALIZE);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.HORUS_FANG,
                    (i, p) -> DawnDayAnimations.HORUS_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.HORUS_FANG,
                    (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.POLEBLADE,
                    (i, p) -> DawnDayAnimations.POLEBLADE_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.POLEBLADE,
                    (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.SICKLE,
                    (i, p) -> Animations.SWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.SICKLE,
                    (i, p) -> Animations.BIPED_COMMON_NEUTRALIZED);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.BAT,
                    (i, p) -> Animations.GREATSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.BAT,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.IRON_FIST,
                    (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.IRON_FIST,
                    (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.RITUS_DAGGER,
                    (i, p) -> DawnDayAnimations.RITUS_DAGGER_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.RITUS_DAGGER,
                    (i, p) -> DawnDayAnimations.RITUS_DAGGER_NEUTRALIZED);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.FLORETT,
                    (i, p) -> DawnDayAnimations.FLORETT_DUAL_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.FLORETT,
                    (i, p) -> DawnDayAnimations.FLORETT_DUAL_NEUTRALIZED);


        }

    }
    public static void onImpactGuardSkillcreate(SkillBuilderModificationEvent event) {
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("epicfight","impact_guard"))) {
            if (!(event.getSkillBuilder() instanceof GuardSkill.Builder builder)) return;

            builder.addGuardMotion(
                    DawnDayWeaponCategories.LIGHT_GREATSWORD,
                    (i, p) -> Animations.LONGSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.LIGHT_GREATSWORD,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.HORUS_FANG,
                    (i, p) -> DawnDayAnimations.HORUS_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.HORUS_FANG,
                    (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE);


            builder.addGuardMotion(
                    DawnDayWeaponCategories.MORNINGSTAR,
                    (i, p) -> Animations.GREATSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.MORNINGSTAR,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.GREAT_SCYTHE,
                    (i, p) -> Animations.SPEAR_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.GREAT_SCYTHE,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.POLEBLADE,
                    (i, p) -> DawnDayAnimations.POLEBLADE_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.POLEBLADE,
                    (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.CLAWS,
                    (i, p) -> DawnDayAnimations.HOOKCLAWS_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.CLAWS,
                    (i, p) -> DawnDayAnimations.HOOKCLAWS_NEUTRALIZE);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.SICKLE,
                    (i, p) -> Animations.SWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.SICKLE,
                    (i, p) -> Animations.BIPED_COMMON_NEUTRALIZED);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.BAT,
                    (i, p) -> Animations.GREATSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.BAT,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.IRON_FIST,
                    (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.IRON_FIST,
                    (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.RITUS_DAGGER,
                    (i, p) -> DawnDayAnimations.RITUS_DAGGER_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.RITUS_DAGGER,
                    (i, p) -> DawnDayAnimations.RITUS_DAGGER_NEUTRALIZED);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.FLORETT,
                    (i, p) -> DawnDayAnimations.FLORETT_DUAL_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.FLORETT,
                    (i, p) -> DawnDayAnimations.FLORETT_DUAL_NEUTRALIZED);


        }

    }
    public static void onMeteorSlamSkillCreate(SkillBuilderModificationEvent event) {
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("epicfight","meteor_slam"))) {
            if (!(event.getSkillBuilder() instanceof MeteorSlamSkill.Builder builder)) return;
            builder.addSlamMotion(DawnDayWeaponCategories.MORNINGSTAR,  (item, player) -> Animations.METEOR_SLAM);
        }
    }

    public static void onParrySkillcreate(SkillBuilderModificationEvent event) {
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("epicfight","parrying"))) {
            if (!(event.getSkillBuilder() instanceof GuardSkill.Builder builder)) return;

            builder.addGuardMotion(
                            DawnDayWeaponCategories.LIGHT_GREATSWORD,
                            (i, p) -> Animations.LONGSWORD_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.LIGHT_GREATSWORD,
                            (i, p) -> Animations.GREATSWORD_GUARD_BREAK)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.LIGHT_GREATSWORD,
                            (i, p) -> List.of(
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT1,
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT2,
                                    Animations.SWORD_GUARD_ACTIVE_HIT1,
                                    Animations.SWORD_GUARD_ACTIVE_HIT3
                            ));
            builder.addGuardMotion(
                    DawnDayWeaponCategories.BAT,
                    (i, p) -> Animations.GREATSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.BAT,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                            DawnDayWeaponCategories.HORUS_FANG,
                            (i, p) -> DawnDayAnimations.HORUS_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.HORUS_FANG,
                            (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.HORUS_FANG,
                            (i, p) -> List.of(
                                    DawnDayAnimations.HORUS_PARRY1,
                                    DawnDayAnimations.HORUS_PARRY2,
                                    DawnDayAnimations.HORUS_PARRY3
                            ));


            builder.addGuardMotion(
                    DawnDayWeaponCategories.MORNINGSTAR,
                    (i, p) -> Animations.GREATSWORD_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.MORNINGSTAR,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                    DawnDayWeaponCategories.GREAT_SCYTHE,
                    (i, p) -> Animations.SPEAR_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.GREAT_SCYTHE,
                    (i, p) -> Animations.GREATSWORD_GUARD_BREAK);

            builder.addGuardMotion(
                            DawnDayWeaponCategories.SICKLE,
                            (i, p) -> Animations.SWORD_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.SICKLE,
                            (i, p) -> Animations.BIPED_COMMON_NEUTRALIZED)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.SICKLE,
                            (i, p) -> List.of(
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT1,
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT2,
                                    Animations.SWORD_GUARD_ACTIVE_HIT1,
                                    Animations.SWORD_GUARD_ACTIVE_HIT3
                            ));

            builder.addGuardMotion(
                    DawnDayWeaponCategories.IRON_FIST,
                    (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_HIT
            ).addGuardBreakMotion(DawnDayWeaponCategories.IRON_FIST,
                    (i, p) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.IRON_FIST,
                            (i, p) -> List.of(
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT1,
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT2,
                                    Animations.SWORD_GUARD_ACTIVE_HIT1,
                                    Animations.SWORD_GUARD_ACTIVE_HIT3
                            ));

            builder.addGuardMotion(
                            DawnDayWeaponCategories.FLORETT,
                            (i, p) -> DawnDayAnimations.FLORETT_DUAL_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.FLORETT,
                            (i, p) -> DawnDayAnimations.FLORETT_DUAL_NEUTRALIZED)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.FLORETT,
                            (i, p) -> List.of(
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT1,
                                    Animations.LONGSWORD_GUARD_ACTIVE_HIT2,
                                    Animations.SWORD_GUARD_ACTIVE_HIT1,
                                    Animations.SWORD_GUARD_ACTIVE_HIT3
                            ));
        }
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("epicfight","parrying"))) {
            if (!(event.getSkillBuilder() instanceof GuardSkill.Builder builder)) return;

            builder.addGuardMotion(
                            DawnDayWeaponCategories.RITUS_DAGGER,
                            (i, p) -> DawnDayAnimations.RITUS_DAGGER_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.RITUS_DAGGER,
                            (i, p) -> DawnDayAnimations.RITUS_DAGGER_NEUTRALIZED)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.RITUS_DAGGER,
                            (i, p) -> List.of(
                                    DawnDayAnimations.RITUS_DAGGER_PARRY1,
                                    DawnDayAnimations.RITUS_DAGGER_PARRY2
                            ));
            builder.addGuardMotion(
                            DawnDayWeaponCategories.CLAWS,
                            (i, p) -> DawnDayAnimations.HOOKCLAWS_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.CLAWS,
                            (i, p) -> DawnDayAnimations.HOOKCLAWS_NEUTRALIZE)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.CLAWS,
                            (i, p) -> List.of(
                                    DawnDayAnimations.HOOKCLAWS_PARRY1,
                                    DawnDayAnimations.HOOKCLAWS_PARRY2
                            ));

            builder.addGuardMotion(
                            DawnDayWeaponCategories.POLEBLADE,
                            (i, p) -> DawnDayAnimations.POLEBLADE_GUARD_HIT
                    ).addGuardBreakMotion(DawnDayWeaponCategories.POLEBLADE,
                            (i, p) -> DawnDayAnimations.POLEBLADE_NEUTRALIZE)
                    .addAdvancedGuardMotion(DawnDayWeaponCategories.POLEBLADE,
                            (i, p) -> List.of(
                                    DawnDayAnimations.POLEBLADE_PARRY1,
                                    DawnDayAnimations.POLEBLADE_PARRY2
                            ));
        }

    }
    public static void onSwordSkillCreate(SkillBuilderModificationEvent event) {
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("epicfight","swordmaster"))) {
                if (!(event.getSkillBuilder() instanceof SwordmasterSkill.Builder builder)) return;
            builder.addAvailableWeaponCategory(DawnDayWeaponCategories.RITUS_DAGGER)
                    .addAvailableWeaponCategory(DawnDayWeaponCategories.FLORETT)
                    .addAvailableWeaponCategory(DawnDayWeaponCategories.POLEBLADE)
                    .addAvailableWeaponCategory(DawnDayWeaponCategories.CLAWS)
                    .addAvailableWeaponCategory(DawnDayWeaponCategories.SICKLE)
                    .addAvailableWeaponCategory(DawnDayWeaponCategories.LIGHT_GREATSWORD);
        }
    }
    public static void onIconCreate(RegisterWeaponCategoryIconEvent icon){
        icon.registerCategory(DawnDayWeaponCategories.LIGHT_GREATSWORD, new ItemStack(DawnDayItems.IRON_LIGHT_GREATSWORD.get()));
        icon.registerCategory(DawnDayWeaponCategories.RITUS_DAGGER, new ItemStack(DawnDayItems.BLOOD_RITUS_DAGGER.get()));
        icon.registerCategory(DawnDayWeaponCategories.FLORETT, new ItemStack(DawnDayItems.IRON_FLORETT.get()));
        icon.registerCategory(DawnDayWeaponCategories.GLORIA, new ItemStack(DawnDayItems.GLORIA.get()));
        icon.registerCategory(DawnDayWeaponCategories.SICKLE, new ItemStack(DawnDayItems.IRON_SICKLE.get()));
        icon.registerCategory(DawnDayWeaponCategories.HORUS_FANG, new ItemStack(DawnDayItems.HORUS_FANG.get()));
        icon.registerCategory(DawnDayWeaponCategories.POLEBLADE, new ItemStack(DawnDayItems.POLEBLADE.get()));
        icon.registerCategory(DawnDayWeaponCategories.MORNINGSTAR, new ItemStack(DawnDayItems.GRIMM.get()));
        icon.registerCategory(DawnDayWeaponCategories.GREAT_SCYTHE, new ItemStack(DawnDayItems.SCYTHE.get()));
        icon.registerCategory(DawnDayWeaponCategories.BAT, new ItemStack(DawnDayItems.SPIKED_BAT.get()));
        icon.registerCategory(DawnDayWeaponCategories.CLAWS, new ItemStack(DawnDayItems.HOOKCLAWS.get()));
        icon.registerCategory(DawnDayWeaponCategories.IRON_FIST, new ItemStack(DawnDayItems.IRON_FIST.get()));

    }



}
