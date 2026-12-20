package net.dawn_day.skill;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.skill.dodge.HeatedStepsSkill;
import net.dawn_day.skill.identity.DevotionSkill;
import net.dawn_day.skill.identity.sanctuary.SanctuarySkill;
import net.dawn_day.skill.passive.CortisolSkill;
import net.dawn_day.skill.passive.RapidRetreatSkill;
import net.dawn_day.skill.passive.RestockingSkill;
import net.dawn_day.skill.passive.Riposte;
import net.dawn_day.skill.passive.unstoppable.UnstoppableSkill;
import net.dawn_day.skill.stances.WingStanceSkill;
import net.dawn_day.skill.weapon_innate.AnnullationSkill;
import net.dawn_day.skill.weapon_innate.WisdomOfTheAncientsSkill;
import net.dawn_day.skill.weapon_passive.CrescendoSkill;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import yesman.epicfight.registry.EpicFightRegistries;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.main.EpicFightMod;
import yesman.epicfight.skill.SkillDataKey;

public class DawnDaySkillDataKeys {

    private DawnDaySkillDataKeys() {}

    public static final DeferredRegister<SkillDataKey<?>> DATA_KEYS = DeferredRegister.create(EpicFightRegistries.Keys.SKILL_DATA_KEY, EpicFightDawnDay.MODID);


    private static <T> DeferredHolder<SkillDataKey<?>, SkillDataKey<T>> register(String name, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, T defaultValue, boolean syncToTrackingPlayers, Class<? extends Skill>... skillClasses) {
        return DATA_KEYS.register(name, () -> SkillDataKey.createSkillDataKey(codec, defaultValue, syncToTrackingPlayers, skillClasses));
    }

    private static <T> DeferredHolder<SkillDataKey<?>, SkillDataKey<T>> register(String name, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, T defaultValue, Class<? extends Skill>... skillClasses) {
        return register(name, codec, defaultValue, false, skillClasses);
    }

    // Heated Steps
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> HEATED_STEPS_TIER = register("heated_steps_tier", ByteBufCodecs.INT, 0, true, HeatedStepsSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> HEATED_STEPS_RESULT = register("heated_steps_result", ByteBufCodecs.INT, -1, HeatedStepsSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> HEATED_STEPS_RESULT_UNTIL = register("heated_steps_result_until", ByteBufCodecs.INT, 0, HeatedStepsSkill.class);

    // Unstoppable
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> UNSTOPPABLE_STACKS = register("unstoppable_stacks", ByteBufCodecs.INT, 0, UnstoppableSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> UNSTOPPABLE_CAP = register("unstoppable_cap", ByteBufCodecs.INT, 3, UnstoppableSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> UNSTOPPABLE_COOLDOWN = register("unstoppable_cooldown", ByteBufCodecs.INT, 0, UnstoppableSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Double>> UNSTOPPABLE_REGENERATION = register("unstoppable_regeneration", ByteBufCodecs.DOUBLE, 0D, UnstoppableSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> UNSTOPPABLE_AMBIENT_DELAY = register("unstoppable_ambient_delay", ByteBufCodecs.INT, 0, UnstoppableSkill.class);

    // Wing Stance
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Boolean>> SPECIAL_STANCE_ACTIVATE = register("special_stance_active", ByteBufCodecs.BOOL, false, true, WingStanceSkill.class);

    // Cortisol
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> CORTISOL_STRESS = register("cortisol_stress", ByteBufCodecs.INT, 0, CortisolSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> CORTISOL_IDLE = register("cortisol_idle", ByteBufCodecs.INT, 0, CortisolSkill.class);

    // Iron Will (Riposte)
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> IRON_WILL_STACKS = register("iron_will_stacks", ByteBufCodecs.INT, 0, Riposte.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Float>> IRON_WILL_DAMAGE = register("iron_will_damage", ByteBufCodecs.FLOAT, 0.0F, Riposte.class);

    // Restocking
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> RESTOCKING_COOLDOWN = register("restocking_cooldown", ByteBufCodecs.INT, 0, RestockingSkill.class);

    // Crescendo
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> CRESCENDO_DAMAGE = register("crescendo_damage", ByteBufCodecs.INT, 0, CrescendoSkill.class);

    // Annullation
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> ANNULLATION_TICKS = register("annullation_ticks", ByteBufCodecs.INT, 0, AnnullationSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> ANNULLATION_COOLDOWN = register("annullation_cooldown", ByteBufCodecs.INT, 0, AnnullationSkill.class);

    // Rapid Retreat
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Boolean>> RAPID_RETREAT_ACTIVE = register("rapid_retreat_active", ByteBufCodecs.BOOL, false, RapidRetreatSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> RAPID_RETREAT_COOLDOWN = register("rapid_retreat_cooldown", ByteBufCodecs.INT, 0, RapidRetreatSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> RAPID_RETREAT_DURATION = register("rapid_retreat_duration", ByteBufCodecs.INT, 0, RapidRetreatSkill.class);

    // Whisdom of Ancients

    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> WISDOM_TICKS =
            DATA_KEYS.register("wisdom_ticks", () ->
                    SkillDataKey.createSkillDataKey(ByteBufCodecs.INT, 0, false, WisdomOfTheAncientsSkill.class));

    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> WISDOM_COOLDOWN =
            DATA_KEYS.register("wisdom_cooldown", () ->
                    SkillDataKey.createSkillDataKey(ByteBufCodecs.INT, 0, false, WisdomOfTheAncientsSkill.class));

    // Devotion
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> DEVOTION_MARKS = register("devotion_marks", ByteBufCodecs.INT, 0, DevotionSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Float>> DEVOTION_BONUS = register("devotion_bonus", ByteBufCodecs.FLOAT, 0.0F, DevotionSkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> DEVOTION_COOLDOWN = register("devotion_cooldown", ByteBufCodecs.INT, 0, DevotionSkill.class);
    // Sanctuary
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> SANCTUARY_TICKS = register("sanctuary_ticks", ByteBufCodecs.INT, 0, SanctuarySkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> SANCTUARY_CAST = register("sanctuary_cast", ByteBufCodecs.INT, 0, SanctuarySkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> SANCTUARY_COOLDOWN = register("sanctuary_cooldown", ByteBufCodecs.INT, 0, SanctuarySkill.class);
    public static final DeferredHolder<SkillDataKey<?>, SkillDataKey<Integer>> SANCTUARY_COMBAT = register("sanctuary_combat", ByteBufCodecs.INT, 0, SanctuarySkill.class);
}