package net.dawn_day.skill;


import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.gameasset.animation.DawnDayAnimations;

import java.util.Set;

import net.dawn_day.client.sound.DawnDaySounds;
import net.dawn_day.gameasset.animation.QoLMiscAnimations;
import net.dawn_day.skill.dodge.HeatedStepsSkill;
import net.dawn_day.skill.guard.HonorGuardSkill;
import net.dawn_day.skill.identity.DevotionSkill;
import net.dawn_day.skill.identity.GorgedBulwarkSkill;
import net.dawn_day.skill.identity.RedemptionSkill;
import net.dawn_day.skill.identity.bull_force.BullForceSkill;
import net.dawn_day.skill.identity.sanctuary.SanctuarySkill;
import net.dawn_day.skill.mover.AirDashSkill;
import net.dawn_day.skill.passive.*;
import net.dawn_day.skill.passive.unstoppable.UnstoppableSkill;
import net.dawn_day.skill.stances.WingStanceSkill;
import net.dawn_day.skill.weapon_innate.*;
import net.dawn_day.skill.weapon_passive.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackPhaseProperty;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import yesman.epicfight.registry.EpicFightRegistries;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.registry.entries.EpicFightSounds;
import yesman.epicfight.registry.entries.EpicFightParticles;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.dodge.DodgeSkill;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.skill.weaponinnate.SimpleWeaponInnateSkill;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;
import yesman.epicfight.world.damagesource.EpicFightDamageTypeTags;
import yesman.epicfight.world.damagesource.ExtraDamageInstance;
import yesman.epicfight.world.damagesource.StunType;

public class DawnDaySkills {

    public static final DeferredRegister<Skill> REGISTRY = DeferredRegister.create(EpicFightRegistries.Keys.SKILL, EpicFightDawnDay.MODID);

