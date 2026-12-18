package net.epicfight_dd.skill;


import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.gameasset.animation.DawnDayAnimations;

import java.util.Set;

import net.epicfight_dd.client.sound.DawnDaySounds;
import net.epicfight_dd.gameasset.animation.QoLMiscAnimations;
import net.epicfight_dd.skill.dodge.HeatedStepsSkill;
import net.epicfight_dd.skill.guard.HonorGuardSkill;
import net.epicfight_dd.skill.identity.DevotionSkill;
import net.epicfight_dd.skill.identity.GorgedBulwarkSkill;
import net.epicfight_dd.skill.identity.RedemptionSkill;
import net.epicfight_dd.skill.identity.bull_force.BullForceSkill;
import net.epicfight_dd.skill.identity.sanctuary.SanctuarySkill;
import net.epicfight_dd.skill.mover.AirDashSkill;
import net.epicfight_dd.skill.passive.*;
import net.epicfight_dd.skill.passive.unstoppable.UnstoppableSkill;
import net.epicfight_dd.skill.stances.WingStanceSkill;
import net.epicfight_dd.skill.weapon_innate.*;
import net.epicfight_dd.skill.weapon_passive.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackPhaseProperty;
import yesman.epicfight.api.forgeevent.SkillBuildEvent;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.particle.EpicFightParticles;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.dodge.DodgeSkill;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.skill.weaponinnate.SimpleWeaponInnateSkill;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;
import yesman.epicfight.world.damagesource.EpicFightDamageTypeTags;
import yesman.epicfight.world.damagesource.ExtraDamageInstance;
import yesman.epicfight.world.damagesource.StunType;

@EventBusSubscriber(
        modid = EpicFightDawnDay.MODID,
        bus = Bus.MOD
)
public class DawnDaySkills {



    // IDENTITY

    public static Skill BULL_FORCE;
    public static Skill DEVOTION;
    public static Skill REDEMPTION;
    public static Skill SANCTUARY;
    public static Skill GORGED_BULWARK;

    // GUARD

    public static Skill HONOR_GUARD;

    // DODGE

    public static Skill HEATED_STEPS;
    // MOVER

    public static Skill AIR_DASH;

    // PASSIVE

    public static Skill CORTISOL;
    public static Skill RIPOSTE;
    public static Skill RECIPROCAL;
    public static Skill FINAL_STRENGTH;
    public static Skill OUTLASTING;
    public static Skill DIVINE_PUNISHMENT;
    public static Skill RAPID_RETREAT;
    public static Skill UNSTOPPABLE;
    public static Skill RESTOCKING;

    // WEAPON PASSIVE
    public static Skill ATHENA_PASSIVE;
    public static Skill NEEDLE_PASSIVE;
    public static Skill BLOOD_LOSS_PASSIVE;
    public static Skill CRESCENDO_PASSIVE;
    public static Skill NIGHT_RITUAL_PASSIVE;
    public static Skill BLOOD_RITUAL_PASSIVE;

    // WEAPON INNATE
    public static Skill WISDOM_OF_ANCIENTS;
    public static Skill BEAST_EYE;
    public static Skill BOLD_CONFIDENCE;
    public static Skill ANNULATION;
    public static Skill SUPREME_LIGHTNING;
    public static Skill GLORIA_MAXIMA;
    public static Skill GENTLE_NUDGE;
    public static Skill BLOOD_DANCE;
    public static Skill PIERCING_FANG;
    public static Skill SPEARING_STRIKE;
    public static Skill FURIOUS_CUT;
    public static Skill GREATER_HARVEST;
    public static Skill SHARP_STABS;
    public static Skill KNAUFSCHLAG;
    public static Skill TORNADO;
    public static Skill WINGSTANCE;
    public static Skill TREMEDEOUS_RETALIATION;
    public static Skill SKULL_RUPTURE;
    public static Skill HEAD_KNOCKER;
    public static Skill QUICK_RUSH;
    public static Skill QUICK_STEP;
    public static Skill WHIRLWIND;
    public static Skill IMPAILING_THRUST;
    public static Skill SPINNING_SHADOW;
    public static Skill BRUTAL_DASH;
    public static Skill GROUNDSLAM;
    public static Skill INCISURA_VITREA;
    public static Skill WILD_STRIKES;
    public static Skill WILD_STRIKES_DUAL;
    public static Skill CHAMPIONS_MIGHT;
    public static Skill SEPUKKU;
    public static Skill PIERCING_STRIKE;
    public static Skill POWERFUL_KICK;



