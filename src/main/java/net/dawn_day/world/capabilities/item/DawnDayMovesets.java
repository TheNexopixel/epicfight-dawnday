package net.dawn_day.world.capabilities.item;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.gameasset.animation.*;
import net.dawn_day.skill.DawnDaySkills;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.ex_cap.data.Moveset;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.registry.deferred.MovesetRegister;
import yesman.epicfight.registry.deferred.holders.DeferredMoveset;

public final class DawnDayMovesets {

    public static final MovesetRegister REGISTRY = MovesetRegister.create(EpicFightDawnDay.MODID);

    private DawnDayMovesets() {}

    public static final DeferredMoveset MILADY_1H = REGISTRY.registerMoveset("milady_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.MILADY_ONEHAND_AUTO1,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO2,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO3,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO4,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO5,
                    DawnDayAnimations.MILADY_ONEHAND_DASH,
                    DawnDayAnimations.MILADY_ONEHAND_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.MILADY_ONEHAND_IDLE)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.LONGSWORD_GUARD)
            .setPassiveSkill(DawnDaySkills.WINGSTANCE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.KNAUFSCHLAG.get())
    );

    public static final DeferredMoveset MILADY_DUAL = REGISTRY.registerMoveset("milady_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.MILADY_SPECIAL_AUTO1,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO2,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO3,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO4,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO5,
                    DawnDayAnimations.MILADY_SPECIAL_DASH,
                    DawnDayAnimations.MILADY_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.MILADY_SPECIAL_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .setPassiveSkill(DawnDaySkills.WINGSTANCE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GENTLE_NUDGE.get())
    );

    public static final DeferredMoveset MILADY_WINGSTANCE = REGISTRY.registerMoveset("milady_wingstance", () -> Moveset.builder()
            .addComboAttacks(
                    WingStanceAnims.WINGSTANCE_ATTACK_1,
                    WingStanceAnims.WINGSTANCE_ATTACK_2,
                    WingStanceAnims.WINGSTANCE_ATTACK_3,
                    WingStanceAnims.WINGSTANCE_ATTACK_5,
                    WingStanceAnims.WINGSTANCE_DASH,
                    WingStanceAnims.WINGSTANCE_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, WingStanceAnims.WING_STANCE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, WingStanceAnims.WINGSTANCE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, WingStanceAnims.WINGSTANCE_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .setPassiveSkill(DawnDaySkills.WINGSTANCE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.FURIOUS_CUT.get())
    );

    public static final DeferredMoveset LIGHT_GREATSWORD_1H = REGISTRY.registerMoveset("light_greatsword_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.MILADY_TWOHANDED_AUTO1,
                    DawnDayAnimations.MILADY_TWOHANDED_AUTO2,
                    DawnDayAnimations.MILADY_TWOHANDED_AUTO3,
                    DawnDayAnimations.MILADY_TWOHANDED_AUTO4,
                    DawnDayAnimations.MILADY_DASH_NEW,
                    DawnDayAnimations.MILADY_ONEHAND_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.MILADY_TWOHANDED_IS_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.MILADY_TWOHANDED_WALK)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.PIERCING_STRIKE.get())
    );

    public static final DeferredMoveset LIGHT_GREATSWORD_DUAL = REGISTRY.registerMoveset("light_greatsword_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.MILADY_DUAL_AUTO1,
                    DawnDayAnimations.MILADY_DUAL_AUTO2,
                    DawnDayAnimations.MILADY_DUAL_AUTO3,
                    DawnDayAnimations.MILADY_DUAL_AUTO4,
                    DawnDayAnimations.MILADY_DUAL_AUTO5,
                    DawnDayAnimations.MILADY_DUAL_DASH,
                    DawnDayAnimations.MILADY_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.MILADY_DUAL_IS_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GENTLE_NUDGE.get())
    );

    public static final DeferredMoveset LIGHT_GREATSWORD_MIXED = REGISTRY.registerMoveset("light_greatsword_mixed", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT1,
                    DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT2,
                    DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT3,
                    DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT4,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO1,
                    DawnDayAnimations.LIGHTGREATSWORD_SWORD_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.LIGHTGREATSWORD_SWORD_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.LIGHTGREATSWORD_SWORD_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.LIGHTGREATSWORD_SWORD_RUN)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GENTLE_NUDGE.get())
    );

    public static final DeferredMoveset WAR_SICKLE = REGISTRY.registerMoveset("war_sickle", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.WARSICKLE_AUTO1,
                    DawnDayAnimations.WARSICKLE_AUTO2,
                    DawnDayAnimations.WARSICKLE_AUTO3,
                    DawnDayAnimations.WARSICKLE_AUTO4,
                    DawnDayAnimations.NIGHTINGALE_DASH,
                    DawnDayAnimations.GRIMM_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.WARSICKLE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GREATER_HARVEST.get())
    );

    public static final DeferredMoveset POLEBLADE = REGISTRY.registerMoveset("pole_blade", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.POLEBLADE_AUTO1,
                    DawnDayAnimations.POLEBLADE_AUTO2,
                    DawnDayAnimations.POLEBLADE_AUTO3,
                    DawnDayAnimations.POLEBLADE_AUTO4,
                    DawnDayAnimations.POLEBLADE_DASH,
                    DawnDayAnimations.POLEBLADE_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.POLEBLADE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.POLEBLADE_GUARD)
            .setPassiveSkill(DawnDaySkills.BLOOD_RITUAL_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.BLOOD_DANCE.get())
    );

    public static final DeferredMoveset BACKHAND_BLADE = REGISTRY.registerMoveset("backhand_blade", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.BACKHAND_BLADE_AUTO1,
                    DawnDayAnimations.BACKHAND_BLADE_AUTO2,
                    DawnDayAnimations.BACKHAND_BLADE_AUTO3,
                    DawnDayAnimations.BACKHAND_BLADE_AUTO4,
                    DawnDayAnimations.BACKHAND_DASH,
                    DawnDayAnimations.KNIFE_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.BACKHAND_BLADE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.BACKHAND_BLADE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.BACKHAND_BLADE_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.LONGSWORD_GUARD)
    );

    public static final DeferredMoveset HALBERD_DUAL = REGISTRY.registerMoveset("halberd_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.NAILBAT_DUAL_AUTO1,
                    DawnDayAnimations.NAILBAT_DUAL_AUTO2,
                    DawnDayAnimations.NAILBAT_DUAL_AUTO3,
                    DawnDayAnimations.NAILBAT_DUAL_DASH,
                    DawnDayAnimations.NAILBAT_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.NAILBAT_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.NAILBAT_DUAL_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.NAILBAT_DUAL_RUN)
            .addInnateSkill((stack, patch) -> DawnDaySkills.HEAD_KNOCKER.get())
    );

    public static final DeferredMoveset HALBERD_2H = REGISTRY.registerMoveset("halberd_2h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.HALBERD_AUTO1,
                    DawnDayAnimations.HALBERD_AUTO2,
                    DawnDayAnimations.HALBERD_AUTO3,
                    DawnDayAnimations.HALBERD_AUTO4,
                    DawnDayAnimations.IUDEX_HALBERD_DASH,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO1
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.HALBERD_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.IUDEX_HALBERD_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.IUDEX_HALBERD_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SPEARING_STRIKE.get())
    );

    public static final DeferredMoveset BATTLE_STAFF = REGISTRY.registerMoveset("battlestaff", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.BATTLESTAFF_AUTO1,
                    DawnDayAnimations.BATTLESTAFF_AUTO2,
                    DawnDayAnimations.BATTLESTAFF_AUTO3_REFINED,
                    DawnDayAnimations.BATTLESTAFF_AUTO4_REFINED,
                    DawnDayAnimations.POLEBLADE_DASH,
                    DawnDayAnimations.WARSICKLE_AUTO3
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.BATTLESTAFF_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.POLEBLADE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SKULL_RUPTURE.get())
    );

    public static final DeferredMoveset BATTLE_STAFF_AMETHIST = REGISTRY.registerMoveset("battlestaff_amethist", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.BATTLESTAFF_AUTO1,
                    DawnDayAnimations.BATTLESTAFF_AUTO2,
                    DawnDayAnimations.BATTLESTAFF_AUTO3_REFINED,
                    DawnDayAnimations.BATTLESTAFF_AUTO4_REFINED,
                    DawnDayAnimations.POLEBLADE_DASH,
                    DawnDayAnimations.WARSICKLE_AUTO3
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.BATTLESTAFF_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GROUNDSLAM.get())
    );

    public static final DeferredMoveset BATTLE_STAFF_WOOD = REGISTRY.registerMoveset("battlestaff_wood", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.BATTLESTAFF_AUTO1,
                    DawnDayAnimations.BATTLESTAFF_AUTO2,
                    DawnDayAnimations.BATTLESTAFF_AUTO3_REFINED,
                    DawnDayAnimations.BATTLESTAFF_AUTO4_REFINED,
                    DawnDayAnimations.BATTLESTAFF_AUTO5,
                    DawnDayAnimations.TWINBLADE_AUTO1,
                    DawnDayAnimations.BATTLESTAFF_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.BATTLESTAFF_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GROUNDSLAM.get())
    );

    public static final DeferredMoveset HERB_SICKLE_1H = REGISTRY.registerMoveset("herb_sickle_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.SICKLE_ONEHAND_AUTO1,
                    DawnDayAnimations.SICKLE_ONEHAND_AUTO2,
                    DawnDayAnimations.SICKLE_ONEHAND_AUTO3,
                    DawnDayAnimations.SICKLE_ONEHAND_AUTO4,
                    DawnDayAnimations.SICKLE_ONEHAND_DASH,
                    DawnDayAnimations.SICKLE_ONEHAND_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.SICKLE_ONEHAND_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.QUICK_STEP.get())
    );

    public static final DeferredMoveset HERB_SICKLE_DUAL = REGISTRY.registerMoveset("herb_sickle_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.SICKLE_DUAL_AUTO1,
                    DawnDayAnimations.SICKLE_DUAL_AUTO2,
                    DawnDayAnimations.SICKLE_DUAL_AUTO3,
                    DawnDayAnimations.SICKLE_DUAL_DASH,
                    DawnDayAnimations.KNIFE_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.SICKLE_DUAL_IDLE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WHIRLWIND.get())
    );

    public static final DeferredMoveset KNIFE_1H = REGISTRY.registerMoveset("knife_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO1,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO2,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO3,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO4,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO5,
                    DawnDayAnimations.SICKLE_ONEHAND_DASH,
                    DawnDayAnimations.SICKLE_ONEHAND_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.KNIFE_ONEHAND_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SHARP_STABS.get())
    );

    public static final DeferredMoveset KNIFE_DUAL = REGISTRY.registerMoveset("knife_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.SICKLE_DUAL_AUTO1,
                    DawnDayAnimations.SICKLE_DUAL_AUTO2,
                    DawnDayAnimations.SICKLE_DUAL_AUTO3,
                    DawnDayAnimations.KNIFE_DUAL_DASH,
                    DawnDayAnimations.KNIFE_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.SICKLE_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WHIRLWIND.get())
    );

    public static final DeferredMoveset KNIFE_BLOOD_1H = REGISTRY.registerMoveset("knife_blood_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO1,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO2,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO3,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO4,
                    DawnDayAnimations.KNIFE_ONEHAND_AUTO5,
                    DawnDayAnimations.WARSICKLE_AUTO4,
                    DawnDayAnimations.SABER_AUTO3
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.KNIFE_ONEHAND_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .setPassiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SEPUKKU.get())
    );

    public static final DeferredMoveset KNIFE_BLOOD_DUAL = REGISTRY.registerMoveset("knife_blood_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.SICKLE_DUAL_AUTO1,
                    DawnDayAnimations.SICKLE_DUAL_AUTO2,
                    DawnDayAnimations.SICKLE_DUAL_AUTO3,
                    DawnDayAnimations.MESSER_DUAL_AUTO2,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.SICKLE_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
            .setPassiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WHIRLWIND.get())
    );

    public static final DeferredMoveset SABER = REGISTRY.registerMoveset("saber", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.SABER_AUTO1,
                    DawnDayAnimations.SABER_AUTO2,
                    DawnDayAnimations.SABER_AUTO3,
                    DawnDayAnimations.SABER_AUTO4,
                    DawnDayAnimations.SABER_AUTO5,
                    DawnDayAnimations.SABER_AUTO6,
                    DawnDayAnimations.SABER_DASH,
                    DawnDayAnimations.SABER_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.SABER_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_LONGSWORD)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WILD_STRIKES.get())
    );

    public static final DeferredMoveset MESSER_1H = REGISTRY.registerMoveset("messer_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.MESSER_ONEHANDED_AUTO1,
                    DawnDayAnimations.MESSER_ONEHANDED_AUTO2,
                    DawnDayAnimations.MESSER_ONEHANDED_AUTO3,
                    DawnDayAnimations.SICKLE_ONEHAND_DASH,
                    DawnDayAnimations.SABER_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.MESSER_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WILD_STRIKES.get())
    );

    public static final DeferredMoveset MESSER_DUAL = REGISTRY.registerMoveset("messer_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.MESSER_DUAL_AUTO1,
                    DawnDayAnimations.MESSER_DUAL_AUTO2,
                    DawnDayAnimations.MESSER_DUAL_AUTO3,
                    DawnDayAnimations.KNIFE_DUAL_DASH,
                    DawnDayAnimations.KNIFE_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.MESSER_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WHIRLWIND.get())
    );

    public static final DeferredMoveset BAT_DUAL = REGISTRY.registerMoveset("nailbat_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.NAILBAT_DUAL_AUTO1,
                    DawnDayAnimations.NAILBAT_DUAL_AUTO2,
                    DawnDayAnimations.NAILBAT_DUAL_AUTO3,
                    DawnDayAnimations.NAILBAT_DUAL_DASH,
                    DawnDayAnimations.NAILBAT_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.NAILBAT_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.NAILBAT_DUAL_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.NAILBAT_DUAL_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.HEAD_KNOCKER.get())
    );

    public static final DeferredMoveset BAT_2H = REGISTRY.registerMoveset("nailbat_2h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.BAT_AUTO1,
                    DawnDayAnimations.BAT_AUTO2,
                    DawnDayAnimations.BAT_AUTO3,
                    DawnDayAnimations.BAT_AUTO4,
                    DawnDayAnimations.BAT_DASH,
                    DawnDayAnimations.BAT_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.BAT_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.GREATSWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.BRUTAL_DASH.get())
    );

    public static final DeferredMoveset BONECUTTING_SAW = REGISTRY.registerMoveset("bonecutting_saw", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.SAW_AUTO1,
                    DawnDayAnimations.SAW_AUTO2,
                    DawnDayAnimations.SAW_AUTO3,
                    DawnDayAnimations.SAW_AUTO4,
                    DawnDayAnimations.RUSTY_AXE_DASH,
                    DawnDayAnimations.RUSTY_AXE_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.SAW_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.GREATSWORD_GUARD)
            .setPassiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.BRUTAL_DASH.get())
    );

    public static final DeferredMoveset BLOOD_RITUS_DAGGER_1H = REGISTRY.registerMoveset("blood_ritus_dagger_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO1,
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO2,
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO3,
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO4,
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO5,
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_DASH,
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_ONEHANDED_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.BLOOD_RITUS_DAGGER_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .setPassiveSkill(DawnDaySkills.BLOOD_RITUAL_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SEPUKKU.get())
    );

    public static final DeferredMoveset BLOOD_RITUS_DAGGER_DUAL = REGISTRY.registerMoveset("blood_ritus_dagger_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO1,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO2,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO3,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO4,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_DASH,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .setPassiveSkill(DawnDaySkills.BLOOD_RITUAL_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.TORNADO.get())
    );

    public static final DeferredMoveset NIGHT_RITUS_DAGGER_1H = REGISTRY.registerMoveset("night_ritus_dagger_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO1,
                    DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO2,
                    DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO3,
                    DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO4,
                    DawnDayAnimations.NIGHT_RITUS_DAGGER_DASH,
                    DawnDayAnimations.BLOOD_RITUS_DAGGER_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_ONEHANDED_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.RITUS_DAGGER_GUARD)
            .setPassiveSkill(DawnDaySkills.NIGHT_RITUAL_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SEPUKKU.get())
    );

    public static final DeferredMoveset NIGHT_RITUS_DAGGER_DUAL = REGISTRY.registerMoveset("night_ritus_dagger_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO1,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO2,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO3,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO4,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_DASH,
                    DawnDayAnimations.RITUS_DAGGER_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .setPassiveSkill(DawnDaySkills.NIGHT_RITUAL_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.TORNADO.get())
    );

    public static final DeferredMoveset ECLIPSE = REGISTRY.registerMoveset("eclipse", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.ECLIPSE_ATTACK1,
                    DawnDayAnimations.ECLIPSE_ATTACK2,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO3,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO4,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO2,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO1
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.ECLIPSE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.GREATSWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GENTLE_NUDGE.get())
    );

    public static final DeferredMoveset IRON_FIST_1H = REGISTRY.registerMoveset("iron_fist_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.IRON_FIST_AUTO1,
                    DawnDayAnimations.IRON_FIST_AUTO2,
                    DawnDayAnimations.IRON_FIST_AUTO3,
                    DawnDayAnimations.IRON_FIST_AUTO4,
                    DawnDayAnimations.IRON_FIST_AUTO5,
                    DawnDayAnimations.IRON_FIST_DASH,
                    DawnDayAnimations.IRON_FIST_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.IRON_FIST_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.IRON_FIST_GUARD)
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.IRON_FIST_IDLE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.POWERFUL_KICK.get())
    );

    public static final DeferredMoveset IRON_FIST_DUAL = REGISTRY.registerMoveset("iron_fist_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.IRON_FIST_AUTO1,
                    DawnDayAnimations.IRON_FIST_AUTO2,
                    DawnDayAnimations.IRON_FIST_AUTO3,
                    DawnDayAnimations.IRON_FIST_AUTO4,
                    DawnDayAnimations.IRON_FIST_AUTO5,
                    DawnDayAnimations.IRON_FIST_DASH,
                    DawnDayAnimations.IRON_FIST_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.IRON_FIST_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.IRON_FIST_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.IRON_FIST_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.POWERFUL_KICK.get())
    );

    public static final DeferredMoveset VITREUS_1H = REGISTRY.registerMoveset("vitreus_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.VITR_AUTO1,
                    DawnDayAnimations.VITR_AUTO2,
                    DawnDayAnimations.VITR_AUTO3,
                    DawnDayAnimations.VITR_AUTO4,
                    DawnDayAnimations.VITR_DASH,
                    DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO1
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.VITR_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.LONGSWORD_GUARD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addInnateSkill((stack, patch) -> DawnDaySkills.INCISURA_VITREA.get())
    );

    public static final DeferredMoveset VITREUS_DUAL = REGISTRY.registerMoveset("vitreus_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.MILADY_SPECIAL_AUTO1,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO2,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO3,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO4,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO5,
                    DawnDayAnimations.SICKLE_DUAL_AUTO3,
                    DawnDayAnimations.MESSER_DUAL_AUTO2
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.MILADY_SPECIAL_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GENTLE_NUDGE.get())
    );

    public static final DeferredMoveset IUDEX_HALBERD = REGISTRY.registerMoveset("iudex_halberd", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.IUDEX_HALBERD_AUTO1,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO2,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO3,
                    DawnDayAnimations.IUDEX_HALBERD_AUTO4,
                    DawnDayAnimations.IUDEX_HALBERD_DASH,
                    DawnDayAnimations.IUDEX_HALBERD_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.IUDEX_HALBERD_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.IUDEX_HALBERD_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.IUDEX_HALBERD_RUN)
            .addInnateSkill((stack, patch) -> DawnDaySkills.CHAMPIONS_MIGHT.get())
    );

    public static final DeferredMoveset FLORETT_1H = REGISTRY.registerMoveset("florett_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.FLORETT_AUTO1,
                    DawnDayAnimations.FLORETT_AUTO2,
                    DawnDayAnimations.FLORETT_AUTO3,
                    DawnDayAnimations.FLORETT_AUTO4,
                    DawnDayAnimations.VITR_DASH,
                    DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO1
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.FLORETT_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addInnateSkill((stack, patch) -> DawnDaySkills.PIERCING_STRIKE.get())
    );

    public static final DeferredMoveset FLORETT_DUAL = REGISTRY.registerMoveset("florett_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.FLORETT_DUAL_AUTO1,
                    DawnDayAnimations.FLORETT_DUAL_AUTO2,
                    DawnDayAnimations.FLORETT_DUAL_AUTO3,
                    DawnDayAnimations.FLORETT_DUAL_DASH,
                    DawnDayAnimations.FLORETT_DUAL_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.FLORETT_DUAL_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.FLORETT_DUAL_GUARD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.FLORETT_DUAL_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WILD_STRIKES_DUAL.get())
    );

    public static final DeferredMoveset HOOKCLAWS_1H = REGISTRY.registerMoveset("hookclaws_1h", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.HOOKCLAWS_ONEHAND_AUTO1,
                    DawnDayAnimations.HOOKCLAWS_ONEHAND_AUTO2,
                    DawnDayAnimations.HOOKCLAWS_ONEHAND_DASH,
                    DawnDayAnimations.HOOKCLAWS_ONEHAND_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.HOOKCLAWS_ONEHAND_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.HOOKCLAWS_WALK)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.HOOKCLAWS_GUARD)
            .setPassiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.QUICK_STEP.get())
    );

    public static final DeferredMoveset HOOKCLAWS_DUAL = REGISTRY.registerMoveset("hookclaws_dual", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.HOOKCLAWS_AUTO1,
                    DawnDayAnimations.HOOKCLAWS_AUTO2,
                    DawnDayAnimations.HOOKCLAWS_AUTO3,
                    DawnDayAnimations.HOOKCLAWS_AUTO4,
                    DawnDayAnimations.HOOKCLAWS_DASH,
                    DawnDayAnimations.HOOKCLAWS_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.HOOKCLAWS_IDLE)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.HOOKCLAWS_GUARD)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.HOOKCLAWS_WALK)
            .setPassiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.BEAST_EYE.get())
    );

    public static final DeferredMoveset NIGHTINGALE = REGISTRY.registerMoveset("nightingale", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.NIGHTINGALE_AUTO1,
                    DawnDayAnimations.NIGHTINGALE_AUTO2,
                    DawnDayAnimations.NIGHTINGALE_AUTO3,
                    DawnDayAnimations.NIGHTINGALE_AUTO4,
                    DawnDayAnimations.NIGHTINGALE_DASH_NEW,
                    DawnDayAnimations.NIGHTINGALE_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.NIGHTINGALE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_SPEAR)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
            .addLivingMotionModifier(LivingMotions.DEATH, QoLMiscAnimations.DEATH_SOUL1)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.POLEBLADE_GUARD)
            .setPassiveSkill(DawnDaySkills.NIGHT_RITUAL_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SUPREME_LIGHTNING.get())
    );

    public static final DeferredMoveset GRIMM = REGISTRY.registerMoveset("grimm", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.GRIMM_AUTO1,
                    DawnDayAnimations.GRIMM_AUTO2,
                    DawnDayAnimations.GRIMM_AUTO3,
                    DawnDayAnimations.GRIMM_AUTO4,
                    DawnDayAnimations.GRIMM_DASH,
                    DawnDayAnimations.GRIMM_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.GRIMM_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.DEATH, QoLMiscAnimations.DEATH_SOUL1)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.GREATSWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.TREMEDEOUS_RETALIATION.get())
    );

    public static final DeferredMoveset SCYTHE = REGISTRY.registerMoveset("scythe", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.SCYTHE_AUTO1,
                    DawnDayAnimations.SCYTHE_AUTO2,
                    DawnDayAnimations.SCYTHE_AUTO3,
                    DawnDayAnimations.SCYTHE_AUTO4,
                    DawnDayAnimations.GRIMM_DASH,
                    DawnDayAnimations.GRIMM_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.SCYTHE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.IUDEX_HALBERD_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.IUDEX_HALBERD_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GREATER_HARVEST.get())
    );

    public static final DeferredMoveset HORUS_FANG = REGISTRY.registerMoveset("horus_fang", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.HORUS_AUTO1,
                    DawnDayAnimations.HORUS_AUTO2,
                    DawnDayAnimations.HORUS_AUTO3,
                    DawnDayAnimations.HORUS_AUTO4,
                    DawnDayAnimations.RUSTY_AXE_ATTACK2,
                    DawnDayAnimations.RUSTY_AXE_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.HORUS_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.HORUS_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.SHARP_STABS.get())
    );

    public static final DeferredMoveset GLORIA = REGISTRY.registerMoveset("gloria", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.GLORIA_AUTO1,
                    DawnDayAnimations.GLORIA_AUTO2,
                    DawnDayAnimations.GLORIA_AUTO3,
                    DawnDayAnimations.GLORIA_AUTO4,
                    DawnDayAnimations.GLORIA_DASH,
                    DawnDayAnimations.GLORIA_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.GLORIA_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.IRON_FIST_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.GLORIA_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GLORIA_MAXIMA.get())
    );

    public static final DeferredMoveset REVENANT = REGISTRY.registerMoveset("revenant", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.REVENANT_AUTO1,
                    DawnDayAnimations.REVENANT_AUTO2,
                    DawnDayAnimations.REVENANT_AUTO3,
                    DawnDayAnimations.REVENANT_AUTO4,
                    DawnDayAnimations.RUSTY_AXE_DASH,
                    DawnDayAnimations.GRIMM_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.REVENANT_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.REVENANT_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.GREATSWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.BRUTAL_DASH.get())
    );

    public static final DeferredMoveset TWINBLADE = REGISTRY.registerMoveset("twinblade", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.TWINBLADE_AUTO1,
                    DawnDayAnimations.TWINBLADE_AUTO2,
                    DawnDayAnimations.TWINBLADE_AUTO3,
                    DawnDayAnimations.TWINBLADE_AUTO4,
                    DawnDayAnimations.TWINBLADE_AUTO5,
                    DawnDayAnimations.TWINBLADE_DASH,
                    DawnDayAnimations.TWINBLADE_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.TWINBLADE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.POLEBLADE_GUARD)
            .setPassiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.BOLD_CONFIDENCE.get())
    );

    public static final DeferredMoveset RUSTY_AXE = REGISTRY.registerMoveset("rusty_axe", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.RUSTY_AXE_ATTACK1,
                    DawnDayAnimations.RUSTY_AXE_ATTACK2,
                    DawnDayAnimations.RUSTY_AXE_ATTACK3,
                    DawnDayAnimations.RUSTY_AXE_ATTACK4,
                    DawnDayAnimations.RUSTY_AXE_DASH,
                    DawnDayAnimations.RUSTY_AXE_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.RUSTY_AXE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.GREATSWORD_GUARD)
            .addInnateSkill((stack, patch) -> DawnDaySkills.TREMEDEOUS_RETALIATION.get())
    );

    public static final DeferredMoveset CRESCENDO = REGISTRY.registerMoveset("crescendo", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.CRESCENDO_AUTO1,
                    DawnDayAnimations.CRESCENDO_AUTO2,
                    DawnDayAnimations.CRESCENDO_AUTO3,
                    DawnDayAnimations.CRESCENDO_AUTO4,
                    DawnDayAnimations.CRESCENDO_DASH,
                    DawnDayAnimations.MILADY_ONEHAND_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.CRESCENDO_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SWORD_GUARD)
            .setPassiveSkill(DawnDaySkills.CRESCENDO_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.ANNULATION.get())
    );

    public static final DeferredMoveset BRONZE_SCYTHE = REGISTRY.registerMoveset("bronze_scythe", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.BRONZE_SCYTHE_ATTACK1,
                    DawnDayAnimations.BRONZE_SCYTHE_ATTACK2,
                    DawnDayAnimations.BRONZE_SCYTHE_ATTACK3,
                    DawnDayAnimations.BRONZE_SCYTHE_ATTACK4,
                    DawnDayAnimations.SCYTHE_AUTO3,
                    DawnDayAnimations.SCYTHE_AUTO4
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.BRONZE_SCYTHE_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.BRONZE_SCYTHE_WALK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.BRONZE_SCYTHE_RUN)
            .addLivingMotionModifier(LivingMotions.KNEEL, DawnDayAnimations.BRONZE_SCYTHE_KNEEL)
            .addLivingMotionModifier(LivingMotions.BLOCK, Animations.SPEAR_GUARD)
            .setPassiveSkill(DawnDaySkills.NEEDLE_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.GREATER_HARVEST.get())
    );

    public static final DeferredMoveset ATHENA = REGISTRY.registerMoveset("athena", () -> Moveset.builder()
            .addComboAttacks(
                    DawnDayAnimations.ATHENA_ATTACK1,
                    DawnDayAnimations.ATHENA_ATTACK2,
                    DawnDayAnimations.ATHENA_ATTACK3,
                    DawnDayAnimations.ATHENA_ATTACK4,
                    DawnDayAnimations.ATHENA_DASH,
                    DawnDayAnimations.ATHENA_AIRSLASH
            )
            .addLivingMotionModifier(LivingMotions.IDLE, DawnDayAnimations.ATHENA_IDLE)
            .addLivingMotionModifier(LivingMotions.WALK, DawnDayAnimations.ATHENA_WALK)
            .addLivingMotionModifier(LivingMotions.SNEAK, DawnDayAnimations.ATHENA_SNEAK)
            .addLivingMotionModifier(LivingMotions.RUN, DawnDayAnimations.ATHENA_RUN)
            .addLivingMotionModifier(LivingMotions.JUMP, DawnDayAnimations.ATHENA_JUMP)
            .addLivingMotionModifier(LivingMotions.KNEEL, DawnDayAnimations.ATHENA_KNEEL)
            .addLivingMotionModifier(LivingMotions.BLOCK, DawnDayAnimations.HORUS_GUARD)
            .setPassiveSkill(DawnDaySkills.ATHENA_PASSIVE)
            .addInnateSkill((stack, patch) -> DawnDaySkills.WISDOM_OF_ANCIENTS.get())
    );
}