    public static final DeferredHolder<Skill, Skill> DEVOTION = REGISTRY.register("devotion", key ->
            PassiveSkill.createPassiveBuilder(DevotionSkill::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.IDENTITY)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> BULL_FORCE = REGISTRY.register("bull_force", key ->
            PassiveSkill.createPassiveBuilder(BullForceSkill::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.IDENTITY)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> HONOR_GUARD = REGISTRY.register("honor_guard", key ->
            HonorGuardSkill.createHonorGuardBuilder(HonorGuardSkill::new)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> DIVINE_PUNISHMENT = REGISTRY.register("divine_punishment", key ->
            PassiveSkill.createPassiveBuilder(DivinePunishmentSkill::new)
                            .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> SANCTUARY = REGISTRY.register("sanctuary", key ->
            PassiveSkill.createPassiveBuilder(SanctuarySkill::new)
                        .setCategory(SkillCategories.IDENTITY)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> CORTISOL = REGISTRY.register("cortisol", key ->
            PassiveSkill.createPassiveBuilder(CortisolSkill::new)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> CRESCENDO_PASSIVE = REGISTRY.register("crescendo_passive", key ->
            PassiveSkill.createPassiveBuilder(CrescendoSkill::new)
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> NEEDLE_PASSIVE = REGISTRY.register("needle_passive", key ->
            PassiveSkill.createPassiveBuilder(CrumblingStrikeSkill::new)
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> ATHENA_PASSIVE = REGISTRY.register("athena_passive", key ->
            PassiveSkill.createPassiveBuilder(AthenaSkill::new)
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> ANNULATION = REGISTRY.register("annulation", key ->
            WeaponInnateSkill.createWeaponInnateBuilder(AnnullationSkill::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.WEAPON_INNATE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> WISDOM_OF_ANCIENTS = REGISTRY.register("wisdom_of_the_ancients", key ->
            WeaponInnateSkill.createWeaponInnateBuilder(WisdomOfTheAncientsSkill::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.WEAPON_INNATE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> OUTLASTING = REGISTRY.register("outlasting", key ->
            PassiveSkill.createPassiveBuilder(OutlastingSkill::new)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> FINAL_STRENGTH = REGISTRY.register("final_strength", key ->
            PassiveSkill.createPassiveBuilder(FinalStrengthSkill::new)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> RECIPROCAL = REGISTRY.register("reciprocal", key ->
            PassiveSkill.createPassiveBuilder(ReciprocalSkill::new)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> GORGED_BULWARK = REGISTRY.register("gorged_bulwark", key ->
            PassiveSkill.createPassiveBuilder(GorgedBulwarkSkill::new).setCategory(SkillCategories.IDENTITY)
                        .setResource(Skill.Resource.COOLDOWN)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> HEAD_KNOCKER = REGISTRY.register("head_knocker", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.HEAD_KNOCKER)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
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
        
                    .build(key));

    public static final DeferredHolder<Skill, Skill> SHARP_STABS = REGISTRY.register("sharp_stabs", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.SHARP_STABS)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
        
                    .build(key));

    public static final DeferredHolder<Skill, Skill> BOLD_CONFIDENCE = REGISTRY.register("bold_confidence", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.BOLD_CONFIDENCE)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
        
                    .build(key));

    public static final DeferredHolder<Skill, Skill> TORNADO = REGISTRY.register("tornado", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.TORNADO)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
        
                    .build(key));

    public static final DeferredHolder<Skill, Skill> GREATER_HARVEST = REGISTRY.register("greater_harvest", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.GREATER_HARVEST)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(6.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(10.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
        
                    .build(key));

    public static final DeferredHolder<Skill, Skill> BEAST_EYE = REGISTRY.register("beast_eye", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.BEAST_EYE)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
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
        
                    .build(key));

    public static final DeferredHolder<Skill, Skill> CHAMPIONS_MIGHT = REGISTRY.register("champions_might", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.CHAMPIONS_MIGHT)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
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
        
                    .build(key));

    public static final DeferredHolder<Skill, Skill> GENTLE_NUDGE = REGISTRY.register("gentle_nudge", key ->
            SkullRuptureSkill.createSimpleWeaponInnateBuilder(SkullRuptureSkill::new)
                    .setAnimations(DawnDayAnimations.MILADY_KNUCKLE_INNATE)
                    .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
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
                    .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> KNAUFSCHLAG = REGISTRY.register("knaufschlag", key ->
            SkullRuptureSkill.createSimpleWeaponInnateBuilder(SkullRuptureSkill::new)
                .setAnimations(DawnDayAnimations.KNAUFSCHLAG)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.AIR_BURST)
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.setter(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(0.01F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(8.0F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> SUPREME_LIGHTNING = REGISTRY.register("supreme_lightning", key ->
            SupremeLightning.createSimpleWeaponInnateBuilder(SupremeLightning::new)
                .setAnimations(DawnDayAnimations.SUPREME_LIGHTNING)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(5.5F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT.create()))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> INCISURA_VITREA = REGISTRY.register("incisura_vitrea", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.INCISURA_VITREA)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(15.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(4.2F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.8F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> PIERCING_STRIKE = REGISTRY.register("piercing_strike", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.PIERCING_STRIKE)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.8F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(60.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> GROUNDSLAM = REGISTRY.register("groundslam", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.GROUNDSLAM)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(10.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(40.0F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> SKULL_RUPTURE = REGISTRY.register("skull_rupture", key ->
            SkullRuptureSkill.createSimpleWeaponInnateBuilder(SkullRuptureSkill::new)
                .setAnimations(DawnDayAnimations.SKULL_RUPTURE)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.HIT_BLUNT)
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(20.5F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> PIERCING_FANG = REGISTRY.register("piercing_fang", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.PIERCING_FANG)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.piercing_fang.get())
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> IMPAILING_THRUST = REGISTRY.register("impailing_thrust", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.IMPAILING_THRUST)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(30.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> SPEARING_STRIKE = REGISTRY.register("spearing_strike", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.SPEARING_STRIKE)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(3.0f))
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> FURIOUS_CUT = REGISTRY.register("furious_cut", key ->
            FuriousCutSkill.createSimpleWeaponInnateBuilder(FuriousCutSkill::new)
                .setAnimations(DawnDayAnimations.FURIOUS_CUT)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(30.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.6F))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> QUICK_RUSH = REGISTRY.register("quick_rush", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.QUICK_RUSH)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(1.0F))
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(20.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.8F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> WINGSTANCE = REGISTRY.register("wingstance", key ->
            WingStanceSkill.createBuilder(WingStanceSkill::new)
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> WHIRLWIND = REGISTRY.register("whirlwind", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.WHIRLWIND)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_HIT.get())
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(33.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.4F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> SPINNING_SHADOW = REGISTRY.register("spinning_shadow", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.SPINNING_SHADOW)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.5F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> BRUTAL_DASH = REGISTRY.register("brutal_dash", key ->
            SkullRuptureSkill.createSimpleWeaponInnateBuilder(SkullRuptureSkill::new)
                .setAnimations(DawnDayAnimations.BRUTAL_DASH)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.setter(0.05F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.FINISHER))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.EXECUTION))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(5.5F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> POWERFUL_KICK = REGISTRY.register("powerful_kick", key ->
            SkullRuptureSkill.createSimpleWeaponInnateBuilder(SkullRuptureSkill::new)
                .setAnimations(DawnDayAnimations.POWERFUL_KICK)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.25F))
                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.NEUTRALIZE)
                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.FINISHER))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.EXECUTION))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(33.0F))
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(5.5F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> WILD_STRIKES = REGISTRY.register("wild_strikes", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.WILD_STRIKES)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(2.5F))
                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.adder(25.0F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> WILD_STRIKES_DUAL = REGISTRY.register("wild_strikes_dual", key ->
            SimpleWeaponInnateSkill.createSimpleWeaponInnateBuilder(SimpleWeaponInnateSkill::new)
                .setAnimations(DawnDayAnimations.WILD_STRIKES_DUAL)
                .setCategory(SkillCategories.WEAPON_INNATE).newProperty()
                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.multiplier(1.5F))
                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50F))
                .addProperty(AttackPhaseProperty.EXTRA_DAMAGE, Set.of(ExtraDamageInstance.SWEEPING_EDGE_ENCHANTMENT
                        .create())).addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                    .build(key));

    public static final DeferredHolder<Skill, Skill> SEPUKKU = REGISTRY.register("sepukku", key ->
            Sepukku.createWeaponInnateBuilder(Sepukku::new)
                        .setCategory(SkillCategories.WEAPON_INNATE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> QUICK_STEP = REGISTRY.register("quick_step", key ->
            Quickstep.createWeaponInnateBuilder(Quickstep::new)
                        .setCategory(SkillCategories.WEAPON_INNATE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> TREMEDEOUS_RETALIATION = REGISTRY.register("tremedeous_retaliation", key ->
            TremedeousRetaliationSkill.createWeaponInnateBuilder(TremedeousRetaliationSkill::new)
                        .setCategory(SkillCategories.WEAPON_INNATE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> REDEMPTION = REGISTRY.register("redemption", key ->
            PassiveSkill.createPassiveBuilder(RedemptionSkill::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.IDENTITY)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> BLOOD_DANCE = REGISTRY.register("blood_dance", key ->
            WeaponInnateSkill.createWeaponInnateBuilder(BloodDanceSkill::new)
                        .setCategory(SkillCategories.WEAPON_INNATE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> GLORIA_MAXIMA = REGISTRY.register("gloria_maxima", key ->
            WeaponInnateSkill.createWeaponInnateBuilder(GloriaMaximaSkill::new)
                        .setCategory(SkillCategories.WEAPON_INNATE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> RIPOSTE = REGISTRY.register("riposte", key ->
            PassiveSkill.createPassiveBuilder(Riposte::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> UNSTOPPABLE = REGISTRY.register("unstoppable", key ->
            PassiveSkill.createPassiveBuilder(UnstoppableSkill::new)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> RAPID_RETREAT = REGISTRY.register("rapid_retreat", key ->
            PassiveSkill.createPassiveBuilder(RapidRetreatSkill::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> AIR_DASH = REGISTRY.register("air_dash", key ->
            PassiveSkill.createMoverBuilder(AirDashSkill::new)
                        .setResource(Skill.Resource.STAMINA)
                        .setCategory(SkillCategories.MOVER)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> HEATED_STEPS = REGISTRY.register("heated_steps", key ->
            DodgeSkill.createDodgeBuilder(HeatedStepsSkill::new)
                        .setAnimations(QoLMiscAnimations.HEATED_STEP_FORWARD, QoLMiscAnimations.HEATED_STEP_BACKWARD)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> RESTOCKING = REGISTRY.register("restocking", key ->
            PassiveSkill.createPassiveBuilder(RestockingSkill::new)
                        .setResource(Skill.Resource.COOLDOWN)
                        .setCategory(SkillCategories.PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> NIGHT_RITUAL_PASSIVE = REGISTRY.register("night_ritual_passive", key ->
            PassiveSkill.createPassiveBuilder(NightRitualDaggerPassive::new)
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> BLOOD_LOSS_PASSIVE = REGISTRY.register("blood_loss_passive", key ->
            PassiveSkill.createPassiveBuilder(BloodLossPassive::new)
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                    .build(key));

    public static final DeferredHolder<Skill, Skill> BLOOD_RITUAL_PASSIVE = REGISTRY.register("blood_ritual_passive", key ->
            PassiveSkill.createPassiveBuilder(BloodRitualDaggerPassive::new)
                        .setCategory(SkillCategories.WEAPON_PASSIVE)
                    .build(key));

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
}