    @SubscribeEvent
    public static void buildSkillEvent(SkillBuildEvent build){
        SkillBuildEvent.ModRegistryWorker modRegistry = build.createRegistryWorker(EpicFightDawnDay.MODID);

        DEVOTION = modRegistry.build("devotion", DevotionSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.IDENTITY));

        BULL_FORCE = modRegistry.build("bull_force", BullForceSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.IDENTITY));
        HONOR_GUARD = modRegistry.build("honor_guard", HonorGuardSkill::new,
                HonorGuardSkill.createHonorGuardBuilder());

        DIVINE_PUNISHMENT = modRegistry.build("divine_punishment", DivinePunishmentSkill::new,
                    PassiveSkill.createPassiveBuilder()
                            .setCategory(SkillCategories.PASSIVE));

        SANCTUARY = modRegistry.build("sanctuary", SanctuarySkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.IDENTITY));

        CORTISOL = modRegistry.build("cortisol", CortisolSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.PASSIVE));

        CRESCENDO_PASSIVE = modRegistry.build("crescendo_passive", CrescendoSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.WEAPON_PASSIVE));

        NEEDLE_PASSIVE = modRegistry.build("needle_passive", CrumblingStrikeSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.WEAPON_PASSIVE));

        ATHENA_PASSIVE = modRegistry.build("athena_passive", AthenaSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.WEAPON_PASSIVE));

        ANNULATION = modRegistry.build("annulation", AnnullationSkill::new,
                WeaponInnateSkill.createWeaponInnateBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.WEAPON_INNATE));

        WISDOM_OF_ANCIENTS = modRegistry.build("wisdom_of_the_ancients", WisdomOfTheAncientsSkill::new,
                WeaponInnateSkill.createWeaponInnateBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.WEAPON_INNATE));

        OUTLASTING = modRegistry.build("outlasting", OutlastingSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.PASSIVE));

        FINAL_STRENGTH = modRegistry.build("final_strength", FinalStrengthSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.PASSIVE));

        RECIPROCAL = modRegistry.build("reciprocal", ReciprocalSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.PASSIVE));

        GORGED_BULWARK = modRegistry.build("gorged_bulwark", GorgedBulwarkSkill::new,
                PassiveSkill.createPassiveBuilder().setCategory(SkillCategories.IDENTITY)
                        .setResource(Skill.Resource.COOLDOWN));


        WeaponInnateSkill headknock = modRegistry.build("head_knocker", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.HEAD_KNOCKER)
                .setCategory(SkillCategories.WEAPON_INNATE));
        headknock.newProperty()

                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(6.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(40.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(6.7F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.9F))
                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.KNOCKDOWN)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.EXECUTION))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
        ;
        HEAD_KNOCKER = headknock;

        WeaponInnateSkill sharpstabs = modRegistry.build("sharp_stabs", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.SHARP_STABS)
                .setCategory(SkillCategories.WEAPON_INNATE));
        sharpstabs.newProperty()

                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
        ;
        SHARP_STABS = sharpstabs;

        WeaponInnateSkill boldConfidence = modRegistry.build("bold_confidence", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.BOLD_CONFIDENCE)
                .setCategory(SkillCategories.WEAPON_INNATE));
        boldConfidence.newProperty()

                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
        ;
        BOLD_CONFIDENCE = boldConfidence;

        WeaponInnateSkill tornado = modRegistry.build("tornado", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.TORNADO)
                .setCategory(SkillCategories.WEAPON_INNATE));
        tornado.newProperty()

                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
        ;
        TORNADO = tornado;

        WeaponInnateSkill greaterharvest = modRegistry.build("greater_harvest", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.GREATER_HARVEST)
                .setCategory(SkillCategories.WEAPON_INNATE));
        greaterharvest.newProperty()

                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(6.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(10.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
        ;
        GREATER_HARVEST = greaterharvest;


        WeaponInnateSkill beasteye = modRegistry.build("beast_eye", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.BEAST_EYE)
                .setCategory(SkillCategories.WEAPON_INNATE));
        beasteye.newProperty()

                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(6.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(80.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(3.6F))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.EXECUTION))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
        ;
        BEAST_EYE = beasteye;


        WeaponInnateSkill champmight = modRegistry.build("champions_might", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.CHAMPIONS_MIGHT)
                .setCategory(SkillCategories.WEAPON_INNATE));
        champmight.newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(6.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.61F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(70.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2.6F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
        ;
        CHAMPIONS_MIGHT = champmight;


            WeaponInnateSkill gentlenudge = modRegistry.build("gentle_nudge", SkullRuptureSkill::new, SkullRuptureSkill.createSimpleWeaponInnateBuilder()
                    .setAnimations(DawnDayAnimations.MILADY_KNUCKLE_INNATE)
                    .setCategory(SkillCategories.WEAPON_INNATE));
            gentlenudge.newProperty()
                    .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.HIT_BLUNT)
                    .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(2.0F))
                    .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(0.01F))
                    .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
                    .addProperty(AttackPhaseProperty.HIT_SOUND, DawnDaySounds.poise_break.get())
                    .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(6.6F))
                    .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
                    .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                    .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                    .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                    .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
            GENTLE_NUDGE = gentlenudge;

        WeaponInnateSkill knaufschlag = modRegistry.build("knaufschlag", SkullRuptureSkill::new, SkullRuptureSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.KNAUFSCHLAG)
                .setCategory(SkillCategories.WEAPON_INNATE));
        knaufschlag.newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.AIR_BURST)
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(0.01F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(8.0F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        KNAUFSCHLAG = knaufschlag;
/*
        WeaponInnateSkill blooddance = modRegistry.build("blood_dance", SimpleWeaponInnateSkill::new, SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.BLOOD_DANCE)
                .setCategory(SkillCategories.WEAPON_INNATE));
        blooddance.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(6.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        BLOOD_DANCE = blooddance;

 */
        WeaponInnateSkill SUPREMELIGHTNING = modRegistry.build("supreme_lightning",SupremeLightning::new,SupremeLightning.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.SUPREME_LIGHTNING)
                .setCategory(SkillCategories.WEAPON_INNATE));
        SUPREMELIGHTNING.newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(5.5F))

                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT.create()))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        SUPREME_LIGHTNING = SUPREMELIGHTNING;


        WeaponInnateSkill incivi = modRegistry.build("incisura_vitrea",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.INCISURA_VITREA)
                .setCategory(SkillCategories.WEAPON_INNATE));
        incivi.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(15.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(4.2F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.8F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        INCISURA_VITREA = incivi;

        WeaponInnateSkill piercingstrike = modRegistry.build("piercing_strike",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.PIERCING_STRIKE)
                .setCategory(SkillCategories.WEAPON_INNATE));
        piercingstrike.newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.8F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(60.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        PIERCING_STRIKE = piercingstrike;


        WeaponInnateSkill groundslam = modRegistry.build("groundslam",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.GROUNDSLAM)
                .setCategory(SkillCategories.WEAPON_INNATE));
        groundslam.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(10.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(40.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        GROUNDSLAM = groundslam;


        WeaponInnateSkill skullrupture = modRegistry.build("skull_rupture",
                SkullRuptureSkill::new, SkullRuptureSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.SKULL_RUPTURE)
                .setCategory(SkillCategories.WEAPON_INNATE));
        skullrupture.newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.HIT_BLUNT)
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(20.5F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        SKULL_RUPTURE = skullrupture;

        WeaponInnateSkill piercingfang = modRegistry.build("piercing_fang",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.PIERCING_FANG)
                .setCategory(SkillCategories.WEAPON_INNATE));
        piercingfang.newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.piercing_fang.get())
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        PIERCING_FANG = piercingfang;

        WeaponInnateSkill impailingthrust = modRegistry.build("impailing_thrust",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.IMPAILING_THRUST)
                .setCategory(SkillCategories.WEAPON_INNATE));
        impailingthrust.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(30.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        IMPAILING_THRUST = impailingthrust;

        WeaponInnateSkill spearingstrike = modRegistry.build("spearing_strike",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.SPEARING_STRIKE)
                .setCategory(SkillCategories.WEAPON_INNATE));
        spearingstrike.newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(3.0f))
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        SPEARING_STRIKE = spearingstrike;

        WeaponInnateSkill furiousCut = modRegistry.build("furious_cut", FuriousCutSkill::new, FuriousCutSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.FURIOUS_CUT)
                .setCategory(SkillCategories.WEAPON_INNATE));
        furiousCut.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(30.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F));
        FURIOUS_CUT = furiousCut;

        WeaponInnateSkill quickrush = modRegistry.build("quick_rush",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.QUICK_RUSH)
                .setCategory(SkillCategories.WEAPON_INNATE));
        quickrush.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.8F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));
        QUICK_RUSH = quickrush;

        WINGSTANCE = modRegistry.build("wingstance",
                WingStanceSkill::new, WingStanceSkill.createBuilder()
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                );

        WeaponInnateSkill whirlwind = modRegistry.build("whirlwind",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.WHIRLWIND)
                .setCategory(SkillCategories.WEAPON_INNATE));
        whirlwind.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_HIT.get())
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(33.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.4F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));

        WHIRLWIND = whirlwind;

        WeaponInnateSkill spinshadow = modRegistry.build("spinning_shadow",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.SPINNING_SHADOW)
                .setCategory(SkillCategories.WEAPON_INNATE));
        spinshadow.newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.5F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));

        SPINNING_SHADOW = spinshadow;

        WeaponInnateSkill brutaldash = modRegistry.build("brutal_dash",SkullRuptureSkill::new,SkullRuptureSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.BRUTAL_DASH)
                .setCategory(SkillCategories.WEAPON_INNATE));
        brutaldash.newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(0.05F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.FINISHER))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.EXECUTION))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(5.5F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));

        BRUTAL_DASH = brutaldash;

        WeaponInnateSkill powerfulkick = modRegistry.build("powerful_kick",SkullRuptureSkill::new,SkullRuptureSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.POWERFUL_KICK)
                .setCategory(SkillCategories.WEAPON_INNATE));
        powerfulkick.newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.25F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.FINISHER))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.EXECUTION))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(33.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(5.5F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));

        POWERFUL_KICK = powerfulkick;

        WeaponInnateSkill wildstrikes = modRegistry.build("wild_strikes",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.WILD_STRIKES)
                .setCategory(SkillCategories.WEAPON_INNATE));
        wildstrikes.newProperty()
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.adder(25.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));

        WILD_STRIKES = wildstrikes;

        WeaponInnateSkill wildstrikes_dual = modRegistry.build("wild_strikes_dual",SimpleWeaponInnateSkill::new,SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder()
                .setAnimations(DawnDayAnimations.WILD_STRIKES_DUAL)
                .setCategory(SkillCategories.WEAPON_INNATE));
        wildstrikes_dual.newProperty()
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.5F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE));

        WILD_STRIKES_DUAL = wildstrikes_dual;


        SEPUKKU = modRegistry.build("sepukku", Sepukku::new,
                Sepukku.createWeaponInnateBuilder()
                        .setCategory(SkillCategories.WEAPON_INNATE)
        );
        QUICK_STEP = modRegistry.build("quick_step", Quickstep::new,
                Quickstep.createWeaponInnateBuilder()
                        .setCategory(SkillCategories.WEAPON_INNATE)
        );
        TREMEDEOUS_RETALIATION = modRegistry.build("tremedeous_retaliation", TremedeousRetaliationSkill::new,
                TremedeousRetaliationSkill.createWeaponInnateBuilder()
                        .setCategory(SkillCategories.WEAPON_INNATE)
        );

        REDEMPTION = modRegistry.build("redemption", RedemptionSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.IDENTITY));

        BLOOD_DANCE = modRegistry.build("blood_dance", BloodDanceSkill::new,
                WeaponInnateSkill.createWeaponInnateBuilder()
                        .setCategory(SkillCategories.WEAPON_INNATE));

        GLORIA_MAXIMA = modRegistry.build("gloria_maxima", GloriaMaximaSkill::new,
                WeaponInnateSkill.createWeaponInnateBuilder()
                        .setCategory(SkillCategories.WEAPON_INNATE));


        RIPOSTE = modRegistry.build("riposte", Riposte::new,
                PassiveSkill.createPassiveBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.PASSIVE));

        UNSTOPPABLE = modRegistry.build("unstoppable", UnstoppableSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.PASSIVE));

        RAPID_RETREAT = modRegistry.build("rapid_retreat", RapidRetreatSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.PASSIVE));

        AIR_DASH = modRegistry.build("air_dash", AirDashSkill::new,
                PassiveSkill.createMoverBuilder()
                        .setResource(Skill.Resource.STAMINA)
                        .setCategory(SkillCategories.MOVER));

        HEATED_STEPS = modRegistry.build("heated_steps", HeatedStepsSkill::new,
                DodgeSkill.createDodgeBuilder()
                        .setAnimations(QoLMiscAnimations.HEATED_STEP_FORWARD, QoLMiscAnimations.HEATED_STEP_BACKWARD));

        RESTOCKING = modRegistry.build("restocking", RestockingSkill::new,
                PassiveSkill.createPassiveBuilder()
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.PASSIVE));

        NIGHT_RITUAL_PASSIVE = modRegistry.build("night_ritual_passive", NightRitualDaggerPassive::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.WEAPON_PASSIVE));

        BLOOD_LOSS_PASSIVE = modRegistry.build("blood_loss_passive", BloodLossPassive::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.WEAPON_PASSIVE));

        BLOOD_RITUAL_PASSIVE = modRegistry.build("blood_ritual_passive", BloodRitualDaggerPassive::new,
                PassiveSkill.createPassiveBuilder()
                        .setCategory(SkillCategories.WEAPON_PASSIVE));

    }


}
