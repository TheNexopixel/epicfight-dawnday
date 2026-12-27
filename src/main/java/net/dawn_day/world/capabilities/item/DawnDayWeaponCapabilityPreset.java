package net.dawn_day.world.capabilities.item;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.client.sound.DawnDaySounds;
import net.dawn_day.gameasset.animation.DawnDayCollider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import yesman.epicfight.registry.deferred.ItemPresetRegister;
import yesman.epicfight.registry.deferred.holders.DeferredWeapon;
import yesman.epicfight.registry.entries.EpicFightParticles;
import yesman.epicfight.registry.entries.EpicFightSounds;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

public final class DawnDayWeaponCapabilityPreset {

    public static final ItemPresetRegister REGISTRY = ItemPresetRegister.create(EpicFightDawnDay.MODID);

    private DawnDayWeaponCapabilityPreset() {}

    public static final DeferredWeapon MILADY = REGISTRY.registerWeapon("milady", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.LIGHT_GREATSWORD)
            .collider(DawnDayCollider.LIGHT_GREATSWORD)
            .swingSound(DawnDaySounds.Milady_light_slash)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_LIGHT_GREATSWORD, DawnDayConditionals.WINGSTANCE)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.MILADY_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.MILADY_DUAL)
            .addMoveset(CapabilityItem.Styles.OCHS, DawnDayMovesets.MILADY_WINGSTANCE)
    );

    public static final DeferredWeapon LIGHT_GREATSWORD = REGISTRY.registerWeapon("light_greatsword", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.LIGHT_GREATSWORD)
            .collider(DawnDayCollider.LIGHT_GREATSWORD)
            .swingSound(DawnDaySounds.Milady_light_slash)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.MIXED_SWORD, DawnDayConditionals.DUAL_LIGHT_GREATSWORD, DawnDayConditionals.MIXED_SICKLE)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.LIGHT_GREATSWORD_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.LIGHT_GREATSWORD_DUAL)
            .addMoveset(CapabilityItem.Styles.OCHS, DawnDayMovesets.LIGHT_GREATSWORD_MIXED)
    );

    public static final DeferredWeapon WAR_SICKLE = REGISTRY.registerWeapon("war_sickle", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.WARSICKLE)
            .swingSound(DawnDaySounds.Milady_heavy_slash)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.WAR_SICKLE)
    );

    public static final DeferredWeapon POLEBLADE = REGISTRY.registerWeapon("pole_blade", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.POLEBLADE)
            .collider(DawnDayCollider.POLEBLADE)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.POLEBLADE)
    );

    public static final DeferredWeapon BACKHAND_BLADE = REGISTRY.registerWeapon("backhand_blade", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.DAGGER)
            .collider(DawnDayCollider.BACKHAND_BLADE)
            .swingSound(DawnDaySounds.Milady_light_slash)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BACKHAND_BLADE)
    );

    public static final DeferredWeapon HALBERD = REGISTRY.registerWeapon("halberd", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.HALBERD)
            .swingSound(DawnDaySounds.Milady_heavy_slash)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.TWO_HANDED, DawnDayConditionals.DUAL_SPEAR)
            .addMoveset(CapabilityItem.Styles.OCHS, DawnDayMovesets.HALBERD_DUAL)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.HALBERD_2H)
    );

    public static final DeferredWeapon BATTLE_STAFF_NETHERITE = REGISTRY.registerWeapon("battlestaff_netherite", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.BATTLESTAFF_FULL)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BATTLE_STAFF)
    );

    public static final DeferredWeapon BATTLE_STAFF = REGISTRY.registerWeapon("battlestaff", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.BATTLESTAFF_FULL)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLUNT)
            .hitSound(EpicFightSounds.BLUNT_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BATTLE_STAFF)
    );

    public static final DeferredWeapon BATTLE_STAFF_AMETHIST = REGISTRY.registerWeapon("battlestaff_amethist", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.BATTLESTAFF_FULL)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLUNT)
            .hitSound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_HIT))
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BATTLE_STAFF_AMETHIST)
    );

    public static final DeferredWeapon BATTLE_STAFF_WOOD = REGISTRY.registerWeapon("battlestaff_wood", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.BATTLESTAFF_FULL)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLUNT)
            .hitSound(EpicFightSounds.BLUNT_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BATTLE_STAFF_WOOD)
    );

    public static final DeferredWeapon HERB_SICKLE = REGISTRY.registerWeapon("herb_sickle", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.SICKLE)
            .collider(DawnDayCollider.SICKLE)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_SICKLE)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.HERB_SICKLE_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.HERB_SICKLE_DUAL)
    );

    public static final DeferredWeapon KNIFE = REGISTRY.registerWeapon("knife", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.DAGGER)
            .collider(DawnDayCollider.KNIFE)
            .swingSound(DawnDaySounds.milady_light_sweep)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_DAGGER)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.KNIFE_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.KNIFE_DUAL)
    );

    public static final DeferredWeapon KNIFE_BLOOD = REGISTRY.registerWeapon("knife_blood", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.DAGGER)
            .collider(DawnDayCollider.KNIFE)
            .swingSound(DawnDaySounds.milady_light_sweep)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_DAGGER)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.KNIFE_BLOOD_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.KNIFE_BLOOD_DUAL)
    );

    public static final DeferredWeapon SABER = REGISTRY.registerWeapon("saber", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.TACHI)
            .collider(DawnDayCollider.LIGHT_GREATSWORD)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.SABER)
    );

    public static final DeferredWeapon MESSER = REGISTRY.registerWeapon("messer", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SWORD)
            .collider(DawnDayCollider.KNIFE)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_SWORD)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.MESSER_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.MESSER_DUAL)
    );

    public static final DeferredWeapon BAT = REGISTRY.registerWeapon("nailbat", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.BAT)
            .collider(DawnDayCollider.BAT)
            .swingSound(EpicFightSounds.WHOOSH_BIG)
            .hitParticle(EpicFightParticles.HIT_BLUNT)
            .hitSound(EpicFightSounds.BLUNT_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.TWO_HANDED, DawnDayConditionals.DUAL_BAT)
            .addMoveset(CapabilityItem.Styles.OCHS, DawnDayMovesets.BAT_DUAL)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BAT_2H)
    );

    public static final DeferredWeapon BONECUTTING_SAW = REGISTRY.registerWeapon("bonecutting_saw", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.GREATSWORD)
            .collider(DawnDayCollider.BAT_LONGER)
            .swingSound(EpicFightSounds.WHOOSH_BIG)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BONECUTTING_SAW)
    );

    public static final DeferredWeapon BLOOD_RITUS_DAGGER = REGISTRY.registerWeapon("blood_ritus_dagger", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.RITUS_DAGGER)
            .collider(DawnDayCollider.KNIFE)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_RITUS_DAGGER)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.BLOOD_RITUS_DAGGER_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BLOOD_RITUS_DAGGER_DUAL)
    );

    public static final DeferredWeapon NIGHT_RITUS_DAGGER = REGISTRY.registerWeapon("night_ritus_dagger", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.RITUS_DAGGER)
            .collider(DawnDayCollider.KNIFE)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_RITUS_DAGGER)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.NIGHT_RITUS_DAGGER_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.NIGHT_RITUS_DAGGER_DUAL)
    );

    public static final DeferredWeapon ECLIPSE = REGISTRY.registerWeapon("eclipse", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.GREATSWORD)
            .collider(DawnDayCollider.BAT_LONGER)
            .swingSound(EpicFightSounds.WHOOSH_BIG)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.ECLIPSE)
    );

    public static final DeferredWeapon IRON_FIST = REGISTRY.registerWeapon("iron_fist", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.IRON_FIST)
            .collider(DawnDayCollider.GLORIA)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLUNT)
            .hitSound(EpicFightSounds.BLUNT_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_IRON_FIST)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.IRON_FIST_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.IRON_FIST_DUAL)
    );

    public static final DeferredWeapon VITREUS = REGISTRY.registerWeapon("vitreus", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.TACHI)
            .collider(DawnDayCollider.VITREUS)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_TACHI)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.VITREUS_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.VITREUS_DUAL)
    );

    public static final DeferredWeapon IUDEX_HALBERD = REGISTRY.registerWeapon("iudex_halberd", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.IUDEX_HALBERD)
            .swingSound(EpicFightSounds.WHOOSH_BIG)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.IUDEX_HALBERD)
    );

    public static final DeferredWeapon FLORETT = REGISTRY.registerWeapon("florett", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.FLORETT)
            .collider(DawnDayCollider.FLORETT)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_FLORETT)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.FLORETT_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.FLORETT_DUAL)
    );

    public static final DeferredWeapon HOOKCLAWS = REGISTRY.registerWeapon("hookclaws", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.CLAWS)
            .collider(DawnDayCollider.IRON_FIST)
            .swingSound(DawnDaySounds.milady_light_sweep)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED, DawnDayConditionals.DUAL_CLAWS)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.HOOKCLAWS_1H)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.HOOKCLAWS_DUAL)
    );

    public static final DeferredWeapon NIGHTINGALE = REGISTRY.registerWeapon("nightingale", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SPEAR)
            .collider(DawnDayCollider.NIGHTINGALE)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.NIGHTINGALE)
    );

    public static final DeferredWeapon GRIMM = REGISTRY.registerWeapon("grimm", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.MORNINGSTAR)
            .collider(DawnDayCollider.GRIMM)
            .swingSound(EpicFightSounds.WHOOSH_BIG)
            .hitParticle(EpicFightParticles.HIT_BLUNT)
            .hitSound(EpicFightSounds.BLUNT_HIT_HARD)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.GRIMM)
    );

    public static final DeferredWeapon SCYTHE = REGISTRY.registerWeapon("scythe", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.GREAT_SCYTHE)
            .collider(DawnDayCollider.SCYTHE)
            .swingSound(DawnDaySounds.SCYTHE_SWING_HEAVY)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.SCYTHE)
    );

    public static final DeferredWeapon HORUS_FANG = REGISTRY.registerWeapon("horus_fang", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.HORUS_FANG)
            .collider(DawnDayCollider.HORUS_FANG)
            .swingSound(DawnDaySounds.SCYTHE_SWING_HEAVY)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.HORUS_FANG)
    );

    public static final DeferredWeapon GLORIA = REGISTRY.registerWeapon("gloria", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.GLORIA)
            .collider(DawnDayCollider.GLORIA)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLUNT)
            .hitSound(EpicFightSounds.BLUNT_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.GLORIA)
    );

    public static final DeferredWeapon REVENANT = REGISTRY.registerWeapon("revenant", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.GREATSWORD)
            .collider(DawnDayCollider.BAT_LONGER)
            .swingSound(EpicFightSounds.WHOOSH_BIG)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.REVENANT)
    );

    public static final DeferredWeapon TWINBLADE = REGISTRY.registerWeapon("twinblade", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.POLEBLADE)
            .collider(DawnDayCollider.POLEBLADE)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.TWINBLADE)
    );

    public static final DeferredWeapon RUSTY_AXE = REGISTRY.registerWeapon("rusty_axe", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.AXE)
            .collider(DawnDayCollider.RUSTY_AXE)
            .swingSound(EpicFightSounds.WHOOSH_BIG)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.RUSTY_AXE)
    );

    public static final DeferredWeapon CRESCENDO = REGISTRY.registerWeapon("crescendo", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.SWORD)
            .collider(DawnDayCollider.LIGHT_GREATSWORD)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.ONE_HANDED)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.CRESCENDO)
    );

    public static final DeferredWeapon BRONZE_SCYTHE = REGISTRY.registerWeapon("bronze_scythe", () -> DawnDayWeaponCapability.builder()
            .category(DawnDayWeaponCategories.GREAT_SCYTHE)
            .collider(DawnDayCollider.SCYTHE)
            .swingSound(DawnDaySounds.SCYTHE_SWING_HEAVY)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(false)
            .addConditionals(DawnDayConditionals.TWO_HANDED)
            .addMoveset(CapabilityItem.Styles.TWO_HAND, DawnDayMovesets.BRONZE_SCYTHE)
    );

    public static final DeferredWeapon ATHENA = REGISTRY.registerWeapon("athena", () -> DawnDayWeaponCapability.builder()
            .category(CapabilityItem.WeaponCategories.DAGGER)
            .collider(DawnDayCollider.ATHENA)
            .swingSound(EpicFightSounds.WHOOSH)
            .hitParticle(EpicFightParticles.HIT_BLADE)
            .hitSound(EpicFightSounds.BLADE_HIT)
            .canBePlacedOffhand(true)
            .addConditionals(DawnDayConditionals.ONE_HANDED)
            .addMoveset(CapabilityItem.Styles.ONE_HAND, DawnDayMovesets.ATHENA)
    );
}
