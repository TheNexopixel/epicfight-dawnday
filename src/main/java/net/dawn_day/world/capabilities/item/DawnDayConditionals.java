package net.dawn_day.world.capabilities.item;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.minecraft.world.InteractionHand;
import yesman.epicfight.api.ex_cap.provider.ProviderConditional;
import yesman.epicfight.registry.deferred.ProviderConditionalRegister;
import yesman.epicfight.registry.deferred.holders.DeferredConditional;
import yesman.epicfight.skill.SkillDataManager;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.Style;
import yesman.epicfight.world.capabilities.item.WeaponCategory;

public final class DawnDayConditionals {

    public static final ProviderConditionalRegister REGISTRY = ProviderConditionalRegister.create(EpicFightDawnDay.MODID);

    public static final DeferredConditional ONE_HANDED = REGISTRY.registerConditional("one_handed", () ->
            ProviderConditional.createDefault(CapabilityItem.Styles.ONE_HAND, false));
    public static final DeferredConditional TWO_HANDED = REGISTRY.registerConditional("two_handed", () ->
            ProviderConditional.createDefault(CapabilityItem.Styles.TWO_HAND, false));

    public static final DeferredConditional DUAL_LIGHT_GREATSWORD = offhand("dual_light_greatsword", CapabilityItem.Styles.TWO_HAND, DawnDayWeaponCategories.LIGHT_GREATSWORD);
    public static final DeferredConditional DUAL_SICKLE = offhand("dual_sickle", CapabilityItem.Styles.TWO_HAND, DawnDayWeaponCategories.SICKLE);
    public static final DeferredConditional DUAL_RITUS_DAGGER = offhand("dual_ritus_dagger", CapabilityItem.Styles.TWO_HAND, DawnDayWeaponCategories.RITUS_DAGGER);
    public static final DeferredConditional DUAL_IRON_FIST = offhand("dual_iron_fist", CapabilityItem.Styles.TWO_HAND, DawnDayWeaponCategories.IRON_FIST);
    public static final DeferredConditional DUAL_FLORETT = offhand("dual_florett", CapabilityItem.Styles.TWO_HAND, DawnDayWeaponCategories.FLORETT);
    public static final DeferredConditional DUAL_CLAWS = offhand("dual_claws", CapabilityItem.Styles.TWO_HAND, DawnDayWeaponCategories.CLAWS);
    public static final DeferredConditional DUAL_DAGGER = offhand("dual_dagger", CapabilityItem.Styles.TWO_HAND, CapabilityItem.WeaponCategories.DAGGER);
    public static final DeferredConditional DUAL_SWORD = offhandExact("dual_sword", CapabilityItem.Styles.TWO_HAND, CapabilityItem.WeaponCategories.SWORD);
    public static final DeferredConditional DUAL_TACHI = offhand("dual_tachi", CapabilityItem.Styles.TWO_HAND, CapabilityItem.WeaponCategories.TACHI);
    public static final DeferredConditional DUAL_BAT = offhand("dual_bat", CapabilityItem.Styles.OCHS, DawnDayWeaponCategories.BAT);
    public static final DeferredConditional DUAL_SPEAR = offhand("dual_spear", CapabilityItem.Styles.OCHS, CapabilityItem.WeaponCategories.SPEAR);
    public static final DeferredConditional MIXED_SWORD = offhandExact("mixed_sword", CapabilityItem.Styles.OCHS, CapabilityItem.WeaponCategories.SWORD);
    public static final DeferredConditional MIXED_SICKLE = offhand("mixed_sickle", CapabilityItem.Styles.OCHS, DawnDayWeaponCategories.SICKLE);

    public static final DeferredConditional WINGSTANCE = REGISTRY.registerConditional("wingstance", () ->
            ProviderConditional.createCustom(CapabilityItem.Styles.OCHS, DawnDayConditionals::isWingstanceActive, false));

    private DawnDayConditionals() {}

    private static DeferredConditional offhand(String name, Style style, WeaponCategory category) {
        return REGISTRY.registerConditional(name, () ->
                ProviderConditional.createWeaponCategory(style, category, InteractionHand.OFF_HAND, true));
    }

    private static DeferredConditional offhandExact(String name, Style style, WeaponCategory category) {
        return REGISTRY.registerConditional(name, () ->
                ProviderConditional.createCustom(style, entityPatch ->
                        !entityPatch.isMirrorMode() && entityPatch.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == category, true));
    }

    private static boolean isWingstanceActive(LivingEntityPatch<?> entityPatch) {
        if (!(entityPatch instanceof PlayerPatch<?> playerPatch)) return false;
        if (playerPatch.getHoldingItemCapability(InteractionHand.OFF_HAND).getWeaponCategory() == DawnDayWeaponCategories.LIGHT_GREATSWORD) return false;

        SkillDataManager data = playerPatch.getSkill(SkillSlots.WEAPON_PASSIVE).getDataManager();
        return data.hasData(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE)
                && data.getDataValue(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE);
    }
}
