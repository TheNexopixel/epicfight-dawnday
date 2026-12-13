package net.epicfight_dd.world.capabilities.item;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.gameasset.animation.*;
import net.epicfight_dd.client.sound.DawnDaySounds;
import net.epicfight_dd.skill.DawnDaySkills;
import net.epicfight_dd.skill.DawnDaySkillDataKeys;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.forgeevent.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.particle.EpicFightParticles;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCapability;


import java.util.function.Function;


@SuppressWarnings({"removal", "deprecation"})
@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DawnDayWeaponCapabilityPreset {


    public static final Function<Item, CapabilityItem.Builder> MILADY = (item) -> (CapabilityItem.Builder)
            WeaponCapability.builder()
            .category(DawnDayWeaponCategories.LIGHT_GREATSWORD)
            .styleProvider((pp) ->
                    {
                        if (pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.LIGHT_GREATSWORD) {
                            return CapabilityItem.Styles.TWO_HAND;
                        } else if (pp instanceof PlayerPatch<?> playerpatch && (playerpatch.getSkill(SkillSlots.WEAPON_PASSIVE).getDataManager().hasData(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE.get()) &&
                                playerpatch.getSkill(SkillSlots.WEAPON_PASSIVE).getDataManager().getDataValue(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE.get()))) {
                            return CapabilityItem.Styles.OCHS;
                        } else {
                            return CapabilityItem.Styles.ONE_HAND;
                        }

                    }

            )
            .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.LIGHT_GREATSWORD)
            .collider(DawnDayCollider.LIGHT_GREATSWORD)
                   .passiveSkill(DawnDaySkills.WINGSTANCE)

            .swingSound(DawnDaySounds.Milady_light_slash.get())
            .hitSound(EpicFightSounds.BLADE_HIT.get())
            .canBePlacedOffhand(true)
            .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.KNAUFSCHLAG)
            .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GENTLE_NUDGE)
            .innateSkill(CapabilityItem.Styles.OCHS, ip -> DawnDaySkills.FURIOUS_CUT)

            .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO1,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO2,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO3,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO4,
                    DawnDayAnimations.MILADY_ONEHAND_AUTO5,
                    DawnDayAnimations.MILADY_ONEHAND_DASH,
                    DawnDayAnimations.MILADY_ONEHAND_AIRSLASH)

            .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO1,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO2,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO3,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO4,
                    DawnDayAnimations.MILADY_SPECIAL_AUTO5,
                    DawnDayAnimations.MILADY_SPECIAL_DASH,
                    DawnDayAnimations.MILADY_DUAL_AIRSLASH
            )

            .newStyleCombo(CapabilityItem.Styles.OCHS,
                    WingStanceAnims.WINGSTANCE_ATTACK_1,
                    WingStanceAnims.WINGSTANCE_ATTACK_2,
                    WingStanceAnims.WINGSTANCE_ATTACK_3,
                    WingStanceAnims.WINGSTANCE_ATTACK_5,
                    WingStanceAnims.WINGSTANCE_DASH,
                    WingStanceAnims.WINGSTANCE_AIRSLASH
            )

            .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.MILADY_ONEHAND_IDLE)
            .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
            .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.MILADY_SPECIAL_IDLE)
            .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
            .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
            .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.LONGSWORD_GUARD)
            .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)

            .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.IDLE, WingStanceAnims.WING_STANCE_IDLE)
            .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.WALK, WingStanceAnims.WINGSTANCE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.RUN, WingStanceAnims.WINGSTANCE_RUN)
            .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.BLOCK, Animations.SWORD_GUARD);

    @SuppressWarnings("deprecation")
    public static final Function<Item, CapabilityItem.Builder> LIGHT_GREATSWORD = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.LIGHT_GREATSWORD)
                    .styleProvider((pp) ->
                            {
                                if (pp.getHoldingItemCapability(InteractionHand.OFF_HAND)
                                        .getWeaponCategory() == DawnDayWeaponCategories.LIGHT_GREATSWORD) {
                                    return CapabilityItem.Styles.TWO_HAND;
                                } else if (pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == CapabilityItem.WeaponCategories.SWORD ||
                                        pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.SICKLE){
                                    return CapabilityItem.Styles.OCHS;
                                } else {
                                    return CapabilityItem.Styles.ONE_HAND;
                                }

                            }

                    )
                    .collider(DawnDayCollider.LIGHT_GREATSWORD)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.PIERCING_STRIKE)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GENTLE_NUDGE)
                    .innateSkill(CapabilityItem.Styles.OCHS, ip -> DawnDaySkills.GENTLE_NUDGE)
                    .weaponCombinationPredicator((entityPatch) ->
                            EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.LIGHT_GREATSWORD ||
                                    EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == CapabilityItem.WeaponCategories.SWORD
                                    ||
                                    EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.SICKLE
                    )

                    .swingSound(DawnDaySounds.Milady_light_slash.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.MILADY_TWOHANDED_AUTO1,
                            DawnDayAnimations.MILADY_TWOHANDED_AUTO2,
                            DawnDayAnimations.MILADY_TWOHANDED_AUTO3,
                            DawnDayAnimations.MILADY_TWOHANDED_AUTO4,
                            DawnDayAnimations.MILADY_DASH_NEW,
                            DawnDayAnimations.MILADY_ONEHAND_AIRSLASH
                    )
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.MILADY_DUAL_AUTO1,
                            DawnDayAnimations.MILADY_DUAL_AUTO2,
                            DawnDayAnimations.MILADY_DUAL_AUTO3,
                            DawnDayAnimations.MILADY_DUAL_AUTO4,
                            DawnDayAnimations.MILADY_DUAL_AUTO5,
                            DawnDayAnimations.MILADY_DUAL_DASH,
                            DawnDayAnimations.MILADY_DUAL_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.OCHS,
                            DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT1,
                            DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT2,
                            DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT3,
                            DawnDayAnimations.LIGHTGREATSWORD_SWORD_ATT4,
                            DawnDayAnimations.MILADY_SPECIAL_AUTO1,
                            DawnDayAnimations.LIGHTGREATSWORD_SWORD_AIRSLASH)
                    .canBePlacedOffhand(true)

                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.IDLE, DawnDayAnimations.LIGHTGREATSWORD_SWORD_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.WALK, DawnDayAnimations.LIGHTGREATSWORD_SWORD_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.RUN, DawnDayAnimations.LIGHTGREATSWORD_SWORD_RUN)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.MILADY_DUAL_IS_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.MILADY_TWOHANDED_IS_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.MILADY_TWOHANDED_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD);


    public static final Function<Item, CapabilityItem.Builder> WAR_SICKLE = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.WARSICKLE)
                    .swingSound(DawnDaySounds.Milady_heavy_slash.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GREATER_HARVEST)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.WARSICKLE_AUTO1,
                            DawnDayAnimations.WARSICKLE_AUTO2,
                            DawnDayAnimations.WARSICKLE_AUTO3,
                            DawnDayAnimations.WARSICKLE_AUTO4,
                            DawnDayAnimations.NIGHTINGALE_DASH,
                            DawnDayAnimations.GRIMM_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.WARSICKLE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);

    public static final Function<Item, CapabilityItem.Builder> POLEBLADE = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.POLEBLADE)
                    .passiveSkill(DawnDaySkills.BLOOD_RITUAL_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.POLEBLADE)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.BLOOD_DANCE)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.POLEBLADE_AUTO1,
                            DawnDayAnimations.POLEBLADE_AUTO2,
                            DawnDayAnimations.POLEBLADE_AUTO3,
                            DawnDayAnimations.POLEBLADE_AUTO4,
                            DawnDayAnimations.POLEBLADE_DASH,
                            DawnDayAnimations.POLEBLADE_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.POLEBLADE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.POLEBLADE_GUARD);


    public static final Function<Item, CapabilityItem.Builder> BACKHAND_BLADE = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.DAGGER)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BACKHAND_BLADE)
                    .swingSound(DawnDaySounds.Milady_light_slash.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                  //  .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.SPINNING_SHADOW)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.BACKHAND_BLADE_AUTO1,
                            DawnDayAnimations.BACKHAND_BLADE_AUTO2,
                            DawnDayAnimations.BACKHAND_BLADE_AUTO3,
                            DawnDayAnimations.BACKHAND_BLADE_AUTO4,
                            DawnDayAnimations.BACKHAND_DASH,
                            DawnDayAnimations.KNIFE_DUAL_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.BACKHAND_BLADE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.BACKHAND_BLADE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.BACKHAND_BLADE_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.LONGSWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> HALBERD = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == CapabilityItem.WeaponCategories.SPEAR ? CapabilityItem.Styles.OCHS : CapabilityItem.Styles.TWO_HAND)
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == CapabilityItem.WeaponCategories.SPEAR)

                    .collider(DawnDayCollider.HALBERD)
                    .swingSound(DawnDaySounds.Milady_heavy_slash.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.SPEARING_STRIKE)
                    .innateSkill(CapabilityItem.Styles.OCHS, ip -> DawnDaySkills.HEAD_KNOCKER)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.HALBERD_AUTO1,
                            DawnDayAnimations.HALBERD_AUTO2,
                            DawnDayAnimations.HALBERD_AUTO3,
                            DawnDayAnimations.HALBERD_AUTO4,
                            DawnDayAnimations.IUDEX_HALBERD_DASH,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO1
                    )
                    .newStyleCombo(CapabilityItem.Styles.OCHS,
                            DawnDayAnimations.NAILBAT_DUAL_AUTO1,
                            DawnDayAnimations.NAILBAT_DUAL_AUTO2,
                            DawnDayAnimations.NAILBAT_DUAL_AUTO3,
                            DawnDayAnimations.NAILBAT_DUAL_DASH,
                            DawnDayAnimations.NAILBAT_DUAL_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.IDLE, DawnDayAnimations.NAILBAT_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.WALK, DawnDayAnimations.NAILBAT_DUAL_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.RUN, DawnDayAnimations.NAILBAT_DUAL_RUN)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.HALBERD_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.IUDEX_HALBERD_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.IUDEX_HALBERD_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);

    public static final Function<Item, CapabilityItem.Builder> BATTLE_STAFF_NETHERITE = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BATTLESTAFF_FULL)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())

                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.SKULL_RUPTURE)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.BATTLESTAFF_AUTO1,
                            DawnDayAnimations.BATTLESTAFF_AUTO2,
                            DawnDayAnimations.BATTLESTAFF_AUTO3_REFINED,
                            DawnDayAnimations.BATTLESTAFF_AUTO4_REFINED,
                            DawnDayAnimations.POLEBLADE_DASH,
                            DawnDayAnimations.WARSICKLE_AUTO3
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.BATTLESTAFF_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.POLEBLADE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);

    public static final Function<Item, CapabilityItem.Builder> BATTLE_STAFF = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BATTLESTAFF_FULL)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLUNT.get())
                    .hitSound(EpicFightSounds.BLUNT_HIT.get())

                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.SKULL_RUPTURE)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.BATTLESTAFF_AUTO1,
                            DawnDayAnimations.BATTLESTAFF_AUTO2,
                            DawnDayAnimations.BATTLESTAFF_AUTO3_REFINED,
                            DawnDayAnimations.BATTLESTAFF_AUTO4_REFINED,
                            DawnDayAnimations.POLEBLADE_DASH,
                            DawnDayAnimations.WARSICKLE_AUTO3
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.BATTLESTAFF_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.POLEBLADE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);

    public static final Function<Item, CapabilityItem.Builder> BATTLE_STAFF_AMETHIST = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BATTLESTAFF_FULL)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLUNT.get())
                    .hitSound(SoundEvents.AMETHYST_BLOCK_HIT)

                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GROUNDSLAM)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.BATTLESTAFF_AUTO1,
                            DawnDayAnimations.BATTLESTAFF_AUTO2,
                            DawnDayAnimations.BATTLESTAFF_AUTO3_REFINED,
                            DawnDayAnimations.BATTLESTAFF_AUTO4_REFINED,
                            DawnDayAnimations.POLEBLADE_DASH,
                            DawnDayAnimations.WARSICKLE_AUTO3
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.BATTLESTAFF_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);



    public static final Function<Item, CapabilityItem.Builder> BATTLE_STAFF_WOOD = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BATTLESTAFF_FULL)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLUNT.get())
                    .hitSound(EpicFightSounds.BLUNT_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GROUNDSLAM)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.BATTLESTAFF_AUTO1,
                            DawnDayAnimations.BATTLESTAFF_AUTO2,
                            DawnDayAnimations.BATTLESTAFF_AUTO3_REFINED,
                            DawnDayAnimations.BATTLESTAFF_AUTO4_REFINED,
                            DawnDayAnimations.BATTLESTAFF_AUTO5,
                            DawnDayAnimations.TWINBLADE_AUTO1,
                            DawnDayAnimations.BATTLESTAFF_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.BATTLESTAFF_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);

    public static final Function<Item, CapabilityItem.Builder> HERB_SICKLE = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.SICKLE)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.SICKLE ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.SICKLE)
                    .collider(DawnDayCollider.SICKLE)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.QUICK_STEP)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.WHIRLWIND)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.SICKLE_ONEHAND_AUTO1,
                            DawnDayAnimations.SICKLE_ONEHAND_AUTO2,
                            DawnDayAnimations.SICKLE_ONEHAND_AUTO3,
                            DawnDayAnimations.SICKLE_ONEHAND_AUTO4,
                            DawnDayAnimations.SICKLE_ONEHAND_DASH,
                            DawnDayAnimations.SICKLE_ONEHAND_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.SICKLE_DUAL_AUTO1,
                            DawnDayAnimations.SICKLE_DUAL_AUTO2,
                            DawnDayAnimations.SICKLE_DUAL_AUTO3,
                            DawnDayAnimations.SICKLE_DUAL_DASH,
                            DawnDayAnimations.KNIFE_DUAL_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.SICKLE_ONEHAND_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.SICKLE_DUAL_IDLE);


    public static final Function<Item, CapabilityItem.Builder> KNIFE = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.DAGGER)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == CapabilityItem.WeaponCategories.DAGGER ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == CapabilityItem.WeaponCategories.DAGGER)
                    .collider(DawnDayCollider.KNIFE)
                    .swingSound(DawnDaySounds.milady_light_sweep.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.SHARP_STABS)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.WHIRLWIND)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO1,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO2,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO3,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO4,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO5,
                            DawnDayAnimations.SICKLE_ONEHAND_DASH,
                            DawnDayAnimations.SICKLE_ONEHAND_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.SICKLE_DUAL_AUTO1,
                            DawnDayAnimations.SICKLE_DUAL_AUTO2,
                            DawnDayAnimations.SICKLE_DUAL_AUTO3,
                            DawnDayAnimations.KNIFE_DUAL_DASH,
                            DawnDayAnimations.KNIFE_DUAL_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.KNIFE_ONEHAND_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.SICKLE_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> KNIFE_BLOOD = (item) ->
            WeaponCapability.builder()
                    .passiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
                    .category(CapabilityItem.WeaponCategories.DAGGER)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == CapabilityItem.WeaponCategories.DAGGER ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == CapabilityItem.WeaponCategories.DAGGER)
                    .collider(DawnDayCollider.KNIFE)
                    .swingSound(DawnDaySounds.milady_light_sweep.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.SEPUKKU)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.WHIRLWIND)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO1,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO2,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO3,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO4,
                            DawnDayAnimations.KNIFE_ONEHAND_AUTO5,
                            DawnDayAnimations.WARSICKLE_AUTO4,
                            DawnDayAnimations.SABER_AUTO3)

                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.SICKLE_DUAL_AUTO1,
                            DawnDayAnimations.SICKLE_DUAL_AUTO2,
                            DawnDayAnimations.SICKLE_DUAL_AUTO3,
                            DawnDayAnimations.MESSER_DUAL_AUTO2,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.KNIFE_ONEHAND_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.SICKLE_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN);

    public static final Function<Item, CapabilityItem.Builder> SABER = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.TACHI)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.LIGHT_GREATSWORD)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.WILD_STRIKES)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.SABER_AUTO1,
                            DawnDayAnimations.SABER_AUTO2,
                            DawnDayAnimations.SABER_AUTO3,
                            DawnDayAnimations.SABER_AUTO4,
                            DawnDayAnimations.SABER_AUTO5,
                            DawnDayAnimations.SABER_AUTO6,
                            DawnDayAnimations.SABER_DASH,
                            DawnDayAnimations.SABER_AIRSLASH)


                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.SABER_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_LONGSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_LONGSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> MESSER = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SWORD)
                    .styleProvider((pp) -> CapabilityItem.Styles.ONE_HAND)
                    .collider(DawnDayCollider.KNIFE)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == CapabilityItem.WeaponCategories.SWORD ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == CapabilityItem.WeaponCategories.SWORD)
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.WILD_STRIKES)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.WHIRLWIND)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.MESSER_ONEHANDED_AUTO1,
                            DawnDayAnimations.MESSER_ONEHANDED_AUTO2,
                            DawnDayAnimations.MESSER_ONEHANDED_AUTO3,
                            DawnDayAnimations.SICKLE_ONEHAND_DASH,
                            DawnDayAnimations.SABER_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.MESSER_DUAL_AUTO1,
                            DawnDayAnimations.MESSER_DUAL_AUTO2,
                            DawnDayAnimations.MESSER_DUAL_AUTO3,
                            DawnDayAnimations.KNIFE_DUAL_DASH,
                            DawnDayAnimations.KNIFE_DUAL_AIRSLASH)


                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.MESSER_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, Animations.BIPED_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.MESSER_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD);

    public static final Function<Item, CapabilityItem.Builder> BAT = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.BAT)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BAT)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.BAT ? CapabilityItem.Styles.OCHS : CapabilityItem.Styles.TWO_HAND)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.BAT)
                    .swingSound(EpicFightSounds.WHOOSH_BIG.get())
                    .hitParticle(EpicFightParticles.HIT_BLUNT.get())
                    .hitSound(EpicFightSounds.BLUNT_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.OCHS, ip -> DawnDaySkills.HEAD_KNOCKER)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.BRUTAL_DASH)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.BAT_AUTO1,
                            DawnDayAnimations.BAT_AUTO2,
                            DawnDayAnimations.BAT_AUTO3,
                            DawnDayAnimations.BAT_AUTO4,
                            DawnDayAnimations.BAT_DASH,
                            DawnDayAnimations.BAT_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.OCHS,
                            DawnDayAnimations.NAILBAT_DUAL_AUTO1,
                            DawnDayAnimations.NAILBAT_DUAL_AUTO2,
                            DawnDayAnimations.NAILBAT_DUAL_AUTO3,
                            DawnDayAnimations.NAILBAT_DUAL_DASH,
                            DawnDayAnimations.NAILBAT_DUAL_AIRSLASH)

                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.IDLE, DawnDayAnimations.NAILBAT_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.WALK, DawnDayAnimations.NAILBAT_DUAL_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.RUN, DawnDayAnimations.NAILBAT_DUAL_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.OCHS, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.BAT_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.GREATSWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> BONECUTTING_SAW = (item) ->
            WeaponCapability.builder()
                    .passiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
                    .category(CapabilityItem.WeaponCategories.GREATSWORD)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BAT_LONGER)
                    .swingSound(EpicFightSounds.WHOOSH_BIG.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.BRUTAL_DASH)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.SAW_AUTO1,
                            DawnDayAnimations.SAW_AUTO2,
                            DawnDayAnimations.SAW_AUTO3,
                            DawnDayAnimations.SAW_AUTO4,
                            DawnDayAnimations.RUSTY_AXE_DASH,
                            DawnDayAnimations.RUSTY_AXE_AIRSLASH)


                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.SAW_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.GREATSWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> BLOOD_RITUS_DAGGER = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.RITUS_DAGGER)
                    .passiveSkill(DawnDaySkills.BLOOD_RITUAL_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.ONE_HAND)
                    .collider(DawnDayCollider.KNIFE)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.RITUS_DAGGER ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.RITUS_DAGGER)
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.SEPUKKU)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.TORNADO)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO1,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO2,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO3,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO4,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_AUTO5,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_DASH,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO1,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO2,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO3,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO4,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_DASH,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AIRSLASH)


                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_ONEHANDED_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.BLOOD_RITUS_DAGGER_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD);

    public static final Function<Item, CapabilityItem.Builder> NIGHT_RITUS_DAGGER = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.RITUS_DAGGER)
                    .passiveSkill(DawnDaySkills.NIGHT_RITUAL_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.ONE_HAND)
                    .collider(DawnDayCollider.KNIFE)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.RITUS_DAGGER ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.RITUS_DAGGER)
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.SEPUKKU)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.TORNADO)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO1,
                            DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO2,
                            DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO3,
                            DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO4,
                            DawnDayAnimations.NIGHT_RITUS_DAGGER_DASH,
                            DawnDayAnimations.BLOOD_RITUS_DAGGER_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO1,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO2,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO3,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AUTO4,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_DASH,
                            DawnDayAnimations.RITUS_DAGGER_DUAL_AIRSLASH)



                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_ONEHANDED_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, DawnDayAnimations.RITUS_DAGGER_GUARD)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.RITUS_DAGGER_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.SICKLE_ONEHAND_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD);

    public static final Function<Item, CapabilityItem.Builder> ECLIPSE = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.GREATSWORD)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BAT_LONGER)
                    .swingSound(EpicFightSounds.WHOOSH_BIG.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GENTLE_NUDGE)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.ECLIPSE_ATTACK1,
                            DawnDayAnimations.ECLIPSE_ATTACK2,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO3,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO4,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO2,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO1)


                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.ECLIPSE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.GREATSWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> IRON_FIST = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.IRON_FIST)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.IRON_FIST ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.IRON_FIST)
                    .collider(DawnDayCollider.GLORIA)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLUNT.get())
                    .hitSound(EpicFightSounds.BLUNT_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.POWERFUL_KICK)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.POWERFUL_KICK)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.IRON_FIST_AUTO1,
                            DawnDayAnimations.IRON_FIST_AUTO2,
                            DawnDayAnimations.IRON_FIST_AUTO3,
                            DawnDayAnimations.IRON_FIST_AUTO4,
                            DawnDayAnimations.IRON_FIST_AUTO5,
                            DawnDayAnimations.IRON_FIST_DASH,
                            DawnDayAnimations.IRON_FIST_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.IRON_FIST_AUTO1,
                            DawnDayAnimations.IRON_FIST_AUTO2,
                            DawnDayAnimations.IRON_FIST_AUTO3,
                            DawnDayAnimations.IRON_FIST_AUTO4,
                            DawnDayAnimations.IRON_FIST_AUTO5,
                            DawnDayAnimations.IRON_FIST_DASH,
                            DawnDayAnimations.IRON_FIST_AIRSLASH)


                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.IRON_FIST_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.IRON_FIST_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.IRON_FIST_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.IRON_FIST_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, DawnDayAnimations.IRON_FIST_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.IRON_FIST_IDLE);

    public static final Function<Item, CapabilityItem.Builder> VITREUS = (item) ->
            WeaponCapability.builder()
                    .styleProvider((pp) -> CapabilityItem.Styles.ONE_HAND)
                    .styleProvider((pp) ->
                            pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == CapabilityItem.WeaponCategories.TACHI ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == CapabilityItem.WeaponCategories.TACHI)
                    .category(CapabilityItem.WeaponCategories.TACHI)
                    .collider(DawnDayCollider.VITREUS)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.INCISURA_VITREA)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GENTLE_NUDGE)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.VITR_AUTO1,
                            DawnDayAnimations.VITR_AUTO2,
                            DawnDayAnimations.VITR_AUTO3,
                            DawnDayAnimations.VITR_AUTO4,
                            DawnDayAnimations.VITR_DASH,
                            DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO1)


                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.MILADY_SPECIAL_AUTO1,
                            DawnDayAnimations.MILADY_SPECIAL_AUTO2,
                            DawnDayAnimations.MILADY_SPECIAL_AUTO3,
                            DawnDayAnimations.MILADY_SPECIAL_AUTO4,
                            DawnDayAnimations.MILADY_SPECIAL_AUTO5,
                            DawnDayAnimations.SICKLE_DUAL_AUTO3,
                            DawnDayAnimations.MESSER_DUAL_AUTO2
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.MILADY_SPECIAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SWORD_DUAL_GUARD)

                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.VITR_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.LONGSWORD_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR);

    public static final Function<Item, CapabilityItem.Builder> IUDEX_HALBERD = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.IUDEX_HALBERD)
                    .swingSound(EpicFightSounds.WHOOSH_BIG.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.CHAMPIONS_MIGHT)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO1,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO2,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO3,
                            DawnDayAnimations.IUDEX_HALBERD_AUTO4,
                            DawnDayAnimations.IUDEX_HALBERD_DASH,
                            DawnDayAnimations.IUDEX_HALBERD_AIRSLASH)


                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.IUDEX_HALBERD_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.IUDEX_HALBERD_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.IUDEX_HALBERD_RUN);

    public static final Function<Item, CapabilityItem.Builder> FLORETT = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.FLORETT)
                    .styleProvider((pp) -> CapabilityItem.Styles.ONE_HAND)
                    .styleProvider((pp) -> pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory()
                            == DawnDayWeaponCategories.FLORETT ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.FLORETT)

                    .collider(DawnDayCollider.FLORETT)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.WILD_STRIKES_DUAL)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.PIERCING_STRIKE)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.FLORETT_AUTO1,
                            DawnDayAnimations.FLORETT_AUTO2,
                            DawnDayAnimations.FLORETT_AUTO3,
                            DawnDayAnimations.FLORETT_AUTO4,
                            DawnDayAnimations.VITR_DASH,
                            DawnDayAnimations.NIGHT_RITUS_DAGGER_AUTO1)

                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.FLORETT_DUAL_AUTO1,
                            DawnDayAnimations.FLORETT_DUAL_AUTO2,
                            DawnDayAnimations.FLORETT_DUAL_AUTO3,
                            DawnDayAnimations.FLORETT_DUAL_DASH,
                            DawnDayAnimations.FLORETT_DUAL_AIRSLASH)


                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.FLORETT_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.FLORETT_DUAL_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.FLORETT_DUAL_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.MILADY_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.FLORETT_DUAL_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR);

    public static final Function<Item, CapabilityItem.Builder> HOOKCLAWS = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.CLAWS)
                    .passiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .styleProvider((pp) -> pp.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory()
                            == DawnDayWeaponCategories.CLAWS ? CapabilityItem.Styles.TWO_HAND : CapabilityItem.Styles.ONE_HAND)
                    .weaponCombinationPredicator((entityPatch) -> EpicFightCapabilities.getItemStackCapability(entityPatch.getOriginal().getOffhandItem()).getWeaponCategory() == DawnDayWeaponCategories.CLAWS)
                    .collider(DawnDayCollider.IRON_FIST)
                    .swingSound(DawnDaySounds.milady_light_sweep.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.BEAST_EYE)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.QUICK_STEP)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.HOOKCLAWS_AUTO1,
                            DawnDayAnimations.HOOKCLAWS_AUTO2,
                            DawnDayAnimations.HOOKCLAWS_AUTO3,
                            DawnDayAnimations.HOOKCLAWS_AUTO4,
                            DawnDayAnimations.HOOKCLAWS_DASH,
                            DawnDayAnimations.HOOKCLAWS_AIRSLASH)

                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.HOOKCLAWS_ONEHAND_AUTO1,
                            DawnDayAnimations.HOOKCLAWS_ONEHAND_AUTO2,
                            DawnDayAnimations.HOOKCLAWS_ONEHAND_DASH,
                            DawnDayAnimations.HOOKCLAWS_ONEHAND_AIRSLASH
                            )

                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.HOOKCLAWS_ONEHAND_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.HOOKCLAWS_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, DawnDayAnimations.HOOKCLAWS_GUARD)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.HOOKCLAWS_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.HOOKCLAWS_GUARD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.HOOKCLAWS_WALK);

    public static final Function<Item, CapabilityItem.Builder> NIGHTINGALE = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SPEAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .passiveSkill(DawnDaySkills.NIGHT_RITUAL_PASSIVE)
                    .collider(DawnDayCollider.NIGHTINGALE)
                   .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.SUPREME_LIGHTNING)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.NIGHTINGALE_AUTO1,
                            DawnDayAnimations.NIGHTINGALE_AUTO2,
                            DawnDayAnimations.NIGHTINGALE_AUTO3,
                            DawnDayAnimations.NIGHTINGALE_AUTO4,
                            DawnDayAnimations.NIGHTINGALE_DASH_NEW,
                            DawnDayAnimations.NIGHTINGALE_AIRSLASH)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.NIGHTINGALE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_SPEAR)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.DEATH, QoLMiscAnimations.DEATH_SOUL1)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.POLEBLADE_GUARD);

    public static final Function<Item, CapabilityItem.Builder> GRIMM = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.MORNINGSTAR)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.GRIMM)
                    .swingSound(EpicFightSounds.WHOOSH_BIG.get())
                    .hitParticle(EpicFightParticles.HIT_BLUNT.get())
                    .hitSound(EpicFightSounds.BLUNT_HIT_HARD.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.TREMEDEOUS_RETALIATION)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.GRIMM_AUTO1,
                            DawnDayAnimations.GRIMM_AUTO2,
                            DawnDayAnimations.GRIMM_AUTO3,
                            DawnDayAnimations.GRIMM_AUTO4,
                            DawnDayAnimations.GRIMM_DASH,
                            DawnDayAnimations.GRIMM_AIRSLASH)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.GRIMM_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.DEATH, QoLMiscAnimations.DEATH_SOUL1)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.GREATSWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> SCYTHE = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.GREAT_SCYTHE)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.SCYTHE)
                    .swingSound(DawnDaySounds.SCYTHE_SWING_HEAVY.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GREATER_HARVEST)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.SCYTHE_AUTO1,
                            DawnDayAnimations.SCYTHE_AUTO2,
                            DawnDayAnimations.SCYTHE_AUTO3,
                            DawnDayAnimations.SCYTHE_AUTO4,
                            DawnDayAnimations.GRIMM_DASH,
                            DawnDayAnimations.GRIMM_AIRSLASH)

                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.SCYTHE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.IUDEX_HALBERD_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.IUDEX_HALBERD_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);

    public static final Function<Item, CapabilityItem.Builder> HORUS_FANG = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.HORUS_FANG)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.HORUS_FANG)
                    .swingSound(DawnDaySounds.SCYTHE_SWING_HEAVY.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.SHARP_STABS)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.HORUS_AUTO1,
                            DawnDayAnimations.HORUS_AUTO2,
                            DawnDayAnimations.HORUS_AUTO3,
                            DawnDayAnimations.HORUS_AUTO4,
                            DawnDayAnimations.RUSTY_AXE_ATTACK2,
                            DawnDayAnimations.RUSTY_AXE_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.HORUS_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.HORUS_GUARD);

    public static final Function<Item, CapabilityItem.Builder> GLORIA = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.IRON_FIST)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.GLORIA)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitSound(EpicFightSounds.BLUNT_HIT.get())
                    .hitParticle(EpicFightParticles.HIT_BLUNT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GLORIA_MAXIMA)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.GLORIA_AUTO1,
                            DawnDayAnimations.GLORIA_AUTO2,
                            DawnDayAnimations.GLORIA_AUTO3,
                            DawnDayAnimations.GLORIA_AUTO4,
                            DawnDayAnimations.GLORIA_DASH,
                            DawnDayAnimations.GLORIA_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.GLORIA_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.IRON_FIST_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.IRON_FIST_GUARD);

    public static final Function<Item, CapabilityItem.Builder> REVENANT = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.GREATSWORD)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.BAT_LONGER)
                    .swingSound(EpicFightSounds.WHOOSH_BIG.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.BRUTAL_DASH)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.REVENANT_AUTO1,
                            DawnDayAnimations.REVENANT_AUTO2,
                            DawnDayAnimations.REVENANT_AUTO3,
                            DawnDayAnimations.REVENANT_AUTO4,
                            DawnDayAnimations.RUSTY_AXE_DASH,
                            DawnDayAnimations.GRIMM_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.REVENANT_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.GREATSWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> TWINBLADE = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.POLEBLADE)
                    .passiveSkill(DawnDaySkills.BLOOD_LOSS_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.POLEBLADE)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.BOLD_CONFIDENCE)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.TWINBLADE_AUTO1,
                            DawnDayAnimations.TWINBLADE_AUTO2,
                            DawnDayAnimations.TWINBLADE_AUTO3,
                            DawnDayAnimations.TWINBLADE_AUTO4,
                            DawnDayAnimations.TWINBLADE_AUTO5,
                            DawnDayAnimations.TWINBLADE_DASH,
                            DawnDayAnimations.TWINBLADE_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.TWINBLADE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.TWINBLADE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, DawnDayAnimations.POLEBLADE_GUARD);

    public static final Function<Item, CapabilityItem.Builder> RUSTY_AXE = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.AXE)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.RUSTY_AXE)
                    .swingSound(EpicFightSounds.WHOOSH_BIG.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.TREMEDEOUS_RETALIATION)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.RUSTY_AXE_ATTACK1,
                            DawnDayAnimations.RUSTY_AXE_ATTACK2,
                            DawnDayAnimations.RUSTY_AXE_ATTACK3,
                            DawnDayAnimations.RUSTY_AXE_ATTACK4,
                            DawnDayAnimations.RUSTY_AXE_DASH,
                            DawnDayAnimations.RUSTY_AXE_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.RUSTY_AXE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, Animations.BIPED_WALK_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, Animations.BIPED_RUN_GREATSWORD)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.GREATSWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> CRESCENDO = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.SWORD)
                    .passiveSkill(DawnDaySkills.CRESCENDO_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.ONE_HAND)
                    .collider(DawnDayCollider.LIGHT_GREATSWORD)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.ANNULATION)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.CRESCENDO_AUTO1,
                            DawnDayAnimations.CRESCENDO_AUTO2,
                            DawnDayAnimations.CRESCENDO_AUTO3,
                            DawnDayAnimations.CRESCENDO_AUTO4,
                            DawnDayAnimations.CRESCENDO_DASH,
                            DawnDayAnimations.MILADY_ONEHAND_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.CRESCENDO_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.VITR_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, DawnDayAnimations.SICKLE_ONEHAND_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, Animations.SWORD_GUARD);

    public static final Function<Item, CapabilityItem.Builder> BRONZE_SCYTHE = (item) ->
            WeaponCapability.builder()
                    .category(DawnDayWeaponCategories.GREAT_SCYTHE)
                    .passiveSkill(DawnDaySkills.NEEDLE_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.TWO_HAND)
                    .collider(DawnDayCollider.SCYTHE)
                    .swingSound(DawnDaySounds.SCYTHE_SWING_HEAVY.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(false)
                    .innateSkill(CapabilityItem.Styles.TWO_HAND, ip -> DawnDaySkills.GREATER_HARVEST)
                    .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                            DawnDayAnimations.BRONZE_SCYTHE_ATTACK1,
                            DawnDayAnimations.BRONZE_SCYTHE_ATTACK2,
                            DawnDayAnimations.BRONZE_SCYTHE_ATTACK3,
                            DawnDayAnimations.BRONZE_SCYTHE_ATTACK4,
                            DawnDayAnimations.SCYTHE_AUTO3,
                            DawnDayAnimations.SCYTHE_AUTO4
                    )
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, DawnDayAnimations.BRONZE_SCYTHE_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, DawnDayAnimations.BRONZE_SCYTHE_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, DawnDayAnimations.BRONZE_SCYTHE_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.KNEEL, DawnDayAnimations.BRONZE_SCYTHE_KNEEL)
                    .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.SPEAR_GUARD);

    public static final Function<Item, CapabilityItem.Builder> ATHENA = (item) ->
            WeaponCapability.builder()
                    .category(CapabilityItem.WeaponCategories.DAGGER)
                    .passiveSkill(DawnDaySkills.ATHENA_PASSIVE)
                    .styleProvider((pp) -> CapabilityItem.Styles.ONE_HAND)
                    .collider(DawnDayCollider.ATHENA)
                    .swingSound(EpicFightSounds.WHOOSH.get())
                    .hitParticle(EpicFightParticles.HIT_BLADE.get())
                    .hitSound(EpicFightSounds.BLADE_HIT.get())
                    .canBePlacedOffhand(true)
                    .innateSkill(CapabilityItem.Styles.ONE_HAND, ip -> DawnDaySkills.WISDOM_OF_ANCIENTS)
                    .newStyleCombo(CapabilityItem.Styles.ONE_HAND,
                            DawnDayAnimations.ATHENA_ATTACK1,
                            DawnDayAnimations.ATHENA_ATTACK2,
                            DawnDayAnimations.ATHENA_ATTACK3,
                            DawnDayAnimations.ATHENA_ATTACK4,
                            DawnDayAnimations.ATHENA_DASH,
                            DawnDayAnimations.ATHENA_AIRSLASH
                    )
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.IDLE, DawnDayAnimations.ATHENA_IDLE)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.WALK, DawnDayAnimations.ATHENA_WALK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.SNEAK, DawnDayAnimations.ATHENA_SNEAK)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.RUN, DawnDayAnimations.ATHENA_RUN)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.JUMP, DawnDayAnimations.ATHENA_JUMP)
                    .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.KNEEL, DawnDayAnimations.ATHENA_KNEEL)
                     .livingMotionModifier(CapabilityItem.Styles.ONE_HAND, LivingMotions.BLOCK, DawnDayAnimations.HORUS_GUARD)
            ;


    @SubscribeEvent
    public static void WeaponMovesetRegister(WeaponCapabilityPresetRegistryEvent event) {
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "milady"), MILADY);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "athena"), ATHENA);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "rusty_axe"), RUSTY_AXE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "crescendo"), CRESCENDO);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "twinblade"), TWINBLADE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "bronze_scythe"), BRONZE_SCYTHE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "revenant"), REVENANT);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "horus_fang"), HORUS_FANG);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "nightingale"), NIGHTINGALE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "vitreus"), VITREUS);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "gloria"), GLORIA);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "saber"), SABER);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "scythe"), SCYTHE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "grimm"), GRIMM);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "hookclaws"), HOOKCLAWS);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "pole_blade"), POLEBLADE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "florett"), FLORETT);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "blood_ritus_dagger"), BLOOD_RITUS_DAGGER);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "night_ritus_dagger"), NIGHT_RITUS_DAGGER);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "messer"), MESSER);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "iron_fist"), IRON_FIST);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "eclipse"), ECLIPSE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "bonecutting_saw"), BONECUTTING_SAW);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "nailbat"), BAT);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "iudex_halberd"), IUDEX_HALBERD);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "knife"), KNIFE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "knife_blood"), KNIFE_BLOOD);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "herb_sickle"), HERB_SICKLE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "war_sickle"), WAR_SICKLE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "halberd"), HALBERD);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "battlestaff"), BATTLE_STAFF);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "battlestaff_amethist"), BATTLE_STAFF_AMETHIST);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "battlestaff_netherite"), BATTLE_STAFF_NETHERITE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "battlestaff_wood"), BATTLE_STAFF_WOOD);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "backhand_blade"), BACKHAND_BLADE);
        event.getTypeEntry().put(ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "light_greatsword"), LIGHT_GREATSWORD);
    }




}
